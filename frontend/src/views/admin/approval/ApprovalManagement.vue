<template>
  <div class="approval-management">
    <h1 class="page-title">
      <el-icon><CircleCheck /></el-icon>
      <span>审批管理</span>
    </h1>

    <el-card class="approval-card">
      <!-- 功能区 -->
      <div class="function-section mb-24">
        <div class="function-container">
          <el-input
            v-model="searchForm.keyword"
            :placeholder="currentType === 'application' ? '搜索申请人、材料名称、项目名称' : '搜索用户名、邮箱、手机号'"
            size="large"
            class="search-input"
            prefix-icon="Search"
          />
          <el-button
            type="primary"
            size="large"
            @click="handleSearch"
            class="search-button"
          >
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
        </div>

        <!-- 右侧筛选面板 -->
        <div class="filter-sidebar" :class="{ 'active': showAdvancedFilter }">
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
              <!-- 申请人（仅耗材申请） -->
              <el-form-item v-if="currentType === 'application'" label="申请人" class="sidebar-filter-item">
                <el-input v-model="searchForm.applicant" placeholder="请输入申请人姓名" size="small" />
              </el-form-item>
              <!-- 状态 -->
              <el-form-item label="状态" class="sidebar-filter-item">
                <el-select v-model="searchForm.status" placeholder="请选择状态" clearable size="small">
                  <el-option label="待审批" value="pending"></el-option>
                  <el-option label="已批准" value="approved"></el-option>
                  <el-option label="已拒绝" value="rejected"></el-option>
                </el-select>
              </el-form-item>
            </el-form>
          </div>
          <div class="filter-sidebar-footer">
            <el-button size="small" @click="resetFilter" class="reset-filter-btn">重置筛选</el-button>
            <el-button type="primary" size="small" @click="applyFilter">应用筛选</el-button>
          </div>
        </div>

        <!-- 遮罩层 -->
        <div v-if="showAdvancedFilter" class="filter-overlay" @click="showAdvancedFilter = false"></div>
      </div>

      <!-- 操作按钮 -->
      <div class="action-section mb-24 flex-between">
        <div class="total-count">
          共 <span class="text-primary">{{ pagination.total }}</span> 条记录
        </div>
      </div>

      <!-- 审批类型切换卡片 -->
      <div class="approval-type-cards mb-24">
        <el-row :gutter="20">
          <el-col :span="12">
            <div
              class="type-card"
              :class="{ 'active': currentType === 'application' }"
              @click="switchType('application')"
            >
              <div class="type-icon blue">
                <el-icon><Document /></el-icon>
              </div>
              <div class="type-info">
                <div class="type-name">耗材申请审批</div>
                <div class="type-count">
                  待审批: <span class="pending-num">{{ applicationPendingCount }}</span>
                  <el-badge :value="applicationPendingCount" :max="99" class="badge" v-if="applicationPendingCount > 0" />
                </div>
              </div>
              <div class="type-arrow">
                <el-icon><ArrowRight /></el-icon>
              </div>
            </div>
          </el-col>
          <el-col :span="12">
            <div
              class="type-card"
              :class="{ 'active': currentType === 'password' }"
              @click="switchType('password')"
            >
              <div class="type-icon purple">
                <el-icon><Key /></el-icon>
              </div>
              <div class="type-info">
                <div class="type-name">密码重置审批</div>
                <div class="type-count">
                  待审批: <span class="pending-num">{{ passwordPendingCount }}</span>
                  <el-badge :value="passwordPendingCount" :max="99" class="badge" v-if="passwordPendingCount > 0" />
                </div>
              </div>
              <div class="type-arrow">
                <el-icon><ArrowRight /></el-icon>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- 耗材申请表格 -->
      <el-table
        v-if="currentType === 'application'"
        :data="applicationList"
        stripe
        border
        v-loading="loading"
        class="approval-table"
      >
        <el-table-column prop="id" label="申请编号" width="100" />
        <el-table-column prop="applicant" label="申请人" width="120" />
        <el-table-column prop="materialName" label="材料名称" min-width="150" />
        <el-table-column prop="quantity" label="申请数量" width="100" align="right">
          <template #default="scope">
            {{ scope.row.quantity }} {{ scope.row.unit }}
          </template>
        </el-table-column>
        <el-table-column prop="projectName" label="项目名称" width="150" />
        <el-table-column prop="applicationTime" label="申请时间" width="160" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
            <el-button v-if="scope.row.status === 'pending'" type="primary" size="small" @click="handleApprove(scope.row)">
              审批
            </el-button>
            <el-button v-else type="info" size="small" @click="viewDetail(scope.row)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 密码重置表格 -->
      <el-table
        v-else
        :data="passwordResetList"
        stripe
        border
        v-loading="loading"
        class="approval-table"
      >
        <el-table-column prop="id" label="申请编号" width="100" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="requestTime" label="申请时间" width="160" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
            <el-button v-if="scope.row.status === 'pending'" type="primary" size="small" @click="handleApprove(scope.row)">
              审批
            </el-button>
            <el-button v-else type="info" size="small" @click="viewDetail(scope.row)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper mt-24">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.limit"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 审批对话框 -->
    <el-dialog v-model="approvalDialogVisible" title="审批操作" width="500px">
      <el-form :model="approvalForm" label-width="80px">
        <el-form-item label="审批结果">
          <el-radio-group v-model="approvalForm.result">
            <el-radio label="approved">批准</el-radio>
            <el-radio label="rejected">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审批意见">
          <el-input v-model="approvalForm.remark" type="textarea" rows="3" placeholder="请输入审批意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approvalDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitApproval">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { CircleCheck, Document, Key, Filter, Refresh, Search, Close, ArrowRight } from '@element-plus/icons-vue'
