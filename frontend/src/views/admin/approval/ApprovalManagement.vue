<template>
  <div class="approval-management">
    <!-- 顶部区域：页面标题 -->
    <div class="header-section">
      <h1 class="page-title">审批管理</h1>
    </div>

    <el-card class="approval-card" shadow="never">
      <!-- 审批类型 Tabs -->
      <el-tabs v-model="currentType" type="border-card" class="approval-tabs">
        <!-- 耗材申请审批标签页 -->
        <el-tab-pane name="application">
          <template #label>
            <span class="tab-label">
              <el-icon><Document /></el-icon>
              耗材申请审批
              <el-badge
                :value="applicationPendingCount"
                :max="99"
                class="tab-badge"
                v-if="applicationPendingCount > 0"
              />
            </span>
          </template>

          <!-- 耗材申请内容 -->
          <div class="tab-content">
            <!-- 搜索与筛选区域 -->
            <el-card class="filter-card" shadow="never">
              <div class="filter-container">
                <!-- 材料名称搜索 -->
                <div class="search-box">
                  <el-input
                    v-model="applicationSearchForm.materialName"
                    placeholder="搜索材料名称"
                    size="default"
                    clearable
                    @keyup.enter="handleApplicationSearch"
                    @clear="handleApplicationSearch"
                  >
                    <template #prefix>
                      <el-icon><Search /></el-icon>
                    </template>
                  </el-input>
                </div>

                <!-- 项目名称搜索 -->
                <div class="search-box">
                  <el-input
                    v-model="applicationSearchForm.projectName"
                    placeholder="搜索项目名称"
                    size="default"
                    clearable
                    @keyup.enter="handleApplicationSearch"
                    @clear="handleApplicationSearch"
                  >
                    <template #prefix>
                      <el-icon><Search /></el-icon>
                    </template>
                  </el-input>
                </div>

                <!-- 状态筛选 -->
                <el-select
                  v-model="applicationSearchForm.status"
                  placeholder="审批状态"
                  size="default"
                  clearable
                  class="filter-select"
                >
                  <el-option label="待审批" value="pending" />
                  <el-option label="已批准" value="approved" />
                  <el-option label="已拒绝" value="rejected" />
                </el-select>

                <!-- 操作按钮 -->
                <div class="filter-actions">
                  <el-button
                    type="primary"
                    size="default"
                    @click="handleApplicationSearch"
                    class="filter-btn"
                  >
                    <el-icon><Filter /></el-icon>
                    <span>筛选</span>
                  </el-button>
                  <el-button size="default" @click="resetApplicationFilter" class="reset-btn">
                    <el-icon><Refresh /></el-icon>
                    <span>重置</span>
                  </el-button>
                </div>
              </div>
            </el-card>

            <!-- 数据操作工具栏 -->
            <div class="toolbar-section">
              <div class="toolbar-left">
                <span class="total-text">
                  共 <span class="total-number">{{ applicationPagination.total }}</span> 条记录
                </span>
              </div>
            </div>

            <!-- 耗材申请表格 -->
            <el-table
              :data="applicationList"
              stripe
              border
              v-loading="applicationLoading"
              @selection-change="handleApplicationSelectionChange"
              class="approval-table"
              empty-text="暂无数据"
            >
              <!-- 多选框列 -->
              <el-table-column
                type="selection"
                width="55"
                align="center"
                fixed="left"
                reserve-selection
              />

              <!-- 序号列 -->
              <el-table-column type="index" label="序号" width="60" align="center" fixed="left" />

              <!-- ID列 -->
              <el-table-column prop="id" label="ID" width="80" sortable />

              <!-- 申请人列 -->
              <el-table-column prop="applicant" label="申请人" width="120" />

              <!-- 材料名称列 -->
              <el-table-column
                prop="materialName"
                label="材料名称"
                min-width="150"
                show-overflow-tooltip
              />

              <!-- 申请数量列 -->
              <el-table-column prop="quantity" label="申请数量" width="100" align="right">
                <template #default="scope">
                  {{ scope.row.quantity }} {{ scope.row.unit }}
                </template>
              </el-table-column>

              <!-- 项目名称列 -->
              <el-table-column
                prop="projectName"
                label="项目名称"
                width="150"
                show-overflow-tooltip
              />

              <!-- 申请时间列 -->
              <el-table-column prop="createTime" label="申请时间" width="160" sortable>
                <template #default="scope">
                  {{ scope.row.createTime ? scope.row.createTime.replace('T', ' ') : '' }}
                </template>
              </el-table-column>

              <!-- 状态列 -->
              <el-table-column prop="status" label="状态" width="100" align="center">
                <template #default="scope">
                  <el-tag :type="getStatusType(scope.row.status)" size="small">
                    {{ getStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>

              <!-- 固定操作列 -->
              <el-table-column label="操作" width="120" fixed="right" align="center">
                <template #default="scope">
                  <div class="action-links">
                    <el-button
                      v-if="scope.row.status === 'pending'"
                      type="primary"
                      plain
                      size="small"
                      class="action-link"
                      @click="handleApprove(scope.row, 'application')"
                    >
                      审批
                    </el-button>
                    <el-button
                      v-else
                      type="info"
                      plain
                      size="small"
                      class="action-link"
                      @click="viewDetail(scope.row, 'application')"
                    >
                      查看
                    </el-button>
                  </div>
                </template>
              </el-table-column>
            </el-table>

            <!-- 空状态 -->
            <el-empty
              v-if="applicationList.length === 0 && !applicationLoading"
              description="暂无数据"
              class="empty-state"
            />

            <!-- 底部分页栏 -->
            <div class="pagination-section">
              <div class="pagination-left">
                <span class="total-text">
                  共 <span class="total-number">{{ applicationPagination.total }}</span> 条
                </span>
              </div>
              <el-pagination
                v-model:current-page="applicationPagination.page"
                v-model:page-size="applicationPagination.limit"
                :page-sizes="[10, 20, 50, 100]"
                :total="applicationPagination.total"
                layout="sizes, prev, pager, next, jumper"
                @size-change="handleApplicationSizeChange"
                @current-change="handleApplicationPageChange"
                class="approval-pagination"
              />
            </div>
          </div>
        </el-tab-pane>

        <!-- 密码重置审批标签页 -->
        <el-tab-pane name="password">
          <template #label>
            <span class="tab-label">
              <el-icon><Key /></el-icon>
              密码重置审批
              <el-badge
                :value="passwordPendingCount"
                :max="99"
                class="tab-badge"
                v-if="passwordPendingCount > 0"
              />
            </span>
          </template>

          <!-- 密码重置内容 -->
          <div class="tab-content">
            <!-- 搜索与筛选区域 -->
            <el-card class="filter-card" shadow="never">
              <div class="filter-container">
                <!-- 用户名搜索 -->
                <div class="search-box">
                  <el-input
                    v-model="passwordSearchForm.username"
                    placeholder="搜索用户名"
                    size="default"
                    clearable
                    @keyup.enter="handlePasswordSearch"
                    @clear="handlePasswordSearch"
                  >
                    <template #prefix>
                      <el-icon><Search /></el-icon>
                    </template>
                  </el-input>
                </div>

                <!-- 操作按钮 -->
                <div class="filter-actions">
                  <el-button
                    type="primary"
                    size="default"
                    @click="handlePasswordSearch"
                    class="filter-btn"
                  >
                    <el-icon><Filter /></el-icon>
                    <span>筛选</span>
                  </el-button>
                  <el-button size="default" @click="resetPasswordFilter" class="reset-btn">
                    <el-icon><Refresh /></el-icon>
                    <span>重置</span>
                  </el-button>
                </div>
              </div>
            </el-card>

            <!-- 数据操作工具栏 -->
            <div class="toolbar-section">
              <div class="toolbar-left">
                <span class="total-text">
                  共 <span class="total-number">{{ passwordPagination.total }}</span> 条记录
                </span>
              </div>
            </div>

            <!-- 密码重置表格 -->
            <el-table
              :data="passwordResetList"
              stripe
              border
              v-loading="passwordLoading"
              @selection-change="handlePasswordSelectionChange"
              class="approval-table"
              empty-text="暂无数据"
            >
              <!-- 多选框列 -->
              <el-table-column
                type="selection"
                width="55"
                align="center"
                fixed="left"
                reserve-selection
              />

              <!-- 序号列 -->
              <el-table-column type="index" label="序号" width="60" align="center" fixed="left" />

              <!-- ID列 -->
              <el-table-column prop="id" label="ID" width="80" sortable />

              <!-- 用户名列 -->
              <el-table-column prop="username" label="用户名" width="120" />

              <!-- 邮箱列 -->
              <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />

              <!-- 手机号列 -->
              <el-table-column prop="phone" label="手机号" width="130" />

              <!-- 申请时间列 -->
              <el-table-column prop="requestTime" label="申请时间" width="160" sortable>
                <template #default="scope">
                  {{ scope.row.requestTime ? scope.row.requestTime.replace('T', ' ') : '' }}
                </template>
              </el-table-column>

              <!-- 状态列 -->
              <el-table-column prop="status" label="状态" width="100" align="center">
                <template #default="scope">
                  <el-tag :type="getStatusType(scope.row.status)" size="small">
                    {{ getStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>

              <!-- 固定操作列 -->
              <el-table-column label="操作" width="120" fixed="right" align="center">
                <template #default="scope">
                  <div class="action-links">
                    <el-button
                      v-if="scope.row.status === 'pending'"
                      type="primary"
                      plain
                      size="small"
                      class="action-link"
                      @click="handleApprove(scope.row, 'password')"
                    >
                      审批
                    </el-button>
                    <el-button
                      v-else
                      type="info"
                      plain
                      size="small"
                      class="action-link"
                      @click="viewDetail(scope.row, 'password')"
                    >
                      查看
                    </el-button>
                  </div>
                </template>
              </el-table-column>
            </el-table>

            <!-- 空状态 -->
            <el-empty
              v-if="passwordResetList.length === 0 && !passwordLoading"
              description="暂无数据"
              class="empty-state"
            />

            <!-- 底部分页栏 -->
            <div class="pagination-section">
              <div class="pagination-left">
                <span class="total-text">
                  共 <span class="total-number">{{ passwordPagination.total }}</span> 条
                </span>
              </div>
              <el-pagination
                v-model:current-page="passwordPagination.page"
                v-model:page-size="passwordPagination.limit"
                :page-sizes="[10, 20, 50, 100]"
                :total="passwordPagination.total"
                layout="sizes, prev, pager, next, jumper"
                @size-change="handlePasswordSizeChange"
                @current-change="handlePasswordPageChange"
                class="approval-pagination"
              />
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 审批对话框 -->
    <el-dialog
      v-model="approvalDialogVisible"
      title="审批操作"
      width="500px"
      class="approval-dialog"
    >
      <el-form :model="approvalForm" label-width="80px" class="approval-form">
        <el-form-item label="审批结果">
          <el-radio-group v-model="approvalForm.result">
            <el-radio label="approved">批准</el-radio>
            <el-radio label="rejected">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审批意见">
          <el-input
            v-model="approvalForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入审批意见"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="approvalDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitApproval">确定</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="申请详情" width="600px" class="detail-dialog">
      <el-descriptions :column="1" border v-if="currentDetail" class="detail-descriptions">
        <el-descriptions-item label="申请编号">{{ currentDetail.id }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{
          currentDetail.applicant || currentDetail.username
        }}</el-descriptions-item>
        <el-descriptions-item label="申请类型">{{
          currentDetail.materialName ? '耗材申请' : '密码重置'
        }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{
          currentDetail.createTime || currentDetail.requestTime
        }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentDetail.status)" size="small">
            {{ getStatusText(currentDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="材料名称" v-if="currentDetail.materialName">{{
          currentDetail.materialName
        }}</el-descriptions-item>
        <el-descriptions-item label="申请数量" v-if="currentDetail.quantity"
          >{{ currentDetail.quantity }} {{ currentDetail.unit }}</el-descriptions-item
        >
        <el-descriptions-item label="项目名称" v-if="currentDetail.projectName">{{
          currentDetail.projectName
        }}</el-descriptions-item>
        <el-descriptions-item label="邮箱" v-if="currentDetail.email">{{
          currentDetail.email
        }}</el-descriptions-item>
        <el-descriptions-item label="手机号" v-if="currentDetail.phone">{{
          currentDetail.phone
        }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { CircleCheck, Document, Key, Filter, Refresh, Search } from '@element-plus/icons-vue';
import { getApplicationList, approveApplication } from '@/api/application';
import { getPendingResetRequests, approvePasswordReset, rejectPasswordReset } from '@/api/user';

export default {
  name: 'ApprovalManagement',
  components: {
    CircleCheck,
    Document,
    Key,
    Filter,
    Refresh,
    Search,
  },
  setup() {
    // 当前审批类型
    const currentType = ref('application');

    // 耗材申请数据
    const applicationLoading = ref(false);
    const applicationList = ref([]);
    const applicationPendingCount = ref(0);
    const applicationSelectedRows = ref([]);
    const applicationSearchForm = reactive({
      materialName: '',
      projectName: '',
      status: '',
    });
    const applicationPagination = reactive({
      page: 1,
      limit: 10,
      total: 0,
    });

    // 密码重置数据
    const passwordLoading = ref(false);
    const passwordResetList = ref([]);
    const passwordPendingCount = ref(0);
    const passwordSelectedRows = ref([]);
    const passwordSearchForm = reactive({
      username: '',
    });
    const passwordPagination = reactive({
      page: 1,
      limit: 10,
      total: 0,
    });

    // 审批对话框
    const approvalDialogVisible = ref(false);
    const approvalForm = reactive({
      id: null,
      type: '',
      result: 'approved',
      remark: '',
    });

    // 查看详情对话框
    const detailDialogVisible = ref(false);
    const currentDetail = ref(null);

    // 获取耗材申请列表
    const fetchApplicationList = async () => {
      applicationLoading.value = true;
      try {
        const params = {
          page: applicationPagination.page,
          limit: applicationPagination.limit,
          status: applicationSearchForm.status || undefined,
        };
        const response = await getApplicationList(params);
        if (response.code === 200) {
          applicationList.value = response.data || [];
          applicationPagination.total = response.count || 0;
          applicationPendingCount.value = applicationList.value.filter(
            (item) => item.status === 'pending',
          ).length;
        }
      } catch (error) {
        console.error('获取申请列表失败:', error);
        ElMessage.error('获取申请列表失败');
      } finally {
        applicationLoading.value = false;
      }
    };

    // 获取密码重置列表
    const fetchPasswordResetList = async () => {
      passwordLoading.value = true;
      try {
        const params = {
          page: passwordPagination.page,
          limit: passwordPagination.limit,
        };
        const response = await getPendingResetRequests(params);
        if (response.code === 200) {
          passwordResetList.value = response.data || [];
          passwordPagination.total = response.count || 0;
          passwordPendingCount.value = passwordResetList.value.filter(
            (item) => item.status === 'pending',
          ).length;
        }
      } catch (error) {
        console.error('获取密码重置列表失败:', error);
        ElMessage.error('获取密码重置列表失败');
      } finally {
        passwordLoading.value = false;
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
        pending: '待审批',
        approved: '已批准',
        rejected: '已拒绝',
      };
      return textMap[status] || status;
    };

    // 耗材申请搜索和筛选
    const handleApplicationSearch = () => {
      applicationPagination.page = 1;
      fetchApplicationList();
    };

    const resetApplicationFilter = () => {
      applicationSearchForm.materialName = '';
      applicationSearchForm.projectName = '';
      applicationSearchForm.status = '';
      applicationPagination.page = 1;
      fetchApplicationList();
    };

    // 密码重置搜索和筛选
    const handlePasswordSearch = () => {
      passwordPagination.page = 1;
      fetchPasswordResetList();
    };

    const resetPasswordFilter = () => {
      passwordSearchForm.username = '';
      passwordPagination.page = 1;
      fetchPasswordResetList();
    };

    // 多选变化
    const handleApplicationSelectionChange = (selection) => {
      applicationSelectedRows.value = selection;
    };

    const handlePasswordSelectionChange = (selection) => {
      passwordSelectedRows.value = selection;
    };

    // 分页
    const handleApplicationSizeChange = (val) => {
      applicationPagination.limit = val;
      fetchApplicationList();
    };

    const handleApplicationPageChange = (val) => {
      applicationPagination.page = val;
      fetchApplicationList();
    };

    const handlePasswordSizeChange = (val) => {
      passwordPagination.limit = val;
      fetchPasswordResetList();
    };

    const handlePasswordPageChange = (val) => {
      passwordPagination.page = val;
      fetchPasswordResetList();
    };

    // 审批操作
    const handleApprove = (row, type) => {
      approvalForm.id = row.id;
      approvalForm.type = type;
      approvalForm.result = 'approved';
      approvalForm.remark = '';
      approvalDialogVisible.value = true;
    };

    const submitApproval = async () => {
      try {
        if (approvalForm.type === 'application') {
          const response = await approveApplication({
            id: approvalForm.id,
            status: approvalForm.result,
            remark: approvalForm.remark,
          });
          if (response.code === 200) {
            ElMessage.success('审批成功');
            fetchApplicationList();
          }
        } else {
          // 密码重置审批 - 根据状态调用不同的API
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
            ElMessage.success('审批成功');
            fetchPasswordResetList();
          }
        }
        approvalDialogVisible.value = false;
      } catch (error) {
        console.error('审批失败:', error);
        ElMessage.error('审批失败');
      }
    };

    // 查看详情
    const viewDetail = (row, type) => {
      currentDetail.value = { ...row, type };
      detailDialogVisible.value = true;
    };

    onMounted(() => {
      fetchApplicationList();
      fetchPasswordResetList();
    });

    return {
      currentType,
      // 耗材申请
      applicationLoading,
      applicationList,
      applicationPendingCount,
      applicationSelectedRows,
      applicationSearchForm,
      applicationPagination,
      handleApplicationSearch,
      resetApplicationFilter,
      handleApplicationSelectionChange,
      handleApplicationSizeChange,
      handleApplicationPageChange,
      // 密码重置
      passwordLoading,
      passwordResetList,
      passwordPendingCount,
      passwordSelectedRows,
      passwordSearchForm,
      passwordPagination,
      handlePasswordSearch,
      resetPasswordFilter,
      handlePasswordSelectionChange,
      handlePasswordSizeChange,
      handlePasswordPageChange,
      // 通用
      getStatusType,
      getStatusText,
      approvalDialogVisible,
      approvalForm,
      handleApprove,
      submitApproval,
      viewDetail,
      // 查看详情
      detailDialogVisible,
      currentDetail,
    };
  },
};
</script>

<style scoped>
.approval-management {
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

.approval-tabs {
  border-radius: 8px;
  overflow: hidden;
}

.approval-tabs :deep(.el-tabs__header) {
  margin-bottom: 0;
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 6px;
}

.tab-badge {
  margin-left: 4px;
}

.tab-content {
  padding: 20px;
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

.filter-input {
  width: 120px;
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

.total-text {
  font-size: 14px;
  color: #606266;
}

.total-number {
  color: #409eff;
  font-weight: 600;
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
@media (max-width: 1200px) {
  .filter-container {
    flex-direction: column;
    align-items: stretch;
  }

  .search-box {
    width: 100%;
    max-width: none;
  }

  .filter-input,
  .filter-select,
  .date-picker {
    width: 100%;
  }

  .date-range-box {
    width: 100%;
  }

  .filter-actions {
    margin-left: 0;
    justify-content: flex-end;
  }
}

@media (max-width: 768px) {
  .approval-management {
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

  .tab-content {
    padding: 12px;
  }
}
</style>
