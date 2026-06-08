<template>
  <div class="page-container">
    <el-page-header @back="$router.back()" :content="supply.title">
      <template #breadcrumb>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/supply' }">供应大厅</el-breadcrumb-item>
          <el-breadcrumb-item>供应详情</el-breadcrumb-item>
        </el-breadcrumb>
      </template>
    </el-page-header>

    <div v-loading="!supply.id" class="detail-layout" v-if="supply.id" element-loading-text="加载详情...">
      <!-- 左侧：供应详情 -->
      <div class="detail-main">
        <el-card>
          <div class="detail-header">
            <div>
              <el-tag :class="`tag-${getCategoryClass(supply.category)}`" size="large" effect="light">
                {{ getCategoryName(supply.category) }}
              </el-tag>
              <h2>{{ supply.title }}</h2>
            </div>
          </div>

          <el-descriptions :column="2" border style="margin-top:20px">
            <el-descriptions-item label="品种">{{ supply.variety }}</el-descriptions-item>
            <el-descriptions-item label="产地">{{ supply.origin || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="供应数量">
              <span class="highlight">{{ supply.quantity }} {{ supply.unit }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="单价">
              <span class="price-highlight">¥{{ supply.price }}/{{ supply.unit }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ supply.contactPhone || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="发布时间">{{ supply.createTime }}</el-descriptions-item>
          </el-descriptions>

          <div class="detail-desc" v-if="supply.description">
            <h3>详细描述</h3>
            <p>{{ supply.description }}</p>
          </div>

          <!-- 操作按钮 -->
          <div class="detail-actions">
            <el-button type="primary" size="large" :icon="ShoppingCart" @click="handleCreateOrder">
              立即下单
            </el-button>
            <el-button size="large" :icon="Connection" @click="handleMatch">
              查看匹配需求
            </el-button>
            <el-button size="large" :icon="Document" @click="$router.push(`/traceability/${supply.id}`)">
              产地溯源
            </el-button>
          </div>
        </el-card>
      </div>

      <!-- 右侧：发布者信息 + 溯源 -->
      <div class="detail-side">
        <el-card>
          <template #header>发布者信息</template>
          <div class="publisher-info">
            <el-avatar :size="48" :src="supply.nickname ? `https://ui-avatars.com/api/?name=${supply.nickname.charAt(0)}&size=48&background=60a5fa&color=fff&font-size=0.4` : ''"><el-icon><UserFilled /></el-icon></el-avatar>
            <div>
              <p class="pub-name">{{ supply.nickname || '养殖户' }}</p>
              <p class="pub-role">养殖户</p>
            </div>
          </div>
        </el-card>

        <el-card style="margin-top:16px" v-if="traceability">
          <template #header>产地溯源档案</template>
          <div class="trace-brief">
            <p><strong>养殖场：</strong>{{ traceability.farmName }}</p>
            <p><strong>地址：</strong>{{ traceability.farmAddress }}</p>
            <p><strong>认证：</strong>{{ traceability.certification || '暂无' }}</p>
            <el-button type="primary" link @click="$router.push(`/traceability/${supply.id}`)">
              查看完整档案 <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 下单对话框 -->
    <el-dialog v-model="orderDialogVisible" title="创建订单" width="480px">
      <el-form :model="orderForm" label-width="100px">
        <el-form-item label="交易数量">
          <el-input-number v-model="orderForm.quantity" :min="1" :precision="2" style="width:100%" />
          <span style="margin-left:8px;color:#999">{{ supply.unit }}</span>
        </el-form-item>
        <el-form-item label="成交单价">
          <el-input-number v-model="orderForm.unitPrice" :min="0.01" :precision="2" style="width:100%" />
          <span style="margin-left:8px;color:#999">元/{{ supply.unit }}</span>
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
import { ShoppingCart, Connection, Document, ArrowRight } from '@element-plus/icons-vue'
import { getSupplyDetail } from '@/api/supply'
import { getTraceability } from '@/api/traceability'
import { createOrder } from '@/api/order'
import { matchForSupply } from '@/api/match'

const route = useRoute()
const router = useRouter()

const supply = ref({})
const traceability = ref(null)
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
  orderForm.quantity = supply.value.quantity
  orderForm.unitPrice = supply.value.price
  orderDialogVisible.value = true
}

async function submitOrder() {
  submitting.value = true
  try {
    await createOrder({
      supplyId: supply.value.id,
      quantity: orderForm.quantity,
      unitPrice: orderForm.unitPrice,
      remark: orderForm.remark,
    })
    ElMessage.success('下单成功')
    orderDialogVisible.value = false
    router.push('/order')
  } catch (e) {
    // handled
  } finally {
    submitting.value = false
  }
}

async function handleMatch() {
  try {
    await matchForSupply(supply.value.id)
    router.push('/match')
  } catch (e) {
    // handled
  }
}

onMounted(async () => {
  try {
    const id = route.params.id
    const res = await getSupplyDetail(id)
    supply.value = res.data

    // 尝试获取溯源档案
    try {
      const traceRes = await getTraceability(id)
      traceability.value = traceRes.data
    } catch (e) { /* no traceability yet */ }
  } catch (e) {
    ElMessage.error('供应信息加载失败')
  }
})
</script>

<style scoped>
.detail-layout { display: grid; grid-template-columns: 1fr 300px; gap: 20px; margin-top: 20px; }
.detail-header { display: flex; justify-content: space-between; align-items: flex-start; }
.detail-header h2 { margin-top: 12px; font-size: 22px; }
.highlight { font-weight: 600; color: var(--primary); }
.price-highlight { font-size: 20px; font-weight: 700; color: #1e40af; }
.detail-desc { margin-top: 24px; padding-top: 20px; border-top: 1px solid var(--border); }
.detail-desc h3 { margin-bottom: 12px; }
.detail-desc p { line-height: 1.8; color: var(--text-secondary); }
.detail-actions { margin-top: 24px; padding-top: 20px; border-top: 1px solid var(--border); display: flex; gap: 12px; flex-wrap: wrap; }
.publisher-info { display: flex; align-items: center; gap: 12px; }
.pub-name { font-weight: 600; }
.pub-role { font-size: 13px; color: var(--text-secondary); }
.trace-brief p { margin-bottom: 8px; font-size: 13px; color: var(--text-secondary); }
.order-summary { text-align: right; padding: 12px; background: var(--primary-bg); border-radius: 8px; margin-top: 8px; }

@media (max-width: 768px) {
  .detail-layout { grid-template-columns: 1fr; }
}
</style>
