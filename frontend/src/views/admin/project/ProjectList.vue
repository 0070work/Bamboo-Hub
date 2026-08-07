<template>
  <div class="project-management">
    <!-- 顶部区域：页面标题与全局操作 -->
    <div class="header-section">
      <h1 class="page-title">{{ $t('project.title') }}</h1>
      <div class="header-actions">
        <el-button type="primary" size="default" @click="handleAdd" class="add-btn">
          <el-icon><Plus /></el-icon>
          <span>{{ $t('common.add') }}</span>
        </el-button>
        <el-dropdown class="export-dropdown">
          <el-button type="primary" size="default" plain class="export-btn">
            <el-icon><Download /></el-icon>
            <span>{{ $t('common.export') }}</span>
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="handleExport()">{{ $t('common.exportAll') }}</el-dropdown-item>
              <el-dropdown-item @click="showExportDialog()">{{ $t('common.exportByDate') }}</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <!-- 搜索与筛选区域 -->
    <el-card class="filter-card" shadow="never">
      <div class="filter-container">
        <!-- 搜索框 -->
        <div class="search-box">
          <el-input
            v-model="searchForm.keyword"
            :placeholder="$t('project.namePlaceholder')"
            size="default"
            clearable
            @keyup.enter="handleSearch"
            @clear="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>

        <!-- 状态筛选 -->
        <el-select
          v-model="searchForm.status"
          :placeholder="$t('project.statusPlaceholder')"
          size="default"
          clearable
          class="filter-select"
        >
          <el-option :label="$t('project.statusInProgress')" value="in_progress" />
          <el-option :label="$t('project.statusCompleted')" value="completed" />
          <el-option :label="$t('project.statusPaused')" value="paused" />
        </el-select>

        <!-- 日期范围选择器 -->
        <div class="date-range-box">
          <el-date-picker
            v-model="searchForm.startDate"
            type="date"
            :placeholder="$t('project.startDatePlaceholder')"
            size="default"
            value-format="YYYY-MM-DD"
            class="date-picker"
          />
          <span class="date-separator">{{ $t('common.to') }}</span>
          <el-date-picker
            v-model="searchForm.endDate"
            type="date"
            :placeholder="$t('project.endDatePlaceholder')"
            size="default"
            value-format="YYYY-MM-DD"
            class="date-picker"
          />
        </div>

        <!-- 操作按钮 -->
        <div class="filter-actions">
          <el-button type="primary" size="default" @click="handleSearch" class="filter-btn">
            <el-icon><Filter /></el-icon>
            <span>{{ $t('common.search') }}</span>
          </el-button>
          <el-button size="default" @click="handleReset" class="reset-btn">
            <el-icon><Refresh /></el-icon>
            <span>{{ $t('common.reset') }}</span>
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 数据操作工具栏 -->
    <div class="toolbar-section">
      <div class="toolbar-left">
        <span class="total-text"
          >{{ $t('common.total') }} <span class="total-number">{{ pagination.total }}</span> {{ $t('common.records') }}</span
        >
      </div>
    </div>

    <!-- 核心数据展示区：表格 -->
    <el-card class="data-card" shadow="never" v-loading="loading">
      <el-table
        :data="tableData"
        style="width: 100%"
        stripe
        border
        class="project-table"
        :empty-text="$t('common.noData')"
      >
        <!-- ID列 -->
        <el-table-column prop="id" :label="$t('common.id')" width="80" sortable />

        <!-- 项目名称列 -->
        <el-table-column prop="name" :label="$t('project.name')" min-width="150" show-overflow-tooltip />

        <!-- 项目描述列 -->
        <el-table-column prop="description" :label="$t('project.description')" min-width="200" show-overflow-tooltip>
          <template #default="scope">
            <span class="text-muted">{{ scope.row.description || '-' }}</span>
          </template>
        </el-table-column>

        <!-- 状态列 -->
        <el-table-column prop="status" :label="$t('project.status')" min-width="100">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 项目预算列 -->
        <el-table-column prop="budget" :label="$t('project.budget')" min-width="120" sortable>
          <template #default="scope">
            <span>{{ scope.row.budget || 0 }}</span>
          </template>
        </el-table-column>

        <!-- 实际消耗列 -->
        <el-table-column prop="actualCost" :label="$t('project.actualCost')" min-width="120" sortable>
          <template #default="scope">
            <span>{{ scope.row.actualCost || 0 }}</span>
          </template>
        </el-table-column>

        <!-- 预算状态列 -->
        <el-table-column :label="$t('project.budgetStatus')" min-width="100">
          <template #default="scope">
            <el-tag
              :type="
                scope.row.actualCost && scope.row.budget
                  ? scope.row.actualCost > scope.row.budget
                    ? 'danger'
                    : 'success'
                  : 'info'
              "
              size="small"
            >
              {{
                scope.row.actualCost && scope.row.budget
                  ? scope.row.actualCost > scope.row.budget
                    ? $t('project.overBudget')
                    : $t('project.withinBudget')
                  : $t('project.notSet')
              }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 创建时间列 -->
        <el-table-column prop="createTime" :label="$t('common.createTime')" min-width="160" sortable>
          <template #default="scope">
            {{ scope.row.createTime ? scope.row.createTime.replace('T', ' ') : '' }}
          </template>
        </el-table-column>

        <!-- 固定操作列 -->
        <el-table-column :label="$t('common.actions')" width="200" fixed="right" align="center">
          <template #default="scope">
            <div class="action-links">
              <el-button
                type="primary"
                plain
                size="small"
                @click="handleViewDetail(scope.row)"
                class="view-link"
              >
                  {{ $t('common.view') }}
              </el-button>
              <el-button
                type="warning"
                plain
                size="small"
                @click="handleEdit(scope.row)"
                class="edit-link"
              >
                  {{ $t('common.edit') }}
              </el-button>
              <el-button
                type="danger"
                plain
                size="small"
                @click="handleDelete(scope.row)"
                class="delete-link"
              >
                  {{ $t('common.delete') }}
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <el-empty
        v-if="tableData.length === 0 && !loading"
        :description="$t('common.noData')"
        class="empty-state"
      >
        <el-button type="primary" @click="handleAdd">{{ $t('common.addNow') }}</el-button>
      </el-empty>
    </el-card>

    <!-- 底部分页栏 -->
    <div class="pagination-section">
      <div class="pagination-left">
        <span class="total-text"
          >{{ $t('common.total') }} <span class="total-number">{{ pagination.total }}</span> {{ $t('common.items') }}</span
        >
      </div>
      <el-pagination
        v-model:current-page="pagination.currentPage"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        class="project-pagination"
      />
    </div>

    <!-- 删除确认弹窗 -->
    <el-dialog v-model="deleteDialogVisible" :title="$t('common.confirmDelete')" width="400px" class="delete-dialog">
      <div class="delete-content">
        <el-icon class="warning-icon"><Warning /></el-icon>
        <p class="delete-message">{{ $t('project.deleteConfirm') }}</p>
        <p class="delete-tip">{{ $t('common.actionIrreversible') }}</p>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="deleteDialogVisible = false">{{ $t('common.cancel') }}</el-button>
          <el-button type="danger" :loading="deleteLoading" @click="confirmDelete">{{ $t('common.confirm') }}</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 导出日期筛选对话框 -->
    <el-dialog
      v-model="exportDialogVisible"
      :title="$t('common.exportByDate')"
      width="500px"
      :before-close="closeExportDialog"
      class="export-dialog"
    >
      <el-form :model="exportDateRange" class="export-form">
        <el-form-item :label="$t('common.startDate')">
          <el-date-picker
            v-model="exportDateRange.startDate"
            type="date"
            :placeholder="$t('common.startDatePlaceholder')"
            size="large"
            style="width: 100%"
            @change="onStartDateChange"
          />
        </el-form-item>
        <el-form-item :label="$t('common.timeRange')">
          <el-radio-group
            v-model="exportDateRange.rangeType"
            @change="onRangeTypeChange"
            class="range-group"
          >
            <el-radio label="custom">{{ $t('common.customEndDate') }}</el-radio>
            <el-radio label="7days">{{ $t('common.days7') }}</el-radio>
            <el-radio label="30days">{{ $t('common.days30') }}</el-radio>
            <el-radio label="90days">{{ $t('common.days90') }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item :label="$t('common.endDate')" v-if="exportDateRange.rangeType === 'custom'">
          <el-date-picker
            v-model="exportDateRange.endDate"
            type="date"
            :placeholder="$t('common.endDatePlaceholder')"
            size="large"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item :label="$t('common.endDate')" v-else>
          <el-input
            v-model="computedEndDate"
            readonly
            :placeholder="$t('common.autoEndDate')"
            size="large"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button size="large" @click="closeExportDialog">{{ $t('common.cancel') }}</el-button>
          <el-button type="primary" size="large" @click="confirmExportByDate">{{ $t('common.confirm') }}</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useI18n } from 'vue-i18n';
import { ElMessage } from 'element-plus';
import {
  Plus,
  Download,
  ArrowDown,
  Search,
  Filter,
  Refresh,
  Delete,
  Warning,
} from '@element-plus/icons-vue';
import { getProjectList, deleteProject } from '@/api/project';
import { exportExcelWithHeaders } from '@/utils/exportExcel';

export default {
  name: 'ProjectManagement',
  components: {
    Plus,
    Download,
    ArrowDown,
    Search,
    Filter,
    Refresh,
    Delete,
    Warning,
  },
  setup() {
    const router = useRouter();
    const { t } = useI18n();

    // 加载状态
    const loading = ref(false);

    // 表格数据
    const tableData = ref([]);

    // 搜索表单
    const searchForm = reactive({
      keyword: '',
      status: '',
      startDate: '',
      endDate: '',
    });

    // 分页
    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0,
    });

    // 删除相关
    const deleteDialogVisible = ref(false);
    const deleteLoading = ref(false);
    const currentRow = ref(null);

    // 导出相关
    const exportDialogVisible = ref(false);
    const exportDateRange = ref({
      startDate: '',
      endDate: '',
      rangeType: 'custom',
    });
    const computedEndDate = ref('');

    // 状态中英文映射
    const statusMap = {
      in_progress: 'project.statusInProgress',
      completed: 'project.statusCompleted',
      paused: 'project.statusPaused',
      planning: 'project.statusPlanning',
    };

    // 获取状态中文文本
    const getStatusText = (status) => {
      return t(statusMap[status] || status);
    };

    // 获取状态标签类型
    const getStatusTagType = (status) => {
      switch (status) {
        case 'in_progress':
          return 'primary';
        case 'completed':
          return 'success';
        case 'paused':
          return 'warning';
        case 'planning':
          return 'info';
        default:
          return 'info';
      }
    };

    // 获取项目列表
    const fetchProjectList = async () => {
      loading.value = true;
      try {
        const params = {
          page: pagination.currentPage,
          limit: pagination.pageSize,
          name: searchForm.keyword || undefined,
          status: searchForm.status || undefined,
          startDate: searchForm.startDate || undefined,
          endDate: searchForm.endDate || undefined,
        };

        const response = await getProjectList(params);
        if (response.code === 200) {
          tableData.value = response.data.map((item) => ({ ...item, selected: false }));
          pagination.total = response.count;
        } else {
          ElMessage.error(response.msg || t('project.fetchListFailed'));
        }
      } catch {
        ElMessage.error(t('project.fetchListFailed'));
      } finally {
        loading.value = false;
      }
    };

    // 搜索
    const handleSearch = () => {
      pagination.currentPage = 1;
      fetchProjectList();
    };

    // 重置
    const handleReset = () => {
      searchForm.keyword = '';
      searchForm.status = '';
      searchForm.startDate = '';
      searchForm.endDate = '';
      pagination.currentPage = 1;
      fetchProjectList();
    };

    // 新增项目
    const handleAdd = () => {
      router.push('/project/add');
    };

    // 编辑项目
    const handleEdit = (row) => {
      router.push(`/project/edit/${row.id}`);
    };

    // 查看项目详情
    const handleViewDetail = (row) => {
      router.push(`/projects/${row.id}/detail`);
    };

    // 删除项目
    const handleDelete = (row) => {
      currentRow.value = row;
      deleteDialogVisible.value = true;
    };

    // 确认删除
    const confirmDelete = async () => {
      if (!currentRow.value) return;

      deleteLoading.value = true;
      try {
        const response = await deleteProject(currentRow.value.id);
        if (response.code === 200) {
          ElMessage.success(t('project.deleteSuccess'));
          deleteDialogVisible.value = false;
          fetchProjectList();
        } else {
          ElMessage.error(response.msg || t('project.deleteFailed'));
        }
      } catch {
        ElMessage.error(t('project.deleteFailed'));
      } finally {
        deleteLoading.value = false;
        currentRow.value = null;
      }
    };

    // 分页
    const handleSizeChange = (val) => {
      pagination.pageSize = val;
      fetchProjectList();
    };

    const handleCurrentChange = (val) => {
      pagination.currentPage = val;
      fetchProjectList();
    };

    // 导出
    const handleExport = () => {
      if (tableData.value.length === 0) {
        ElMessage.warning(t('common.noDataToExport'));
        return;
      }

      const headers = {
        id: t('common.id'),
        name: t('project.name'),
        description: t('project.description'),
        status: t('project.status'),
        budget: t('project.budget'),
        actualCost: t('project.actualCost'),
        createTime: t('common.createTime'),
      };

      const exportData = tableData.value.map((item) => ({
        ...item,
        status: getStatusText(item.status),
        createTime: item.createTime ? item.createTime.replace('T', ' ') : '',
      }));

      exportExcelWithHeaders(exportData, t('project.title'), headers, 'Sheet1');
      ElMessage.success(t('common.exportSuccess'));
    };

    // 显示导出对话框
    const showExportDialog = () => {
      exportDialogVisible.value = true;
    };

    // 关闭导出对话框
    const closeExportDialog = () => {
      exportDialogVisible.value = false;
      exportDateRange.value = { startDate: '', endDate: '', rangeType: 'custom' };
      computedEndDate.value = '';
    };

    // 日期变化
    const onStartDateChange = () => {
      if (exportDateRange.value.rangeType !== 'custom' && exportDateRange.value.startDate) {
        computeEndDate();
      }
    };

    const onRangeTypeChange = () => {
      if (exportDateRange.value.rangeType !== 'custom' && exportDateRange.value.startDate) {
        computeEndDate();
      } else {
        computedEndDate.value = '';
      }
    };

    const computeEndDate = () => {
      if (!exportDateRange.value.startDate || exportDateRange.value.rangeType === 'custom') {
        computedEndDate.value = '';
        return;
      }

      const startDate = new Date(exportDateRange.value.startDate);
      let daysToAdd = 0;

      switch (exportDateRange.value.rangeType) {
        case '7days':
          daysToAdd = 7;
          break;
        case '30days':
          daysToAdd = 30;
          break;
        case '90days':
          daysToAdd = 90;
          break;
      }

      const endDate = new Date(startDate);
      endDate.setDate(startDate.getDate() + daysToAdd);

      const year = endDate.getFullYear();
      const month = String(endDate.getMonth() + 1).padStart(2, '0');
      const day = String(endDate.getDate()).padStart(2, '0');
      computedEndDate.value = `${year}-${month}-${day}`;
    };

    // 确认按日期导出
    const confirmExportByDate = () => {
      let exportParams = { ...exportDateRange.value };

      if (exportDateRange.value.rangeType !== 'custom') {
        if (!exportDateRange.value.startDate) {
          ElMessage.warning(t('common.selectStartDate'));
          return;
        }
        exportParams.endDate = computedEndDate.value;
      } else {
        if (!exportDateRange.value.startDate || !exportDateRange.value.endDate) {
          ElMessage.warning(t('common.selectStartEndDate'));
          return;
        }
      }

      handleExport();
      exportDialogVisible.value = false;
    };

    onMounted(() => {
      fetchProjectList();
    });

    return {
      loading,
      tableData,
      searchForm,
      pagination,
      deleteDialogVisible,
      deleteLoading,
      exportDialogVisible,
      exportDateRange,
      computedEndDate,
      fetchProjectList,
      handleSearch,
      handleReset,
      handleAdd,
      handleEdit,
      handleViewDetail,
      handleDelete,
      confirmDelete,
      handleSizeChange,
      handleCurrentChange,
      getStatusText,
      getStatusTagType,
      handleExport,
      showExportDialog,
      closeExportDialog,
      onStartDateChange,
      onRangeTypeChange,
      confirmExportByDate,
    };
  },
};
</script>

