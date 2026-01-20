<template>
  <div class="project-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>项目管理</span>
          <el-button type="primary" @click="handleAdd">新增项目</el-button>
        </div>
      </template>
      
      <!-- 搜索条件 -->
      <el-form :inline="true" :model="searchForm" class="demo-form-inline">
        <el-form-item label="项目名称">
          <el-input v-model="searchForm.name" placeholder="项目名称"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="进行中" value="进行中"></el-option>
            <el-option label="已完成" value="已完成"></el-option>
            <el-option label="已暂停" value="已暂停"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 项目列表 -->
      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="name" label="项目名称"></el-table-column>
        <el-table-column prop="description" label="项目描述"></el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="budget" label="项目预算(kg)" width="120">
          <template #default="scope">
            {{ scope.row.budget || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="actualCost" label="实际消耗(kg)" width="120">
          <template #default="scope">
            {{ scope.row.actualCost || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="预算状态" width="100">
          <template #default="scope">
            <el-tag
              :type="scope.row.actualCost && scope.row.budget ? (scope.row.actualCost > scope.row.budget ? 'danger' : 'success') : 'info'"
              effect="dark"
            >
              {{ scope.row.actualCost && scope.row.budget ? (scope.row.actualCost > scope.row.budget ? '超预算' : '预算内') : '未设置' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间"></el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="scope">
            <el-button size="small" @click="handleViewDetail(scope.row)">详情</el-button>
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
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
import { getProjectList, deleteProject } from '@/api/project'

export default {
  name: 'ProjectList',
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
      name: '',
      status: ''
    })
    
    // 获取状态标签类型
    const getStatusTagType = (status) => {
      switch (status) {
        case '进行中':
          return 'primary'
        case '已完成':
          return 'success'
        case '已暂停':
          return 'warning'
        default:
          return 'info'
      }
    }
    
    // 获取项目列表
    const fetchProjectList = async () => {
      loading.value = true
      try {
        const params = {
          page: currentPage.value,
          limit: pageSize.value,
          name: searchForm.name,
          status: searchForm.status
        }
        
        const response = await getProjectList(params)
        if (response.code === 200) {
          tableData.value = response.data
          total.value = response.count
        } else {
          ElMessage.error(response.msg || '获取项目列表失败')
        }
      } catch (error) {
        ElMessage.error('获取项目列表失败')
      } finally {
        loading.value = false
      }
    }
    
    // 处理搜索
    const handleSearch = () => {
      currentPage.value = 1
      fetchProjectList()
    }
    
    // 重置搜索
    const handleReset = () => {
      searchForm.name = ''
      searchForm.status = ''
      currentPage.value = 1
      fetchProjectList()
    }
    
    // 新增项目
    const handleAdd = () => {
      // 跳转到新增页面
      router.push('/project/add')
    }
    
    // 编辑项目
    const handleEdit = (row) => {
      // 跳转到编辑页面
      router.push(`/project/edit/${row.id}`)
    }
    
    // 查看项目详情
    const handleViewDetail = (row) => {
      router.push(`/projects/${row.id}/detail`)
    }
    
    // 删除项目
    const handleDelete = (row) => {
      ElMessageBox.confirm('确定要删除该项目吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const response = await deleteProject(row.id)
          if (response.code === 200) {
            ElMessage.success('删除成功')
            fetchProjectList()
          } else {
            ElMessage.error(response.msg || '删除失败')
          }
        } catch (error) {
          ElMessage.error('删除失败')
        }
      }).catch(() => {
        // 取消删除
      })
    }
    
    // 分页相关
    const handleSizeChange = (val) => {
      pageSize.value = val
      currentPage.value = 1
      fetchProjectList()
    }
    
    const handleCurrentChange = (val) => {
      currentPage.value = val
      fetchProjectList()
    }
    
    // 初始化加载
    onMounted(() => {
      fetchProjectList()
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
      handleEdit,
      handleViewDetail,
      handleDelete,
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