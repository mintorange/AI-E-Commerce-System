<template>
  <div class="home-page">
    <!-- Banner -->
    <div class="banner">
      <el-carousel height="400px" indicator-position="outside">
        <el-carousel-item v-for="item in banners" :key="item.id">
          <img :src="item.image" :alt="item.title" class="banner-image" />
        </el-carousel-item>
      </el-carousel>
    </div>
    <!-- Categories -->
    <div class="section">
      <h2 class="section-title">商品分类</h2>
      <div class="category-grid">
        <div
          v-for="category in categories"
          :key="category.id"
          class="category-card"
          @click="$router.push({ path: '/category', query: { categoryId: category.id } })"
        >
          <el-icon :size="32"><Folder /></el-icon>
          <span>{{ category.name }}</span>
        </div>
      </div>
    </div>
    <!-- Featured Products -->
    <div class="section">
      <h2 class="section-title">热门推荐</h2>
      <div class="product-grid">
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
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { productApi, categoryApi } from '../../api'
import { Folder } from '@element-plus/icons-vue'

const products = ref([])
const categories = ref([])
const banners = ref([
  { id: 1, title: '电子产品优惠', image: '/images/banner1.jpg' },
  { id: 2, title: '时尚服饰', image: '/images/banner2.jpg' },
  { id: 3, title: '美食专区', image: '/images/banner3.jpg' }
])

const fetchData = async () => {
  try {
    const [productsData, categoriesData] = await Promise.all([
      productApi.getFeatured(),
      categoryApi.getAll()
    ])
    products.value = productsData || []
    categories.value = (categoriesData?.data || categoriesData || []).filter(c => c.level === 1)
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.home-page {
  padding: 20px 0;
}

.banner {
  margin-bottom: 40px;
  border-radius: 8px;
  overflow: hidden;
}

.banner-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.section {
  margin-bottom: 40px;
}

.section-title {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 20px;
  padding-left: 12px;
  border-left: 4px solid #409eff;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 16px;
}

.category-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 24px 16px;
  background: #fff;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.category-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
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
