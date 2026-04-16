import express from 'express'
import cors from 'cors'
import bodyParser from 'body-parser'
import jwt from 'jsonwebtoken'
import bcrypt from 'bcryptjs'

const app = express()
const PORT = 8080
const JWT_SECRET = 'ecommerce-secret-key-2026'

app.use(cors())
app.use(bodyParser.json())
app.use(express.static('public'))

// In-memory database
const db = {
  users: [
    { id: 1, username: 'admin', password: bcrypt.hashSync('admin123', 10), nickname: '管理员', email: 'admin@example.com', role: 'admin', status: 1, createdAt: '2026-01-01' },
    { id: 2, username: 'user1', password: bcrypt.hashSync('123456', 10), nickname: '测试用户', email: 'user1@example.com', phone: '13800138000', role: 'user', status: 1, createdAt: '2026-01-15' }
  ],
  categories: [
    { id: 1, parentId: null, name: '电子产品', level: 1, icon: 'Phone', sortOrder: 1, createdAt: '2026-01-01' },
    { id: 2, parentId: null, name: '服装', level: 1, icon: 'Clothes', sortOrder: 2, createdAt: '2026-01-01' },
    { id: 3, parentId: null, name: '食品', level: 1, icon: 'Food', sortOrder: 3, createdAt: '2026-01-01' },
    { id: 4, parentId: 1, name: '手机', level: 2, sortOrder: 1, createdAt: '2026-01-01' },
    { id: 5, parentId: 1, name: '电脑', level: 2, sortOrder: 2, createdAt: '2026-01-01' },
    { id: 6, parentId: 2, name: '男装', level: 2, sortOrder: 1, createdAt: '2026-01-01' },
    { id: 7, parentId: 2, name: '女装', level: 2, sortOrder: 2, createdAt: '2026-01-01' }
  ],
  products: [
    { id: 1, categoryId: 4, name: 'iPhone 17 Pro', price: 7999, originalPrice: 8999, stock: 100, salesCount: 50, image: '/images/iphone17.jpg', description: 'Apple iPhone 15 Pro, 256GB', isFeatured: 1, isActive: 1, createdAt: '2026-01-01' },
    { id: 2, categoryId: 4, name: '华为 Mate 80', price: 5999, originalPrice: 6999, stock: 80, salesCount: 30, image: '/images/mate60.jpg', description: '华为 Mate 60 Pro', isFeatured: 1, isActive: 1, createdAt: '2026-01-01' },
    { id: 3, categoryId: 5, name: 'MacBook Pro', price: 12999, originalPrice: 14999, stock: 50, salesCount: 20, image: '/images/macbook_neo.jpg', description: 'Apple MacBook Pro 14寸', isFeatured: 1, isActive: 1, createdAt: '2026-01-01' },
    { id: 4, categoryId: 6, name: '商务衬衫', price: 299, originalPrice: 499, stock: 200, salesCount: 100, image: '/images/shirt.jpg', description: '纯棉商务衬衫', isFeatured: 0, isActive: 1, createdAt: '2026-01-01' },
    { id: 5, categoryId: 7, name: '连衣裙', price: 399, originalPrice: 599, stock: 150, salesCount: 80, image: '/images/skirt.png', description: '时尚连衣裙', isFeatured: 1, isActive: 1, createdAt: '2026-01-01' },
    { id: 6, categoryId: 3, name: '有机红茶', price: 88, originalPrice: 128, stock: 300, salesCount: 200, image: '/images/redtea.jpg', description: '优质有机红茶', isFeatured: 0, isActive: 1, createdAt: '2026-01-01' },
    { id: 7, categoryId: 3, name: '坚果礼盒', price: 168, originalPrice: 228, stock: 100, salesCount: 50, image: '/images/jianguo.jpg', description: '精选坚果礼盒', isFeatured: 1, isActive: 1, createdAt: '2026-01-01' }
  ],
  addresses: [
    { id: 1, userId: 2, receiver: '张三', phone: '13800138000', province: '广东省', city: '广州市', district: '天河区', detailAddress: '珠江新城花城大道88号', isDefault: 1, createdAt: '2026-01-15' },
    { id: 2, userId: 2, receiver: '李四', phone: '13900139000', province: '北京市', city: '北京市', district: '朝阳区', detailAddress: '建国路99号', isDefault: 0, createdAt: '2026-01-16' }
  ],
  cartItems: [],
  orders: [
    { id: 1, orderNo: '202603180001', userId: 2, totalAmount: 8298, payAmount: 8298, status: 'completed', addressId: 1, receiver: '张三', phone: '13800138000', shippingAddress: '广东省 广州市 天河区 珠江新城花城大道88号', logisticsNo: 'SF1234567890', payTime: '2026-03-17 10:00:00', shipTime: '2026-03-17 15:00:00', receiveTime: '2026-03-18 09:00:00', createdAt: '2026-03-17 09:30:00' },
    { id: 2, orderNo: '202603180002', userId: 2, totalAmount: 5999, payAmount: 5999, status: 'shipped', addressId: 1, receiver: '张三', phone: '13800138000', shippingAddress: '广东省 广州市 天河区 珠江新城花城大道88号', logisticsNo: 'YT9876543210', payTime: '2026-03-18 10:00:00', shipTime: '2026-03-18 14:00:00', createdAt: '2026-03-18 09:30:00' },
    { id: 3, orderNo: '202603180003', userId: 2, totalAmount: 299, payAmount: 299, status: 'pending_ship', addressId: 2, receiver: '李四', phone: '13900139000', shippingAddress: '北京市 北京市 朝阳区 建国路99号', payTime: '2026-03-18 16:00:00', createdAt: '2026-03-18 15:30:00' }
  ],
  orderItems: [
    { id: 1, orderId: 1, productId: 1, productName: 'iPhone 15 Pro', productImage: 'https://via.placeholder.com/400/409EFF/fff?text=iPhone', price: 7999, quantity: 1, reviewed: 1, review: '手机很好用', reviewTime: '2026-03-18 10:00:00', createdAt: '2026-03-17 09:30:00' },
    { id: 2, orderId: 1, productId: 3, productName: 'MacBook Pro', productImage: 'https://via.placeholder.com/400/409EFF/fff?text=MacBook', price: 12999, quantity: 1, reviewed: 0, createdAt: '2026-03-17 09:30:00' },
    { id: 3, orderId: 2, productId: 2, productName: '华为 Mate 60', productImage: 'https://via.placeholder.com/400/67C23A/fff?text=Huawei', price: 5999, quantity: 1, reviewed: 0, createdAt: '2026-03-18 09:30:00' },
    { id: 4, orderId: 3, productId: 4, productName: '商务衬衫', productImage: 'https://via.placeholder.com/400/E6A23C/fff?text=Shirt', price: 299, quantity: 1, reviewed: 0, createdAt: '2026-03-18 15:30:00' }
  ]
}

