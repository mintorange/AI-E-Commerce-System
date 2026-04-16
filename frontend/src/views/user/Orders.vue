<template>
  <div class="orders-page">
    <h2>我的订单</h2>
    <div class="tabs">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="待付款" name="pending_payment" />
        <el-tab-pane label="待发货" name="pending_ship" />
        <el-tab-pane label="待收货" name="shipped" />
        <el-tab-pane label="已完成" name="completed" />
      </el-tabs>
    </div>
    <div class="order-list" v-loading="loading">
      <div class="order-card" v-for="order in orders" :key="order.id">
        <div class="order-header">
          <span class="order-no">订单号: {{ order.orderNo }}</span>
          <span class="order-status">{{ formatStatus(order.status) }}</span>
        </div>
        <div class="order-items">
          <div class="order-item" v-for="item in order.items" :key="item.id">
            <img :src="item.productImage || 'https://via.placeholder.com/60'" :alt="item.productName" />
            <div class="item-info">
              <h4>{{ item.productName }}</h4>
              <p>¥{{ item.price }} × {{ item.quantity }}</p>
            </div>
            <div class="item-actions">
              <el-button
                v-if="order.status === 'completed' && !item.reviewed"
                size="small"
                @click="handleReview(order.id, item)"
              >
                评价
              </el-button>
            </div>
          </div>
        </div>
        <div class="order-footer">
          <span class="total">合计: ¥{{ order.totalAmount }}</span>
          <div class="actions">
            <el-button v-if="order.status === 'pending_payment'" @click="handleCancel(order.id)">取消订单</el-button>
            <el-button v-if="order.status === 'shipped'" type="primary" @click="handleReceive(order.id)">确认收货</el-button>
            <el-button @click="$router.push(`/order/${order.id}`)">查看详情</el-button>
          </div>
        </div>
      </div>
      <el-empty v-if="!loading && orders.length === 0" description="暂无订单" />
    </div>
    <!-- Review Dialog -->
    <el-dialog v-model="reviewVisible" title="评价商品" width="500px">
      <el-form :model="reviewForm" label-width="80px">
        <el-form-item label="商品">
          <span>{{ reviewingItem?.productName }}</span>
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="reviewForm.review" type="textarea" rows="4" placeholder="请输入评价内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi } from '../../api'

const orders = ref([])
const loading = ref(false)
const activeTab = ref('all')
const reviewVisible = ref(false)
const reviewingOrderId = ref(null)
const reviewingItem = ref(null)
const reviewForm = ref({ review: '' })

const statusMap = {
  pending_payment: '待付款',
  pending_ship: '待发货',
  shipped: '待收货',
  completed: '已完成',
  cancelled: '已取消'
}

const formatStatus = (status) => statusMap[status] || status

const fetchOrders = async () => {
  loading.value = true
  try {
    const status = activeTab.value === 'all' ? undefined : activeTab.value
    const data = await orderApi.getList(status)
    orders.value = data?.data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  fetchOrders()
}

const handleCancel = async (id) => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示')
    await orderApi.cancel(id)
    ElMessage.success('订单已取消')
    fetchOrders()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleReceive = async (id) => {
  try {
    await orderApi.confirmReceive(id)
    ElMessage.success('确认收货成功')
    fetchOrders()
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const handleReview = (orderId, item) => {
  reviewingOrderId.value = orderId
  reviewingItem.value = item
  reviewForm.value = { review: '' }
  reviewVisible.value = true
}

const handleSubmitReview = async () => {
  try {
    await orderApi.review(reviewingOrderId.value, reviewingItem.value.id, reviewForm.value)
    ElMessage.success('评价成功')
    reviewVisible.value = false
    fetchOrders()
  } catch (e) {
    ElMessage.error('评价失败')
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.orders-page {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.orders-page h2 {
  margin-bottom: 20px;
}

.tabs {
  margin-bottom: 20px;
}

.order-card {
  border: 1px solid #eee;
  border-radius: 8px;
  margin-bottom: 16px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #f5f7fa;
  border-bottom: 1px solid #eee;
}

.order-no {
  color: #909399;
  font-size: 14px;
}

.order-status {
  font-weight: 600;
  color: #409eff;
}

.order-items {
  padding: 16px;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 0;
  border-bottom: 1px solid #eee;
}

.order-item:last-child {
  border-bottom: none;
}

.order-item img {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 4px;
}

.order-item .item-info {
  flex: 1;
}

.order-item .item-info h4 {
  font-size: 14px;
  margin-bottom: 4px;
}

.order-item .item-info p {
  color: #909399;
  font-size: 14px;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-top: 1px solid #eee;
}

.order-footer .total {
  font-size: 18px;
  font-weight: 600;
  color: #f56c6c;
}

.order-footer .actions {
  display: flex;
  gap: 12px;
}
</style>
