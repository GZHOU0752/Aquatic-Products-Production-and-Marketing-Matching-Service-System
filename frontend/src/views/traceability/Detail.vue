<template>
  <div class="page-container">
    <el-page-header @back="$router.back()" content="产地溯源档案">
      <template #breadcrumb>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/supply' }">供应大厅</el-breadcrumb-item>
          <el-breadcrumb-item>产地溯源</el-breadcrumb-item>
        </el-breadcrumb>
      </template>
    </el-page-header>

    <div v-if="traceability.id" class="traceability-content">
      <!-- 顶部标识 -->
      <div class="trace-header">
        <el-icon :size="48" color="#2563eb"><CircleCheckFilled /></el-icon>
        <div>
          <h2>产地溯源档案</h2>
          <p>扫码溯源，品质保障 · 从养殖场到餐桌全程可追溯</p>
        </div>
      </div>

      <!-- 养殖场信息 -->
      <el-card class="trace-card">
        <template #header>
          <div class="card-header-title">
            <el-icon><OfficeBuilding /></el-icon> 养殖场信息
          </div>
        </template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="养殖场名称">{{ traceability.farmName }}</el-descriptions-item>
          <el-descriptions-item label="养殖户">{{ traceability.farmerName }}</el-descriptions-item>
          <el-descriptions-item label="养殖场地址" :span="2">{{ traceability.farmAddress }}</el-descriptions-item>
          <el-descriptions-item label="投苗日期">{{ traceability.breedDate || '--' }}</el-descriptions-item>
          <el-descriptions-item label="预计收获">{{ traceability.harvestDate || '--' }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 养殖过程 -->
      <el-card class="trace-card">
        <template #header>
          <div class="card-header-title">
            <el-icon><Document /></el-icon> 养殖过程
          </div>
        </template>
        <div class="info-block">
          <h4>饲料信息</h4>
          <p>{{ traceability.feedInfo || '暂无记录' }}</p>
        </div>
        <div class="info-block">
          <h4>水质信息</h4>
          <p>{{ traceability.waterQuality || '暂无记录' }}</p>
        </div>
      </el-card>

      <!-- 认证信息 -->
      <el-card class="trace-card">
        <template #header>
          <div class="card-header-title">
            <el-icon><Medal /></el-icon> 认证与资质
          </div>
        </template>
        <div class="certification-list">
          <el-tag v-for="cert in certList" :key="cert" type="primary" size="large" effect="light">
            <el-icon><CircleCheck /></el-icon> {{ cert }}
          </el-tag>
          <span v-if="certList.length === 0" class="no-data">暂无认证信息</span>
        </div>
      </el-card>

      <!-- 溯源时间线 -->
      <el-card class="trace-card">
        <template #header>
          <div class="card-header-title">
            <el-icon><Clock /></el-icon> 溯源时间线
          </div>
        </template>
        <el-timeline>
          <el-timeline-item v-if="traceability.breedDate"
            :timestamp="traceability.breedDate" placement="top" type="primary">
            投苗养殖
          </el-timeline-item>
          <el-timeline-item v-if="traceability.createTime"
            :timestamp="traceability.createTime?.substring(0, 10)" placement="top" type="primary">
            溯源档案建立
          </el-timeline-item>
          <el-timeline-item v-if="traceability.harvestDate"
            :timestamp="traceability.harvestDate" placement="top" type="primary">
            预计收获上市
          </el-timeline-item>
        </el-timeline>
      </el-card>
    </div>

    <el-empty v-if="!traceability.id && !loading" description="该供应信息暂无溯源档案">
      <el-button type="primary" @click="$router.back()">返回</el-button>
    </el-empty>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { CircleCheckFilled, OfficeBuilding, Document, Medal, CircleCheck, Clock } from '@element-plus/icons-vue'
import { getTraceability } from '@/api/traceability'

const route = useRoute()
const traceability = ref({})
const loading = ref(true)

const certList = computed(() => {
  if (!traceability.value.certification) return []
  return traceability.value.certification.split(/[,，、]/).filter(Boolean)
})

onMounted(async () => {
  try {
    const res = await getTraceability(route.params.supplyId)
    traceability.value = res.data
  } catch (e) { /* no traceability */ } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.traceability-content { max-width: 800px; margin-top: 20px; }
.trace-header { display: flex; align-items: center; gap: 16px; margin-bottom: 24px; padding: 24px; background: linear-gradient(135deg, #eff6ff, #dbeafe); border-radius: 12px; }
.trace-header h2 { font-size: 22px; margin-bottom: 4px; }
.trace-header p { color: var(--text-secondary); }
.trace-card { margin-bottom: 16px; }
.card-header-title { display: flex; align-items: center; gap: 8px; font-weight: 600; font-size: 16px; }
.info-block { margin-bottom: 20px; }
.info-block h4 { margin-bottom: 8px; color: var(--text-primary); }
.info-block p { color: var(--text-secondary); line-height: 1.8; }
.certification-list { display: flex; gap: 12px; flex-wrap: wrap; }
.no-data { color: var(--text-muted); }
</style>
