<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">需求大厅</h1>
      <p class="page-subtitle">浏览全国采购商的水产采购需求，找到合适的买家</p>
    </div>

    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索需求标题/品种..." clearable style="width:300px"
        :prefix-icon="Search" @keyup.enter="handleSearch" />
      <el-select v-model="category" placeholder="全部品类" clearable style="width:150px" @change="handleSearch">
        <el-option label="🦐 虾类" value="SHRIMP" />
        <el-option label="🐟 鱼类" value="FISH" />
        <el-option label="🦪 蚝类" value="OYSTER" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
      <el-button v-if="userStore.isBuyer || userStore.isAdmin" type="success" :icon="Plus"
        @click="$router.push('/demand/publish')">发布需求</el-button>
    </div>

    <div v-loading="loading" class="card-grid" element-loading-text="加载中...">
      <el-card v-for="item in list" :key="item.id" class="demand-card"
        @click="$router.push(`/demand/${item.id}`)">
        <div class="card-tag">
          <el-tag :class="`tag-${getCategoryClass(item.category)}`" size="small" effect="light">
            求购 · {{ getCategoryName(item.category) }}
          </el-tag>
        </div>
        <h3 class="card-title">{{ item.title }}</h3>
        <p class="card-info">{{ item.variety || '不限品种' }} · 需求{{ item.quantity }}{{ item.unit }}</p>
        <div class="card-bottom">
          <span class="card-price">
            预算 ¥{{ item.priceMin || '--' }}-{{ item.priceMax || '--' }}/{{ item.unit }}
          </span>
        </div>
        <div class="card-footer">
          <span>{{ item.createTime?.substring(0, 10) }}</span>
          <el-button type="primary" size="small" link @click.stop="$router.push(`/demand/${item.id}`)">
            查看详情
          </el-button>
        </div>
      </el-card>
    </div>

    <el-empty v-if="list.length === 0 && !loading" description="暂无需求信息" />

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
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Search, Plus } from '@element-plus/icons-vue'
import { getDemandList } from '@/api/demand'
import { useUserStore } from '@/store/user'

const route = useRoute()
const userStore = useUserStore()

const list = ref([])
const loading = ref(false)
const current = ref(1)
const size = ref(12)
const total = ref(0)
const keyword = ref('')
const category = ref('')

function getCategoryName(cat) {
  return { SHRIMP: '虾类', FISH: '鱼类', OYSTER: '蚝类' }[cat] || cat
}

function getCategoryClass(cat) {
  return { SHRIMP: 'shrimp', FISH: 'fish', OYSTER: 'oyster' }[cat] || ''
}

function handleSearch() {
  current.value = 1
  fetchData()
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getDemandList({
      current: current.value,
      size: size.value,
      category: category.value || undefined,
      keyword: keyword.value || undefined,
    })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    // ignored
  } finally {
    loading.value = false
  }
}

onMounted(fetchData)
</script>

<style scoped>
.demand-card { cursor: pointer; }
.pagination-wrap { display: flex; justify-content: center; margin-top: var(--space-8); }
.search-bar { display: flex; gap: var(--space-3); margin-bottom: var(--space-6); flex-wrap: wrap; }
@media (max-width: 768px) {
  .search-bar .el-input { width: 100% !important; }
  .search-bar .el-select { width: 100% !important; }
  .card-grid { grid-template-columns: 1fr; }
}
</style>
