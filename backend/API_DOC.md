# 电商系统后端功能文档

## 一、系统架构

```
┌─────────────────────────────────────────────────────────────┐
│                      前端应用层 (Vue 3)                       │
│  用户端: 首页、商品详情、购物车、订单、用户中心                    │
│  管理端: 仪表盘、用户管理、商品管理、分类管理、订单管理             │
└─────────────────────────────────────────────────────────────┘
                              │
                    HTTP/REST API (JSON)
                              │
┌─────────────────────────────────────────────────────────────┐
│                      后端服务层 (Spring Boot 3.2)             │
│  Controller → Service → Mapper → MyBatis-Plus               │
│  认证: JWT Token + Spring Security                          │
└─────────────────────────────────────────────────────────────┘
                              │
┌─────────────────────────────────────────────────────────────┐
│                      数据层 (MySQL)                          │
│  7张核心表: users, products, categories, addresses,          │
│           cart_items, orders, order_items                   │
└─────────────────────────────────────────────────────────────┘
```

---

## 二、功能模块详解

### 1. 用户认证模块 (`AuthController`)

**文件位置:** `controller/AuthController.java`

#### 1.1 用户注册
```
POST /api/auth/register
```
| 参数 | 类型 | 说明 |
|------|------|------|
| username | String | 用户名 (必填，唯一) |
| password | String | 密码 (必填) |

**实现逻辑:**
1. 验证用户名是否已存在
2. 使用 BCrypt 对密码加密存储
3. 创建用户，角色默认为 `user`
4. 生成 JWT Token 返回

```java
// 核心代码
User user = new User();
user.setUsername(username);
user.setPassword(passwordEncoder.encode(password));  // BCrypt加密
user.setNickname(username);
user.setRole("user");
user.setStatus(1);
userService.save(user);
String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
```

#### 1.2 用户登录
```
POST /api/auth/login
```
| 参数 | 类型 | 说明 |
|------|------|------|
| username | String | 用户名或手机号 |
| password | String | 密码 |

**实现逻辑:**
1. 支持用户名或手机号登录
2. 使用 BCrypt 验证密码
3. 生成包含用户ID、角色信息的 JWT Token
4. 返回用户信息（密码置空）

#### 1.3 获取/更新个人资料
```
GET  /api/auth/profile      # 获取当前用户资料
PUT  /api/auth/profile      # 更新个人资料
```
| 参数 | 类型 | 说明 |
|------|------|------|
| nickname | String | 昵称 |
| avatar | String | 头像URL |
| email | String | 邮箱 |
| phone | String | 手机号 |

#### 1.4 修改密码
```
PUT /api/auth/password
```
| 参数 | 类型 | 说明 |
|------|------|------|
| oldPassword | String | 原密码 |
| newPassword | String | 新密码 |

**实现逻辑:**
1. 验证原密码是否正确
2. 使用 BCrypt 加密新密码
3. 更新数据库

---

### 2. 用户管理模块 (`UserController`)

**文件位置:** `controller/UserController.java`

#### 2.1 用户注册 (兼容旧接口)
```
POST /api/users/register
```

#### 2.2 用户登录 (兼容旧接口)
```
POST /api/users/login
```

#### 2.3 获取用户信息
```
GET /api/users/{id}
```

#### 2.4 更新用户信息
```
PUT /api/users/{id}
```

---

### 3. 商品模块 (`ProductController` + `ProductService`)

**文件位置:** `controller/ProductController.java`, `service/ProductService.java`

#### 3.1 公开API (无需认证)

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/products/featured` | GET | 获取推荐商品 |
| `/api/products/search` | GET | 搜索商品 (keyword参数) |
| `/api/products/category/{id}` | GET | 按分类获取商品 |
| `/api/products/{id}` | GET | 获取商品详情 |

#### 3.2 管理员API (需认证)

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/admin/products` | GET | 分页查询商品列表 |
| `/api/admin/products` | POST | 添加商品 |
| `/api/admin/products/{id}` | PUT | 更新商品 |
| `/api/admin/products/{id}` | DELETE | 删除商品 |
| `/api/admin/products/{id}/status` | PUT | 更新上下架状态 |
| `/api/admin/products/{id}/featured` | PUT | 更新推荐状态 |

