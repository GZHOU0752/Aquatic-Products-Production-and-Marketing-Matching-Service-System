<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">我的订单</h1>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" style="margin-bottom:24px">
      <el-col :span="6" v-for="s in statCards" :key="s.label">
        <div class="stat-card">
          <span class="stat-label">{{ s.label }}</span>
          <span class="stat-num">{{ s.value }}</span>
        </div>
      </el-col>
    </el-row>

    <!-- 筛选 -->
    <el-card style="margin-bottom:20px">
      <el-radio-group v-model="statusFilter" @change="fetchData">
        <el-radio-button :value="undefined">全部</el-radio-button>
        <el-radio-button :value="0">待确认</el-radio-button>
        <el-radio-button :value="1">已确认</el-radio-button>
        <el-radio-button :value="2">已完成</el-radio-button>
        <el-radio-button :value="3">已取消</el-radio-button>
      </el-radio-group>
    </el-card>

    <!-- 订单列表 -->
    <div v-loading="loading" element-loading-text="加载中...">
    <el-card v-for="order in orders" :key="order.id" class="order-card">
      <div class="order-header">
        <span>订单号：<strong>{{ order.orderNo }}</strong></span>
        <el-tag :type="statusType(order.status)">{{ statusText(order.status) }}</el-tag>
      </div>
      <el-divider />
      <div class="order-body">
        <div class="order-info">
          <p><strong>{{ getCategoryName(order.category) }} · {{ order.variety }}</strong></p>
          <p class="order-detail">
            数量 {{ order.quantity }}斤 × 单价 ¥{{ order.unitPrice }} = <span class="total-price">¥{{ order.totalPrice }}</span>
          </p>
          <p class="order-parties">
            买家：{{ order.buyerName }} | 卖家：{{ order.sellerName }}
          </p>
        </div>
        <div class="order-actions">
          <el-button v-if="order.status === 0 && isSeller(order)"
            type="primary" size="small" @click="handleConfirm(order)">确认订单</el-button>
          <el-button v-if="order.status === 1 && (isBuyer(order) || isSeller(order))"
            type="success" size="small" @click="handleComplete(order)">确认完成</el-button>
          <el-button v-if="order.status !== 2 && order.status !== 3"
            type="danger" size="small" plain @click="handleCancel(order)">取消订单</el-button>
          <el-button size="small" @click="$router.push(`/order/${order.id}`)">详情</el-button>
        </div>
      </div>
      <div class="order-time">{{ order.createTime }}</div>
    </el-card>

    <el-empty v-if="orders.length === 0 && !loading" description="暂无订单" />

    <div class="pagination-wrap" v-if="total > 0">
      <el-pagination
        v-model:current-page="current"
        :page-size="size"
        :total="total"
        layout="prev, pager, next, total"
        @current-change="fetchData"
      />
    </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyOrders, getOrderStats, confirmOrder, completeOrder, cancelOrder } from '@/api/order'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const orders = ref([])
const loading = ref(false)
const current = ref(1)
const size = ref(10)
const total = ref(0)
const statusFilter = ref(undefined)
const stats = ref({ totalOrders: 0, pendingOrders: 0, completedOrders: 0, totalAmount: 0 })

const statCards = ref([])

function getCategoryName(cat) {
  return { SHRIMP: '虾类', FISH: '鱼类', OYSTER: '蚝类' }[cat] || cat
}

function statusType(s) {
  return { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }[s] || 'info'
}

function statusText(s) {
  return { 0: '待确认', 1: '已确认', 2: '已完成', 3: '已取消' }[s] || '未知'
}

function isBuyer(order) {
  return order.buyerId === userStore.userInfo.userId
}

function isSeller(order) {
  return order.sellerId === userStore.userInfo.userId
}

async function handleConfirm(order) {
  try {
    await ElMessageBox.confirm('确认接受此订单？', '订单确认', { type: 'info' })
    await confirmOrder(order.id)
    ElMessage.success('订单已确认')
    fetchData()
  } catch (e) { /* cancelled or error */ }
}

async function handleComplete(order) {
  try {
    await ElMessageBox.confirm('确认订单已完成交易？', '确认完成', { type: 'info' })
    await completeOrder(order.id)
    ElMessage.success('订单已完成')
    fetchData()
  } catch (e) { /* cancelled */ }
}

async function handleCancel(order) {
  try {
    await ElMessageBox.confirm('确定要取消此订单？', '取消订单', { type: 'warning' })
    await cancelOrder(order.id)
    ElMessage.success('订单已取消')
    fetchData()
  } catch (e) { /* cancelled */ }
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getMyOrders({
      current: current.value,
      size: size.value,
      status: statusFilter.value,
    })
    orders.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) { /* handled */ } finally {
    loading.value = false
  }
}

onMounted(async () => {
  try {
    const s = await getOrderStats()
    stats.value = s.data
    statCards.value = [
      { label: '全部订单', value: stats.value.totalOrders },
      { label: '待确认', value: stats.value.pendingOrders },
      { label: '已完成', value: stats.value.completedOrders },
      { label: '交易总额', value: '¥' + (stats.value.totalAmount || 0) },
    ]
  } catch (e) { /* ignore */ }
  fetchData()
})
</script>

<style scoped>
.stat-card { background: var(--bg-card); border: 1px solid var(--border); border-radius: var(--radius); padding: 20px 16px; text-align: center; transition: border-color var(--duration-fast) var(--ease-out); }
.stat-card:hover { border-color: var(--primary-pale); }
.stat-label { font-size: var(--text-xs); color: var(--text-secondary); display: block; margin-bottom: 6px; }
.stat-num { font-size: 1.5rem; font-weight: 700; color: var(--primary-dark); }
.order-card { margin-bottom: 10px; }
.order-header { display: flex; justify-content: space-between; align-items: center; }
.order-body { display: flex; justify-content: space-between; align-items: center; }
.order-detail { color: var(--text-secondary); margin: 4px 0; }
.total-price { color: #1e40af; font-weight: 700; font-size: 16px; }
.order-parties { font-size: 12px; color: var(--text-muted); }
.order-actions { display: flex; gap: 8px; }
.order-time { font-size: 12px; color: var(--text-muted); margin-top: 8px; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 24px; }
</style>
