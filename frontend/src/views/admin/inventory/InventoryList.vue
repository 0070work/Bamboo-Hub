<template>
  <div class="inventory-list">
    <h1 class="page-title">
      <el-icon><GoodsFilled /></el-icon>
      <span>库存管理</span>
    </h1>
    
    <el-card class="inventory-card">
      <!-- 搜索条件 -->
      <div class="search-section mb-24">
        <el-form :model="searchForm" class="search-form">
          <div class="search-row gap-16">
            <el-form-item label="材料名称" class="search-item">
              <el-input 
                v-model="searchForm.materialName" 
                placeholder="请输入材料名称" 
                size="large"
                class="search-input"
              />
            </el-form-item>
            <el-form-item label="项目名称" class="search-item">
              <el-input 
                v-model="searchForm.projectName" 
                placeholder="请输入项目名称" 
                size="large"
                class="search-input"
              />
            </el-form-item>
            <div class="search-actions gap-12">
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
              <el-dropdown>
                <el-button 
                  type="success" 
                  size="large"
                  class="export-button"
                >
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
            </div>
          </div>
        </el-form>
      </div>
      
      <!-- 操作按钮 -->
      <div class="action-section mb-24 flex-between">
        <div class="total-count">
          共 <span class="text-primary">{{ total }}</span> 条记录
        </div>
        <div class="action-buttons">
          <el-button 
            type="primary" 
            size="large" 
            @click="handleAdd"
            class="add-button"
          >
            <el-icon><Plus /></el-icon>
            <span>新增库存记录</span>
          </el-button>
        </div>
      </div>
      
      <!-- 库存列表 -->
      <el-table 
        :data="tableData" 
        style="width: 100%" 
        v-loading="loading"
        stripe
        :row-class-name="tableRowClassName"
        class="inventory-table"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="materialName" label="材料名称" min-width="150" />
        <el-table-column prop="projectName" label="项目名称" min-width="150" />
        <el-table-column prop="quantity" label="数量" min-width="100" />
        <el-table-column prop="unit" label="单位" min-width="80" />
        <el-table-column prop="createTime" label="创建时间" min-width="200">
          <template #default="scope">
            {{ scope.row.createTime ? scope.row.createTime.replace('T', ' ') : '' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <div class="table-actions">
              <el-button 
                size="small" 
                type="primary" 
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
          class="inventory-pagination"
        />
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
    <el-form :model="exportDateRange" label-width="120px" class="export-form">
      <el-form-item label="起始日期" class="form-item">
        <el-date-picker
          v-model="exportDateRange.startDate"
          type="date"
          placeholder="选择起始日期"
          size="large"
          class="form-input"
          @change="onStartDateChange"
        />
      </el-form-item>
      <el-form-item label="时间范围" class="form-item">
        <el-radio-group 
          v-model="exportDateRange.rangeType" 
          @change="onRangeTypeChange"
          class="radio-group"
        >
          <el-radio label="custom">自定义结束日期</el-radio>
          <el-radio label="7days">7天</el-radio>
          <el-radio label="30days">30天</el-radio>
          <el-radio label="90days">90天</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="结束日期" v-if="exportDateRange.rangeType === 'custom'" class="form-item">
        <el-date-picker
          v-model="exportDateRange.endDate"
          type="date"
          placeholder="选择结束日期"
          size="large"
          class="form-input"
        />
      </el-form-item>
      <el-form-item label="结束日期" v-else class="form-item">
        <el-input
          v-model="computedEndDate"
          readonly
          placeholder="自动计算的结束日期"
          size="large"
          class="form-input"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <span class="dialog-footer">
        <el-button size="large" @click="closeExportDialog" class="cancel-button">
          <el-icon><Close /></el-icon>
          <span>取消</span>
        </el-button>
        <el-button 
          type="primary" 
          size="large" 
          @click="confirmExportByDate"
          class="confirm-button"
        >
          <el-icon><Check /></el-icon>
          <span>确定</span>
        </el-button>
      </span>
    </template>
  </el-dialog>
  
</div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getInventoryList, deleteInventory } from '@/api/inventory'
import { exportExcelWithHeaders } from '@/utils/exportExcel'
import { 
  GoodsFilled, 
  Plus, 
  Download, 
  ArrowDown, 
  Search, 
  Refresh, 
  Edit, 
  Delete, 
  Check, 
  Close 
} from '@element-plus/icons-vue'

export default {
  name: 'InventoryList',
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
      projectName: ''
    })
    
    // 获取库存列表
    const fetchInventoryList = async () => {
      loading.value = true
      try {
        const params = {
          page: currentPage.value,
          limit: pageSize.value,
          materialName: searchForm.materialName,
          projectName: searchForm.projectName
        }
        
        const response = await getInventoryList(params)
        if (response.code === 200) {
          tableData.value = response.data
          total.value = response.count
        } else {
          ElMessage.error(response.msg || '获取库存列表失败')
        }
      } catch (error) {
        ElMessage.error('获取库存列表失败')
      } finally {
        loading.value = false
      }
    }
    
    // 处理搜索
    const handleSearch = () => {
      currentPage.value = 1
      fetchInventoryList()
    }
    
    // 重置搜索
    const handleReset = () => {
      searchForm.materialName = ''
      searchForm.projectName = ''
      currentPage.value = 1
      fetchInventoryList()
    }
    
    // 新增库存记录
    const handleAdd = () => {
      router.push('/inventory/add')
    }
    
    // 编辑库存记录
    const handleEdit = (row) => {
      router.push(`/inventory/edit/${row.id}`)
    }
    
    // 删除库存记录
    const handleDelete = (row) => {
      ElMessageBox.confirm('确定要删除该库存记录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const response = await deleteInventory(row.id)
          if (response.code === 200) {
            ElMessage.success('删除成功')
            fetchInventoryList()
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
      fetchInventoryList()
    }
    
    const handleCurrentChange = (val) => {
      currentPage.value = val
      fetchInventoryList()
    }
    
    // 表格行样式
    const tableRowClassName = ({ rowIndex }) => {
      return rowIndex % 2 === 0 ? 'table-row-even' : 'table-row-odd'
    }
    
    // 初始化加载
    onMounted(() => {
      fetchInventoryList()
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
        'materialName': '材料名称',
        'projectName': '项目名称',
        'quantity': '数量',
        'unit': '单位',
        'createTime': '创建时间'
      };
      
      // 转换数据格式以匹配表头
      const exportData = tableData.value.map(item => {
        return {
          ...item,
          createTime: item.createTime || ''
        };
      });
      
      // 如果指定了日期范围，则使用它
      const range = dateRange || exportDateRange.value;
      exportExcelWithHeaders(exportData, '库存列表', headers, 'Sheet1', range);
      ElMessage.success('导出成功');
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
      exportDateRange.value = { 
        startDate: '', 
        endDate: '', 
        rangeType: 'custom' 
      };
      computedEndDate.value = '';
    };
    
    return {
      tableData,
      loading,
      currentPage,
      pageSize,
      total,
      searchForm,
      exportDateRange,
      exportDialogVisible,
      computedEndDate,
      handleSearch,
      handleReset,
      handleAdd,
      handleEdit,
      handleDelete,
      handleExport,
      showExportDialog,
      confirmExportByDate,
      closeExportDialog,
      onStartDateChange,
      onRangeTypeChange,
      handleSizeChange,
      handleCurrentChange,
      tableRowClassName,
      GoodsFilled,
      Plus,
      Download,
      ArrowDown,
      Search,
      Refresh,
      Edit,
      Delete,
      Check,
      Close
    }
  }
}
</script>

