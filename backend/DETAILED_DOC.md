# 电商系统后端设计与实现文档

## 第一章 绪论

### 1.1 研究背景

随着互联网技术的快速发展和移动支付的普及，电子商务已经成为人们日常生活中不可或缺的一部分。根据中国电子商务研究中心的数据，2023年中国网络零售市场规模已突破15万亿元。面对如此庞大的市场，电商系统面临着高并发、大数据量、用户体验等多重挑战。

传统的单体架构电商系统已难以满足现代电商业务的需求，主要表现在：
- **扩展性差**：无法针对特定模块进行水平扩展
- **维护困难**：代码耦合度高，修改一处可能影响全局
- **部署不灵活**：无法实现快速迭代和灰度发布

本系统采用微服务架构设计理念，前端使用 Vue 3 构建SPA单页应用，后端采用 Spring Boot 框架，通过 RESTful API 进行前后端分离开发。

### 1.2 技术选型分析

| 层级 | 技术选型 | 版本 | 选型理由 |
|------|---------|------|----------|
| 前端框架 | Vue 3 | 3.4+ | 组合式API更好的逻辑复用，虚拟DOM性能优异 |
| UI组件库 | Element Plus | 2.5+ | 组件丰富，支持按需加载，中文文档完善 |
| 构建工具 | Vite | 5.0+ | 基于ESM的开发服务器，热更新速度快 |
| 后端框架 | Spring Boot | 3.2+ | 生态成熟，开箱即用，自动配置 |
| ORM框架 | MyBatis-Plus | 3.5+ | 内置通用CRUD，提供强大的条件构造器 |
| 数据库 | MySQL | 8.0+ | 关系型数据库，支持事务，稳定性高 |
| 安全框架 | Spring Security + JWT | - | 无状态认证，适合分布式系统 |
| 项目构建 | Maven | 3.8+ | 依赖管理清晰，生命周期完整 |

### 1.3 系统特色与创新点

本系统在设计和实现过程中，采用了以下创新方法：

1. **前后端完全分离架构**：前端专注于界面交互，后端专注业务逻辑，通过标准REST API通信
2. **JWT无状态认证机制**：服务端不存储会话信息，支持分布式部署和水平扩展
3. **BCrypt密码加密存储**：采用自适应哈希算法，安全性高
4. **MyBatis-Plus条件构造器**：链式编程风格，类型安全，避免SQL注入
5. **请求拦截器统一鉴权**：基于Spring拦截器实现统一的认证检查
6. **统一响应格式封装**：前后端交互采用标准JSON格式

---

## 第二章 系统架构设计

### 2.1 整体架构

```
┌─────────────────────────────────────────────────────────────────────┐
│                          用户层 (Client Layer)                       │
│  ┌─────────────────────┐              ┌─────────────────────────┐   │
│  │   Web浏览器 (PC端)   │              │    移动端 (H5/小程序)     │   │
│  │   Chrome/Firefox    │              │       微信/支付宝         │   │
│  └──────────┬──────────┘              └───────────┬─────────────┘   │
└─────────────┼──────────────────────────────────────┼─────────────────┘
              │                                      │
              │ HTTPS + JSON                         │
              ▼                                      ▼
┌─────────────────────────────────────────────────────────────────────┐
│                         前端应用层 (Vue 3 + Vite)                     │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │                    Vue Router (路由管理)                       │    │
│  │  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────┐ │    │
│  │  │  Pinia Store    │  │   Vue Router    │  │  Axios      │ │    │
│  │  │  (状态管理)      │  │  (路由守卫/鉴权) │  │  (HTTP客户端)│ │    │
│  │  └─────────────────┘  └─────────────────┘  └─────────────┘ │    │
│  └─────────────────────────────────────────────────────────────┘    │
│                              │                                       │
│  ┌──────────────────────────┴───────────────────────────────────┐    │
│  │                     Element Plus UI 组件库                      │    │
│  └───────────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────────┘
                              │
                    HTTP/REST API + JSON
                              │
┌─────────────────────────────────────────────────────────────────────┐
│                         后端服务层 (Spring Boot 3.2)                   │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │                      Controller 层                            │    │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐        │    │
│  │  │AuthController│ │ProductController│ │CartController│ │    │
│  │  └──────────┘ └──────────┘ └──────────┘ └──────────┘        │    │
│  └───────────────────────────┬─────────────────────────────────┘    │
│                              │                                       │
│  ┌──────────────────────────┴───────────────────────────────────┐    │
│  │                      Service 层                               │    │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐        │    │
│  │  │UserService│ │ProductService│ │CartService│ │OrderService││    │
│  │  └──────────┘ └──────────┘ └──────────┘ └──────────┘        │    │
│  └───────────────────────────┬─────────────────────────────────┘    │
│                              │                                       │
│  ┌──────────────────────────┴───────────────────────────────────┐    │
│  │                      Mapper 层 (MyBatis-Plus)                  │    │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐        │    │
│  │  │UserMapper│ │ProductMapper│ │CartMapper│ │OrderMapper│      │    │
│  │  └──────────┘ └──────────┘ └──────────┘ └──────────┘        │    │
│  └───────────────────────────────────────────────────────────────┘    │
│                              │                                       │
│  ┌──────────────────────────┴───────────────────────────────────┐    │
│  │                    Spring Security 安全框架                    │    │
│  │  ┌─────────────────┐              ┌─────────────────────┐   │    │
│  │  │  JwtAuthFilter  │              │   BCryptPassword    │   │    │
│  │  │  (Token过滤器)   │              │   Encoder (密码加密)  │   │    │
│  │  └─────────────────┘              └─────────────────────┘   │    │
│  └───────────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────────┘
                              │
                    JDBC + Connection Pool
                              │
┌─────────────────────────────────────────────────────────────────────┐
│                         数据层 (MySQL 8.0)                           │
│  ┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐          │
│  │ users  │ │products│ │categories│ │addresses│ │orders │          │
│  └────────┘ └────────┘ └────────┘ └────────┘ └────────┘          │
│                      ┌────────┐ ┌────────┐                         │
│                      │cart_items│ │order_items│                    │
│                      └────────┘ └────────┘                         │
└─────────────────────────────────────────────────────────────────────┘
```

### 2.2 项目包结构

```
com.ecommerce
├── EcommerceApplication.java          # Spring Boot 启动类
├── config/                            # 配置类
│   ├── CorsConfig.java               # 跨域配置
│   ├── JwtAuthFilter.java            # JWT认证过滤器
│   ├── JwtUtil.java                  # JWT工具类
│   ├── MybatisPlusConfig.java        # MyBatis-Plus配置
│   └── WebConfig.java                # Web配置(拦截器)
├── controller/                        # 控制层
│   ├── AdminController.java          # 管理员接口
│   ├── AddressController.java        # 地址接口
│   ├── AuthController.java           # 认证接口
│   ├── CartController.java           # 购物车接口
│   ├── CategoryController.java       # 分类接口
│   ├── OrderController.java          # 订单接口
│   ├── ProductController.java        # 商品接口
│   └── UserController.java           # 用户接口
├── entity/                            # 实体类
│   ├── User.java
│   ├── Product.java
│   ├── Category.java
│   ├── Address.java
│   ├── CartItem.java
│   ├── Order.java
│   └── OrderItem.java
├── mapper/                            # 数据访问层
│   ├── UserMapper.java
│   ├── ProductMapper.java
│   ├── CategoryMapper.java
│   ├── AddressMapper.java
│   ├── CartItemMapper.java
│   ├── OrderMapper.java
│   └── OrderItemMapper.java
└── service/                           # 业务逻辑层
    ├── impl/                          # 实现类
    │   ├── UserServiceImpl.java
    │   ├── ProductServiceImpl.java
    │   ├── CategoryServiceImpl.java
    │   ├── AddressServiceImpl.java
    │   ├── CartServiceImpl.java
    │   ├── OrderServiceImpl.java
    │   └── OrderItemServiceImpl.java
    ├── UserService.java
    ├── ProductService.java
    ├── CategoryService.java
    ├── AddressService.java
    ├── CartService.java
    ├── OrderService.java
    └── OrderItemService.java
```

