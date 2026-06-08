<template>
  <div v-if="userStore.isLoggedIn && !userStore.isAdmin" class="match-recommend">
    <div class="section-title">为您推荐</div>
    <div v-if="loading" style="text-align:center;padding:20px">
      <el-icon class="is-loading" :size="24"><Loading /></el-icon>
    </div>
    <div v-else-if="list.length > 0" class="card-grid">
      <el-card v-for="item in list" :key="item.id" class="recommend-card"
        @click="goToMatch(item)">
        <div class="rec-score">
          <span class="score-num">{{ Number(item.matchScore).toFixed(0) }}</span>
          <span class="score-unit">分</span>
        </div>
        <p class="rec-detail">{{ item.matchDetail }}</p>
        <div class="rec-footer">
          <el-button type="primary" size="small" link @click.stop="goToMatch(item)">
            查看详情 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
      </el-card>
    </div>
    <el-empty v-else description="发布供应或需求后，系统将自动为您匹配推荐" :image-size="60" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Loading, ArrowRight } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getRecommendations } from '@/api/match'

const router = useRouter()
const userStore = useUserStore()
const list = ref([])
const loading = ref(false)

function goToMatch(item) {
  router.push('/match')
}

onMounted(async () => {
  if (!userStore.isLoggedIn || userStore.isAdmin) return
  loading.value = true
  try {
    const res = await getRecommendations(6)
    list.value = res.data || []
  } catch (e) { /* ignore */ } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.match-recommend { margin-top: 24px; }
.recommend-card { cursor: pointer; }
.rec-score {
  display: flex; align-items: baseline; gap: 2px;
  margin-bottom: 8px;
}
.score-num { font-size: 28px; font-weight: 700; color: var(--primary); }
.score-unit { font-size: 14px; color: var(--text-secondary); }
.rec-detail { font-size: 13px; color: var(--text-secondary); line-height: 1.6; margin-bottom: 8px; }
.rec-footer { text-align: right; }
</style>