let userIdCounter = 3
let categoryIdCounter = 8
let productIdCounter = 8
let addressIdCounter = 3
let cartIdCounter = 1
let orderIdCounter = 4
let orderItemIdCounter = 5

// Helper functions
const generateToken = (user) => jwt.sign({ id: user.id, username: user.username, role: user.role }, JWT_SECRET, { expiresIn: '7d' })

const authenticate = (req, res, next) => {
  const authHeader = req.headers.authorization
  if (!authHeader) return res.status(401).json({ message: '未授权' })
  try {
    const token = authHeader.replace('Bearer ', '')
    const decoded = jwt.verify(token, JWT_SECRET)
    req.user = decoded
    next()
  } catch (e) {
    return res.status(401).json({ message: 'Token无效' })
  }
}

const authenticateAdmin = (req, res, next) => {
  authenticate(req, res, () => {
    if (req.user.role !== 'admin') return res.status(403).json({ message: '权限不足' })
    next()
  })
}

// ============ Auth APIs ============
// User login
app.post('/api/auth/login', async (req, res) => {
  const { username, password } = req.body
  const user = db.users.find(u => u.username === username)
  if (!user || !bcrypt.compareSync(password, user.password)) {
    return res.status(401).json({ message: '用户名或密码错误' })
  }
  res.json({ token: generateToken(user), username: user.username, role: user.role })
})

// User register
app.post('/api/auth/register', async (req, res) => {
  const { username, password } = req.body
  if (db.users.find(u => u.username === username)) {
    return res.status(400).json({ message: '用户名已存在' })
  }
  const newUser = { id: userIdCounter++, username, password: bcrypt.hashSync(password, 10), nickname: username, role: 'user', status: 1, createdAt: new Date().toLocaleString() }
  db.users.push(newUser)
  res.json({ token: generateToken(newUser), username: newUser.username, role: newUser.role })
})

