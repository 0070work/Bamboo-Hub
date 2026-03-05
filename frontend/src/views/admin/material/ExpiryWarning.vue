<template>
  <div class="expiry-warning">
    <h1 class="page-title">
      <el-icon><Warning /></el-icon>
      <span>材料过期预警</span>
    </h1>
    
    <el-card class="modern-card">
      <!-- 操作区域 -->
      <div class="function-section mb-24">
        <div class="function-container">
          <div class="total-count">
            共 <span class="text-primary">{{ activeTab === 'expiring' ? expiringTotal : expiredTotal }}</span> 条记录
          </div>
          <div class="action-buttons">
            <el-button 
              type="primary" 
              size="large" 
              @click="refreshData"
              class="modern-button"
            >
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
            <el-dropdown class="export-dropdown">
              <el-button size="large" class="modern-button">
                <el-icon><Download /></el-icon>
                导出 Excel
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="exportData(activeTab)">
                    <el-icon><Document /></el-icon>
                    导出当前数据
                  </el-dropdown-item>
                  <el-dropdown-item @click="showExportDialog">
                    <el-icon><Calendar /></el-icon>
                    按日期导出
                  </el-dropdown-item>
                  <el-dropdown-item @click="exportAllData">
                    <el-icon><DataAnalysis /></el-icon>
                    导出全部数据
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </div>
      
      <!-- 标签页内容 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange" class="modern-tabs">
          <el-tab-pane label="即将过期" name="expiring">
            <el-alert
              title="即将过期的材料"
              type="warning"
              description="以下材料在指定时间内即将过期，请及时处理"
              show-icon
              class="mb-20"
            />
          
          <!-- 表格数据 -->
          <el-table 
            :data="expiringMaterials" 
            v-loading="expiringLoading" 
            style="width: 100%"
            class="modern-table"
          >
            <el-table-column prop="batch.id" label="批次 ID" width="80" />
            <el-table-column prop="material.name" label="材料名称" min-width="120" />
            <el-table-column prop="material.type" label="类型" min-width="100" />
            <el-table-column prop="batch.batchNumber" label="批次号" min-width="120" />
            <el-table-column prop="batch.expiryDate" label="有效期" width="160">
              <template #default="scope">
                {{ scope.row.batch.expiryDate || '-' }}
              </template>
            </el-table-column>
            <el-table-column label="距离过期" width="120">
              <template #default="scope">
                <el-tag 
                  :type="getDaysToExpiryTagType(scope.row.batch.expiryDate)"
                  class="status-tag"
                >
                  {{ getDaysToExpiry(scope.row.batch.expiryDate) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="batch.quantity" label="批次库存" min-width="100" />
          </el-table>
          
          <!-- 分页 -->
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="expiringPage"
              v-model:page-size="expiringPageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="expiringTotal"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleExpiringSizeChange"
              @current-change="handleExpiringCurrentChange"
              class="modern-pagination"
            />
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="已过期" name="expired">
            <el-alert
              title="已过期的材料"
              type="error"
              description="以下材料已过期，请立即处理"
              show-icon
              class="mb-20"
            />
          
          <!-- 表格数据 -->
          <el-table 
            :data="expiredMaterials" 
            v-loading="expiredLoading" 
            style="width: 100%"
            class="modern-table"
          >
            <el-table-column prop="batch.id" label="批次 ID" width="80" />
            <el-table-column prop="material.name" label="材料名称" min-width="120" />
            <el-table-column prop="material.type" label="类型" min-width="100" />
            <el-table-column prop="batch.batchNumber" label="批次号" min-width="120" />
            <el-table-column prop="batch.expiryDate" label="有效期" width="160">
              <template #default="scope">
                {{ scope.row.batch.expiryDate || '-' }}
              </template>
            </el-table-column>
            <el-table-column label="过期天数" width="120">
              <template #default="scope">
                <el-tag type="error" class="status-tag">
                  已过期 {{ getDaysSinceExpiry(scope.row.batch.expiryDate) }} 天
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="batch.quantity" label="批次库存" min-width="100" />
          </el-table>
          
          <!-- 分页 -->
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="expiredPage"
              v-model:page-size="expiredPageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="expiredTotal"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleExpiredSizeChange"
              @current-change="handleExpiredCurrentChange"
              class="modern-pagination"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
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
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getExpiringMaterials, getExpiredMaterials } from '@/api/expiryWarning'
import { exportExcelWithHeaders } from '@/utils/exportExcel'
import {
  Warning,
  Download,
  ArrowDown,
  Refresh,
  Document,
  Calendar,
  DataAnalysis
} from '@element-plus/icons-vue'


export default {
  name: 'ExpiryWarningView',
  components: {
    Warning,
    Download,
    ArrowDown,
    Refresh,
    Document,
    Calendar,
    DataAnalysis
  },
  setup() {
    const activeTab = ref('expiring')
    
    // 即将过期材料相关
    const expiringMaterials = ref([])
    const expiringLoading = ref(false)
    const expiringPage = ref(1)
    const expiringPageSize = ref(10)
    const expiringTotal = ref(0)
    
    // 已过期材料相关
    const expiredMaterials = ref([])
    const expiredLoading = ref(false)
    const expiredPage = ref(1)
    const expiredPageSize = ref(10)
    const expiredTotal = ref(0)
    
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
    
    // 获取即将过期的材料
    const fetchExpiringMaterials = async () => {
      expiringLoading.value = true
      try {
        const params = {
          // 默认查询7天内即将过期的材料
          days: 7
        }
        const response = await getExpiringMaterials(params)
        if (response.code === 200) {
          expiringMaterials.value = response.data
          expiringTotal.value = response.count
        } else {
          ElMessage.error(response.msg || '获取即将过期材料失败')
        }
      } catch (error) {
        ElMessage.error('获取即将过期材料失败')
      } finally {
        expiringLoading.value = false
      }
    }
    
    // 获取已过期的材料
    const fetchExpiredMaterials = async () => {
      expiredLoading.value = true
      try {
        const response = await getExpiredMaterials()
        if (response.code === 200) {
          expiredMaterials.value = response.data
          expiredTotal.value = response.count
        } else {
          ElMessage.error(response.msg || '获取已过期材料失败')
        }
      } catch (error) {
        ElMessage.error('获取已过期材料失败')
      } finally {
        expiredLoading.value = false
      }
    }
    
    // 计算距离过期天数
    const getDaysToExpiry = (expiryDate) => {
      if (!expiryDate) return '-'
      
      const today = new Date()
      today.setHours(0, 0, 0, 0)
      const expiry = new Date(expiryDate)
      expiry.setHours(0, 0, 0, 0)
      
      const diffTime = expiry.getTime() - today.getTime()
      const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
      
      return diffDays > 0 ? `还剩 ${diffDays} 天` : '已过期'
    }
    
    // 计算过期天数
    const getDaysSinceExpiry = (expiryDate) => {
      if (!expiryDate) return 0
      
      const today = new Date()
      today.setHours(0, 0, 0, 0)
      const expiry = new Date(expiryDate)
      expiry.setHours(0, 0, 0, 0)
      
      const diffTime = today.getTime() - expiry.getTime()
      const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
      
      return diffDays > 0 ? diffDays : 0
    }
    
    // 获取距离过期天数的标签类型
    const getDaysToExpiryTagType = (expiryDate) => {
      if (!expiryDate) return 'info'
      
      const today = new Date()
      today.setHours(0, 0, 0, 0)
      const expiry = new Date(expiryDate)
      expiry.setHours(0, 0, 0, 0)
      
      const diffTime = expiry.getTime() - today.getTime()
      const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
      
      // 已过期
      if (diffDays <= 0) return 'error'
      // 3 天内过期
      if (diffDays <= 3) return 'error'
      // 7 天内过期
      if (diffDays <= 7) return 'warning'
      // 安全
      return 'success'
    }
    
    // 切换标签页
    const handleTabChange = (tabName) => {
      // 使用 nextTick 确保 DOM 更新完成
      nextTick(() => {
        if (tabName === 'expiring') {
          fetchExpiringMaterials()
        } else if (tabName === 'expired') {
          fetchExpiredMaterials()
        }
      })
    }
    
    // 刷新数据
    const refreshData = () => {
      if (activeTab.value === 'expiring') {
        fetchExpiringMaterials()
      } else {
        fetchExpiredMaterials()
      }
    }
    
    // 即将过期分页相关
    const handleExpiringSizeChange = (val) => {
      expiringPageSize.value = val
      fetchExpiringMaterials()
    }
    
    const handleExpiringCurrentChange = (val) => {
      expiringPage.value = val
      fetchExpiringMaterials()
    }
    
    // 已过期分页相关
    const handleExpiredSizeChange = (val) => {
      expiredPageSize.value = val
      fetchExpiredMaterials()
    }
    
    const handleExpiredCurrentChange = (val) => {
      expiredPage.value = val
      fetchExpiredMaterials()
    }
    
    // 导出数据函数
    const exportData = async (tabName) => {
      try {
        let data = []
        let filename = ''
        
        if (tabName === 'expiring') {
          data = expiringMaterials.value
          filename = `即将过期材料_${new Date().toISOString().slice(0, 10)}.xlsx`
        } else {
          data = expiredMaterials.value
          filename = `已过期材料_${new Date().toISOString().slice(0, 10)}.xlsx`
        }
        
        if (data.length === 0) {
          ElMessage.warning('暂无数据可导出')
          return
        }
        
        // 准备导出数据
        const exportData = data.map(item => ({
          '批次 ID': item.batch.id,
          '材料名称': item.material.name,
          '类型': item.material.type,
          '批次号': item.batch.batchNumber,
          '有效期': item.batch.expiryDate || '-',
          '批次库存': item.batch.quantity,
          '距离过期': tabName === 'expiring' ? getDaysToExpiry(item.batch.expiryDate) : `已过期 ${getDaysSinceExpiry(item.batch.expiryDate)} 天`
        }))
        
        const headers = {
          '批次 ID': '批次 ID',
          '材料名称': '材料名称',
          '类型': '类型',
          '批次号': '批次号',
          '有效期': '有效期',
          '批次库存': '批次库存',
          '距离过期': '距离过期'
        };
        exportExcelWithHeaders(exportData, filename.replace('.xlsx', ''), headers, 'Sheet1')
        ElMessage.success('导出成功')
      } catch (error) {
        ElMessage.error('导出失败: ' + error.message)
      }
    }
    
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
        )
        
        if (confirmed) {
          // 这里可以调用API获取全部数据进行导出
          ElMessage.info('正在准备导出全部数据...')
          // 实际实现中需要调用后端API获取全部数据
        }
      } catch (error) {
        // 用户取消操作
      }
    }
    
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
        // 这里可以根据日期范围从后端获取特定时间段的数据
        // 由于目前的API没有直接支持日期范围查询，我们使用现有数据进行筛选
        let data = [];
        if (activeTab.value === 'expiring') {
          data = expiringMaterials.value;
        } else {
          data = expiredMaterials.value;
        }
        
        // 根据日期范围筛选数据
        const startDate = new Date(dateRange.startDate);
        const endDate = new Date(dateRange.endDate);
        // 设置为当天结束时间
        endDate.setHours(23, 59, 59, 999);
        
        const filteredData = data.filter(item => {
          const itemDate = new Date(item.batch.expiryDate);
          return itemDate >= startDate && itemDate <= endDate;
        });
        
        if (filteredData.length === 0) {
          ElMessage.warning('指定日期范围内暂无数据可导出');
          return;
        }
        
        // 准备导出数据
        const exportData = filteredData.map(item => ({
          '批次 ID': item.batch.id,
          '材料名称': item.material.name,
          '类型': item.material.type,
          '批次号': item.batch.batchNumber,
          '有效期': item.batch.expiryDate || '-',
          '批次库存': item.batch.quantity,
          '距离过期': activeTab.value === 'expiring' ? getDaysToExpiry(item.batch.expiryDate) : `已过期 ${getDaysSinceExpiry(item.batch.expiryDate)} 天`
        }));
        
        const headers = {
          '批次 ID': '批次 ID',
          '材料名称': '材料名称',
          '类型': '类型',
          '批次号': '批次号',
          '有效期': '有效期',
          '批次库存': '批次库存',
          '距离过期': '距离过期'
        };
        
        const filename = activeTab.value === 'expiring' ? 
          `即将过期材料_${dateRange.startDate}_至_${dateRange.endDate}` : 
          `已过期材料_${dateRange.startDate}_至_${dateRange.endDate}`;
        
        exportExcelWithHeaders(exportData, filename, headers, 'Sheet1', dateRange);
        ElMessage.success('导出成功');
      } catch (error) {
        ElMessage.error('导出失败: ' + error.message);
      }
    };
    
    // 关闭导出对话框
    const closeExportDialog = () => {
      exportDialogVisible.value = false;
      exportDateRange.value = { startDate: '', endDate: '', rangeType: 'custom' };
      computedEndDate.value = '';
    };
    
    onMounted(() => {
      fetchExpiringMaterials()
    })
    
    return {
      activeTab,
      expiringMaterials,
      expiringLoading,
      expiringPage,
      expiringPageSize,
      expiringTotal,
      expiredMaterials,
      expiredLoading,
      expiredPage,
      expiredPageSize,
      expiredTotal,
      exportDateRange,
      exportDialogVisible,
      computedEndDate,
      getDaysToExpiry,
      getDaysSinceExpiry,
      getDaysToExpiryTagType,
      handleTabChange,
      refreshData,
      handleExpiringSizeChange,
      handleExpiringCurrentChange,
      handleExpiredSizeChange,
      handleExpiredCurrentChange,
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
.expiry-warning {
  background-color: var(--bg-color);
  padding: var(--page-padding);
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 24px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-title .el-icon {
  font-size: 28px;
  color: var(--primary-color);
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
  position: relative;
}

.function-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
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

.modern-button {
  transition: var(--transition-all);
}

.modern-button:hover {
  transform: translateY(-1px);
}

.export-dropdown {
  margin-left: 8px;
}

.mb-20 {
  margin-bottom: 20px;
}

.mb-24 {
  margin-bottom: 24px;
}

.modern-tabs {
  margin-top: 16px;
}

.modern-table {
  border-radius: var(--border-radius-md);
  overflow: hidden;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  padding-top: 20px;
  border-top: 1px solid var(--border-color);
  margin-top: 24px;
}

.modern-pagination {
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
  .function-container {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
  }
  
  .action-buttons {
    justify-content: flex-start;
  }
}

@media (max-width: 768px) {
  .expiry-warning {
    padding: 16px;
  }
  
  .page-title {
    font-size: 18px;
  }
  
  .range-group {
    flex-direction: column;
    gap: 8px;
  }
  
  .action-buttons {
    flex-direction: column;
  }
  
  .modern-button {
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
  
  .pagination-container {
    justify-content: center;
  }
}
</style>