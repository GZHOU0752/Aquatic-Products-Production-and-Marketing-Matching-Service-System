import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value.role === 'ADMIN')
  const isFarmer = computed(() => userInfo.value.role === 'FARMER')
  const isBuyer = computed(() => userInfo.value.role === 'BUYER')
  const roleName = computed(() => {
    const map = { FARMER: '养殖户', BUYER: '采购商', ADMIN: '管理员' }
    return map[userInfo.value.role] || '用户'
  })

  function setLogin(data) {
    token.value = data.token
    userInfo.value = {
      userId: data.userId,
      username: data.username,
      nickname: data.nickname,
      avatar: data.avatar,
      role: data.role,
      phone: data.phone,
    }
    localStorage.setItem('token', data.token)
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }

  function logout() {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return { token, userInfo, isLoggedIn, isAdmin, isFarmer, isBuyer, roleName, setLogin, logout }
})