---

## 第三章 核心功能详细设计与实现

### 3.1 用户认证模块

#### 3.1.1 模块概述

用户认证模块是整个系统的安全入口，负责用户的注册、登录、登出以及个人信息管理。本模块采用JWT（JSON Web Token）实现无状态认证，采用BCrypt算法进行密码加密存储。

#### 3.1.2 技术方案

**JWT认证原理：**

```
┌──────────┐                    ┌──────────────┐                    ┌──────────┐
│  客户端   │                    │   服务端      │                    │   数据库  │
└────┬─────┘                    └──────┬───────┘                    └────┬─────┘
     │                                   │                                │
     │  1. POST /api/auth/login         │                                │
     │     {username, password}          │                                │
     │ ─────────────────────────────────►                                │
     │                                   │                                │
     │                                   │  2. 查询用户验证密码             │
     │                                   │ ───────────────────────────────►│
     │                                   │                                │
     │                                   │  3. 验证通过                    │
     │                                   │ ◄──────────────────────────────│
     │                                   │                                │
     │                                   │  4. 生成JWT Token               │
     │                                   │    (包含userId, username, role) │
     │                                   │                                │
     │  5. 返回Token                     │                                │
     │ ◄─────────────────────────────────                                 │
     │                                   │                                │
     │  6. 后续请求携带Token             │                                │
     │     Authorization: Bearer xxx     │                                │
     │ ──────────────────────────────────►                                │
     │                                   │                                │
     │                                   │  7. JwtAuthFilter解析Token     │
     │                                   │     验证签名和有效期            │
     │                                   │                                │
     │                                   │  8. 验证通过，提取用户信息      │
     │                                   │     存入request.attribute      │
     │                                   │                                │
     │                                   │  9. 处理业务逻辑               │
     │                                   │                                │
     │  10. 返回业务数据                 │                                │
     │ ◄─────────────────────────────────                                 │
```

**密码加密方案：**

本系统采用 BCrypt 算法进行密码加密。BCrypt 是自适应哈希函数（Adaptive Hash Function），具有以下特点：
- 内置盐值（salt），无需单独存储盐
- 计算成本可调节，可防止暴力破解
- 相同的明文密码，每次加密结果不同

```java
// BCrypt加密流程
String rawPassword = "user123456";
String encodedPassword = BCrypt.hashpw(rawPassword, BCrypt.gensalt());
// 输出: $2a$10$N9qo8uLOickgx2ZMRZoMye.QHXVXJX...

// 密码验证
boolean matches = BCrypt.checkpw(rawPassword, encodedPassword);
```

#### 3.1.3 接口详细设计

##### 3.1.3.1 用户注册

**接口地址：** `POST /api/auth/register`

**请求参数：**
```json
{
  "username": "zhangsan",
  "password": "123456",
  "phone": "13800138000",
  "email": "zhangsan@example.com"
}
```

**业务流程：**

```
┌─────────────────────────────────────────────────────────────────┐
│                         用户注册流程                              │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
                    ┌─────────────────┐
                    │  接收注册请求    │
                    │  username,       │
                    │  password        │
                    └────────┬────────┘
                             │
                             ▼
                    ┌─────────────────┐
                    │ 用户名是否存在？  │
                    └────────┬────────┘
                             │
              ┌──────────────┴──────────────┐
              │ 是                         │ 否
              ▼                            ▼
     ┌────────────────┐           ┌─────────────────┐
     │ 返回错误:        │           │ 生成User对象    │
     │ "用户名已存在"   │           │ - username      │
     └────────────────┘           │ - password:     │
                                    │   BCrypt加密     │
                                    │ - role: "user"  │
                                    │ - status: 1      │
                                    └────────┬────────┘
                                             │
                                             ▼
                                    ┌─────────────────┐
                                    │ 保存到数据库     │
                                    └────────┬────────┘
                                             │
                                             ▼
                                    ┌─────────────────┐
                                    │ 生成JWT Token    │
                                    │ - userId        │
                                    │ - username      │
                                    │ - role          │
                                    │ - 24h有效期     │
                                    └────────┬────────┘
                                             │
                                             ▼
                                    ┌─────────────────┐
                                    │ 返回成功响应     │
                                    │ - success: true  │
                                    │ - token         │
                                    │ - user info     │
                                    └─────────────────┘
```

**核心代码实现：**

```java
@PostMapping("/register")
public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> registerData) {
    Map<String, Object> result = new HashMap<>();
    String username = registerData.get("username");
    String password = registerData.get("password");

    // 1. 验证用户名唯一性
    if (userService.findByUsername(username) != null) {
        result.put("success", false);
        result.put("message", "用户名已存在");
        return ResponseEntity.ok(result);
    }

    // 2. 创建用户实体
    User user = new User();
    user.setUsername(username);
    // 使用BCrypt加密密码，安全性高
    user.setPassword(passwordEncoder.encode(password));
    user.setNickname(username);
    user.setRole("user");  // 普通用户角色
    user.setStatus(1);     // 启用状态

    // 3. 保存到数据库
    userService.save(user);

    // 4. 生成JWT Token
    String token = jwtUtil.generateToken(
        user.getId(), 
        user.getUsername(), 
        user.getRole()
    );

    // 5. 返回响应（密码置空）
    result.put("success", true);
    result.put("message", "注册成功");
    result.put("token", token);
    result.put("username", user.getUsername());
    result.put("role", user.getRole());

    return ResponseEntity.ok(result);
}
```

##### 3.1.3.2 用户登录

**接口地址：** `POST /api/auth/login`

**请求参数：**
```json
{
  "username": "zhangsan",
  "password": "123456"
}
```

**登录方式支持：**
- 用户名登录
- 手机号登录（支持用户名或手机号任一字段作为登录凭证）

**业务流程：**

```java
@PostMapping("/login")
public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginData) {
    Map<String, Object> result = new HashMap<>();
    String username = loginData.get("username");
    String password = loginData.get("password");

    // 1. 支持用户名或手机号登录
    User user = userService.findByUsername(username);
    if (user == null) {
        user = userService.findByPhone(username);  // 手机号登录
    }

    // 2. 验证密码（BCrypt比对）
    if (user != null && passwordEncoder.matches(password, user.getPassword())) {
        // 3. 生成JWT Token
        String token = jwtUtil.generateToken(
            user.getId(), 
            user.getUsername(), 
            user.getRole()
        );
        
        result.put("success", true);
        result.put("message", "登录成功");
        result.put("token", token);
        result.put("username", user.getUsername());
        result.put("role", user.getRole());
        user.setPassword(null);  // 安全考虑，密码置空
        result.put("user", user);
    } else {
        result.put("success", false);
        result.put("message", "用户名或密码错误");
    }
    return ResponseEntity.ok(result);
}
```

##### 3.1.3.3 修改密码

**接口地址：** `PUT /api/auth/password`

