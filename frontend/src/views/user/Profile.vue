<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">个人中心</h1>
    </div>

    <el-row :gutter="20">
      <el-col :span="8">
        <el-card>
          <div class="profile-header">
            <el-avatar :size="80" :src="userStore.userInfo.avatar"><el-icon><UserFilled /></el-icon></el-avatar>
            <h3>{{ userStore.userInfo.nickname }}</h3>
            <el-tag :type="roleTagType" size="small">{{ userStore.roleName }}</el-tag>
          </div>
          <el-divider />
          <el-descriptions :column="1">
            <el-descriptions-item label="用户名">{{ userStore.userInfo.username }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ userStore.userInfo.phone || '未绑定' }}</el-descriptions-item>
            <el-descriptions-item label="角色">
              <el-tag :type="roleTagType" size="small">{{ userStore.roleName }}</el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 快捷入口：仅养殖户/采购商可见 -->
        <el-card v-if="!userStore.isAdmin" style="margin-top:16px">
          <template #header>快捷入口</template>
          <div class="quick-links">
            <el-button v-if="userStore.isFarmer" type="primary" plain style="width:100%;margin-bottom:8px"
              @click="$router.push('/supply/publish')">
              <el-icon><Plus /></el-icon> 发布供应
            </el-button>
            <el-button v-if="userStore.isBuyer" type="primary" plain style="width:100%;margin-bottom:8px"
              @click="$router.push('/demand/publish')">
              <el-icon><Plus /></el-icon> 发布需求
            </el-button>
            <el-button type="primary" plain style="width:100%;margin-bottom:8px" @click="$router.push('/order')">
              <el-icon><Document /></el-icon> 我的订单
            </el-button>
            <el-button type="primary" plain style="width:100%" @click="$router.push('/match')">
              <el-icon><Connection /></el-icon> 智能匹配
            </el-button>
          </div>
        </el-card>

        <!-- 管理员快捷入口 -->
        <el-card v-if="userStore.isAdmin" style="margin-top:16px">
          <template #header>管理入口</template>
          <div class="quick-links">
            <el-button type="primary" plain style="width:100%;margin-bottom:8px" @click="$router.push('/admin')">
              <el-icon><DataAnalysis /></el-icon> 管理仪表盘
            </el-button>
            <el-button type="primary" plain style="width:100%;margin-bottom:8px" @click="$router.push('/admin/users')">
              <el-icon><User /></el-icon> 用户管理
            </el-button>
            <el-button type="primary" plain style="width:100%" @click="$router.push('/admin/supply')">
              <el-icon><DocumentChecked /></el-icon> 供应审核
            </el-button>
          </div>
        </el-card>
      </el-col>

      <el-col :span="16">
        <!-- 养殖户看到自己的供应 -->
        <el-card v-if="userStore.isFarmer">
          <template #header>我的供应</template>
          <el-table :data="mySupplies" stripe v-loading="loading">
            <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
            <el-table-column label="品类" width="100">
              <template #default="{ row }">
                <el-tag size="small">{{ getCategoryName(row.category) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="variety" label="品种" width="120" />
            <el-table-column prop="price" label="单价" width="100">
              <template #default="{ row }">¥{{ row.price }}/{{ row.unit }}</template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : row.status === 0 ? 'warning' : 'info'" size="small">
                  {{ row.status === 1 ? '已发布' : row.status === 0 ? '待审核' : '已下架' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="发布时间" width="120">
              <template #default="{ row }">{{ row.createTime?.substring(0, 10) }}</template>
            </el-table-column>
          </el-table>
          <el-empty v-if="mySupplies.length === 0 && !loading" description="暂无供应">
            <el-button type="primary" @click="$router.push('/supply/publish')">发布供应</el-button>
          </el-empty>
        </el-card>

        <!-- 采购商看到自己的需求 -->
        <el-card v-if="userStore.isBuyer" :style="userStore.isFarmer ? 'margin-top:16px' : ''">
          <template #header>我的需求</template>
          <el-table :data="myDemands" stripe v-loading="loading">
            <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
            <el-table-column label="品类" width="100">
              <template #default="{ row }">
                <el-tag size="small">{{ getCategoryName(row.category) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="需求数量" width="100" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                  {{ row.status === 1 ? '已发布' : '已关闭' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="发布时间" width="120">
              <template #default="{ row }">{{ row.createTime?.substring(0, 10) }}</template>
            </el-table-column>
          </el-table>
          <el-empty v-if="myDemands.length === 0 && !loading" description="暂无需求">
            <el-button type="primary" @click="$router.push('/demand/publish')">发布需求</el-button>
          </el-empty>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Plus, Document, Connection, DataAnalysis, User, DocumentChecked } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getSupplyList } from '@/api/supply'
import { getDemandList } from '@/api/demand'

const userStore = useUserStore()
const loading = ref(false)
const mySupplies = ref([])
const myDemands = ref([])

const roleTagType = computed(() => {
  const map = { FARMER: '', BUYER: 'primary', ADMIN: '' }
  return map[userStore.userInfo.role] || 'info'
})

function getCategoryName(cat) {
  return { SHRIMP: '虾类', FISH: '鱼类', OYSTER: '蚝类' }[cat] || cat
}

onMounted(async () => {
  loading.value = true
  const userId = userStore.userInfo.userId
  try {
    const promises = []
    // 按角色只加载自己的数据（管理员不加载）
    if (userStore.isFarmer) {
      promises.push(getSupplyList({ current: 1, size: 20, userId }))
    } else {
      promises.push(Promise.resolve({ data: { records: [] } }))
    }
    if (userStore.isBuyer) {
      promises.push(getDemandList({ current: 1, size: 20, userId }))
    } else {
      promises.push(Promise.resolve({ data: { records: [] } }))
    }
    const [supplyRes, demandRes] = await Promise.all(promises)
    mySupplies.value = supplyRes.data?.records || []
    myDemands.value = demandRes.data?.records || []
  } catch (e) { /* ignore */ } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.profile-header { text-align: center; }
.profile-header h3 { margin: 12px 0 8px; }
.quick-links { display: flex; flex-direction: column; gap: 8px; }
.quick-links .el-button { margin: 0 !important; }
</style>
