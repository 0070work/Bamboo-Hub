<template>
  <div class="my-application-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的耗材申请</span>
          <el-button type="primary" @click="handleAdd">申请耗材</el-button>
        </div>
      </template>
      
      <!-- 搜索条件 -->
      <el-form :inline="true" :model="searchForm" class="demo-form-inline">
        <el-form-item label="材料名称">
          <el-input v-model="searchForm.materialName" placeholder="材料名称"></el-input>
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
        <el-table-column prop="materialName" label="材料名称"></el-table-column>
        <el-table-column prop="quantity" label="申请数量"></el-table-column>
        <el-table-column prop="unit" label="单位"></el-table-column>
        <el-table-column prop="projectName" label="项目名称"></el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="comment" label="审批意见"></el-table-column>
        <el-table-column prop="createTime" label="申请时间"></el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button size="small" @click="handleView(scope.row)">查看详情</el-button>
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
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyApplicationList } from '@/api/application'

export default {
  name: 'MyApplicationList',
  setup() {
    const router = useRouter()
    
    // 表格数据
    const tableData = ref([])
    const loading = ref(false)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(0)
    
    // 搜索表单
    const searchForm = reactive({
      materialName: '',
      status: ''
    })
    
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
    
    // 获取我的申请列表
    const fetchMyApplicationList = async () => {
      loading.value = true
      try {
        const params = {
          page: currentPage.value,
          limit: pageSize.value,
          materialName: searchForm.materialName,
          status: searchForm.status
        }
        
        const response = await getMyApplicationList(params)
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
      fetchMyApplicationList()
    }
    
    // 重置搜索
    const handleReset = () => {
      searchForm.materialName = ''
      searchForm.status = ''
      currentPage.value = 1
      fetchMyApplicationList()
    }
    
    // 申请耗材
    const handleAdd = () => {
      router.push('/application/add')
    }
    
    // 查看详情
    const handleView = (row) => {
      ElMessageBox.alert(
        `<strong>材料名称：</strong>${row.materialName}<br/>
        <strong>申请数量：</strong>${row.quantity}${row.unit}<br/>
        <strong>项目名称：</strong>${row.projectName}<br/>
        <strong>申请理由：</strong>${row.reason}<br/>
        <strong>状态：</strong>${row.status}<br/>
        <strong>审批意见：</strong>${row.comment || '无'}<br/>
        <strong>申请时间：</strong>${row.createTime}`,
        '申请详情',
        {
          dangerouslyUseHTMLString: true,
          confirmButtonText: '确定'
        }
      )
    }
    
    // 分页相关
    const handleSizeChange = (val) => {
      pageSize.value = val
      currentPage.value = 1
      fetchMyApplicationList()
    }
    
    const handleCurrentChange = (val) => {
      currentPage.value = val
      fetchMyApplicationList()
    }
    
    // 初始化加载
    onMounted(() => {
      fetchMyApplicationList()
    })
    
    return {
      tableData,
      loading,
      currentPage,
      pageSize,
      total,
      searchForm,
      getStatusTagType,
      handleSearch,
      handleReset,
      handleAdd,
      handleView,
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