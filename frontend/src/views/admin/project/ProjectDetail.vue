<template>
  <div class="project-detail">
    <!-- 页面标题区域 -->
    <div class="page-header">
      <div class="header-left">
        <el-button @click="handleBack" class="back-button" circle>
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
        <div class="title-section">
          <h1 class="page-title">{{ projectDetail.name || $t('project.detailTitle') }}</h1>
          <div class="title-meta">
            <el-tag :type="getStatusType(projectDetail.status)" effect="light" size="small">
              {{ getStatusText(projectDetail.status) }}
            </el-tag>
            <span class="project-id">ID: {{ projectDetail.id }}</span>
          </div>
        </div>
      </div>
      <el-button type="primary" @click="goToMaterials" class="materials-btn">
        <el-icon><Box /></el-icon>
        <span>{{ $t('project.materialManage') }}</span>
      </el-button>
    </div>

    <!-- 统计卡片区域 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="stat-card blue">
          <div class="stat-icon">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.totalApplications }}</div>
            <div class="stat-label">{{ $t('project.totalApplications') }}</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="stat-card orange">
          <div class="stat-icon">
            <el-icon><Timer /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.pendingApplications }}</div>
            <div class="stat-label">{{ $t('project.pendingApplications') }}</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="stat-card green">
          <div class="stat-icon">
            <el-icon><CircleCheck /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.approvedApplications }}</div>
            <div class="stat-label">{{ $t('project.approvedApplications') }}</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="stat-card purple">
          <div class="stat-icon">
            <el-icon><TrendCharts /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">
              {{ statistics.totalConsumption }}<span class="unit">kg</span>
            </div>
            <div class="stat-label">{{ $t('project.totalConsumption') }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 项目信息卡片 -->
    <el-card class="info-card" shadow="never">
      <template #header>
        <div class="card-header">
          <div class="header-title">
            <el-icon><InfoFilled /></el-icon>
            <span>{{ $t('project.info') }}</span>
          </div>
        </div>
      </template>

      <div class="info-grid">
          <div class="info-item">
          <div class="info-label">
            <el-icon><User /></el-icon>
            <span>{{ $t('project.manager') }}</span>
          </div>
          <div class="info-value">{{ projectDetail.manager || '-' }}</div>
        </div>

        <div class="info-item">
          <div class="info-label">
            <el-icon><Calendar /></el-icon>
            <span>{{ $t('project.startDate') }}</span>
          </div>
          <div class="info-value">{{ projectDetail.startDate || '-' }}</div>
        </div>

        <div class="info-item">
          <div class="info-label">
            <el-icon><Calendar /></el-icon>
            <span>{{ $t('project.expectedCompletion') }}</span>
          </div>
          <div class="info-value">{{ projectDetail.endDate || '-' }}</div>
        </div>

        <div class="info-item">
          <div class="info-label">
            <el-icon><Money /></el-icon>
            <span>{{ $t('project.budget') }}</span>
          </div>
          <div class="info-value">
            <span class="budget-value">{{ projectDetail.budget || 0 }}</span>
            <span class="unit">kg</span>
          </div>
        </div>

        <div class="info-item">
          <div class="info-label">
            <el-icon><ShoppingCart /></el-icon>
            <span>{{ $t('project.actualCost') }}</span>
          </div>
          <div class="info-value">
            <span :class="['budget-value', isOverBudget ? 'over-budget' : '']">
              {{ projectDetail.actualCost || 0 }}
            </span>
            <span class="unit">kg</span>
          </div>
        </div>

        <div class="info-item">
          <div class="info-label">
            <el-icon><Warning /></el-icon>
            <span>{{ $t('project.budgetStatus') }}</span>
          </div>
          <div class="info-value">
            <el-tag :type="isOverBudget ? 'danger' : 'success'" effect="light" size="small">
              {{ budgetStatusText }}
            </el-tag>
          </div>
        </div>

        <div class="info-item">
          <div class="info-label">
            <el-icon><Clock /></el-icon>
            <span>{{ $t('common.createTime') }}</span>
          </div>
          <div class="info-value">{{ projectDetail.createTime || '-' }}</div>
        </div>

        <div class="info-item full-width">
          <div class="info-label">
            <el-icon><Document /></el-icon>
            <span>{{ $t('project.description') }}</span>
          </div>
          <div class="info-value description">{{ projectDetail.description || $t('project.noDescription') }}</div>
        </div>
      </div>
    </el-card>

    <!-- 预算进度条 -->
    <el-card class="progress-card" shadow="never" v-if="projectDetail.budget > 0">
      <template #header>
        <div class="card-header">
          <div class="header-title">
            <el-icon><PieChart /></el-icon>
            <span>{{ $t('project.budgetUsage') }}</span>
          </div>
        </div>
      </template>
      <div class="progress-content">
        <div class="progress-header">
          <span class="progress-label">{{ $t('project.usedPercentage', { percentage: budgetPercentage }) }}</span>
          <span :class="['progress-status', isOverBudget ? 'over' : '']">
            {{ isOverBudget ? $t('project.overBudget') : $t('project.budgetSufficient') }}
          </span>
        </div>
        <el-progress
          :percentage="Math.min(budgetPercentage, 100)"
          :status="isOverBudget ? 'exception' : 'success'"
          :stroke-width="12"
          :show-text="false"
        />
        <div class="progress-detail">
          <span>{{ $t('project.consumed') }}: {{ projectDetail.actualCost || 0 }} kg</span>
          <span>{{ $t('project.budget') }}: {{ projectDetail.budget }} kg</span>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useI18n } from 'vue-i18n';