app.post('/api/auth/logout', (req, res) => res.json({ success: true }))

// ============ User APIs ============
app.get('/api/user/profile', authenticate, (req, res) => {
  const user = db.users.find(u => u.id === req.user.id)
  res.json(user)
})

app.put('/api/user/profile', authenticate, (req, res) => {
  const user = db.users.find(u => u.id === req.user.id)
  Object.assign(user, req.body)
  res.json(user)
})

app.put('/api/user/password', authenticate, (req, res) => {
  const { oldPassword, newPassword } = req.body
  const user = db.users.find(u => u.id === req.user.id)
  if (!bcrypt.compareSync(oldPassword, user.password)) {
    return res.status(400).json({ message: '原密码错误' })
  }
  user.password = bcrypt.hashSync(newPassword, 10)
  res.json({ success: true })
})

app.get('/api/user/addresses', authenticate, (req, res) => {
  res.json(db.addresses.filter(a => a.userId === req.user.id))
})

app.post('/api/user/addresses', authenticate, (req, res) => {
  const newAddress = { id: addressIdCounter++, userId: req.user.id, ...req.body, createdAt: new Date().toLocaleString() }
  if (newAddress.isDefault) {
    db.addresses.filter(a => a.userId === req.user.id).forEach(a => a.isDefault = 0)
  }
  db.addresses.push(newAddress)
  res.json(newAddress)
})

app.put('/api/user/addresses/:id', authenticate, (req, res) => {
  const address = db.addresses.find(a => a.id === parseInt(req.params.id) && a.userId === req.user.id)
  if (!address) return res.status(404).json({ message: '地址不存在' })
  if (req.body.isDefault) {
    db.addresses.filter(a => a.userId === req.user.id).forEach(a => a.isDefault = 0)
  }
  Object.assign(address, req.body)
  res.json(address)
})

app.delete('/api/user/addresses/:id', authenticate, (req, res) => {
  const index = db.addresses.findIndex(a => a.id === parseInt(req.params.id) && a.userId === req.user.id)
  if (index === -1) return res.status(404).json({ message: '地址不存在' })
  db.addresses.splice(index, 1)
  res.json({ success: true })
})

app.put('/api/user/addresses/:id/default', authenticate, (req, res) => {
  const address = db.addresses.find(a => a.id === parseInt(req.params.id) && a.userId === req.user.id)
  if (!address) return res.status(404).json({ message: '地址不存在' })
  db.addresses.filter(a => a.userId === req.user.id).forEach(a => a.isDefault = 0)
  address.isDefault = 1
  res.json(address)
})

// ============ Product APIs ============
app.get('/api/products/featured', (req, res) => {
  res.json(db.products.filter(p => p.isFeatured && p.isActive))
})

app.get('/api/products/search', (req, res) => {
  const { keyword } = req.query
  let products = db.products.filter(p => p.isActive)
  if (keyword) {
    products = products.filter(p => p.name.includes(keyword) || p.description.includes(keyword))
  }
  res.json(products)
})

app.get('/api/products/category/:id', (req, res) => {
  const categoryId = parseInt(req.params.id)
  const category = db.categories.find(c => c.id === categoryId)
  if (!category) return res.json([])
  let productIds
  if (category.level === 1) {
    const childIds = db.categories.filter(c => c.parentId === categoryId).map(c => c.id)
    productIds = [categoryId, ...childIds]
  } else {
    productIds = [categoryId]
  }
  res.json(db.products.filter(p => productIds.includes(p.categoryId) && p.isActive))
})

app.get('/api/products/:id', (req, res) => {
  const product = db.products.find(p => p.id === parseInt(req.params.id))
  if (!product) return res.status(404).json({ message: '商品不存在' })
  res.json(product)
})

app.get('/api/categories', (req, res) => {
  res.json(db.categories)
})

// ============ Cart APIs ============
app.get('/api/cart', authenticate, (req, res) => {
  const cartItems = db.cartItems.filter(c => c.userId === req.user.id)
  const result = cartItems.map(item => {
    const product = db.products.find(p => p.id === item.productId)
    return { ...item, productName: product?.name, productImage: product?.image, price: product?.price, stock: product?.stock }
  })
  res.json(result)
})

