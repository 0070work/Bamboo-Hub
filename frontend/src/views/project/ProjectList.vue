<template>
  <div class="project-list">
    <div class="page-title">
      <el-icon><OfficeBuilding /></el-icon>
      <span>项目管理</span>
    </div>
    
    <el-card class="project-card">
      <!-- 搜索条件 -->
      <div class="search-section mb-24">
        <el-form :model="searchForm" class="search-form">
          <div class="search-row">
            <el-form-item label="项目名称" class="search-item">
              <el-input 
                v-model="searchForm.name" 
                placeholder="项目名称" 
                size="large"
                class="search-input"
              />
            </el-form-item>
            <el-form-item label="状态" class="search-item">
              <el-select 
                v-model="searchForm.status" 
                placeholder="请选择状态" 
                clearable
                size="large"
                class="search-select"
              >
                <el-option label="进行中" value="进行中"></el-option>
                <el-option label="已完成" value="已完成"></el-option>
                <el-option label="已暂停" value="已暂停"></el-option>
              </el-select>
            </el-form-item>
            <div class="search-actions">
              <el-button 
                type="primary" 
                size="large" 
                @click="handleSearch"
                class="search-button"
              >
                <el-icon><Search /></el-icon>
                <span>搜索</span>
              </el-button>
              <el-button 
                size="large" 
                @click="handleReset"
                class="reset-button"
              >
                <el-icon><Refresh /></el-icon>
                <span>重置</span>
              </el-button>
            </div>
            <div class="export-section">
              <el-button 
                type="success" 
                size="large"
                class="export-button"
              >
                <el-icon><Download /></el-icon>
                <span>导出Excel</span>
              </el-button>
            </div>
          </div>
        </el-form>
      </div>
      
      <!-- 操作按钮区域 -->
      <div class="action-section mb-24">
        <div class="total-count">
          共 <span class="text-primary">{{ total }}</span> 个项目
        </div>
        <div class="action-buttons">
          <el-button 
            type="primary" 
            size="large" 
            @click="handleAdd"
            class="add-button"
          >
            <el-icon><Plus /></el-icon>
            <span>新增项目</span>
          </el-button>
        </div>
      </div>
      
      <!-- 项目列表 -->
      <el-table 
        :data="tableData" 
        style="width: 100%" 
        v-loading="loading"
        stripe
        class="project-table"
        :row-class-name="tableRowClassName"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="项目名称" min-width="150" />
        <el-table-column prop="description" label="项目描述" min-width="200">
          <template #default="scope">
            <span class="description-text">{{ scope.row.description || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag 
              :type="getStatusTagType(scope.row.status)"
              class="status-tag"
            >{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="budget" label="项目预算(kg)" width="120">
          <template #default="scope">
            <span class="budget-text">{{ scope.row.budget || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="actualCost" label="实际消耗(kg)" width="120">
          <template #default="scope">
            <span class="actual-cost-text">{{ scope.row.actualCost || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="预算状态" width="100">
          <template #default="scope">
            <el-tag
              :type="scope.row.actualCost && scope.row.budget ? (scope.row.actualCost > scope.row.budget ? 'danger' : 'success') : 'info'"
              class="budget-status-tag"
            >
              {{ scope.row.actualCost && scope.row.budget ? (scope.row.actualCost > scope.row.budget ? '超预算' : '预算内') : '未设置' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="180">
          <template #default="scope">
            {{ scope.row.createTime ? scope.row.createTime.replace('T', ' ') : '' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <div class="table-actions">
              <el-button 
                size="small" 
                type="primary" 
                link 
                @click="handleViewDetail(scope.row)"
                class="detail-button"
              >
                <el-icon><View /></el-icon>
                <span>详情</span>
              </el-button>
              <el-button 
                size="small" 
                type="warning" 
                link 
                @click="handleEdit(scope.row)"
                class="edit-button"
              >
                <el-icon><Edit /></el-icon>
                <span>编辑</span>
              </el-button>
              <el-button 
                size="small" 
                type="danger" 
                link 
                @click="handleDelete(scope.row)"
                class="delete-button"
              >
                <el-icon><Delete /></el-icon>
                <span>删除</span>
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-section mt-24">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          class="project-pagination"
        >
        </el-pagination>
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getProjectList, deleteProject } from '@/api/project'
import { 
  OfficeBuilding, 
  Plus, 
  Search, 
  Refresh, 
  View, 
  Edit, 
  Delete 
} from '@element-plus/icons-vue'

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
    
    // 表格行样式
    const tableRowClassName = ({ rowIndex }) => {
      return rowIndex % 2 === 0 ? 'table-row-even' : 'table-row-odd'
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
      router.push('/project/add')
    }
    
    // 编辑项目
    const handleEdit = (row) => {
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
      tableRowClassName,
      handleSearch,
      handleReset,
      handleAdd,
      handleEdit,
      handleViewDetail,
      handleDelete,
      handleSizeChange,
      handleCurrentChange,
      OfficeBuilding,
      Plus,
      Search,
      Refresh,
      View,
      Edit,
      Delete
    }
  }
}
</script>

<style scoped>
.project-list {
  background-color: var(--bg-color);
  padding: var(--page-padding);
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

.project-card {
  border-radius: var(--border-radius-lg);
  box-shadow: var(--box-shadow-sm);
  border: none;
  overflow: hidden;
  transition: var(--transition-all);
}

.project-card:hover {
  box-shadow: var(--box-shadow-md);
}

.action-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-lg);
  background-color: var(--bg-card);
  border-bottom: 1px solid var(--border-color);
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

.add-button {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
}

.search-section {
  padding: var(--spacing-lg);
  background-color: var(--bg-card);
  border-bottom: 1px solid var(--border-color);
}

.search-form {
  width: 100%;
}

.search-row {
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
  flex-wrap: wrap;
  justify-content: space-between;
}

.export-section {
  display: flex;
  align-items: center;
}

.search-item {
  flex: 1;
  min-width: 200px;
}

.search-input,
.search-select {
  width: 100%;
  border-radius: var(--border-radius-md);
  transition: var(--transition-all);
}

.search-input:focus,
.search-select:focus {
  box-shadow: 0 0 0 2px rgba(0, 174, 66, 0.2);
}

.search-actions {
  display: flex;
  gap: var(--spacing-sm);
}

.search-button,
.reset-button {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
}

.project-table {
  border-radius: var(--border-radius-md);
  overflow: hidden;
}

.table-row-even {
  background-color: var(--bg-card);
}

.table-row-odd {
  background-color: var(--bg-color);
}

.status-tag {
  padding: 4px 8px;
  font-size: var(--text-xs);
  border-radius: var(--border-radius-full);
}

.budget-status-tag {
  padding: 4px 8px;
  font-size: var(--text-xs);
  border-radius: var(--border-radius-full);
}

.description-text {
  font-size: var(--text-sm);
  color: var(--text-secondary);
  line-height: 1.4;
}

.budget-text,
.actual-cost-text {
  font-size: var(--text-sm);
  font-weight: var(--font-medium);
}

.table-actions {
  display: flex;
  gap: var(--spacing-sm);
}

.detail-button,
.edit-button,
.delete-button {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  transition: var(--transition-all);
}

.detail-button:hover {
  color: var(--primary-color);
}

.edit-button:hover {
  color: var(--warning-color);
}

.delete-button:hover {
  color: var(--danger-color);
}

.pagination-section {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  padding: var(--spacing-lg);
  background-color: var(--bg-card);
  border-top: 1px solid var(--border-color);
}

.project-pagination {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

@media (max-width: 768px) {
  .action-section {
    flex-direction: column;
    align-items: stretch;
    gap: var(--spacing-md);
  }
  
  .search-row {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-item {
    min-width: 100%;
  }
  
  .action-buttons {
    justify-content: center;
  }
  
  .pagination-section {
    justify-content: center;
  }
}
</style>