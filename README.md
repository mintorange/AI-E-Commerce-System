# 电商系统

基于 Vue3 + Express 的电商平台系统

## 快速启动

### 方法一：双击运行
直接双击 `启动系统.bat` 脚本，系统会自动安装依赖并启动服务。

### 方法二：手动启动

#### 1. 启动后端
```bash
cd backend
npm install
npm start
```

#### 2. 启动前端
```bash
cd frontend
npm install
npm run dev
```

## 访问地址

- **前端页面**: http://localhost:3000
- **后端API**: http://localhost:8080

## 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 普通用户 | user1 | 123456 |

## 功能说明

### 用户端功能
- 用户注册/登录
- 商品浏览与搜索
- 购物车
- 订单管理
- 收货地址管理
- 个人中心

### 后台管理功能
- 用户管理（查看、冻结/解封）
- 商品管理（增删改查、上架/下架、首页推荐）
- 分类管理（一级/二级分类）
- 订单管理（查看、发货、关闭）
- 系统设置（修改密码）

## 技术栈

- **前端**: Vue3 + Element Plus + Vue Router + Pinia
- **后端**: Express + JWT + bcryptjs

## 项目结构

```
0317project/
├── 启动系统.bat        # 一键启动脚本
├── 安装依赖.bat        # 仅安装依赖
├── frontend/          # 前端项目
│   ├── src/
│   │   ├── api/       # API接口
│   │   ├── views/     # 页面组件
│   │   ├── router/    # 路由配置
│   │   └── layouts/   # 布局组件
│   └── package.json
└── backend/          # 后端项目
    ├── server.js      # 服务入口
    └── package.json
```
