# 🧋 瑞茶 Rui Tea Shop — 智能奶茶点餐系统

> **Spring Boot 2.7 + Vue 3 + FastAPI + DeepSeek AI**  
> 大学生期末实训项目 · 全栈点餐系统 · 含 AI 推荐、口味基因雷达图、数字贴纸手账本

---

## 📋 项目概览

瑞茶（Rui Tea）是一个功能完整的奶茶在线点餐系统，包含三大核心模块：

| 模块 | 技术栈 | 端口 | 说明 |
|---|---|---|---|
| **后端服务** | Spring Boot 2.7 + MyBatis-Plus 3.5 + MySQL 8.0 + Redis 7.2 | `8081` | 用户认证、商品管理、购物车、订单、口味画像分析 |
| **前端界面** | Vue 3 + Vite 5 + Element Plus + ECharts + Tailwind CSS | `3000` | 菜单浏览、购物车、AI 对话、个人口味档案、贴纸收集 |
| **AI 服务** | Python FastAPI + DeepSeek + QWeather | `8000` | 智能奶茶推荐、多轮对话、天气感知推荐 |

### ✨ 亮点功能

- **🤖 AI 智能推荐** — 基于 DeepSeek 大模型，支持多轮对话记忆、天气感知、时令推荐，推荐结果可一键加入购物车
- **🧬 口味基因雷达图** — 8 维口味分析（果茶控、嗜甜度、清爽养生、奶茶星人、咖啡因需求、尝鲜指数、暖饮偏好、特调猎奇）
- **🎨 动态主题切换** — 根据口味画像自动切换 5 种 UI 主题（焦糖暖阳 / 抹茶清风 / 摩卡醇香 / 莓果甜心 / 落日探索）
- **🃏 数字手账本** — 8 款品牌原创贴纸，达成特定口味条件自动掉落，CSS3 翻转动画解锁
- **🛒 自定义点单** — 杯型、糖度、冰度、加料自由组合

---

## 🏗️ 系统架构

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│   Vue 3      │────▶│  Spring Boot │────▶│    MySQL     │
│   Frontend   │◀────│   Backend    │◀────│    (3307)    │
│   (3000)     │     │   (8081)     │     └──────────────┘
└──────────────┘     └──────┬───────┘     ┌──────────────┐
                            │             │    Redis     │
                            │────────────▶│    (6379)    │
                            │             └──────────────┘
                            │             ┌──────────────┐
                            │             │   FastAPI    │
                            └────────────▶│  AI Service  │
                                          │   (8000)     │
                                          └──────┬───────┘
                                                 │
                                          ┌──────▼───────┐
                                          │   DeepSeek   │
                                          │   API +      │
                                          │   QWeather   │
                                          └──────────────┘
```

---

## 🚀 快速启动

### 环境要求

| 工具 | 最低版本 | 说明 |
|---|---|---|
| **JDK** | 17+ | 后端编译运行 |
| **Maven** | 3.8+ | 后端依赖管理（项目已含 Maven Wrapper） |
| **Node.js** | 18+ | 前端构建 |
| **Python** | 3.11+ | AI 服务 |
| **Docker** | 24+ | MySQL + Redis 容器 |

### 第一步：启动基础服务（MySQL + Redis）

```bash
# 进入 docker 目录
cd docker

# 启动 MySQL 8.0 + Redis 7.2 + RabbitMQ（可选）
docker compose up -d

# 验证服务状态
docker ps
# 应看到 rui-mysql、rui-redis 两个容器在运行
```

MySQL 对外暴露端口 `3307`，数据库名 `rui_tea_shop`，root 密码 `root123456`。  
首次启动会自动执行 `docker/mysql/init.sql` 创建表结构。

### 第二步：启动后端服务（Spring Boot）

```bash
cd backend

# 方式一：使用 Maven Wrapper（推荐，无需安装 Maven）
# Windows:
mvnw.cmd spring-boot:run
# macOS/Linux:
./mvnw spring-boot:run

