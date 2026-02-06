<template>
  <div class="inventory-warning-container">
    <!-- 标题区域 -->
    <div class="page-title">
      <el-icon><WarningFilled /></el-icon>
      <span>库存预警管理</span>
    </div>
    
    <!-- 操作区域 - 第二排 -->
    <div class="search-section">
      <div class="flex-between">
        <div class="total-count">
          共 <span class="text-primary">{{ totalWarnings }}</span> 条预警记录
        </div>
        <div class="action-buttons">
          <el-dropdown>
            <el-button 
              size="large"
              class="export-button"
            >
              <el-icon><Download /></el-icon>
              <span>导出</span>
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="exportData">导出当前数据</el-dropdown-item>
                <el-dropdown-item @click="showExportDialog">按日期导出</el-dropdown-item>
                <el-dropdown-item @click="exportAllData">导出全部数据</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </div>
    
    <!-- 刷新按钮区域 - 第三排 -->
    <div class="action-section">
      <el-button 
        type="primary" 
        size="large" 
        @click="refreshWarnings" 
        :loading="loading"
        class="refresh-button"
      >
        <el-icon><Refresh /></el-icon>
        <span>刷新</span>
      </el-button>
    </div>
    
    <!-- 内容区域 -->
    <div class="content-section">
      <el-table 
        :data="warnings" 
        v-loading="loading" 
        element-loading-text="加载中..."
        style="width: 100%"
        stripe
        class="warning-table"
      >
        <el-table-column prop="materialName" label="材料名称" min-width="180" />
        <el-table-column prop="currentStock" label="当前库存" width="120">
          <template #default="scope">
            <span :class="getStockClass(scope.row.currentStock)">{{ scope.row.currentStock }} kg</span>
          </template>
        </el-table-column>
        <el-table-column prop="avgDailyConsumption" label="日均消耗(kg)" width="150" />
        <el-table-column label="预测库存趋势" min-width="200">
          <template #default="scope">
            <div class="prediction-chart">
              <div 
                v-for="(pred, index) in scope.row.predictions.slice(0, 5)" 
                :key="index"
                class="prediction-bar"
                :style="{ height: getBarHeight(pred.predictedStock) + 'px', backgroundColor: getBarColor(pred.predictedStock) }"
                :title="`${pred.date}: ${pred.predictedStock}kg`"
              ></div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button 
              size="small" 
              type="primary" 
              @click="handlePurchase(scope.row)"
              class="purchase-button"
            >
              <el-icon><ShoppingCart /></el-icon>
              <span>采购建议</span>
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-section" v-if="warnings.length > 0">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="totalWarnings"
          class="warning-pagination"
        >
        </el-pagination>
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
            <el-radio label="custom" class="radio-item">自定义结束日期</el-radio>
            <el-radio label="7days" class="radio-item">7天</el-radio>
            <el-radio label="30days" class="radio-item">30天</el-radio>
            <el-radio label="90days" class="radio-item">90天</el-radio>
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
    
    <!-- 采购建议对话框 -->
    <el-dialog 
      v-model="purchaseDialogVisible" 
      title="采购建议" 
      width="500px"
      class="purchase-dialog"
    >
      <div v-if="selectedWarning" class="purchase-content">
        <div class="purchase-item">
          <span class="purchase-label">材料名称：</span>
          <span class="purchase-value">{{ selectedWarning.materialName }}</span>
        </div>
        <div class="purchase-item">
          <span class="purchase-label">当前库存：</span>
          <span class="purchase-value">{{ selectedWarning.currentStock }} kg</span>
        </div>
        <div class="purchase-item">
          <span class="purchase-label">日均消耗：</span>
          <span class="purchase-value">{{ selectedWarning.avgDailyConsumption }} kg/天</span>
        </div>
        <div class="purchase-item">
          <span class="purchase-label">建议采购量：</span>
          <span class="purchase-value purchase-recommended">{{ calculateRecommendedPurchase(selectedWarning) }} kg</span>
        </div>
        <div class="purchase-item">
          <span class="purchase-label">预计可用天数：</span>
          <span class="purchase-value">{{ calculateAvailableDays(selectedWarning) }} 天</span>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button 
            size="large" 
            @click="purchaseDialogVisible = false"
            class="close-button"
          >
            <el-icon><Close /></el-icon>
            <span>关闭</span>
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getInventoryWarnings } from '@/api/dashboard'
import { exportExcelWithHeaders } from '@/utils/exportExcel'
import { 
  WarningFilled, 
  Download, 
  ArrowDown, 
  Refresh, 
  Check, 
  Close, 
  ShoppingCart 
} from '@element-plus/icons-vue'

