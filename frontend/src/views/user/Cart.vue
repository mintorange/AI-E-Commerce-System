<template>
  <div class="cart-page">
    <div class="cart-header">
      <h2>购物车</h2>
      <span class="item-count">({{ cartItems.length }} 件商品)</span>
    </div>
    <div class="cart-container" v-loading="loading">
      <div class="cart-list" v-if="cartItems.length > 0">
        <div class="cart-item" v-for="item in cartItems" :key="item.id">
          <el-checkbox
            v-model="item.selected"
            @change="handleToggleSelect(item.id, item.selected)"
          />
          <div class="item-image" @click="$router.push(`/product/${item.productId}`)">
            <img :src="item.productImage || 'https://via.placeholder.com/80'" :alt="item.productName" />
          </div>
          <div class="item-info">
            <h4 @click="$router.push(`/product/${item.productId}`)">{{ item.productName }}</h4>
            <p class="item-price">¥{{ item.price }}</p>
          </div>
          <div class="item-actions">
            <el-input-number
              v-model="item.quantity"
              :min="1"
              :max="item.stock"
              @change="handleQuantityChange(item.id, item.quantity)"
            />
            <el-button
              type="danger"
              :icon="Delete"
              circle
              @click="handleRemove(item.id)"
            />
          </div>
        </div>
      </div>
      <el-empty v-else description="购物车是空的" />
    </div>
    <div class="cart-footer" v-if="cartItems.length > 0">
      <div class="footer-left">
        <el-checkbox
          v-model="isAllSelected"
          @change="handleSelectAll"
        >
          全选
        </el-checkbox>
        <el-button @click="handleClearSelected" :disabled="!hasSelected">
          清空已选
        </el-button>
      </div>
      <div class="footer-right">
        <div class="total-info">
          <span>已选 {{ selectedCount }} 件，总价：</span>
          <span class="total-price">¥{{ totalPrice }}</span>
        </div>
        <el-button
          type="primary"
          size="large"
          @click="handleSettle"
          :disabled="selectedCount === 0"
        >
          结算
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import { cartApi } from '../../api'

const router = useRouter()
const cartItems = ref([])
const loading = ref(false)

const isAllSelected = computed({
  get: () => cartItems.value.length > 0 && cartItems.value.every(item => item.selected),
  set: (val) => { cartItems.value.forEach(item => item.selected = val) }
})

const selectedCount = computed(() => cartItems.value.filter(item => item.selected).reduce((sum, item) => sum + item.quantity, 0))

const totalPrice = computed(() => {
  return cartItems.value
    .filter(item => item.selected)
    .reduce((sum, item) => sum + item.price * item.quantity, 0)
    .toFixed(2)
})

const hasSelected = computed(() => cartItems.value.some(item => item.selected))

const fetchCart = async () => {
  loading.value = true
  try {
    const data = await cartApi.getCart()
    cartItems.value = data?.data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleQuantityChange = async (id, quantity) => {
  try {
    await cartApi.updateQuantity(id, quantity)
  } catch (e) {
    ElMessage.error('修改数量失败')
    fetchCart()
  }
}

const handleToggleSelect = async (id, selected) => {
  try {
    await cartApi.toggleSelect(id, selected)
  } catch (e) {
    console.error(e)
  }
}

const handleSelectAll = async () => {
  try {
    await cartApi.selectAll(isAllSelected.value)
  } catch (e) {
    console.error(e)
  }
}

const handleRemove = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？', '提示')
    await cartApi.removeItem(id)
    ElMessage.success('删除成功')
    fetchCart()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleClearSelected = async () => {
  try {
    const selectedItems = cartItems.value.filter(item => item.selected)
    for (const item of selectedItems) {
      await cartApi.removeItem(item.id)
    }
    ElMessage.success('清空成功')
    fetchCart()
  } catch (e) {
    ElMessage.error('清空失败')
  }
}

const handleSettle = () => {
  router.push('/order/confirm')
}

onMounted(() => {
  fetchCart()
})
</script>

<style scoped>
.cart-page {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.cart-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #eee;
}

.cart-header h2 {
  font-size: 20px;
}

.item-count {
  color: #909399;
}

.cart-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 0;
  border-bottom: 1px solid #eee;
}

.item-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-info {
  flex: 1;
}

.item-info h4 {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 8px;
  cursor: pointer;
}

.item-info h4:hover {
  color: #409eff;
}

.item-price {
  color: #f56c6c;
  font-size: 16px;
  font-weight: 600;
}

.item-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.footer-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 24px;
}

.total-info {
  font-size: 14px;
}

.total-price {
  font-size: 24px;
  color: #f56c6c;
  font-weight: 600;
}
</style>