**请求参数：**
```json
{
  "oldPassword": "123456",
  "newPassword": "654321"
}
```

**实现要点：**
1. 验证原密码是否正确
2. 新密码再次使用BCrypt加密
3. 更新数据库

```java
@PutMapping("/password")
public ResponseEntity<Map<String, Object>> changePassword(
        HttpServletRequest request, 
        @RequestBody Map<String, String> passwordData) {
    Long userId = (Long) request.getAttribute("userId");
    Map<String, Object> result = new HashMap<>();
    String oldPassword = passwordData.get("oldPassword");
    String newPassword = passwordData.get("newPassword");

    User user = userService.getById(userId);
    
    // 验证原密码
    if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
        result.put("success", false);
        result.put("message", "原密码错误");
        return ResponseEntity.ok(result);
    }

    // 更新为新密码（BCrypt加密）
    user.setPassword(passwordEncoder.encode(newPassword));
    userService.updateById(user);
    
    result.put("success", true);
    result.put("message", "密码修改成功");
    return ResponseEntity.ok(result);
}
```

#### 3.1.4 JWT工具类实现

```java
@Component
public class JwtUtil {
    
    @Value("${jwt.secret:ecommerce-secret-key-2024}")
    private String secret;
    
    @Value("${jwt.expiration:86400000}")  // 24小时
    private Long expiration;

    /**
     * 生成Token
     * @param userId   用户ID
     * @param username 用户名
     * @param role     角色
     * @return JWT Token字符串
     */
    public String generateToken(Long userId, String username, String role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);
        
        return Jwts.builder()
                .subject(userId.toString())
                .claim("username", username)
                .claim("role", role)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .compact();
    }

    /**
     * 解析Token获取用户ID
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return Long.parseLong(claims.getSubject());
    }

    /**
     * 验证Token是否有效
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .build()
                .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
```

#### 3.1.5 JWT认证过滤器实现

```java
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain)
            throws ServletException, IOException {
        
        String authHeader = request.getHeader("Authorization");

        // 如果没有Token，继续执行（后续由拦截器处理）
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);  // 去掉"Bearer "前缀

        try {
            // 验证Token
            if (jwtUtil.validateToken(token)) {
                // 解析Token获取用户信息
                Long userId = jwtUtil.getUserIdFromToken(token);
                
                // 将用户ID存入request，供后续Controller使用
                request.setAttribute("userId", userId);
            }
        } catch (Exception e) {
            // Token无效，继续执行（可能被拦截器拦截）
            logger.error("JWT解析失败", e);
        }

        filterChain.doFilter(request, response);
    }
}
```

#### 3.1.6 拦截器配置

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtAuthFilter)
                .addPathPatterns("/api/**")           // 拦截所有API请求
                .excludePathPatterns(
                        "/api/auth/login",            // 登录接口放行
                        "/api/auth/register",         // 注册接口放行
                        "/api/products/**",           // 商品公开接口放行
                        "/api/categories/**",         // 分类公开接口放行
                        "/api/admin/login"            // 管理员登录放行
                );
    }
}
```

#### 3.1.7 模块测试用例

| 用例编号 | 用例名称 | 输入 | 预期输出 |
|---------|---------|------|---------|
| AUTH_001 | 正常注册 | username: test, password: 123456 | 返回token, success: true |
| AUTH_002 | 用户名重复 | username: admin, password: 123456 | success: false, "用户名已存在" |
| AUTH_003 | 正常登录 | username: admin, password: admin123 | 返回token, user信息 |
| AUTH_004 | 密码错误 | username: admin, password: wrong | success: false, "用户名或密码错误" |
| AUTH_005 | 修改密码 | oldPassword正确, newPassword: new123 | success: true |

---

### 3.2 商品管理模块

#### 3.2.1 模块概述

商品管理是电商系统的核心模块，包括商品的展示、搜索、分类浏览以及管理员的商品增删改查操作。

#### 3.2.2 数据模型设计

```java
@Data
@TableName("products")
public class Product implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long categoryId;           // 分类ID
    private String name;              // 商品名称
    private BigDecimal price;          // 售价
    private BigDecimal originalPrice; // 原价
    private Integer stock;             // 库存
    private Integer salesCount;        // 销量
    private String image;             // 主图URL
    private String images;            // 图片列表(JSON)
    private String description;       // 详细描述
    private Integer isFeatured;       // 是否推荐 0-否 1-是
    private Integer isActive;         // 是否上架 0-否 1-是
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

#### 3.2.3 接口详细设计

##### 3.2.3.1 获取推荐商品

**接口地址：** `GET /api/products/featured`

**业务流程：**

```java
@GetMapping("/products/featured")
public ResponseEntity<List<Product>> getFeaturedProducts() {
    // 查询is_featured=1且is_active=1的商品，按销量降序
    List<Product> products = productService.findFeatured();
    return ResponseEntity.ok(products);
}
```

```java
// ProductService
public List<Product> findFeatured() {
    return productMapper.selectList(
        new LambdaQueryWrapper<Product>()
            .eq(Product::getIsFeatured, 1)
            .eq(Product::getIsActive, 1)
            .orderByDesc(Product::getSalesCount)
            .last("LIMIT 10")
    );
}
```

##### 3.2.3.2 商品搜索

**接口地址：** `GET /api/products/search?keyword=手机`

**实现要点：**
- 支持按商品名称模糊搜索
- 仅返回上架商品

```java
@GetMapping("/products/search")
public ResponseEntity<List<Product>> searchProducts(@RequestParam(required = false) String keyword) {
    List<Product> products = productService.search(keyword);
    return ResponseEntity.ok(products);
}
```

```java
// ProductService
public List<Product> search(String keyword) {
    LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(Product::getIsActive, 1);
    if (keyword != null && !keyword.isEmpty()) {
        wrapper.like(Product::getName, keyword);
    }
    return productMapper.selectList(wrapper);
}
```

##### 3.2.3.3 管理员商品分页查询

**接口地址：** `GET /api/admin/products?pageNum=1&pageSize=10&categoryId=1&keyword=手机&isActive=1`

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| pageNum | int | 否 | 页码，默认1 |
| pageSize | int | 否 | 每页条数，默认10 |
| categoryId | Long | 否 | 分类ID |
| keyword | String | 否 | 搜索关键词 |
| isActive | Integer | 否 | 上架状态 |

**实现代码：**

```java
@GetMapping("/admin/products")
public ResponseEntity<Map<String, Object>> getAdminProducts(
        @RequestParam(defaultValue = "1") int pageNum,
        @RequestParam(defaultValue = "10") int pageSize,
        @RequestParam(required = false) Long categoryId,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) Integer isActive) {

    Map<String, Object> result = new HashMap<>();
    
    // MyBatis-Plus分页查询
    Page<Product> page = productService.findPage(
        pageNum, pageSize, categoryId, keyword, isActive);

    result.put("success", true);
    result.put("list", page.getRecords());
    result.put("total", page.getTotal());
    result.put("pages", page.getPages());
    result.put("current", page.getCurrent());
    
    return ResponseEntity.ok(result);
}
```

```java
// ProductService 分页查询实现
public Page<Product> findPage(int pageNum, int pageSize, Long categoryId, 
                              String keyword, Integer isActive) {
    Page<Product> page = new Page<>(pageNum, pageSize);
    LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
    
    // 条件组合
    if (categoryId != null) {
        wrapper.eq(Product::getCategoryId, categoryId);
    }
    if (keyword != null && !keyword.isEmpty()) {
        wrapper.like(Product::getName, keyword);
    }
    if (isActive != null) {
        wrapper.eq(Product::getIsActive, isActive);
    }
    
    // 按更新时间降序
    wrapper.orderByDesc(Product::getUpdatedAt);
    
    return productMapper.selectPage(page, wrapper);
}
```