app.post('/api/cart', authenticate, (req, res) => {
  const { productId, quantity } = req.body
  let item = db.cartItems.find(c => c.userId === req.user.id && c.productId === productId)
  if (item) {
    item.quantity += quantity
  } else {
    item = { id: cartIdCounter++, userId: req.user.id, productId, quantity, selected: 1, createdAt: new Date().toLocaleString() }
    db.cartItems.push(item)
  }
  res.json(item)
})

app.put('/api/cart/:id', authenticate, (req, res) => {
  const item = db.cartItems.find(c => c.id === parseInt(req.params.id) && c.userId === req.user.id)
  if (!item) return res.status(404).json({ message: '商品不存在' })
  item.quantity = req.body.quantity
  res.json(item)
})

app.put('/api/cart/:id/select', authenticate, (req, res) => {
  const item = db.cartItems.find(c => c.id === parseInt(req.params.id) && c.userId === req.user.id)
  if (!item) return res.status(404).json({ message: '商品不存在' })
  item.selected = req.body.selected
  res.json(item)
})

app.put('/api/cart/selectAll', authenticate, (req, res) => {
  db.cartItems.filter(c => c.userId === req.user.id).forEach(c => c.selected = req.body.selected)
  res.json({ success: true })
})

app.delete('/api/cart/:id', authenticate, (req, res) => {
  const index = db.cartItems.findIndex(c => c.id === parseInt(req.params.id) && c.userId === req.user.id)
  if (index === -1) return res.status(404).json({ message: '商品不存在' })
  db.cartItems.splice(index, 1)
  res.json({ success: true })
})

// ============ Order APIs ============
app.post('/api/orders/preview', authenticate, (req, res) => {
  const { addressId, items } = req.body
  const address = db.addresses.find(a => a.id === addressId && a.userId === req.user.id)
  if (!address) return res.status(400).json({ message: '地址不存在' })
  const orderItems = items.map(item => {
    const product = db.products.find(p => p.id === item.productId)
    return { productId: item.productId, productName: product?.name, productImage: product?.image, price: product?.price, quantity: item.quantity }
  })
  res.json({ address, items: orderItems, totalAmount: orderItems.reduce((sum, i) => sum + i.price * i.quantity, 0) })
})

app.post('/api/orders', authenticate, (req, res) => {
  const { addressId, items } = req.body
  const address = db.addresses.find(a => a.id === addressId && a.userId === req.user.id)
  if (!address) return res.status(400).json({ message: '地址不存在' })
  const orderNo = `2026${String(orderIdCounter).padStart(6, '0')}`
  const totalAmount = items.reduce((sum, item) => {
    const product = db.products.find(p => p.id === item.productId)
    return sum + (product?.price || 0) * item.quantity
  }, 0)
  const newOrder = {
    id: orderIdCounter++,
    orderNo,
    userId: req.user.id,
    totalAmount,
    payAmount: totalAmount,
    status: 'pending_payment',
    addressId,
    receiver: address.receiver,
    phone: address.phone,
    shippingAddress: `${address.province} ${address.city} ${address.district} ${address.detailAddress}`,
    createdAt: new Date().toLocaleString()
  }
  db.orders.push(newOrder)
  const newItems = items.map(item => {
    const product = db.products.find(p => p.id === item.productId)
    return {
      id: orderItemIdCounter++,
      orderId: newOrder.id,
      productId: item.productId,
      productName: product?.name,
      productImage: product?.image,
      price: product?.price,
      quantity: item.quantity,
      reviewed: 0,
      createdAt: new Date().toLocaleString()
    }
  })
  db.orderItems.push(...newItems)
  db.cartItems = db.cartItems.filter(c => c.userId !== req.user.id)
  res.json(newOrder)
})

app.get('/api/orders', authenticate, (req, res) => {
  let orders = db.orders.filter(o => o.userId === req.user.id)
  if (req.query.status) {
    orders = orders.filter(o => o.status === req.query.status)
  }
  const result = orders.map(o => {
    const items = db.orderItems.filter(i => i.orderId === o.id)
    const user = db.users.find(u => u.id === o.userId)
    return { ...o, username: user?.username, items }
  })
  res.json(result)
})

