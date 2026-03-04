<template>
  <div class="project-list">
    <div class="page-header">
      <h1 class="page-title">
        <el-icon class="title-icon"><OfficeBuilding /></el-icon>
        项目管理
      </h1>
      <p class="page-description">管理项目信息，包括创建、编辑和监控项目状态</p>
    </div>
    
    <el-card class="modern-card">
      <!-- 功能区 -->
      <div class="function-section mb-24">
        <div class="function-container">
          <div class="search-input-group">
            <el-input 
              v-model="searchForm.name" 
              placeholder="搜索项目名称" 
              size="large"
              class="search-input"
              prefix-icon="Search"
            />
            <el-select 
              v-model="searchForm.status" 
              placeholder="请选择状态" 
              clearable
              size="large"
              class="search-select"
            >
              <el-option label="进行中" value="in_progress"></el-option>
              <el-option label="已完成" value="completed"></el-option>
              <el-option label="已暂停" value="paused"></el-option>
            </el-select>
          </div>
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
            @click="handleReset"
            title="重置筛选"
          >
            <el-icon><Refresh /></el-icon>
          </el-button>
          <el-dropdown class="export-dropdown">
            <el-button type="primary" size="large" class="export-button">
              <el-icon><Download /></el-icon>
              <span>导出Excel</span>
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleExport()">全部导出</el-dropdown-item>
                <el-dropdown-item @click="showExportDialog()">按日期导出</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-button 
            type="primary" 
            size="large" 
            @click="handleAdd"
            class="add-project-button"
          >
            <el-icon><Plus /></el-icon>
            <span>新增项目</span>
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
              <!-- 项目名称 -->
              <el-form-item label="项目名称" class="sidebar-filter-item">
                <el-input v-model="searchForm.name" placeholder="请输入项目名称" size="small" />
              </el-form-item>
              <!-- 状态 -->
              <el-form-item label="状态" class="sidebar-filter-item">
                <el-select v-model="searchForm.status" placeholder="请选择状态" clearable size="small">
                  <el-option label="进行中" value="in_progress"></el-option>
                  <el-option label="已完成" value="completed"></el-option>
                  <el-option label="已暂停" value="paused"></el-option>
                </el-select>
              </el-form-item>
            </el-form>
          </div>
          <div class="filter-sidebar-footer">
            <el-button size="small" @click="handleReset" class="reset-filter-btn">重置筛选</el-button>
            <el-button type="primary" size="small" @click="applyFilter">应用筛选</el-button>
          </div>
        </div>
        
        <!-- 遮罩层 -->
        <div v-if="showAdvancedFilter" class="filter-overlay" @click="showAdvancedFilter = false"></div>
      </div>
      
      <!-- 操作按钮区域 -->
      <div class="action-section mb-24">
        <div class="total-count">
          共 <span class="text-primary">{{ total }}</span> 条记录
        </div>
      </div>
      
      <!-- 项目列表 -->
      <el-table 
        :data="tableData" 
        style="width: 100%" 
        v-loading="loading"
        class="modern-table"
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
            >{{ getStatusText(scope.row.status) }}</el-tag>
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
            <div class="action-buttons">
              <el-button 
                size="small" 
                type="primary"
                link
                @click="handleViewDetail(scope.row)"
                class="modern-button"
              >
                <el-icon><View /></el-icon>
                详情
              </el-button>
              <el-button 
                size="small" 
                type="warning"
                link
                @click="handleEdit(scope.row)"
                class="modern-button"
              >
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <el-button 
                size="small" 
                type="danger"
                link
                @click="handleDelete(scope.row)"
                class="modern-button"
              >
                <el-icon><Delete /></el-icon>
                删除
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
            style="width: 100%;"
            @change="onStartDateChange"
          />
        </el-form-item>
        <el-form-item label="时间范围">
          <el-radio-group v-model="exportDateRange.rangeType" @change="onRangeTypeChange" class="range-group">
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
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="结束日期" v-else>
          <el-input
            v-model="computedEndDate"
            readonly
            placeholder="自动计算的结束日期"
            size="large"
            style="width: 100%;"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer gap-12">
          <el-button size="large" @click="closeExportDialog">取消</el-button>
          <el-button type="primary" size="large" @click="confirmExportByDate">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, watch } from 'vue'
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
  Delete,
  Download,
  ArrowDown,
  Filter,
  Close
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
    
    const showAdvancedFilter = ref(false)
    
    // 监听筛选面板状态变化，控制左侧导航栏显示/隐藏
    watch(showAdvancedFilter, (newValue) => {
      const homeElement = document.querySelector('.sidebar-container')
      if (homeElement) {
        if (newValue) {
          homeElement.style.display = 'none'
          // 同时调整主内容区域的margin-left
          const mainElement = document.querySelector('.el-main')
          if (mainElement) {
            mainElement.style.marginLeft = '0'
          }
        } else {
          homeElement.style.display = 'block'
          // 恢复主内容区域的margin-left
          const mainElement = document.querySelector('.el-main')
          if (mainElement) {
            mainElement.style.marginLeft = '200px'
          }
        }
      }
    })
    
    // 状态中英文映射
    const statusMap = {
      'in_progress': '进行中',
      'completed': '已完成',
      'paused': '已暂停'
    }
    
    // 获取状态中文文本
    const getStatusText = (status) => {
      return statusMap[status] || status
    }
    
    // 获取状态标签类型
    const getStatusTagType = (status) => {
      switch (status) {
        case 'in_progress':
          return 'primary'
        case 'completed':
          return 'success'
        case 'paused':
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
          name: searchForm.name || undefined,
          status: searchForm.status || undefined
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
    
    // 应用筛选
    const applyFilter = () => {
      showAdvancedFilter.value = false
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
    
    // 响应式变量用于日期筛选
    const exportDateRange = ref({
      startDate: '',
      endDate: '',
      // 默认为自定义
      rangeType: 'custom'
    });
    
    // 计算得出的结束日期
    const computedEndDate = ref('');
    
    const exportDialogVisible = ref(false);
    
    // 显示导出对话框
    const showExportDialog = () => {
      exportDialogVisible.value = true;
    };
    
    // 当开始日期改变时，如果选择了预设范围，则自动计算结束日期
    const onStartDateChange = () => {
      if (exportDateRange.value.rangeType !== 'custom' && exportDateRange.value.startDate) {
        computeEndDate();
      }
    };
    
    // 当范围类型改变时，重新计算结束日期
    const onRangeTypeChange = () => {
      if (exportDateRange.value.rangeType !== 'custom' && exportDateRange.value.startDate) {
        computeEndDate();
      } else {
        computedEndDate.value = '';
      }
    };
    
    // 根据开始日期和选择的范围类型计算结束日期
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
        default:
          daysToAdd = 0;
      }
      
      const endDate = new Date(startDate);
      endDate.setDate(startDate.getDate() + daysToAdd);
      
      // 格式化日期为 YYYY-MM-DD
      const year = endDate.getFullYear();
      const month = String(endDate.getMonth() + 1).padStart(2, '0');
      const day = String(endDate.getDate()).padStart(2, '0');
      computedEndDate.value = `${year}-${month}-${day}`;
    };
    
    // 导出Excel功能
    const handleExport = (dateRange = null) => {
      if (tableData.value.length === 0) {
        ElMessage.warning('暂无数据可导出');
        return;
      }
      
      const headers = {
        'id': 'ID',
        'name': '项目名称',
        'description': '项目描述',
        'status': '状态',
        'budget': '项目预算(kg)',
        'actualCost': '实际消耗(kg)',
        'createTime': '创建时间'
      };
      
      // 转换数据格式以匹配表头
      const exportData = tableData.value.map(item => {
        return {
          ...item,
          status: getStatusText(item.status),
          createTime: item.createTime ? item.createTime.replace('T', ' ') : ''
        };
      });
      
      // 如果指定了日期范围，则使用它
      const range = dateRange || exportDateRange.value;
      import('@/utils/exportExcel').then(({ exportExcelWithHeaders }) => {
        exportExcelWithHeaders(exportData, '项目列表', headers, 'Sheet1', range);
        ElMessage.success('导出成功');
      });
    };
    
    // 确认按日期导出
    const confirmExportByDate = () => {
      let exportParams = { ...exportDateRange.value };
      
      // 如果选择了预设范围，使用计算出的结束日期
      if (exportDateRange.value.rangeType !== 'custom') {
        if (!exportDateRange.value.startDate) {
          ElMessage.warning('请选择起始日期');
          return;
        }
        exportParams.endDate = computedEndDate.value;
      } else {
        // 自定义模式下需要验证结束日期
        if (!exportDateRange.value.startDate || !exportDateRange.value.endDate) {
          ElMessage.warning('请选择起始日期和结束日期');
          return;
        }
      }
      
      handleExport(exportParams);
      exportDialogVisible.value = false;
    };
    
    // 关闭导出对话框
    const closeExportDialog = () => {
      exportDialogVisible.value = false;
      exportDateRange.value = { startDate: '', endDate: '', rangeType: 'custom' };
      computedEndDate.value = '';
    };
    
    return {
      tableData,
      loading,
      currentPage,
      pageSize,
      total,
      searchForm,
      showAdvancedFilter,
      exportDateRange,
      exportDialogVisible,
      computedEndDate,
      getStatusTagType,
      getStatusText,
      tableRowClassName,
      handleSearch,
      handleReset,
      applyFilter,
      handleAdd,
      handleEdit,
      handleViewDetail,
      handleDelete,
      handleExport,
      showExportDialog,
      confirmExportByDate,
      closeExportDialog,
      onStartDateChange,
      onRangeTypeChange,
      handleSizeChange,
      handleCurrentChange,
      OfficeBuilding,
      Plus,
      Search,
      Refresh,
      View,
      Edit,
      Delete,
      Download,
      ArrowDown,
      Filter,
      Close
    }
  }
}
</script>

