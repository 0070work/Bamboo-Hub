<template>
  <div class="project-detail">
    <div class="page-header">
      <h2 class="page-title">
        <el-icon class="title-icon"><View /></el-icon>
        {{ projectDetail.name || '项目详情' }}
      </h2>
      <p class="page-description">查看项目的详细信息和统计数据</p>
      <el-button 
        @click="handleBack"
        class="back-button modern-button"
      >
        <el-icon><ArrowLeft /></el-icon>
        返回列表
      </el-button>
    </div>
    
    <!-- 项目基本信息 -->
    <el-card class="modern-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">基本信息</span>
          <el-tag 
            :type="getStatusType(projectDetail.status)"
            class="status-tag"
          >
            {{ projectDetail.status }}
          </el-tag>
        </div>
      </template>
      
      <div class="info-grid">
        <div class="info-item">
          <div class="info-label">项目ID</div>
          <div class="info-value">{{ projectDetail.id }}</div>
        </div>
        <div class="info-item">
          <div class="info-label">项目名称</div>
          <div class="info-value">{{ projectDetail.name }}</div>
        </div>
        <div class="info-item full-width">
          <div class="info-label">项目描述</div>
          <div class="info-value description">{{ projectDetail.description || '无描述' }}</div>
        </div>
        <div class="info-item">
          <div class="info-label">负责人</div>
          <div class="info-value">{{ projectDetail.manager }}</div>
        </div>
        <div class="info-item">
          <div class="info-label">开始日期</div>
          <div class="info-value">{{ projectDetail.startDate }}</div>
        </div>
        <div class="info-item">
          <div class="info-label">预计完成日期</div>
          <div class="info-value">{{ projectDetail.endDate }}</div>
        </div>
        <div class="info-item">
          <div class="info-label">项目预算</div>
          <div class="info-value">{{ projectDetail.budget || 0 }} kg</div>
        </div>
        <div class="info-item">
          <div class="info-label">实际消耗</div>
          <div class="info-value">{{ projectDetail.actualCost || 0 }} kg</div>
        </div>
        <div class="info-item">
          <div class="info-label">预算状态</div>
          <div class="info-value">
            <el-tag
              :type="projectDetail.actualCost && projectDetail.budget ? (projectDetail.actualCost > projectDetail.budget ? 'danger' : 'success') : 'info'"
              class="budget-status-tag"
            >
              {{ projectDetail.actualCost && projectDetail.budget ? (projectDetail.actualCost > projectDetail.budget ? '超预算' : '预算内') : '未设置预算' }}
            </el-tag>
          </div>
        </div>
        <div class="info-item">
          <div class="info-label">创建时间</div>
          <div class="info-value">{{ projectDetail.createTime }}</div>
        </div>
      </div>
    </el-card>

    <!-- 项目统计信息 -->
    <el-card class="modern-card statistic-card">
      <template #header>
        <span class="card-title">项目统计</span>
      </template>
      <div class="statistic-grid">
        <div class="statistic-item">
          <div class="statistic-icon">
            <el-icon class="icon-lg"><Document /></el-icon>
          </div>
          <div class="statistic-content">
            <div class="statistic-value">{{ statistics.totalApplications }}</div>
            <div class="statistic-label">总申请数</div>
          </div>
        </div>
        <div class="statistic-item">
          <div class="statistic-icon">
            <el-icon class="icon-lg"><Timer /></el-icon>
          </div>
          <div class="statistic-content">
            <div class="statistic-value">{{ statistics.pendingApplications }}</div>
            <div class="statistic-label">未审批申请</div>
          </div>
        </div>
        <div class="statistic-item">
          <div class="statistic-icon">
            <el-icon class="icon-lg"><CheckCircle /></el-icon>
          </div>
          <div class="statistic-content">
            <div class="statistic-value">{{ statistics.approvedApplications }}</div>
            <div class="statistic-label">已批准申请</div>
          </div>
        </div>
        <div class="statistic-item">
          <div class="statistic-icon">
            <el-icon class="icon-lg"><TrendCharts /></el-icon>
          </div>
          <div class="statistic-content">
            <div class="statistic-value">{{ statistics.totalConsumption }} kg</div>
            <div class="statistic-label">总消耗量</div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import { getProjectById } from '@/api/project'
import { getProjectStatistics } from '@/api/project'

export default {
  name: 'ProjectDetailView',
  setup() {
    const route = useRoute()
    const router = useRouter()
    const loading = ref(false)

    // 项目详情数据
    const projectDetail = reactive({
      id: null,
      name: '',
      description: '',
      status: '',
      manager: '',
      startDate: '',
      endDate: '',
      createTime: ''
    })

    // 项目统计信息
    const statistics = reactive({
      totalApplications: 0,
      pendingApplications: 0,
      approvedApplications: 0,
      totalConsumption: 0
    })

    // 获取项目详情
    const fetchProjectDetail = async () => {
      const projectId = route.params.id
      if (!projectId) {
        ElMessage.error('参数错误')
        router.push('/projects')
        return
      }

      try {
        loading.value = true
        // 获取项目基本信息
        const projectResponse = await getProjectById(projectId)
        if (projectResponse.code === 200) {
          Object.assign(projectDetail, projectResponse.data)
        } else {
          ElMessage.error(projectResponse.msg || '获取项目详情失败')
          router.push('/projects')
          return
        }

        // 获取项目统计信息
        const statisticsResponse = await getProjectStatistics(projectId)
        if (statisticsResponse.code === 200) {
          Object.assign(statistics, statisticsResponse.data)
        } else {
          ElMessage.error(statisticsResponse.msg || '获取项目统计信息失败')
        }
      } catch (error) {
        ElMessage.error('获取项目信息失败')
      } finally {
        loading.value = false
      }
    }

    // 返回上一页
    const handleBack = () => {
      router.go(-1)
    }

    onMounted(() => {
      fetchProjectDetail()
    })

    // 获取状态类型
    const getStatusType = (status) => {
      switch (status) {
        case '进行中':
          return 'primary'
        case '已完成':
          return 'success'
        case '已暂停':
          return 'warning'
        default:
          return 'info'
      }
    }

    return {
      projectDetail,
      statistics,
      loading,
      handleBack,
      getStatusType
    }
  }
}
</script>

<style scoped>
.project-detail {
  background-color: var(--bg-color);
  padding: var(--page-padding);
}

.page-header {
  margin-bottom: var(--spacing-xl);
}

.page-title {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  font-size: var(--text-xl);
  font-weight: var(--font-bold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-md);
  padding-bottom: var(--spacing-md);
  border-bottom: 1px solid var(--border-color);
}

.title-icon {
  font-size: var(--text-lg);
  color: var(--primary-color);
}

.page-description {
  font-size: var(--text-sm);
  color: var(--text-secondary);
  margin-bottom: var(--spacing-lg);
}

.back-button {
  margin-top: var(--spacing-sm);
}

.statistic-card {
  margin-top: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>