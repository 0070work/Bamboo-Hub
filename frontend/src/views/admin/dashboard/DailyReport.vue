<template>
  <div class="weekly-report">
    <div class="page-header">
      <h2 class="page-title">
        <el-icon class="title-icon"><DataAnalysis /></el-icon>
        {{ $t('dailyReport.title') }}
      </h2>
      <p class="page-description">{{ $t('dailyReport.weeklyOverview') }}</p>
    </div>

    <el-card class="modern-card">
      <!-- 搜索条件 -->
      <el-form :model="searchForm" class="search-form">
        <div class="search-row">
          <el-form-item :label="$t('dailyReport.weekStart')" class="search-item">
            <el-date-picker
              v-model="searchForm.startDate"
              type="date"
              :placeholder="$t('dailyReport.selectStartDate')"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              size="large"
              class="modern-datepicker"
            />
          </el-form-item>
          <el-form-item :label="$t('dailyReport.weekEnd')" class="search-item">
            <el-date-picker
              v-model="searchForm.endDate"
              type="date"
              :placeholder="$t('dailyReport.selectEndDate')"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              size="large"
              class="modern-datepicker"
            />
          </el-form-item>
          <div class="search-actions">
             <el-button @click="fetchWeeklyReport" size="large" type="primary" class="modern-button">
              <el-icon><Search /></el-icon>
              {{ $t('common.search') }}
            </el-button>
            <el-button @click="resetToThisWeek" size="large" class="modern-button">
              <el-icon><Calendar /></el-icon>
              {{ $t('dailyReport.thisWeek') }}
            </el-button>
            <el-button @click="exportToExcel" size="large" type="success" class="modern-button" :disabled="!report">
              <el-icon><Download /></el-icon>
              {{ $t('common.export') }}
            </el-button>
          </div>
        </div>
      </el-form>

      <!-- 内容区域 -->
      <div class="content-section">
        <div v-if="report" class="report-content">
          <!-- 第一行统计卡片 -->
          <div class="stat-grid">
            <div class="stat-card">
              <div class="stat-icon">
                <el-icon class="icon-lg"><ArrowUp /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-title">{{ $t('dailyReport.totalInbound') }}</div>
                <div class="stat-value">{{ report.totalInbound || 0 }}</div>
                <div class="stat-desc">周期内入库总量</div>
              </div>
            </div>

            <div class="stat-card">
              <div class="stat-icon">
                <el-icon class="icon-lg"><ArrowDown /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-title">{{ $t('dailyReport.totalOutbound') }}</div>
                <div class="stat-value">{{ report.totalOutbound || 0 }}</div>
                <div class="stat-desc">周期内出库总量</div>
              </div>
            </div>

            <div class="stat-card">
              <div class="stat-icon">
                <el-icon class="icon-lg"><TrendCharts /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-title">{{ $t('dailyReport.inventoryChange') }}</div>
                <div class="stat-value">{{ report.totalStockChange || 0 }}</div>
                <div class="stat-desc">入库-出库</div>
              </div>
            </div>

            <div class="stat-card">
              <div class="stat-icon">
                <el-icon class="icon-lg"><Money /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-title">{{ $t('dailyReport.totalCost') }}</div>
                <div class="stat-value">¥{{ report.totalOutboundCost || 0 }}</div>
                <div class="stat-desc">周期内出库成本</div>
              </div>
            </div>
          </div>

          <!-- 第二行统计卡片 -->
          <div class="stat-grid">
            <div class="stat-card">
              <div class="stat-icon">
                <el-icon class="icon-lg"><Timer /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-title">{{ $t('dailyReport.pendingApplications') }}</div>
                <div class="stat-value">{{ report.pendingApplications || 0 }}</div>
                <div class="stat-desc">周期末待处理</div>
              </div>
            </div>

            <div class="stat-card">
              <div class="stat-icon">
                <el-icon class="icon-lg"><CircleCheck /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-title">{{ $t('dailyReport.approvedApplications') }}</div>
                <div class="stat-value">{{ report.approvedApplications || 0 }}</div>
                <div class="stat-desc">周期内批准数</div>
              </div>
            </div>

            <div class="stat-card">
              <div class="stat-icon">
                <el-icon class="icon-lg"><Operation /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-title">{{ $t('dailyReport.activeProjects') }}</div>
                <div class="stat-value">{{ report.activeProjects || 0 }}</div>
                <div class="stat-desc">进行中项目</div>
              </div>
            </div>

            <div class="stat-card">
              <div class="stat-icon">
                <el-icon class="icon-lg"><Plus /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-title">{{ $t('dailyReport.newProjects') }}</div>
                <div class="stat-value">{{ report.newProjectsToday || 0 }}</div>
                <div class="stat-desc">周期内新增</div>
              </div>
            </div>
          </div>

          <!-- 表格部分 -->
          <div class="table-grid">
            <div class="table-section">
              <div class="table-header">
                <el-icon><Goods /></el-icon>
                <span>{{ $t('dailyReport.materialUsage') }}</span>
              </div>
              <el-table :data="materialUsageList" style="width: 100%" class="modern-table">
                <el-table-column prop="name" :label="$t('material.name')" min-width="180" />
                <el-table-column prop="usage" :label="$t('common.amount')" width="120" />
              </el-table>
            </div>

            <div class="table-section">
              <div class="table-header">
                <el-icon><Briefcase /></el-icon>
                <span>{{ $t('dailyReport.projectUsage') }}</span>
              </div>
              <el-table :data="projectUsageList" style="width: 100%" class="modern-table">
                <el-table-column prop="name" :label="$t('project.name')" min-width="180" />
                <el-table-column prop="usage" :label="$t('common.amount')" width="120" />
              </el-table>
            </div>
          </div>
        </div>

        <div v-else class="no-data">
          <el-empty :description="$t('dailyReport.noData')" />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, computed } from 'vue';
