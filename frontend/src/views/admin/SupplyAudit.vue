<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">供应审核</h1>
      <div>
        <el-button :icon="ArrowLeft" @click="$router.push('/admin')">返回后台</el-button>
      </div>
    </div>

    <el-card>
      <el-table :data="supplies" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column label="品类" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ getCategoryName(row.category) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="variety" label="品种" width="120" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="price" label="单价" width="80">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="origin" label="产地" width="80" />
        <el-table-column prop="createTime" label="提交时间" width="160" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="success" size="small" @click="handleApprove(row)">
              审核通过
            </el-button>
            <el-button type="danger" size="small" @click="handleReject(row)">
              驳回
            </el-button>
            <el-button size="small" @click="showDetail(row)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="supplies.length === 0 && !loading" description="暂无待审核供应" />

      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination
          v-model:current-page="current"
          :page-size="size"
          :total="total"
          layout="prev, pager, next, total"
          @current-change="fetchData"
        />
      </div>
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="供应详情" width="560px">
      <el-descriptions :column="1" border v-if="currentSupply">
        <el-descriptions-item label="标题">{{ currentSupply.title }}</el-descriptions-item>
        <el-descriptions-item label="品类">{{ getCategoryName(currentSupply.category) }}</el-descriptions-item>
        <el-descriptions-item label="品种">{{ currentSupply.variety }}</el-descriptions-item>
        <el-descriptions-item label="数量">{{ currentSupply.quantity }} {{ currentSupply.unit }}</el-descriptions-item>
        <el-descriptions-item label="单价">¥{{ currentSupply.price }}/{{ currentSupply.unit }}</el-descriptions-item>
        <el-descriptions-item label="产地">{{ currentSupply.origin || '--' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentSupply.contactPhone || '--' }}</el-descriptions-item>
        <el-descriptions-item label="描述">{{ currentSupply.description || '--' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button type="success" @click="handleApprove(currentSupply); detailVisible = false">审核通过</el-button>
        <el-button type="danger" @click="handleReject(currentSupply); detailVisible = false">驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getPendingSupply, approveSupply, rejectSupply } from '@/api/admin'

const supplies = ref([])
const loading = ref(false)
const current = ref(1)
const size = ref(10)
const total = ref(0)
const detailVisible = ref(false)
const currentSupply = ref(null)

function getCategoryName(cat) {
  return { SHRIMP: '虾类', FISH: '鱼类', OYSTER: '蚝类' }[cat] || cat
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getPendingSupply({
      current: current.value,
      size: size.value,
    })
    supplies.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) { /* handled */ } finally {
    loading.value = false
  }
}

function showDetail(row) {
  currentSupply.value = row
  detailVisible.value = true
}

async function handleApprove(row) {
  try {
    await approveSupply(row.id)
    ElMessage.success(`"${row.title}" 已审核通过`)
    fetchData()
  } catch (e) { /* handled */ }
}

async function handleReject(row) {
  try {
    await ElMessageBox.prompt('请输入驳回理由（可选）', '驳回确认', { inputType: 'textarea' })
    await rejectSupply(row.id)
    ElMessage.success(`"${row.title}" 已驳回`)
    fetchData()
  } catch (e) { /* cancelled or error */ }
}

onMounted(fetchData)
</script>

<style scoped>
.pagination-wrap { display: flex; justify-content: center; margin-top: 24px; }
</style>
