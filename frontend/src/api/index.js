import axios from 'axios'
import { ElMessage } from 'element-plus'

// 创建axios实例
const request = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
request.interceptors.request.use(
  (config) => {
    // 可以在这里添加token等
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  (response) => {
    const res = response.data
    // 如果返回的code不是200，说明接口有错误
    if (res.code !== undefined && res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || 'Error'))
    }
    return res
  },
  (error) => {
    console.error('响应错误:', error)
    let message = '网络错误，请稍后重试'
    if (error.response) {
      switch (error.response.status) {
        case 400:
          message = error.response.data?.message || '请求参数错误'
          break
        case 401:
          message = '未授权，请重新登录'
          break
        case 403:
          message = '拒绝访问'
          break
        case 404:
          message = '请求地址不存在'
          break
        case 500:
          message = '服务器内部错误'
          break
        default:
          message = error.response.data?.message || '请求失败'
      }
    }
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

// =====================================================
// API 模块
// =====================================================

// 认证相关
export const authApi = {
  login: (data) => request.post('/auth/login', data),
  getUserInfo: (username) => request.get('/auth/info', { params: { username } })
}

// 仪表盘
export const dashboardApi = {
  getStats: () => request.get('/dashboard/stats')
}

// 项目管理
export const projectApi = {
  list: (params) => request.get('/projects', { params }),
  getById: (id) => request.get(`/projects/${id}`),
  create: (data) => request.post('/projects', data),
  update: (id, data) => request.put(`/projects/${id}`, data),
  delete: (id) => request.delete(`/projects/${id}`),
  getAll: () => request.get('/projects/all')
}

// 文件管理
export const fileApi = {
  list: (params) => request.get('/files', { params }),
  upload: (formData, projectId, description) => {
    const params = new URLSearchParams()
    if (projectId) params.append('projectId', projectId)
    if (description) params.append('description', description)
    return request.post(`/files/upload?${params.toString()}`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  download: (id) => `/api/files/download/${id}`,
  getTrace: (id) => request.get(`/files/${id}/trace`),
  delete: (id) => request.delete(`/files/${id}`)
}

// 用户管理
export const userApi = {
  list: (params) => request.get('/users', { params }),
  getById: (id) => request.get(`/users/${id}`),
  create: (data) => request.post('/users', data),
  update: (id, data) => request.put(`/users/${id}`, data),
  delete: (id) => request.delete(`/users/${id}`),
  assignRoles: (id, roleIds) => request.put(`/users/${id}/roles`, roleIds),
  getUserRoles: (id) => request.get(`/users/${id}/roles`)
}

// 角色管理
export const roleApi = {
  list: (params) => request.get('/roles', { params }),
  getById: (id) => request.get(`/roles/${id}`),
  create: (data) => request.post('/roles', data),
  update: (id, data) => request.put(`/roles/${id}`, data),
  delete: (id) => request.delete(`/roles/${id}`),
  getAll: () => request.get('/roles/all'),
  assignPermissions: (id, permissionIds) => request.put(`/roles/${id}/permissions`, permissionIds),
  getRolePermissions: (id) => request.get(`/roles/${id}/permissions`)
}

// 权限管理
export const permissionApi = {
  list: () => request.get('/permissions'),
  getTree: () => request.get('/permissions/tree'),
  create: (data) => request.post('/permissions', data),
  update: (id, data) => request.put(`/permissions/${id}`, data),
  delete: (id) => request.delete(`/permissions/${id}`)
}

export default request