import { useI18n } from 'vue-i18n';
import { ElMessage } from 'element-plus';

import { getWeeklyReport } from '@/api/dailyReport';
import {
  DataAnalysis,
  Search,
  Calendar,
  ArrowUp,
  ArrowDown,
  TrendCharts,
  Money,
  Timer,
  CircleCheck,
  Operation,
  Plus,
  Goods,
  Briefcase,
  Download,
} from '@element-plus/icons-vue';
import * as XLSX from 'xlsx';

export default {
  name: 'WeeklyReport',
  components: {
    DataAnalysis,
    Search,
    Calendar,
    ArrowUp,
    ArrowDown,
    TrendCharts,
    Money,
    Timer,
    CircleCheck,
    Operation,
    Plus,
    Goods,
    Briefcase,
    Download,
  },
  setup() {
    const { t } = useI18n();
    const report = ref(null);
    const loading = ref(false);

    const searchForm = reactive({
      // 默认本周
      startDate: getWeekStart(new Date()).toISOString().split('T')[0],
      endDate: new Date().toISOString().split('T')[0],
    });

    // 获取一周的开始日期（周一）
    function getWeekStart(date) {
      const d = new Date(date);
      const day = d.getDay();
      const diff = d.getDate() - day + (day === 0 ? -6 : 1);
      return new Date(d.setDate(diff));
    }

    const fetchWeeklyReport = async () => {
      loading.value = true;
      try {
        const response = await getWeeklyReport(searchForm.startDate, searchForm.endDate);
        if (response.code === 200) {
          report.value = response.data;
          ElMessage.success(t('dailyReport.fetchSuccess'));
        } else {
          ElMessage.error(response.msg || t('dailyReport.fetchFailed'));
        }
      } catch (error) {
        ElMessage.error(t('dailyReport.fetchFailed'));
        console.error(error);
      } finally {
        loading.value = false;
      }
    };

    const resetToThisWeek = () => {
      searchForm.startDate = getWeekStart(new Date()).toISOString().split('T')[0];
      searchForm.endDate = new Date().toISOString().split('T')[0];
      fetchWeeklyReport();
    };

    // 将材料使用情况转换为表格格式
    const materialUsageList = computed(() => {
      if (!report.value || !report.value.materialUsage) return [];
      return Object.entries(report.value.materialUsage).map(([name, usage]) => ({
        name,
        usage,
      }));
    });

    // 将项目使用情况转换为表格格式
    const projectUsageList = computed(() => {
      if (!report.value || !report.value.projectUsage) return [];
      return Object.entries(report.value.projectUsage).map(([name, usage]) => ({
        name,
        usage,
      }));
    });

    // 导出Excel
    const exportToExcel = () => {
      if (!report.value) {
        ElMessage.warning(t('common.warning'));
        return;
      }

      // 创建工作簿
      const wb = XLSX.utils.book_new();

      // 1. 汇总数据sheet
      const summaryData = [
        [t('dailyReport.exportTitle')],
        [t('dailyReport.dateRange'), `${searchForm.startDate} 至 ${searchForm.endDate}`],
        [],
        [t('common.name'), t('common.amount'), t('common.description')],
        [t('dailyReport.totalInbound'), report.value.totalInbound || 0, '周期内入库总量'],
        [t('dailyReport.totalOutbound'), report.value.totalOutbound || 0, '周期内出库总量'],
        [t('dailyReport.inventoryChange'), report.value.totalStockChange || 0, '入库-出库'],
        [t('dailyReport.totalCost'), report.value.totalOutboundCost || 0, '周期内出库成本'],
        [t('dailyReport.pendingApplications'), report.value.pendingApplications || 0, '周期末待处理'],
        [t('dailyReport.approvedApplications'), report.value.approvedApplications || 0, '周期内批准数'],
        [t('dailyReport.activeProjects'), report.value.activeProjects || 0, '进行中项目'],
        [t('dailyReport.newProjects'), report.value.newProjectsToday || 0, '周期内新增'],
      ];
      const summaryWs = XLSX.utils.aoa_to_sheet(summaryData);
      XLSX.utils.book_append_sheet(wb, summaryWs, t('dailyReport.weeklyOverview'));

      // 2. 材料使用情况sheet
      const materialData = [[t('material.name'), t('common.amount')]];
      materialUsageList.value.forEach(item => {
        materialData.push([item.name, item.usage]);
      });
      const materialWs = XLSX.utils.aoa_to_sheet(materialData);
      XLSX.utils.book_append_sheet(wb, materialWs, t('dailyReport.materialUsage'));

      // 3. 项目使用情况sheet
      const projectData = [[t('project.name'), t('common.amount')]];
      projectUsageList.value.forEach(item => {
        projectData.push([item.name, item.usage]);
      });
      const projectWs = XLSX.utils.aoa_to_sheet(projectData);
      XLSX.utils.book_append_sheet(wb, projectWs, t('dailyReport.projectUsage'));

      // 生成文件名
      const fileName = `周报_${searchForm.startDate}_${searchForm.endDate}.xlsx`;

      // 下载文件
      XLSX.writeFile(wb, fileName);

      ElMessage.success(t('common.success'));
    };

    // 初始化加载本周的数据
    fetchWeeklyReport();

    return {
      t,
      report,
      loading,
      searchForm,
      materialUsageList,
      projectUsageList,
      fetchWeeklyReport,
      resetToThisWeek,
      exportToExcel,
    };
  },
};
</script>

