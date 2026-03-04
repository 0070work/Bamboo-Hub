<template>
  <div class="material-query">
    <h1 class="page-title">
      <el-icon><Search /></el-icon>
      <span>材料查询</span>
    </h1>
    
    <el-card class="modern-card">
      <!-- 功能区 -->
      <div class="function-section mb-24">
        <div class="function-container">
          <el-input 
            v-model="searchForm.keyword" 
            placeholder="搜索材料名称、类型、颜色" 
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
              <!-- 材料名称 -->
              <el-form-item label="材料名称" class="sidebar-filter-item">
                <el-input v-model="searchForm.name" placeholder="请输入材料名称" size="small" />
              </el-form-item>
              
              <!-- 材料类型 -->
              <el-form-item label="材料类型" class="sidebar-filter-item">
                <el-select v-model="searchForm.type" placeholder="请选择材料类型" clearable size="small">
                  <el-option label="PLA" value="PLA"></el-option>
                  <el-option label="ABS" value="ABS"></el-option>
                  <el-option label="PETG" value="PETG"></el-option>
                  <el-option label="TPU" value="TPU"></el-option>
                </el-select>
              </el-form-item>
              
              <!-- 颜色 -->
              <el-form-item label="颜色" class="sidebar-filter-item">
                <el-input v-model="searchForm.color" placeholder="请输入颜色" size="small" />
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
          共 <span class="text-primary">{{ total }}</span> 条记录
        </div>
      </div>
      
      <!-- 材料列表 -->
      <el-table 
        :data="tableData" 
        style="width: 100%" 
        v-loading="loading"
        class="modern-table"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="材料名称" min-width="150" />
        <el-table-column prop="type" label="材料类型" width="100" />
        <el-table-column prop="brand" label="品牌" width="120" />
        <el-table-column prop="color" label="颜色" width="120" />
        <el-table-column prop="stockQuantity" label="库存" width="80" />
        <el-table-column prop="batchNumber" label="批次号" width="150" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
            <div class="table-actions gap-8">
              <el-button 
                size="small" 
                type="primary"
                link
                @click="handleView(scope.row)"
                class="view-button"
              >
                <el-icon><View /></el-icon>
                <span>查看</span>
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
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMaterialList } from '@/api/material'