# 方式二：先用 Maven 打包再运行
mvnw.cmd package -DskipTests       # 打包
java -jar target/rui-tea-shop-2.0.0.jar   # 运行
```

> 首次启动会自动初始化 7 个商品分类 + 69 款茶饮数据到数据库，并同步 Redis 库存。

后端启动成功标志：
```
Started AuthApplication in X.X seconds
Rui Tea Shop 数据初始化完成
```

### 第三步：启动 AI 服务（Python FastAPI）

```bash
cd ai-service

# 创建虚拟环境（仅首次）
python -m venv venv

# 激活虚拟环境
# Windows:
venv\Scripts\activate
# macOS/Linux:
source venv/bin/activate

# 安装依赖
pip install -r requirements.txt

# 配置环境变量
cp .env.example .env
# 编辑 .env，填入你的 DeepSeek API Key 和 QWeather API Key（可选）

# 启动服务
uvicorn main:app --host 0.0.0.0 --port 8000 --reload
```

AI 服务启动成功标志：
```
Uvicorn running on http://0.0.0.0:8000
```

### 第四步：启动前端（Vue 3 + Vite）

```bash
cd frontend

# 安装依赖（仅首次）
npm install

# 启动开发服务器
npm run dev
```

前端启动成功标志：
```
VITE v5.x.x  ready in xxx ms
➜  Local:   http://localhost:3000/
```

### 第五步：打开浏览器

访问 **http://localhost:3000**

1. 点击注册新账号
2. 登录后浏览 69 款茶饮菜单
3. 点击右下角 💬 图标与 AI 对话，获取推荐
4. 点击用户名头像进入「个人口味档案」查看雷达图和贴纸手账本

---

## 📁 项目结构

```
Rui-main/
├── backend/                     # Spring Boot 后端
│   ├── src/main/java/com/auth/
│   │   ├── controller/          # REST 控制器
│   │   │   ├── AuthController.java        # 登录/注册
│   │   │   ├── ProductController.java     # 商品浏览/搜索
│   │   │   ├── CartController.java        # 购物车
│   │   │   ├── OrderController.java       # 订单
│   │   │   ├── AIController.java          # AI 对话代理
│   │   │   ├── AdminController.java       # 管理后台
│   │   │   ├── CategoryController.java    # 分类
│   │   │   └── TasteProfileController.java # 口味画像
│   │   ├── service/             # 业务逻辑层
│   │   ├── entity/              # 数据库实体
│   │   ├── dto/                 # 数据传输对象
│   │   ├── mapper/              # MyBatis-Plus Mapper
│   │   └── config/              # Spring Security / Redis 配置
│   ├── src/main/resources/
│   │   ├── application.yml      # 主配置
│   │   ├── application-dev.yml  # 开发环境配置
│   │   └── lua/                 # Redis Lua 脚本（原子库存扣减）
│   └── pom.xml                  # Maven 依赖
│
├── frontend/                    # Vue 3 前端
│   ├── src/
│   │   ├── views/
│   │   │   ├── Menu.vue         # 菜单主页（三栏布局）
│   │   │   ├── Profile.vue      # 个人口味档案（雷达图+贴纸）
│   │   │   ├── Dashboard.vue    # 管理后台
│   │   │   └── Login.vue        # 登录/注册
│   │   ├── components/
│   │   │   └── ChatWidget.vue   # AI 对话浮窗
│   │   ├── stores/              # Pinia 状态管理
│   │   │   ├── auth.js          # 认证状态
│   │   │   └── cart.js          # 购物车状态
│   │   ├── api/index.js         # API 封装（Axios）
│   │   └── router/index.js      # 路由配置
│   ├── vite.config.js           # Vite 配置 + API 代理
│   └── package.json
│
├── ai-service/                  # Python AI 服务
│   ├── main.py                  # FastAPI 路由
│   ├── config.py                # 配置读取
│   ├── agent/
│   │   └── tea_agent.py         # DeepSeek 对话 Agent
│   ├── tools/
│   │   └── qweather.py          # 天气查询工具
│   ├── requirements.txt
│   └── .env.example
│
├── docker/                      # Docker 编排
│   ├── docker-compose.yml       # MySQL + Redis + RabbitMQ
│   └── mysql/
│       ├── init.sql             # 数据库初始化 DDL
│       └── my.cnf               # MySQL 配置
│
└── docs/                        # 设计文档
```

---

## 🔑 环境变量配置

### 后端 (`backend/.env` — 可选，有默认值)

| 变量 | 默认值 | 说明 |
|---|---|---|
| `MYSQL_USER` | `root` | 数据库用户名 |
| `MYSQL_PASSWORD` | `root123456` | 数据库密码 |
| `REDIS_HOST` | `localhost` | Redis 地址 |
| `REDIS_PORT` | `6379` | Redis 端口 |
| `JWT_SECRET` | 开发默认值 | JWT 签名密钥（生产务必更换） |
| `JWT_EXPIRATION` | `86400000` | Token 有效期（毫秒） |

### AI 服务 (`ai-service/.env` — 必填)

| 变量 | 说明 |
|---|---|
| `OPENAI_API_KEY` | DeepSeek API Key（`sk-xxx`） |
| `OPENAI_BASE_URL` | `https://api.deepseek.com/v1` |
| `OPENAI_MODEL` | `deepseek-chat` |
| `QWEATHER_API_KEY` | 和风天气 API Key（可选，无 Key 会用模拟数据） |

