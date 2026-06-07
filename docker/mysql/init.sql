-- ============================================================
-- Rui Tea Shop — 基础数据库初始化脚本
-- 说明：此脚本由 Docker MySQL 容器首次启动时自动执行。
--       password 字段长度 255 以容纳 BCrypt 哈希 (60 字符 + 余量)。
--       charset 统一 utf8mb4，emoji 图标直接入库。
-- ============================================================

CREATE DATABASE IF NOT EXISTS rui_tea_shop
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE rui_tea_shop;

-- ============================================================
-- 用户表
-- password: BCrypt 编码后固定 60 字符，设 255 以兼容未来算法升级。
-- role: USER | ADMIN，配合 Spring Security 角色鉴权。
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)   NOT NULL,
    password    VARCHAR(255)  NOT NULL COMMENT 'BCrypt hashed, 60 chars typical, 255 for future-proof',
    email       VARCHAR(100)  DEFAULT NULL,
    role        VARCHAR(20)   NOT NULL DEFAULT 'USER' COMMENT 'USER | ADMIN',
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 商品分类表
-- ============================================================
CREATE TABLE IF NOT EXISTS categories (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(50)  NOT NULL,
    display_name VARCHAR(100) NOT NULL,
    icon         VARCHAR(10)  DEFAULT NULL COMMENT 'emoji icon',
    description  TEXT         DEFAULT NULL,
    sort_order   INT          NOT NULL DEFAULT 0,
    is_active    TINYINT(1)   NOT NULL DEFAULT 1,
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 商品表
-- allergens: JSON 数组，如 ["牛奶","花生"]，用于 RAG 过敏原检索。
-- nutrition: JSON 对象，如 {"calories":320,"caffeine":true}。
-- ============================================================
CREATE TABLE IF NOT EXISTS products (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(100)   NOT NULL,
    description  TEXT           DEFAULT NULL,
    price        DECIMAL(10,2)  NOT NULL,
    category_id  BIGINT         DEFAULT NULL,
    category     VARCHAR(50)    NOT NULL,
    image_url    VARCHAR(500)   DEFAULT NULL,
    emoji        VARCHAR(10)    DEFAULT NULL,
    tags         VARCHAR(500)   DEFAULT NULL,
    allergens    VARCHAR(500)   DEFAULT NULL COMMENT '["牛奶","花生","麸质"]',
    nutrition    VARCHAR(500)   DEFAULT NULL COMMENT '{"calories":320,"caffeine":false}',
    is_available TINYINT(1)     NOT NULL DEFAULT 1,
    is_seasonal  TINYINT(1)     NOT NULL DEFAULT 0,
    season_tag   VARCHAR(20)    DEFAULT NULL,
    sort_order   INT            NOT NULL DEFAULT 0,
    created_at   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category_id),
    INDEX idx_available (is_available),
    INDEX idx_seasonal (is_seasonal, season_tag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 库存表 — 独立于 product，支持 Redis 预扣 + 异步落库
-- locked_stock: 已预扣但未最终确认的数量
-- ============================================================
CREATE TABLE IF NOT EXISTS inventory (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id      BIGINT        NOT NULL,
    total_stock     INT           NOT NULL DEFAULT 0,
    locked_stock    INT           NOT NULL DEFAULT 0 COMMENT '预扣未确认',
    available_stock INT GENERATED ALWAYS AS (total_stock - locked_stock) STORED,
    safety_stock    INT           NOT NULL DEFAULT 10 COMMENT '安全库存阈值',
    updated_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 订单表
-- status: PENDING -> PAID -> PREPARING -> COMPLETED (-> CANCELLED)
-- ============================================================
CREATE TABLE IF NOT EXISTS orders (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number    VARCHAR(32)   NOT NULL,
    user_id         BIGINT        NOT NULL,
    total_price     DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    status          VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
    payment_method  VARCHAR(20)   DEFAULT NULL,
    remark          TEXT          DEFAULT NULL,
    weather_snapshot JSON         DEFAULT NULL,
    created_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_order_number (order_number),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 订单明细表
-- ============================================================
CREATE TABLE IF NOT EXISTS order_items (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id     BIGINT        NOT NULL,
    product_id   BIGINT        NOT NULL,
    quantity     INT           NOT NULL DEFAULT 1,
    unit_price   DECIMAL(10,2) NOT NULL,
    cup_size     VARCHAR(10)   DEFAULT '中杯',
    sugar_level  VARCHAR(10)   DEFAULT '五分',
    ice_level    VARCHAR(10)   DEFAULT '正常冰',
    toppings     JSON          DEFAULT NULL,
    INDEX idx_order (order_id),
    INDEX idx_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 购物车表 — 每个用户一个活跃购物车
-- ============================================================
CREATE TABLE IF NOT EXISTS carts (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT        NOT NULL,
    total_price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    updated_at DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS cart_items (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    cart_id    BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity   INT    NOT NULL DEFAULT 1,
    INDEX idx_cart (cart_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 初始化种子数据：商品分类
-- 注：默认用户由 UserService.initDefaultUsers() 创建（BCrypt 加密密码）
--     admin/admin123, user/123456, testuser/123456
-- ============================================================
INSERT IGNORE INTO categories (id, name, display_name, icon, description, sort_order, is_active) VALUES
(1, 'classic',  '经典系列', '🧋', '经典系列，包含多种口味选择', 1, 1),
(2, 'fruit',    '果茶系列', '🍹', '果茶系列，包含多种口味选择', 2, 1),
(3, 'tea',      '茶饮系列', '🍵', '茶饮系列，包含多种口味选择', 3, 1),
(4, 'premium',  '特色系列', '🌟', '特色系列，包含多种口味选择', 4, 1),
(5, 'coffee',   '咖啡系列', '☕', '咖啡系列，包含多种口味选择', 5, 1),
(6, 'hot',      '热饮系列', '🔥', '热饮系列，包含多种口味选择', 6, 1),
(7, 'special',  '特调系列', '🎯', '特调系列，包含多种口味选择', 7, 1);
