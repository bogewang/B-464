import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'

// 路由配置
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { title: '注册', public: true }
  },
  {
    path: '/',
    component: () => import('../views/layout/MainLayout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '仪表盘', icon: 'Odometer', permission: 'dashboard' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('../views/Profile.vue'),
        meta: { title: '个人中心', icon: 'User' }
      },
      {
        path: 'project',
        name: 'Project',
        component: () => import('../views/project/ProjectList.vue'),
        meta: { title: '项目管理', icon: 'Folder', permission: 'project' }
      },
      {
        path: 'file',
        name: 'File',
        component: () => import('../views/file/FileList.vue'),
        meta: { title: '文件管理', icon: 'Document', permission: 'file' }
      },
      {
        path: 'system',
        name: 'System',
        meta: { title: '系统管理', icon: 'Setting', permission: 'system' },
        children: [
          {
            path: '',
            redirect: to => {
              const userStore = useUserStore()
              if (userStore.hasPermission('user')) return '/system/user'
              if (userStore.hasPermission('role')) return '/system/role'
              if (userStore.hasPermission('permission')) return '/system/permission'
              return '/dashboard'
            }
          },
          {
            path: 'user',
            name: 'User',
            component: () => import('../views/system/UserList.vue'),
            meta: { title: '用户管理', icon: 'User', permission: 'user' }
          },
          {
            path: 'role',
            name: 'Role',
            component: () => import('../views/system/RoleList.vue'),
            meta: { title: '角色管理', icon: 'UserFilled', permission: 'role' }
          },
          {
            path: 'permission',
            name: 'Permission',
            component: () => import('../views/system/PermissionList.vue'),
            meta: { title: '权限管理', icon: 'Lock', permission: 'permission' }
          }
        ]
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('../views/NotFound.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 查找第一个有权限的路由
const findFirstAccessibleRoute = (userStore, routes, parentPath = '') => {
  for (const route of routes) {
    const fullPath = parentPath + '/' + route.path
    const normalizedPath = fullPath.replace(/\/+/g, '/')
    
    if (route.meta?.permission && !userStore.hasPermission(route.meta.permission)) {
      continue
    }
    
    if (route.children && route.children.length > 0) {
      const childPath = findFirstAccessibleRoute(userStore, route.children, normalizedPath)
      if (childPath) return childPath
    }
    
    if (route.component && !route.meta?.public) {
      return normalizedPath
    }
  }
  return null
}

// 路由守卫
router.beforeEach(async (to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 项目文件管理系统` : '项目文件管理系统'
  
  const userStore = useUserStore()
  
  // 公开页面直接放行
  if (to.meta.public) {
    // 如果已登录且访问登录页，跳转到首页
    if (userStore.isLoggedIn && to.path === '/login') {
      next('/')
      return
    }
    next()
    return
  }
  
  // 需要认证的页面
  if (!userStore.isLoggedIn) {
    next('/login')
    return
  }
  
  // 确保用户信息已加载
  if (userStore.token && !userStore.user) {
    try {
      await userStore.fetchUserInfo()
    } catch (error) {
      userStore.logout()
      next('/login')
      return
    }
  }
  
  // 检查路由权限
  if (to.meta?.permission && !userStore.hasPermission(to.meta.permission)) {
    ElMessage.error('您没有访问该页面的权限')
    const redirectPath = findFirstAccessibleRoute(userStore, routes) || '/dashboard'
    next(redirectPath)
    return
  }
  
  next()
})

export default router
