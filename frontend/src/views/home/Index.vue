<template>
  <div class="home-page">
    <!-- Hero区域 -->
    <section class="hero-section">
      <div class="hero-inner">
        <h1>粤西水产，产地直供</h1>
        <p>湛江、茂名、阳江优质水产品直接对接全国采购商</p>
        <div class="hero-search">
          <el-input v-model="keyword" size="large" placeholder="搜索品种、产地..." clearable
            @keyup.enter="handleSearch">
            <template #prepend>
              <el-select v-model="searchCategory" placeholder="全部品类" style="width:130px">
                <el-option label="全部品类" value="" />
                <el-option label="虾类" value="SHRIMP" />
                <el-option label="鱼类" value="FISH" />
                <el-option label="蚝类" value="OYSTER" />
              </el-select>
            </template>
            <template #append>
              <el-button :icon="Search" @click="handleSearch" />
            </template>
          </el-input>
        </div>
        <div class="hero-links">
          <el-button size="large" round class="hero-btn-outline" @click="$router.push('/supply')">浏览供应</el-button>
          <el-button size="large" round class="hero-btn-outline" @click="$router.push('/demand')">发布需求</el-button>
        </div>
      </div>
    </section>

    <!-- 品类快捷入口 -->
    <section class="page-container">
      <div class="category-row">
        <router-link to="/supply?category=SHRIMP" class="cat-entry">
          <img src="/虾.jpg" alt="虾类" class="cat-img" />
          <div>
            <span class="cat-label">虾类</span>
            <span class="cat-hint">南美白对虾 · 斑节对虾</span>
          </div>
        </router-link>
        <router-link to="/supply?category=FISH" class="cat-entry">
          <img src="/鱼.jpg" alt="鱼类" class="cat-img" />
          <div>
            <span class="cat-label">鱼类</span>
            <span class="cat-hint">罗非鱼 · 石斑鱼 · 金鲳鱼</span>
          </div>
        </router-link>
        <router-link to="/supply?category=OYSTER" class="cat-entry">
          <img src="/生蚝.jpg" alt="蚝类" class="cat-img" />
          <div>
            <span class="cat-label">蚝类</span>
            <span class="cat-hint">程村蚝 · 太平洋牡蛎</span>
          </div>
        </router-link>
      </div>
    </section>

    <!-- 热门供应 -->
    <section class="page-container">
      <div class="section-title">热门供应</div>
      <div class="card-grid">
        <el-card v-for="item in hotSupplies" :key="item.id" class="supply-card"
          @click="$router.push(`/supply/${item.id}`)">
          <div class="card-tag">
            <el-tag :class="`tag-${getCategoryClass(item.category)}`" size="small" effect="light">
              {{ getCategoryName(item.category) }}
            </el-tag>
          </div>
          <h3 class="card-title">{{ item.title }}</h3>
          <p class="card-variety">{{ item.variety }} · {{ item.origin }}</p>
          <div class="card-bottom">
            <span class="card-price">¥{{ item.price }}/{{ item.unit }}</span>
            <span class="card-qty">{{ item.quantity }}{{ item.unit }}可售</span>
          </div>
          <div class="card-footer">
            <span><el-icon><View /></el-icon> {{ item.viewCount }}</span>
            <span>{{ item.createTime?.substring(0, 10) }}</span>
          </div>
        </el-card>
      </div>
      <div style="text-align:center;margin-top:24px">
        <el-button type="primary" size="large" round @click="$router.push('/supply')">
          查看更多供应 <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
    </section>

    <!-- 最新需求 -->
    <section class="page-container">
      <div class="section-title">最新采购需求</div>
      <div class="card-grid">
        <el-card v-for="item in latestDemands" :key="item.id" class="demand-card"
          @click="$router.push(`/demand/${item.id}`)">
          <div class="card-tag">
            <el-tag :class="`tag-${getCategoryClass(item.category)}`" size="small" effect="light">
              求购 · {{ getCategoryName(item.category) }}
            </el-tag>
          </div>
          <h3 class="card-title">{{ item.title }}</h3>
          <p class="card-variety">{{ item.variety || '不限品种' }} · 需求{{ item.quantity }}{{ item.unit }}</p>
          <div class="card-bottom">
            <span class="card-price">
              ¥{{ item.priceMin }}-{{ item.priceMax }}/{{ item.unit }}
            </span>
          </div>
          <div class="card-footer">
            <span><el-icon><View /></el-icon> {{ item.viewCount }}</span>
            <span>{{ item.createTime?.substring(0, 10) }}</span>
          </div>
        </el-card>
      </div>
      <div style="text-align:center;margin-top:24px">
        <el-button size="large" round @click="$router.push('/demand')">
          查看更多需求 <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
    </section>

    <!-- 智能推荐 -->
    <section class="page-container">
      <MatchRecommend />
    </section>

    <!-- 价格行情预览 -->
    <section class="page-container">
      <div class="section-title">今日价格行情</div>
      <PricePreview />
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, View, ArrowRight } from '@element-plus/icons-vue'
import { getHotSupplies } from '@/api/supply'
import { getDemandList } from '@/api/demand'
import PricePreview from './PricePreview.vue'
import MatchRecommend from './MatchRecommend.vue'