<style scoped>
.project-management {
  padding: 20px;
  background-color: #fffbeb;
  min-height: 100vh;
}

/* 顶部区域 */
.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 0 4px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.add-btn {
  display: flex;
  align-items: center;
  gap: 6px;
}

.export-btn {
  display: flex;
  align-items: center;
  gap: 6px;
}

/* 筛选卡片 */
.filter-card {
  margin-bottom: 20px;
  border-radius: 8px;
}

.filter-container {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: nowrap;
  justify-content: space-between;
}

.search-box {
  flex: 1;
  min-width: 200px;
  max-width: 280px;
}

.filter-select {
  width: 120px;
}

.date-range-box {
  display: flex;
  align-items: center;
  gap: 4px;
}

.date-picker {
  width: 130px;
}

.date-separator {
  color: #909399;
  font-size: 14px;
}

.filter-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: auto;
}

.filter-btn,
.reset-btn {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 工具栏 */
.toolbar-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding: 0 4px;
}

.toolbar-left {
  display: flex;
  gap: 10px;
}

.batch-delete-btn {
  display: flex;
  align-items: center;
  gap: 4px;
}

.selected-count {
  font-weight: 600;
}

/* 数据卡片 */
.data-card {
  border-radius: 8px;
  margin-bottom: 16px;
  min-height: 400px;
}

