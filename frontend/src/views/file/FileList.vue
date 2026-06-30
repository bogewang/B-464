<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">文件管理</h2>
      <el-button type="primary" @click="handleUpload">
        <el-icon><Upload /></el-icon>
        上传文件
      </el-button>
    </div>
    
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-select v-model="queryParams.projectId" placeholder="选择项目" clearable style="width: 200px">
        <el-option
          v-for="project in projects"
          :key="project.id"
          :label="project.name"
          :value="project.id"
        />
      </el-select>
      <el-input
        v-model="queryParams.fileName"
        placeholder="文件名称"
        clearable
        style="width: 200px"
        @keyup.enter="handleSearch"
      />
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
        <el-table-column prop="code" label="文件编码" width="160" />
        <el-table-column prop="originalName" label="文件名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="projectName" label="所属项目" width="150" show-overflow-tooltip />
        <el-table-column prop="fileSize" label="大小" width="100">
          <template #default="{ row }">
            {{ formatFileSize(row.fileSize) }}
          </template>
        </el-table-column>
        <el-table-column prop="contentType" label="类型" width="120" show-overflow-tooltip />
        <el-table-column prop="uploader" label="上传者" width="100" />
        <el-table-column prop="uploadTime" label="上传时间" width="160" />
        <el-table-column prop="downloadCount" label="下载次数" width="100" align="center" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDownload(row)">下载</el-button>
            <el-button type="primary" link @click="handleTrace(row)">溯源</el-button>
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
    
    <!-- 上传对话框 -->
    <el-dialog
      v-model="uploadVisible"
      title="上传文件"
      width="500px"
      destroy-on-close
    >
      <el-form label-width="80px">
        <el-form-item label="所属项目">
          <el-select v-model="uploadForm.projectId" placeholder="选择项目（可选）" clearable style="width: 100%">
            <el-option
              v-for="project in projects"
              :key="project.id"
              :label="project.name"
              :value="project.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="文件描述">
          <el-input v-model="uploadForm.description" type="textarea" :rows="2" placeholder="请输入文件描述" />
        </el-form-item>
        <el-form-item label="选择文件">
          <el-upload
            ref="uploadRef"
            drag
            :auto-upload="false"
            :limit="1"
            :on-change="handleFileChange"
            :on-exceed="handleExceed"
          >
            <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
            <div class="el-upload__text">
              将文件拖到此处，或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                单个文件不超过100MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="uploadVisible = false">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="handleSubmitUpload">
          上传
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 溯源对话框 -->
    <el-dialog
      v-model="traceVisible"
      title="文件溯源信息"
      width="700px"
      class="trace-dialog"
    >
      <div class="trace-content">
        <!-- 文件基本信息 -->
        <div class="trace-section">
          <h4 class="section-title">
            <el-icon><Document /></el-icon>
            基本信息
          </h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">文件编码</span>
              <span class="info-value">{{ currentFile.code || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">原始文件名</span>
              <span class="info-value">{{ currentFile.originalName || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">文件大小</span>
              <span class="info-value">{{ formatFileSize(currentFile.fileSize) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">文件类型</span>
              <span class="info-value">{{ currentFile.contentType || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">扩展名</span>
              <span class="info-value">{{ currentFile.extension || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">下载次数</span>
              <span class="info-value">{{ currentFile.downloadCount || 0 }}</span>
            </div>
          </div>
        </div>
        
        <!-- 存储信息 -->
        <div class="trace-section">
          <h4 class="section-title">
            <el-icon><FolderOpened /></el-icon>
            存储信息
          </h4>
          <div class="info-grid">
            <div class="info-item full-width">
              <span class="info-label">存储类型</span>
              <el-tag :type="currentFile.storageType === 'local' ? 'success' : 'primary'" size="small">
                {{ currentFile.storageType === 'local' ? '本地存储' : '远程存储' }}
              </el-tag>
            </div>
            <div class="info-item full-width">
              <span class="info-label">存储文件名</span>
              <span class="info-value mono">{{ currentFile.storageName || '-' }}</span>
            </div>
            <div class="info-item full-width">
              <span class="info-label">存储路径</span>
              <span class="info-value mono">{{ currentFile.storagePath || '-' }}</span>
            </div>
            <div class="info-item full-width">
              <span class="info-label">文件MD5</span>
              <span class="info-value mono">{{ currentFile.md5 || '-' }}</span>
            </div>
          </div>
        </div>
        
        <!-- 上传信息 -->
        <div class="trace-section">
          <h4 class="section-title">
            <el-icon><User /></el-icon>
            上传信息
          </h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">所属项目</span>
              <span class="info-value">{{ currentFile.projectName || '未关联项目' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">上传者</span>
              <span class="info-value">{{ currentFile.uploader || '-' }}</span>
            </div>
            <div class="info-item full-width">
              <span class="info-label">上传时间</span>
              <span class="info-value">{{ currentFile.uploadTime || '-' }}</span>
            </div>
            <div class="info-item full-width">
              <span class="info-label">文件描述</span>
              <span class="info-value">{{ currentFile.description || '无' }}</span>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { fileApi, projectApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const uploading = ref(false)
const tableData = ref([])
const total = ref(0)
const projects = ref([])
const uploadVisible = ref(false)
const traceVisible = ref(false)
const currentFile = ref({})
const uploadRef = ref(null)
const selectedFile = ref(null)

// 查询参数
const queryParams = reactive({
  projectId: null,
  fileName: '',
  pageNum: 1,
  pageSize: 10
})

// 上传表单
const uploadForm = reactive({
  projectId: null,
  description: ''
})

// 格式化文件大小
const formatFileSize = (bytes) => {
  if (!bytes) return '-'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(2) + ' KB'
  if (bytes < 1024 * 1024 * 1024) return (bytes / 1024 / 1024).toFixed(2) + ' MB'
  return (bytes / 1024 / 1024 / 1024).toFixed(2) + ' GB'
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await fileApi.list(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载项目列表
const loadProjects = async () => {
  try {
    const res = await projectApi.getAll()
    projects.value = res.data || []
  } catch (error) {
    console.error('加载项目列表失败:', error)
  }
}

// 搜索
const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

// 重置
const handleReset = () => {
  queryParams.projectId = null
  queryParams.fileName = ''
  queryParams.pageNum = 1
  loadData()
}

// 打开上传对话框
const handleUpload = () => {
  uploadForm.projectId = null
  uploadForm.description = ''
  selectedFile.value = null
  uploadVisible.value = true
}

// 文件选择变化
const handleFileChange = (file) => {
  selectedFile.value = file.raw
}

// 文件数量超限
const handleExceed = () => {
  ElMessage.warning('只能上传一个文件')
}

// 提交上传
const handleSubmitUpload = async () => {
  if (!selectedFile.value) {
    ElMessage.warning('请选择要上传的文件')
    return
  }

  uploading.value = true
  try {
    const formData = new FormData()
    formData.append('file', selectedFile.value)
    
    await fileApi.upload(formData, uploadForm.projectId, uploadForm.description)
    ElMessage.success('上传成功')
    uploadVisible.value = false
    loadData()
  } catch (error) {
    console.error('上传失败:', error)
  } finally {
    uploading.value = false
  }
}

// 下载文件
const handleDownload = (row) => {
  const url = fileApi.download(row.id)
  window.open(url, '_blank')
}

// 查看溯源信息
const handleTrace = async (row) => {
  try {
    const res = await fileApi.getTrace(row.id)
    currentFile.value = res.data || row
    traceVisible.value = true
  } catch (error) {
    console.error('获取溯源信息失败:', error)
    // 如果获取失败，使用表格行数据
    currentFile.value = row
    traceVisible.value = true
  }
}

// 删除文件
const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除文件"${row.originalName}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await fileApi.delete(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除失败:', error)
    }
  }).catch(() => {})
}

onMounted(() => {
  loadData()
  loadProjects()
})
</script>

<style scoped>
/* 溯源对话框样式 */
.trace-content {
  padding: 0 10px;
}

.trace-section {
  margin-bottom: 24px;
}

.trace-section:last-child {
  margin-bottom: 0;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 16px;
  padding-bottom: 8px;
  border-bottom: 2px solid var(--primary-color);
}

.section-title .el-icon {
  color: var(--primary-color);
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px 24px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-item.full-width {
  grid-column: 1 / -1;
}

.info-label {
  font-size: 12px;
  color: var(--text-secondary);
  font-weight: 500;
}

.info-value {
  font-size: 14px;
  color: var(--text-primary);
  word-break: break-all;
}

.info-value.mono {
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 13px;
  background-color: var(--bg-page);
  padding: 6px 10px;
  border-radius: 4px;
  border: 1px solid var(--border-lighter);
}

@media (max-width: 768px) {
  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
