# 电商系统设计文档

## 1. 系统概述

### 1.1 项目背景
本项目是一个面向消费者的电子商务平台系统，包含用户端（面向消费者）和后台管理端（面向管理员）两大子系统。用户端提供商品浏览、购物车、订单购买等核心电商功能；后台管理端提供商品管理、订单管理、用户管理等运营管理功能。

### 1.2 系统架构
```
┌─────────────────────────────────────────────────────────────┐
│                      前端应用层                              │
│  ┌─────────────────────┐      ┌─────────────────────────┐   │
│  │    用户端 (Vue3)    │      │   后台管理端 (Vue3)      │   │
│  │   消费者购物平台    │      │    管理员运营后台         │   │
│  └─────────────────────┘      └─────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                              │
┌─────────────────────────────────────────────────────────────┐
│                      API服务层 (Node.js + Express)          │
│  ┌─────────────────────────────────────────────────────────┐│
│  │              RESTful API (内存数据库)                    ││
│  └─────────────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────────────┘
```

### 1.3 技术选型

| 层级 | 技术栈 | 版本 |
|------|--------|------|
| 前端框架 | Vue3 | 3.4+ |
| UI组件库 | Element Plus | 2.5+ |
| 构建工具 | Vite | 5.0+ |
| 后端框架 | Node.js + Express | 18+ |
| 数据存储 | 内存数据库 | - |
| 认证 | JWT Token | 9.0+ |

> **注意：** 当前系统使用内存数据库（Node.js对象），数据存储在内存中。重启服务器后数据会重置。如需持久化存储，可使用项目中的Spring Boot + MyBatis-Plus版本。

---

## 2. 数据结构说明

### 2.1 数据库ER图

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│    users     │     │  categories  │     │   products   │
├──────────────┤     ├──────────────┤     ├──────────────┤
│ id (PK)      │◄───>│ parent_id    │◄───>│ category_id  │
│ username     │     │ name         │     │ name         │
│ password     │     │ level        │     │ price        │
│ nickname     │     │ icon         │     │ stock        │
│ avatar       │     │ sort_order   │     │ image        │
│ email        │     └──────────────┘     │ description  │
│ phone        │            │              │ is_featured │
│ status       │            │              │ is_active   │
│ created_at   │            │              │ created_at  │
└──────────────┘            │              └──────────────┘
       │                   │                    │
       │            ┌──────┴──────┐              │
       │            │             │              │
       ▼            ▼             ▼              ▼
┌──────────────┐ ┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│addresses     │ │  cart_items  │ │   orders     │ │ order_items  │
├──────────────┤ ├──────────────┤ ├──────────────┤ ├──────────────┤
│ id (PK)      │ │ id (PK)      │ │ id (PK)      │ │ id (PK)      │
│ user_id (FK) │ │ user_id (FK) │ │ user_id (FK) │ │ order_id(FK) │
│ receiver     │ │ product_id   │ │ order_no     │ │ product_id   │
│ phone        │ │ quantity     │ │ total_amount │ │ price        │
│ address      │ │ selected     │ │ status       │ │ quantity     │
│ is_default   │ │ created_at   │ │ address_id   │ │ reviewed     │
│ created_at   │ └──────────────┘ │ logistics_no │ │ review       │
└──────────────┘                   │ created_at   │ │ created_at   │
                                   └──────────────┘ └──────────────┘
```

### 2.2 数据表结构

#### 2.2.1 用户表 (users)
```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(加密存储)',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像URL',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    status TINYINT DEFAULT 1 COMMENT '状态: 1正常 0禁用',
    role VARCHAR(20) DEFAULT 'user' COMMENT '角色: user/admin',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '用户表';
```

#### 2.2.2 收货地址表 (addresses)
```sql
CREATE TABLE addresses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    receiver VARCHAR(50) NOT NULL COMMENT '收货人',
    phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    province VARCHAR(50) COMMENT '省份',
    city VARCHAR(50) COMMENT '城市',
    district VARCHAR(50) COMMENT '区/县',
    detail_address VARCHAR(255) NOT NULL COMMENT '详细地址',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认: 1是 0否',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) COMMENT '收货地址表';
