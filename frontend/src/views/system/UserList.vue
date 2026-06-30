<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">用户管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        新增用户
      </el-button>
    </div>
    
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="queryParams.username"
        placeholder="用户名"
        clearable
        style="width: 150px"
        @keyup.enter="handleSearch"
      />
      <el-input
        v-model="queryParams.nickname"
        placeholder="昵称"
        clearable
        style="width: 150px"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="queryParams.status" placeholder="状态" clearable style="width: 120px">
        <el-option label="启用" :value="1" />
        <el-option label="禁用" :value="0" />
      </el-select>
      <el-button type="primary" @click="handleSearch">
        <el-icon><Search /></el-icon>
        搜索
      </el-button>
      <el-button @click="handleReset">
        <el-icon><Refresh /></el-icon>
        重置
      </el-button>
    </div>
    
    <!-- 数据表格 -->
    <el-card shadow="never">
      <el-table
        v-loading="loading"
        :data="tableData"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="code" label="编码" width="140" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="primary" link @click="handleAssignRoles(row)" :disabled="row.username === 'admin'">分配角色</el-button>
            <el-button 
              type="danger" 
              link 
              @click="handleDelete(row)"
              :disabled="row.username === 'admin'"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>
    
    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="80px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="密码" :prop="form.id ? '' : 'password'">
          <el-input 
            v-model="form.password" 
            type="password" 
            show-password
            :placeholder="form.id ? '不修改请留空' : '请输入密码（至少6位）'"
          />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱（选填）" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号（选填）" maxlength="11" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status" :disabled="form.username === 'admin'">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
          <span v-if="form.username === 'admin'" class="admin-tip">管理员状态不可更改</span>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 分配角色对话框 -->
    <el-dialog
      v-model="roleDialogVisible"
      title="分配角色"
      width="400px"
    >
      <div class="role-assign">
        <p class="assign-info">为用户 <strong>{{ currentUser.nickname || currentUser.username }}</strong> 分配角色：</p>
        <el-radio-group v-model="selectedRole" class="role-radio-group">
          <el-radio 
            v-for="role in allRoles" 
            :key="role.id" 
            :value="role.id"
            :label="role.name"
            class="role-radio-item"
          />
        </el-radio-group>
      </div>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="assigning" @click="handleSubmitRoles">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { userApi, roleApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitting = ref(false)
const assigning = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const roleDialogVisible = ref(false)
const currentUser = ref({})
const allRoles = ref([])
const selectedRole = ref(null)
const formRef = ref(null)

// 查询参数
const queryParams = reactive({
  username: '',
  nickname: '',
  status: null,
  pageNum: 1,
  pageSize: 10
})

// 表单数据
const form = reactive({
  id: null,
  username: '',
  nickname: '',
  password: '',
  email: '',
  phone: '',
  status: 1,
  remark: ''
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

// 密码验证（新增时必填，编辑时选填但填了要符合规则）
const validatePassword = (rule, value, callback) => {
  if (!form.id && !value) {
    callback(new Error('请输入密码'))
  } else if (value && value.length < 6) {
    callback(new Error('密码长度至少6位'))
  } else {
    callback()
  }
}

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  password: [{ validator: validatePassword, trigger: 'blur' }],
  email: [{ validator: validateEmail, trigger: 'blur' }],
  phone: [{ validator: validatePhone, trigger: 'blur' }]
}

// 计算属性
const dialogTitle = computed(() => form.id ? '编辑用户' : '新增用户')

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await userApi.list(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载角色列表
const loadRoles = async () => {
  try {
    const res = await roleApi.getAll()
    allRoles.value = res.data || []
  } catch (error) {
    console.error('加载角色列表失败:', error)
  }
}

// 搜索
const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

// 重置
const handleReset = () => {
  queryParams.username = ''
  queryParams.nickname = ''
  queryParams.status = null
  queryParams.pageNum = 1
  loadData()
}

// 新增
const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  resetForm()
  Object.assign(form, row)
  form.password = ''
  dialogVisible.value = true
}

// 删除
const handleDelete = (row) => {
  if (row.username === 'admin') {
    ElMessage.warning('不能删除管理员用户')
    return
  }
  
  ElMessageBox.confirm(`确定要删除用户"${row.nickname || row.username}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await userApi.delete(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除失败:', error)
    }
  }).catch(() => {})
}

// 分配角色
const handleAssignRoles = async (row) => {
  if (row.username === 'admin') {
    ElMessage.warning('不能修改管理员角色')
    return
  }
  currentUser.value = row
  try {
    const res = await userApi.getUserRoles(row.id)
    const roleIds = res.data || []
    // 取第一个角色作为选中值
    selectedRole.value = roleIds.length > 0 ? roleIds[0] : null
    roleDialogVisible.value = true
  } catch (error) {
    console.error('获取用户角色失败:', error)
  }
}

// 提交表单
const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    // 构建提交数据，空值传null
    const submitData = {
      username: form.username,
      nickname: form.nickname,
      email: form.email?.trim() || null,
      phone: form.phone?.trim() || null,
      status: form.status,
      remark: form.remark
    }
    
    // 只有填写了密码才传
    if (form.password) {
      submitData.password = form.password
    }
    
    if (form.id) {
      await userApi.update(form.id, submitData)
      ElMessage.success('更新成功')
    } else {
      await userApi.create(submitData)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitting.value = false
  }
}

// 提交角色分配
const handleSubmitRoles = async () => {
  if (!selectedRole.value) {
    ElMessage.warning('请选择一个角色')
    return
  }
  assigning.value = true
  try {
    await userApi.assignRoles(currentUser.value.id, [selectedRole.value])
    ElMessage.success('角色分配成功')
    roleDialogVisible.value = false
  } catch (error) {
    console.error('角色分配失败:', error)
  } finally {
    assigning.value = false
  }
}

// 重置表单
const resetForm = () => {
  form.id = null
  form.username = ''
  form.nickname = ''
  form.password = ''
  form.email = ''
  form.phone = ''
  form.status = 1
  form.remark = ''
}

onMounted(() => {
  loadData()
  loadRoles()
})
</script>

<style scoped>
.role-assign {
  padding: var(--spacing-sm);
}

.assign-info {
  margin-bottom: var(--spacing-md);
  color: var(--text-regular);
}

.role-radio-group {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

.role-radio-item {
  margin-right: 0 !important;
}

.admin-tip {
  margin-left: 12px;
  font-size: 12px;
  color: var(--color-warning);
}
</style>