app.get('/api/orders/:id', authenticate, (req, res) => {
  const order = db.orders.find(o => o.id === parseInt(req.params.id) && o.userId === req.user.id)
  if (!order) return res.status(404).json({ message: '订单不存在' })
  const items = db.orderItems.filter(i => i.orderId === order.id)
  const user = db.users.find(u => u.id === order.userId)
  res.json({ ...order, username: user?.username, items })
})

app.put('/api/orders/:id/cancel', authenticate, (req, res) => {
  const order = db.orders.find(o => o.id === parseInt(req.params.id) && o.userId === req.user.id)
  if (!order) return res.status(404).json({ message: '订单不存在' })
  if (order.status !== 'pending_payment') return res.status(400).json({ message: '订单无法取消' })
  order.status = 'cancelled'
  res.json(order)
})

app.put('/api/orders/:id/receive', authenticate, (req, res) => {
  const order = db.orders.find(o => o.id === parseInt(req.params.id) && o.userId === req.user.id)
  if (!order) return res.status(404).json({ message: '订单不存在' })
  if (order.status !== 'shipped') return res.status(400).json({ message: '订单无法确认收货' })
  order.status = 'completed'
  order.receiveTime = new Date().toLocaleString()
  res.json(order)
})

app.post('/api/orders/:id/review', authenticate, (req, res) => {
  const { itemId, review } = req.body
  const item = db.orderItems.find(i => i.id === itemId && i.orderId === parseInt(req.params.id))
  if (!item) return res.status(404).json({ message: '订单商品不存在' })
  item.reviewed = 1
  item.review = review
  item.reviewTime = new Date().toLocaleString()
  res.json(item)
})

// ============ Admin APIs ============
// Admin login
app.post('/api/admin/login', async (req, res) => {
  const { username, password } = req.body
  const user = db.users.find(u => u.username === username && u.role === 'admin')
  if (!user || !bcrypt.compareSync(password, user.password)) {
    return res.status(401).json({ message: '用户名或密码错误' })
  }
  res.json({ token: generateToken(user), username: user.username, role: user.role })
})

app.post('/api/admin/logout', (req, res) => res.json({ success: true }))

app.put('/api/admin/password', authenticateAdmin, (req, res) => {
  const { oldPassword, newPassword } = req.body
  const user = db.users.find(u => u.id === req.user.id)
  if (!bcrypt.compareSync(oldPassword, user.password)) {
    return res.status(400).json({ message: '原密码错误' })
  }
  user.password = bcrypt.hashSync(newPassword, 10)
  res.json({ success: true })
})

// Admin users
app.get('/api/admin/users', authenticateAdmin, (req, res) => {
  const { page = 1, size = 10, keyword } = req.query
  let users = [...db.users]
  if (keyword) {
    users = users.filter(u => u.username.includes(keyword))
  }
  const total = users.length
  users = users.slice((page - 1) * size, page * size)
  res.json({ list: users, total })
})

app.get('/api/admin/users/:id', authenticateAdmin, (req, res) => {
  const user = db.users.find(u => u.id === parseInt(req.params.id))
  if (!user) return res.status(404).json({ message: '用户不存在' })
  res.json(user)
})

app.put('/api/admin/users/:id/status', authenticateAdmin, (req, res) => {
  const user = db.users.find(u => u.id === parseInt(req.params.id))
  if (!user) return res.status(404).json({ message: '用户不存在' })
  user.status = req.body.status
  res.json(user)
})

app.get('/api/admin/users/:id/orders', authenticateAdmin, (req, res) => {
  const orders = db.orders.filter(o => o.userId === parseInt(req.params.id))
  res.json(orders)
})

// Admin categories
app.get('/api/admin/categories', authenticateAdmin, (req, res) => {
  res.json(db.categories)
})

app.post('/api/admin/categories', authenticateAdmin, (req, res) => {
  const newCategory = { id: categoryIdCounter++, ...req.body, createdAt: new Date().toLocaleString() }
  db.categories.push(newCategory)
  res.json(newCategory)
})

app.put('/api/admin/categories/:id', authenticateAdmin, (req, res) => {
  const category = db.categories.find(c => c.id === parseInt(req.params.id))
  if (!category) return res.status(404).json({ message: '分类不存在' })
  Object.assign(category, req.body)
  res.json(category)
})

app.delete('/api/admin/categories/:id', authenticateAdmin, (req, res) => {
  const index = db.categories.findIndex(c => c.id === parseInt(req.params.id))
  if (index === -1) return res.status(404).json({ message: '分类不存在' })
  db.categories.splice(index, 1)
  res.json({ success: true })
})

