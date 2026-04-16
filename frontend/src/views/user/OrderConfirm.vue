<template>
  <div class="order-confirm-page">
    <h2>确认订单</h2>
    <!-- Address Section -->
    <div class="section">
      <h3>收货地址</h3>
      <div class="address-list" v-if="addresses.length > 0">
        <div
          v-for="addr in addresses"
          :key="addr.id"
          class="address-card"
          :class="{ selected: selectedAddressId === addr.id }"
          @click="selectedAddressId = addr.id"
        >
          <div class="address-info">
            <span class="receiver">{{ addr.receiver }}</span>
            <span class="phone">{{ addr.phone }}</span>
            <span class="default-tag" v-if="addr.isDefault">默认</span>
          </div>
          <div class="address-detail">{{ formatAddress(addr) }}</div>
        </div>
      </div>
      <el-empty v-else description="暂无收货地址" />
    </div>
    <!-- Order Items -->
    <div class="section">
      <h3>商品信息</h3>
      <div class="order-items">
        <div class="order-item" v-for="item in orderItems" :key="item.id">
          <img :src="item.productImage || 'https://via.placeholder.com/80'" :alt="item.productName" />
          <div class="item-info">
            <h4>{{ item.productName }}</h4>
            <p>单价: ¥{{ item.price }} × {{ item.quantity }}</p>
          </div>
          <div class="item-price">¥{{ (item.price * item.quantity).toFixed(2) }}</div>
        </div>
      </div>
    </div>
    <!-- Submit -->
    <div class="submit-section">
      <div class="total-info">
        <span>共 {{ totalCount }} 件商品，总价：</span>
        <span class="total-price">¥{{ totalPrice }}</span>
      </div>
      <el-button type="primary" size="large" @click="handleSubmit" :disabled="!selectedAddressId">
        提交订单
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { userApi, cartApi, orderApi } from '../../api'

const router = useRouter()
const addresses = ref([])
const orderItems = ref([])
const selectedAddressId = ref(null)
const loading = ref(false)

const totalCount = computed(() => orderItems.value.reduce((sum, item) => sum + item.quantity, 0))

const totalPrice = computed(() => orderItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0).toFixed(2))

const formatAddress = (addr) => {
  return `${addr.province || ''} ${addr.city || ''} ${addr.district || ''} ${addr.detailAddress || ''}`
}

const fetchData = async () => {
  loading.value = true
  try {
    const [addressData, cartData] = await Promise.all([
      userApi.getAddresses(),
      cartApi.getCart()
    ])
    addresses.value = addressData?.data || addressData || []
    orderItems.value = ((cartData?.data) || cartData || []).filter(item => item.selected)
    if (addresses.value.length > 0) {
      selectedAddressId.value = addresses.value.find(a => a.isDefault)?.id || addresses.value[0].id
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  if (!selectedAddressId.value) {
    ElMessage.warning('请选择收货地址')
    return
  }
  try {
    const result = await orderApi.create({
      addressId: selectedAddressId.value,
      items: orderItems.value.map(item => ({
        productId: item.productId,
        quantity: item.quantity
      }))
    })
    if (result.success && result.data) {
      ElMessage.success('订单创建成功')
      router.push(`/order/${result.data.id}`)
    } else {
      ElMessage.error(result.message || '订单创建失败')
    }
  } catch (e) {
    ElMessage.error('订单创建失败')
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.order-confirm-page {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.order-confirm-page h2 {
  margin-bottom: 20px;
}

.section {
  margin-bottom: 30px;
}

.section h3 {
  font-size: 16px;
  margin-bottom: 16px;
}

.address-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.address-card {
  padding: 16px;
  border: 2px solid #eee;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.address-card:hover {
  border-color: #409eff;
}

.address-card.selected {
  border-color: #409eff;
  background: #ecf5ff;
}

.address-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.receiver {
  font-weight: 600;
}

.default-tag {
  background: #409eff;
  color: #fff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.address-detail {
  color: #909399;
  font-size: 14px;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 0;
  border-bottom: 1px solid #eee;
}

.order-item img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 8px;
}

.order-item .item-info {
  flex: 1;
}

.order-item .item-info h4 {
  font-size: 14px;
  margin-bottom: 8px;
}

.order-item .item-info p {
  color: #909399;
  font-size: 14px;
}

.order-item .item-price {
  font-size: 18px;
  font-weight: 600;
  color: #f56c6c;
}

.submit-section {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 24px;
  padding-top: 20px;
  border-top: 1px solid #eee;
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
