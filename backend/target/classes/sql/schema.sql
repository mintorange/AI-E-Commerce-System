-- 电商系统数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS ecommerce DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ecommerce;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(加密存储)',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像URL',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    status TINYINT DEFAULT 1 COMMENT '状态: 1正常 0禁用',
    role VARCHAR(20) DEFAULT 'user' COMMENT '角色: user/admin',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 收货地址表
CREATE TABLE IF NOT EXISTS addresses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '地址ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    receiver VARCHAR(50) NOT NULL COMMENT '收货人',
    phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    province VARCHAR(50) COMMENT '省份',
    city VARCHAR(50) COMMENT '城市',
    district VARCHAR(50) COMMENT '区/县',
    detail_address VARCHAR(255) NOT NULL COMMENT '详细地址',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认: 1是 0否',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';

-- 3. 商品分类表
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID, 0表示一级分类',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    level TINYINT DEFAULT 1 COMMENT '层级: 1一级 2二级',
    icon VARCHAR(255) COMMENT '分类图标',
    sort_order INT DEFAULT 0 COMMENT '排序',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 4. 商品表
CREATE TABLE IF NOT EXISTS products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    name VARCHAR(200) NOT NULL COMMENT '商品名称',
    price DECIMAL(10,2) NOT NULL COMMENT '价格',
    original_price DECIMAL(10,2) COMMENT '原价',
    stock INT DEFAULT 0 COMMENT '库存',
    sales_count INT DEFAULT 0 COMMENT '销量',
    image VARCHAR(500) COMMENT '主图',
    images TEXT COMMENT '轮播图(JSON数组)',
    description TEXT COMMENT '商品详情',
    is_featured TINYINT DEFAULT 0 COMMENT '是否首页推荐: 1是 0否',
    is_active TINYINT DEFAULT 1 COMMENT '是否上架: 1是 0否',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category_id (category_id),
    INDEX idx_is_featured (is_featured),
    INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 5. 购物车表
CREATE TABLE IF NOT EXISTS cart_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '购物车ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    quantity INT DEFAULT 1 COMMENT '数量',
    selected TINYINT DEFAULT 1 COMMENT '是否选中: 1是 0否',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user_product (user_id, product_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- 6. 订单表
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(64) NOT NULL UNIQUE COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    pay_amount DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    status VARCHAR(20) DEFAULT 'pending_payment' COMMENT '订单状态: pending_payment待付款, paid已付款, pending_ship待发货, shipped已发货, completed已完成, cancelled已取消',
    address_id BIGINT COMMENT '收货地址ID',
    receiver VARCHAR(50) COMMENT '收货人',
    phone VARCHAR(20) COMMENT '联系电话',
    shipping_address VARCHAR(500) COMMENT '收货地址',
    logistics_no VARCHAR(100) COMMENT '物流单号',
    pay_time TIMESTAMP NULL COMMENT '支付时间',
    ship_time TIMESTAMP NULL COMMENT '发货时间',
    receive_time TIMESTAMP NULL COMMENT '收货时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_order_no (order_no),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 7. 订单商品表
CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单商品ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_name VARCHAR(200) COMMENT '商品名称(冗余)',
    product_image VARCHAR(500) COMMENT '商品图片(冗余)',
    price DECIMAL(10,2) NOT NULL COMMENT '购买单价',
    quantity INT NOT NULL COMMENT '购买数量',
    reviewed TINYINT DEFAULT 0 COMMENT '是否评价: 1是 0否',
    review TEXT COMMENT '评价内容',
    review_time TIMESTAMP NULL COMMENT '评价时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_order_id (order_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单商品表';

-- 插入初始数据
-- 分类数据
INSERT INTO categories (id, parent_id, name, level, icon, sort_order) VALUES
(1, 0, '电子产品', 1, 'Phone', 1),
(2, 0, '服装', 1, 'Clothes', 2),
(3, 0, '食品', 1, 'Food', 3),
(4, 1, '手机', 2, NULL, 1),
(5, 1, '电脑', 2, NULL, 2),
(6, 2, '男装', 2, NULL, 1),
(7, 2, '女装', 2, NULL, 2);

-- 用户数据 (密码都是123456的BCrypt加密)
INSERT INTO users (id, username, password, nickname, email, phone, role, status) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '管理员', 'admin@example.com', NULL, 'admin', 1),
(2, 'user1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '测试用户', 'user1@example.com', '13800138000', 'user', 1);

-- 商品数据
INSERT INTO products (id, category_id, name, price, original_price, stock, sales_count, image, description, is_featured, is_active) VALUES
(1, 4, 'iPhone 15 Pro', 7999.00, 8999.00, 100, 50, '/images/iphone17.jpg', 'Apple iPhone 15 Pro, 256GB', 1, 1),
(2, 4, '华为 Mate 60', 5999.00, 6999.00, 80, 30, '/images/mate60.jpg', '华为 Mate 60 Pro', 1, 1),
(3, 5, 'MacBook Pro', 12999.00, 14999.00, 50, 20, '/images/macbook_neo.jpg', 'Apple MacBook Pro 14寸', 1, 1),
(4, 6, '商务衬衫', 299.00, 499.00, 200, 100, '/images/shirt.jpg', '纯棉商务衬衫', 0, 1),
(5, 7, '连衣裙', 399.00, 599.00, 150, 80, '/images/skirt.png', '时尚连衣裙', 1, 1),
(6, 3, '有机红茶', 88.00, 128.00, 300, 200, '/images/redtea.jpg', '优质有机红茶', 0, 1),
(7, 3, '坚果礼盒', 168.00, 228.00, 100, 50, '/images/jianguo.jpg', '精选坚果礼盒', 1, 1);

-- 地址数据
INSERT INTO addresses (id, user_id, receiver, phone, province, city, district, detail_address, is_default) VALUES
(1, 2, '张三', '13800138000', '广东省', '广州市', '天河区', '珠江新城花城大道88号', 1),
(2, 2, '李四', '13900139000', '北京市', '北京市', '朝阳区', '建国路99号', 0);
