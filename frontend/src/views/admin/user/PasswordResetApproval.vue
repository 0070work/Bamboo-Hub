<template>
  <div class="password-reset-approval">
    <div class="page-title">
      <el-icon><Key /></el-icon>
      <span>密码重置审批</span>
    </div>

    <el-card class="approval-card">
      <!-- 功能区 -->
      <div class="function-section mb-24">
        <div class="function-container">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索用户名、邮箱、手机号"
            size="large"
            class="search-input"
            prefix-icon="Search"
          />
          <el-button type="primary" size="large" @click="handleSearch" class="search-button">
            搜索
          </el-button>
          <el-button
            type="primary"
            size="large"
            plain
            class="filter-button"
            @click="showAdvancedFilter = !showAdvancedFilter"
            title="筛选"
          >
            <el-icon><Filter /></el-icon>
          </el-button>
          <el-button
            type="primary"
            size="large"
            plain
            class="reset-filter-button"
            @click="resetFilter"
            title="重置筛选"
          >
            <el-icon><Refresh /></el-icon>
          </el-button>
          <el-dropdown class="export-dropdown">
            <el-button type="primary" size="large" class="export-button">
              <el-icon><Download /></el-icon>
              <span>导出Excel</span>
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleExport()">全部导出</el-dropdown-item>
                <el-dropdown-item @click="showExportDialog()">按日期导出</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>

        <!-- 右侧筛选面板 -->
        <div class="filter-sidebar" :class="{ active: showAdvancedFilter }">
          <div class="filter-sidebar-header">
            <h3 class="filter-sidebar-title">筛选条件</h3>
            <el-button
              type="text"
              size="small"
              @click="showAdvancedFilter = false"
              class="close-button"
            >
              <el-icon><Close /></el-icon>
            </el-button>
          </div>
          <div class="filter-sidebar-content">
            <el-form :model="searchForm" class="sidebar-filter-form">
              <!-- 状态 -->
              <el-form-item label="状态" class="sidebar-filter-item">
                <el-select
                  v-model="searchForm.status"
                  placeholder="请选择状态"
                  clearable
                  size="small"
                >
                  <el-option label="待审批" value="pending"></el-option>
                  <el-option label="已批准" value="approved"></el-option>
                  <el-option label="已拒绝" value="rejected"></el-option>
                </el-select>
              </el-form-item>
            </el-form>
          </div>
          <div class="filter-sidebar-footer">
            <el-button size="small" @click="resetFilter" class="reset-filter-btn"
              >重置筛选</el-button
            >
            <el-button type="primary" size="small" @click="applyFilter">应用筛选</el-button>
          </div>
        </div>

        <!-- 遮罩层 -->
        <div
          v-if="showAdvancedFilter"
          class="filter-overlay"
          @click="showAdvancedFilter = false"
        ></div>
      </div>

      <!-- 操作按钮 -->
      <div class="action-section mb-24 flex-between">
        <div class="total-count">
          共 <span class="text-primary">{{ pagination.total }}</span> 条记录
        </div>
      </div>

      <!-- 表格数据 -->
      <el-table :data="tableData" style="width: 100%" stripe class="approval-table">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="email" label="邮箱" min-width="150" />
        <el-table-column prop="phone" label="手机号" min-width="120" />
        <el-table-column prop="requestTime" label="申请时间" width="200">
          <template #default="scope">
            {{ scope.row.requestTime ? scope.row.requestTime.replace('T', ' ') : '' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" min-width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <div class="table-actions gap-8">
              <el-button
                size="small"
                type="primary"
                link
                @click="handleApprove(scope.row)"
                class="approve-button"
                v-if="scope.row.status === 'pending'"
              >
                <el-icon><Check /></el-icon>
                <span>批准</span>
              </el-button>
              <el-button
                size="small"
                type="danger"
                link
                @click="handleReject(scope.row)"
                class="reject-button"
                v-if="scope.row.status === 'pending'"
              >
                <el-icon><Close /></el-icon>
                <span>拒绝</span>
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-section mt-24">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          class="approval-pagination"
        />
      </div>
    </el-card>

    <!-- 导出日期筛选对话框 -->
    <el-dialog
      v-model="exportDialogVisible"
      title="按日期导出"
      width="500px"
      :before-close="closeExportDialog"
      class="export-dialog"
    >
      <el-form :model="exportDateRange" class="export-form">
        <el-form-item label="起始日期">
          <el-date-picker
            v-model="exportDateRange.startDate"
            type="date"
            placeholder="选择起始日期"
            size="large"
            style="width: 100%"
            @change="onStartDateChange"
          />
        </el-form-item>
        <el-form-item label="时间范围">
          <el-radio-group
            v-model="exportDateRange.rangeType"
            @change="onRangeTypeChange"
            class="range-group"
          >
            <el-radio label="custom">自定义结束日期</el-radio>
            <el-radio label="7days">7天</el-radio>
            <el-radio label="30days">30天</el-radio>
            <el-radio label="90days">90天</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="结束日期" v-if="exportDateRange.rangeType === 'custom'">
          <el-date-picker
            v-model="exportDateRange.endDate"
            type="date"
            placeholder="选择结束日期"
            size="large"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束日期" v-else>
          <el-input
            v-model="computedEndDate"
            readonly
            placeholder="自动计算的结束日期"
            size="large"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer gap-12">
          <el-button size="large" @click="closeExportDialog">取消</el-button>
          <el-button type="primary" size="large" @click="confirmExportByDate">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { getPendingResetRequests, approvePasswordReset, rejectPasswordReset } from '@/api/user';

export default {
  name: 'PasswordResetApprovalView',
  setup() {
    const tableData = ref([]);

    const searchForm = reactive({
      keyword: '',
      status: '',
    });

    // 筛选面板
    const showAdvancedFilter = ref(false);

    // 导出对话框
    const exportDialogVisible = ref(false);
    const exportDateRange = ref({
      startDate: '',
      endDate: '',
      rangeType: 'custom',
    });
    const computedEndDate = ref('');

    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0,
    });

    // 获取状态类型
    const getStatusType = (status) => {
      switch (status) {
        case 'pending':
          return 'warning';
        case 'approved':
          return 'success';
        case 'rejected':
          return 'danger';
        default:
          return '';
      }
    };

    // 获取状态文本
    const getStatusText = (status) => {
      switch (status) {
        case 'pending':
          return '待审批';
        case 'approved':
          return '已批准';
        case 'rejected':
          return '已拒绝';
        default:
          return status;
      }
    };

    // 获取待审批列表
    const fetchPendingRequests = () => {
      const params = {
        page: pagination.currentPage,
        limit: pagination.pageSize,
        keyword: searchForm.keyword || undefined,
        status: searchForm.status || undefined,
      };

      getPendingResetRequests(params)
        .then((response) => {
          if (response.code === 200) {
            tableData.value = response.data;
            pagination.total = response.count;
          } else {
            ElMessage.error(response.msg || '获取待审批列表失败');
          }
        })
        .catch(() => {
          ElMessage.error('获取待审批列表失败');
        });
    };

    // 搜索
    const handleSearch = () => {
      pagination.currentPage = 1;
      fetchPendingRequests();
    };

    // 重置
    const handleReset = () => {
      searchForm.keyword = '';
      searchForm.status = '';
      pagination.currentPage = 1;
      fetchPendingRequests();
    };

    // 重置筛选
    const resetFilter = () => {
      searchForm.status = '';
      pagination.currentPage = 1;
      fetchPendingRequests();
    };

    // 应用筛选
    const applyFilter = () => {
      showAdvancedFilter.value = false;
      pagination.currentPage = 1;
      fetchPendingRequests();
    };

    // 显示导出对话框
    const showExportDialog = () => {
      exportDialogVisible.value = true;
    };

    // 处理导出
    const handleExport = () => {
      if (tableData.value.length === 0) {
        ElMessage.warning('暂无数据可导出');
        return;
      }
      ElMessage.success('导出功能开发中');
    };

    // 计算结束日期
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
        default:
          daysToAdd = 0;
      }

      const endDate = new Date(startDate);
      endDate.setDate(startDate.getDate() + daysToAdd);

      const year = endDate.getFullYear();
      const month = String(endDate.getMonth() + 1).padStart(2, '0');
      const day = String(endDate.getDate()).padStart(2, '0');
      computedEndDate.value = `${year}-${month}-${day}`;
    };

    // 开始日期改变
    const onStartDateChange = () => {
      if (exportDateRange.value.rangeType !== 'custom' && exportDateRange.value.startDate) {
        computeEndDate();
      }
    };

    // 范围类型改变
    const onRangeTypeChange = () => {
      if (exportDateRange.value.rangeType !== 'custom' && exportDateRange.value.startDate) {
        computeEndDate();
      } else {
        computedEndDate.value = '';
      }
    };

    // 关闭导出对话框
    const closeExportDialog = () => {
      exportDialogVisible.value = false;
    };

    // 确认导出
    const confirmExportByDate = () => {
      ElMessage.success('按日期导出功能开发中');
      exportDialogVisible.value = false;
    };

    // 批准重置
    const handleApprove = (row) => {
      ElMessageBox.confirm(`确定要批准用户 "${row.username}" 的密码重置申请吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'success',
      })
        .then(() => {
          approvePasswordReset(row.id, {
            approverId: 1, // 假设当前管理员ID为1
          })
            .then((response) => {
              if (response.code === 200) {
                ElMessage.success('批准成功');
                fetchPendingRequests();
              } else {
                ElMessage.error(response.msg || '批准失败');
              }
            })
            .catch(() => {
              ElMessage.error('批准失败');
            });
        })
        .catch(() => {
          // 取消操作
        });
    };

    // 拒绝重置
    const handleReject = (row) => {
      ElMessageBox.confirm(`确定要拒绝用户 "${row.username}" 的密码重置申请吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      })
        .then(() => {
          rejectPasswordReset(row.id, {
            approverId: 1, // 假设当前管理员ID为1
          })
            .then((response) => {
              if (response.code === 200) {
                ElMessage.success('拒绝成功');
                fetchPendingRequests();
              } else {
                ElMessage.error(response.msg || '拒绝失败');
              }
            })
            .catch(() => {
              ElMessage.error('拒绝失败');
            });
        })
        .catch(() => {
          // 取消操作
        });
    };

    // 分页相关
    const handleSizeChange = (val) => {
      pagination.pageSize = val;
      fetchPendingRequests();
    };

    const handleCurrentChange = (val) => {
      pagination.currentPage = val;
      fetchPendingRequests();
    };

    onMounted(() => {
      fetchPendingRequests();
    });

    return {
      tableData,
      searchForm,
      pagination,
      showAdvancedFilter,
      exportDialogVisible,
      exportDateRange,
      computedEndDate,
      getStatusType,
      getStatusText,
      handleSearch,
      handleReset,
      resetFilter,
      applyFilter,
      handleExport,
      showExportDialog,
      onStartDateChange,
      onRangeTypeChange,
      closeExportDialog,
      confirmExportByDate,
      handleApprove,
      handleReject,
      handleSizeChange,
      handleCurrentChange,
    };
  },
};
</script>