export default {
  name: 'InventoryWarningView',
  setup() {
    const warnings = ref([])
    const loading = ref(false)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const totalWarnings = ref(0)
    const purchaseDialogVisible = ref(false)
    const selectedWarning = ref(null)
    
    // 导出相关变量
    const exportDateRange = ref({
      startDate: '',
      endDate: '',
      rangeType: 'custom'  // 默认为自定义
    });
    
    // 计算得出的结束日期
    const computedEndDate = ref('');
    
    const exportDialogVisible = ref(false);
    
    // 刷新预警信息
    const refreshWarnings = async () => {
      loading.value = true
      try {
        const response = await getInventoryWarnings()
        if (response.code === 200) {
          warnings.value = response.warnings
          totalWarnings.value = response.warningCount
        }
      } catch (error) {
        console.error('获取库存预警信息失败:', error)
      } finally {
        loading.value = false
      }
    }
    
    // 获取库存文字颜色类
    const getStockClass = (stock) => {
      if (stock < 10) return 'stock-low'
      if (stock < 50) return 'stock-medium'
      return 'stock-normal'
    }
    
    // 获取柱状图高度
    const getBarHeight = (stock) => {
      // 确保高度在10-100像素之间
      return Math.max(10, Math.min(100, Math.abs(stock) / 2))
    }
    
    // 获取柱状图颜色
    const getBarColor = (stock) => {
      if (stock < 0) return '#f56c6c' // 红色表示负库存（异常）
      if (stock < 10) return '#e6a23c' // 黄色表示低库存
      if (stock < 50) return '#409eff' // 蓝色表示中等库存
      return '#67c23a' // 绿色表示充足库存
    }
    
    // 处理采购建议
    const handlePurchase = (warning) => {
      selectedWarning.value = warning
      purchaseDialogVisible.value = true
    }
    
    // 计算建议采购量
    const calculateRecommendedPurchase = (warning) => {
      // 建议至少采购7天的用量，并确保总库存不低于安全阈值
      const sevenDaysConsumption = warning.avgDailyConsumption * 7
      const safetyStock = warning.currentStock * 0.5 // 安全库存为当前库存的50%
      const recommended = Math.max(sevenDaysConsumption, safetyStock)
      return Math.ceil(recommended)
    }
    
    // 计算预计可用天数
    const calculateAvailableDays = (warning) => {
      if (warning.avgDailyConsumption <= 0) return '无限'
      return Math.floor(warning.currentStock / warning.avgDailyConsumption)
    }
    
    // 处理分页大小变化
    const handleSizeChange = (val) => {
      pageSize.value = val
      refreshWarnings()
    }
    
    // 导出当前数据
    const exportData = async () => {
      if (warnings.value.length === 0) {
        ElMessage.warning('暂无数据可导出');
        return;
      }
      
      try {
        // 准备导出数据
        const exportData = warnings.value.map(item => ({
          '材料名称': item.materialName,
          '当前库存': `${item.currentStock} kg`,
          '日均消耗': `${item.avgDailyConsumption} kg/天`,
          '预测可用天数': item.avgDailyConsumption > 0 ? Math.floor(item.currentStock / item.avgDailyConsumption) + ' 天' : '无限',
          '建议采购量': `${Math.ceil(item.avgDailyConsumption * 7)} kg`
        }));
        
        const headers = {
          '材料名称': 'materialName',
          '当前库存': 'currentStock',
          '日均消耗': 'avgDailyConsumption',
          '预测可用天数': 'availableDays',
          '建议采购量': 'recommendedPurchase'
        };
        
        exportExcelWithHeaders(exportData, '库存预警数据', headers, 'Sheet1');
        ElMessage.success('导出成功');
      } catch (error) {
        console.error('导出失败:', error);
        ElMessage.error('导出失败: ' + error.message);
      }
    };
    
    // 导出全部数据
    const exportAllData = async () => {
      try {
        const confirmed = await ElMessageBox.confirm(
          '确定要导出全部数据吗？这可能需要一些时间。',
          '确认导出',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        );
        
        if (confirmed) {
          ElMessage.info('正在准备导出全部数据...');
          // 实际实现中需要调用后端API获取全部数据
        }
      } catch (error) {
        // 用户取消操作
      }
    };
    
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
    
    // 确认按日期导出
    const confirmExportByDate = async () => {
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
      
      // 执行导出
      await exportDataByDate(exportParams);
      exportDialogVisible.value = false;
    };
    
    // 按日期导出数据
    const exportDataByDate = async (dateRange) => {
      try {
        // 由于库存预警数据通常不包含时间戳，这里直接导出当前数据
        // 但在实际应用中，可能需要根据时间范围从后端获取相应数据
        
        if (warnings.value.length === 0) {
          ElMessage.warning('暂无数据可导出');
          return;
        }
        
        // 准备导出数据
        const exportData = warnings.value.map(item => ({
          '材料名称': item.materialName,
          '当前库存': `${item.currentStock} kg`,
          '日均消耗': `${item.avgDailyConsumption} kg/天`,
          '预测可用天数': item.avgDailyConsumption > 0 ? Math.floor(item.currentStock / item.avgDailyConsumption) + ' 天' : '无限',
          '建议采购量': `${Math.ceil(item.avgDailyConsumption * 7)} kg`
        }));
        
        const headers = {
          '材料名称': 'materialName',
          '当前库存': 'currentStock',
          '日均消耗': 'avgDailyConsumption',
          '预测可用天数': 'availableDays',
          '建议采购量': 'recommendedPurchase'
        };
        
        const filename = `库存预警_${dateRange.startDate}_至_${dateRange.endDate}`;
        exportExcelWithHeaders(exportData, filename, headers, 'Sheet1', dateRange);
        ElMessage.success('导出成功');
      } catch (error) {
        console.error('导出失败:', error);
        ElMessage.error('导出失败: ' + error.message);
      }
    };
    
    // 关闭导出对话框
    const closeExportDialog = () => {
      exportDialogVisible.value = false;
      exportDateRange.value = { startDate: '', endDate: '', rangeType: 'custom' };
      computedEndDate.value = '';
    };
    
    // 处理当前页变化
    const handleCurrentChange = (val) => {
      currentPage.value = val
      refreshWarnings()
    }
    
    onMounted(() => {
      refreshWarnings()
    })
    
    return {
      warnings,
      loading,
      currentPage,
      pageSize,
      totalWarnings,
      purchaseDialogVisible,
      selectedWarning,
      exportDateRange,
      exportDialogVisible,
      computedEndDate,
      refreshWarnings,
      getStockClass,
      getBarHeight,
      getBarColor,
      handlePurchase,
      calculateRecommendedPurchase,
      calculateAvailableDays,
      handleSizeChange,
      handleCurrentChange,
      exportData,
      exportAllData,
      showExportDialog,
      confirmExportByDate,
      closeExportDialog,
      onStartDateChange,
      onRangeTypeChange,
      WarningFilled,
      Download,
      ArrowDown,
      Refresh,
      ShoppingCart,
      Check,
      Close
    }
  }
}
</script>

