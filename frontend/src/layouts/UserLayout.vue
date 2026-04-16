<template>
  <div class="main-container">
    <!-- Header -->
    <header class="main-header">
      <div class="header-content">
        <div class="logo" @click="$router.push('/')">
          <el-icon :size="28"><Shop /></el-icon>
          <span>电商商城</span>
        </div>
        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索商品"
            @keyup.enter="handleSearch"
          >
            <template #append>
              <el-button :icon="Search" @click="handleSearch" />
            </template>
          </el-input>
        </div>
        <div class="header-actions">
          <el-badge :value="cartCount" :hidden="cartCount === 0" class="cart-badge">
            <el-button :icon="ShoppingCart" @click="$router.push('/cart')">购物车</el-button>
          </el-badge>
          <template v-if="isLoggedIn">
            <el-dropdown @command="handleUserCommand">
              <el-button :icon="User">{{ username }}</el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="user">个人中心</el-dropdown-item>
                  <el-dropdown-item command="orders">我的订单</el-dropdown-item>
                  <el-dropdown-item command="admin" v-if="isAdmin">管理后台</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button @click="$router.push('/login')">登录</el-button>
            <el-button type="primary" @click="$router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </header>
    <!-- Main Content -->
    <main class="main-content">
      <router-view />
    </main>
    <!-- Footer -->
    <footer class="main-footer">
      <div class="footer-content">
        <p>&copy; 2026 电商商城. All rights reserved.</p>
      </div>
    </footer>
    <!-- AI 智能客服 -->
    <AiChat />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Shop, Search, ShoppingCart, User } from '@element-plus/icons-vue'
import { cartApi } from '../api'
import { isLoggedIn, username, isAdmin, logout as authLogout } from '../stores/auth'
import AiChat from '../components/AiChat.vue'

const router = useRouter()
const searchKeyword = ref('')
const cartCount = ref(0)

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/category', query: { keyword: searchKeyword.value } })
  }
}

const handleUserCommand = (command) => {
  switch (command) {
    case 'user':
      router.push('/user')
      break
    case 'orders':
      router.push('/orders')
      break
    case 'admin':
      router.push('/admin')
      break
    case 'logout':
      authLogout()
      router.push('/')
      break
  }
}

const fetchCartCount = async () => {
  if (isLoggedIn.value) {
    try {
      const data = await cartApi.getCart()
      cartCount.value = data.filter(item => item.selected).reduce((sum, item) => sum + item.quantity, 0)
    } catch (e) {
      console.error(e)
    }
  }
}

onMounted(() => {
  fetchCartCount()
})
</script>

<style scoped>
.main-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.main-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 16px 20px;
  display: flex;
  align-items: center;
  gap: 24px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: 600;
  color: #409eff;
  cursor: pointer;
}

.search-box {
  flex: 1;
  max-width: 500px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.cart-badge :deep(.el-badge__content) {
  background-color: #f56c6c;
}

.main-content {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 20px;
}

.main-footer {
  background: #fff;
  padding: 20px 0;
  text-align: center;
  color: #909399;
  font-size: 14px;
}
</style>