##### 3.2.3.4 添加商品

**接口地址：** `POST /api/admin/products`

**请求参数：**
```json
{
  "categoryId": 1,
  "name": "iPhone 15 Pro",
  "price": 7999.00,
  "originalPrice": 8999.00,
  "stock": 100,
  "image": "https://example.com/iphone15.jpg",
  "images": "[\"url1\",\"url2\",\"url3\"]",
  "description": "商品详细描述...",
  "isFeatured": 1,
  "isActive": 1
}
```

**实现流程：**

```
┌─────────────────────────────────────────────────────────────────┐
│                        添加商品流程                              │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
                    ┌─────────────────┐
                    │ 接收商品数据     │
                    └────────┬────────┘
                             │
                             ▼
                    ┌─────────────────┐
                    │ 数据验证         │
                    │ - 名称必填       │
                    │ - 价格>0        │
                    │ - 库存>=0       │
                    └────────┬────────┘
                             │
                             ▼
                    ┌─────────────────┐
                    │ 设置默认值       │
                    │ - 销量=0        │
                    │ - 创建时间       │
                    └────────┬────────┘
                             │
                             ▼
                    ┌─────────────────┐
                    │ 保存到数据库     │
                    └────────┬────────┘
                             │
                             ▼
                    ┌─────────────────┐
                    │ 返回结果         │
                    └─────────────────┘
```

**核心代码：**

```java
@PostMapping("/admin/products")
public ResponseEntity<Map<String, Object>> addProduct(@RequestBody Product product) {
    Map<String, Object> result = new HashMap<>();
    
    // 设置初始销量为0
    product.setSalesCount(0);
    
    // 保存商品
    productService.save(product);
    
    result.put("success", true);
    result.put("message", "商品添加成功");
    result.put("data", product);
    return ResponseEntity.ok(result);
}
```

#### 3.2.4 模块创新点

1. **MyBatis-Plus Lambda条件构造器**：链式编程风格，编译期类型检查，避免SQL注入
2. **逻辑删除与物理删除分离**：通过is_active字段实现软删除，数据可恢复
3. **推荐商品机制**：is_featured字段支持商品推荐到首页

---

### 3.3 购物车模块

#### 3.3.1 模块概述

购物车模块允许用户将商品加入购物车、修改数量、选择商品下单，是连接商品浏览和订单生成的关键环节。

#### 3.3.2 数据模型

```java
@Data
@TableName("cart_items")
public class CartItem implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;       // 用户ID
    private Long productId;    // 商品ID
    private Integer quantity;  // 数量
    private Integer selected;  // 是否选中下单 0-否 1-是
    
    private LocalDateTime createdAt;
}
```

#### 3.3.3 接口详细设计

##### 3.3.3.1 获取购物车列表

**接口地址：** `GET /api/cart`

**业务流程：**

```java
@GetMapping("/cart")
public ResponseEntity<Map<String, Object>> getCartItems(HttpServletRequest request) {
    Long userId = (Long) request.getAttribute("userId");
    
    // 1. 查询用户购物车
    List<CartItem> items = cartService.findByUserId(userId);
    
    // 2. 关联查询商品信息
    List<Map<String, Object>> data = items.stream().map(item -> {
        Map<String, Object> map = new HashMap<>();
        map.put("id", item.getId());
        map.put("productId", item.getProductId());
        map.put("quantity", item.getQuantity());
        map.put("selected", item.getSelected());
        
        // 查询关联商品
        Product product = productService.getById(item.getProductId());
        if (product != null) {
            map.put("productName", product.getName());
            map.put("productImage", product.getImage());
            map.put("price", product.getPrice());
            map.put("stock", product.getStock());
            map.put("product", product);
        }
        return map;
    }).collect(Collectors.toList());

    Map<String, Object> result = new HashMap<>();
    result.put("success", true);
    result.put("data", data);
    return ResponseEntity.ok(result);
}
```

##### 3.3.3.2 添加商品到购物车

**接口地址：** `POST /api/cart`

**请求参数：**
```json
{
  "productId": 1,
  "quantity": 2
}
```

**业务流程：**

```
┌─────────────────────────────────────────────────────────────────┐
│                     添加购物车流程                               │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
                    ┌─────────────────┐
                    │ 接收参数         │
                    │ productId, qty  │
                    └────────┬────────┘
                             │
                             ▼
                    ┌─────────────────┐
                    │ 查询商品是否存在 │
                    │ 库存是否充足     │
                    └────────┬────────┘
                             │
              ┌──────────────┴──────────────┐
              │ 是                         │ 否
              ▼                            ▼
     ┌────────────────┐           ┌────────────────┐
     │ 检查购物车是否   │           │ 返回错误:       │
     │ 已有该商品      │           │ 商品不存在/     │
     └────────┬───────┘           │ 库存不足        │
              │                   └────────────────┘
              │
     ┌────────┴────────┐
     │ 是              │ 否
     ▼                 ▼
┌────────────┐  ┌────────────────┐
│ 累加数量    │  │ 新增购物车记录   │
│ update     │  │ insert         │
└─────┬──────┘  └────────┬────────┘
      │                  │
      └────────┬─────────┘
               │
               ▼
      ┌────────────────┐
      │ 返回成功       │
      └────────────────┘
```

**核心代码：**

```java
@PostMapping("/cart")
public ResponseEntity<Map<String, Object>> addToCart(
        HttpServletRequest request, 
        @RequestBody Map<String, Object> data) {
    Long userId = (Long) request.getAttribute("userId");
    Map<String, Object> result = new HashMap<>();
    
    Long productId = Long.valueOf(data.get("productId").toString());
    Integer quantity = Integer.valueOf(data.get("quantity").toString());
    
    // 调用Service层处理业务逻辑
    cartService.addItem(userId, productId, quantity);
    
    result.put("success", true);
    result.put("message", "添加成功");
    return ResponseEntity.ok(result);
}
```

```java
// CartService 实现
public void addItem(Long userId, Long productId, Integer quantity) {
    // 1. 检查购物车是否已有该商品
    LambdaQueryWrapper<CartItem> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(CartItem::getUserId, userId)
          .eq(CartItem::getProductId, productId);
    CartItem existItem = cartItemMapper.selectOne(wrapper);
    
    if (existItem != null) {
        // 2. 累加数量
        existItem.setQuantity(existItem.getQuantity() + quantity);
        cartItemMapper.updateById(existItem);
    } else {
        // 3. 新增记录
        CartItem newItem = new CartItem();
        newItem.setUserId(userId);
        newItem.setProductId(productId);
        newItem.setQuantity(quantity);
        newItem.setSelected(1);  // 默认选中
        cartItemMapper.insert(newItem);
    }
}
```

##### 3.3.3.3 更新购物车商品数量

**接口地址：** `PUT /api/cart/{id}`

**请求参数：**
```json
{
  "quantity": 3
}
```

**实现要点：**
- 必须验证购物车归属（只能修改自己的）
- 数量不能小于1

##### 3.3.3.4 勾选/取消勾选商品

**接口地址：** `PUT /api/cart/{id}/select`

**请求参数：**
```json
{
  "selected": 1
}
```

