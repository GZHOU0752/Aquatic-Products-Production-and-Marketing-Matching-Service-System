<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">价格行情走势</h1>
      <p class="page-subtitle">粤西水产市场实时价格数据 · 数据来源：广东省水产流通与加工协会 / 惠农网</p>
    </div>

    <!-- 品类均价卡片 -->
    <el-row :gutter="16" style="margin-bottom:24px">
      <el-col :span="8" v-for="item in avgPrices" :key="item.category">
        <el-card class="avg-card">
          <div class="avg-card-inner">
            <span class="avg-cat">{{ item.categoryName }}</span>
            <span class="avg-price">¥{{ item.avgPrice }}</span>
            <span class="avg-range">¥{{ item.minPrice }} ~ ¥{{ item.maxPrice }}</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 筛选条件 -->
    <el-card style="margin-bottom:20px">
      <div class="search-bar">
        <el-select v-model="chartCategory" placeholder="选择品类" style="width:150px" @change="onCategoryChange">
          <el-option label="🦐 虾类" value="SHRIMP" />
          <el-option label="🐟 鱼类" value="FISH" />
          <el-option label="🦪 蚝类" value="OYSTER" />
        </el-select>
        <el-select v-model="chartVariety" placeholder="选择品种" style="width:180px" @change="fetchChartData">
          <el-option v-for="v in varieties" :key="v" :label="v" :value="v" />
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          @change="fetchChartData"
        />
        <el-button type="primary" @click="fetchChartData">查询</el-button>
      </div>
    </el-card>

    <!-- 走势图 -->
    <el-card>
      <template #header>
        <span style="font-weight:600">价格走势图</span>
        <span style="margin-left:8px;color:var(--text-secondary);font-size:14px">
          {{ chartVariety || '请选择品种' }}
        </span>
      </template>
      <div ref="chartRef" style="width:100%;height:400px"></div>
    </el-card>

    <!-- 最新行情表 -->
    <el-card style="margin-top:20px">
      <template #header>最新行情数据</template>
      <el-table :data="latestPrices" stripe>
        <el-table-column label="品类" width="100">
          <template #default="{ row }">
            <el-tag :class="`tag-${getCategoryClass(row.category)}`" size="small" effect="light">
              {{ getCategoryName(row.category) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="variety" label="品种" width="150" />
        <el-table-column prop="market" label="市场" min-width="200" />
        <el-table-column label="均价(元/斤)" width="120" sortable>
          <template #default="{ row }">
            <span style="color:#1e40af;font-weight:600">¥{{ row.avgPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column label="最低价" width="100">
          <template #default="{ row }">¥{{ row.minPrice }}</template>
        </el-table-column>
        <el-table-column label="最高价" width="100">
          <template #default="{ row }">¥{{ row.maxPrice }}</template>
        </el-table-column>
        <el-table-column prop="recordDate" label="日期" width="130" sortable />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick, watch } from 'vue'
import * as echarts from 'echarts'
import { getPriceTrends, getLatestPrices, getCategories, getVarieties, getCategoryAvgPrice } from '@/api/price'

const chartRef = ref(null)
let chartInstance = null

function handleResize() {
  chartInstance?.resize()
}

const chartCategory = ref('SHRIMP')
const chartVariety = ref('')
const varieties = ref([])
const dateRange = ref([])
const chartData = ref([])
const latestPrices = ref([])
const avgPrices = ref([])

const categoryNames = { SHRIMP: '虾类', FISH: '鱼类', OYSTER: '蚝类' }

function getCategoryName(cat) {
  return categoryNames[cat] || cat
}

function getCategoryClass(cat) {
  return { SHRIMP: 'shrimp', FISH: 'fish', OYSTER: 'oyster' }[cat] || ''
}

async function onCategoryChange() {
  chartVariety.value = ''
  try {
    const res = await getVarieties(chartCategory.value)
    varieties.value = (res.data || []).filter(v => !v.includes('统货'))
    if (varieties.value.length > 0) {
      chartVariety.value = varieties.value[0]
      fetchChartData()
    }
  } catch (e) { /* handled */ }
}

async function fetchChartData() {
  if (!chartCategory.value) return
  try {
    const params = {
      category: chartCategory.value,
      variety: chartVariety.value || undefined,
      startDate: dateRange.value?.[0] || undefined,
      endDate: dateRange.value?.[1] || undefined,
    }
    const res = await getPriceTrends(params)
    chartData.value = res.data || []
    renderChart()
  } catch (e) { /* handled */ }
}

function renderChart() {
  if (!chartRef.value) return
  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
  }

  const data = chartData.value
  const dates = [...new Set(data.map(d => d.recordDate))].sort()

  // 按市场分组
  const marketMap = {}
  data.forEach(d => {
    const m = d.market || '未知市场'
    if (!marketMap[m]) marketMap[m] = {}
    marketMap[m][d.recordDate] = d.avgPrice
  })

  const series = Object.entries(marketMap).map(([market, priceMap]) => ({
    name: market,
    type: 'line',
    smooth: true,
    data: dates.map(d => priceMap[d] || null),
    symbol: 'circle',
    symbolSize: 6,
  }))

  const option = {
    color: ['#2563eb', '#1e40af', '#3b82f6', '#60a5fa', '#1d4ed8'],
    tooltip: {
      trigger: 'axis',
      formatter: function(params) {
        let html = params[0].axisValue + '<br/>'
        params.forEach(p => {
          if (p.value !== null && p.value !== undefined) {
            html += `${p.marker} ${p.seriesName}: ¥${p.value}/斤<br/>`
          }
        })
        return html
      },
    },
    legend: { bottom: 0, data: Object.keys(marketMap) },
    grid: { left: 60, right: 30, top: 30, bottom: 40 },
    xAxis: { type: 'category', data: dates, boundaryGap: false },
    yAxis: {
      type: 'value',
      name: '元/斤',
      axisLabel: { formatter: '¥{value}' },
    },
    series,
  }

  chartInstance.setOption(option, true)
}

onMounted(async () => {
  // 加载均价
  try {
    const res = await getCategoryAvgPrice()
    avgPrices.value = (res.data || []).slice(0, 3)
  } catch (e) { /* ignore */ }

  // 加载最新行情
  try {
    const res = await getLatestPrices()
    latestPrices.value = res.data || []
  } catch (e) { /* ignore */ }

  // 加载品类和品种
  await onCategoryChange()
})

window.addEventListener('resize', handleResize)

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
  chartInstance = null
})
</script>

<style scoped>
.avg-card-inner { text-align: center; }
.avg-cat { font-size: 14px; color: var(--text-secondary); display: block; }
.avg-price { font-size: 28px; font-weight: 700; color: #1e40af; display: block; margin: 4px 0; }
.avg-range { font-size: 12px; color: var(--text-muted); }
</style>
