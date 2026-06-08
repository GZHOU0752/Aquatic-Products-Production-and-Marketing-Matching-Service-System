<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">用户管理</h1>
      <div>
        <el-button :icon="ArrowLeft" @click="$router.push('/admin')">返回后台</el-button>
      </div>
    </div>

    <el-card>
      <div class="search-bar">
        <el-select v-model="roleFilter" placeholder="按角色筛选" clearable style="width:150px" @change="fetchData">
          <el-option label="养殖户" value="FARMER" />
          <el-option label="采购商" value="BUYER" />
        </el-select>
      </div>

      <el-table :data="users" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.role === 'FARMER' ? 'primary' : 'success'" size="small">
              {{ row.role === 'FARMER' ? '养殖户' : '采购商' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '已冻结' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="160" />
        <el-table-column label="操作" min-width="200" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 1" type="warning" size="small" @click="handleFreeze(row)">
              冻结
            </el-button>
            <el-button v-else type="success" size="small" @click="handleUnfreeze(row)">
              解冻
            </el-button>
            <el-button type="info" size="small" @click="handleResetPwd(row)">
              重置密码
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination
          v-model:current-page="current"
          :page-size="size"
          :total="total"
          layout="prev, pager, next, total"
          @current-change="fetchData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getUserList, toggleUserStatus, resetUserPassword } from '@/api/admin'

const users = ref([])
const loading = ref(false)
const current = ref(1)
const size = ref(10)
const total = ref(0)
const roleFilter = ref('')

async function fetchData() {
  loading.value = true
  try {
    const res = await getUserList({
      current: current.value,
      size: size.value,
      role: roleFilter.value || undefined,
    })
    users.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) { /* handled */ } finally {
    loading.value = false
  }
}

async function handleFreeze(row) {
  try {
    await ElMessageBox.confirm(`确定冻结用户 "${row.nickname}"？冻结后将无法登录。`, '冻结确认', { type: 'warning' })
    await toggleUserStatus(row.id, 0)
    ElMessage.success('用户已冻结')
    row.status = 0
  } catch (e) { /* cancelled */ }
}

async function handleUnfreeze(row) {
  await toggleUserStatus(row.id, 1)
  ElMessage.success('用户已解冻')
  row.status = 1
}

async function handleResetPwd(row) {
  try {
    await ElMessageBox.confirm(`确定重置用户 "${row.nickname}" 的密码？密码将重置为 123456。`, '重置密码', { type: 'warning' })
    await resetUserPassword(row.id)
    ElMessage.success('密码已重置为123456')
  } catch (e) { /* cancelled */ }
}

onMounted(fetchData)
</script>

<style scoped>
.pagination-wrap { display: flex; justify-content: center; margin-top: 24px; }
</style>