export default {
  name: 'MaterialQuery',
  setup() {
    // 表格数据
    const tableData = ref([])
    const loading = ref(false)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(0)
    
    // 搜索表单
    const searchForm = reactive({
      keyword: '',
      name: '',
      type: '',
      color: ''
    })
    
    // 筛选面板
    const showAdvancedFilter = ref(false)
    
    // 获取材料列表
    const fetchMaterialList = async () => {
      loading.value = true
      try {
        const params = {
          page: currentPage.value,
          limit: pageSize.value,
          keyword: searchForm.keyword || undefined,
          name: searchForm.name || undefined,
          type: searchForm.type || undefined,
          color: searchForm.color || undefined
        }
        
        const response = await getMaterialList(params)
        if (response.code === 200) {
          tableData.value = response.data
          total.value = response.count
        } else {
          ElMessage.error(response.msg || '获取材料列表失败')
        }
      } catch (error) {
        ElMessage.error('获取材料列表失败')
      } finally {
        loading.value = false
      }
    }
    
    // 处理搜索
    const handleSearch = () => {
      currentPage.value = 1
      fetchMaterialList()
    }
    
    // 重置搜索
    const handleReset = () => {
      searchForm.keyword = ''
      searchForm.name = ''
      searchForm.type = ''
      searchForm.color = ''
      currentPage.value = 1
      fetchMaterialList()
    }
    
    // 重置筛选
    const resetFilter = () => {
      searchForm.name = ''
      searchForm.type = ''
      searchForm.color = ''
      currentPage.value = 1
      fetchMaterialList()
    }
    
    // 应用筛选
    const applyFilter = () => {
      showAdvancedFilter.value = false
      currentPage.value = 1
      fetchMaterialList()
    }
    
    // 查看详情
    const handleView = (row) => {
      ElMessageBox.alert(
        `<strong>材料名称：</strong>${row.name}<br/>
        <strong>材料类型：</strong>${row.type}<br/>
        <strong>品牌：</strong>${row.brand || '无'}<br/>
        <strong>颜色：</strong>${row.color || '无'}<br/>
        <strong>重量：</strong>${row.weight ? row.weight + ' kg' : '无'}<br/>
        <strong>直径：</strong>${row.diameter ? row.diameter + ' mm' : '无'}<br/>
        <strong>熔点：</strong>${row.meltingPoint ? row.meltingPoint + ' °C' : '无'}<br/>
        <strong>库存：</strong>${row.stockQuantity !== undefined ? row.stockQuantity : '无'}<br/>
        <strong>批次号：</strong>${row.batchNumber || '无'}<br/>
        <strong>生产日期：</strong>${row.productionDate || '无'}<br/>
        <strong>有效期：</strong>${row.expiryDate || '无'}<br/>
        <strong>描述：</strong>${row.description || '无'}`,
        '材料详情',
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
      fetchMaterialList()
    }
    
    const handleCurrentChange = (val) => {
      currentPage.value = val
      fetchMaterialList()
    }
    
    // 初始化加载
    onMounted(() => {
      fetchMaterialList()
    })
    
    return {
      tableData,
      loading,
      currentPage,
      pageSize,
      total,
      searchForm,
      showAdvancedFilter,
      handleSearch,
      handleReset,
      resetFilter,
      applyFilter,
      handleView,
      handleSizeChange,
      handleCurrentChange
    }
  }
}
</script>

<style scoped>
.material-query {
  background-color: var(--bg-color);
  padding: var(--page-padding);
  min-height: 100vh;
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

.function-section {
  background-color: var(--bg-card);
  padding: var(--spacing-lg);
  border-radius: var(--border-radius-md);
  margin-bottom: var(--spacing-lg);
}

.function-container {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

/* 移除所有按钮的左右边距，统一使用gap控制间距 */
.search-button,
.filter-button,
.reset-filter-button {
  margin-left: 0;
  margin-right: 0;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .function-container {
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
  }
  
  .search-input {
    width: 100%;
  }
  
  .search-button,
  .filter-button,
  .reset-filter-button {
    margin-top: 0;
  }
}

.search-input {
  width: 50%;
  min-width: 300px;
  border-radius: var(--border-radius-md) 0 0 var(--border-radius-md);
}

.search-input .el-input__inner:focus {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(13, 148, 136, 0.1);
}

.search-button {
  border-radius: 0 var(--border-radius-md) var(--border-radius-md) 0;
  box-shadow: none;
}

.filter-button {
  border-radius: var(--border-radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 40px;
  box-shadow: none;
}

.reset-filter-button {
  border-radius: var(--border-radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 40px;
  box-shadow: none;
  background-color: var(--danger-color) !important;
  border-color: var(--danger-color) !important;
  color: white !important;
}

.reset-filter-button:hover {
  background-color: var(--danger-hover) !important;
  border-color: var(--danger-hover) !important;
  color: white !important;
}

/* 统一所有按钮的基础样式 */
.search-button,
.filter-button,
.reset-filter-button {
  transition: all 0.3s ease;
}

.search-button:hover,
.filter-button:hover,
.reset-filter-button:hover {
  transform: translateY(-1px);
}

.filter-button:hover,
.reset-filter-button:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
}

/* 右侧筛选面板 */
.filter-sidebar {
  position: fixed;
  top: 0;
  right: -300px;
  width: 300px;
  height: 100vh;
  background-color: #ffffff;
  border-left: 1px solid #ebeef5;
  box-shadow: -2px 0 10px rgba(0, 0, 0, 0.1);
  transition: right 0.3s ease;
  z-index: 10000;
  display: flex;
  flex-direction: column;
}

.filter-sidebar.active {
  right: 0;
}

.filter-sidebar-header {
  padding: 20px;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #f5f7fa;
}

.filter-sidebar-title {
  margin: 0;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.close-button {
  padding: 4px;
  margin-right: -8px;
}

.filter-sidebar-content {
  padding: 20px;
  flex: 1;
  overflow-y: auto;
}

.sidebar-filter-form {
  width: 100%;
}

.sidebar-filter-item {
  margin-bottom: 16px;
}

.filter-sidebar-footer {
  padding: 20px;
  border-top: 1px solid #ebeef5;
  display: flex;
  gap: 10px;
  justify-content: space-between;
  background-color: #f5f7fa;
}

.filter-sidebar-footer .el-button {
  width: 120px;
  height: 36px;
  font-size: 14px;
}

.filter-sidebar-footer .reset-filter-btn {
  background-color: var(--danger-color) !important;
  border-color: var(--danger-color) !important;
  color: white !important;
}

.filter-sidebar-footer .reset-filter-btn:hover {
  background-color: var(--danger-hover) !important;
  border-color: var(--danger-hover) !important;
  color: white !important;
}

/* 遮罩层 */
.filter-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.3);
  z-index: 9999;
  transition: opacity 0.3s ease;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .filter-sidebar {
    width: 280px;
    right: -280px;
  }
}

/* 确保主内容区域不会被侧边栏遮挡 */
.modern-card {
  position: relative;
  z-index: 1;
}

.action-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-lg);
  padding: 0 var(--spacing-lg);
}

.total-count {
  font-size: var(--text-sm);
  color: var(--text-secondary);
}

.total-count .text-primary {
  color: var(--primary-color);
  font-weight: var(--font-semibold);
}

.table-actions {
  display: flex;
  gap: var(--spacing-xs);
}

.gap-8 {
  gap: 8px;
}

.view-button {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  transition: var(--transition-all);
  border-radius: var(--border-radius-md);
  padding: 6px 12px;
  font-size: 14px;
}

.view-button:hover {
  color: var(--primary-color);
}

/* 表格容器样式，添加滚动条 */
.el-table {
  max-height: 600px;
  overflow-y: auto;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-top: var(--spacing-lg);
  padding: var(--spacing-lg);
  background-color: var(--bg-card);
  border-top: 1px solid var(--border-color);
}

.modern-pagination {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.status-tag {
  padding: 4px 8px;
  font-size: 12px;
  border-radius: 100px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .material-query {
    padding: 16px;
  }
  
  .function-section {
    padding: 16px;
  }
  
  .action-section {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
  }
  
  .table-actions {
    flex-direction: column;
    gap: 4px;
  }
  
  .view-button {
    justify-content: center;
  }
  
  .pagination-container {
    justify-content: center;
  }
}
</style>