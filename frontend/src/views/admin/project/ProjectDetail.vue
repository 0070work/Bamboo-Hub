<template>
  <div class="project-detail">
    <div class="page-header">
      <h2 class="page-title">
        <el-icon class="title-icon"><View /></el-icon>
        {{ projectDetail.name || '项目详情' }}
      </h2>
      <p class="page-description">查看项目的详细信息和统计数据</p>
      <el-button @click="handleBack" class="back-button modern-button">
        <el-icon><ArrowLeft /></el-icon>
        返回列表
      </el-button>
    </div>

    <!-- 项目基本信息 -->
    <el-card class="modern-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">基本信息</span>
          <el-tag :type="getStatusType(projectDetail.status)" class="status-tag">
            {{ getStatusText(projectDetail.status) }}
          </el-tag>
        </div>
      </template>

      <div class="form-grid">
        <div class="form-item">
          <div class="form-label">项目ID</div>
          <div class="form-value">{{ projectDetail.id }}</div>
        </div>

        <div class="form-item">
          <div class="form-label">项目名称</div>
          <div class="form-value">{{ projectDetail.name }}</div>
        </div>

        <div class="form-item">
          <div class="form-label">状态</div>
          <div class="form-value">
            <el-tag :type="getStatusType(projectDetail.status)" class="status-tag">
              {{ getStatusText(projectDetail.status) }}
            </el-tag>
          </div>
        </div>

        <div class="form-item">
          <div class="form-label">负责人</div>
          <div class="form-value">{{ projectDetail.manager }}</div>
        </div>

        <div class="form-item">
          <div class="form-label">开始日期</div>
          <div class="form-value">{{ projectDetail.startDate }}</div>
        </div>

        <div class="form-item">
          <div class="form-label">预计完成日期</div>
          <div class="form-value">{{ projectDetail.endDate }}</div>
        </div>

        <div class="form-item">
          <div class="form-label">项目预算</div>
          <div class="form-value">{{ projectDetail.budget || 0 }} kg</div>
        </div>

        <div class="form-item">
          <div class="form-label">实际消耗</div>
          <div class="form-value">{{ projectDetail.actualCost || 0 }} kg</div>
        </div>

        <div class="form-item">
          <div class="form-label">预算状态</div>
          <div class="form-value">
            <el-tag
              :type="
                projectDetail.actualCost && projectDetail.budget
                  ? projectDetail.actualCost > projectDetail.budget
                    ? 'danger'
                    : 'success'
                  : 'info'
              "
              class="budget-status-tag"
            >
              {{
                projectDetail.actualCost && projectDetail.budget
                  ? projectDetail.actualCost > projectDetail.budget
                    ? '超预算'
                    : '预算内'
                  : '未设置预算'
              }}
            </el-tag>
          </div>
        </div>

        <div class="form-item">
          <div class="form-label">创建时间</div>
          <div class="form-value">{{ projectDetail.createTime }}</div>
        </div>

        <div class="form-item full-width">
          <div class="form-label">项目描述</div>
          <div class="form-value description">{{ projectDetail.description || '无描述' }}</div>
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
import { ref, reactive, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';

import { getProjectById } from '@/api/project';
import { getProjectStatistics } from '@/api/project';

export default {
  name: 'ProjectDetailView',
  setup() {
    const route = useRoute();
    const router = useRouter();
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
      createTime: '',
    });

    // 项目统计信息
    const statistics = reactive({
      totalApplications: 0,
      pendingApplications: 0,
      approvedApplications: 0,
      totalConsumption: 0,
    });

    // 获取项目详情
    const fetchProjectDetail = async () => {
      const projectId = route.params.id;
      if (!projectId) {
        ElMessage.error('参数错误');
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
          ElMessage.error(projectResponse.msg || '获取项目详情失败');
          router.push('/projects');
          return;
        }

        // 获取项目统计信息
        const statisticsResponse = await getProjectStatistics(projectId);
        if (statisticsResponse.code === 200) {
          Object.assign(statistics, statisticsResponse.data);
        } else {
          ElMessage.error(statisticsResponse.msg || '获取项目统计信息失败');
        }
      } catch (error) {
        ElMessage.error('获取项目信息失败');
      } finally {
        loading.value = false;
      }
    };

    // 返回上一页
    const handleBack = () => {
      router.go(-1);
    };

    onMounted(() => {
      fetchProjectDetail();
    });

    // 状态中英文映射
    const statusMap = {
      in_progress: '进行中',
      completed: '已完成',
      paused: '已暂停',
    };

    // 获取状态中文文本
    const getStatusText = (status) => {
      return statusMap[status] || status;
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
      handleBack,
      getStatusType,
      getStatusText,
    };
  },
};
</script>

