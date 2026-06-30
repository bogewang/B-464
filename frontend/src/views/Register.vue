<template>
  <div class="register-page">
    <div class="register-container">
      <div class="register-banner">
        <div class="banner-content">
          <el-icon :size="64"><Folder /></el-icon>
          <h1>项目文件管理系统</h1>
          <p>高效管理项目资产，追溯文件来源</p>
        </div>
      </div>
      
      <div class="register-form-wrapper">
        <div class="register-form-container">
          <h2>用户注册</h2>
          <p class="subtitle">创建您的账号</p>
          
          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            size="large"
            label-position="top"
          >
            <el-form-item label="用户名" prop="username">
              <el-input
                v-model="form.username"
                placeholder="请输入用户名（3-50个字符）"
              />
            </el-form-item>
            
            <el-form-item label="昵称" prop="nickname">
              <el-input
                v-model="form.nickname"
                placeholder="请输入昵称"
              />
            </el-form-item>
            
            <el-form-item label="密码" prop="password">
              <el-input
                v-model="form.password"
                type="password"
                placeholder="请输入密码（至少6位）"
                show-password
              />
            </el-form-item>
            
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input
                v-model="form.confirmPassword"
                type="password"
                placeholder="请再次输入密码"
                show-password
              />
            </el-form-item>
            
            <el-form-item label="邮箱（选填）" prop="email">
              <el-input
                v-model="form.email"
                placeholder="请输入邮箱"
              />
            </el-form-item>
            
            <el-form-item label="手机号（选填）" prop="phone">
              <el-input
                v-model="form.phone"
                placeholder="请输入手机号"
                maxlength="11"
              />
            </el-form-item>
            
            <el-form-item>
              <el-button 
                type="primary" 
                class="register-btn"
                :loading="loading"
                @click="handleRegister"
              >
                注 册
              </el-button>
            </el-form-item>
          </el-form>
          
          <div class="register-footer">
            <span>已有账号？</span>
            <router-link to="/login">立即登录</router-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { userApi } from '../api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  nickname: '',
  password: '',
  confirmPassword: '',
  email: '',
  phone: ''
})

// 邮箱验证
const validateEmail = (rule, value, callback) => {
  if (value && value.trim()) {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
    if (!emailRegex.test(value)) {
      callback(new Error('邮箱格式不正确'))
    } else {
      callback()
    }
  } else {
    callback()
  }
}

// 手机号验证
const validatePhone = (rule, value, callback) => {
  if (value && value.trim()) {
    const phoneRegex = /^1[3-9]\d{9}$/
    if (!phoneRegex.test(value)) {
      callback(new Error('手机号格式不正确'))
    } else {
      callback()
    }
  } else {
    callback()
  }
}

// 确认密码验证
const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 50, message: '用户名长度在3-50个字符之间', trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 100, message: '密码长度至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  email: [
    { validator: validateEmail, trigger: 'blur' }
  ],
  phone: [
    { validator: validatePhone, trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const data = {
      username: form.username,
      nickname: form.nickname,
      password: form.password,
      email: form.email || null,
      phone: form.phone || null,
      status: 1
    }
    await userApi.create(data)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    console.error('注册失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.register-container {
  min-height: 100vh;
  display: flex;
}

.register-banner {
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

.register-form-wrapper {
  width: 520px;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: -10px 0 40px rgba(0, 0, 0, 0.1);
  overflow-y: auto;
}

.register-form-container {
  width: 100%;
  max-width: 400px;
  padding: 40px;
}

.register-form-container h2 {
  font-size: 1.75rem;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.subtitle {
  color: var(--text-secondary);
  margin-bottom: 24px;
}

.register-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
}

.register-footer {
  text-align: center;
  margin-top: 24px;
  color: var(--text-secondary);
}

.register-footer a {
  color: var(--primary-color);
  font-weight: 500;
  margin-left: 8px;
}

@media (max-width: 768px) {
  .register-container {
    flex-direction: column;
  }
  
  .register-banner {
    padding: 40px 20px;
    flex: none;
  }
  
  .register-form-wrapper {
    width: 100%;
    flex: 1;
    border-radius: 24px 24px 0 0;
    margin-top: -24px;
  }
}
</style>
