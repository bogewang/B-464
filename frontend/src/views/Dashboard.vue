<template>
  <div class="page-container">
    <div class="dashboard">
      <!-- 欢迎区域 -->
      <div class="welcome-section">
        <div class="welcome-text">
          <h1>欢迎回来，{{ userStore.nickname }} 👋</h1>
          <p>今天是 {{ currentDate }}，祝您工作顺利！</p>
        </div>
        <div class="quick-actions">
          <el-button type="primary" @click="$router.push('/project')">
            <el-icon><Plus /></el-icon>
            新建项目
          </el-button>
          <el-button @click="$router.push('/file')">
            <el-icon><Upload /></el-icon>
            上传文件
          </el-button>
        </div>
      </div>
      
      <!-- 统计卡片 -->
      <el-row :gutter="20" class="stat-cards">
        <el-col :xs="24" :sm="12" :md="6">
          <div class="stat-card">
            <div class="stat-icon">
              <el-icon :size="28"><Folder /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalProjects || 0 }}</div>
              <div class="stat-label">项目总数</div>
            </div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <div class="stat-card success">
            <div class="stat-icon">
              <el-icon :size="28"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalFiles || 0 }}</div>
              <div class="stat-label">文件总数</div>
            </div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <div class="stat-card warning">
            <div class="stat-icon">
              <el-icon :size="28"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalUsers || 0 }}</div>
              <div class="stat-label">用户总数</div>
            </div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <div class="stat-card info">
            <div class="stat-icon">
              <el-icon :size="28"><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.activeProjects || 0 }}</div>
              <div class="stat-label">进行中项目</div>
            </div>
          </div>
        </el-col>
      </el-row>
      
      <!-- 详细内容 -->
      <el-row :gutter="20" class="content-section">
        <!-- 项目状态分布 -->
        <el-col :xs="24" :md="12">
          <el-card class="chart-card">
            <template #header>
              <div class="card-header">
                <span>项目状态分布</span>
              </div>
            </template>
            <div class="status-chart">
              <div class="status-item" v-for="item in projectStatusList" :key="item.status">
                <div class="status-info">
                  <span class="status-dot" :class="item.class"></span>
                  <span class="status-name">{{ item.name }}</span>
                </div>
                <div class="status-bar-container">
                  <div class="status-bar" :class="item.class" :style="{ width: item.percent + '%' }"></div>
                </div>
                <span class="status-count">{{ item.count }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <!-- 最新项目 -->
        <el-col :xs="24" :md="12">
          <el-card class="chart-card">
            <template #header>
              <div class="card-header">
                <span>最新项目</span>
                <el-button type="primary" link @click="$router.push('/project')">
                  查看全部
                </el-button>
              </div>
            </template>
            <div class="recent-projects">
              <div 
                v-for="project in stats.recentProjects" 
                :key="project.id" 
                class="project-item"
              >
                <div class="project-info">
                  <div class="project-name">{{ project.name }}</div>
                  <div class="project-meta">
                    <span>{{ project.company }}</span>
                    <span>·</span>
                    <span>{{ project.manager }}</span>
                  </div>
                </div>
                <el-tag :type="getStatusType(project.status)" size="small">
                  {{ getStatusText(project.status) }}
                </el-tag>
              </div>
              <el-empty v-if="!stats.recentProjects?.length" description="暂无项目数据" />
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <!-- 项目类型分布 -->
      <el-row :gutter="20" class="content-section">
        <el-col :span="24">
          <el-card class="chart-card">
            <template #header>
              <div class="card-header">
                <span>项目类型分布</span>
              </div>
            </template>
            <div class="type-distribution">
              <div 
                v-for="(count, type) in stats.projectTypeDistribution" 
                :key="type" 
                class="type-item"
              >
                <div class="type-icon" :class="type">
                  <el-icon :size="24">
                    <component :is="getTypeIcon(type)" />
                  </el-icon>
                </div>
                <div class="type-info">
                  <div class="type-name">{{ getTypeName(type) }}</div>
                  <div class="type-count">{{ count }} 个项目</div>
                </div>
              </div>
              <el-empty v-if="!Object.keys(stats.projectTypeDistribution || {}).length" description="暂无类型数据" />
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '../stores/user'
import { dashboardApi } from '../api'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const stats = ref({})
const loading = ref(false)

// 当前日期
const currentDate = computed(() => {
  const now = new Date()
  const options = { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' }
  return now.toLocaleDateString('zh-CN', options)
})

// 项目状态列表
const projectStatusList = computed(() => {
  const total = (stats.value.draftProjects || 0) + 
                (stats.value.activeProjects || 0) + 
                (stats.value.completedProjects || 0) + 
                (stats.value.archivedProjects || 0)
  
  return [
    { 
      status: 0, 
      name: '草稿', 
      count: stats.value.draftProjects || 0, 
      percent: total ? ((stats.value.draftProjects || 0) / total * 100) : 0,
      class: 'draft' 
    },
    { 
      status: 1, 
      name: '进行中', 
      count: stats.value.activeProjects || 0, 
      percent: total ? ((stats.value.activeProjects || 0) / total * 100) : 0,
      class: 'active' 
    },
    { 
      status: 2, 
      name: '已完成', 
      count: stats.value.completedProjects || 0, 
      percent: total ? ((stats.value.completedProjects || 0) / total * 100) : 0,
      class: 'completed' 
    },
    { 
      status: 3, 
      name: '已归档', 
      count: stats.value.archivedProjects || 0, 
      percent: total ? ((stats.value.archivedProjects || 0) / total * 100) : 0,
      class: 'archived' 
    }
  ]
})

// 获取状态标签类型
const getStatusType = (status) => {
  const types = { 0: 'info', 1: 'success', 2: 'primary', 3: 'warning' }
  return types[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const texts = { 0: '草稿', 1: '进行中', 2: '已完成', 3: '已归档' }
  return texts[status] || '未知'
}

// 获取类型图标
const getTypeIcon = (type) => {
  const icons = {
    'research': 'DataAnalysis',
    'construction': 'OfficeBuilding',
    'consulting': 'ChatDotRound',
    'other': 'More'
  }
  return icons[type] || 'Folder'
}

// 获取类型名称
const getTypeName = (type) => {
  const names = {
    'research': '研发项目',
    'construction': '建设项目',
    'consulting': '咨询项目',
    'other': '其他项目'
  }
  return names[type] || type
}

// 加载统计数据
const loadStats = async () => {
  loading.value = true
  try {
    const res = await dashboardApi.getStats()
    stats.value = res.data || {}
  } catch (error) {
    console.error('加载统计数据失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadStats()
})
</script>

<style scoped>
.dashboard {
  padding: var(--spacing-lg);
}

/* 欢迎区域 */
.welcome-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-lg);
  padding: var(--spacing-lg);
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: var(--radius-lg);
  color: white;
}

.welcome-text h1 {
  font-size: 1.5rem;
  font-weight: 600;
  margin-bottom: var(--spacing-xs);
}

.welcome-text p {
  font-size: 0.875rem;
  opacity: 0.9;
}

.quick-actions {
  display: flex;
  gap: var(--spacing-sm);
}

/* 统计卡片 */
.stat-cards {
  margin-bottom: var(--spacing-lg);
}

.stat-card {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-lg);
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  border-radius: var(--radius-lg);
  color: white;
  box-shadow: var(--shadow-medium);
}

.stat-card.success {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
}

.stat-card.warning {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
}

.stat-card.info {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
}

.stat-icon {
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.2);
  border-radius: var(--radius-base);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 1.75rem;
  font-weight: 700;
  line-height: 1;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 0.875rem;
  opacity: 0.9;
}

