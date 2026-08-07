<template>
  <div class="my-project-detail">
    <!-- 页面标题区域 -->
    <div class="page-header">
      <div class="header-left">
        <el-button @click="handleBack" class="back-button" circle>
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
        <div class="title-section">
          <h1 class="page-title">{{ projectInfo.name || $t('project.detail') }}</h1>
          <div class="title-meta">
            <el-tag :type="getStatusType(projectInfo.status)" effect="light" size="small">
              {{ projectInfo.status }}
            </el-tag>
            <span class="project-id">ID: {{ projectInfo.id }}</span>
          </div>
        </div>
      </div>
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
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.myApplications }}</div>
            <div class="stat-label">{{ $t('project.myApplications') }}</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="stat-card green">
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
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="stat-card purple">
          <div class="stat-icon">
            <el-icon><ShoppingCart /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">
              {{ statistics.myConsumption }}<span class="unit">kg</span>
            </div>
            <div class="stat-label">{{ $t('project.myConsumption') }}</div>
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
          <div class="info-value">{{ projectInfo.manager || '-' }}</div>
        </div>

        <div class="info-item">
          <div class="info-label">
            <el-icon><Calendar /></el-icon>
            <span>{{ $t('project.startDate') }}</span>
          </div>
          <div class="info-value">{{ projectInfo.startDate || '-' }}</div>
        </div>

        <div class="info-item">
          <div class="info-label">
            <el-icon><Calendar /></el-icon>
            <span>{{ $t('project.endDate') }}</span>
          </div>
          <div class="info-value">{{ projectInfo.endDate || '-' }}</div>
        </div>

        <div class="info-item">
          <div class="info-label">
            <el-icon><Money /></el-icon>
            <span>{{ $t('project.budget') }}</span>
          </div>
          <div class="info-value">
            <span class="budget-value">{{ projectInfo.budget || 0 }}</span>
            <span class="unit">kg</span>
          </div>
        </div>

        <div class="info-item full-width">
          <div class="info-label">
            <el-icon><Document /></el-icon>
            <span>{{ $t('project.description') }}</span>
          </div>
          <div class="info-value description">{{ projectInfo.description || $t('project.noDescription') }}</div>
        </div>
      </div>
    </el-card>

    <!-- 预算进度条 -->
    <el-card class="progress-card" shadow="never" v-if="projectInfo.budget > 0">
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
          <span>{{ $t('project.totalConsumptionLabel') }}: {{ statistics.totalConsumption }} kg</span>
          <span>{{ $t('project.myConsumptionLabel') }}: {{ statistics.myConsumption }} kg</span>
          <span>{{ $t('project.budgetLabel') }}: {{ projectInfo.budget }} kg</span>
        </div>
      </div>
    </el-card>

    <!-- 耗材使用明细 -->
    <el-card class="material-card" shadow="never" v-loading="loading">
      <template #header>
        <div class="card-header">
          <div class="header-title">
            <el-icon><Box /></el-icon>
            <span>{{ $t('project.materialUsage') }}</span>
          </div>
        </div>
      </template>

      <el-table
        :data="materialUsage"
        style="width: 100%"
        stripe
        border
        class="material-table"
        :empty-text="$t('project.noMaterialUsage')"
      >
        <!-- 材料名称列 -->
        <el-table-column prop="materialName" :label="$t('userQuery.materialName')" min-width="150" show-overflow-tooltip />

        <!-- 材料类型列 -->
        <el-table-column prop="type" :label="$t('userQuery.category')" min-width="100" />

        <!-- 颜色列 -->
        <el-table-column prop="color" :label="$t('userQuery.color')" min-width="100" />

        <!-- 项目总用量列 -->
        <el-table-column prop="totalQuantity" :label="$t('project.totalUsage')" min-width="120" sortable>
          <template #default="scope">
            <span class="total-quantity">{{ scope.row.totalQuantity }} {{ scope.row.unit }}</span>
          </template>
        </el-table-column>

        <!-- 我的用量列 -->
        <el-table-column prop="myQuantity" :label="$t('project.myUsage')" min-width="120" sortable>
          <template #default="scope">
            <span :class="['my-quantity', scope.row.myQuantity > 0 ? 'has-usage' : '']">
              {{ scope.row.myQuantity }} {{ scope.row.unit }}
            </span>
          </template>
        </el-table-column>

        <!-- 占比列 -->
        <el-table-column :label="$t('project.myPercentage')" min-width="120">
          <template #default="scope">
            <el-progress
              :percentage="getUsagePercentage(scope.row)"
              :status="getUsagePercentage(scope.row) > 50 ? 'success' : ''"
              :stroke-width="8"
            />
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <el-empty
        v-if="materialUsage.length === 0 && !loading"
        :description="$t('project.noMaterialUsage')"
        class="empty-state"
      />
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import {
  ArrowLeft,
  Document,
  User,
  TrendCharts,
  ShoppingCart,
  InfoFilled,
  Calendar,
  Money,
  PieChart,
  Box,
} from '@element-plus/icons-vue';

