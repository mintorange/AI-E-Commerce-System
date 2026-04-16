<template>
  <div class="category-page">
    <div class="category-sidebar">
      <div class="sidebar-title">商品分类</div>
      <el-menu
        :default-active="activeCategory"
        @select="handleCategorySelect"
      >
        <el-menu-item index="all">
          <el-icon><Grid /></el-icon>
          <span>全部商品</span>
        </el-menu-item>
        <el-menu-item
          v-for="category in categories"
          :key="category.id"
          :index="String(category.id)"
        >
          <el-icon><Folder /></el-icon>
          <span>{{ category.name }}</span>
        </el-menu-item>
      </el-menu>
    </div>
    <div class="category-content">
      <div class="content-header">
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
      <div class="product-list" v-loading="loading">
        <div
          v-for="product in products"
          :key="product.id"
          class="product-card"
          @click="$router.push(`/product/${product.id}`)"
        >
          <div class="product-image">
            <img :src="product.image || 'https://via.placeholder.com/200'" :alt="product.name" />
          </div>
          <div class="product-info">
            <h3 class="product-name">{{ product.name }}</h3>
            <p class="product-desc">{{ product.description || '优质商品' }}</p>
            <div class="product-price">
              <span class="price">¥{{ product.price }}</span>
              <span class="sales">销量 {{ product.salesCount || 0 }}</span>
            </div>
          </div>
        </div>
        <el-empty v-if="!loading && products.length === 0" description="暂无商品" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Grid, Folder, Search } from '@element-plus/icons-vue'
import { productApi, categoryApi } from '../../api'

const route = useRoute()
const categories = ref([])
const products = ref([])
const activeCategory = ref('all')
const searchKeyword = ref('')
const loading = ref(false)

const fetchCategories = async () => {
  try {
    const data = await categoryApi.getAll()
    // Filter only level 1 categories for sidebar
    categories.value = (data?.data || data || []).filter(c => c.level === 1)
  } catch (e) {
    console.error(e)
  }
}

const fetchProducts = async () => {
  loading.value = true
  try {
    let data
    if (searchKeyword.value) {
      data = await productApi.search(searchKeyword.value)
    } else if (activeCategory.value === 'all') {
      data = await productApi.getFeatured()
    } else {
      data = await productApi.getByCategory(activeCategory.value)
    }
    products.value = data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleCategorySelect = (index) => {
  activeCategory.value = index
  searchKeyword.value = ''
  fetchProducts()
}

const handleSearch = () => {
  activeCategory.value = 'all'
  fetchProducts()
}

watch(() => route.query, (query) => {
  if (query.categoryId) {
    activeCategory.value = String(query.categoryId)
    fetchProducts()
  }
  if (query.keyword) {
    searchKeyword.value = query.keyword
    fetchProducts()
  }
}, { immediate: true })

onMounted(() => {
  fetchCategories()
  fetchProducts()
})
</script>

<style scoped>
.category-page {
  display: flex;
  gap: 20px;
  min-height: 600px;
}

.category-sidebar {
  width: 200px;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}

.sidebar-title {
  padding: 16px;
  font-size: 16px;
  font-weight: 600;
  border-bottom: 1px solid #eee;
}

.category-content {
  flex: 1;
}

.content-header {
  margin-bottom: 20px;
}

.product-list {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.product-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.product-image {
  width: 100%;
  height: 200px;
  overflow: hidden;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-info {
  padding: 12px;
}

.product-name {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-desc {
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-price {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price {
  color: #f56c6c;
  font-size: 18px;
  font-weight: 600;
}

.sales {
  font-size: 12px;
  color: #909399;
}
</style>
