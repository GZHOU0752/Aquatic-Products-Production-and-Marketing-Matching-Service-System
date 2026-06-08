<template>
  <el-container class="main-layout">
    <!-- 顶部导航 -->
    <el-header class="main-header" height="64px">
      <div class="header-content">
        <!-- Logo -->
        <router-link to="/home" class="logo">
          <el-icon :size="28" color="#1e90ff"><DishDot /></el-icon>
          <span class="logo-text">粤西水产产销对接</span>
        </router-link>

        <!-- 导航菜单 -->
        <el-menu
          mode="horizontal"
          :default-active="activeMenu"
          :ellipsis="false"
          class="nav-menu"
          router
        >
          <el-menu-item index="/home">首页</el-menu-item>
          <el-menu-item index="/supply">
            <el-icon><Sell /></el-icon>
            <span>供应大厅</span>
          </el-menu-item>
          <el-menu-item index="/demand">
            <el-icon><ShoppingCart /></el-icon>
            <span>需求大厅</span>
          </el-menu-item>
          <el-menu-item index="/price">
            <el-icon><TrendCharts /></el-icon>
            <span>价格行情</span>
          </el-menu-item>
          <el-menu-item v-if="userStore.isLoggedIn && !userStore.isAdmin" index="/match">
            <el-icon><Connection /></el-icon>
            <span>智能匹配</span>
          </el-menu-item>
        </el-menu>

        <!-- 右侧用户区 -->
        <div class="header-actions">
          <template v-if="userStore.isLoggedIn">
            <router-link v-if="!userStore.isAdmin" to="/order">
              <el-badge :value="pendingCount" :max="99" :hidden="pendingCount === 0">
                <el-button circle :icon="Document" />
              </el-badge>
            </router-link>
            <el-dropdown trigger="click">
              <span class="user-dropdown">
                <el-avatar :size="36" :src="userStore.userInfo.avatar"><el-icon><UserFilled /></el-icon></el-avatar>
                <span class="user-name">{{ userStore.userInfo.nickname }}</span>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item>
                    <span class="role-badge">{{ userStore.roleName }}</span>
                  </el-dropdown-item>
                  <el-dropdown-item divided>
                    <router-link to="/user/profile">个人中心</router-link>
                  </el-dropdown-item>
                  <el-dropdown-item v-if="!userStore.isAdmin">
                    <router-link to="/order">我的订单</router-link>
                  </el-dropdown-item>
                  <el-dropdown-item v-if="userStore.isFarmer">
                    <router-link to="/supply/publish">发布供应</router-link>
                  </el-dropdown-item>
                  <el-dropdown-item v-if="userStore.isBuyer">
                    <router-link to="/demand/publish">发布需求</router-link>
                  </el-dropdown-item>
                  <el-dropdown-item v-if="userStore.isAdmin" divided>
                    <router-link to="/admin">管理后台</router-link>
                  </el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">
                    <span class="logout-text">退出登录</span>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" size="default" @click="$router.push('/login')">
              登录
            </el-button>
            <el-button size="default" @click="$router.push('/register')">
              注册
            </el-button>
          </template>
        </div>
      </div>
    </el-header>

    <!-- 主体内容 -->
    <el-main class="main-content">
      <router-view v-slot="{ Component }">
        <keep-alive :include="['MatchCenter']">
          <component :is="Component" />
        </keep-alive>
      </router-view>
    </el-main>

    <!-- 底部 -->
    <el-footer class="main-footer" height="auto">
      <div class="footer-content">
        <div class="footer-info">
          <p>粤西水产产销对接服务系统</p>
          <p>连接养殖户与采购商，助力粤西水产行业发展</p>
        </div>
        <div class="footer-links">
          <span>数据来源：惠农网 (cnhnb.com)</span>
          <span>© 2024 粤西水产产销对接平台</span>
        </div>
      </div>
    </el-footer>
  </el-container>
</template>

<script setup>
import { computed, ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { DishDot, Sell, ShoppingCart, TrendCharts, Connection, Document, UserFilled, ArrowDown } from '@element-plus/icons-vue'
import { logout as logoutApi } from '@/api/auth'
import { getOrderStats } from '@/api/order'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const pendingCount = ref(0)

async function refreshOrderBadge() {
  if (!userStore.isLoggedIn || userStore.isAdmin) return
  try {
    const res = await getOrderStats()
    pendingCount.value = res.data?.pendingOrders || 0
  } catch (e) { /* ignore */ }
}

// 路由变化时刷新角标
watch(() => route.path, () => refreshOrderBadge())
onMounted(() => refreshOrderBadge())

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/supply')) return '/supply'
  if (path.startsWith('/demand')) return '/demand'
  if (path.startsWith('/price')) return '/price'
  if (path.startsWith('/match')) return '/match'
  return path
})

async function handleLogout() {
  try {
    await logoutApi()
  } catch (e) {
    // ignore
  }
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/home')
}
</script>

<style scoped>
.main-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--bg-page);
}

.main-header {
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--border);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  height: 64px;
  gap: 24px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.logo-text {
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
  white-space: nowrap;
}

.nav-menu {
  flex: 1;
  border-bottom: none !important;
}

.nav-menu .el-menu-item {
  border-bottom: 2px solid transparent;
  font-size: 15px;
  height: 64px;
  line-height: 64px;
}

.nav-menu .el-menu-item.is-active {
  border-bottom-color: var(--primary);
  color: var(--primary);
  font-weight: 600;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: background 0.2s;
}

.user-dropdown:hover {
  background: var(--primary-bg);
}

.user-name {
  font-size: 14px;
  color: var(--text-primary);
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.role-badge {
  font-size: 12px;
  padding: 2px 10px;
  border-radius: 10px;
  background: var(--primary-bg);
  color: var(--primary-dark);
  font-weight: 500;
}

.logout-text {
  color: var(--text-secondary);
}

.main-content {
  flex: 1;
  padding: 0;
}

.main-footer {
  background: #1e293b;
  color: #94a3b8;
  margin-top: 60px;
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 32px 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}

.footer-info p:first-child {
  font-size: 16px;
  font-weight: 600;
  color: #cbd5e1;
}

.footer-links {
  display: flex;
  gap: 24px;
  font-size: 13px;
}

@media (max-width: 768px) {
  .header-content { gap: 8px; }
  .logo-text { display: none; }
  .nav-menu .el-menu-item { padding: 0 12px; font-size: 13px; }
  .nav-menu .el-menu-item span { display: none; }
  .header-actions { gap: 6px; }
  .user-name { display: none; }
  .footer-content { flex-direction: column; text-align: center; }
}
</style>