const router = useRouter()
const keyword = ref('')
const searchCategory = ref('')
const hotSupplies = ref([])
const latestDemands = ref([])
function getCategoryName(cat) {
  return { SHRIMP: '虾类', FISH: '鱼类', OYSTER: '蚝类' }[cat] || cat
}

function getCategoryClass(cat) {
  return { SHRIMP: 'shrimp', FISH: 'fish', OYSTER: 'oyster' }[cat] || ''
}

function handleSearch() {
  if (keyword.value) {
    router.push(`/supply?keyword=${keyword.value}&category=${searchCategory.value}`)
  }
}

onMounted(async () => {
  try {
    const [supplyRes, demandRes] = await Promise.all([
      getHotSupplies(6),
      getDemandList({ current: 1, size: 6 }),
    ])
    hotSupplies.value = supplyRes.data?.records || []
    latestDemands.value = demandRes.data?.records || []
  } catch (e) {
    // ignore
  }
})
</script>

<style scoped>
.hero-section {
  background: linear-gradient(135deg, rgba(10,25,50,0.7) 0%, rgba(15,40,90,0.65) 100%), url('/背景.jpg') center/cover no-repeat;
  color: white;
  padding: 80px 0 110px;
  text-align: center;
}

.hero-inner {
  max-width: 680px;
  margin: 0 auto;
  padding: 0 20px;
}

.hero-inner h1 {
  font-size: clamp(1.75rem, 5vw, 2.5rem);
  font-weight: 800;
  margin-bottom: 10px;
  letter-spacing: -0.02em;
}

.hero-inner p {
  font-size: 1.05rem;
  opacity: 0.78;
  margin-bottom: 36px;
  line-height: 1.6;
}

.hero-search {
  max-width: 560px;
  margin: 0 auto 28px;
}

.hero-links {
  display: flex;
  justify-content: center;
  gap: 14px;
  flex-wrap: wrap;
}

.hero-btn-outline {
  color: #fff !important;
  border-color: rgba(255,255,255,.45) !important;
  background: transparent !important;
}
.hero-btn-outline:hover {
  border-color: #fff !important;
  background: rgba(255,255,255,.1) !important;
}

/* 品类入口 */
.category-row {
  display: flex;
  gap: 16px;
  margin-top: -44px;
  position: relative;
  z-index: 10;
}

.cat-entry {
  flex: 1;
  background: var(--bg-card);
  border-radius: var(--radius);
  padding: 20px 24px;
  display: flex;
  align-items: center;
  gap: 14px;
  border: 1px solid var(--border);
  transition: border-color var(--duration-fast) var(--ease-out);
  text-decoration: none;
  color: inherit;
}

.cat-entry:hover {
  border-color: var(--primary-light);
}

.cat-img {
  width: 60px; height: 60px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}

.cat-label { font-size: 15px; font-weight: 600; color: var(--text-primary); display: block; }
.cat-hint { font-size: 12px; color: var(--text-muted); display: block; margin-top: 2px; }

/* 供应/需求卡片 */
.supply-card, .demand-card { cursor: pointer; }

.card-tag { margin-bottom: 10px; }
.card-title { font-size: 15px; font-weight: 600; margin-bottom: 6px; color: var(--text-primary); line-height: 1.4; }
.card-variety { font-size: var(--text-sm); color: var(--text-secondary); margin-bottom: 14px; }
.card-bottom { display: flex; justify-content: space-between; align-items: center; margin-bottom: 14px; }
.card-price { font-size: 1.25rem; font-weight: 700; color: var(--primary-dark); }
.card-qty { font-size: var(--text-sm); color: var(--text-secondary); }
.card-footer { display: flex; justify-content: space-between; font-size: var(--text-xs); color: var(--text-muted); padding-top: var(--space-3); border-top: 1px solid var(--border); }

@media (max-width: 768px) {
  .category-row { flex-direction: column; }
  .card-grid { grid-template-columns: 1fr; }
}
</style>
