import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '../api'

export const useUserStore = defineStore('user', () => {
  // 状态
  const user = ref(null)
  const roles = ref([])
  const permissions = ref([])
  const token = ref(localStorage.getItem('token') || '')

  // 计算属性
  const isLoggedIn = computed(() => !!token.value && !!user.value)
  const isAdmin = computed(() => roles.value.some(r => r.code === 'admin'))
  const username = computed(() => user.value?.username || '')
  const nickname = computed(() => user.value?.nickname || user.value?.username || '用户')

  // 获取权限码列表
  const permissionCodes = computed(() => permissions.value.map(p => p.code))

  // 检查是否有某个权限
  const hasPermission = (code) => {
    if (isAdmin.value) return true
    return permissionCodes.value.includes(code)
  }

  // 获取用户信息
  const fetchUserInfo = async () => {
    try {
      const res = await authApi.getUserInfo()
      if (res.data) {
        user.value = res.data.user
        roles.value = res.data.roles || []
        permissions.value = res.data.permissions || []
      }
    } catch (error) {
      console.error('获取用户信息失败:', error)
    }
  }

  // 登录
  const login = async (loginForm) => {
    const res = await authApi.login(loginForm)
    if (res.data) {
      user.value = res.data.user
      roles.value = res.data.roles || []
      permissions.value = res.data.permissions || []
      token.value = res.data.token
      localStorage.setItem('token', res.data.token)
    }
    return res
  }

  // 登出
  const logout = () => {
    user.value = null
    roles.value = []
    permissions.value = []
    token.value = ''
    localStorage.removeItem('token')
  }

  // 初始化（从localStorage恢复）
  const init = async () => {
    if (token.value && !user.value) {
      try {
        await fetchUserInfo()
      } catch (error) {
        // token无效，清除
        logout()
      }
    }
  }

  return {
    user,
    roles,
    permissions,
    token,
    isLoggedIn,
    isAdmin,
    username,
    nickname,
    permissionCodes,
    hasPermission,
    fetchUserInfo,
    login,
    logout,
    init
  }
})
