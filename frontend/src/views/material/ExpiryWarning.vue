<template>
  <div class="expiry-warning">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>材料过期预警</span>
          <div>
            <el-dropdown>
                        <el-button type="primary" style="background-color: #00ae42; border-color: #00ae42;">
                          导出 <el-icon><arrow-down /></el-icon>
                        </el-button>
                        <template #dropdown>
                          <el-dropdown-menu>
                            <el-dropdown-item @click="exportData(activeTab)">导出当前数据</el-dropdown-item>
                            <el-dropdown-item @click="showExportDialog">按日期导出</el-dropdown-item>
                            <el-dropdown-item @click="exportAllData">导出全部数据</el-dropdown-item>
                          </el-dropdown-menu>
                        </template>
                      </el-dropdown>
                      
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
                      <el-button type="primary" style="background-color: #00ae42; border-color: #00ae42; margin-left: 10px;" @click="refreshData">刷新</el-button>
          </div>
        </div>
      </template>
      
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="即将过期" name="expiring">
          <el-alert
            title="即将过期的材料"
            type="warning"
            description="以下材料在指定时间内即将过期，请及时处理"
            show-icon
            style="margin-bottom: 20px;"
          />
          
          <el-table :data="expiringMaterials" v-loading="expiringLoading" style="width: 100%">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="name" label="材料名称" />
            <el-table-column prop="type" label="类型" />
            <el-table-column prop="batchNumber" label="批次号" />
            <el-table-column prop="expiryDate" label="有效期" width="120">
              <template #default="scope">
                {{ scope.row.expiryDate || '-' }}
              </template>
            </el-table-column>
            <el-table-column label="距离过期" width="120">
              <template #default="scope">
                <el-tag 
                  :type="getDaysToExpiryTagType(scope.row.expiryDate)"
                  effect="dark"
                >
                  {{ getDaysToExpiry(scope.row.expiryDate) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="stockQuantity" label="库存数量" />
          </el-table>
          
          <el-pagination
            v-model:current-page="expiringPage"
            v-model:page-size="expiringPageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="expiringTotal"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleExpiringSizeChange"
            @current-change="handleExpiringCurrentChange"
            style="margin-top: 20px; justify-content: flex-end; display: flex;"
          />
        </el-tab-pane>
        
        <el-tab-pane label="已过期" name="expired">
          <el-alert
            title="已过期的材料"
            type="danger"
            description="以下材料已过期，请立即处理"
            show-icon
            style="margin-bottom: 20px;"
          />
          
          <el-table :data="expiredMaterials" v-loading="expiredLoading" style="width: 100%">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="name" label="材料名称" />
            <el-table-column prop="type" label="类型" />
            <el-table-column prop="batchNumber" label="批次号" />
            <el-table-column prop="expiryDate" label="有效期" width="120">
              <template #default="scope">
                {{ scope.row.expiryDate || '-' }}
              </template>
            </el-table-column>
            <el-table-column label="过期天数" width="120">
              <template #default="scope">
                <el-tag type="danger" effect="dark">
                  已过期 {{ getDaysSinceExpiry(scope.row.expiryDate) }} 天
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="stockQuantity" label="库存数量" />
          </el-table>
          
          <el-pagination
            v-model:current-page="expiredPage"
            v-model:page-size="expiredPageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="expiredTotal"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleExpiredSizeChange"
            @current-change="handleExpiredCurrentChange"
            style="margin-top: 20px; justify-content: flex-end; display: flex;"
          />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getExpiringMaterials, getExpiredMaterials } from '@/api/expiryWarning'
import { exportExcelWithHeaders } from '@/utils/exportExcel'
import { ArrowDown } from '@element-plus/icons-vue'

export default {
  name: 'ExpiryWarningView',
  components: {
    ArrowDown,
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
      rangeType: 'custom'  // 默认为自定义
    });
    
    // 计算得出的结束日期
    const computedEndDate = ref('');
    
    const exportDialogVisible = ref(false);
    
    // 获取即将过期的材料
    const fetchExpiringMaterials = async () => {
      expiringLoading.value = true
      try {
        const params = {
          days: 7 // 默认查询7天内即将过期的材料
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
      
      if (diffDays <= 0) return 'danger' // 已过期
      if (diffDays <= 3) return 'danger' // 3天内过期
      if (diffDays <= 7) return 'warning' // 7天内过期
      return 'success' // 安全
    }
    
    // 切换标签页
    const handleTabChange = (tabName) => {
      if (tabName === 'expiring') {
        fetchExpiringMaterials()
      } else if (tabName === 'expired') {
        fetchExpiredMaterials()
      }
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
          ID: item.id,
          '材料名称': item.name,
          类型: item.type,
          '批次号': item.batchNumber,
          '有效期': item.expiryDate || '-',
          '库存数量': item.stockQuantity,
          '距离过期': tabName === 'expiring' ? getDaysToExpiry(item.expiryDate) : `已过期 ${getDaysSinceExpiry(item.expiryDate)} 天`
        }))
        
        const headers = {
          'ID': 'ID',
          '材料名称': '材料名称',
          '类型': '类型',
          '批次号': '批次号',
          '有效期': '有效期',
          '库存数量': '库存数量',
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
        endDate.setHours(23, 59, 59, 999); // 设置为当天结束时间
        
        const filteredData = data.filter(item => {
          const itemDate = new Date(item.expiryDate);
          return itemDate >= startDate && itemDate <= endDate;
        });
        
        if (filteredData.length === 0) {
          ElMessage.warning('指定日期范围内暂无数据可导出');
          return;
        }
        
        // 准备导出数据
        const exportData = filteredData.map(item => ({
          ID: item.id,
          '材料名称': item.name,
          类型: item.type,
          '批次号': item.batchNumber,
          '有效期': item.expiryDate || '-',
          '库存数量': item.stockQuantity,
          '距离过期': activeTab.value === 'expiring' ? getDaysToExpiry(item.expiryDate) : `已过期 ${getDaysSinceExpiry(item.expiryDate)} 天`
        }));
        
        const headers = {
          'ID': 'ID',
          '材料名称': '材料名称',
          '类型': '类型',
          '批次号': '批次号',
          '有效期': '有效期',
          '库存数量': '库存数量',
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
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.expiry-warning {
  padding: 20px;
}
</style>