**业务场景：**
- 用户在结算页面可以选择性勾选要结算的商品
- 全选/取消全选操作

---

### 3.4 收货地址模块

#### 3.4.1 模块概述

收货地址模块管理用户的收货地址信息，支持添加、编辑、删除、设置默认地址等功能。

#### 3.4.2 数据模型

```java
@Data
@TableName("addresses")
public class Address implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;           // 用户ID
    private String receiver;        // 收货人
    private String phone;           // 联系电话
    private String province;       // 省份
    private String city;           // 城市
    private String district;       // 区县
    private String detailAddress; // 详细地址
    private String postalCode;    // 邮政编码
    private Integer isDefault;    // 是否默认 0-否 1-是
    
    private LocalDateTime createdAt;
}
```

#### 3.4.3 接口详细设计

##### 3.4.3.1 设置默认地址

**接口地址：** `PUT /api/user/addresses/{id}/default`

**业务流程：**

```
┌─────────────────────────────────────────────────────────────────┐
│                    设置默认地址流程                              │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
                    ┌─────────────────┐
                    │ 接收地址ID      │
                    └────────┬────────┘
                             │
                             ▼
                    ┌─────────────────┐
                    │ 将该用户所有     │
                    │ 地址设为非默认   │
                    │ is_default = 0  │
                    └────────┬────────┘
                             │
                             ▼
                    ┌─────────────────┐
                    │ 将指定地址       │
                    │ 设为默认         │
                    │ is_default = 1  │
                    └────────┬────────┘
                             │
                             ▼
                    ┌─────────────────┐
                    │ 返回成功        │
                    └─────────────────┘
```

**核心代码：**

```java
@PutMapping("/user/addresses/{id}/default")
public ResponseEntity<Map<String, Object>> setDefault(
        HttpServletRequest request, 
        @PathVariable Long id) {
    Long userId = (Long) request.getAttribute("userId");
    Map<String, Object> result = new HashMap<>();
    
    // 调用Service层处理
    addressService.setDefault(userId, id);
    
    result.put("success", true);
    result.put("message", "设置成功");
    return ResponseEntity.ok(result);
}
```

```java
// AddressService 实现
public void setDefault(Long userId, Long addressId) {
    // 1. 将该用户所有地址设为非默认
    LambdaUpdateWrapper<Address> updateWrapper = new LambdaUpdateWrapper<>();
    updateWrapper.eq(Address::getUserId, userId)
                 .set(Address::getIsDefault, 0);
    addressMapper.update(null, updateWrapper);
    
    // 2. 将指定地址设为默认
    Address address = new Address();
    address.setId(addressId);
    address.setIsDefault(1);
    addressMapper.updateById(address);
}
```

##### 3.4.3.2 添加收货地址

**接口地址：** `POST /api/user/addresses`

**请求参数：**
```json
{
  "receiver": "张三",
  "phone": "13800138000",
  "province": "广东省",
  "city": "深圳市",
  "district": "南山区",
  "detailAddress": "科技园路1号",
  "postalCode": "518000",
  "isDefault": 1
}
```

**实现要点：**
- 如果设为默认，先取消其他默认地址
- 验证地址归属（只能操作自己的地址）

---

### 3.5 订单模块

#### 3.5.1 模块概述

订单模块是电商系统最核心的模块，涉及订单创建、支付、发货、收货、评价等完整的交易流程。

#### 3.5.2 订单状态流转

```
                                    ┌──────────────┐
                                    │ cancelled    │
                                    │ (已取消)      │
                                    └──────────────┘
                                           ▲
                                           │ 用户取消/超时
                                           │
┌──────────────┐    ┌──────────────┐    ┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│pending_payment│───►│    paid      │───►│pending_ship  │───►│   shipped    │───►│  completed   │
│  (待付款)     │ 支付│   (已付款)   │ 商家│  (待发货)     │ 发货│  (已发货)    │ 收货│  (已完成)    │
└──────────────┘    └──────────────┘    └──────────────┘    └──────────────┘    └──────────────┘
     │                   │                    │                   │
     │                   │                    │                   │
     │ 支付失败           │ 退款取消            │ 退货退款           │ 退货退款
     └───────────────────┴────────────────────┴───────────────────┴─────────────► cancelled
```

**状态说明：**

| 状态码 | 状态名称 | 说明 |
|-------|---------|------|
| pending_payment | 待付款 | 订单已创建，等待用户支付 |
| paid | 已付款 | 用户已完成支付，等待商家发货 |
| pending_ship | 待发货 | 商家已收款，等待发货 |
| shipped | 已发货 | 商家已发货，等待用户确认收货 |
| completed | 已完成 | 用户已确认收货或系统自动确认 |
| cancelled | 已取消 | 订单取消 |

#### 3.5.3 数据模型设计

**订单主表 (orders)：**

```java
@Data
@TableName("orders")
public class Order implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;              // 用户ID
    private String orderNo;           // 订单号
    private BigDecimal totalAmount;  // 订单总额
    private BigDecimal payAmount;    // 实付金额
    private String status;           // 订单状态
    private Long addressId;          // 收货地址ID
    private String receiver;         // 收货人
    private String phone;            // 联系电话
    private String shippingAddress;  // 完整收货地址
    private String logisticsNo;      // 物流单号
    
    private LocalDateTime payTime;   // 支付时间
    private LocalDateTime shipTime;  // 发货时间
    private LocalDateTime receiveTime; // 收货时间
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

**订单明细表 (order_items)：**

```java
@Data
@TableName("order_items")
public class OrderItem implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long orderId;           // 订单ID
    private Long productId;         // 商品ID
    private String productName;     // 商品名称(冗余)
    private String productImage;     // 商品图片(冗余)
    private BigDecimal price;       // 购买单价
    private Integer quantity;       // 购买数量
    private Integer reviewed;       // 是否已评价 0-否 1-是
    private String review;          // 评价内容
    private LocalDateTime reviewTime; // 评价时间
}
```

**设计说明：**
- orderNo订单号：使用`ORD + 时间戳 + 随机数`生成，保证唯一性
- 订单明细冗余商品信息：商品价格可能变动，订单快照保存购买时的信息

#### 3.5.4 接口详细设计

##### 3.5.4.1 创建订单

**接口地址：** `POST /api/orders`

**请求参数：**
```json
{
  "addressId": 1,
  "items": [
    {"productId": 1, "quantity": 2},
    {"productId": 3, "quantity": 1}
  ]
}
```

**业务流程：**

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                            创建订单流程                                        │
└─────────────────────────────────────────────────────────────────────────────┘
                                      │
                                      ▼
                            ┌───────────────────┐
                            │  1. 验证收货地址    │
                            │  - 地址存在        │
                            │  - 归属当前用户    │
                            └─────────┬─────────┘
                                      │
                                      ▼
                            ┌───────────────────┐
                            │  2. 验证商品信息    │
                            │  - 商品存在        │
                            │  - 库存充足        │
                            └─────────┬─────────┘
                                      │
                                      ▼
                            ┌───────────────────┐
                            │  3. 计算订单金额    │
                            │  - 商品单价×数量   │
                            │  - 运费计算        │
                            │  - 优惠计算        │
                            └─────────┬─────────┘
                                      │
                                      ▼
                            ┌───────────────────┐
                            │  4. 生成订单号     │
                            │  ORD + 时间戳      │
                            │  + 4位随机数       │
                            └─────────┬─────────┘
                                      │
                                      ▼
                            ┌───────────────────┐
                            │  5. 创建订单主记录  │
                            │  - status: 待付款  │
                            │  - 保存收货信息    │
                            └─────────┬─────────┘
                                      │
                                      ▼
                            ┌───────────────────┐
                            │  6. 创建订单明细    │
                            │  - 保存商品快照    │
                            │  - 商品名称        │
                            │  - 购买单价        │
                            │  - 数量            │
                            └─────────┬─────────┘
                                      │
                                      ▼
                            ┌───────────────────┐
                            │  7. 清空购物车      │
                            │  - 删除已购买的    │
                            │    购物车商品      │
                            └─────────┬─────────┘
                                      │
                                      ▼
                            ┌───────────────────┐
                            │  8. 扣减库存        │
                            │  - 更新商品库存    │
                            │  - 增加销量        │
                            └─────────┬─────────┘
                                      │
                                      ▼
                            ┌───────────────────┐
                            │  9. 返回订单信息    │
                            └───────────────────┘
```

