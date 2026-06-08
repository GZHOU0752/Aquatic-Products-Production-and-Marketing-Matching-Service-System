<template>
  <div class="page-container">
    <el-page-header @back="$router.back()" title="返回订单列表">
      <template #breadcrumb>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/order' }">我的订单</el-breadcrumb-item>
          <el-breadcrumb-item>订单详情</el-breadcrumb-item>
        </el-breadcrumb>
      </template>
    </el-page-header>

    <el-card v-if="order.id" style="max-width:800px;margin-top:20px">
      <div class="order-status-bar" :class="`status-${order.status}`">
        <el-icon :size="32">
          <Clock v-if="order.status === 0" />
          <CircleCheck v-else-if="order.status === 1" />
          <CircleCheckFilled v-else-if="order.status === 2" />
          <CircleCloseFilled v-else />
        </el-icon>
        <span class="status-text">{{ statusText(order.status) }}</span>
      </div>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号">{{ order.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ order.createTime }}</el-descriptions-item>
        <el-descriptions-item label="水产品类">{{ getCategoryName(order.category) }}</el-descriptions-item>
        <el-descriptions-item label="品种">{{ order.variety }}</el-descriptions-item>
        <el-descriptions-item label="交易数量">{{ order.quantity }} 斤</el-descriptions-item>
        <el-descriptions-item label="成交单价">¥{{ order.unitPrice }}/斤</el-descriptions-item>
        <el-descriptions-item label="成交总价">
          <span class="total-price">¥{{ order.totalPrice }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="备注">{{ order.remark || '--' }}</el-descriptions-item>
        <el-descriptions-item label="买家">{{ order.buyerName }}</el-descriptions-item>
        <el-descriptions-item label="卖家">{{ order.sellerName }}</el-descriptions-item>
      </el-descriptions>

      <div class="detail-actions">
        <el-button v-if="order.status === 0 && isSeller"
          type="primary" size="large" @click="handleConfirm">确认订单</el-button>
        <el-button v-if="order.status === 1"
          type="success" size="large" @click="handleComplete">确认完成</el-button>
        <el-button v-if="order.status !== 2 && order.status !== 3"
          type="danger" size="large" plain @click="handleCancel">取消订单</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Clock, CircleCheck, CircleCheckFilled, CircleCloseFilled } from '@element-plus/icons-vue'
import { getOrderDetail, confirmOrder, completeOrder, cancelOrder } from '@/api/order'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const order = ref({})
const isSeller = ref(false)

function getCategoryName(cat) {
  return { SHRIMP: '虾类', FISH: '鱼类', OYSTER: '蚝类' }[cat] || cat
}

function statusText(s) {
  return { 0: '待确认', 1: '已确认 - 交易中', 2: '已完成', 3: '已取消' }[s] || ''
}

async function handleConfirm() {
  try {
    await ElMessageBox.confirm('确认接受此订单？', '订单确认')
    await confirmOrder(order.value.id)
    ElMessage.success('订单已确认')
    loadOrder()
  } catch (e) { /* cancelled */ }
}

async function handleComplete() {
  try {
    await ElMessageBox.confirm('确认订单已完成交易？')
    await completeOrder(order.value.id)
    ElMessage.success('订单已完成')
    loadOrder()
  } catch (e) { /* cancelled */ }
}

async function handleCancel() {
  try {
    await ElMessageBox.confirm('确定要取消此订单？', '取消订单', { type: 'warning' })
    await cancelOrder(order.value.id)
    ElMessage.success('订单已取消')
    loadOrder()
  } catch (e) { /* cancelled */ }
}

async function loadOrder() {
  try {
    const res = await getOrderDetail(route.params.id)
    order.value = res.data
    isSeller.value = order.value.sellerId === userStore.userInfo.userId
  } catch (e) { /* handled */ }
}

onMounted(loadOrder)
</script>

<style scoped>
.order-status-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 20px;
}

.order-status-bar.status-0 { background: #fffbe6; color: #ad6800; }
.order-status-bar.status-1 { background: #e6f4ff; color: #1e90ff; }
.order-status-bar.status-2 { background: #f6ffed; color: #389e0d; }
.order-status-bar.status-3 { background: #fff2f0; color: #cf1322; }

.status-text { font-size: 20px; font-weight: 600; }
.total-price { font-size: 20px; font-weight: 700; color: #1e40af; }
.detail-actions { margin-top: 24px; display: flex; gap: 12px; justify-content: center; }
</style>
