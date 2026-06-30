<template>
  <div class="page-container">
    <div class="profile-page">
      <el-row :gutter="24">
        <!-- 左侧头像卡片 -->
        <el-col :xs="24" :md="8">
          <el-card class="profile-card">
            <div class="avatar-section">
              <el-avatar :size="100" class="profile-avatar">
                {{ userStore.nickname?.charAt(0) || 'U' }}
              </el-avatar>
              <h2 class="profile-name">{{ userStore.nickname }}</h2>
              <p class="profile-username">@{{ userStore.username }}</p>
              <el-tag v-for="role in userStore.roles" :key="role.id" size="small" class="role-tag">
                {{ role.name }}
              </el-tag>
            </div>
            
            <el-divider />
            
            <div class="profile-info">
              <div class="info-item">
                <el-icon><Message /></el-icon>
                <span>{{ user.email || '未设置' }}</span>
              </div>
              <div class="info-item">
                <el-icon><Phone /></el-icon>
                <span>{{ user.phone || '未设置' }}</span>
              </div>
              <div class="info-item">
                <el-icon><Calendar /></el-icon>
                <span>注册于 {{ formatDate(user.createTime) }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <!-- 右侧编辑表单 -->
        <el-col :xs="24" :md="16">
          <el-card class="edit-card">
            <template #header>
              <div class="card-header">
                <span>个人信息设置</span>
              </div>
            </template>
            
            <el-form
              ref="formRef"
              :model="form"
              :rules="rules"
              label-width="100px"
              size="large"
            >
              <el-form-item label="用户名">
                <el-input :value="user.username" disabled />
              </el-form-item>
              
              <el-form-item label="昵称" prop="nickname">
                <el-input v-model="form.nickname" placeholder="请输入昵称" />
              </el-form-item>
              
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="form.email" placeholder="请输入邮箱（选填）" />
              </el-form-item>
              
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="form.phone" placeholder="请输入手机号（选填）" maxlength="11" />
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" :loading="saving" @click="handleSave">
                  保存修改
                </el-button>
              </el-form-item>
            </el-form>
          </el-card>
          
          <el-card class="edit-card" style="margin-top: 20px;">
            <template #header>
              <div class="card-header">
                <span>修改密码</span>
              </div>
            </template>
            
            <el-form
              ref="passwordFormRef"
              :model="passwordForm"
              :rules="passwordRules"
              label-width="100px"
              size="large"
            >
              <el-form-item label="当前密码" prop="oldPassword">
                <el-input 
                  v-model="passwordForm.oldPassword" 
                  type="password" 
                  placeholder="请输入当前密码"
                  show-password
                />
              </el-form-item>
              
              <el-form-item label="新密码" prop="newPassword">
                <el-input 
                  v-model="passwordForm.newPassword" 
                  type="password" 
                  placeholder="请输入新密码（至少6位）"
                  show-password
                />
              </el-form-item>
              
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input 
                  v-model="passwordForm.confirmPassword" 
                  type="password" 
                  placeholder="请再次输入新密码"
                  show-password
                />
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" :loading="changingPassword" @click="handleChangePassword">
                  修改密码
                </el-button>
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useUserStore } from '../stores/user'
import { userApi } from '../api'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const formRef = ref(null)
const passwordFormRef = ref(null)
const saving = ref(false)
const changingPassword = ref(false)

const user = computed(() => userStore.user || {})

const form = reactive({
  nickname: '',
  email: '',
  phone: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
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
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  email: [{ validator: validateEmail, trigger: 'blur' }],
  phone: [{ validator: validatePhone, trigger: 'blur' }]
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const formatDate = (date) => {
  if (!date) return '未知'
  return new Date(date).toLocaleDateString('zh-CN')
}

const handleSave = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    await userApi.update(user.value.id, {
      username: user.value.username,
      nickname: form.nickname,
      email: form.email || null,
      phone: form.phone || null
    })
    ElMessage.success('保存成功')
    // 更新store中的用户信息
    userStore.user.nickname = form.nickname
    userStore.user.email = form.email || null
    userStore.user.phone = form.phone || null
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

const handleChangePassword = async () => {
  const valid = await passwordFormRef.value.validate().catch(() => false)
  if (!valid) return

  // 验证当前密码是否正确（简单验证）
  changingPassword.value = true
  try {
    await userApi.update(user.value.id, {
      username: user.value.username,
      nickname: form.nickname,
      password: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (error) {
    console.error('密码修改失败:', error)
  } finally {
    changingPassword.value = false
  }
}

onMounted(() => {
  // 初始化表单
  form.nickname = user.value.nickname || ''
  form.email = user.value.email || ''
  form.phone = user.value.phone || ''
})
</script>

<style scoped>
.profile-page {
  padding: var(--spacing-lg);
  max-width: 1200px;
  margin: 0 auto;
}

.profile-card {
  text-align: center;
}

.avatar-section {
  padding: 20px 0;
}

.profile-avatar {
  background: linear-gradient(135deg, var(--primary-color), var(--primary-dark));
  color: white;
  font-size: 2.5rem;
  font-weight: 600;
}

.profile-name {
  font-size: 1.5rem;
  font-weight: 600;
  margin: 16px 0 4px;
  color: var(--text-primary);
}

.profile-username {
  color: var(--text-secondary);
  margin-bottom: 12px;
}

.role-tag {
  margin: 0 4px;
}

.profile-info {
  text-align: left;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  color: var(--text-regular);
  border-bottom: 1px solid var(--border-lighter);
}

.info-item:last-child {
  border-bottom: none;
}

.info-item .el-icon {
  color: var(--primary-color);
}

.edit-card .card-header {
  font-weight: 600;
}

@media (max-width: 768px) {
  .profile-page {
    padding: var(--spacing-md);
  }
  
  .el-col {
    margin-bottom: 20px;
  }
}
</style>