import { getApplicationList, approveApplication } from '@/api/application'
import { getPendingResetRequests, approvePasswordReset } from '@/api/user'

export default {
  name: 'ApprovalManagement',
  components: {
    CircleCheck,
    Document,
    Key,
    Filter,
    Refresh,
    // eslint-disable-next-line vue/no-unused-components
    Search,
    Close,
    ArrowRight
  },
  setup() {
    const router = useRouter()

    // 当前审批类型
    const currentType = ref('application')

    // 加载状态
    const loading = ref(false)

    // 搜索表单
    const searchForm = reactive({
      keyword: '',
      applicant: '',
      status: ''
    })

    // 显示高级筛选
    const showAdvancedFilter = ref(false)

    // 分页
    const pagination = reactive({
      page: 1,
      limit: 10,
      total: 0
    })

    // 耗材申请数据
    const applicationList = ref([])
    const applicationPendingCount = ref(0)

    // 密码重置数据
    const passwordResetList = ref([])
    const passwordPendingCount = ref(0)

    // 审批对话框
    const approvalDialogVisible = ref(false)
    const approvalForm = reactive({
      id: null,
      result: 'approved',
      remark: ''
    })

    // 切换审批类型
    const switchType = (type) => {
      currentType.value = type
      pagination.page = 1
      searchForm.keyword = ''
      searchForm.applicant = ''
      searchForm.status = ''
      fetchData()
    }

    // 获取数据
    const fetchData = async () => {
      loading.value = true
      try {
        if (currentType.value === 'application') {
          await fetchApplicationList()
        } else {
          await fetchPasswordResetList()
        }
      } finally {
        loading.value = false
      }
    }

    // 获取耗材申请列表
    const fetchApplicationList = async () => {
      try {
        const params = {
          page: pagination.page,
          limit: pagination.limit,
          keyword: searchForm.keyword,
          applicant: searchForm.applicant,
          status: searchForm.status
        }
        const response = await getApplicationList(params)
        if (response.code === 200) {
          applicationList.value = response.data || []
          pagination.total = response.count || 0
          applicationPendingCount.value = applicationList.value.filter(item => item.status === 'pending').length
        }
      } catch (error) {
        console.error('获取申请列表失败:', error)
        ElMessage.error('获取申请列表失败')
      }
    }

    // 获取密码重置列表
    const fetchPasswordResetList = async () => {
      try {
        const params = {
          page: pagination.page,
          limit: pagination.limit,
          keyword: searchForm.keyword,
          status: searchForm.status
        }
        const response = await getPendingResetRequests(params)
        if (response.code === 200) {
          passwordResetList.value = response.data || []
          pagination.total = response.count || 0
          passwordPendingCount.value = passwordResetList.value.filter(item => item.status === 'pending').length
        }
      } catch (error) {
        console.error('获取密码重置列表失败:', error)
        ElMessage.error('获取密码重置列表失败')
      }
    }

    // 获取状态标签类型
    const getStatusType = (status) => {
      const typeMap = {
        'pending': 'warning',
        'approved': 'success',
        'rejected': 'danger'
      }
      return typeMap[status] || 'info'
    }

    // 获取状态中文文本
    const getStatusText = (status) => {
      const textMap = {
        'pending': '待审批',
        'approved': '已批准',
        'rejected': '已拒绝'
      }
      return textMap[status] || status
    }

    // 搜索
    const handleSearch = () => {
      pagination.page = 1
      fetchData()
    }

    // 重置筛选
    const resetFilter = () => {
      searchForm.keyword = ''
      searchForm.applicant = ''
      searchForm.status = ''
      pagination.page = 1
      fetchData()
    }

    // 应用筛选
    const applyFilter = () => {
      showAdvancedFilter.value = false
      fetchData()
    }

    // 分页
    const handleSizeChange = (val) => {
      pagination.limit = val
      fetchData()
    }

    const handlePageChange = (val) => {
      pagination.page = val
      fetchData()
    }

    // 审批操作
    const handleApprove = (row) => {
      approvalForm.id = row.id
      approvalForm.result = 'approved'
      approvalForm.remark = ''
      approvalDialogVisible.value = true
    }

    const submitApproval = async () => {
      try {
        if (currentType.value === 'application') {
          const response = await approveApplication({
            id: approvalForm.id,
            status: approvalForm.result,
            remark: approvalForm.remark
          })
          if (response.code === 200) {
            ElMessage.success('审批成功')
            fetchApplicationList()
          }
        } else {
          const response = await approvePasswordReset({
            id: approvalForm.id,
            status: approvalForm.result,
            remark: approvalForm.remark
          })
          if (response.code === 200) {
            ElMessage.success('审批成功')
            fetchPasswordResetList()
          }
        }
        approvalDialogVisible.value = false
      } catch (error) {
        console.error('审批失败:', error)
        ElMessage.error('审批失败')
      }
    }

    // 查看详情
    const viewDetail = (row) => {
      if (currentType.value === 'application') {
        router.push(`/applications/${row.id}`)
      } else {
        router.push(`/user/password-reset-approval/${row.id}`)
      }
    }

    onMounted(() => {
      fetchData()
    })

    return {
      currentType,
      loading,
      searchForm,
      showAdvancedFilter,
      pagination,
      applicationList,
      applicationPendingCount,
      passwordResetList,
      passwordPendingCount,
      approvalDialogVisible,
      approvalForm,
      switchType,
      getStatusType,
      getStatusText,
      handleSearch,
      resetFilter,
      applyFilter,
      handleSizeChange,
      handlePageChange,
      handleApprove,
      submitApproval,
      viewDetail
    }
  }
}
</script>

