# Rui Tea Shop — 全栈验证指南

## 目录
1. [环境要求](#一环境要求)
2. [Docker 中间件](#二docker-中间件)
3. [后端 Spring Boot](#三后端-spring-boot)
4. [Python AI 服务](#四python-ai-服务可选)
5. [前端 Next.js](#五前端-nextjs)
6. [接口验证清单](#六接口验证清单)
7. [故障排查](#七故障排查)

---

## 一、环境要求

| 工具 | 版本 | 说明 |
|------|------|------|
| Docker Desktop | 最新 | MySQL + Redis + RabbitMQ |
| JDK | 17+ | 推荐 Microsoft OpenJDK 17.0.19 |
| Maven | 3.9+ | 后端构建 |
| Node.js | 18+ | 前端运行 |
| Python | 3.11+ | AI 服务 (可选) |
| IntelliJ IDEA | 2024+ | 推荐 IDE |

---

## 二、Docker 中间件

### 2.1 启动所有中间件

```bash
cd docker

# 复制环境变量模板 (docker-compose 自带默认值，可选)
cp ../backend/.env.example .env

# 启动 MySQL + Redis + RabbitMQ
docker compose up -d

# 等待健康检查 (约 30 秒)
docker compose ps
```

**期望输出:** 三个服务 `STATUS` 均为 `healthy`

```
NAME           STATUS
rui-mysql      healthy
rui-redis      healthy
rui-rabbitmq   healthy
```

### 2.2 端口映射

| 服务 | 宿主机端口 | 容器端口 | 说明 |
|------|-----------|---------|------|
| MySQL | 3307 | 3306 | 避免本地 3306 冲突 |
| Redis | 6379 | 6379 | |
| RabbitMQ | 5672 | 5672 | AMQP |
| RabbitMQ Mgmt | 15672 | 15672 | Web UI: http://localhost:15672 (admin/admin123) |

### 2.3 验证 MySQL

```bash
docker exec -it rui-mysql mysql -uroot -proot123456 rui_tea_shop \
  -e "SHOW TABLES; SELECT COUNT(*) AS product_count FROM products;"
```

### 2.4 验证 Redis

```bash
docker exec rui-redis redis-cli PING
# 期望: PONG
```

### 2.5 验证 RabbitMQ

浏览器访问 http://localhost:15672 使用 `admin` / `admin123` 登录，确认 Exchanges 选项卡中有 `rui.order.exchange` 和 `rui.order.dlx.exchange`。

---

## 三、后端 Spring Boot

### 3.1 启动应用

**方式 A — IntelliJ IDEA (推荐):**

1. 打开 `backend` 目录作为项目
2. 找到 `AuthApplication.java` → 右键 Run
3. Active profiles: `dev`
4. 无需额外设置环境变量 (dev 已内置默认值)

**方式 B — 命令行:**

```bash
cd backend
JAVA_HOME=/path/to/jdk-17 mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### 3.2 启动成功标志

应用日志中应看到 (无 ERROR):

```
HikariPool-Dev - Start completed.        ← HikariCP 连接池就绪
Users already exist, skipping seed.      ← 或 "Seeding default users"
Redis stock already initialized          ← 或 "Initialized Redis stock"
Regions & products initialized           ← 种子数据
Started AuthApplication in X.XXX seconds ← 启动成功
```

### 3.3 账号密码

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | ADMIN (管理员) |
| user | 123456 | USER (普通用户) |
| testuser | 123456 | USER (测试用户) |

---

## 四、Python AI 服务 (可选)

```bash
cd ai-service

# 1. 创建虚拟环境
python -m venv venv
source venv/Scripts/activate  # Windows Git Bash
# 或: venv\Scripts\activate   # Windows CMD

# 2. 安装依赖
pip install -r requirements.txt

# 3. 配置环境变量
cp .env.example .env
# 编辑 .env，填入 DeepSeek API Key (必须) 和 QWeather API Key (可选)

# 4. 启动 (端口 8000)
python main.py
```

**验证:**
```bash
curl http://localhost:8000/api/ai/health
# {"status":"ok","service":"Rui Tea AI Service"}
```

---

## 五、前端 Next.js

### 5.1 启动

```bash
cd frontend
npm run dev
```

访问 **http://localhost:3000**，自动跳转到登录页。

### 5.2 页面路由

| 路由 | 说明 | 权限 |
|------|------|------|
| `/` | 首页，自动跳转 | 公开 |
| `/login` | 登录页，毛玻璃卡片 | 公开 |
| `/menu` | 菜单页，分类 + 产品 + 购物车 | 需登录 |
| `/dashboard` | 管理员控制台 | 需 ADMIN |

---

## 六、接口验证清单

### 6.1 JWT 认证

```bash
# 1. 登录获取 Token
curl -s -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 期望: {"success":true, "token":"eyJ...", "role":"ADMIN"}

# 2. 保存 Token 为变量
TOKEN="上面返回的 token"

# 3. 访问受保护接口
curl -s http://localhost:8081/api/admin/stats \
  -H "Authorization: Bearer $TOKEN"

# 4. 不带 Token (应返回 403/401)
curl -s http://localhost:8081/api/admin/stats
```

### 6.2 产品接口

```bash
# 产品列表
curl -s http://localhost:8081/api/products | python -m json.tool | head -20

# 按分类
curl -s http://localhost:8081/api/products/category/milktea

# 搜索
curl -s "http://localhost:8081/api/products/search?keyword=芒果"
```

### 6.3 分类接口

```bash
curl -s http://localhost:8081/api/categories
```

### 6.4 购物车接口

```bash
# 获取购物车 (userId=2 是 user)
curl -s http://localhost:8081/api/cart/2 \
  -H "Authorization: Bearer $TOKEN"

# 加购
curl -s -X POST "http://localhost:8081/api/cart/2/add?productId=1&quantity=2" \
  -H "Authorization: Bearer $TOKEN"
```

### 6.5 下单接口 (Redis + Lua 防超卖 + RabbitMQ)

```bash
# 从购物车创建订单 (自动触发 Redis Lua 扣减 + RabbitMQ 消息)
curl -s -X POST "http://localhost:8081/api/orders/2/create?customerNotes=少糖" \
  -H "Authorization: Bearer $TOKEN"

# 查看订单
curl -s http://localhost:8081/api/orders/user/2 \
  -H "Authorization: Bearer $TOKEN"
```

### 6.6 管理后台接口

```bash
# 数据大盘
curl -s http://localhost:8081/api/admin/stats \
  -H "Authorization: Bearer $TOKEN"

# 销售排行榜
curl -s http://localhost:8081/api/admin/stats/sales-ranking-formatted \
  -H "Authorization: Bearer $TOKEN"

# 用户列表
curl -s http://localhost:8081/api/admin/users \
  -H "Authorization: Bearer $TOKEN"
```

### 6.7 Redis 库存验证

```bash
# 查看 Redis 中的库存
docker exec rui-redis redis-cli KEYS "inventory:product:*"

# 查看某个产品的库存
docker exec rui-redis redis-cli GET "inventory:product:1"
```

### 6.8 RabbitMQ 消息验证

访问 RabbitMQ 管理界面 http://localhost:15672，在 Queues 选项卡中查看:
- `rui.order.queue` — 订单处理队列
- `rui.order.dlx.queue` — 死信队列

---

## 七、故障排查

| 症状 | 原因 | 解决 |
|------|------|------|
| `Communications link failure` | MySQL 未就绪 | `docker compose ps` 确认 healthy |
| `Access denied for user` | 密码不匹配 | 检查 docker-compose.yml 和 application-dev.yml |
| 登录密码错误 | init.sql 不再创建用户 | 查看后端日志确认 UserService 种子数据 |
| 购物车为空异常 | 未先加购 | 先调用 `/api/cart/{userId}/add` |
| 订单创建失败 | Redis 库存未初始化 | 重启后端，StockInitializer 自动初始化 |
| `ERR Error running script` | Lua 脚本加载失败 | 确认 `resources/lua/deduct_stock.lua` 存在 |
| RabbitMQ 连接失败 | RabbitMQ 未启动 | `docker compose up -d` |
| AI 服务无响应 | DeepSeek API Key 未配置 | 编辑 `ai-service/.env` |
| 前端口 3000 被占 | 旧进程未关闭 | `netstat -ano \| findstr 3000` 然后 `taskkill` |
| 405 Method Not Allowed | 浏览器 GET 访问 POST 接口 | 用 curl 或前端页面访问 |

---

## 八、停止服务

```bash
# 停止所有 Docker 容器 (保留数据卷)
cd docker && docker compose stop

# 完全清除 (含数据库数据)
cd docker && docker compose down -v

# 停止前端: Ctrl+C 在终端
# 停止后端: IntelliJ IDEA 中 Stop 按钮
# 停止 AI 服务: Ctrl+C 在终端
```

---

## 九、架构概览

```
┌─────────────────────────────────────────────────────────────┐
│                     Nginx (后续)                              │
│              :80 → frontend :3000, API :8081                 │
└─────────────────────────────────────────────────────────────┘
        │                    │                    │
        ▼                    ▼                    ▼
┌───────────────┐  ┌─────────────────┐  ┌──────────────┐
│   Next.js     │  │  Spring Boot    │  │  FastAPI     │
│   :3000       │  │  :8081          │  │  :8000       │
│               │  │                 │  │              │
│ • 毛玻璃 UI   │  │ • JWT 认证      │  │ • LangChain  │
│ • Zustand     │  │ • BCrypt 加密   │  │ • DeepSeek   │
│ • Axios 拦截  │  │ • HikariCP 连接 │  │ • QWeather   │
│ • shadcn/ui   │  │ • Redis + Lua   │  │ • Redis 记忆 │
│               │  │ • RabbitMQ      │  │              │
└───────────────┘  └────────┬───────┬┘  └──────┬───────┘
                            │       │            │
                ┌───────────┘       └─────┐      │
                ▼                         ▼      ▼
        ┌──────────┐          ┌──────────────┐   │
        │  MySQL   │          │    Redis     │◄──┘
        │  :3307   │          │    :6379     │
        └──────────┘          └──────────────┘
                                      │
                              ┌──────────────┐
                              │  RabbitMQ    │
                              │  :5672       │
                              │  DLX + TTL   │
                              └──────────────┘
```

### 下单流程

```
用户点击下单
  │
  ▼
OrderService.createOrderFromCart()
  │
  ├─[1] Redis Lua 原子库存预扣减  ← InventoryService.deductStock()
  │     └─ 库存不足 → 回滚已扣减 → 返回错误
  │
  ├─[2] OrderRepository.save()    ← 同步持久化订单
  │
  ├─[3] OrderMessageProducer.send()  ← 异步发送 RabbitMQ
  │     └─ 60s TTL → DLX (死信队列) → 恢复库存
  │
  └─[4] CartService.clearCart()    ← 清空购物车

RabbitMQ Consumer:
  └─ OrderMessageConsumer.handleOrderMessage()
     └─ 幂等检查 → 补充处理 (短信/统计)
```
