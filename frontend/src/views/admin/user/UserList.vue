<template>
  <div class="user-management">
    <!-- 顶部区域：页面标题与全局操作 -->
    <div class="header-section">
      <h1 class="page-title">用户管理</h1>
      <div class="header-actions">
        <el-button type="primary" size="default" @click="handleAdd" class="add-btn">
          <el-icon><Plus /></el-icon>
          <span>新增用户</span>
        </el-button>
        <el-button
          type="warning"
          size="default"
          @click="showResetPasswordDialog"
          class="reset-password-btn"
        >
          <el-icon><Key /></el-icon>
          <span>重置密码</span>
        </el-button>
        <el-dropdown class="export-dropdown">
          <el-button type="primary" size="default" plain class="export-btn">
            <el-icon><Download /></el-icon>
            <span>导出</span>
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
    </div>

    <!-- 搜索与筛选区域 -->
    <el-card class="filter-card" shadow="never">
      <div class="filter-container">
        <!-- 搜索框 -->
        <div class="search-box">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索用户名、真实姓名或邮箱"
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
          placeholder="用户角色"
          size="default"
          clearable
          class="filter-select"
        >
          <el-option label="管理员" value="admin" />
          <el-option label="普通用户" value="user" />
        </el-select>

        <!-- 日期范围选择器 -->
        <div class="date-range-box">
          <el-date-picker
            v-model="searchForm.startDate"
            type="date"
            placeholder="开始日期"
            size="default"
            value-format="YYYY-MM-DD"
            class="date-picker"
          />
          <span class="date-separator">至</span>
          <el-date-picker
            v-model="searchForm.endDate"
            type="date"
            placeholder="结束日期"
            size="default"
            value-format="YYYY-MM-DD"
            class="date-picker"
          />
        </div>

        <!-- 操作按钮 -->
        <div class="filter-actions">
          <el-button type="primary" size="default" @click="handleSearch" class="filter-btn">
            <el-icon><Filter /></el-icon>
            <span>筛选</span>
          </el-button>
          <el-button size="default" @click="handleReset" class="reset-btn">
            <el-icon><Refresh /></el-icon>
            <span>重置</span>
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 数据操作工具栏 -->
    <div class="toolbar-section">
      <div class="toolbar-left">
        <el-button
          type="danger"
          size="default"
          :disabled="selectedRows.length === 0"
          @click="handleBatchDelete"
          class="batch-delete-btn"
        >
          <el-icon><Delete /></el-icon>
          <span>批量删除</span>
          <span v-if="selectedRows.length > 0" class="selected-count"
            >({{ selectedRows.length }})</span
          >
        </el-button>
      </div>
    </div>

    <!-- 核心数据展示区：表格 -->
    <el-card class="data-card" shadow="never" v-loading="loading">
      <el-table
        :data="tableData"
        style="width: 100%"
        stripe
        border
        @selection-change="handleSelectionChange"
        class="user-table"
        empty-text="暂无数据"
      >
        <!-- 多选框列（第一列，带全选功能） -->
        <el-table-column
          type="selection"
          width="55"
          align="center"
          fixed="left"
          reserve-selection
        />

        <!-- 序号列 -->
        <el-table-column type="index" label="序号" width="60" align="center" />

        <!-- ID列 -->
        <el-table-column prop="id" label="ID" width="80" sortable />

        <!-- 用户名列 -->
        <el-table-column prop="username" label="用户名" min-width="120" show-overflow-tooltip />

        <!-- 真实姓名列 -->
        <el-table-column prop="realName" label="真实姓名" min-width="120" show-overflow-tooltip />

        <!-- 角色列 -->
        <el-table-column prop="role" label="角色" min-width="100">
          <template #default="scope">
            <el-tag :type="scope.row.role === 'admin' ? 'primary' : 'success'" size="small">
              {{ scope.row.role === 'admin' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 邮箱列 -->
        <el-table-column prop="email" label="邮箱" min-width="150" show-overflow-tooltip />

        <!-- 手机号列 -->
        <el-table-column prop="phone" label="手机号" min-width="120" />

        <!-- 创建时间列 -->
        <el-table-column prop="createTime" label="创建时间" min-width="160" sortable>
          <template #default="scope">
            {{ scope.row.createTime ? scope.row.createTime.replace('T', ' ') : '' }}
          </template>
        </el-table-column>

        <!-- 固定操作列 -->
        <el-table-column label="操作" width="150" fixed="right" align="center">
          <template #default="scope">
            <div class="action-links">
              <el-button
                type="primary"
                plain
                size="small"
                @click="handleEdit(scope.row)"
                class="edit-link"
              >
                编辑
              </el-button>
              <el-button
                type="danger"
                plain
                size="small"
                @click="handleDelete(scope.row)"
                class="delete-link"
              >
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <el-empty
        v-if="tableData.length === 0 && !loading"
        description="暂无数据"
        class="empty-state"
      >
        <el-button type="primary" @click="handleAdd">立即新增</el-button>
      </el-empty>
    </el-card>

    <!-- 底部分页栏 -->
    <div class="pagination-section">
      <div class="pagination-left">
        <span class="total-text"
          >共 <span class="total-number">{{ pagination.total }}</span> 条</span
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
        class="user-pagination"
      />
    </div>

    <!-- 删除确认弹窗 -->
    <el-dialog v-model="deleteDialogVisible" title="确认删除" width="400px" class="delete-dialog">
      <div class="delete-content">
        <el-icon class="warning-icon"><Warning /></el-icon>
        <p class="delete-message">确定要删除该用户吗？</p>
        <p class="delete-tip">此操作不可恢复</p>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="deleteDialogVisible = false">取消</el-button>
          <el-button type="danger" :loading="deleteLoading" @click="confirmDelete">确定</el-button>
        </div>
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
        <div class="dialog-footer">
          <el-button size="large" @click="closeExportDialog">取消</el-button>
          <el-button type="primary" size="large" @click="confirmExportByDate">确定</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 重置密码对话框 -->
    <el-dialog
      v-model="resetPasswordDialogVisible"
      title="重置密码"
      width="500px"
      :before-close="closeResetPasswordDialog"
      class="reset-password-dialog"
    >
      <el-form :model="resetPasswordForm" class="reset-password-form">
        <el-form-item label="选择用户">
          <el-select
            v-model="resetPasswordForm.userId"
            placeholder="请选择用户"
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
        <el-form-item label="重置密码为">
          <el-input
            v-model="resetPasswordForm.newPassword"
            type="password"
            placeholder="请输入新密码"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button size="large" @click="closeResetPasswordDialog">取消</el-button>
          <el-button type="primary" size="large" @click="confirmResetPassword">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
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

    // 加载状态
    const loading = ref(false);

    // 表格数据
    const tableData = ref([]);

    // 选中的行
    const selectedRows = ref([]);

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

    // 获取用户列表
    const fetchUserList = async () => {
      loading.value = true;
      try {
        const params = {
          page: pagination.currentPage,
          limit: pagination.pageSize,
          keyword: searchForm.keyword || undefined,
          role: searchForm.role || undefined,
        };

        const response = await getUserList(params);
        if (response.code === 200) {
          tableData.value = response.data.map((item) => ({ ...item, selected: false }));
          pagination.total = response.count;
        } else {
          ElMessage.error(response.msg || '获取用户列表失败');
        }
      } catch (error) {
        ElMessage.error('获取用户列表失败');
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

    // 多选变化
    const handleSelectionChange = (selection) => {
      selectedRows.value = selection;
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
          ElMessage.success('删除成功');
          deleteDialogVisible.value = false;
          fetchUserList();
        } else {
          ElMessage.error(response.msg || '删除失败');
        }
      } catch (error) {
        ElMessage.error('删除失败');
      } finally {
        deleteLoading.value = false;
        currentRow.value = null;
      }
    };

    // 批量删除
    const handleBatchDelete = () => {
      if (selectedRows.value.length === 0) return;

      ElMessageBox.confirm(
        `确定要删除选中的 ${selectedRows.value.length} 个用户吗？`,
        '批量删除确认',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
        },
      )
        .then(async () => {
          try {
            const ids = selectedRows.value.map((row) => row.id);
            for (const id of ids) {
              await deleteUser(id);
            }
            ElMessage.success('批量删除成功');
            selectedRows.value = [];
            fetchUserList();
          } catch (error) {
            ElMessage.error('批量删除失败');
          }
        })
        .catch(() => {});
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
        ElMessage.warning('暂无数据可导出');
        return;
      }

      const headers = {
        id: 'ID',
        username: '用户名',
        realName: '真实姓名',
        role: '角色',
        email: '邮箱',
        phone: '手机号',
        createTime: '创建时间',
      };

      const exportData = tableData.value.map((item) => ({
        ...item,
        role: item.role === 'admin' ? '管理员' : '普通用户',
        createTime: item.createTime ? item.createTime.replace('T', ' ') : '',
      }));

      exportExcelWithHeaders(exportData, '用户列表', headers, 'Sheet1');
      ElMessage.success('导出成功');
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
          ElMessage.warning('请选择起始日期');
          return;
        }
        exportParams.endDate = computedEndDate.value;
      } else {
        if (!exportDateRange.value.startDate || !exportDateRange.value.endDate) {
          ElMessage.warning('请选择起始日期和结束日期');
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
        return { valid: false, message: `密码长度至少${minLength}位` };
      }
      if (!hasLetter) {
        return { valid: false, message: '密码必须包含字母' };
      }
      if (!hasNumber) {
        return { valid: false, message: '密码必须包含数字' };
      }
      if (!hasSpecial) {
        return { valid: false, message: '密码必须包含特殊字符' };
      }
      return { valid: true, message: '' };
    };

    // 确认重置密码
    const confirmResetPassword = async () => {
      if (!resetPasswordForm.userId) {
        ElMessage.warning('请选择用户');
        return;
      }

      if (!resetPasswordForm.newPassword) {
        ElMessage.warning('请输入新密码');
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
        ElMessage.error('用户不存在');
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
              });
              if (approveResponse.code === 200) {
                ElMessage.success('密码重置成功');
                resetPasswordDialogVisible.value = false;
              } else {
                ElMessage.error(approveResponse.msg || '密码重置失败');
              }
            } else {
              ElMessage.error('未找到密码重置申请');
            }
          } else {
            ElMessage.error('获取重置申请列表失败');
          }
        } else {
          ElMessage.error(createResponse.msg || '创建重置申请失败');
        }
      } catch (error) {
        ElMessage.error('密码重置失败');
      }
    };

    onMounted(() => {
      fetchUserList();
    });

    return {
      loading,
      tableData,
      selectedRows,
      searchForm,
      pagination,
      deleteDialogVisible,
      deleteLoading,
      exportDialogVisible,
      exportDateRange,
      computedEndDate,
      resetPasswordDialogVisible,
      resetPasswordForm,
      fetchUserList,
      handleSearch,
      handleReset,
      handleSelectionChange,
      handleAdd,
      handleEdit,
      handleDelete,
      confirmDelete,
      handleBatchDelete,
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