import { ElMessage } from 'element-plus';
import {
  ArrowLeft,
  Box,
  Document,
  Timer,
  CircleCheck,
  TrendCharts,
  InfoFilled,
  User,
  Calendar,
  Money,
  ShoppingCart,
  Warning,
  Clock,
  PieChart,
} from '@element-plus/icons-vue';

import { getProjectById, getProjectStatistics } from '@/api/project';

export default {
  name: 'ProjectDetailView',
  components: {
    ArrowLeft,
    Box,
    Document,
    Timer,
    CircleCheck,
    TrendCharts,
    InfoFilled,
    User,
    Calendar,
    Money,
    ShoppingCart,
    Warning,
    Clock,
    PieChart,
  },
  setup() {
    const route = useRoute();
    const router = useRouter();
    const { t } = useI18n();
    const loading = ref(false);

    // 项目详情数据
    const projectDetail = reactive({
      id: null,
      name: '',
      description: '',
      status: '',
      manager: '',
      startDate: '',
      endDate: '',
      budget: 0,
      actualCost: 0,
      createTime: '',
    });

    // 项目统计信息
    const statistics = reactive({
      totalApplications: 0,
      pendingApplications: 0,
      approvedApplications: 0,
      totalConsumption: 0,
    });

    // 计算属性：是否超预算
    const isOverBudget = computed(() => {
      return projectDetail.actualCost > projectDetail.budget && projectDetail.budget > 0;
    });

    // 计算属性：预算状态文本
    const budgetStatusText = computed(() => {
      if (!projectDetail.budget) return t('project.budgetNotSet');
      return isOverBudget.value ? t('project.overBudget') : t('project.withinBudget');
    });

    // 计算属性：预算使用百分比
    const budgetPercentage = computed(() => {
      if (!projectDetail.budget) return 0;
      return Math.round((projectDetail.actualCost / projectDetail.budget) * 100);
    });

    // 获取项目详情
    const fetchProjectDetail = async () => {
      const projectId = route.params.id;
      if (!projectId) {
        ElMessage.error(t('common.paramError'));
        router.push('/projects');
        return;
      }

      try {
        loading.value = true;
        // 获取项目基本信息
        const projectResponse = await getProjectById(projectId);
        if (projectResponse.code === 200) {
          Object.assign(projectDetail, projectResponse.data);
        } else {
          ElMessage.error(projectResponse.msg || t('project.fetchDetailFailed'));
          router.push('/projects');
          return;
        }

        // 获取项目统计信息
        const statisticsResponse = await getProjectStatistics(projectId);
        if (statisticsResponse.code === 200) {
          Object.assign(statistics, statisticsResponse.data);
        }
      } catch {
        ElMessage.error(t('project.fetchInfoFailed'));
      } finally {
        loading.value = false;
      }
    };

    // 返回上一页
    const handleBack = () => {
      router.push('/projects');
    };

    // 跳转到材料管理
    const goToMaterials = () => {
      router.push(`/projects/${route.params.id}/materials`);
    };

    onMounted(() => {
      fetchProjectDetail();
    });

    // 状态中英文映射
    const statusMap = {
      in_progress: 'project.statusInProgress',
      completed: 'project.statusCompleted',
      paused: 'project.statusPaused',
    };

    // 获取状态中文文本
    const getStatusText = (status) => {
      return t(statusMap[status] || status);
    };

    // 获取状态类型
    const getStatusType = (status) => {
      switch (status) {
        case 'in_progress':
          return 'primary';
        case 'completed':
          return 'success';
        case 'paused':
          return 'warning';
        default:
          return 'info';
      }
    };

    return {
      projectDetail,
      statistics,
      loading,
      isOverBudget,
      budgetStatusText,
      budgetPercentage,
      handleBack,
      goToMaterials,
      getStatusType,
      getStatusText,
    };
  },
};
</script>

