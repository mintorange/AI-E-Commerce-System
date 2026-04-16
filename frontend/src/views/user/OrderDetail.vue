<template>
  <div class="order-detail-page" v-loading="loading">
    <div class="detail-card" v-if="order">
      <div class="card-header">
        <h2>订单详情</h2>
        <span class="status">{{ formatStatus(order.status) }}</span>
      </div>
      <el-steps :active="getStepActive(order.status)" finish-status="success" align-center>
        <el-step title="提交订单" :description="formatTime(order.createdAt)" />
        <el-step title="待付款" description="" />
        <el-step title="待发货" :description="order.payTime ? formatTime(order.payTime) : ''" />
        <el-step title="已完成" :description="order.receiveTime ? formatTime(order.receiveTime) : ''" />
      </el-steps>
      <el-divider />
      <div class="info-section">
        <h3>收货信息</h3>
        <p><span>收货人:</span> {{ order.receiver }}</p>
        <p><span>联系电话:</span> {{ order.phone }}</p>
        <p><span>收货地址:</span> {{ order.shippingAddress }}</p>
        <p v-if="order.logisticsNo"><span>物流单号:</span> {{ order.logisticsNo }}</p>
      </div>
      <el-divider />
      <div class="info-section">
        <h3>商品信息</h3>
        <div class="order-items">
          <div class="order-item" v-for="item in order.items" :key="item.id">
            <img :src="item.productImage || 'https://via.placeholder.com/60'" :alt="item.productName" />
            <div class="item-info">
              <h4>{{ item.productName }}</h4>
              <p>¥{{ item.price }} × {{ item.quantity }}</p>
            </div>
            <div class="item-subtotal">¥{{ (item.price * item.quantity).toFixed(2) }}</div>
          </div>
        </div>
      </div>
      <el-divider />
      <div class="total-section">
        <div class="total-row">
          <span>商品总价:</span>
          <span>¥{{ order.totalAmount }}</span>
        </div>
        <div class="total-row">
          <span>实付金额:</span>
          <span class="pay-amount">¥{{ order.payAmount }}</span>
        </div>
      </div>
      <div class="action-section">
        <el-button v-if="order.status === 'pending_payment'" type="primary" @click="handlePay">立即付款</el-button>
        <el-button v-if="order.status === 'pending_payment'" @click="handleCancel">取消订单</el-button>
        <el-button v-if="order.status === 'shipped'" type="primary" @click="handleReceive">确认收货</el-button>
        <el-button @click="$router.push('/orders')">返回订单列表</el-button>
      </div>
    </div>

    <!-- Payment Dialog -->
    <el-dialog v-model="payDialogVisible" title="扫码支付" width="400px" :close-on-click-modal="false">
      <div class="pay-content">
        <div class="qrcode-section">
          <div class="qrcode-wrapper">
            <img :src="qrcodeUrl" alt="支付二维码" class="qrcode" />
          </div>
          <p class="pay-amount-text">应付金额: <span class="highlight">¥{{ order?.payAmount }}</span></p>
          <p class="tips">请使用微信或支付宝扫描上方二维码完成支付</p>
        </div>
        <el-divider />
        <div class="order-info">
          <p><span>订单号:</span> {{ order?.orderNo }}</p>
          <p><span>订单状态:</span> {{ formatStatus(order?.status) }}</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="payDialogVisible = false">取消支付</el-button>
        <el-button type="primary" :loading="paying" @click="handleConfirmPay">我已支付</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi } from '../../api'

const route = useRoute()
const router = useRouter()
const order = ref(null)
const loading = ref(false)
const payDialogVisible = ref(false)
const paying = ref(false)

// Generate QR code URL based on order
const qrcodeUrl = computed(() => {
  if (!order.value) return ''
  // Using a placeholder QR code image
  return 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=ORDER_' + order.value.id + '_' + order.value.payAmount
})

const statusMap = {
  pending_payment: '待付款',
  pending_ship: '待发货',
  shipped: '待收货',
  completed: '已完成',
  cancelled: '已取消'
}

const formatStatus = (status) => statusMap[status] || status

const getStepActive = (status) => {
  const map = { pending_payment: 1, pending_ship: 2, shipped: 3, completed: 4 }
  return map[status] || 0
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString()
}

const fetchOrder = async () => {
  loading.value = true
  try {
    const data = await orderApi.getDetail(route.params.id)
    if (data.success) {
      order.value = {
        ...data.order,
        items: data.items
      }
    }
  } catch (e) {
    ElMessage.error('获取订单详情失败')
  } finally {
    loading.value = false
  }
}

const handlePay = () => {
  payDialogVisible.value = true
}

const handleConfirmPay = async () => {
  paying.value = true
  try {
    const result = await orderApi.pay(order.value.id)
    if (result.success) {
      ElMessage.success('支付成功')
      payDialogVisible.value = false
      fetchOrder()
    } else {
      ElMessage.error(result.message || '支付失败')
    }
  } catch (e) {
    ElMessage.error('支付失败')
  } finally {
    paying.value = false
  }
}

const handleCancel = async () => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示')
    await orderApi.cancel(order.value.id)
    ElMessage.success('订单已取消')
    fetchOrder()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleReceive = async () => {
  try {
    await orderApi.confirmReceive(order.value.id)
    ElMessage.success('确认收货成功')
    fetchOrder()
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  fetchOrder()
})
</script>

<style scoped>
.order-detail-page {
  padding: 20px 0;
}

.detail-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.card-header h2 {
  font-size: 20px;
}

.status {
  font-size: 18px;
  font-weight: 600;
  color: #409eff;
}

.info-section {
  margin-bottom: 20px;
}

.info-section h3 {
  font-size: 16px;
  margin-bottom: 12px;
}

.info-section p {
  margin-bottom: 8px;
  color: #606266;
}

.info-section p span {
  color: #909399;
  margin-right: 8px;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 0;
  border-bottom: 1px solid #eee;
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

.order-item .item-subtotal {
  font-size: 16px;
  font-weight: 600;
  color: #f56c6c;
}

.total-section {
  padding: 16px 0;
}

.total-row {
  display: flex;
  justify-content: flex-end;
  gap: 20px;
  margin-bottom: 8px;
  font-size: 14px;
}

.total-row .pay-amount {
  font-size: 24px;
  font-weight: 600;
  color: #f56c6c;
}

.action-section {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

/* Payment Dialog Styles */
.pay-content {
  text-align: center;
}

.qrcode-section {
  padding: 20px 0;
}

.qrcode-wrapper {
  display: inline-block;
  padding: 16px;
  background: #fff;
  border: 1px solid #eee;
  border-radius: 8px;
  margin-bottom: 16px;
}

.qrcode {
  width: 200px;
  height: 200px;
}

.pay-amount-text {
  font-size: 16px;
  margin-bottom: 12px;
}

.pay-amount-text .highlight {
  color: #f56c6c;
  font-size: 24px;
  font-weight: 600;
}

.tips {
  color: #909399;
  font-size: 14px;
}

.order-info {
  text-align: left;
  padding: 0 20px;
}

.order-info p {
  margin-bottom: 8px;
  color: #606266;
}

.order-info span {
  color: #909399;
  margin-right: 8px;
}
</style>