**核心代码实现：**

```java
@PostMapping
public ResponseEntity<Map<String, Object>> createOrder(
        HttpServletRequest request, 
        @RequestBody Map<String, Object> orderData) {
    Long userId = (Long) request.getAttribute("userId");
    Map<String, Object> result = new HashMap<>();
    
    try {
        Long addressId = Long.valueOf(orderData.get("addressId").toString());
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = 
            (List<Map<String, Object>>) orderData.get("items");
        
        // 调用Service层处理复杂业务逻辑
        Order order = orderService.createOrder(userId, addressId, items);
        
        result.put("success", true);
        result.put("message", "订单创建成功");
        result.put("data", order);
        return ResponseEntity.ok(result);
    } catch (Exception e) {
        result.put("success", false);
        result.put("message", e.getMessage());
        return ResponseEntity.ok(result);
    }
}
```

```java
// OrderServiceImpl 实现
@Override
@Transactional  // 添加事务支持
public Order createOrder(Long userId, Long addressId, List<Map<String, Object>> items) {
    // 1. 验证收货地址
    Address address = addressService.getById(addressId);
    if (address == null || !address.getUserId().equals(userId)) {
        throw new RuntimeException("收货地址不存在");
    }
    
    // 2. 计算订单总金额
    BigDecimal totalAmount = BigDecimal.ZERO;
    List<OrderItem> orderItems = new ArrayList<>();
    
    for (Map<String, Object> item : items) {
        Long productId = Long.valueOf(item.get("productId").toString());
        Integer quantity = Integer.valueOf(item.get("quantity").toString());
        
        // 查询商品
        Product product = productService.getById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在: " + productId);
        }
        if (product.getStock() < quantity) {
            throw new RuntimeException("商品库存不足: " + product.getName());
        }
        
        // 计算小计
        BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
        totalAmount = totalAmount.add(subtotal);
        
        // 构建订单明细
        OrderItem orderItem = new OrderItem();
        orderItem.setProductId(productId);
        orderItem.setProductName(product.getName());
        orderItem.setProductImage(product.getImage());
        orderItem.setPrice(product.getPrice());
        orderItem.setQuantity(quantity);
        orderItem.setReviewed(0);
        orderItems.add(orderItem);
        
        // 3. 扣减库存
        product.setStock(product.getStock() - quantity);
        product.setSalesCount(product.getSalesCount() + quantity);
        productService.updateById(product);
    }
    
    // 4. 生成订单号
    String orderNo = generateOrderNo();
    
    // 5. 创建订单主记录
    Order order = new Order();
    order.setUserId(userId);
    order.setOrderNo(orderNo);
    order.setTotalAmount(totalAmount);
    order.setPayAmount(totalAmount);  // 暂未考虑优惠
    order.setStatus("pending_payment");
    order.setAddressId(addressId);
    order.setReceiver(address.getReceiver());
    order.setPhone(address.getPhone());
    order.setShippingAddress(address.getProvince() + address.getCity() 
            + address.getDistrict() + address.getDetailAddress());
    orderMapper.insert(order);
    
    // 6. 保存订单明细
    for (OrderItem item : orderItems) {
        item.setOrderId(order.getId());
        orderItemMapper.insert(item);
    }
    
    // 7. 清空购物车
    List<Long> productIds = items.stream()
        .map(i -> Long.valueOf(i.get("productId").toString()))
        .collect(Collectors.toList());
    cartService.removeByUserIdAndProductIds(userId, productIds);
    
    return order;
}

/**
 * 生成唯一订单号
 * 格式: ORD + yyyyMMddHHmmss + 4位随机数
 */
private String generateOrderNo() {
    String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
    int random = (int) (Math.random() * 10000);
    return "ORD" + timestamp + String.format("%04d", random);
}
```

##### 3.5.4.2 获取订单列表

**接口地址：** `GET /api/orders`

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| pageNum | int | 否 | 页码，默认1 |
| pageSize | int | 否 | 每页条数，默认10 |
| status | String | 否 | 订单状态筛选 |

**实现代码：**

```java
@GetMapping
public ResponseEntity<Map<String, Object>> getMyOrders(
        HttpServletRequest request,
        @RequestParam(defaultValue = "1") int pageNum,
        @RequestParam(defaultValue = "10") int pageSize,
        @RequestParam(required = false) String status) {
    
    Long userId = (Long) request.getAttribute("userId");
    Map<String, Object> result = new HashMap<>();
    
    Page<Order> page = orderService.findByUserId(userId, pageNum, pageSize, status);
    
    result.put("success", true);
    result.put("list", page.getRecords());
    result.put("total", page.getTotal());
    result.put("pages", page.getPages());
    return ResponseEntity.ok(result);
}
```

##### 3.5.4.3 订单操作

**取消订单：** `PUT /api/orders/{id}/cancel`
```java
// 实现逻辑：
// 1. 验证订单归属
// 2. 验证订单状态（只有待付款可以取消）
// 3. 更新订单状态为cancelled
// 4. 恢复商品库存
```

**确认收货：** `PUT /api/orders/{id}/receive`
```java
// 实现逻辑：
// 1. 验证订单归属
// 2. 验证订单状态（只有已发货可以确认）
// 3. 更新订单状态为completed
// 4. 设置收货时间
```

**提交评价：** `POST /api/orders/{id}/review`
```java
// 实现逻辑：
// 1. 验证订单归属
// 2. 验证订单已完成
// 3. 更新订单明细的评价信息
// 4. 设置reviewed=1
```

#### 3.5.5 管理员订单操作

##### 发货接口

**接口地址：** `PUT /api/admin/orders/{id}/ship`

**请求参数：**
```json
{
  "logisticsNo": "SF1234567890"
}
```

```java
@PutMapping("/admin/orders/{id}/ship")
public ResponseEntity<Map<String, Object>> shipOrder(
        @PathVariable Long id, 
        @RequestBody Map<String, String> data) {
    Map<String, Object> result = new HashMap<>();
    
    Order order = orderService.getById(id);
    if (order == null) {
        result.put("success", false);
        result.put("message", "订单不存在");
        return ResponseEntity.ok(result);
    }
    
    if (!"paid".equals(order.getStatus()) && !"pending_ship".equals(order.getStatus())) {
        result.put("success", false);
        result.put("message", "订单状态不允许发货");
        return ResponseEntity.ok(result);
    }
    
    order.setStatus("shipped");
    order.setLogisticsNo(data.get("logisticsNo"));
    order.setShipTime(LocalDateTime.now());
    orderService.updateById(order);
    
    result.put("success", true);
    result.put("message", "发货成功");
    return ResponseEntity.ok(result);
}
```

