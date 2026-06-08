<template>
  <div class="price-preview">
    <el-table :data="priceData" stripe style="width:100%">
      <el-table-column prop="categoryName" label="品类" width="100">
        <template #default="{ row }">
          <el-tag :class="`tag-${getCategoryClass(row.category)}`" size="small" effect="light">
            {{ row.categoryName }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="market" label="市场" min-width="180" />
      <el-table-column prop="variety" label="品种" width="140" />
      <el-table-column label="均价(元/斤)" width="110" sortable>
        <template #default="{ row }">
          <span class="price-cell">¥{{ row.avgPrice }}</span>
        </template>
      </el-table-column>
      <el-table-column label="最低价" width="100">
        <template #default="{ row }">¥{{ row.minPrice }}</template>
      </el-table-column>
      <el-table-column label="最高价" width="100">
        <template #default="{ row }">¥{{ row.maxPrice }}</template>
      </el-table-column>
      <el-table-column prop="recordDate" label="日期" width="120" />
    </el-table>
    <div style="text-align:center;margin-top:16px">
      <el-button type="primary" link @click="$router.push('/price')">
        查看完整走势图 <el-icon><TrendCharts /></el-icon>
      </el-button>
      <p style="text-align:center;font-size:12px;color:var(--text-muted);margin-top:8px">
        数据来源：广东省水产流通与加工协会 / 惠农网
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { TrendCharts } from '@element-plus/icons-vue'
import { getLatestPrices } from '@/api/price'

const priceData = ref([])

const categoryNames = { SHRIMP: '虾类', FISH: '鱼类', OYSTER: '蚝类' }

function getCategoryClass(cat) {
  return { SHRIMP: 'shrimp', FISH: 'fish', OYSTER: 'oyster' }[cat] || ''
}

onMounted(async () => {
  try {
    const res = await getLatestPrices()
    priceData.value = (res.data || []).map(p => ({
      ...p,
      categoryName: categoryNames[p.category] || p.category,
    }))
  } catch (e) { /* ignore */ }
})
</script>

<style scoped>
.price-cell { color: #1e40af; font-weight: 600; }
</style>
