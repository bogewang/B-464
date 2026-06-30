import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '../api'

const PERMISSION_CHILDREN = {
  system: ['user', 'role', 'permission']
}

const PERMISSION_PARENTS = {
  user: 'system',
  role: 'system',
  permission: 'system'
}

export const useUserStore = defineStore('user', () => {
  const user = ref(null)
  const roles = ref([])
  const permissions = ref([])
  const token = ref(localStorage.getItem('token') || '')
  const savedUsername = ref(localStorage.getItem('username') || '')

  const isLoggedIn = computed(() => !!token.value && !!user.value)
  const isAdmin = computed(() => roles.value.some(r => r.code === 'admin'))
  const username = computed(() => user.value?.username || savedUsername.value || '')
  const nickname = computed(() => user.value?.nickname || user.value?.username || '用户')

  const permissionCodes = computed(() => permissions.value.map(p => p.code))

  const hasPermission = (code) => {
    if (isAdmin.value) return true
    const codes = permissionCodes.value
    if (codes.includes(code)) return true
    const parent = PERMISSION_PARENTS[code]
    if (parent && codes.includes(parent)) return true
    const children = PERMISSION_CHILDREN[code]
    if (children && children.some(c => codes.includes(c))) return true
    return false
  }

  const hasExactPermission = (code) => {
    if (isAdmin.value) return true
    return permissionCodes.value.includes(code)
  }

  const fetchUserInfo = async () => {
    try {
      const res = await authApi.getUserInfo(savedUsername.value)
      if (res.data) {
        user.value = res.data.user
        roles.value = res.data.roles || []
        permissions.value = res.data.permissions || []
      }
    } catch (error) {
      console.error('获取用户信息失败:', error)
      throw error
    }
  }

  const login = async (loginForm) => {
    const res = await authApi.login(loginForm)
    if (res.data) {
      user.value = res.data.user
      roles.value = res.data.roles || []
      permissions.value = res.data.permissions || []
      token.value = res.data.token
      savedUsername.value = res.data.user.username
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('username', res.data.user.username)
    }
    return res
  }

  const logout = () => {
    user.value = null
    roles.value = []
    permissions.value = []
    token.value = ''
    savedUsername.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('username')
  }

  const init = async () => {
    if (token.value && !user.value) {
      try {
        await fetchUserInfo()
      } catch (error) {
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
    hasExactPermission,
    fetchUserInfo,
    login,
    logout,
    init
  }
})
