<template>
  <div class="product-detail" v-loading="loading">
    <div class="detail-container" v-if="product">
      <div class="detail-image">
        <el-image
          :src="product.image || 'https://via.placeholder.com/400'"
          :zoom-rate="1.2"
          :preview-src-list="imageList"
          fit="cover"
        />
      </div>
      <div class="detail-info">
        <h1 class="product-title">{{ product.name }}</h1>
        <p class="product-desc">{{ product.description || '优质商品，品质保证' }}</p>
        <div class="price-section">
          <span class="current-price">¥{{ product.price }}</span>
          <span class="original-price" v-if="product.originalPrice">¥{{ product.originalPrice }}</span>
        </div>
        <div class="stock-info">
          <span>库存: {{ product.stock }}</span>
          <span>销量: {{ product.salesCount || 0 }}</span>
        </div>
        <div class="quantity-section">
          <span>数量:</span>
          <el-input-number v-model="quantity" :min="1" :max="product.stock" />
        </div>
        <div class="action-buttons">
          <el-button type="primary" size="large" @click="handleAddToCart">
            加入购物车
          </el-button>
          <el-button size="large" @click="handleBuyNow">立即购买</el-button>
        </div>
      </div>
    </div>
    <div class="detail-description" v-if="product">
      <el-divider />
      <h3>商品详情</h3>
      <div class="description-content" v-html="product.description || '暂无详情'"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { productApi, cartApi } from '../../api'

const route = useRoute()
const router = useRouter()
const product = ref(null)
const quantity = ref(1)
const loading = ref(false)

const imageList = computed(() => {
  if (product.value?.images) {
    try {
      return JSON.parse(product.value.images)
    } catch {
      return [product.value.image]
    }
  }
  return [product.value?.image || 'https://via.placeholder.com/400']
})

const fetchProduct = async () => {
  loading.value = true
  try {
    const data = await productApi.getDetail(route.params.id)
    product.value = data
  } catch (e) {
    ElMessage.error('获取商品信息失败')
  } finally {
    loading.value = false
  }
}

const handleAddToCart = async () => {
  try {
    await cartApi.addToCart(product.value.id, quantity.value)
    ElMessage.success('加入购物车成功')
  } catch (e) {
    ElMessage.error('加入购物车失败，请先登录')
  }
}

const handleBuyNow = async () => {
  try {
    await cartApi.addToCart(product.value.id, quantity.value)
    router.push('/cart')
  } catch (e) {
    ElMessage.error('操作失败，请先登录')
  }
}

onMounted(() => {
  fetchProduct()
})
</script>

<style scoped>
.product-detail {
  padding: 20px 0;
}

.detail-container {
  display: flex;
  gap: 40px;
  background: #fff;
  padding: 20px;
  border-radius: 8px;
}

.detail-image {
  width: 400px;
  height: 400px;
  border-radius: 8px;
  overflow: hidden;
}

.detail-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.detail-info {
  flex: 1;
}

.product-title {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 12px;
}

.product-desc {
  color: #909399;
  margin-bottom: 20px;
}

.price-section {
  margin-bottom: 20px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.current-price {
  font-size: 32px;
  color: #f56c6c;
  font-weight: 600;
}

.original-price {
  font-size: 16px;
  color: #909399;
  text-decoration: line-through;
  margin-left: 12px;
}

.stock-info {
  display: flex;
  gap: 20px;
  color: #909399;
  margin-bottom: 20px;
}

.quantity-section {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 30px;
}

.action-buttons {
  display: flex;
  gap: 16px;
}

.action-buttons .el-button {
  padding: 20px 40px;
}

.detail-description {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  margin-top: 20px;
}

.detail-description h3 {
  margin-bottom: 16px;
}

.description-content {
  color: #606266;
  line-height: 2;
}
</style>