```

#### 2.2.3 商品分类表 (categories)
```sql
CREATE TABLE categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID, 0表示一级分类',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    level TINYINT DEFAULT 1 COMMENT '层级: 1一级 2二级',
    icon VARCHAR(255) COMMENT '分类图标',
    sort_order INT DEFAULT 0 COMMENT '排序',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '商品分类表';
```

#### 2.2.4 商品表 (products)
```sql
CREATE TABLE products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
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
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id)
) COMMENT '商品表';
```

#### 2.2.5 购物车表 (cart_items)
```sql
CREATE TABLE cart_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    quantity INT DEFAULT 1 COMMENT '数量',
    selected TINYINT DEFAULT 1 COMMENT '是否选中: 1是 0否',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_product (user_id, product_id)
) COMMENT '购物车表';
```

#### 2.2.6 订单表 (orders)
```sql
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(64) NOT NULL UNIQUE COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    pay_amount DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    status VARCHAR(20) DEFAULT 'pending_payment' COMMENT '订单状态',
    address_id BIGINT COMMENT '收货地址ID',
    receiver VARCHAR(50) COMMENT '收货人',
    phone VARCHAR(20) COMMENT '联系电话',
    shipping_address VARCHAR(500) COMMENT '收货地址',
    logistics_no VARCHAR(100) COMMENT '物流单号',
    pay_time TIMESTAMP COMMENT '支付时间',
    ship_time TIMESTAMP COMMENT '发货时间',
    receive_time TIMESTAMP COMMENT '收货时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (address_id) REFERENCES addresses(id)
) COMMENT '订单表';
```

#### 2.2.7 订单商品表 (order_items)
```sql
CREATE TABLE order_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL COMMENT '订单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_name VARCHAR(200) COMMENT '商品名称(冗余)',
    product_image VARCHAR(500) COMMENT '商品图片(冗余)',
    price DECIMAL(10,2) NOT NULL COMMENT '购买单价',
    quantity INT NOT NULL COMMENT '购买数量',
    reviewed TINYINT DEFAULT 0 COMMENT '是否评价: 1是 0否',
    review TEXT COMMENT '评价内容',
    review_time TIMESTAMP COMMENT '评价时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id)
) COMMENT '订单商品表';
```

---

## 3. 功能模块设计

### 3.1 用户端功能

#### 3.1.1 用户认证模块
| 功能 | 描述 | API |
|------|------|-----|
| 用户注册 | 账号密码注册 | POST /api/auth/register |
| 用户登录 | 账号密码登录 | POST /api/auth/login |
| 退出登录 | 清除登录状态 | POST /api/auth/logout |
| 获取验证码 | 短信验证码(模拟) | GET /api/auth/captcha |

#### 3.1.2 个人信息模块
| 功能 | 描述 | API |
|------|------|-----|
| 获取个人信息 | 获取当前用户信息 | GET /api/user/profile |
| 修改个人信息 | 修改昵称、头像等 | PUT /api/user/profile |
| 修改密码 | 修改登录密码 | PUT /api/user/password |

#### 3.1.3 收货地址模块
| 功能 | 描述 | API |
|------|------|-----|
| 地址列表 | 获取用户所有地址 | GET /api/user/addresses |
| 添加地址 | 新增收货地址 | POST /api/user/addresses |
| 修改地址 | 编辑收货地址 | PUT /api/user/addresses/{id} |
| 删除地址 | 删除收货地址 | DELETE /api/user/addresses/{id} |
| 设置默认地址 | 设为默认收货地址 | PUT /api/user/addresses/{id}/default |

#### 3.1.4 商品浏览模块
| 功能 | 描述 | API |
|------|------|-----|
| 首页轮播商品 | 获取推荐商品列表 | GET /api/products/featured |
| 商品搜索 | 关键词搜索商品 | GET /api/products/search |
| 分类商品 | 获取分类下商品 | GET /api/products/category/{id} |
| 商品详情 | 获取商品详细信息 | GET /api/products/{id} |
| 获取分类 | 获取商品分类树 | GET /api/categories |

#### 3.1.5 购物车模块
| 功能 | 描述 | API |
|------|------|-----|
| 购物车列表 | 获取购物车商品 | GET /api/cart |
| 加入购物车 | 添加商品到购物车 | POST /api/cart |
| 修改数量 | 更改商品数量 | PUT /api/cart/{id} |
| 选中/取消 | 勾选商品 | PUT /api/cart/{id}/select |
| 全选/全不选 | 批量操作 | PUT /api/cart/selectAll |
| 删除商品 | 移出购物车 | DELETE /api/cart/{id} |

#### 3.1.6 订单模块
| 功能 | 描述 | API |
|------|------|-----|
| 确认订单 | 生成订单预览 | POST /api/orders/preview |
| 创建订单 | 提交订单 | POST /api/orders |
| 订单列表 | 获取用户订单 | GET /api/orders |
| 订单详情 | 获取订单详情 | GET /api/orders/{id} |
| 取消订单 | 取消订单 | PUT /api/orders/{id}/cancel |
| 确认收货 | 确认收货 | PUT /api/orders/{id}/receive |
| 商品评价 | 评价商品 | POST /api/orders/{id}/review |

### 3.2 后台管理端功能

#### 3.2.1 系统管理模块
| 功能 | 描述 | API |
|------|------|-----|
| 管理员登录 | 后台登录 | POST /api/admin/login |
| 修改密码 | 修改管理员密码 | PUT /api/admin/password |
| 安全退出 | 管理员退出 | POST /api/admin/logout |

#### 3.2.2 用户管理模块
| 功能 | 描述 | API |
|------|------|-----|
| 用户列表 | 分页获取用户 | GET /api/admin/users |
| 查看详情 | 查看用户信息 | GET /api/admin/users/{id} |
| 冻结/解封 | 更改用户状态 | PUT /api/admin/users/{id}/status |
| 用户订单 | 查看用户订单 | GET /api/admin/users/{id}/orders |

#### 3.2.3 分类管理模块
| 功能 | 描述 | API |
|------|------|-----|
| 分类列表 | 获取分类树 | GET /api/admin/categories |
| 添加分类 | 新增分类 | POST /api/admin/categories |
| 修改分类 | 编辑分类 | PUT /api/admin/categories/{id} |
| 删除分类 | 删除分类 | DELETE /api/admin/categories/{id} |

#### 3.2.4 商品管理模块
| 功能 | 描述 | API |
|------|------|-----|
| 商品列表 | 分页获取商品 | GET /api/admin/products |
| 添加商品 | 新增商品 | POST /api/admin/products |
| 修改商品 | 编辑商品 | PUT /api/admin/products/{id} |
| 删除商品 | 删除商品 | DELETE /api/admin/products/{id} |
| 上架/下架 | 更改商品状态 | PUT /api/admin/products/{id}/status |
| 首页推荐 | 设置首页推荐 | PUT /api/admin/products/{id}/featured |

#### 3.2.5 订单管理模块
| 功能 | 描述 | API |
|------|------|-----|
| 订单列表 | 分页获取订单 | GET /api/admin/orders |
| 订单详情 | 查看订单详情 | GET /api/admin/orders/{id} |
| 发货 | 录入物流发货 | PUT /api/admin/orders/{id}/ship |
| 关闭订单 | 关闭订单 | PUT /api/admin/orders/{id}/close |

---

## 4. 界面设计

### 4.1 用户端页面结构
```
用户端
├── 公共组件
│   ├── 顶部导航栏 (Logo, 搜索框, 购物车, 用户菜单)
│   └── 底部信息栏
├── 首页 (/)
│   ├── 轮播图区域
│   ├── 分类快捷入口
│   └── 推荐商品列表
├── 分类页 (/category)
│   ├── 左侧分类导航
│   └── 右侧商品列表
├── 商品详情页 (/product/:id)
│   ├── 商品主图
│   ├── 商品基本信息
│   └── 商品详情描述
├── 购物车页 (/cart)
│   ├── 商品列表
│   └── 结算区域
├── 确认订单页 (/order/confirm)
│   ├── 收货地址选择
│   └── 订单商品信息
├── 订单列表页 (/orders)
│   ├── 订单状态筛选
│   └── 订单卡片
├── 订单详情页 (/order/:id)
│   ├── 订单状态流程
│   └── 订单商品信息
├── 个人中心页 (/user)
│   ├── 个人信息
│   └── 功能入口
└── 地址管理页 (/user/addresses)
    ├── 地址列表
    └── 地址编辑