<style scoped>
.inventory-warning-container {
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
  margin-bottom: 8px;
}

/* 搜索区域样式 - 第二排 */
.search-section {
  width: 100%;
  margin-bottom: 16px;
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

/* 操作区域样式 - 第三排 */
.action-section {
  width: 100%;
  margin-bottom: 20px;
}

.action-buttons {
  display: flex;
  gap: 12px;
}

.export-button,
.refresh-button {
  display: flex;
  align-items: center;
  gap: 8px;
  transition: var(--transition);
}

.export-button:hover,
.refresh-button:hover {
  transform: translateY(-1px);
}

/* 内容区域样式 */
.content-section {
  flex: 1;
  min-height: 0;
  width: 100%;
}

.warning-table {
  border-radius: var(--border-radius);
  overflow: hidden;
  width: 100%;
}

.warning-table th {
  font-weight: 600;
  color: var(--text-secondary);
  background-color: var(--background-light) !important;
}

.warning-table td {
  color: var(--text-primary);
}

.prediction-chart {
  display: flex;
  align-items: flex-end;
  height: 120px;
  gap: 2px;
}

.prediction-bar {
  flex: 1;
  min-width: 20px;
  border-radius: 2px 2px 0 0;
  transition: var(--transition);
}

.prediction-bar:hover {
  opacity: 0.8;
  transform: scale(1.05);
}

.stock-low {
  color: var(--danger-color);
  font-weight: 600;
}

.stock-medium {
  color: var(--warning-color);
  font-weight: 600;
}

.stock-normal {
  color: var(--success-color);
}

/* 分页样式 */
.pagination-section {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
}

.warning-pagination {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

/* 导出对话框样式 */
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

.radio-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

.dialog-footer {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  padding: 24px;
  border-top: 1px solid var(--border-color);
}

.cancel-button,
.confirm-button,
.close-button {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 24px;
}

/* 采购建议对话框样式 */
.purchase-dialog {
  border-radius: var(--border-radius-lg);
  overflow: hidden;
}

.purchase-content {
  padding: 24px;
}

.purchase-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding: 12px;
  background-color: var(--background-light);
  border-radius: var(--border-radius-md);
}

.purchase-label {
  font-weight: 600;
  color: var(--text-secondary);
  min-width: 100px;
}

.purchase-value {
  color: var(--text-primary);
  font-weight: 500;
}

.purchase-recommended {
  color: var(--primary-color);
  font-weight: 600;
}

.purchase-button {
  display: flex;
  align-items: center;
  gap: 8px;
  transition: var(--transition);
}

.purchase-button:hover {
  transform: translateY(-1px);
  box-shadow: var(--box-shadow-sm);
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .flex-between {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
  }
  
  .action-buttons {
    justify-content: flex-start;
  }
}

@media (max-width: 768px) {
  .inventory-warning-container {
    padding: 16px;
    min-height: calc(100vh - 100px);
  }
  
  .page-title {
    font-size: 18px;
  }
  
  .action-buttons {
    flex-direction: column;
  }
  
  .export-button,
  .refresh-button {
    width: 100%;
    justify-content: center;
  }
  
  .prediction-chart {
    height: 100px;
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
  .confirm-button,
  .close-button {
    width: 100%;
    justify-content: center;
  }
  
  .purchase-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
}
</style>