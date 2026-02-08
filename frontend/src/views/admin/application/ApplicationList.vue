<template>
  <div class="application-list">
    <div class="page-header">
      <h2 class="page-title">
        <el-icon class="title-icon"><Check /></el-icon>
        耗材申请审批
      </h2>
      <p class="page-description">管理和审批耗材申请，确保资源合理分配</p>
    </div>
    
    <el-card class="modern-card">
      <!-- 搜索条件 -->
      <el-form 
        :model="searchForm" 
        class="search-form"
      >
        <div class="search-row">
          <el-form-item label="申请人" class="search-item">
            <el-input 
              v-model="searchForm.applicant" 
              placeholder="请输入申请人姓名"
              size="large"
              class="modern-input"
            ></el-input>
          </el-form-item>
          <el-form-item label="状态" class="search-item">
            <el-select 
              v-model="searchForm.status" 
              placeholder="请选择状态" 
              clearable
              size="large"
              class="modern-select"
            >
              <el-option label="待审批" value="待审批"></el-option>
              <el-option label="已批准" value="已批准"></el-option>
              <el-option label="已拒绝" value="已拒绝"></el-option>
            </el-select>
          </el-form-item>
          <div class="search-actions">
            <el-button 
              @click="handleSearch"
              size="large"
              type="primary"
              class="modern-button"
            >
              <el-icon><Search /></el-icon>
              查询
            </el-button>
            <el-button 
              @click="handleReset"
              size="large"
              class="modern-button"
            >
              <el-icon><Refresh /></el-icon>
              重置
            </el-button>
          </div>
          <div class="export-section">
            <el-button 
              size="large"
              type="success"
              class="modern-button"
            >
              <el-icon><Download /></el-icon>
              导出Excel
            </el-button>
          </div>
        </div>
      </el-form>
      
      <!-- 操作按钮区域 -->
      <div class="action-section mb-24">
        <div class="total-count">
          共 <span class="text-primary">{{ total }}</span> 条记录
        </div>
        <div class="action-buttons">
          <el-button 
            size="large"
            type="primary"
            class="modern-button"
          >
            <el-icon><Plus /></el-icon>
            新增申请
          </el-button>
        </div>
      </div>
      
      <!-- 申请列表 -->
      <el-table 
        :data="tableData" 
        style="width: 100%" 
        v-loading="loading"
        class="modern-table"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="applicant" label="申请人" min-width="120" />
        <el-table-column prop="materialName" label="材料名称" min-width="150" />
        <el-table-column prop="quantity" label="申请数量" width="100" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="projectName" label="项目名称" min-width="150" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag 
              :type="getStatusTagType(scope.row.status)"
              class="status-tag"
            >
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
            <div class="action-buttons">
              <el-button 
                size="small" 
                type="primary"
                link
                @click="handleView(scope.row)"
                class="modern-button"
              >
                <el-icon><View /></el-icon>
                查看
              </el-button>
              <el-button 
                v-if="scope.row.status === '待审批' " 
                size="small" 
                type="primary"
                @click="handleApprove(scope.row)"
                class="modern-button"
              >
                <el-icon><Check /></el-icon>
                审批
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
    <el-dialog 
      v-model="dialogVisible" 
      title="审批申请" 
      width="500px"
      class="modern-dialog"
    >
      <el-form 
        :model="approvalForm" 
        label-width="100px"
        class="modern-form"
      >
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
          <el-button size="large" @click="dialogVisible = false" class="modern-button">取消</el-button>
          <el-button size="large" type="primary" @click="submitApproval" class="modern-button">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import { getApplicationList, approveApplication } from '@/api/application'

export default {
  name: 'ApplicationList',
  setup() {
    // 表格数据
    const tableData = ref([])
    const loading = ref(false)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(0)
    
    // 搜索表单
    const searchForm = reactive({
      applicant: '',
      status: ''
    })
    
    // 审批对话框
    const dialogVisible = ref(false)
    const approvalForm = reactive({
      id: null,
      result: '已批准',
      comment: ''
    })
    const currentApplication = ref(null)
    
    // 获取状态标签类型
    const getStatusTagType = (status) => {
      switch (status) {
        case '待审批':
          return ''
        case '已批准':
          return 'success'
        case '已拒绝':
          return 'danger'
        default:
          return 'info'
      }
    }
    
    // 获取申请列表
    const fetchApplicationList = async () => {
      loading.value = true
      try {
        const params = {
          page: currentPage.value,
          limit: pageSize.value,
          applicant: searchForm.applicant,
          status: searchForm.status
        }
        
        const response = await getApplicationList(params)
        if (response.code === 200) {
          tableData.value = response.data
          total.value = response.count
        } else {
          ElMessage.error(response.msg || '获取申请列表失败')
        }
      } catch (error) {
        ElMessage.error('获取申请列表失败')
      } finally {
        loading.value = false
      }
    }
    
    // 处理搜索
    const handleSearch = () => {
      currentPage.value = 1
      fetchApplicationList()
    }
    
    // 重置搜索
    const handleReset = () => {
      searchForm.applicant = ''
      searchForm.status = ''
      currentPage.value = 1
      fetchApplicationList()
    }
    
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
          confirmButtonText: '确定'
        }
      )
    }
    
    // 审批申请
    const handleApprove = (row) => {
      currentApplication.value = row
      approvalForm.id = row.id
      approvalForm.result = '已批准'
      approvalForm.comment = ''
      dialogVisible.value = true
    }
    
    // 提交审批
    const submitApproval = async () => {
      try {
        const params = {
          id: approvalForm.id,
          status: approvalForm.result,
          comment: approvalForm.comment
        }
        
        const response = await approveApplication(params)
        if (response.code === 200) {
          ElMessage.success('审批成功')
          dialogVisible.value = false
          fetchApplicationList()
        } else {
          ElMessage.error(response.msg || '审批失败')
        }
      } catch (error) {
        ElMessage.error('审批失败')
      }
    }
    
    // 分页相关
    const handleSizeChange = (val) => {
      pageSize.value = val
      currentPage.value = 1
      fetchApplicationList()
    }
    
    const handleCurrentChange = (val) => {
      currentPage.value = val
      fetchApplicationList()
    }
    
    // 初始化加载
    onMounted(() => {
      fetchApplicationList()
    })
    
    return {
      tableData,
      loading,
      currentPage,
      pageSize,
      total,
      searchForm,
      dialogVisible,
      approvalForm,
      getStatusTagType,
      handleSearch,
      handleReset,
      handleView,
      handleApprove,
      submitApproval,
      handleSizeChange,
      handleCurrentChange
    }
  }
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.demo-form-inline {
  margin-bottom: 20px;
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

.export-section {
  display: flex;
  align-items: center;
}

.action-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 0 8px;
}

.total-count {
  font-size: 14px;
  color: #64748B;
}

.total-count .text-primary {
  color: #0D9488;
  font-weight: 600;
}

.action-buttons {
  display: flex;
  gap: 12px;
}
</style>