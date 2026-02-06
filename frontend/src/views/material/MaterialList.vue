<template>
  <div class="material-list">
    <!-- 标题区域 -->
    <div class="page-title">
      <el-icon><Collection /></el-icon>
      <span>材料列表</span>
    </div>
    
    <!-- 搜索区域 - 第二排 -->
    <div class="search-section">
      <el-form :model="searchForm" class="search-form">
        <div class="search-row gap-16">
          <el-form-item label="材料名称" class="search-item">
            <el-input v-model="searchForm.name" placeholder="请输入材料名称" size="large" />
          </el-form-item>
          <el-form-item label="材料类型" class="search-item">
            <el-select v-model="searchForm.type" placeholder="请选择材料类型" clearable size="large">
              <el-option 
                v-for="option in materialTypeOptions" 
                :key="option.value" 
                :label="option.label" 
                :value="option.value" 
              />
            </el-select>
          </el-form-item>
          <el-form-item label="品牌" class="search-item">
            <el-select v-model="searchForm.brand" placeholder="请选择品牌" clearable size="large">
              <el-option 
                v-for="option in materialBrandOptions" 
                :key="option.value" 
                :label="option.label" 
                :value="option.value" 
              />
            </el-select>
          </el-form-item>
          <el-form-item label="批次号" class="search-item">
            <el-input v-model="searchForm.batchNumber" placeholder="请输入批次号" size="large" />
          </el-form-item>
          <div class="search-actions gap-12">
            <el-button type="primary" size="large" @click="handleSearch">
              <el-icon><Search /></el-icon>
              <span>搜索</span>
            </el-button>
            <el-button size="large" @click="handleReset">
              <el-icon><Refresh /></el-icon>
              <span>重置</span>
            </el-button>
          </div>
          <div class="export-section">
            <el-dropdown>
              <el-button type="success" size="large" class="export-button">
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
    
    <!-- 操作按钮区域 - 第三排 -->
    <div class="action-section">
      <div class="flex-between">
        <div class="total-count">
          共 <span class="text-primary">{{ pagination.total }}</span> 条记录
        </div>
        <div class="action-buttons gap-12">
          <el-button type="primary" size="large" @click="handleAdd" class="add-button">
            <el-icon><Plus /></el-icon>
            <span>添加材料</span>
          </el-button>
        </div>
      </div>
    </div>
    
    <!-- 内容区域 -->
    <div class="content-section">
      <!-- 表格数据 -->
      <el-table 
        :data="tableData" 
        style="width: 100%"
        stripe
        :row-class-name="tableRowClassName"
        class="material-table"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="材料名称" min-width="120" />
        <el-table-column prop="type" label="类型" min-width="100" />
        <el-table-column prop="brand" label="品牌" min-width="100" />
        <el-table-column prop="color" label="颜色" min-width="100" />
        <el-table-column prop="weight" label="重量(kg)" min-width="100" />
        <el-table-column prop="meltingPoint" label="熔点(°C)" min-width="100" />
        <el-table-column prop="diameter" label="直径(mm)" min-width="100" />
        <el-table-column prop="stockQuantity" label="库存数量" min-width="100">
          <template #default="scope">
            <span :class="{
              'text-warning': scope.row.stockQuantity < 10,
              'text-danger': scope.row.stockQuantity < 5,
              'text-success': scope.row.stockQuantity >= 10
            }">
              {{ scope.row.stockQuantity || 0 }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="unitPrice" label="单价" min-width="100" />
        <el-table-column prop="batchNumber" label="批次号" min-width="120" />
        <el-table-column prop="productionDate" label="生产日期" width="160">
          <template #default="scope">
            {{ scope.row.productionDate || '' }}
          </template>
        </el-table-column>
        <el-table-column prop="expiryDate" label="有效期" width="160">
          <template #default="scope">
            <span :class="{
              'text-danger': isExpired(scope.row.expiryDate)
            }">
              {{ scope.row.expiryDate || '' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="200">
          <template #default="scope">
            {{ scope.row.createTime ? scope.row.createTime.replace('T', ' ') : '' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <div class="table-actions gap-8">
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
      <div class="pagination-section">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          class="material-pagination"
        />
      </div>
    </div>
  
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
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

import { getMaterialList, deleteMaterial, getMaterialTypes } from '@/api/material'
import { exportExcelWithHeaders } from '@/utils/exportExcel'

export default {
  name: 'MaterialListView',
  setup() {
    const router = useRouter()
    const tableData = ref([])
    
    const materialTypeOptions = ref([])
    const materialBrandOptions = ref([])
    
    const searchForm = reactive({
      name: '',
      type: '',
      brand: '',
      batchNumber: ''
    })
    
    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })
    
    // 表格行样式
    const tableRowClassName = ({ row }) => {
      if (isExpired(row.expiryDate)) {
        return 'expired-row';
      }
      if (row.stockQuantity < 5) {
        return 'low-stock-row';
      }
      return '';
    };
    
    // 判断材料是否过期
    const isExpired = (expiryDate) => {
      if (!expiryDate) return false;
      const today = new Date();
      today.setHours(0, 0, 0, 0);
      const expiry = new Date(expiryDate);
      return expiry < today;
    };
    
    // 获取材料类型列表
    const fetchMaterialTypes = async () => {
      try {
        const response = await getMaterialTypes()
        if (response.code === 200) {
          materialTypeOptions.value = response.data.map(type => ({
            value: type,
            label: type
          }))
        }
      } catch (error) {
        ElMessage.error('获取材料类型失败')
      }
    }
    
    // 获取材料品牌列表
    const fetchMaterialBrands = async () => {
      try {
        const response = await getMaterialList({ page: 1, limit: 10000 }) // 获取所有材料
        if (response.code === 200) {
          const brands = [...new Set(response.data
            .map(item => item.brand)
            .filter(brand => brand && brand.trim() !== ''))]
            .sort()
          
          materialBrandOptions.value = brands.map(brand => ({
            value: brand,
            label: brand
          }))
        }
      } catch (error) {
        ElMessage.error('获取材料品牌失败')
      }
    }
    
    // 获取材料列表
    const fetchMaterialList = () => {
      const params = {
        page: pagination.currentPage,
        limit: pagination.pageSize,
        name: searchForm.name || undefined,
        type: searchForm.type || undefined,
        brand: searchForm.brand || undefined,
        batchNumber: searchForm.batchNumber || undefined
      }
      
      getMaterialList(params)
        .then(response => {
          if (response.code === 200) {
            tableData.value = response.data
            pagination.total = response.count
          } else {
            ElMessage.error(response.msg || '获取材料列表失败')
          }
        })
        .catch(() => {
          ElMessage.error('获取材料列表失败')
        })
    }
    
    // 搜索
    const handleSearch = () => {
      pagination.currentPage = 1
      fetchMaterialList()
    }
    
    // 重置
    const handleReset = () => {
      searchForm.name = ''
      searchForm.type = ''
      searchForm.brand = ''
      searchForm.batchNumber = ''
      pagination.currentPage = 1
      fetchMaterialList()
    }
    
    // 添加材料
    const handleAdd = () => {
      router.push('/material/add')
    }
    
    // 编辑材料
    const handleEdit = (row) => {
      router.push(`/material/edit/${row.id}`)
    }
    
    // 删除材料
    const handleDelete = (row) => {
      ElMessageBox.confirm(`确定要删除材料 "${row.name}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteMaterial(row.id)
          .then(response => {
            if (response.code === 200) {
              ElMessage.success('删除成功')
              fetchMaterialList()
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
      fetchMaterialList()
    }
    
    const handleCurrentChange = (val) => {
      pagination.currentPage = val
      fetchMaterialList()
    }
    
    onMounted(() => {
      fetchMaterialTypes()
      fetchMaterialBrands()
      fetchMaterialList()
    })
    
    // 响应式变量用于日期筛选
    const exportDateRange = ref({
      startDate: '',
      endDate: '',
      rangeType: 'custom'  // 默认为自定义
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
        'name': '材料名称',
        'type': '类型',
        'brand': '品牌',
        'color': '颜色',
        'weight': '重量(kg)',
        'meltingPoint': '熔点(°C)',
        'diameter': '直径(mm)',
        'stockQuantity': '库存数量',
        'unitPrice': '单价',
        'batchNumber': '批次号',
        'productionDate': '生产日期',
        'expiryDate': '有效期',
        'createTime': '创建时间'
      };
      
      // 转换数据格式以匹配表头
      const exportData = tableData.value.map(item => {
        return {
          ...item,
          weight: item.weight || '',
          meltingPoint: item.meltingPoint || '',
          diameter: item.diameter || '',
          stockQuantity: item.stockQuantity || '',
          unitPrice: item.unitPrice || '',
          productionDate: item.productionDate || '',
          expiryDate: item.expiryDate || '',
          createTime: item.createTime ? item.createTime.replace('T', ' ') : ''
        };
      });
      
      // 如果指定了日期范围，则使用它
      const range = dateRange || exportDateRange.value;
      exportExcelWithHeaders(exportData, '材料列表', headers, 'Sheet1', range);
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
      exportDateRange.value = { startDate: '', endDate: '', rangeType: 'custom' };
    };
    
    return {
      tableData,
      searchForm,
      pagination,
      materialTypeOptions,
      materialBrandOptions,
      exportDateRange,
      exportDialogVisible,
      computedEndDate,
      tableRowClassName,
      isExpired,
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
      fetchMaterialTypes,
      fetchMaterialBrands
    }
  }
}
</script>

<style scoped>
.material-list {
  padding: 24px;
  min-height: calc(100vh - 120px);
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 标题样式 */
.page-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}

/* 搜索区域样式 */
.search-section {
  background-color: var(--background-light);
  padding: 24px;
  border-radius: var(--border-radius);
  margin-bottom: 20px;
  width: 100%;
}

.search-row {
  display: flex;
  flex-wrap: wrap;
  align-items: end;
  justify-content: space-between;
}

.search-item {
  flex: 1;
  min-width: 200px;
  margin-right: 16px;
}

.search-form .el-form-item {
  margin-bottom: 0;
}

.search-form .el-form-item__label {
  font-weight: 500;
  color: var(--text-secondary);
}

.search-actions {
  display: flex;
  align-items: end;
  margin-right: 16px;
}

.export-section {
  display: flex;
  align-items: end;
}

/* 操作区域样式 */
.action-section {
  width: 100%;
  margin-bottom: 20px;
}

.flex-between {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.total-count {
  font-size: 14px;
  color: var(--text-secondary);
}

.total-count .text-primary {
  color: var(--primary-color);
  font-weight: 600;
}

.action-buttons {
  display: flex;
  gap: 12px;
}

.add-button,
.export-button {
  display: flex;
  align-items: center;
  gap: 8px;
  transition: var(--transition);
}

.add-button:hover,
.export-button:hover {
  transform: translateY(-1px);
}

/* 内容区域样式 */
.content-section {
  flex: 1;
  min-height: 0;
  width: 100%;
}

/* 表格样式 */
.el-table {
  border-radius: var(--border-radius);
  overflow: hidden;
  width: 100%;
}

.el-table th {
  font-weight: 600;
  color: var(--text-secondary);
  background-color: var(--background-light) !important;
}

.el-table td {
  color: var(--text-primary);
}

.el-table .expired-row {
  background-color: rgba(225, 29, 72, 0.05) !important;
}

.el-table .low-stock-row {
  background-color: rgba(249, 115, 22, 0.05) !important;
}

.table-actions {
  display: flex;
  gap: 8px;
}

.edit-button,
.delete-button {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 8px;
  transition: var(--transition);
}

.edit-button:hover {
  background-color: var(--primary-light);
}

.delete-button:hover {
  background-color: rgba(225, 29, 72, 0.1);
}

/* 分页样式 */
.pagination-section {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
}

.material-pagination {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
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
  .material-list {
    padding: 16px;
    min-height: calc(100vh - 100px);
  }
  
  .search-section {
    padding: 16px;
  }
  
  .range-group {
    flex-direction: column;
    gap: 8px;
  }
  
  .action-buttons {
    flex-direction: column;
  }
  
  .add-button,
  .export-button {
    width: 100%;
    justify-content: center;
  }
  
  .el-table {
    font-size: 13px;
  }
  
  .el-table th,
  .el-table td {
    padding: 10px 8px;
  }
  
  .table-actions {
    flex-direction: column;
    gap: 4px;
  }
  
  .edit-button,
  .delete-button {
    justify-content: center;
  }
}
</style>