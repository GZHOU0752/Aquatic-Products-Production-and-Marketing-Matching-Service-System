<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">管理后台</h1>
      <p class="page-subtitle">系统数据概览与统计</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" style="margin-bottom:24px">
      <el-col :span="6" v-for="card in statCards" :key="card.label">
        <el-card>
          <div class="dash-stat">
            <span class="dash-stat-label">{{ card.label }}</span>
            <span class="dash-stat-value" :style="{ color: card.color }">{{ card.value }}</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 用户统计 + 品类分布 -->
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card>
          <template #header>用户概览</template>
          <el-row :gutter="16">
            <el-col :span="8" v-for="u in userStats" :key="u.label">
              <div class="user-stat-item">
                <el-icon :size="32" :color="u.color"><UserFilled /></el-icon>
                <div>
                  <span class="stat-val">{{ u.value }}</span>
                  <span class="stat-lbl">{{ u.label }}</span>
                </div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>供需与订单概览</template>
          <el-row :gutter="16">
            <el-col :span="8" v-for="s in bizStats" :key="s.label">
              <div class="user-stat-item">
                <el-icon :size="32" :color="s.color"><component :is="s.icon" /></el-icon>
                <div>
                  <span class="stat-val">{{ s.value }}</span>
                  <span class="stat-lbl">{{ s.label }}</span>
                </div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快速入口 -->
    <el-card style="margin-top:16px">
      <template #header>管理入口</template>
      <div style="display:flex;gap:12px;flex-wrap:wrap">
        <el-button type="primary" :icon="User" @click="$router.push('/admin/users')">用户管理</el-button>
        <el-button type="warning" :icon="DocumentChecked" @click="$router.push('/admin/supply')">供应审核</el-button>
        <el-button :icon="TrendCharts" @click="$router.push('/price')">价格行情</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { User, DocumentChecked, TrendCharts, UserFilled, Sell, ShoppingCart } from '@element-plus/icons-vue'
import { getDashboard } from '@/api/admin'

const statCards = ref([])
const userStats = ref([])
const bizStats = ref([])

onMounted(async () => {
  try {
    const res = await getDashboard()
    const d = res.data || {}

    statCards.value = [
      { label: '总用户数', value: d.totalUsers || 0, color: 'var(--primary)' },
      { label: '供应信息', value: d.totalSupplies || 0, color: 'var(--primary)' },
      { label: '采购需求', value: d.totalDemands || 0, color: 'var(--primary-light)' },
      { label: '交易订单', value: d.totalOrders || 0, color: 'var(--primary-dark)' },
      { label: '今日新增供应', value: d.todaySupplies || 0, color: 'var(--primary-deep)' },
      { label: '今日新增订单', value: d.todayOrders || 0, color: 'var(--primary-deep)' },
    ]

    userStats.value = [
      { label: '养殖户', value: d.farmerCount || 0, color: 'var(--primary)' },
      { label: '采购商', value: d.buyerCount || 0, color: 'var(--primary)' },
      { label: '总用户', value: d.totalUsers || 0, color: 'var(--primary-light)' },
    ]

    bizStats.value = [
      { label: '供应', value: d.totalSupplies || 0, color: 'var(--primary)', icon: 'Sell' },
      { label: '需求', value: d.totalDemands || 0, color: 'var(--primary-light)', icon: 'ShoppingCart' },
      { label: '待审核', value: d.pendingSupplies || 0, color: 'var(--primary)', icon: 'DocumentChecked' },
      { label: '已完成订单', value: d.completedOrders || 0, color: 'var(--primary)', icon: 'TrendCharts' },
      { label: '待确认订单', value: d.pendingOrders || 0, color: 'var(--primary-light)', icon: 'DocumentChecked' },
      { label: '总订单', value: d.totalOrders || 0, color: 'var(--primary-dark)', icon: 'ShoppingCart' },
    ]
  } catch (e) { /* ignore */ }
})
</script>

<style scoped>
.dash-stat { text-align: center; }
.dash-stat-label { font-size: 13px; color: var(--text-secondary); display: block; margin-bottom: 4px; }
.dash-stat-value { font-size: 32px; font-weight: 700; }
.user-stat-item { display: flex; align-items: center; gap: 12px; padding: 8px 0; }
.stat-val { font-size: 22px; font-weight: 700; display: block; }
.stat-lbl { font-size: 12px; color: var(--text-secondary); }
</style>