#### 3.3 商品数据模型
```java
Product {
    Long id;              // 商品ID
    Long categoryId;      // 分类ID
    String name;         // 商品名称
    BigDecimal price;    // 售价
    BigDecimal originalPrice;  // 原价
    Integer stock;        // 库存
    Integer salesCount;   // 销量
    String image;         // 主图
    String images;       // 图片列表(JSON)
    String description;  // 详情描述
    Integer isFeatured;   // 是否推荐 0/1
    Integer isActive;     // 是否上架 0/1
}
```

---

### 4. 分类模块 (`CategoryController` + `CategoryService`)

**文件位置:** `controller/CategoryController.java`, `service/CategoryService.java`

#### 4.1 公开API

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/categories` | GET | 获取所有分类 |
| `/api/categories/level/{level}` | GET | 按层级获取分类 |
| `/api/categories/parent/{parentId}` | GET | 获取子分类 |
| `/api/categories/{id}` | GET | 获取分类详情 |

#### 4.2 管理员API

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/admin/categories` | GET | 获取所有分类 |
| `/api/admin/categories` | POST | 添加分类 |
| `/api/admin/categories/{id}` | PUT | 更新分类 |
| `/api/admin/categories/{id}` | DELETE | 删除分类 |

---

### 5. 购物车模块 (`CartController` + `CartService`)

**文件位置:** `controller/CartController.java`, `service/CartService.java`

**注意:** 所有接口需要用户登录认证

#### 5.1 接口列表

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/cart` | GET | 获取购物车列表 |
| `/api/cart` | POST | 添加商品到购物车 |
| `/api/cart/{id}` | PUT | 更新商品数量 |
| `/api/cart/{id}/select` | PUT | 勾选/取消勾选 |
| `/api/cart/selectAll` | PUT | 全选/取消全选 |
| `/api/cart/{id}` | DELETE | 删除购物车商品 |

#### 5.2 添加购物车
```
POST /api/cart
Body: { "productId": 1, "quantity": 2 }
```

**实现逻辑:**
1. 验证商品是否存在
2. 检查购物车中是否已有该商品
3. 如有则累加数量，无则新建记录
4. 返回成功状态

#### 5.3 购物车数据结构
```java
CartItem {
    Long id;           // 记录ID
    Long userId;       // 用户ID
    Long productId;    // 商品ID
    Integer quantity;  // 数量
    Integer selected;  // 是否选中 0/1
}
```

---

### 6. 收货地址模块 (`AddressController` + `AddressService`)

**文件位置:** `controller/AddressController.java`, `service/AddressService.java`

**注意:** 所有接口需要用户登录认证

#### 6.1 接口列表

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/user/addresses` | GET | 获取我的地址列表 |
| `/api/user/addresses/default` | GET | 获取默认地址 |
| `/api/user/addresses` | POST | 添加地址 |
| `/api/user/addresses/{id}` | PUT | 更新地址 |
| `/api/user/addresses/{id}` | DELETE | 删除地址 |
| `/api/user/addresses/{id}/default` | PUT | 设为默认地址 |

#### 6.2 地址数据模型
```java
Address {
    Long id;
    Long userId;
    String receiver;      // 收货人
    String phone;          // 联系电话
    String province;      // 省份
    String city;          // 城市
    String district;      // 区县
    String detailAddress; // 详细地址
    String postalCode;    // 邮政编码
    Integer isDefault;    // 是否默认 0/1
}
```

#### 6.3 设为默认地址逻辑
```java
// 先将该用户所有地址设为非默认，再将指定地址设为默认
addressService.setDefault(userId, addressId) {
    // 1. UPDATE addresses SET is_default = 0 WHERE user_id = ?
    // 2. UPDATE addresses SET is_default = 1 WHERE id = ?
}
```