<style scoped>
.approval-management {
  padding: 20px;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 24px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 24px 0;
}

.approval-card {
  border-radius: 12px;
  border: none;
}

.function-section {
  position: relative;
}

.function-container {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.search-input {
  width: 300px;
}

.filter-sidebar {
  position: fixed;
  top: 0;
  right: -320px;
  width: 320px;
  height: 100vh;
  background: white;
  box-shadow: -2px 0 8px rgba(0, 0, 0, 0.1);
  z-index: 1000;
  transition: right 0.3s ease;
  display: flex;
  flex-direction: column;
}

.filter-sidebar.active {
  right: 0;
}

.filter-sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #e5e7eb;
}

.filter-sidebar-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
}

.filter-sidebar-content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}

.filter-sidebar-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 20px;
  border-top: 1px solid #e5e7eb;
}

.filter-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 999;
}

.action-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.total-count {
  font-size: 14px;
  color: #6b7280;
}

.text-primary {
  color: #3b82f6;
  font-weight: 600;
}

/* 审批类型卡片样式 */
.approval-type-cards {
  margin-bottom: 24px;
}

.type-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 12px;
  background: white;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.type-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

.type-card.active {
  border-color: #3b82f6;
  background: linear-gradient(135deg, #eff6ff, #ffffff);
}

.type-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  font-size: 24px;
}

.type-icon.blue {
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
  color: white;
}

.type-icon.purple {
  background: linear-gradient(135deg, #8b5cf6, #7c3aed);
  color: white;
}

.type-info {
  flex: 1;
}

.type-name {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 4px;
}

.type-count {
  font-size: 14px;
  color: #6b7280;
  display: flex;
  align-items: center;
  gap: 8px;
}

.pending-num {
  color: #ef4444;
  font-weight: 600;
}

.type-arrow {
  font-size: 20px;
  color: #9ca3af;
}

.type-card.active .type-arrow {
  color: #3b82f6;
}

.approval-table {
  border-radius: 8px;
  overflow: hidden;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 24px;
}

.mt-24 {
  margin-top: 24px;
}

.mb-24 {
  margin-bottom: 24px;
}

.flex-between {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
