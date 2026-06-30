<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">权限管理</h2>
    </div>
    
    <el-card shadow="never">
      <el-alert
        title="权限说明"
        type="info"
        description="权限数据由系统预置，暂不支持动态修改。如需调整权限配置，请联系系统管理员。"
        :closable="false"
        show-icon
        style="margin-bottom: 20px;"
      />
      
      <!-- 权限表格 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        style="width: 100%"
        row-key="id"
        default-expand-all
        :tree-props="{ children: 'children' }"
      >
        <el-table-column prop="name" label="权限名称" min-width="180">
          <template #default="{ row }">
            <div class="permission-name">
              <el-icon v-if="row.icon" class="permission-icon">
                <component :is="row.icon" />
              </el-icon>
              <span>{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="code" label="权限编码" width="150" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)" size="small">
              {{ getTypeText(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路径" min-width="150" show-overflow-tooltip />
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { permissionApi } from '../../api'

const loading = ref(false)
const tableData = ref([])

// 加载权限树数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await permissionApi.getTree()
    tableData.value = res.data || []
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

// 获取类型标签样式
const getTypeTag = (type) => {
  const types = { 'menu': 'primary', 'button': 'success', 'api': 'warning' }
  return types[type] || 'info'
}

// 获取类型文本
const getTypeText = (type) => {
  const texts = { 'menu': '菜单', 'button': '按钮', 'api': '接口' }
  return texts[type] || type
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.permission-name {
  display: flex;
  align-items: center;
  gap: 8px;
}

.permission-icon {
  color: var(--primary-color);
}
</style>
