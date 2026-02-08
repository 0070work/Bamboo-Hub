<template>
  <div class="my-application-list">
    <div class="page-header">
      <h2 class="page-title">
        <el-icon class="title-icon"><Document /></el-icon>
        我的申请
      </h2>
      <p class="page-description">查看和管理您提交的耗材申请记录</p>
    </div>
    
    <el-card class="modern-card">
      <!-- 搜索条件 -->
      <el-form 
        :model="searchForm" 
        class="search-form"
      >
        <div class="search-row">
          <el-form-item label="材料名称" class="search-item">
            <el-input 
              v-model="searchForm.materialName" 
              placeholder="请输入材料名称"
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
          <div class="action-buttons">
            <el-button 
              @click="handleAdd"
              size="large"
              type="primary"
              class="modern-button"
            >
              <el-icon><Plus /></el-icon>
              申请耗材
            </el-button>
          </div>
        </div>
      </el-form>
      
      <!-- 操作按钮区域 -->
      <div class="action-section mb-24">
        <div class="total-count">
          共 <span class="text-primary">{{ total }}</span> 条记录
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
        <el-table-column prop="comment" label="审批意见" min-width="150">
          <template #default="scope">
            {{ scope.row.comment || '无' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="180" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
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
.my-application-list {
  background-color: var(--bg-color);
  padding: var(--page-padding);
}

.page-header {
  margin-bottom: 32px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-icon {
  font-size: 28px;
  color: var(--primary-color);
}

.page-description {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0;
}

.modern-card {
  border-radius: var(--border-radius-lg);
  box-shadow: var(--box-shadow-sm);
  border: none;
  overflow: hidden;
  transition: var(--transition-all);
}

.modern-card:hover {
  box-shadow: var(--box-shadow-md);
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

.modern-table {
  border-radius: var(--border-radius-md);
  overflow: hidden;
  margin-bottom: 24px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  padding-top: 20px;
  border-top: 1px solid var(--border-color);
}

.modern-button {
  transition: var(--transition-all);
}

.modern-button:hover {
  transform: translateY(-1px);
}

.status-tag {
  padding: 4px 8px;
  font-size: 12px;
  border-radius: 100px;
}

@media (max-width: 768px) {
  .search-row {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-item {
    min-width: 100%;
  }
  
  .action-section {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
  }
  
  .action-buttons {
    justify-content: center;
  }
  
  .pagination-container {
    justify-content: center;
  }
}
</style>