#### 3.5.6 模块创新点

1. **订单号生成策略**：采用时间戳+随机数，保证高并发下订单号唯一
2. **商品信息冗余**：订单明细保存商品快照，支持历史订单展示
3. **库存与销量联动**：下单时同步扣减库存、增加销量
4. **完整状态流转**：覆盖订单全生命周期
5. **事务保障**：创建订单使用@Transactional保证数据一致性

---

### 3.6 分类管理模块

#### 3.6.1 模块概述

商品分类管理采用树形结构设计，支持多级分类，便于商品组织和管理。

#### 3.6.2 数据模型

```java
@Data
@TableName("categories")
public class Category implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long parentId;    // 父分类ID，顶级为0
    private String name;      // 分类名称
    private String icon;      // 分类图标
    private Integer sortOrder; // 排序
    private Integer level;    // 层级（1=一级,2=二级）
}
```

#### 3.6.3 分类树结构

```
├── 手机通讯 (level=1, parentId=0)
│   ├── 智能手机 (level=2, parentId=1)
│   └── 老人手机 (level=2, parentId=1)
├── 电脑办公 (level=1, parentId=0)
│   ├── 笔记本电脑 (level=2, parentId=2)
│   └── 办公设备 (level=2, parentId=2)
└── 服装鞋帽 (level=1, parentId=0)
    ├── 男装 (level=2, parentId=3)
    └── 女装 (level=2, parentId=3)
```

#### 3.6.4 接口设计

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/categories` | GET | 获取所有分类 |
| `/api/categories/level/{level}` | GET | 按层级获取 |
| `/api/categories/parent/{parentId}` | GET | 获取子分类 |
| `/api/admin/categories` | POST | 添加分类 |
| `/api/admin/categories/{id}` | PUT | 更新分类 |
| `/api/admin/categories/{id}` | DELETE | 删除分类 |

---

## 第四章 关键技术实现

### 4.1 JWT无状态认证

#### 4.1.1 认证流程图

```
┌────────────────────────────────────────────────────────────────────────────┐
│                           JWT 认证完整流程                                   │
└────────────────────────────────────────────────────────────────────────────┘

  用户端                    过滤器/拦截器                    业务层
    │                            │                            │
    │ ───── 登录请求 ────────────►│                            │
    │                            │ 验证用户名密码               │
    │                            │ ───────────────────────────►│
    │                            │ ◄───────────────────────────│  查询数据库
    │                            │                             │
    │                            │ 生成Token                   │
    │                            │ (包含userId,role,exp)       │
    │ ◄─── 返回Token ────────────│                             │
    │                            │                             │
    │ ───── 业务请求 ────────────►│                            │
    │  Header:                   │                             │
    │  Authorization:           │                             │
    │  Bearer eyJhbGci...       │                             │
    │                            │                             │
    │                            │ 解析Token                   │
    │                            │ 验证签名                    │
    │                            │ 检查过期                    │
    │                            │                             │
    │                            │ 提取userId存入              │
    │                            │ request.attribute           │
    │                            │ ───────────────────────────►│
    │                            │                             │
    │                            │ ◄──────────────────────────│
    │                            │     处理业务逻辑             │
    │                            │     返回数据                │
    │ ◄─── 业务响应 ─────────────│                             │
    │                            │                             │
```

#### 4.1.2 Token结构

JWT由三部分组成：Header(头部)、Payload(载荷)、Signature(签名)

```
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIiwiZXhwIjoxNzEwMDAwMDAwfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c
─────────────────┬─────────────────────────────────────────────────┬─────────────────
      Header     │                    Payload                      │    Signature
```

**Header:**
```json
{
  "alg": "HS256",
  "typ": "JWT"
}
```

**Payload (载荷):**
```json
{
  "sub": "1",              // 用户ID
  "username": "admin",     // 用户名
  "role": "admin",         // 角色
  "iat": 1710000000,      // 签发时间
  "exp": 1710086400       // 过期时间 (24小时后)
}
```

### 4.2 跨域处理

```java
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
```

### 4.3 MyBatis-Plus配置

```java
@Configuration
public class MybatisPlusConfig {
    
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 分页插件
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor());
        return interceptor;
    }
}
```

---

## 第五章 数据库设计

### 5.1 ER图

```
┌──────────────────┐     ┌──────────────────┐     ┌──────────────────┐
│      users       │     │    categories    │     │     products     │
├──────────────────┤     ├──────────────────┤     ├──────────────────┤
│ id (PK)          │◄───┐├──────────────────┤◄───┐│ id (PK)          │
│ username         │    ││ id (PK)          │    ││ category_id (FK)│
│ password         │    ││ parent_id        │    ││ name            │
│ nickname         │    ││ name             │    ││ price           │
│ avatar           │    ││ level            │    ││ original_price  │
│ email            │    ││ sort_order       │    ││ stock           │
│ phone            │    │└──────────────────┘    ││ sales_count     │
│ status           │    │           │             ││ image           │
│ role             │    │           │             ││ description     │
│ created_at       │    │           │             ││ is_featured     │
└──────────────────┘    │           │             ││ is_active       │
       │                │           │             └──────────────────┘
       │                │           │                      │
       │                │           └──────────────────────┘
       │                │                                  │
       ▼                ▼                                  ▼
┌──────────────────┐ ┌──────────────────┐ ┌──────────────────────────────┐
│    addresses     │ │   cart_items      │ │           orders             │
├──────────────────┤ ├──────────────────┤ ├──────────────────────────────┤
│ id (PK)          │ │ id (PK)          │ │ id (PK)                      │
│ user_id (FK)─────┼►│ user_id (FK)─────┼►│ user_id (FK)─────────────────┼►
│ receiver         │ │ product_id (FK)─┼─┤│ order_no                     │
│ phone            │ │ quantity        │ │ │ total_amount                │
│ province         │ │ selected        │ │ │ pay_amount                  │
│ city             │ └──────────────────┘ │ │ status                      │
│ district         │                    │ │ address_id (FK)             │
│ detail_address   │                    │ │ receiver                    │
│ is_default       │                    │ │ phone                       │
└──────────────────┘                    │ │ shipping_address           │
                                         │ │ logistics_no               │
                                         │ └─────────────────────────────┘
                                         │              │
                                         │              │
                                         │              ▼
                                         │  ┌──────────────────────────────┐
                                         │  │        order_items           │
                                         │  ├──────────────────────────────┤
                                         └─►│ id (PK)                     │
                                            │ order_id (FK)───────────────┘
                                            │ product_id (FK)
                                            │ product_name
                                            │ product_image
                                            │ price
                                            │ quantity
                                            │ reviewed
                                            │ review
                                            └──────────────────────────────┘
```

### 5.2 建表SQL

```sql
-- 用户表
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像URL',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    status TINYINT DEFAULT 1 COMMENT '状态: 1正常 0禁用',
    role VARCHAR(20) DEFAULT 'user' COMMENT '角色: user/admin',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_phone (phone),
    INDEX idx_email (email)
) COMMENT '用户表';

-- 商品表
CREATE TABLE products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_id BIGINT NOT NULL COMMENT '分类ID',
    name VARCHAR(200) NOT NULL COMMENT '商品名称',
    price DECIMAL(10,2) NOT NULL COMMENT '售价',
    original_price DECIMAL(10,2) COMMENT '原价',
    stock INT DEFAULT 0 COMMENT '库存',
    sales_count INT DEFAULT 0 COMMENT '销量',
    image VARCHAR(255) COMMENT '主图',
    images TEXT COMMENT '图片列表JSON',
    description TEXT COMMENT '详细描述',
    is_featured TINYINT DEFAULT 0 COMMENT '推荐: 0否 1是',
    is_active TINYINT DEFAULT 1 COMMENT '上架: 0否 1是',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category_id),
    INDEX idx_name (name),
    INDEX idx_active (is_active),
    INDEX idx_featured (is_featured)
) COMMENT '商品表';