<style scoped>
.project-detail {
  background-color: var(--bg-color);
  padding: var(--page-padding);
  min-height: 100vh;
}

.page-header {
  margin-bottom: var(--spacing-xl);
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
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
  align-self: flex-start;
  border-radius: var(--border-radius-md);
  box-shadow: none;
  transition: all 0.3s ease;
}

.back-button:hover {
  transform: translateY(-1px);
}

/* 卡片样式 */
.modern-card {
  border-radius: var(--border-radius-lg);
  box-shadow: var(--box-shadow-sm);
  border: none;
  overflow: hidden;
  transition: var(--transition-all);
  margin-bottom: var(--spacing-lg);
}

.modern-card:hover {
  box-shadow: var(--box-shadow-md);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-lg);
  border-bottom: 1px solid var(--border-color);
  background-color: var(--bg-card);
}

.card-title {
  font-size: var(--text-lg);
  font-weight: var(--font-semibold);
  color: var(--text-primary);
  margin: 0;
}

.status-tag {
  font-size: var(--text-sm);
  padding: 4px 12px;
  border-radius: var(--border-radius-full);
}

/* 表单网格布局 */
.form-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: var(--spacing-lg);
  padding: var(--spacing-lg);
}

.form-item {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xs);
}

.form-item.full-width {
  grid-column: 1 / -1;
}

.form-label {
  font-size: var(--text-sm);
  color: var(--text-secondary);
  font-weight: var(--font-medium);
  margin-bottom: var(--spacing-xs);
  min-width: 120px;
}

.form-value {
  font-size: var(--text-base);
  color: var(--text-primary);
  font-weight: var(--font-semibold);
  padding: var(--spacing-sm);
  background-color: var(--bg-card);
  border-radius: var(--border-radius-md);
  border: 1px solid var(--border-color);
  min-height: 32px;
  display: flex;
  align-items: center;
}

.form-value.description {
  line-height: 1.5;
  white-space: pre-wrap;
  padding: var(--spacing-md);
  min-height: 100px;
  align-items: flex-start;
}

.budget-status-tag {
  font-size: var(--text-sm);
  padding: 4px 12px;
  border-radius: var(--border-radius-full);
}

.status-tag {
  font-size: var(--text-sm);
  padding: 4px 12px;
  border-radius: var(--border-radius-full);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .form-grid {
    grid-template-columns: 1fr;
  }

  .form-label {
    min-width: auto;
  }
}

/* 统计网格布局 */
.statistic-card {
  margin-top: var(--spacing-lg);
}

.statistic-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: var(--spacing-lg);
  padding: var(--spacing-lg);
}

.statistic-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-lg);
  background-color: var(--bg-card);
  border-radius: var(--border-radius-md);
  transition: all 0.3s ease;
}

.statistic-item:hover {
  transform: translateY(-2px);
  box-shadow: var(--box-shadow-sm);
}

.statistic-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background-color: rgba(13, 148, 136, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.statistic-icon .icon-lg {
  font-size: 24px;
  color: var(--primary-color);
}

.statistic-content {
  flex: 1;
}

.statistic-value {
  font-size: var(--text-xl);
  font-weight: var(--font-bold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-xs);
}

.statistic-label {
  font-size: var(--text-sm);
  color: var(--text-secondary);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .info-grid {
    grid-template-columns: 1fr;
  }

  .statistic-grid {
    grid-template-columns: 1fr;
  }

  .page-header {
    align-items: flex-start;
  }

  .back-button {
    align-self: stretch;
  }
}
</style>
