<template>
  <div class="password-approval">
    <!-- 顶部区域：页面标题 -->
    <div class="header-section">
      <h1 class="page-title">{{ $t('passwordApproval.title') }}</h1>
    </div>

    <el-card class="approval-card" shadow="never">
      <!-- 搜索与筛选区域 -->
      <el-card class="filter-card" shadow="never">
        <div class="filter-container">
          <!-- 关键词搜索 -->
          <div class="search-box">
            <el-input
              v-model="searchForm.keyword"
              :placeholder="$t('passwordApproval.searchPlaceholder')"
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
            :placeholder="$t('passwordApproval.approvalStatus')"
            size="default"
            clearable
            class="filter-select"
          >
            <el-option :label="$t('application.statusPending')" value="pending" />
            <el-option :label="$t('application.statusApproved')" value="approved" />
            <el-option :label="$t('application.statusRejected')" value="rejected" />
          </el-select>

          <!-- 日期范围 -->
          <div class="date-range-box">
            <el-date-picker
              v-model="searchForm.startDate"
              type="date"
              :placeholder="$t('common.startDate')"
              size="default"
              value-format="YYYY-MM-DD"
              class="date-picker"
            />
            <span class="date-separator">{{ $t('common.to') }}</span>
            <el-date-picker
              v-model="searchForm.endDate"
              type="date"
              :placeholder="$t('common.endDate')"
              size="default"
              value-format="YYYY-MM-DD"
              class="date-picker"
            />
          </div>

          <!-- 操作按钮 -->
          <div class="filter-actions">
            <el-button type="primary" size="default" @click="handleSearch" class="filter-btn">
              <el-icon><Filter /></el-icon>
              <span>{{ $t('common.filter') }}</span>
            </el-button>
            <el-button size="default" @click="resetFilter" class="reset-btn">
              <el-icon><Refresh /></el-icon>
              <span>{{ $t('common.reset') }}</span>
            </el-button>
          </div>
        </div>
      </el-card>

      <!-- 数据操作工具栏 -->
      <div class="toolbar-section">
        <div class="toolbar-left">
          <span class="total-text">
            {{ $t('common.totalCount', { count: pagination.total }) }}
          </span>
          <el-badge
            :value="pendingCount"
            :max="99"
            type="danger"
            v-if="pendingCount > 0"
            class="pending-badge"
          >
            <span class="pending-text">{{ $t('application.statusPending') }}</span>
          </el-badge>
        </div>
      </div>

      <!-- 密码重置表格 -->
      <el-table
        :data="passwordResetList"
        stripe
        border
        v-loading="loading"
        class="approval-table"
        :empty-text="$t('common.noData')"
      >
        <!-- ID列 -->
        <el-table-column prop="id" :label="$t('common.id')" width="80" sortable />

        <!-- 用户名列 -->
        <el-table-column prop="username" :label="$t('common.username')" width="120" />

        <!-- 邮箱列 -->
        <el-table-column prop="email" :label="$t('common.email')" min-width="180" show-overflow-tooltip />

        <!-- 手机号列 -->
        <el-table-column prop="phone" :label="$t('common.phone')" width="130" />

        <!-- 申请时间列 -->
        <el-table-column prop="requestTime" :label="$t('application.applyTime')" width="160" sortable>
          <template #default="scope">
            {{ scope.row.requestTime ? scope.row.requestTime.replace('T', ' ') : '' }}
          </template>
        </el-table-column>

        <!-- 状态列 -->
        <el-table-column prop="status" :label="$t('common.status')" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 固定操作列 -->
        <el-table-column :label="$t('common.actions')" width="150" fixed="right" align="center">
          <template #default="scope">
            <div class="action-links">
              <el-button
                type="info"
                plain
                size="small"
                class="action-link"
                @click="viewDetail(scope.row)"
              >
                {{ $t('application.view') }}
              </el-button>
              <el-button
                v-if="scope.row.status === 'pending'"
                type="primary"
                plain
                size="small"
                class="action-link"
                @click="handleApprove(scope.row)"
              >
                {{ $t('common.pass') }}
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <el-empty
        v-if="passwordResetList.length === 0 && !loading"
        :description="$t('common.noData')"
        class="empty-state"
      />

      <!-- 底部分页栏 -->
      <div class="pagination-section">
        <div class="pagination-left">
          <span class="total-text">
            {{ $t('common.totalCount', { count: pagination.total }) }}
          </span>
        </div>
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.limit"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
          class="approval-pagination"
        />
      </div>
    </el-card>

    <!-- 审批对话框 -->
    <el-dialog
      v-model="approvalDialogVisible"
      :title="$t('passwordApproval.title')"
      width="500px"
      class="approval-dialog"
    >
      <el-form :model="approvalForm" label-width="80px" class="approval-form">
        <el-form-item :label="$t('passwordApproval.approveResult')">
          <el-radio-group v-model="approvalForm.result">
            <el-radio label="approved">{{ $t('common.approve') }}</el-radio>
            <el-radio label="rejected">{{ $t('common.reject') }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item :label="$t('passwordApproval.approveComment')">
          <el-input
            v-model="approvalForm.remark"
            type="textarea"
            :rows="3"
            :placeholder="$t('passwordApproval.approveComment')"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="approvalDialogVisible = false">{{ $t('common.cancel') }}</el-button>
          <el-button type="primary" @click="submitApproval">{{ $t('common.confirm') }}</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog v-model="detailDialogVisible" :title="$t('passwordApproval.detailTitle')" width="600px" class="detail-dialog">
      <el-descriptions :column="1" border v-if="currentDetail" class="detail-descriptions">
        <el-descriptions-item :label="$t('passwordApproval.requestId')">{{ currentDetail.id }}</el-descriptions-item>
        <el-descriptions-item :label="$t('common.username')">{{ currentDetail.username }}</el-descriptions-item>
        <el-descriptions-item :label="$t('common.email')">{{ currentDetail.email }}</el-descriptions-item>
        <el-descriptions-item :label="$t('common.phone')">{{ currentDetail.phone }}</el-descriptions-item>
        <el-descriptions-item :label="$t('application.applyTime')">{{
          currentDetail.requestTime
        }}</el-descriptions-item>
        <el-descriptions-item :label="$t('common.status')">
          <el-tag :type="getStatusType(currentDetail.status)" size="small">
            {{ getStatusText(currentDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item :label="$t('passwordApproval.requestReason')" v-if="currentDetail.reason">
          {{ currentDetail.reason }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="detailDialogVisible = false">{{ $t('common.close') }}</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue';
import { useI18n } from 'vue-i18n';
import { ElMessage } from 'element-plus';
import { Key, Filter, Refresh, Search } from '@element-plus/icons-vue';
import { getPendingResetRequests, approvePasswordReset, rejectPasswordReset } from '@/api/user';

export default {
  name: 'PasswordApproval',
  components: {
    Key,
    Filter,
    Refresh,
    Search,
  },
  setup() {
    const { t } = useI18n();
    // 加载状态
    const loading = ref(false);

    // 数据列表
    const passwordResetList = ref([]);
    const pendingCount = ref(0);

    // 搜索表单
    const searchForm = reactive({
      keyword: '',
      status: '',
      startDate: '',
      endDate: '',
    });

    // 分页
    const pagination = reactive({
      page: 1,
      limit: 10,
      total: 0,
    });

    // 审批对话框
    const approvalDialogVisible = ref(false);
    const approvalForm = reactive({
      id: null,
      result: 'approved',
      remark: '',
    });

    // 查看详情对话框
    const detailDialogVisible = ref(false);
    const currentDetail = ref(null);

    // 获取密码重置列表
    const fetchPasswordResetList = async () => {
      loading.value = true;
      try {
        const params = {
          page: pagination.page,
          limit: pagination.limit,
          keyword: searchForm.keyword || undefined,
          status: searchForm.status || undefined,
          startDate: searchForm.startDate || undefined,
          endDate: searchForm.endDate || undefined,
        };
        const response = await getPendingResetRequests(params);
        if (response.code === 200) {
          passwordResetList.value = response.data || [];
          pagination.total = response.count || 0;
          pendingCount.value = passwordResetList.value.filter(
            (item) => item.status === 'pending',
          ).length;
        } else {
          ElMessage.error(response.msg || t('passwordApproval.fetchFailed'));
        }
      } catch (error) {
        console.error(t('passwordApproval.fetchFailed'), error);
        ElMessage.error(t('passwordApproval.fetchFailedNetwork'));
      } finally {
        loading.value = false;
      }
    };

    // 获取状态标签类型
    const getStatusType = (status) => {
      const typeMap = {
        pending: 'warning',
        approved: 'success',
        rejected: 'danger',
        待审批: 'warning',
        已批准: 'success',
        已拒绝: 'danger',
      };
      return typeMap[status] || 'info';
    };

    // 获取状态中文文本
    const getStatusText = (status) => {
      const textMap = {
        pending: t('application.statusPending'),
        approved: t('application.statusApproved'),
        rejected: t('application.statusRejected'),
      };
      return textMap[status] || status;
    };

    // 搜索和筛选
    const handleSearch = () => {
      pagination.page = 1;
      fetchPasswordResetList();
    };

    const resetFilter = () => {
      searchForm.keyword = '';
      searchForm.status = '';
      searchForm.startDate = '';
      searchForm.endDate = '';
      pagination.page = 1;
      fetchPasswordResetList();
      ElMessage.success(t('passwordApproval.filterReset'));
    };

    // 分页
    const handleSizeChange = (val) => {
      pagination.limit = val;
      fetchPasswordResetList();
    };

    const handlePageChange = (val) => {
      pagination.page = val;
      fetchPasswordResetList();
    };

    // 审批操作
    const handleApprove = (row) => {
      approvalForm.id = row.id;
      approvalForm.result = 'approved';
      approvalForm.remark = '';
      approvalDialogVisible.value = true;
    };

    const submitApproval = async () => {
      try {
        let response;
        if (approvalForm.result === 'approved') {
          response = await approvePasswordReset(approvalForm.id, {
            remark: approvalForm.remark,
          });
        } else {
          response = await rejectPasswordReset(approvalForm.id, {
            remark: approvalForm.remark,
          });
        }
        if (response.code === 200) {
          ElMessage.success(t('passwordApproval.approveSuccess'));
          fetchPasswordResetList();
          approvalDialogVisible.value = false;
        } else {
          ElMessage.error(response.msg || t('passwordApproval.approveFailed'));
        }
      } catch (error) {
        console.error(t('passwordApproval.approveFailed'), error);
        ElMessage.error(t('passwordApproval.approveFailed'));
      }
    };

    // 查看详情
    const viewDetail = (row) => {
      currentDetail.value = { ...row };
      detailDialogVisible.value = true;
    };

    onMounted(() => {
      fetchPasswordResetList();
    });

    return {
      loading,
      passwordResetList,
      pendingCount,
      searchForm,
      pagination,
      handleSearch,
      resetFilter,
      handleSizeChange,
      handlePageChange,
      getStatusType,
      getStatusText,
      approvalDialogVisible,
      approvalForm,
      handleApprove,
      submitApproval,
      detailDialogVisible,
      currentDetail,
      viewDetail,
    };
  },
};
</script>

<style scoped>
.password-approval {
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

/* 审批卡片 */
.approval-card {
  border-radius: 8px;
}

/* 筛选卡片 */
.filter-card {
  margin-bottom: 20px;
  border-radius: 8px;
}

.filter-container {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  justify-content: flex-start;
}

.search-box {
  flex: 1;
  min-width: 180px;
  max-width: 240px;
}

.filter-select {
  width: 120px;
  min-width: 120px;
}

.date-range-box {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.date-picker {
  width: 140px;
}

.date-separator {
  color: #909399;
  font-size: 14px;
  white-space: nowrap;
}

.filter-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: auto;
  flex-shrink: 0;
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
  align-items: center;
}

.total-text {
  font-size: 14px;
  color: #606266;
}

.total-number {
  color: #409eff;
  font-weight: 600;
}

.pending-text {
  font-size: 14px;
  color: #606266;
}

/* 表格样式 */
.approval-table {
  width: 100%;
  border-radius: 8px;
  overflow: hidden;
}

.action-links {
  display: flex;
  justify-content: center;
  gap: 8px;
}

.action-link {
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
  margin-top: 16px;
}

.pagination-left {
  font-size: 14px;
  color: #606266;
  margin-left: 1rem;
}

/* 弹窗样式 */
.approval-dialog .el-dialog__header,
.detail-dialog .el-dialog__header {
  border-bottom: 1px solid #ebeef5;
  padding: 20px;
  margin-right: 0;
}

.approval-dialog .el-dialog__title,
.detail-dialog .el-dialog__title {
  font-weight: 600;
  font-size: 18px;
}

.approval-form,
.detail-descriptions {
  padding: 20px 10px 0;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 12px 20px;
  border-top: 1px solid #ebeef5;
}

/* 响应式设计 */
@media (max-width: 1400px) {
  .filter-container {
    gap: 10px;
  }

  .search-box {
    min-width: 160px;
    max-width: 200px;
  }

  .date-picker {
    width: 130px;
  }
}

@media (max-width: 1200px) {
  .filter-container {
    flex-direction: row;
    flex-wrap: wrap;
    align-items: stretch;
    gap: 12px;
  }

  .search-box {
    flex: 1 1 200px;
    max-width: none;
    min-width: 160px;
  }

  .filter-select {
    flex: 0 0 120px;
    width: 120px;
  }

  .date-range-box {
    flex: 1 1 300px;
    min-width: 280px;
  }

  .filter-actions {
    margin-left: 0;
    justify-content: flex-end;
    flex: 1 1 auto;
  }

  .date-picker {
    width: 100%;
  }
}

@media (max-width: 768px) {
  .filter-container {
    flex-direction: column;
    align-items: stretch;
  }

  .search-box,
  .filter-select,
  .date-range-box {
    flex: 1 1 100%;
    width: 100%;
    min-width: auto;
  }

  .filter-actions {
    justify-content: center;
    width: 100%;
  }

  .password-approval {
    padding: 12px;
  }

  .header-section {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }

  .toolbar-section {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }

  .toolbar-left {
    flex-wrap: wrap;
  }

  .pagination-section {
    flex-direction: column;
    gap: 12px;
  }
}
</style>