-- 分类表
CREATE TABLE categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    icon VARCHAR(255) COMMENT '图标URL',
    sort_order INT DEFAULT 0 COMMENT '排序',
    level INT DEFAULT 1 COMMENT '层级',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_parent (parent_id),
    INDEX idx_level (level)
) COMMENT '商品分类表';

-- 收货地址表
CREATE TABLE addresses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    receiver VARCHAR(50) NOT NULL COMMENT '收货人',
    phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    province VARCHAR(50) COMMENT '省份',
    city VARCHAR(50) COMMENT '城市',
    district VARCHAR(50) COMMENT '区县',
    detail_address VARCHAR(200) COMMENT '详细地址',
    postal_code VARCHAR(10) COMMENT '邮政编码',
    is_default TINYINT DEFAULT 0 COMMENT '默认: 0否 1是',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user (user_id)
) COMMENT '收货地址表';

-- 购物车表
CREATE TABLE cart_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    quantity INT NOT NULL DEFAULT 1 COMMENT '数量',
    selected TINYINT DEFAULT 1 COMMENT '选中: 0否 1是',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_product (user_id, product_id),
    INDEX idx_user (user_id),
    INDEX idx_product (product_id)
) COMMENT '购物车表';

-- 订单表
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '订单总额',
    pay_amount DECIMAL(10,2) COMMENT '实付金额',
    status VARCHAR(20) NOT NULL COMMENT '订单状态',
    address_id BIGINT COMMENT '收货地址ID',
    receiver VARCHAR(50) COMMENT '收货人',
    phone VARCHAR(20) COMMENT '联系电话',
    shipping_address VARCHAR(255) COMMENT '收货地址',
    logistics_no VARCHAR(50) COMMENT '物流单号',
    pay_time DATETIME COMMENT '支付时间',
    ship_time DATETIME COMMENT '发货时间',
    receive_time DATETIME COMMENT '收货时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user (user_id),
    INDEX idx_order_no (order_no),
    INDEX idx_status (status)
) COMMENT '订单表';

-- 订单明细表
CREATE TABLE order_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL COMMENT '订单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_name VARCHAR(200) NOT NULL COMMENT '商品名称',
    product_image VARCHAR(255) COMMENT '商品图片',
    price DECIMAL(10,2) NOT NULL COMMENT '购买单价',
    quantity INT NOT NULL COMMENT '购买数量',
    reviewed TINYINT DEFAULT 0 COMMENT '已评价: 0否 1是',
    review TEXT COMMENT '评价内容',
    review_time DATETIME COMMENT '评价时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_order (order_id),
    INDEX idx_product (product_id)
) COMMENT '订单明细表';
```

---

## 第六章 系统测试

### 6.1 接口测试用例

#### 6.1.1 用户认证模块

| 用例ID | 功能 | 请求方式 | 请求路径 | 测试数据 | 预期结果 |
|-------|------|---------|---------|---------|---------|
| AUTH_01 | 用户注册 | POST | /api/auth/register | {username:"test",password:"123456"} | 返回token,success:true |
| AUTH_02 | 用户名重复 | POST | /api/auth/register | {username:"admin",password:"123"} | success:false,message:"用户名已存在" |
| AUTH_03 | 用户登录 | POST | /api/auth/login | {username:"admin",password:"admin123"} | 返回token,role:"admin" |
| AUTH_04 | 错误密码 | POST | /api/auth/login | {username:"admin",password:"wrong"} | success:false |
| AUTH_05 | 修改密码 | PUT | /api/auth/password | {oldPassword:"123",newPassword:"456"} | success:true |

#### 6.1.2 商品管理模块

| 用例ID | 功能 | 请求方式 | 请求路径 | 测试数据 | 预期结果 |
|-------|------|---------|---------|---------|---------|
| PROD_01 | 获取推荐 | GET | /api/products/featured | - | 返回推荐商品列表 |
| PROD_02 | 商品搜索 | GET | /api/products/search?keyword=iPhone | - | 返回匹配商品 |
| PROD_03 | 分类商品 | GET | /api/products/category/1 | - | 返回该分类商品 |
| PROD_04 | 添加商品 | POST | /api/admin/products | {name:"测试",price:99.99} | 返回商品ID |

#### 6.1.3 购物车模块

| 用例ID | 功能 | 请求方式 | 请求路径 | 测试数据 | 预期结果 |
|-------|------|---------|---------|---------|---------|
| CART_01 | 查看购物车 | GET | /api/cart | Header带token | 返回购物车列表 |
| CART_02 | 添加购物车 | POST | /api/cart | {productId:1,quantity:2} | success:true |
| CART_03 | 更新数量 | PUT | /api/cart/1 | {quantity:5} | success:true |
| CART_04 | 删除商品 | DELETE | /api/cart/1 | - | success:true |

#### 6.1.4 订单模块

| 用例ID | 功能 | 请求方式 | 请求路径 | 测试数据 | 预期结果 |
|-------|------|---------|---------|---------|---------|
| ORD_01 | 创建订单 | POST | /api/orders | {addressId:1,items:[...]} | 返回订单号 |
| ORD_02 | 订单列表 | GET | /api/orders | - | 返回分页订单 |
| ORD_03 | 取消订单 | PUT | /api/orders/1/cancel | - | status:cancelled |
| ORD_04 | 确认收货 | PUT | /api/orders/1/receive | - | status:completed |

---

## 第七章 总结与展望

### 7.1 项目总结

本电商系统基于 Spring Boot + Vue 3 技术栈，采用前后端分离架构，实现了以下核心功能：

1. **用户模块**：注册、登录、密码管理、个人信息维护
2. **商品模块**：商品展示、搜索、分类浏览、管理员CRUD
3. **购物车模块**：添加、修改、勾选、删除
4. **订单模块**：创建、支付、发货、收货、评价
5. **安全认证**：JWT无状态认证、BCrypt密码加密

### 7.2 技术亮点

1. **前后端分离**：标准REST API，松耦合
2. **JWT无状态认证**：支持分布式部署
3. **MyBatis-Plus**：高效ORM，减少样板代码
4. **Spring Security**：统一安全管理
5. **事务控制**：保证数据一致性

### 7.3 待完善功能

1. 集成真实支付接口（支付宝/微信支付）
2. 实现消息队列（订单超时取消）
3. 添加缓存层（Redis）
4. 实现分布式Session
5. 增加商品评价功能
6. 添加物流查询接口

---

## 附录

### 附录A：配置文件

**application.yml**
```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ecommerce?useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver

mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  global-config:
    db-config:
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0

jwt:
  secret: ecommerce-secret-key-2024
  expiration: 86400000
```

### 附录B：API响应示例

**成功响应：**
```json
{
  "success": true,
  "message": "操作成功",
  "data": {
    "id": 1,
    "username": "admin"
  }
}
```

**分页响应：**
```json
{
  "success": true,
  "list": [...],
  "total": 100,
  "pages": 10,
  "current": 1
}
```

**错误响应：**
```json
{
  "success": false,
  "message": "用户名或密码错误"
}
```
