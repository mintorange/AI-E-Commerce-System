<template>
  <div class="orders-page">
    <el-card>
      <div class="toolbar">
        <el-input v-model="orderNo" placeholder="搜索订单号" style="width: 200px" @keyup.enter="handleSearch" />
        <el-select v-model="status" placeholder="订单状态" clearable style="width: 120px">
          <el-option label="待付款" value="pending_payment" />
          <el-option label="待发货" value="pending_ship" />
          <el-option label="待收货" value="shipped" />
          <el-option label="已完成" value="completed" />
          <el-option label="已取消" value="cancelled" />
        </el-select>
        <el-button :icon="Search" @click="handleSearch">搜索</el-button>
      </div>
      <el-table :data="orders" v-loading="loading" style="width: 100%; margin-top: 20px">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="username" label="用户" width="100" />
        <el-table-column prop="totalAmount" label="订单金额" width="100">
          <template #default="{ row }">¥{{ row.totalAmount }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ formatStatus(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="receiver" label="收货人" width="100" />
        <el-table-column prop="phone" label="联系电话" width="120" />
        <el-table-column prop="createdAt" label="下单时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleView(row)">详情</el-button>
            <el-button size="small" type="primary" @click="handleShip(row)" v-if="row.status === 'pending_ship'">发货</el-button>
            <el-button size="small" type="danger" @click="handleClose(row)" v-if="row.status === 'pending_payment'">关闭</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        style="margin-top: 20px; text-align: right"
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchOrders"
        @current-change="fetchOrders"
      />
    </el-card>
    <!-- Order Detail Drawer -->
    <el-drawer v-model="detailVisible" title="订单详情" size="600px">
      <el-descriptions :column="1" border v-if="currentOrder">
        <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="用户">{{ currentOrder.username }}</el-descriptions-item>
        <el-descriptions-item label="订单金额">¥{{ currentOrder.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="实付金额">¥{{ currentOrder.payAmount }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentOrder.status)">{{ formatStatus(currentOrder.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="收货人">{{ currentOrder.receiver }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentOrder.phone }}</el-descriptions-item>
        <el-descriptions-item label="收货地址">{{ currentOrder.shippingAddress }}</el-descriptions-item>
        <el-descriptions-item label="物流单号">{{ currentOrder.logisticsNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ currentOrder.createdAt }}</el-descriptions-item>
      </el-descriptions>
      <el-divider />
      <h4>商品信息</h4>
      <div class="order-items">
        <div class="order-item" v-for="item in currentOrder?.items" :key="item.id">
          <img :src="item.productImage || 'https://via.placeholder.com/50'" />
          <div class="item-info">
            <div>{{ item.productName }}</div>
            <div>¥{{ item.price }} × {{ item.quantity }}</div>
          </div>
          <div class="item-subtotal">¥{{ (item.price * item.quantity).toFixed(2) }}</div>
        </div>
      </div>
    </el-drawer>
    <!-- Ship Dialog -->
    <el-dialog v-model="shipVisible" title="发货" width="400px">
      <el-form :model="shipForm" label-width="80px">
        <el-form-item label="物流单号">
          <el-input v-model="shipForm.logisticsNo" placeholder="请输入物流单号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitShip">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { adminOrderApi } from '../../api'

const orders = ref([])
const loading = ref(false)
const orderNo = ref('')
const status = ref('')
const pagination = ref({ page: 1, size: 10, total: 0 })
const detailVisible = ref(false)
const currentOrder = ref(null)
const shipVisible = ref(false)
const shipForm = ref({ logisticsNo: '' })
const shippingOrderId = ref(null)

const statusMap = {
  pending_payment: '待付款',
  pending_ship: '待发货',
  shipped: '待收货',
  completed: '已完成',
  cancelled: '已取消'
}

const formatStatus = (status) => statusMap[status] || status

const getStatusType = (status) => {
  const map = {
    pending_payment: 'warning',
    pending_ship: 'info',
    shipped: 'primary',
    completed: 'success',
    cancelled: 'danger'
  }
  return map[status] || 'info'
}

const fetchOrders = async () => {
  loading.value = true
  try {
    const data = await adminOrderApi.getList({
      page: pagination.value.page,
      size: pagination.value.size,
      orderNo: orderNo.value,
      status: status.value
    })
    orders.value = data?.list || []
    pagination.value.total = data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.value.page = 1
  fetchOrders()
}

const handleView = async (row) => {
  try {
    const data = await adminOrderApi.getDetail(row.id)
    currentOrder.value = data?.data || data
    detailVisible.value = true
  } catch (e) {
    ElMessage.error('获取订单详情失败')
  }
}

const handleShip = (row) => {
  shippingOrderId.value = row.id
  shipForm.value = { logisticsNo: '' }
  shipVisible.value = true
}

const handleSubmitShip = async () => {
  if (!shipForm.value.logisticsNo) {
    ElMessage.warning('请输入物流单号')
    return
  }
  try {
    await adminOrderApi.ship(shippingOrderId.value, shipForm.value.logisticsNo)
    ElMessage.success('发货成功')
    shipVisible.value = false
    fetchOrders()
  } catch (e) {
    ElMessage.error('发货失败')
  }
}

const handleClose = async (row) => {
  try {
    await ElMessageBox.confirm('确定要关闭该订单吗？', '提示')
    await adminOrderApi.close(row.id)
    ElMessage.success('订单已关闭')
    fetchOrders()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.orders-page {
  padding: 20px;
}

.toolbar {
  display: flex;
  gap: 12px;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #eee;
}

.order-item img {
  width: 50px;
  height: 50px;
  object-fit: cover;
  border-radius: 4px;
}

.order-item .item-info {
  flex: 1;
}

.order-item .item-subtotal {
  font-weight: 600;
  color: #f56c6c;
}
</style>
