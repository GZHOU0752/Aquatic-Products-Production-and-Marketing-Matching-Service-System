<template>
  <div class="page-container">
    <el-page-header @back="$router.back()" :content="demand.title">
      <template #breadcrumb>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/demand' }">需求大厅</el-breadcrumb-item>
          <el-breadcrumb-item>需求详情</el-breadcrumb-item>
        </el-breadcrumb>
      </template>
    </el-page-header>

    <div v-loading="!demand.id" class="detail-layout" v-if="demand.id" element-loading-text="加载详情...">
      <div class="detail-main">
        <el-card>
          <el-tag :class="`tag-${getCategoryClass(demand.category)}`" size="large" effect="light">
            求购 · {{ getCategoryName(demand.category) }}
          </el-tag>
          <h2 style="margin-top:12px">{{ demand.title }}</h2>

          <el-descriptions :column="2" border style="margin-top:20px">
            <el-descriptions-item label="期望品种">{{ demand.variety || '不限品种' }}</el-descriptions-item>
            <el-descriptions-item label="需求数量">
              <span class="highlight">{{ demand.quantity }} {{ demand.unit }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="预算最低价">
              <span class="price-highlight">¥{{ demand.priceMin || '--' }}/{{ demand.unit }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="预算最高价">
              <span class="price-highlight">¥{{ demand.priceMax || '--' }}/{{ demand.unit }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ demand.contactPhone || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="发布时间">{{ demand.createTime }}</el-descriptions-item>
          </el-descriptions>

          <div class="detail-desc" v-if="demand.description">
            <h3>详细描述</h3>
            <p>{{ demand.description }}</p>
          </div>

          <div class="detail-actions">
            <el-button type="primary" size="large" :icon="ShoppingCart" @click="handleCreateOrder">
              我有货源，立即接单
            </el-button>
            <el-button size="large" :icon="Connection" @click="handleMatch">
              查看匹配供应
            </el-button>
          </div>
        </el-card>
      </div>

      <div class="detail-side">
        <el-card>
          <template #header>发布者信息</template>
          <div class="publisher-info">
            <el-avatar :size="48" :src="demand.nickname ? `https://ui-avatars.com/api/?name=${demand.nickname.charAt(0)}&size=48&background=60a5fa&color=fff&font-size=0.4` : ''"><el-icon><UserFilled /></el-icon></el-avatar>
            <div>
              <p class="pub-name">{{ demand.nickname || '采购商' }}</p>
              <p class="pub-role">采购商</p>
            </div>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 下单对话框 -->
    <el-dialog v-model="orderDialogVisible" title="创建订单" width="480px">
      <el-form :model="orderForm" label-width="100px">
        <el-form-item label="交易数量">
          <el-input-number v-model="orderForm.quantity" :min="1" :precision="2" style="width:100%" />
          <span style="margin-left:8px;color:#999">{{ demand.unit }}</span>
        </el-form-item>
        <el-form-item label="成交单价">
          <el-input-number v-model="orderForm.unitPrice" :min="0.01" :precision="2" style="width:100%" />
          <span style="margin-left:8px;color:#999">元/{{ demand.unit }}</span>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="orderForm.remark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <div class="order-summary" v-if="orderForm.quantity && orderForm.unitPrice">
        订单总额：<span class="price-highlight">¥{{ (orderForm.quantity * orderForm.unitPrice).toFixed(2) }}</span>
      </div>
      <template #footer>
        <el-button @click="orderDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitOrder">确认下单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ShoppingCart, Connection } from '@element-plus/icons-vue'
import { getDemandDetail } from '@/api/demand'
import { createOrder } from '@/api/order'
import { matchForDemand } from '@/api/match'

const route = useRoute()
const router = useRouter()

const demand = ref({})
const orderDialogVisible = ref(false)
const submitting = ref(false)

const orderForm = reactive({
  quantity: null,
  unitPrice: null,
  remark: '',
})

function getCategoryName(cat) {
  return { SHRIMP: '虾类', FISH: '鱼类', OYSTER: '蚝类' }[cat] || cat
}

function getCategoryClass(cat) {
  return { SHRIMP: 'shrimp', FISH: 'fish', OYSTER: 'oyster' }[cat] || ''
}

function handleCreateOrder() {
  const token = localStorage.getItem('token')
  if (!token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  orderForm.quantity = demand.value.quantity
  orderForm.unitPrice = demand.value.priceMax || demand.value.priceMin || 0
  orderDialogVisible.value = true
}

async function submitOrder() {
  submitting.value = true
  try {
    await createOrder({
      demandId: demand.value.id,
      quantity: orderForm.quantity,
      unitPrice: orderForm.unitPrice,
      remark: orderForm.remark,
    })
    ElMessage.success('下单成功')
    orderDialogVisible.value = false
    router.push('/order')
  } catch (e) { /* handled */ } finally {
    submitting.value = false
  }
}

async function handleMatch() {
  try {
    await matchForDemand(demand.value.id)
    router.push('/match')
  } catch (e) { /* handled */ }
}

onMounted(async () => {
  try {
    const res = await getDemandDetail(route.params.id)
    demand.value = res.data
  } catch (e) {
    ElMessage.error('需求信息加载失败')
  }
})
</script>

<style scoped>
.detail-layout { display: grid; grid-template-columns: 1fr 300px; gap: 20px; margin-top: 20px; }
.highlight { font-weight: 600; color: var(--primary); }
.price-highlight { font-size: 20px; font-weight: 700; color: #1e40af; }
.detail-desc { margin-top: 24px; padding-top: 20px; border-top: 1px solid var(--border); }
.detail-desc h3 { margin-bottom: 12px; }
.detail-desc p { line-height: 1.8; color: var(--text-secondary); }
.detail-actions { margin-top: 24px; padding-top: 20px; border-top: 1px solid var(--border); display: flex; gap: 12px; }
.publisher-info { display: flex; align-items: center; gap: 12px; }
.pub-name { font-weight: 600; }
.pub-role { font-size: 13px; color: var(--text-secondary); }
.order-summary { text-align: right; padding: 12px; background: var(--primary-bg); border-radius: 8px; margin-top: 8px; }

@media (max-width: 768px) {
  .detail-layout { grid-template-columns: 1fr; }
}
</style>
