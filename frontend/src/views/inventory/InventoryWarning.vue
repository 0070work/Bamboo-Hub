<template>
  <div class="inventory-warning-container">
    <el-card class="warning-card">
      <template #header>
        <div class="card-header">
          <span>库存预警管理</span>
          <div>
            <el-dropdown>
              <el-button type="primary" style="background-color: #00ae42; border-color: #00ae42; margin-right: 10px;">
                导出 <el-icon><arrow-down /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="exportData">导出当前数据</el-dropdown-item>
                  <el-dropdown-item @click="showExportDialog">按日期导出</el-dropdown-item>
                  <el-dropdown-item @click="exportAllData">导出全部数据</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button type="primary" style="background-color: #00ae42; border-color: #00ae42;" @click="refreshWarnings" :loading="loading">刷新</el-button>
          </div>
        </div>
      </template>
      
      <!-- 导出日期筛选对话框 -->
      <el-dialog v-model="exportDialogVisible" title="按日期导出" width="500px" :before-close="closeExportDialog">
        <el-form :model="exportDateRange" label-width="100px">
          <el-form-item label="起始日期">
            <el-date-picker
              v-model="exportDateRange.startDate"
              type="date"
              placeholder="选择起始日期"
              style="width: 100%;"
              @change="onStartDateChange"
            />
          </el-form-item>
          <el-form-item label="时间范围">
            <el-radio-group v-model="exportDateRange.rangeType" @change="onRangeTypeChange">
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
              style="width: 100%;"
            />
          </el-form-item>
          <el-form-item label="结束日期" v-else>
            <el-input
              v-model="computedEndDate"
              readonly
              placeholder="自动计算的结束日期"
              style="width: 100%;"
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="closeExportDialog">取消</el-button>
            <el-button color="#00ae42" @click="confirmExportByDate">确定</el-button>
          </span>
        </template>
      </el-dialog>
      
      <el-table 
        :data="warnings" 
        v-loading="loading" 
        element-loading-text="加载中..."
        style="width: 100%">
        <el-table-column prop="materialName" label="材料名称" width="180" />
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
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button size="small" type="primary" style="background-color: #00ae42; border-color: #00ae42;" @click="handlePurchase(scope.row)">采购建议</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container" v-if="warnings.length > 0">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-sizes="[10, 20, 50]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="totalWarnings">
        </el-pagination>
      </div>
    </el-card>
    
    <!-- 采购建议对话框 -->
    <el-dialog v-model="purchaseDialogVisible" title="采购建议" width="500px">
      <div v-if="selectedWarning">
        <p><strong>材料名称：</strong>{{ selectedWarning.materialName }}</p>
        <p><strong>当前库存：</strong>{{ selectedWarning.currentStock }} kg</p>
        <p><strong>日均消耗：</strong>{{ selectedWarning.avgDailyConsumption }} kg/天</p>
        <p><strong>建议采购量：</strong>{{ calculateRecommendedPurchase(selectedWarning) }} kg</p>
        <p><strong>预计可用天数：</strong>{{ calculateAvailableDays(selectedWarning) }} 天</p>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button style="background-color: #00ae42; border-color: #00ae42;" @click="purchaseDialogVisible = false">关闭</el-button>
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
import { ArrowDown } from '@element-plus/icons-vue'

export default {
  name: 'InventoryWarningView',
  components: {
    ArrowDown,
  },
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
      onRangeTypeChange
    }
  }
}
</script>

<style scoped>
.inventory-warning-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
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
  transition: all 0.3s;
}

.prediction-bar:hover {
  opacity: 0.8;
  transform: scale(1.05);
}

.stock-low {
  color: #f56c6c;
  font-weight: bold;
}

.stock-medium {
  color: #e6a23c;
  font-weight: bold;
}

.stock-normal {
  color: #67c23a;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.dialog-footer {
  text-align: right;
}
</style>