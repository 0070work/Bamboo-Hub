<template>
  <div class="user-management">
    <!-- 顶部区域：页面标题与全局操作 -->
    <div class="header-section">
      <h1 class="page-title">{{ $t('userMgmt.title') }}</h1>
      <div class="header-actions">
        <el-button type="primary" size="default" @click="handleAdd" class="add-btn">
          <el-icon><Plus /></el-icon>
          <span>{{ $t('common.add') }}</span>
        </el-button>
        <el-button
          type="warning"
          size="default"
          @click="showResetPasswordDialog"
          class="reset-password-btn"
        >
          <el-icon><Key /></el-icon>
          <span>{{ $t('userMgmt.resetPassword') }}</span>
        </el-button>
        <el-dropdown class="export-dropdown">
          <el-button type="primary" size="default" plain class="export-btn">
            <el-icon><Download /></el-icon>
            <span>{{ $t('common.export') }}</span>
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="handleExport()">{{ $t('userMgmt.exportAll') }}</el-dropdown-item>
              <el-dropdown-item @click="showExportDialog()">{{ $t('userMgmt.exportByDate') }}</el-dropdown-item>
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
            :placeholder="$t('userMgmt.keywordPlaceholder')"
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

        <!-- 角色筛选 -->
        <el-select
          v-model="searchForm.role"
          :placeholder="$t('userMgmt.roleFilterPlaceholder')"
          size="default"
          clearable
          class="filter-select"
        >
          <el-option :label="$t('userMgmt.admin')" value="admin" />
          <el-option :label="$t('userMgmt.user')" value="user" />
        </el-select>

        <!-- 日期范围选择器 -->
        <div class="date-range-box">
          <el-date-picker
            v-model="searchForm.startDate"
            type="date"
            :placeholder="$t('userMgmt.startDatePlaceholder')"
            size="default"
            value-format="YYYY-MM-DD"
            class="date-picker"
          />
          <span class="date-separator">{{ $t('common.to') }}</span>
          <el-date-picker
            v-model="searchForm.endDate"
            type="date"
            :placeholder="$t('userMgmt.endDatePlaceholder')"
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

    <!-- 核心数据展示区：表格 -->
    <el-card class="data-card" shadow="never" v-loading="loading">
      <el-table
        :data="tableData"
        style="width: 100%"
        stripe
        border
        class="user-table"
        :empty-text="$t('common.noData')"
      >
        <!-- ID列 -->
        <el-table-column prop="id" label="ID" width="80" sortable />

        <!-- 用户名列 -->
        <el-table-column prop="username" :label="$t('userMgmt.username')" min-width="120" show-overflow-tooltip />

        <!-- 真实姓名列 -->
        <el-table-column prop="realName" :label="$t('userMgmt.realName')" min-width="120" show-overflow-tooltip />

        <!-- 角色列 -->
        <el-table-column prop="role" :label="$t('userMgmt.role')" min-width="100">
          <template #default="scope">
            <el-tag :type="scope.row.role === 'admin' ? 'primary' : 'success'" size="small">
              {{ scope.row.role === 'admin' ? $t('userMgmt.admin') : $t('userMgmt.user') }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 邮箱列 -->
        <el-table-column prop="email" :label="$t('userMgmt.email')" min-width="150" show-overflow-tooltip />

        <!-- 手机号列 -->
        <el-table-column prop="phone" :label="$t('userMgmt.phone')" min-width="120" />

        <!-- 创建时间列 -->
        <el-table-column prop="createTime" :label="$t('userMgmt.createTime')" min-width="160" sortable>
          <template #default="scope">
            {{ scope.row.createTime ? scope.row.createTime.replace('T', ' ') : '' }}
          </template>
        </el-table-column>

        <!-- 固定操作列 -->
        <el-table-column :label="$t('common.actions')" width="150" fixed="right" align="center">
          <template #default="scope">
            <div class="action-links">
              <el-button
                type="primary"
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
        <el-button type="primary" @click="handleAdd">{{ $t('userMgmt.addNow') }}</el-button>
      </el-empty>
    </el-card>

    <!-- 底部分页栏 -->
    <div class="pagination-section">
      <div class="pagination-left">
        <span class="total-text" v-html="totalText"></span>
      </div>
      <el-pagination
        v-model:current-page="pagination.currentPage"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        class="user-pagination"
      />
    </div>

    <!-- 删除确认弹窗 -->
    <el-dialog v-model="deleteDialogVisible" :title="$t('userMgmt.deleteConfirm')" width="400px" class="delete-dialog">
      <div class="delete-content">
        <el-icon class="warning-icon"><Warning /></el-icon>
        <p class="delete-message">{{ $t('userMgmt.deleteMessage') }}</p>
        <p class="delete-tip">{{ $t('userMgmt.deleteWarning') }}</p>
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
      :title="$t('userMgmt.exportByDate')"
      width="500px"
      :before-close="closeExportDialog"
      class="export-dialog"
    >
      <el-form :model="exportDateRange" class="export-form">
        <el-form-item :label="$t('userMgmt.startDate')">
          <el-date-picker
            v-model="exportDateRange.startDate"
            type="date"
            :placeholder="$t('userMgmt.startDatePlaceholder')"
            size="large"
            style="width: 100%"
            @change="onStartDateChange"
          />
        </el-form-item>
        <el-form-item :label="$t('userMgmt.timeRange')">
          <el-radio-group
            v-model="exportDateRange.rangeType"
            @change="onRangeTypeChange"
            class="range-group"
          >
            <el-radio label="custom">{{ $t('userMgmt.customEndDate') }}</el-radio>
            <el-radio label="7days">{{ $t('userMgmt.7days') }}</el-radio>
            <el-radio label="30days">{{ $t('userMgmt.30days') }}</el-radio>
            <el-radio label="90days">{{ $t('userMgmt.90days') }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item :label="$t('userMgmt.endDate')" v-if="exportDateRange.rangeType === 'custom'">
          <el-date-picker
            v-model="exportDateRange.endDate"
            type="date"
            :placeholder="$t('userMgmt.endDatePlaceholder')"
            size="large"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item :label="$t('userMgmt.endDate')" v-else>
          <el-input
            v-model="computedEndDate"
            readonly
            :placeholder="$t('userMgmt.autoEndDatePlaceholder')"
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

    <!-- 重置密码对话框 -->
    <el-dialog
      v-model="resetPasswordDialogVisible"
      :title="$t('userMgmt.resetPassword')"
      width="500px"
      :before-close="closeResetPasswordDialog"
      class="reset-password-dialog"
    >
      <el-form :model="resetPasswordForm" class="reset-password-form">
        <el-form-item :label="$t('userMgmt.selectUser')">
          <el-select
            v-model="resetPasswordForm.userId"
            :placeholder="$t('userMgmt.selectUserPlaceholder')"
            style="width: 100%"
          >
            <el-option
              v-for="user in tableData"
              :key="user.id"
              :label="user.username + ' (' + user.realName + ')'"
              :value="user.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('userMgmt.resetPasswordTo')">
          <el-input
            v-model="resetPasswordForm.newPassword"
            type="password"
            :placeholder="$t('userMgmt.newPasswordPlaceholder')"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button size="large" @click="closeResetPasswordDialog">{{ $t('common.cancel') }}</el-button>
          <el-button type="primary" size="large" @click="confirmResetPassword">{{ $t('common.confirm') }}</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue';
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
  Key,
  Warning,
} from '@element-plus/icons-vue';
import {
  getUserList,
  deleteUser,
  requestPasswordReset,
  getPendingResetRequests,
  approvePasswordReset,
} from '@/api/user';
import { exportExcelWithHeaders } from '@/utils/exportExcel';

export default {
  name: 'UserManagement',
  components: {
    Plus,
    Download,
    ArrowDown,
    Search,
    Filter,
    Refresh,
    Delete,
    Key,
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
      role: '',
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

    // 重置密码相关
    const resetPasswordDialogVisible = ref(false);
    const resetPasswordForm = reactive({
      userId: '',
      newPassword: '123456',
    });

    // 总数显示
    const totalText = computed(() => `${t('common.total')} <span class="total-number">${pagination.total}</span> ${t('common.items')}`);

    // 获取用户列表
    const fetchUserList = async () => {
      loading.value = true;
      try {
        const params = {
          page: pagination.currentPage,
          limit: pagination.pageSize,
          keyword: searchForm.keyword || undefined,
          role: searchForm.role || undefined,
          startDate: searchForm.startDate || undefined,
          endDate: searchForm.endDate || undefined,
        };

        const response = await getUserList(params);
        if (response.code === 200) {
          tableData.value = response.data.map((item) => ({ ...item, selected: false }));
          pagination.total = response.count;
        } else {
          ElMessage.error(response.msg || t('userMgmt.fetchListFailed'));
        }
      } catch {
        ElMessage.error(t('userMgmt.fetchListFailed'));
      } finally {
        loading.value = false;
      }
    };

    // 搜索
    const handleSearch = () => {
      pagination.currentPage = 1;
      fetchUserList();
    };

    // 重置
    const handleReset = () => {
      searchForm.keyword = '';
      searchForm.role = '';
      searchForm.startDate = '';
      searchForm.endDate = '';
      pagination.currentPage = 1;
      fetchUserList();
    };

    // 新增用户
    const handleAdd = () => {
      router.push('/user/add');
    };

    // 编辑用户
    const handleEdit = (row) => {
      router.push(`/user/edit/${row.id}`);
    };

    // 删除用户
    const handleDelete = (row) => {
      currentRow.value = row;
      deleteDialogVisible.value = true;
    };

    // 确认删除
    const confirmDelete = async () => {
      if (!currentRow.value) return;

      deleteLoading.value = true;
      try {
        const response = await deleteUser(currentRow.value.id);
        if (response.code === 200) {
          ElMessage.success(t('userMgmt.deleteSuccess'));
          deleteDialogVisible.value = false;
          fetchUserList();
        } else {
          ElMessage.error(response.msg || t('userMgmt.deleteFailed'));
        }
      } catch {
        ElMessage.error(t('userMgmt.deleteFailed'));
      } finally {
        deleteLoading.value = false;
        currentRow.value = null;
      }
    };

    // 分页
    const handleSizeChange = (val) => {
      pagination.pageSize = val;
      fetchUserList();
    };

    const handleCurrentChange = (val) => {
      pagination.currentPage = val;
      fetchUserList();
    };

    // 导出
    const handleExport = () => {
      if (tableData.value.length === 0) {
        ElMessage.warning(t('userMgmt.noDataToExport'));
        return;
      }

      const headers = {
        id: 'ID',
        username: t('userMgmt.username'),
        realName: t('userMgmt.realName'),
        role: t('userMgmt.role'),
        email: t('userMgmt.email'),
        phone: t('userMgmt.phone'),
        createTime: t('userMgmt.createTime'),
      };

      const exportData = tableData.value.map((item) => ({
        ...item,
        role: item.role === 'admin' ? t('userMgmt.admin') : t('userMgmt.user'),
        createTime: item.createTime ? item.createTime.replace('T', ' ') : '',
      }));

      exportExcelWithHeaders(exportData, t('userMgmt.title'), headers, 'Sheet1');
      ElMessage.success(t('userMgmt.exportSuccess'));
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
          ElMessage.warning(t('userMgmt.selectStartDate'));
          return;
        }
        exportParams.endDate = computedEndDate.value;
      } else {
        if (!exportDateRange.value.startDate || !exportDateRange.value.endDate) {
          ElMessage.warning(t('userMgmt.selectStartEndDate'));
          return;
        }
      }

      handleExport();
      exportDialogVisible.value = false;
    };

    // 显示重置密码对话框
    const showResetPasswordDialog = () => {
      resetPasswordForm.userId = '';
      resetPasswordForm.newPassword = '123456';
      resetPasswordDialogVisible.value = true;
    };

    // 关闭重置密码对话框
    const closeResetPasswordDialog = () => {
      resetPasswordDialogVisible.value = false;
    };

    // 验证密码强度
    const validatePassword = (password) => {
      const minLength = 6;
      const hasLetter = /[a-zA-Z]/.test(password);
      const hasNumber = /\d/.test(password);
      const hasSpecial = /[!@#$%^&*(),.?":{}|<>]/.test(password);

      if (password.length < minLength) {
        return { valid: false, message: t('userMgmt.passwordTooShort', { min: minLength }) };
      }
      if (!hasLetter) {
        return { valid: false, message: t('userMgmt.passwordNeedLetter') };
      }
      if (!hasNumber) {
        return { valid: false, message: t('userMgmt.passwordNeedNumber') };
      }
      if (!hasSpecial) {
        return { valid: false, message: t('userMgmt.passwordNeedSpecial') };
      }
      return { valid: true, message: '' };
    };

    // 确认重置密码
    const confirmResetPassword = async () => {
      if (!resetPasswordForm.userId) {
        ElMessage.warning(t('userMgmt.selectUserFirst'));
        return;
      }

      if (!resetPasswordForm.newPassword) {
        ElMessage.warning(t('userMgmt.inputNewPassword'));
        return;
      }

      // 验证密码强度
      const passwordCheck = validatePassword(resetPasswordForm.newPassword);
      if (!passwordCheck.valid) {
        ElMessage.warning(passwordCheck.message);
        return;
      }

      const selectedUser = tableData.value.find((user) => user.id === resetPasswordForm.userId);
      if (!selectedUser) {
        ElMessage.error(t('userMgmt.userNotExist'));
        return;
      }

      try {
        const createResponse = await requestPasswordReset({
          username: selectedUser.username,
          email: selectedUser.email,
          phone: selectedUser.phone,
        });

        if (createResponse.code === 200) {
          const listResponse = await getPendingResetRequests();
          if (listResponse.code === 200) {
            const resetRequest = listResponse.data.find(
              (req) => req.userId === selectedUser.id && req.status === 'pending',
            );
            if (resetRequest) {
              const approveResponse = await approvePasswordReset(resetRequest.id, {
                approverId: 1,
                newPassword: resetPasswordForm.newPassword,
              });
              if (approveResponse.code === 200) {
                ElMessage.success(t('userMgmt.passwordResetSuccess'));
                resetPasswordDialogVisible.value = false;
              } else {
                ElMessage.error(approveResponse.msg || t('userMgmt.passwordResetFailed'));
              }
            } else {
              ElMessage.error(t('userMgmt.noResetRequest'));
            }
          } else {
            ElMessage.error(t('userMgmt.fetchResetListFailed'));
          }
        } else {
          ElMessage.error(createResponse.msg || t('userMgmt.createResetFailed'));
        }
      } catch {
        ElMessage.error(t('userMgmt.passwordResetFailed'));
      }
    };

    onMounted(() => {
      fetchUserList();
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
      resetPasswordDialogVisible,
      resetPasswordForm,
      totalText,
      fetchUserList,
      handleSearch,
      handleReset,
      handleAdd,
      handleEdit,
      handleDelete,
      confirmDelete,
      handleSizeChange,
      handleCurrentChange,
      handleExport,
      showExportDialog,
      closeExportDialog,
      onStartDateChange,
      onRangeTypeChange,
      confirmExportByDate,
      showResetPasswordDialog,
      closeResetPasswordDialog,
      confirmResetPassword,
    };
  },
};
</script>

<style scoped>
.user-management {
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

.reset-password-btn {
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
.user-table {
  width: 100%;
}

.action-links {
  display: flex;
  justify-content: center;
  gap: 8px;
}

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

/* 重置密码对话框 */
.reset-password-dialog .el-dialog__header {
  border-bottom: 1px solid #ebeef5;
  padding: 20px;
  margin-right: 0;
}

.reset-password-form {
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
  .user-management {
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
