-- Ecommerce Database Schema

CREATE DATABASE IF NOT EXISTS ecommerce DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ecommerce;

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    avatar VARCHAR(255),
    email VARCHAR(100),
    phone VARCHAR(20),
    status TINYINT DEFAULT 1,
    role VARCHAR(20) DEFAULT 'user',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Addresses Table
CREATE TABLE IF NOT EXISTS addresses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    receiver VARCHAR(50) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    province VARCHAR(50),
    city VARCHAR(50),
    district VARCHAR(50),
    detail_address VARCHAR(255) NOT NULL,
    is_default TINYINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
);

-- Categories Table
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    parent_id BIGINT DEFAULT 0,
    name VARCHAR(50) NOT NULL,
    level TINYINT DEFAULT 1,
    icon VARCHAR(255),
    sort_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Products Table
CREATE TABLE IF NOT EXISTS products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_id BIGINT NOT NULL,
    name VARCHAR(200) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    original_price DECIMAL(10,2),
    stock INT DEFAULT 0,
    sales_count INT DEFAULT 0,
    image VARCHAR(500),
    images TEXT,
    description TEXT,
    is_featured TINYINT DEFAULT 0,
    is_active TINYINT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category_id (category_id),
    INDEX idx_is_featured (is_featured),
    INDEX idx_is_active (is_active)
);

-- Cart Items Table
CREATE TABLE IF NOT EXISTS cart_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT DEFAULT 1,
    selected TINYINT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_product (user_id, product_id),
    INDEX idx_user_id (user_id)
);

-- Orders Table
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(64) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    pay_amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) DEFAULT 'pending_payment',
    address_id BIGINT,
    receiver VARCHAR(50),
    phone VARCHAR(20),
    shipping_address VARCHAR(500),
    logistics_no VARCHAR(100),
    pay_time TIMESTAMP NULL,
    ship_time TIMESTAMP NULL,
    receive_time TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_order_no (order_no),
    INDEX idx_status (status)
);

-- Order Items Table
CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name VARCHAR(200),
    product_image VARCHAR(500),
    price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL,
    reviewed TINYINT DEFAULT 0,
    review TEXT,
    review_time TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_order_id (order_id),
    INDEX idx_product_id (product_id)
);

-- Insert Initial Data
-- Categories
INSERT INTO categories (id, parent_id, name, level, icon, sort_order) VALUES
(1, 0, 'Electronics', 1, 'Phone', 1),
(2, 0, 'Clothing', 1, 'Clothes', 2),
(3, 0, 'Food', 1, 'Food', 3),
(4, 1, 'Smartphones', 2, NULL, 1),
(5, 1, 'Laptops', 2, NULL, 2),
(6, 2, 'Men', 2, NULL, 1),
(7, 2, 'Women', 2, NULL, 2);

-- Users (password is 123456, BCrypt encrypted)
INSERT INTO users (id, username, password, nickname, email, phone, role, status) VALUES
(1, 'admin', '$2a$10$wrBO4w7ZG5aRcjxJSp5TR.W1YH1qmz5LfTuo//1wRFbgukJLuXK8u', 'Admin', 'admin@example.com', NULL, 'admin', 1),
(2, 'user1', '$2a$10$wrBO4w7ZG5aRcjxJSp5TR.W1YH1qmz5LfTuo//1wRFbgukJLuXK8u', 'Test User', 'user1@example.com', '13800138000', 'user', 1);

-- Products
INSERT INTO products (id, category_id, name, price, original_price, stock, sales_count, image, description, is_featured, is_active) VALUES
(1, 4, 'iPhone 15 Pro', 7999.00, 8999.00, 100, 50, '/images/iphone17.jpg', 'Apple iPhone 15 Pro, 256GB', 1, 1),
(2, 4, 'Huawei Mate 60', 5999.00, 6999.00, 80, 30, '/images/mate60.jpg', 'Huawei Mate 60 Pro', 1, 1),
(3, 5, 'MacBook Pro', 12999.00, 14999.00, 50, 20, '/images/macbook_neo.jpg', 'Apple MacBook Pro 14 inch', 1, 1),
(4, 6, 'Business Shirt', 299.00, 499.00, 200, 100, '/images/shirt.jpg', 'Pure Cotton Business Shirt', 0, 1),
(5, 7, 'Dress', 399.00, 599.00, 150, 80, '/images/skirt.png', 'Fashion Dress', 1, 1),
(6, 3, 'Organic Black Tea', 88.00, 128.00, 300, 200, '/images/redtea.jpg', 'Premium Organic Black Tea', 0, 1),
(7, 3, 'Nuts Gift Box', 168.00, 228.00, 100, 50, '/images/jianguo.jpg', 'Selected Nuts Gift Box', 1, 1);

-- Addresses
INSERT INTO addresses (id, user_id, receiver, phone, province, city, district, detail_address, is_default) VALUES
(1, 2, 'Zhang San', '13800138000', 'Guangdong', 'Guangzhou', 'Tianhe', 'Zhujiang New Town', 1),
(2, 2, 'Li Si', '13900139000', 'Beijing', 'Beijing', 'Chaoyang', 'Jianguo Road 99', 0);