---

### 7. 订单模块 (`OrderController` + `OrderService`)

**文件位置:** `controller/OrderController.java`, `service/OrderService.java`

**注意:** 所有接口需要用户登录认证

#### 7.1 用户端接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/orders/preview` | POST | 订单预览 |
| `/api/orders` | POST | 创建订单 |
| `/api/orders` | GET | 获取我的订单 |
| `/api/orders/{id}` | GET | 订单详情 |
| `/api/orders/{id}/cancel` | PUT | 取消订单 |
| `/api/orders/{id}/receive` | PUT | 确认收货 |
| `/api/orders/{id}/review` | POST | 提交评价 |

#### 7.2 管理员接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/admin/orders` | GET | 订单列表(分页) |
| `/api/admin/orders/{id}` | GET | 订单详情 |
| `/api/admin/orders/{id}/ship` | PUT | 发货 |
| `/api/admin/orders/{id}/close` | PUT | 关闭订单 |

#### 7.3 创建订单流程
```
POST /api/orders
Body: {
    "addressId": 1,
    "items": [
        {"productId": 1, "quantity": 2},
        {"productId": 3, "quantity": 1}
    ]
}
```

**实现逻辑:**
1. 验证收货地址归属
2. 计算订单总金额
3. 生成唯一订单号 `ORD + 时间戳 + 随机数`
4. 创建订单主记录
5. 创建订单商品明细
6. 清空用户已购买的购物车商品
7. 返回订单信息

#### 7.4 订单状态流转
```
pending_payment (待付款)
    ↓ [用户支付]
paid (已付款)
    ↓ [商家发货]
pending_ship (待发货) → shipped (已发货)
    ↓ [用户收货]              ↓ [确认收货]
cancelled (已取消)    completed (已完成)
```

#### 7.5 订单数据模型
```java
Order {
    Long id;
    Long userId;
    String orderNo;          // 订单号
    BigDecimal totalAmount; // 订单总额
    BigDecimal payAmount;    // 实付金额
    String status;           // 订单状态
    Long addressId;          // 地址ID
    String receiver;         // 收货人
    String phone;            // 联系电话
    String shippingAddress;  // 完整收货地址
    String logisticsNo;      // 物流单号
    LocalDateTime payTime;  // 支付时间
    LocalDateTime shipTime; // 发货时间
    LocalDateTime receiveTime; // 收货时间
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}

OrderItem {
    Long id;
    Long orderId;           // 订单ID
    Long productId;         // 商品ID
    String productName;     // 商品名称
    String productImage;    // 商品图片
    BigDecimal price;       // 购买单价
    Integer quantity;       // 购买数量
    Integer reviewed;       // 是否已评价 0/1
    String review;          // 评价内容
    LocalDateTime reviewTime;
}
```

---

### 8. 管理员模块 (`AdminController`)

**文件位置:** `controller/AdminController.java`