// Admin products
app.get('/api/admin/products', authenticateAdmin, (req, res) => {
  const { page = 1, size = 10, keyword, categoryId, isActive } = req.query
  let products = [...db.products]
  if (keyword) {
    products = products.filter(p => p.name.includes(keyword))
  }
  if (categoryId) {
    products = products.filter(p => p.categoryId === parseInt(categoryId))
  }
  if (isActive !== undefined) {
    products = products.filter(p => p.isActive === (isActive === '1' ? 1 : 0))
  }
  const total = products.length
  products = products.slice((page - 1) * size, page * size).map(p => {
    const category = db.categories.find(c => c.id === p.categoryId)
    return { ...p, categoryName: category?.name }
  })
  res.json({ list: products, total })
})

app.post('/api/admin/products', authenticateAdmin, (req, res) => {
  const newProduct = { id: productIdCounter++, ...req.body, salesCount: 0, createdAt: new Date().toLocaleString() }
  db.products.push(newProduct)
  res.json(newProduct)
})

app.put('/api/admin/products/:id', authenticateAdmin, (req, res) => {
  const product = db.products.find(p => p.id === parseInt(req.params.id))
  if (!product) return res.status(404).json({ message: '商品不存在' })
  Object.assign(product, req.body)
  res.json(product)
})

app.delete('/api/admin/products/:id', authenticateAdmin, (req, res) => {
  const index = db.products.findIndex(p => p.id === parseInt(req.params.id))
  if (index === -1) return res.status(404).json({ message: '商品不存在' })
  db.products.splice(index, 1)
  res.json({ success: true })
})

app.put('/api/admin/products/:id/status', authenticateAdmin, (req, res) => {
  const product = db.products.find(p => p.id === parseInt(req.params.id))
  if (!product) return res.status(404).json({ message: '商品不存在' })
  product.isActive = req.body.isActive ? 1 : 0
  res.json(product)
})

app.put('/api/admin/products/:id/featured', authenticateAdmin, (req, res) => {
  const product = db.products.find(p => p.id === parseInt(req.params.id))
  if (!product) return res.status(404).json({ message: '商品不存在' })
  product.isFeatured = req.body.isFeatured ? 1 : 0
  res.json(product)
})

// Admin orders
app.get('/api/admin/orders', authenticateAdmin, (req, res) => {
  const { page = 1, size = 10, orderNo, status } = req.query
  let orders = [...db.orders]
  if (orderNo) {
    orders = orders.filter(o => o.orderNo.includes(orderNo))
  }
  if (status) {
    orders = orders.filter(o => o.status === status)
  }
  const total = orders.length
  orders = orders.slice((page - 1) * size, page * size).map(o => {
    const user = db.users.find(u => u.id === o.userId)
    const items = db.orderItems.filter(i => i.orderId === o.id)
    return { ...o, username: user?.username, items }
  })
  res.json({ list: orders, total })
})

app.get('/api/admin/orders/:id', authenticateAdmin, (req, res) => {
  const order = db.orders.find(o => o.id === parseInt(req.params.id))
  if (!order) return res.status(404).json({ message: '订单不存在' })
  const user = db.users.find(u => u.id === order.userId)
  const items = db.orderItems.filter(i => i.orderId === order.id)
  res.json({ ...order, username: user?.username, items })
})

app.put('/api/admin/orders/:id/ship', authenticateAdmin, (req, res) => {
  const order = db.orders.find(o => o.id === parseInt(req.params.id))
  if (!order) return res.status(404).json({ message: '订单不存在' })
  if (order.status !== 'pending_ship') return res.status(400).json({ message: '订单状态不正确' })
  order.status = 'shipped'
  order.logisticsNo = req.body.logisticsNo
  order.shipTime = new Date().toLocaleString()
  res.json(order)
})

app.put('/api/admin/orders/:id/close', authenticateAdmin, (req, res) => {
  const order = db.orders.find(o => o.id === parseInt(req.params.id))
  if (!order) return res.status(404).json({ message: '订单不存在' })
  if (order.status !== 'pending_payment') return res.status(400).json({ message: '订单状态不正确' })
  order.status = 'cancelled'
  res.json(order)
})

app.listen(PORT, () => {
  console.log(`Server running at http://localhost:${PORT}`)
})