/* 表格样式 */
.project-table {
  width: 100%;
}

.text-muted {
  color: #909399;
}

.action-links {
  display: flex;
  justify-content: center;
  gap: 8px;
}

.view-link,
.edit-link,
.delete-link {
  font-weight: 500;
}

/* 空状态 */
.empty-state {
  padding: 60px 0;
}

/* 分页栏 */
.pagination-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 4px;
  background-color: #fff;
  border-radius: 8px;
}

.pagination-left {
  font-size: 14px;
  color: #606266;
  margin-left: 1rem;
}

.total-number {
  color: #409eff;
  font-weight: 600;
}

/* 删除确认弹窗 */
.delete-dialog .el-dialog__header {
  border-bottom: none;
}

.delete-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
}

.warning-icon {
  font-size: 48px;
  color: #e6a23c;
  margin-bottom: 16px;
}

.delete-message {
  font-size: 16px;
  color: #303133;
  margin: 0 0 8px 0;
}

.delete-tip {
  font-size: 13px;
  color: #909399;
  margin: 0;
}

/* 导出对话框 */
.export-dialog .el-dialog__header {
  border-bottom: 1px solid #ebeef5;
  padding: 20px;
  margin-right: 0;
}

.export-form {
  padding: 20px 10px 0;
}

.range-group {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 12px 20px;
  border-top: 1px solid #ebeef5;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .filter-container {
    flex-wrap: wrap;
  }

  .search-box {
    width: 100%;
  }

  .filter-select,
  .date-picker {
    width: 100%;
  }

  .date-range-box {
    width: 100%;
  }
}

@media (max-width: 768px) {
  .project-management {
    padding: 12px;
  }

  .header-section {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }

  .header-actions {
    justify-content: flex-end;
  }

  .toolbar-section {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }

  .pagination-section {
    flex-direction: column;
    gap: 12px;
  }
}
</style>