<style scoped>
.password-reset-approval {
  background-color: var(--bg-color);
  padding: var(--page-padding);
  min-height: 100vh;
}

.page-title {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  font-size: var(--text-xl);
  font-weight: var(--font-bold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-lg);
  padding-bottom: var(--spacing-md);
  border-bottom: 1px solid var(--border-color);
}

.approval-card {
  border-radius: var(--border-radius-lg);
  box-shadow: var(--box-shadow-sm);
  border: none;
  overflow: hidden;
  transition: var(--transition-all);
}

.approval-card:hover {
  box-shadow: var(--box-shadow-md);
}

.function-section {
  background-color: var(--bg-card);
  padding: var(--spacing-lg);
  border-radius: var(--border-radius-md);
  margin-bottom: var(--spacing-lg);
  position: sticky;
  top: 0;
  z-index: 10;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.function-container {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  flex-wrap: wrap;
  width: 100%;
  box-sizing: border-box;
}

/* 移除所有按钮的左右边距，统一使用gap控制间距 */
.search-button,
.filter-button,
.reset-filter-button,
.export-dropdown {
  margin-left: 0;
  margin-right: 0;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .function-container {
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
  }

  .search-input {
    width: 100%;
  }

  .search-button,
  .filter-button,
  .reset-filter-button,
  .export-dropdown {
    margin-top: 0;
  }
}

.search-input {
  flex: 1;
  min-width: 300px;
  border-radius: var(--border-radius-md) 0 0 var(--border-radius-md);
}

.search-input .el-input__inner:focus {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(13, 148, 136, 0.1);
}

.search-button {
  border-radius: 0 var(--border-radius-md) var(--border-radius-md) 0;
  box-shadow: none;
}

.reset-button {
  border-radius: var(--border-radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 40px;
  box-shadow: none;
  background-color: var(--danger-color) !important;
  border-color: var(--danger-color) !important;
  color: white !important;
}

.reset-button:hover {
  background-color: var(--danger-hover) !important;
  border-color: var(--danger-hover) !important;
  color: white !important;
}

.filter-button {
  border-radius: var(--border-radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 40px;
  box-shadow: none;
}

.reset-filter-button {
  border-radius: var(--border-radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 40px;
  box-shadow: none;
  background-color: var(--danger-color) !important;
  border-color: var(--danger-color) !important;
  color: white !important;
}

.reset-filter-button:hover {
  background-color: var(--danger-hover) !important;
  border-color: var(--danger-hover) !important;
  color: white !important;
}

.export-button {
  border-radius: var(--border-radius-md);
  box-shadow: none;
}

/* 统一所有按钮的基础样式 */
.search-button,
.filter-button,
.reset-filter-button,
.export-button {
  transition: all 0.3s ease;
}

.search-button:hover,
.filter-button:hover,
.reset-filter-button:hover,
.export-button:hover {
  transform: translateY(-1px);
}

.filter-button:hover,
.reset-filter-button:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
}

/* 右侧筛选面板 */
.filter-sidebar {
  position: fixed;
  top: 0;
  right: -300px;
  width: 300px;
  height: 100vh;
  background-color: #ffffff;
  border-left: 1px solid #ebeef5;
  box-shadow: -2px 0 10px rgba(0, 0, 0, 0.1);
  transition: right 0.3s ease;
  z-index: 9999;
  display: flex;
  flex-direction: column;
}

.filter-sidebar.active {
  right: 0;
}

.filter-sidebar-header {
  padding: 20px;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #f5f7fa;
}

.filter-sidebar-title {
  margin: 0;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.close-button {
  padding: 4px;
  margin-right: -8px;
}

.filter-sidebar-content {
  padding: 20px;
  flex: 1;
  overflow-y: auto;
}

.sidebar-filter-form {
  width: 100%;
}

.sidebar-filter-item {
  margin-bottom: 16px;
}

.filter-sidebar-footer {
  padding: 20px;
  border-top: 1px solid #ebeef5;
  display: flex;
  gap: 10px;
  justify-content: space-between;
  background-color: #f5f7fa;
}

.filter-sidebar-footer .el-button {
  width: 120px;
  height: 36px;
  font-size: 14px;
}

.filter-sidebar-footer .reset-filter-btn {
  background-color: var(--danger-color) !important;
  border-color: var(--danger-color) !important;
  color: white !important;
}

.filter-sidebar-footer .reset-filter-btn:hover {
  background-color: var(--danger-hover) !important;
  border-color: var(--danger-hover) !important;
  color: white !important;
}

/* 遮罩层 */
.filter-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.3);
  z-index: 9998;
  transition: opacity 0.3s ease;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .filter-sidebar {
    width: 280px;
    right: -280px;
  }
}

/* 确保主内容区域不会被侧边栏遮挡 */
.approval-card {
  position: relative;
  z-index: 1;
}

.action-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-lg);
  padding: 0 var(--spacing-lg);
}

.total-count {
  font-size: var(--text-sm);
  color: var(--text-secondary);
}

.total-count .text-primary {
  color: var(--primary-color);
  font-weight: var(--font-semibold);
}

.table-actions {
  display: flex;
  gap: var(--spacing-xs);
}

.approve-button,
.reject-button {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  transition: var(--transition-all);
  border-radius: var(--border-radius-md);
  padding: 6px 12px;
  font-size: 14px;
}

.approve-button:hover {
  color: var(--primary-color);
}

.reject-button:hover {
  color: var(--danger-color);
}

/* 表格容器样式，添加滚动条 */
.el-table {
  max-height: 600px;
  overflow-y: auto;
}

.pagination-section {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-top: var(--spacing-lg);
  padding: var(--spacing-lg);
  background-color: var(--bg-card);
  border-top: 1px solid var(--border-color);
}

.approval-pagination {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .password-reset-approval {
    padding: 16px;
  }

  .function-section {
    padding: 16px;
  }

  .action-section {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
  }

  .table-actions {
    flex-direction: column;
    gap: 4px;
  }

  .approve-button,
  .reject-button {
    justify-content: center;
  }

  .pagination-section {
    justify-content: center;
  }
}
</style>