/* 内容区域 */
.content-section {
  margin-bottom: var(--spacing-lg);
}

.chart-card {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}

/* 项目状态分布 */
.status-chart {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}

.status-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.status-info {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  width: 80px;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.status-dot.draft { background-color: #9ca3af; }
.status-dot.active { background-color: #10b981; }
.status-dot.completed { background-color: #3b82f6; }
.status-dot.archived { background-color: #f59e0b; }

.status-bar-container {
  flex: 1;
  height: 8px;
  background-color: var(--bg-page);
  border-radius: 4px;
  overflow: hidden;
}

.status-bar {
  height: 100%;
  border-radius: 4px;
  transition: width 0.3s ease;
}

.status-bar.draft { background-color: #9ca3af; }
.status-bar.active { background-color: #10b981; }
.status-bar.completed { background-color: #3b82f6; }
.status-bar.archived { background-color: #f59e0b; }

.status-count {
  width: 40px;
  text-align: right;
  font-weight: 600;
  color: var(--text-primary);
}

/* 最新项目 */
.recent-projects {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

.project-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-sm) var(--spacing-md);
  background-color: var(--bg-page);
  border-radius: var(--radius-base);
  transition: background-color 0.2s;
}

.project-item:hover {
  background-color: var(--border-extra-light);
}

.project-name {
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 2px;
}

.project-meta {
  font-size: 12px;
  color: var(--text-secondary);
  display: flex;
  gap: 4px;
}

/* 项目类型分布 */
.type-distribution {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: var(--spacing-md);
}

.type-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-md);
  background-color: var(--bg-page);
  border-radius: var(--radius-base);
}

.type-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-base);
  color: white;
}

.type-icon.research { background: linear-gradient(135deg, #3b82f6, #2563eb); }
.type-icon.construction { background: linear-gradient(135deg, #10b981, #059669); }
.type-icon.consulting { background: linear-gradient(135deg, #8b5cf6, #7c3aed); }
.type-icon.other { background: linear-gradient(135deg, #6b7280, #4b5563); }

.type-name {
  font-weight: 500;
  color: var(--text-primary);
}

.type-count {
  font-size: 12px;
  color: var(--text-secondary);
}

/* 响应式 */
@media (max-width: 768px) {
  .welcome-section {
    flex-direction: column;
    text-align: center;
    gap: var(--spacing-md);
  }
  
  .stat-cards .el-col {
    margin-bottom: var(--spacing-md);
  }
}
</style>
