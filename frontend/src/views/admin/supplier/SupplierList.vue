<template>
  <div class="supplier-list">
    <h1 class="page-title">
      <el-icon><List /></el-icon>
      <span>供应商管理</span>
    </h1>
    
    <el-card class="supplier-card">
      <!-- 搜索条件 -->
      <div class="search-section mb-24">
        <el-form :model="searchForm" class="search-form">
          <div class="search-row gap-16">
            <el-form-item label="供应商名称" class="search-item">
              <el-input 
                v-model="searchForm.name" 
                placeholder="请输入供应商名称"
                size="large"
              />
            </el-form-item>
            <div class="search-actions gap-12">
              <el-button 
                @click="handleSearch"
                size="large"
                type="primary"
              >
                <el-icon><Search /></el-icon>
                <span>搜索</span>
              </el-button>
              <el-button 
                @click="handleReset"
                size="large"
              >
                <el-icon><Refresh /></el-icon>
                <span>重置</span>
              </el-button>
            </div>
            <div class="export-section">
              <el-dropdown>
                <el-button size="large" type="success" class="export-button">
                  <el-icon><Download /></el-icon>
                  <span>导出Excel</span>
                  <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="handleExport()">
                      <el-icon><Document /></el-icon>
                      <span>全部导出</span>
                    </el-dropdown-item>
                    <el-dropdown-item @click="showExportDialog()">
                      <el-icon><Calendar /></el-icon>
                      <span>按日期导出</span>
                    </el-dropdown-item>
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
          共 <span class="text-primary">{{ pagination.total }}</span> 条记录
        </div>
        <div class="action-buttons">
          <el-button 
            @click="handleAdd"
            size="large"
            type="primary"
            class="add-button"
          >
            <el-icon><Plus /></el-icon>
            <span>添加供应商</span>
          </el-button>
        </div>
      </div>
      
      <!-- 表格数据 -->
      <el-table 
        :data="tableData" 
        border 
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="供应商名称" min-width="150">
          <template #default="scope">
            <div class="supplier-name">{{ scope.row.name }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="contactPerson" label="联系人" min-width="120" />
        <el-table-column prop="phone" label="联系电话" min-width="130" />
        <el-table-column prop="email" label="邮箱" min-width="150" />
        <el-table-column prop="address" label="地址" min-width="200">
          <template #default="scope">
            <div class="address-content">{{ scope.row.address }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ scope.row.createTime ? scope.row.createTime.replace('T', ' ') : '' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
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
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          class="supplier-pagination"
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
      <el-form :model="exportDateRange" label-width="100px" class="export-form">
        <el-form-item label="起始日期" class="form-item">
          <el-date-picker
            v-model="exportDateRange.startDate"
            type="date"
            placeholder="选择起始日期"
            size="large"
            @change="onStartDateChange"
          />
        </el-form-item>
        <el-form-item label="时间范围" class="form-item">
          <el-radio-group v-model="exportDateRange.rangeType" @change="onRangeTypeChange">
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
          />
        </el-form-item>
        <el-form-item label="结束日期" v-else class="form-item">
          <el-input
            v-model="computedEndDate"
            readonly
            placeholder="自动计算的结束日期"
            size="large"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer gap-12">
          <el-button size="large" @click="closeExportDialog">取消</el-button>
          <el-button size="large" type="primary" @click="confirmExportByDate">确定</el-button>
        </div>
      </template>
    </el-dialog>
  
</div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

import { getSupplierList, deleteSupplier } from '@/api/supplier'
import { exportExcelWithHeaders } from '@/utils/exportExcel'

export default {
  name: 'SupplierListView',
  setup() {
    const router = useRouter()
    const tableData = ref([])
    
    const searchForm = reactive({
      name: ''
    })
    
    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })
    
    // 获取供应商列表
    const fetchSupplierList = () => {
      const params = {
        page: pagination.currentPage,
        limit: pagination.pageSize,
        name: searchForm.name || undefined
      }
      
      getSupplierList(params)
        .then(response => {
          if (response.code === 200) {
            tableData.value = response.data
            pagination.total = response.count
          } else {
            ElMessage.error(response.msg || '获取供应商列表失败')
          }
        })
        .catch(() => {
          ElMessage.error('获取供应商列表失败')
        })
    }
    
    // 搜索
    const handleSearch = () => {
      pagination.currentPage = 1
      fetchSupplierList()
    }
    
    // 重置
    const handleReset = () => {
      searchForm.name = ''
      pagination.currentPage = 1
      fetchSupplierList()
    }
    
    // 添加供应商
    const handleAdd = () => {
      router.push('/supplier/add')
    }
    
    // 编辑供应商
    const handleEdit = (row) => {
      router.push(`/supplier/edit/${row.id}`)
    }
    
    // 删除供应商
    const handleDelete = (row) => {
      ElMessageBox.confirm(`确定要删除供应商 "${row.name}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteSupplier(row.id)
          .then(response => {
            if (response.code === 200) {
              ElMessage.success('删除成功')
              fetchSupplierList()
            } else {
              ElMessage.error(response.msg || '删除失败')
            }
          })
          .catch(() => {
            ElMessage.error('删除失败')
          })
      }).catch(() => {
        // 取消删除
      })
    }
    
    // 分页相关
    const handleSizeChange = (val) => {
      pagination.pageSize = val
      fetchSupplierList()
    }
    
    const handleCurrentChange = (val) => {
      pagination.currentPage = val
      fetchSupplierList()
    }
    
    onMounted(() => {
      fetchSupplierList()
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
        'name': '供应商名称',
        'contactPerson': '联系人',
        'phone': '联系电话',
        'email': '邮箱',
        'address': '地址',
        'createTime': '创建时间'
      };
      
      // 转换数据格式以匹配表头
      const exportData = tableData.value.map(item => {
        return {
          ...item,
          createTime: item.createTime ? item.createTime.replace('T', ' ') : ''
        };
      });
      
      // 如果指定了日期范围，则使用它
      const range = dateRange || exportDateRange.value;
      exportExcelWithHeaders(exportData, '供应商列表', headers, 'Sheet1', range);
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
      exportDateRange.value = { startDate: '', endDate: '' };
    };
    
    return {
      tableData,
      searchForm,
      pagination,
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
      handleCurrentChange
    }
  }
}
</script>

<style scoped>
.supplier-list {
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

.supplier-card {
  border-radius: var(--border-radius-lg);
  box-shadow: var(--box-shadow-sm);
  border: none;
  overflow: hidden;
  transition: var(--transition-all);
}

.supplier-card:hover {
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

.supplier-pagination {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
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
  .supplier-list {
    padding: 16px;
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
  
  .pagination-section {
    justify-content: center;
  }
}
</style>