#### 8.1 接口列表

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/admin/login` | POST | 管理员登录 |
| `/api/admin/logout` | POST | 管理员登出 |
| `/api/admin/password` | PUT | 修改密码 |
| `/api/admin/users` | GET | 用户列表(分页) |
| `/api/admin/users/{id}` | GET | 用户详情 |
| `/api/admin/users/{id}/status` | PUT | 更新用户状态 |

#### 8.2 管理员登录
```
POST /api/admin/login
Body: { "username": "admin", "password": "xxx" }
```

**实现逻辑:**
1. 验证用户名存在
2. 验证角色为 `admin`
3. BCrypt 验证密码
4. 生成管理员专用 JWT Token

---

## 三、安全认证机制

### JWT Token

**文件位置:** `config/JwtUtil.java`, `config/JwtAuthFilter.java`

#### Token 结构
```json
{
  "userId": 1,
  "username": "user001",
  "role": "user",
  "exp": 1710000000
}
```

#### 请求拦截器 (`WebConfig`)
```java
// 拦截所有 /api/** 请求
// 放行以下路径:
- /api/auth/login
- /api/auth/register
- /api/products/**
- /api/categories/**
- /api/admin/login
```

#### 认证流程
```
请求 → JwtAuthFilter → 验证Token → 解析userId → 放入request → Controller
                    ↓
              Token无效/过期 → 返回401
```

---

## 四、数据表结构

### users (用户表)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| username | VARCHAR(50) | 用户名(唯一) |
| password | VARCHAR(255) | BCrypt加密密码 |
| nickname | VARCHAR(50) | 昵称 |
| avatar | VARCHAR(255) | 头像URL |
| email | VARCHAR(100) | 邮箱 |
| phone | VARCHAR(20) | 手机号 |
| status | TINYINT | 状态(1正常/0禁用) |
| role | VARCHAR(20) | 角色(user/admin) |

### products (商品表)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| category_id | BIGINT | 分类ID |
| name | VARCHAR(200) | 商品名称 |
| price | DECIMAL(10,2) | 售价 |
| original_price | DECIMAL(10,2) | 原价 |
| stock | INT | 库存 |
| sales_count | INT | 销量 |
| image | VARCHAR(255) | 主图 |
| images | TEXT | 图片列表 |
| description | TEXT | 详情 |
| is_featured | TINYINT | 推荐 0/1 |
| is_active | TINYINT | 上架 0/1 |

### categories (分类表)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| parent_id | BIGINT | 父分类ID |
| name | VARCHAR(50) | 分类名称 |
| icon | VARCHAR(255) | 图标 |
| sort_order | INT | 排序 |
| level | INT | 层级 |

### addresses (地址表)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| user_id | BIGINT | 用户ID |
| receiver | VARCHAR(50) | 收货人 |
| phone | VARCHAR(20) | 电话 |
| province | VARCHAR(50) | 省 |
| city | VARCHAR(50) | 市 |
| district | VARCHAR(50) | 区 |
| detail_address | VARCHAR(200) | 详细地址 |
| is_default | TINYINT | 默认 0/1 |

### cart_items (购物车表)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| user_id | BIGINT | 用户ID |
| product_id | BIGINT | 商品ID |
| quantity | INT | 数量 |
| selected | TINYINT | 选中 0/1 |

### orders (订单表)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| user_id | BIGINT | 用户ID |
| order_no | VARCHAR(50) | 订单号 |
| total_amount | DECIMAL(10,2) | 总额 |
| pay_amount | DECIMAL(10,2) | 实付 |
| status | VARCHAR(20) | 状态 |
| logistics_no | VARCHAR(50) | 物流单号 |

### order_items (订单明细表)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| order_id | BIGINT | 订单ID |
| product_id | BIGINT | 商品ID |
| price | DECIMAL(10,2) | 单价 |
| quantity | INT | 数量 |
| reviewed | TINYINT | 已评价 |

---

## 五、API 响应格式

### 成功响应
```json
{
  "success": true,
  "message": "操作成功",
  "data": { ... }
}
```

### 分页响应
```json
{
  "success": true,
  "list": [...],
  "total": 100,
  "pages": 10,
  "current": 1
}
```

### 错误响应
```json
{
  "success": false,
  "message": "错误信息"
}
```

---

## 六、启动说明

### 1. 初始化数据库
```bash
mysql -u root -p < backend/src/main/resources/sql/schema.sql
```

### 2. 修改数据库配置
编辑 `backend/src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ecommerce?useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
```

### 3. 启动后端
```bash
cd backend
mvn spring-boot:run
# 或
mvnw spring-boot:run
```

### 4. 启动前端
```bash
cd frontend
npm install
npm run dev
```

### 5. 访问地址
- 前端: http://localhost:5173
- 后端API: http://localhost:8080/api
