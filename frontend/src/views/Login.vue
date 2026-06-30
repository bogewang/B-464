<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-banner">
        <div class="banner-content">
          <el-icon :size="64"><Folder /></el-icon>
          <h1>项目文件管理系统</h1>
          <p>高效管理项目资产，追溯文件来源</p>
        </div>
      </div>
      
      <div class="login-form-wrapper">
        <div class="login-form-container">
          <h2>用户登录</h2>
          <p class="subtitle">请输入您的账号信息</p>
          
          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            size="large"
            @keyup.enter="handleLogin"
          >
            <el-form-item prop="username">
              <el-input
                v-model="form.username"
                placeholder="请输入用户名"
                prefix-icon="User"
              />
            </el-form-item>
            
            <el-form-item prop="password">
              <el-input
                v-model="form.password"
                type="password"
                placeholder="请输入密码"
                prefix-icon="Lock"
                show-password
              />
            </el-form-item>
            
            <el-form-item>
              <el-button 
                type="primary" 
                class="login-btn"
                :loading="loading"
                @click="handleLogin"
              >
                登 录
              </el-button>
            </el-form-item>
          </el-form>
          
          <div class="login-footer">
            <span>还没有账号？</span>
            <router-link to="/register">立即注册</router-link>
          </div>
          
          <el-divider>测试账号</el-divider>
          <div class="test-accounts">
            <el-tag 
              v-for="account in testAccounts" 
              :key="account.username"
              class="test-tag"
              @click="fillAccount(account)"
            >
              {{ account.label }}
            </el-tag>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const testAccounts = [
  { label: '管理员', username: 'admin', password: '123456' },
  { label: '项目经理', username: 'zhangsan', password: '123456' },
  { label: '普通成员', username: 'lisi', password: '123456' }
]

const fillAccount = (account) => {
  form.username = account.username
  form.password = account.password
}

const handleLogin = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.login(form)
    ElMessage.success('登录成功')
    router.push('/')
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-container {
  min-height: 100vh;
  display: flex;
}

.login-banner {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.banner-content {
  text-align: center;
  padding: 40px;
}

.banner-content h1 {
  font-size: 2.5rem;
  font-weight: 700;
  margin: 20px 0 10px;
}

.banner-content p {
  font-size: 1.1rem;
  opacity: 0.9;
}

.login-form-wrapper {
  width: 480px;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: -10px 0 40px rgba(0, 0, 0, 0.1);
}

.login-form-container {
  width: 100%;
  max-width: 360px;
  padding: 40px;
}

.login-form-container h2 {
  font-size: 1.75rem;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.subtitle {
  color: var(--text-secondary);
  margin-bottom: 32px;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
}

.login-footer {
  text-align: center;
  margin-top: 24px;
  color: var(--text-secondary);
}

.login-footer a {
  color: var(--primary-color);
  font-weight: 500;
  margin-left: 8px;
}

.test-accounts {
  display: flex;
  justify-content: center;
  gap: 8px;
  flex-wrap: wrap;
}

.test-tag {
  cursor: pointer;
  transition: transform 0.2s;
}

.test-tag:hover {
  transform: scale(1.05);
}

@media (max-width: 768px) {
  .login-container {
    flex-direction: column;
  }
  
  .login-banner {
    padding: 40px 20px;
    flex: none;
  }
  
  .login-form-wrapper {
    width: 100%;
    flex: 1;
    border-radius: 24px 24px 0 0;
    margin-top: -24px;
  }
}
</style>