<style scoped>
.project-detail {
  padding: 24px;
  background: #f5f7fa;
  min-height: 100vh;
}

/* 页面头部 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  background: white;
  padding: 20px 24px;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.back-button {
  width: 36px;
  height: 36px;
  font-size: 16px;
}

.title-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #1f2937;
  margin: 0;
}

.title-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.project-id {
  font-size: 13px;
  color: #9ca3af;
}

.materials-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  font-size: 14px;
  border-radius: 8px;
}

/* 统计卡片 */
.stats-row {
  margin-bottom: 24px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 16px;
}

.stat-card.blue .stat-icon {
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
  color: white;
}

.stat-card.orange .stat-icon {
  background: linear-gradient(135deg, #f59e0b, #d97706);
  color: white;
}

.stat-card.green .stat-icon {
  background: linear-gradient(135deg, #10b981, #059669);
  color: white;
}

.stat-card.purple .stat-icon {
  background: linear-gradient(135deg, #8b5cf6, #6d28d9);
  color: white;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
  line-height: 1.2;
}

.stat-value .unit {
  font-size: 14px;
  font-weight: 400;
  color: #6b7280;
  margin-left: 4px;
}

.stat-label {
  font-size: 13px;
  color: #6b7280;
  margin-top: 4px;
}

/* 卡片样式 */
.info-card,
.progress-card {
  border-radius: 12px;
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.header-title .el-icon {
  font-size: 18px;
  color: #3b82f6;
}

/* 信息网格 */
.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.info-item.full-width {
  grid-column: 1 / -1;
}

.info-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #6b7280;
}

.info-label .el-icon {
  font-size: 14px;
}

.info-value {
  font-size: 15px;
  font-weight: 500;
  color: #1f2937;
  padding: 10px 12px;
  background: #f9fafb;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
}

.info-value.description {
  min-height: 80px;
  line-height: 1.6;
  white-space: pre-wrap;
}

.budget-value {
  font-weight: 600;
  font-size: 16px;
}

.budget-value.over-budget {
  color: #ef4444;
}

.unit {
  color: #9ca3af;
  font-size: 13px;
  margin-left: 4px;
}

/* 进度条卡片 */
.progress-content {
  padding: 8px 0;
}

.progress-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.progress-label {
  font-size: 14px;
  font-weight: 500;
  color: #1f2937;
}

.progress-status {
  font-size: 13px;
  font-weight: 500;
  color: #10b981;
}

.progress-status.over {
  color: #ef4444;
}

.progress-detail {
  display: flex;
  justify-content: space-between;
  margin-top: 12px;
  font-size: 13px;
  color: #6b7280;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .project-detail {
    padding: 16px;
  }

  .page-header {
    flex-direction: column;
    gap: 16px;
    align-items: flex-start;
  }

  .header-left {
    width: 100%;
  }

  .materials-btn {
    width: 100%;
    justify-content: center;
  }

  .page-title {
    font-size: 20px;
  }

  .stat-card {
    margin-bottom: 12px;
  }

  .stat-value {
    font-size: 22px;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