---

## 🛠️ 常用命令

```bash
# === Docker ===
docker compose -f docker/docker-compose.yml up -d    # 启动数据库
docker compose -f docker/docker-compose.yml down     # 停止
docker compose -f docker/docker-compose.yml logs -f  # 查看日志

# === 后端 ===
cd backend
./mvnw spring-boot:run              # 开发运行
./mvnw test                          # 运行测试
./mvnw package -DskipTests          # 打包 JAR

# === 前端 ===
cd frontend
npm run dev                          # 开发服务器（HMR）
npm run build                        # 生产构建
npm run preview                      # 预览生产构建

# === AI 服务 ===
cd ai-service
uvicorn main:app --port 8000 --reload   # 开发运行
```

---

## 📡 API 接口一览

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/auth/register` | 用户注册 |
| POST | `/api/auth/login` | 用户登录 |
| GET | `/api/products` | 分页获取商品 |
| GET | `/api/products/category/{name}` | 按分类获取 |
| GET | `/api/products/search?keyword=` | 搜索商品 |
| GET | `/api/cart/{userId}` | 获取购物车 |
| POST | `/api/cart/{userId}/add` | 添加到购物车 |
| PUT | `/api/cart/{userId}/update` | 更新数量 |
| DELETE | `/api/cart/{userId}/remove` | 移除商品 |
| DELETE | `/api/cart/{userId}/clear` | 清空购物车 |
| POST | `/api/orders/{userId}/create` | 创建订单 |
| GET | `/api/orders/user/{userId}` | 查看订单历史 |
| GET | `/api/user/{userId}/taste-profile` | 口味画像分析 |
| POST | `/api/ai/chat` | AI 对话 |
| POST | `/api/ai/recommend` | AI 推荐 |
| GET | `/api/admin/stats` | 管理后台统计 |
| GET | `/api/categories` | 获取分类列表 |

---

## 🎓 项目特色（答辩亮点）

1. **全栈分离架构** — 前后端分离 + 独立 AI 微服务，体现微服务设计思想
2. **真实 AI 集成** — DeepSeek 大模型多轮对话，Redis 会话记忆，天气 API 联动
3. **数据可视化** — ECharts 雷达图，CSS3 动态主题，贴纸翻转动画
4. **高并发考虑** — Redis Lua 原子库存扣减、连接池调优
5. **完善的业务闭环** — 注册→浏览→AI推荐→自定义点单→购物车→下单→口味画像更新

---

## 📄 License

本项目为大学期末实训作品，仅供学习交流使用。