<style scoped>
.weekly-report {
  background-color: var(--bg-color);
  padding: var(--page-padding);
}

.page-header {
  margin-bottom: 32px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-icon {
  font-size: 28px;
  color: var(--primary-color);
}

.page-description {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0;
}

.modern-card {
  border-radius: var(--border-radius-lg);
  box-shadow: var(--box-shadow-sm);
  border: none;
  overflow: hidden;
  transition: var(--transition-all);
}

.modern-card:hover {
  box-shadow: var(--box-shadow-md);
}

.search-form {
  margin-bottom: 24px;
}

.search-row {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
  justify-content: space-between;
}

.search-item {
  flex: 1;
  min-width: 250px;
}

.search-actions {
  display: flex;
  gap: 12px;
}

.modern-button {
  transition: var(--transition-all);
}

.modern-button:hover {
  transform: translateY(-1px);
}

.content-section {
  width: 100%;
}

.report-content {
  width: 100%;
}

/* 统计卡片样式 */
.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background-color: var(--background-light);
  border-radius: var(--border-radius-lg);
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  transition: var(--transition);
  box-shadow: var(--box-shadow-sm);
  min-width: 0;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--box-shadow-md);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background-color: var(--primary-color-light);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-icon .icon-lg {
  font-size: 24px;
  color: var(--primary-color);
}

.stat-content {
  flex: 1;
  min-width: 0;
}

.stat-title {
  font-size: 13px;
  color: var(--text-secondary);
  margin-bottom: 6px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.stat-desc {
  font-size: 11px;
  color: var(--text-tertiary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 表格区域样式 */
.table-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-top: 24px;
}

.table-section {
  background-color: var(--background-light);
  border-radius: var(--border-radius-lg);
  padding: 20px;
  box-shadow: var(--box-shadow-sm);
  min-width: 0;
}

.table-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-color);
}

.modern-table {
  border-radius: var(--border-radius-md);
  overflow: hidden;
  width: 100%;
}

.modern-table th {
  font-weight: 600;
  color: var(--text-secondary);
  background-color: var(--background-light) !important;
}

.modern-table td {
  color: var(--text-primary);
}

/* 无数据样式 */
.no-data {
  text-align: center;
  padding: 60px 0;
  background-color: var(--background-light);
  border-radius: var(--border-radius-lg);
}

/* 响应式设计 */
@media (max-width: 1400px) {
  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }
}

@media (max-width: 1200px) {
  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }

  .table-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }
}

@media (max-width: 768px) {
  .weekly-report {
    padding: 16px;
  }

  .page-title {
    font-size: 18px;
  }

  .search-row {
    flex-direction: column;
    align-items: stretch;
  }

  .search-item {
    min-width: 100%;
  }

  .modern-datepicker {
    width: 100%;
  }

  .search-actions {
    display: flex;
    gap: 12px;
    width: 100%;
  }

  .modern-button {
    flex: 1;
    justify-content: center;
  }

  .stat-grid {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  .stat-card {
    padding: 16px;
    gap: 12px;
  }

  .stat-icon {
    width: 44px;
    height: 44px;
  }

  .stat-icon .icon-lg {
    font-size: 22px;
  }

  .stat-value {
    font-size: 22px;
  }

  .table-section {
    padding: 16px;
  }
}
</style>