```

### 4.2 后台管理端页面结构
```
后台管理端
├── 布局框架
│   ├── 侧边栏导航
│   ├── 顶部工具栏
│   └── 内容区域
├── 首页 (/admin)
│   ├── 数据统计概览
│   └── 快捷操作入口
├── 用户管理 (/admin/users)
│   ├── 用户列表
│   └── 用户详情抽屉
├── 商品分类 (/admin/categories)
│   ├── 分类树形结构
│   └── 分类编辑对话框
├── 商品管理 (/admin/products)
│   ├── 商品列表(表格)
│   └── 商品编辑对话框
├── 订单管理 (/admin/orders)
│   ├── 订单列表
│   ├── 订单详情抽屉
│   └── 发货对话框
└── 系统管理 (/admin/settings)
    ├── 密码修改
    └── 安全退出
```

---

## 5. 安全设计

### 5.1 认证授权
- 用户密码使用BCrypt加密存储
- 接口使用JWT Token进行身份认证
- 管理员和用户角色分离
- 敏感操作日志记录

### 5.2 接口安全
- 登录接口验证码机制（可选）
- 防止SQL注入（使用参数化查询）
- 防止XSS攻击（输入输出过滤）
- 请求频率限制

---

## 6. 性能优化

### 6.1 前端优化
- Vue3 + Vite开发模式，热更新快
- 组件懒加载，减少首屏加载时间
- 图片懒加载
- 路由懒加载

### 6.2 后端优化
- 数据库索引优化
- 分页查询
- 连接池配置

---

## 7. 项目目录结构

```
ecommerce/
├── frontend/                    # 前端项目
│   ├── public/
│   ├── src/
│   │   ├── api/                # API接口
│   │   ├── assets/             # 静态资源
│   │   ├── components/         # 公共组件
│   │   ├── composables/        # 组合式API
│   │   ├── layouts/            # 布局组件
│   │   ├── router/             # 路由配置
│   │   ├── stores/             # 状态管理
│   │   ├── styles/             # 全局样式
│   │   ├── utils/              # 工具函数
│   │   └── views/              # 页面组件
│   │       ├── user/           # 用户端页面
│   │       └── admin/          # 管理端页面
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
│
├── backend/                     # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/ecommerce/
│   │   │   │       ├── config/         # 配置类
│   │   │   │       ├── controller/    # 控制器
│   │   │   │       ├── dto/           # 数据传输对象
│   │   │   │       ├── entity/        # 实体类
│   │   │   │       ├── exception/     # 异常处理
│   │   │   │       ├── mapper/        # 数据访问层
│   │   │   │       ├── service/       # 业务逻辑层
│   │   │   │       └── utils/         # 工具类
│   │   │   └── resources/
│   │   │       ├── mapper/           # MyBatis映射文件
│   │   │       ├── application.yml   # 应用配置
│   │   │       └── static/           # 静态资源
│   │   └── test/
│   ├── pom.xml
│   └── target/
│
└── README.md
```

---

## 8. 开发计划

### Phase 1: 基础架构搭建
1. 创建前后端项目结构
2. 配置开发环境
3. 实现用户认证模块

### Phase 2: 用户端功能开发
1. 商品浏览模块
2. 购物车模块
3. 订单模块

### Phase 3: 后台管理端功能开发
1. 商品管理
2. 订单管理
3. 用户管理

### Phase 4: 测试与优化
1. 单元测试
2. 集成测试
3. 性能优化

---

*文档版本: v1.0*
*创建日期: 2026-03-18*
