<template>
  <div class="application-list">
    <h1 class="page-title">
      <el-icon><Check /></el-icon>
      <span>耗材申请审批</span>
    </h1>

    <el-card class="modern-card">
      <!-- 功能区 -->
      <div class="function-section mb-24">
        <div class="function-container">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索申请人、材料名称、项目名称"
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
              <!-- 申请人 -->
              <el-form-item label="申请人" class="sidebar-filter-item">
                <el-input
                  v-model="searchForm.applicant"
                  placeholder="请输入申请人姓名"
                  size="small"
                />
              </el-form-item>

              <!-- 状态 -->
              <el-form-item label="状态" class="sidebar-filter-item">
                <el-select
                  v-model="searchForm.status"
                  placeholder="请选择状态"
                  clearable
                  size="small"
                >
                  <el-option label="待审批" value="待审批"></el-option>
                  <el-option label="已批准" value="已批准"></el-option>
                  <el-option label="已拒绝" value="已拒绝"></el-option>
                  <el-option label="已完成" value="已完成"></el-option>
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
          共 <span class="text-primary">{{ total }}</span> 条记录
        </div>
      </div>

      <!-- 申请列表 -->
      <el-table :data="tableData" style="width: 100%" v-loading="loading" class="modern-table">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="applicant" label="申请人" min-width="120" />
        <el-table-column prop="materialName" label="材料名称" min-width="150" />
        <el-table-column prop="quantity" label="申请数量" width="100" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="projectName" label="项目名称" min-width="150" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)" class="status-tag">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="180">
          <template #default="scope">
            {{ scope.row.createTime ? scope.row.createTime.replace('T', ' ') : '' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <div class="table-actions gap-8">
              <el-button
                size="small"
                type="primary"
                link
                @click="handleView(scope.row)"
                class="view-button"
              >
                <el-icon><View /></el-icon>
                <span>查看</span>
              </el-button>
              <el-button
                v-if="scope.row.status === '待审批' || scope.row.status === 'pending'"
                size="small"
                type="primary"
                link
                @click="handleApprove(scope.row)"
                class="approve-button"
              >
                <el-icon><Check /></el-icon>
                <span>审批</span>
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          class="modern-pagination"
        >
        </el-pagination>
      </div>
    </el-card>

    <!-- 审批对话框 -->
    <el-dialog v-model="dialogVisible" title="审批申请" width="500px" class="modern-dialog">
      <el-form :model="approvalForm" label-width="100px" class="modern-form">
        <el-form-item label="审批结果" class="form-item">
          <el-radio-group v-model="approvalForm.result">
            <el-radio label="已批准">批准</el-radio>
            <el-radio label="已拒绝">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审批意见" class="form-item">
          <el-input
            v-model="approvalForm.comment"
            type="textarea"
            placeholder="请输入审批意见"
            :rows="4"
            class="modern-textarea"
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button size="large" @click="dialogVisible = false" class="modern-button"
            >取消</el-button
          >
          <el-button size="large" type="primary" @click="submitApproval" class="modern-button"
            >确定</el-button
          >
        </span>
      </template>
    </el-dialog>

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

import { getApplicationList, approveApplication } from '@/api/application';

export default {
  name: 'ApplicationList',
  setup() {
    // 表格数据
    const tableData = ref([]);
    const loading = ref(false);
    const currentPage = ref(1);
    const pageSize = ref(10);
    const total = ref(0);

    // 搜索表单
    const searchForm = reactive({
      keyword: '',
      applicant: '',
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

    // 审批对话框
    const dialogVisible = ref(false);
    const approvalForm = reactive({
      id: null,
      result: '已批准',
      comment: '',
    });
    const currentApplication = ref(null);

    // 获取状态标签类型
    const getStatusTagType = (status) => {
      switch (status) {
        case '待审批':
        case 'pending':
          return 'warning';
        case '已批准':
        case 'approved':
        case '已完成':
        case 'completed':
          return 'success';
        case '已拒绝':
        case 'rejected':
          return 'danger';
        default:
          return 'info';
      }
    };

    // 获取申请列表
    const fetchApplicationList = async () => {
      loading.value = true;
      try {
        const params = {
          page: currentPage.value,
          limit: pageSize.value,
          keyword: searchForm.keyword || undefined,
          applicant: searchForm.applicant || undefined,
          status: searchForm.status || undefined,
        };

        const response = await getApplicationList(params);
        if (response.code === 200) {
          tableData.value = response.data;
          total.value = response.count;
        } else {
          ElMessage.error(response.msg || '获取申请列表失败');
        }
      } catch {
        ElMessage.error('获取申请列表失败');
      } finally {
        loading.value = false;
      }
    };

    // 处理搜索
    const handleSearch = () => {
      currentPage.value = 1;
      fetchApplicationList();
    };

    // 重置搜索
    const handleReset = () => {
      searchForm.keyword = '';
      searchForm.applicant = '';
      searchForm.status = '';
      currentPage.value = 1;
      fetchApplicationList();
    };

    // 重置筛选
    const resetFilter = () => {
      searchForm.applicant = '';
      searchForm.status = '';
      currentPage.value = 1;
      fetchApplicationList();
    };

    // 应用筛选
    const applyFilter = () => {
      showAdvancedFilter.value = false;
      currentPage.value = 1;
      fetchApplicationList();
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

    // 查看详情
    const handleView = (row) => {
      ElMessageBox.alert(
        `<strong>申请人：</strong>${row.applicant}<br/>
        <strong>材料名称：</strong>${row.materialName}<br/>
        <strong>申请数量：</strong>${row.quantity}${row.unit}<br/>
        <strong>项目名称：</strong>${row.projectName}<br/>
        <strong>申请理由：</strong>${row.reason}<br/>
        <strong>申请时间：</strong>${row.createTime}`,
        '申请详情',
        {
          dangerouslyUseHTMLString: true,
          confirmButtonText: '确定',
        },
      );
    };

    // 审批申请
    const handleApprove = (row) => {
      currentApplication.value = row;
      approvalForm.id = row.id;
      approvalForm.result = '已批准';
      approvalForm.comment = '';
      dialogVisible.value = true;
    };

    // 提交审批
    const submitApproval = async () => {
      try {
        // 将中文状态转换为后端期望的英文状态
        const statusMap = {
          已批准: 'approved',
          已拒绝: 'rejected',
        };

        const params = {
          id: approvalForm.id,
          status: statusMap[approvalForm.result] || approvalForm.result,
          remark: approvalForm.comment,
        };

        const response = await approveApplication(params);
        if (response.code === 200) {
          ElMessage.success('审批成功');
          dialogVisible.value = false;
          fetchApplicationList();
        } else {
          ElMessage.error(response.msg || '审批失败');
        }
      } catch {
        ElMessage.error('审批失败');
      }
    };

    // 分页相关
    const handleSizeChange = (val) => {
      pageSize.value = val;
      currentPage.value = 1;
      fetchApplicationList();
    };

    const handleCurrentChange = (val) => {
      currentPage.value = val;
      fetchApplicationList();
    };

    // 初始化加载
    onMounted(() => {
      fetchApplicationList();
    });

    return {
      tableData,
      loading,
      currentPage,
      pageSize,
      total,
      searchForm,
      dialogVisible,
      approvalForm,
      showAdvancedFilter,
      exportDialogVisible,
      exportDateRange,
      computedEndDate,
      getStatusTagType,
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
      handleView,
      handleApprove,
      submitApproval,
      handleSizeChange,
      handleCurrentChange,
    };
  },
};
</script>

<style scoped>
.application-list {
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

.function-section {
  background-color: var(--bg-card);
  padding: var(--spacing-lg);
  border-radius: var(--border-radius-md);
  margin-bottom: var(--spacing-lg);
}

.function-container {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  flex-wrap: wrap;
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
  width: 50%;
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

.export-dropdown {
  /* 使用function-container的gap控制间距 */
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
.modern-card {
  position: relative;
  z-index: 1;
}

.export-section {
  display: flex;
  align-items: center;
  margin-top: var(--spacing-md);
  justify-content: flex-end;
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

.action-buttons {
  display: flex;
  gap: var(--spacing-sm);
}

.table-actions {
  display: flex;
  gap: var(--spacing-xs);
}

.gap-8 {
  gap: 8px;
}

.view-button,
.approve-button {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  transition: var(--transition-all);
  border-radius: var(--border-radius-md);
  padding: 6px 12px;
  font-size: 14px;
}

.view-button:hover {
  color: var(--primary-color);
}

.approve-button:hover {
  color: var(--primary-color);
}

/* 表格容器样式，添加滚动条 */
.el-table {
  max-height: 600px;
  overflow-y: auto;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-top: var(--spacing-lg);
  padding: var(--spacing-lg);
  background-color: var(--bg-card);
  border-top: 1px solid var(--border-color);
}

.modern-pagination {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .application-list {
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

  .view-button,
  .approve-button {
    justify-content: center;
  }

  .pagination-container {
    justify-content: center;
  }
}
</style>
