<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">项目管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        新建项目
      </el-button>
    </div>
    
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="queryParams.name"
        placeholder="项目名称"
        clearable
        style="width: 200px"
        @keyup.enter="handleSearch"
      />
      <el-input
        v-model="queryParams.company"
        placeholder="所属公司"
        clearable
        style="width: 200px"
        @keyup.enter="handleSearch"
      />
      <el-input
        v-model="queryParams.manager"
        placeholder="负责人"
        clearable
        style="width: 150px"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="queryParams.type" placeholder="项目类型" clearable style="width: 150px">
        <el-option label="研发" value="research" />
        <el-option label="建设" value="construction" />
        <el-option label="咨询" value="consulting" />
        <el-option label="其他" value="other" />
      </el-select>
      <el-select v-model="queryParams.status" placeholder="项目状态" clearable style="width: 120px">
        <el-option label="草稿" :value="0" />
        <el-option label="进行中" :value="1" />
        <el-option label="已完成" :value="2" />
        <el-option label="已归档" :value="3" />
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
        <el-table-column prop="code" label="项目编码" width="160" />
        <el-table-column prop="name" label="项目名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="company" label="所属公司" min-width="150" show-overflow-tooltip />
        <el-table-column prop="manager" label="负责人" width="100" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            {{ getTypeName(row.type) }}
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="80" align="center">
          <template #default="{ row }">
            <span class="priority-tag" :class="getPriorityClass(row.priority)">
              {{ getPriorityText(row.priority) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="开始日期" width="110" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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
      width="700px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="项目名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入项目名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属公司" prop="company">
              <el-input v-model="form.company" placeholder="请输入所属公司" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="负责人" prop="manager">
              <el-input v-model="form.manager" placeholder="请输入负责人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="项目类型" prop="type">
              <el-select v-model="form.type" placeholder="请选择项目类型" style="width: 100%">
                <el-option label="研发" value="research" />
                <el-option label="建设" value="construction" />
                <el-option label="咨询" value="consulting" />
                <el-option label="其他" value="other" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始日期" prop="startDate">
              <el-date-picker
                v-model="form.startDate"
                type="date"
                placeholder="选择开始日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束日期" prop="endDate">
              <el-date-picker
                v-model="form.endDate"
                type="date"
                placeholder="选择结束日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="项目预算">
              <el-input-number
                v-model="form.budget"
                :min="0"
                :precision="2"
                placeholder="请输入预算"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="优先级">
              <el-select v-model="form.priority" placeholder="请选择优先级" style="width: 100%">
                <el-option label="低" :value="1" />
                <el-option label="中" :value="2" />
                <el-option label="高" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="项目地点">
              <el-input v-model="form.location" placeholder="请输入项目地点" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="项目状态">
              <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="草稿" :value="0" />
                <el-option label="进行中" :value="1" />
                <el-option label="已完成" :value="2" />
                <el-option label="已归档" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系邮箱">
              <el-input v-model="form.contactEmail" placeholder="请输入联系邮箱" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="项目描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入项目描述"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="项目详情"
      width="700px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="项目编码">{{ currentProject.code }}</el-descriptions-item>
        <el-descriptions-item label="项目名称">{{ currentProject.name }}</el-descriptions-item>
        <el-descriptions-item label="所属公司">{{ currentProject.company }}</el-descriptions-item>
        <el-descriptions-item label="负责人">{{ currentProject.manager }}</el-descriptions-item>
        <el-descriptions-item label="项目类型">{{ getTypeName(currentProject.type) }}</el-descriptions-item>
        <el-descriptions-item label="优先级">
          <span class="priority-tag" :class="getPriorityClass(currentProject.priority)">
            {{ getPriorityText(currentProject.priority) }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="项目状态">
          <el-tag :type="getStatusType(currentProject.status)">
            {{ getStatusText(currentProject.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="项目预算">{{ currentProject.budget ? `¥${currentProject.budget.toLocaleString()}` : '-' }}</el-descriptions-item>
        <el-descriptions-item label="开始日期">{{ currentProject.startDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="结束日期">{{ currentProject.endDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="项目地点">{{ currentProject.location || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentProject.contactPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系邮箱" :span="2">{{ currentProject.contactEmail || '-' }}</el-descriptions-item>
        <el-descriptions-item label="项目描述" :span="2">{{ currentProject.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建人">{{ currentProject.creator || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentProject.createTime || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { projectApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const currentProject = ref({})
const formRef = ref(null)

// 查询参数
const queryParams = reactive({
  name: '',
  company: '',
  manager: '',
  type: '',
  status: null,
  pageNum: 1,
  pageSize: 10
})

// 表单数据
const form = reactive({
  id: null,
  name: '',
  company: '',
  manager: '',
  type: '',
  description: '',
  startDate: '',
  endDate: '',
  budget: null,
  location: '',
  contactPhone: '',
  contactEmail: '',
  priority: 2,
  status: 0,
  remark: ''
})

// 表单验证规则
const rules = {
  name: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  company: [{ required: true, message: '请输入所属公司', trigger: 'blur' }],
  manager: [{ required: true, message: '请输入负责人', trigger: 'blur' }],
  type: [{ required: true, message: '请选择项目类型', trigger: 'change' }]
}

// 计算属性
const dialogTitle = computed(() => form.id ? '编辑项目' : '新建项目')

// 方法
const getTypeName = (type) => {
  const map = { research: '研发', construction: '建设', consulting: '咨询', other: '其他' }
  return map[type] || type
}

const getStatusType = (status) => {
  const types = { 0: 'info', 1: 'success', 2: 'primary', 3: 'warning' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 0: '草稿', 1: '进行中', 2: '已完成', 3: '已归档' }
  return texts[status] || '未知'
}

const getPriorityClass = (priority) => {
  const classes = { 1: 'low', 2: 'medium', 3: 'high' }
  return classes[priority] || 'medium'
}

const getPriorityText = (priority) => {
  const texts = { 1: '低', 2: '中', 3: '高' }
  return texts[priority] || '中'
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await projectApi.list(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

// 重置
const handleReset = () => {
  queryParams.name = ''
  queryParams.company = ''
  queryParams.manager = ''
  queryParams.type = ''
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
  dialogVisible.value = true
}

// 详情
const handleDetail = (row) => {
  currentProject.value = row
  detailVisible.value = true
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除项目"${row.name}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await projectApi.delete(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除失败:', error)
    }
  }).catch(() => {})
}

// 提交表单
const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (form.id) {
      await projectApi.update(form.id, form)
      ElMessage.success('更新成功')
    } else {
      await projectApi.create(form)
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

// 重置表单
const resetForm = () => {
  form.id = null
  form.name = ''
  form.company = ''
  form.manager = ''
  form.type = ''
  form.description = ''
  form.startDate = ''
  form.endDate = ''
  form.budget = null
  form.location = ''
  form.contactPhone = ''
  form.contactEmail = ''
  form.priority = 2
  form.status = 0
  form.remark = ''
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.priority-tag {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.priority-tag.low {
  background-color: #e9ecef;
  color: #6c757d;
}

.priority-tag.medium {
  background-color: #fef3c7;
  color: #d97706;
}

.priority-tag.high {
  background-color: #fee2e2;
  color: #dc2626;
}
</style>