<style scoped>
.inventory-list {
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

.inventory-card {
  border-radius: var(--border-radius-lg);
  box-shadow: var(--box-shadow-sm);
  border: none;
  overflow: hidden;
  transition: var(--transition-all);
}

.inventory-card:hover {
  box-shadow: var(--box-shadow-md);
}

.search-section {
  background-color: var(--bg-card);
  padding: var(--spacing-lg);
  border-radius: var(--border-radius-md);
  margin-bottom: var(--spacing-lg);
}

.search-form {
  width: 100%;
}

.search-row {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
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

.search-actions {
  display: flex;
  gap: var(--spacing-sm);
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

.action-buttons {
  display: flex;
  gap: var(--spacing-sm);
}

.add-button {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  transition: var(--transition-all);
}

.add-button:hover {
  transform: translateY(-1px);
}

.table-actions {
  display: flex;
  gap: var(--spacing-xs);
}

.edit-button,
.delete-button {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  transition: var(--transition-all);
}

.edit-button:hover {
  color: var(--primary-color);
}

.delete-button:hover {
  color: var(--danger-color);
}

.pagination-section {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-top: var(--spacing-lg);
  padding: var(--spacing-lg);
  background-color: var(--bg-card);
  border-top: 1px solid var(--border-color);
}

.inventory-pagination {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.export-dialog {
  border-radius: var(--border-radius-lg);
  overflow: hidden;
}

.export-form {
  padding: 24px;
}

.form-item {
  margin-bottom: 24px;
}

.form-input {
  width: 100%;
  border-radius: var(--border-radius-md);
  transition: var(--transition);
}

.form-input:focus {
  box-shadow: 0 0 0 2px rgba(0, 174, 66, 0.2);
}

.radio-group {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.dialog-footer {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  padding: 24px;
  border-top: 1px solid var(--border-color);
}

.cancel-button,
.confirm-button {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 24px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .search-row {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
  }
  
  .search-actions {
    justify-content: flex-start;
  }
  
  .action-section {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
  }
  
  .action-buttons {
    justify-content: flex-start;
  }
}

@media (max-width: 768px) {
  .inventory-list {
    padding: 16px;
  }
  
  .page-title {
    font-size: 18px;
  }
  
  .search-item {
    min-width: auto;
  }
  
  .search-actions {
    flex-direction: column;
  }
  
  .export-section {
    margin-top: 16px;
  }
  
  .export-button {
    width: 100%;
    justify-content: center;
  }
  
  .add-button {
    width: 100%;
    justify-content: center;
  }
  
  .inventory-table {
    font-size: 13px;
  }
  
  .inventory-table th,
  .inventory-table td {
    padding: 10px 8px;
  }
  
  .pagination-section {
    justify-content: center;
  }
  
  .radio-group {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .dialog-footer {
    flex-direction: column;
  }
  
  .cancel-button,
  .confirm-button {
    width: 100%;
    justify-content: center;
  }
}
</style>