<style scoped>
.project-list {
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

.search-input-group {
  display: flex;
  gap: 10px;
  width: 50%;
  min-width: 300px;
}

.search-input-group .search-input {
  flex: 1;
  border-radius: var(--border-radius-md);
}

.search-input-group .search-select {
  flex: 1;
  border-radius: var(--border-radius-md);
  min-width: 150px;
}

/* 移除所有按钮的左右边距，统一使用gap控制间距 */
.search-button,
.filter-button,
.reset-filter-button,
.export-dropdown,
.add-project-button {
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
  
  .search-input-group {
    width: 100%;
  }
  
  .search-button,
  .filter-button,
  .reset-filter-button,
  .export-dropdown,
  .add-project-button {
    margin-top: 0;
  }
}

.search-input {
  width: 100%;
  border-radius: var(--border-radius-md);
}

.search-input .el-input__inner:focus {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(13, 148, 136, 0.1);
}

.search-button {
  border-radius: var(--border-radius-md);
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
  border-color: var(--danger-color) !important;
  color: white !important;
}

.export-dropdown {
  /* 使用function-container的gap控制间距 */
}

.export-button {
  border-radius: var(--border-radius-md);
  box-shadow: none;
}

.add-project-button {
  border-radius: var(--border-radius-md);
  box-shadow: none;
  /* 使用function-container的gap控制间距 */
}

/* 统一所有按钮的基础样式 */
.search-button,
.filter-button,
.reset-filter-button,
.export-button,
.add-project-button {
  transition: all 0.3s ease;
}

.search-button:hover,
.filter-button:hover,
.reset-filter-button:hover,
.export-button:hover,
.add-project-button:hover {
  transform: translateY(-1px);
}

.filter-button:hover {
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
  z-index: 9999;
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
  z-index: 9998;
  transition: opacity 0.3s ease;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .filter-sidebar {
    width: 280px;
    right: -280px;
  }
  
  .search-input-group {
    flex-direction: column;
  }
  
  .search-input-group .search-select {
    min-width: auto;
  }
}

/* 确保主内容区域不会被侧边栏遮挡 */
.modern-card {
  position: relative;
  z-index: 1;
}

/* 导出对话框样式 */
.export-dialog .el-dialog__header {
  background-color: var(--background-light);
  border-bottom: 1px solid var(--border-color);
}

.export-dialog .el-dialog__title {
  font-weight: 600;
  color: var(--text-primary);
}

.range-group {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-top: 8px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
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
  gap: var(--spacing-xs);
}

.action-buttons .el-button {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  transition: var(--transition-all);
  border-radius: var(--border-radius-md);
  padding: 6px 12px;
  font-size: 14px;
}

.action-buttons .el-button:hover {
  transform: translateY(-1px);
}

.action-buttons .el-button--primary:hover {
  color: var(--primary-color);
}

.action-buttons .el-button--danger:hover {
  color: var(--danger-color);
}

.action-buttons .el-button--warning:hover {
  color: var(--warning-color);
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

.budget-status-tag {
  padding: 4px 8px;
  font-size: 12px;
  border-radius: 100px;
}

.description-text {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.4;
}

.budget-text,
.actual-cost-text {
  font-size: 14px;
  font-weight: 500;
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