import { getProjectMaterialUsage } from '@/api/project';

export default {
  name: 'MyProjectDetail',
  components: {
    ArrowLeft,
    Document,
    User,
    TrendCharts,
    ShoppingCart,
    InfoFilled,
    Calendar,
    Money,
    PieChart,
    Box,
  },
  setup() {
    const { t } = useI18n();
    const route = useRoute();
    const router = useRouter();
    const loading = ref(false);

    // 项目信息
    const projectInfo = reactive({
      id: null,
      name: '',
      description: '',
      status: '',
      manager: '',
      startDate: '',
      endDate: '',
      budget: 0,
      createTime: '',
    });

    // 统计信息
    const statistics = reactive({
      totalApplications: 0,
      myApplications: 0,
      totalConsumption: 0,
      myConsumption: 0,
    });

    // 耗材使用明细
    const materialUsage = ref([]);

    // 计算属性：是否超预算
    const isOverBudget = computed(() => {
      return statistics.totalConsumption > projectInfo.budget && projectInfo.budget > 0;
    });

    // 计算属性：预算使用百分比
    const budgetPercentage = computed(() => {
      if (!projectInfo.budget) return 0;
      return Math.round((statistics.totalConsumption / projectInfo.budget) * 100);
    });

    // 获取项目耗材使用详情
    const fetchProjectDetail = async () => {
      const projectId = route.params.id;
      if (!projectId) {
        ElMessage.error(t('project.paramError'));
        router.push('/user/projects');
        return;
      }

      try {
        loading.value = true;
        const response = await getProjectMaterialUsage(projectId);
        if (response.code === 200) {
          // 填充项目信息
          Object.assign(projectInfo, response.data.project);
          // 填充统计信息
          Object.assign(statistics, response.data.statistics);
          // 填充耗材使用明细
          materialUsage.value = response.data.materialUsage || [];
        } else if (response.code === 404) {
          ElMessage.error(t('project.notExist'));
          router.push('/user/projects');
          return;
        } else {
          ElMessage.error(response.msg || t('project.fetchFailed'));
        }
      } catch {
        ElMessage.error(t('project.fetchFailed'));
      } finally {
        loading.value = false;
      }
    };

    // 返回上一页
    const handleBack = () => {
      router.push('/user/projects');
    };

    // 获取状态类型
    const getStatusType = (status) => {
      switch (status) {
        case '进行中':
          return 'primary';
        case '已完成':
          return 'success';
        case '已暂停':
          return 'warning';
        case '规划中':
          return 'info';
        default:
          return 'info';
      }
    };

    // 计算使用占比
    const getUsagePercentage = (row) => {
      if (!row.totalQuantity || row.totalQuantity == 0) return 0;
      return Math.round((row.myQuantity / row.totalQuantity) * 100);
    };

    onMounted(() => {
      fetchProjectDetail();
    });

    return {
      projectInfo,
      statistics,
      materialUsage,
      loading,
      isOverBudget,
      budgetPercentage,
      handleBack,
      getStatusType,
      getUsagePercentage,
    };
  },
};
</script>

<style scoped>
.my-project-detail {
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
.progress-card,
.material-card {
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

/* 耗材表格 */
.material-table {
  width: 100%;
}

.total-quantity {
  color: #606266;
}

.my-quantity {
  color: #909399;
}

.my-quantity.has-usage {
  color: #409eff;
  font-weight: 500;
}

/* 空状态 */
.empty-state {
  padding: 40px 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .my-project-detail {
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

  .progress-detail {
    flex-direction: column;
    gap: 8px;
  }
}
</style>
