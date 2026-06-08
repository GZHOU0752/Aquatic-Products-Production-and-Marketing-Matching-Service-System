<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">智能匹配中心</h1>
      <p class="page-subtitle">AI 大模型分析供需数据，自动推荐最佳匹配</p>
    </div>

    <!-- 一键匹配按钮 -->
    <div v-if="!loading && matches.length === 0" style="text-align:center;padding:40px 0">
      <el-empty description="点击下方按钮，AI 将自动分析您的供需并匹配最佳对象">
        <el-button type="primary" size="large" :loading="loading" :icon="Connection" @click="doMatch">
          开始 AI 智能匹配
        </el-button>
      </el-empty>
    </div>

    <div v-if="loading" style="text-align:center;padding:60px 0">
      <el-icon class="is-loading" :size="48" color="var(--primary)"><Loading /></el-icon>
      <p style="margin-top:16px;color:var(--text-secondary)">AI 正在分析您的供需数据，匹配最佳对象...</p>
    </div>

    <!-- 匹配结果 -->
    <div v-if="!loading && matches.length > 0">
      <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px">
        <div class="section-title" style="margin-bottom:0;border-bottom:none">
          匹配结果 ({{ matches.length }}条)
        </div>
        <el-button type="primary" :icon="Refresh" size="small" :loading="loading" @click="doMatch">
          重新匹配
        </el-button>
      </div>

      <div class="match-list">
        <el-card v-for="item in matches" :key="item.id" class="match-card">
          <div class="match-header">
            <div class="match-score">
              <el-progress type="dashboard" :percentage="Number(item.matchScore)" :width="60"
                :color="scoreColor(item.matchScore)" />
              <span class="score-label">匹配度</span>
            </div>
            <div class="match-info">
              <div class="match-titles">
                <span class="match-label your">您的</span>
                <span class="match-title">{{ userStore.isFarmer ? item.supplyTitle : item.demandTitle }}</span>
                <el-icon><Right /></el-icon>
                <span class="match-label match">匹配</span>
                <span class="match-title">{{ userStore.isFarmer ? item.demandTitle : item.supplyTitle }}</span>
              </div>
              <el-tag v-if="item.matchDetail && item.matchDetail.includes('AI分析')" type="primary" size="small" effect="dark" style="margin:6px 0">🤖 AI 分析</el-tag>
              <p class="match-detail" v-html="formatDetail(item.matchDetail)"></p>
              <p v-if="item.matchDetail && item.matchDetail.includes('建议:')" class="ai-suggestion">
                💡 {{ extractSuggestion(item.matchDetail) }}
              </p>
              <div class="match-actions">
                <el-tag v-if="item.status === 0" type="warning" size="small">待查看</el-tag>
                <el-tag v-else-if="item.status === 1" type="info" size="small">已查看</el-tag>
                <el-tag v-else type="success" size="small">已联系</el-tag>
                <el-button v-if="item.status === 0" size="small" type="primary" @click="handleView(item)">标记已查看</el-button>
                <el-button v-if="item.status === 1" size="small" type="success" @click="handleContact(item)">标记已联系</el-button>
                <el-button size="small" @click="goToDetail(item)">查看详情</el-button>
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

defineOptions({ name: 'MatchCenter' })
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Connection, Refresh, Loading, Right } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { matchAllForUser, markMatchViewed, markMatchContacted } from '@/api/match'

const router = useRouter()
const userStore = useUserStore()
const matches = ref([])
const loading = ref(false)

function scoreColor(score) {
  const s = Number(score)
  if (s >= 80) return '#1e40af'
  if (s >= 60) return '#2563eb'
  if (s >= 40) return '#3b82f6'
  return '#60a5fa'
}

function formatDetail(detail) {
  if (!detail) return ''
  return detail.replace(/\| 建议:/g, '<br/>建议:').replace(/\|/g, '<br/>')
}

function extractSuggestion(detail) {
  if (!detail) return ''
  const idx = detail.indexOf('建议:')
  return idx > -1 ? detail.substring(idx + 3) : ''
}

async function doMatch() {
  loading.value = true
  try {
    const res = await matchAllForUser()
    matches.value = res.data || []
    if (matches.value.length === 0) {
      ElMessage.info('未找到匹配结果，请先发布供应或需求')
    } else {
      const aiCount = matches.value.filter(m => m.matchDetail && m.matchDetail.includes('AI分析')).length
      ElMessage.success(`匹配完成，共 ${matches.value.length} 条结果${aiCount > 0 ? `（AI分析 ${aiCount} 条）` : ''}`)
    }
  } catch (e) { /* handled */ } finally {
    loading.value = false
  }
}

async function handleView(item) {
  try {
    await markMatchViewed(item.id)
    item.status = 1
    ElMessage.success('已标记为已查看')
  } catch (e) { /* handled */ }
}

async function handleContact(item) {
  try {
    await markMatchContacted(item.id)
    item.status = 2
    ElMessage.success('已标记为已联系')
  } catch (e) { /* handled */ }
}

function goToDetail(item) {
  // 养殖户看匹配到的需求，采购商看匹配到的供应
  if (userStore.isFarmer) {
    router.push(`/demand/${item.demandId}`)
  } else {
    router.push(`/supply/${item.supplyId}`)
  }
}
</script>

<style scoped>
.match-card { margin-bottom: 10px; }
.match-header { display: flex; align-items: center; gap: 24px; }
.match-score { text-align: center; flex-shrink: 0; }
.score-label { font-size: 12px; color: var(--text-secondary); display: block; margin-top: 4px; }
.match-info { flex: 1; min-width: 0; }
.match-titles { display: flex; align-items: center; gap: 6px; flex-wrap: wrap; margin-bottom: 8px; }
.match-label { font-size: 11px; padding: 1px 6px; border-radius: 4px; font-weight: 600; }
.match-label.your { background: var(--primary-bg); color: var(--primary-dark); }
.match-label.match { background: #f0fdf4; color: #166534; }
.match-title { font-size: 13px; font-weight: 600; color: var(--text-primary); max-width: 200px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.match-detail { font-size: 14px; color: var(--text-secondary); margin-bottom: 8px; line-height: 1.6; }
.ai-suggestion { font-size: 13px; color: var(--primary-dark); background: var(--primary-bg); padding: 8px 12px; border-radius: 6px; line-height: 1.5; margin-bottom: 10px; }
.match-actions { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
</style>
