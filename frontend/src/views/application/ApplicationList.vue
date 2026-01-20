<template>
  <div class="application-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>耗材申请审批</span>
        </div>
      </template>
      
      <!-- 搜索条件 -->
      <el-form :inline="true" :model="searchForm" class="demo-form-inline">
        <el-form-item label="申请人">
          <el-input v-model="searchForm.applicant" placeholder="申请人"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待审批" value="待审批"></el-option>
            <el-option label="已批准" value="已批准"></el-option>
            <el-option label="已拒绝" value="已拒绝"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 申请列表 -->
      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="applicant" label="申请人"></el-table-column>
        <el-table-column prop="materialName" label="材料名称"></el-table-column>
        <el-table-column prop="quantity" label="申请数量"></el-table-column>
        <el-table-column prop="unit" label="单位"></el-table-column>
        <el-table-column prop="projectName" label="项目名称"></el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间">
          <template #default="scope">
            {{ scope.row.createTime ? scope.row.createTime.replace('T', ' ') : '' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="handleView(scope.row)">查看详情</el-button>
            <el-button 
              v-if="scope.row.status === '待审批'" 
              size="small" 
              type="primary" 
              @click="handleApprove(scope.row)"
            >
              审批
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="currentPage"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total">
      </el-pagination>
    </el-card>
    
    <!-- 审批对话框 -->
    <el-dialog v-model="dialogVisible" title="审批申请" width="500px">
      <el-form :model="approvalForm" label-width="100px">
        <el-form-item label="审批结果">
          <el-radio-group v-model="approvalForm.result">
            <el-radio label="已批准">批准</el-radio>
            <el-radio label="已拒绝">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审批意见">
          <el-input 
            v-model="approvalForm.comment" 
            type="textarea" 
            placeholder="请输入审批意见"
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button type="danger" @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitApproval">确定</el-button>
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
</style>