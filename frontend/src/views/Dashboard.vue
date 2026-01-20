<template>
  <div class="dashboard-container">
    <!-- 每日报告摘要区域 -->
    <div class="daily-report-container" v-if="currentUser.role === 'admin'">
      <el-card class="daily-report-card">
        <template #header>
          <div class="card-header">
            <span>每日报告摘要</span>
            <div>
              <el-date-picker
                v-model="reportDate"
                type="date"
                placeholder="选择日期"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                size="small"
                @change="fetchDailyReport"
                style="margin-right: 10px;"
              />
              <el-button size="small" style="background-color: #00ae42; border-color: #00ae42; margin-right: 10px;" @click="refreshData">刷新</el-button>
              <el-button size="small" type="primary" style="background-color: #00ae42; border-color: #00ae42;" @click="goToDailyReport">查看完整报告</el-button>
            </div>
          </div>
        </template>
        <div class="daily-report-content">
          <el-row :gutter="20">
            <el-col :span="4">
              <div class="stat-card">
                <div class="stat-title">入库数量</div>
                <div class="stat-value">{{ dailyReportData.totalInbound || 0 }}</div>
                <div class="stat-desc">今日入库</div>
              </div>
            </el-col>
            <el-col :span="4">
              <div class="stat-card">
                <div class="stat-title">出库数量</div>
                <div class="stat-value">{{ dailyReportData.totalOutbound || 0 }}</div>
                <div class="stat-desc">今日出库</div>
              </div>
            </el-col>
            <el-col :span="4">
              <div class="stat-card">
                <div class="stat-title">库存净变</div>
                <div class="stat-value">{{ dailyReportData.totalStockChange || 0 }}</div>
                <div class="stat-desc">入库-出库</div>
              </div>
            </el-col>
            <el-col :span="4">
              <div class="stat-card">
                <div class="stat-title">待审批</div>
                <div class="stat-value">{{ dailyReportData.pendingApplications || 0 }}</div>
                <div class="stat-desc">待处理申请</div>
              </div>
            </el-col>
            <el-col :span="4">
              <div class="stat-card">
                <div class="stat-title">已批准</div>
                <div class="stat-value">{{ dailyReportData.approvedApplications || 0 }}</div>
                <div class="stat-desc">今日批准</div>
              </div>
            </el-col>
            <el-col :span="4">
              <div class="stat-card">
                <div class="stat-title">活跃项目</div>
                <div class="stat-value">{{ dailyReportData.activeProjects || 0 }}</div>
                <div class="stat-desc">进行中项目</div>
              </div>
            </el-col>
          </el-row>
        </div>
      </el-card>
    </div>
    
    <!-- 主要内容区域：图表和数据区域上下排列 -->
    <div class="main-content-container">
      <!-- 图表区域：占50%高度 -->
      <div class="chart-container">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>{{ chartTitle }}</span>
            </div>
          </template>
          <div ref="chartRef" class="chart-wrapper"></div>
        </el-card>
      </div>
      
      <!-- 数据区域：占50%高度 -->
      <div class="data-container">
        <el-card class="data-card">
          <template #header>
            <div class="card-header">
              <span>{{ dataTitle }}</span>
            </div>
          </template>
          <div class="data-content">
            <el-row :gutter="20">
              <el-col :span="12" v-for="item in dataList" :key="item.key">
                <div class="data-item">
                  <div class="data-label">{{ item.label }}</div>
                  <div class="data-value">{{ item.value }}</div>
                </div>
              </el-col>
            </el-row>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, computed, nextTick } from 'vue'
import { getAdminStats, getMaterialInventoryStats, getInventoryWarnings } from '@/api/dashboard'
import { useRouter } from 'vue-router'
import { getDailyReport } from '@/api/dailyReport'

export default {
  name: 'DashboardView',
  setup() {
    const chartRef = ref(null)
    const currentUser = JSON.parse(localStorage.getItem('user') || '{}')
    const dashboardStats = ref({})
    const materialInventoryStats = ref({})
    const dailyReportData = ref({})
    const reportDate = ref(new Date().toISOString().split('T')[0])
    
    // 图表标题
    const chartTitle = computed(() => {
      return currentUser.role === 'admin' ? 'AI预测库存变化趋势' : 'AI预测出库数量统计'
    })
    
    // 数据标题
    const dataTitle = computed(() => {
      return currentUser.role === 'admin' ? '系统概览' : '材料信息'
    })
    
    // 右侧数据列表
    const dataList = computed(() => {
      if (currentUser.role === 'admin') {
        return [
          { key: 'totalUsers', label: '用户总数', value: dashboardStats.value.totalUsers || 0 },
          { key: 'totalSuppliers', label: '供应商数量', value: dashboardStats.value.totalSuppliers || 0 },
          { key: 'totalMaterials', label: '材料种类', value: dashboardStats.value.totalMaterials || 0 },
          { key: 'totalProjects', label: '项目总数', value: dashboardStats.value.totalProjects || 0 },
          { key: 'activeProjects', label: '进行中项目', value: dashboardStats.value.activeProjects || 0 },
          { key: 'totalApplications', label: '申请总数', value: dashboardStats.value.totalApplications || 0 },
          { key: 'pendingApplications', label: '待处理申请', value: dashboardStats.value.pendingApplications || 0 }
        ]
      } else {
        return [
          { key: 'material1', label: 'PLA材料', value: '白色, 1.75mm' },
          { key: 'material2', label: 'ABS材料', value: '黑色, 1.75mm' },
          { key: 'material3', label: 'PETG材料', value: '透明, 1.75mm' },
          { key: 'material4', label: 'TPU材料', value: '柔性, 1.75mm' },
          { key: 'material5', label: '尼龙材料', value: '白色, 1.75mm' },
          { key: 'material6', label: '碳纤维材料', value: '黑色, 1.75mm' }
        ]
      }
    })
    
    let chart = null
    
    // 初始化图表
    const initChart = () => {
      // 动态导入echarts以避免在不支持的环境中报错
      import('echarts').then((echartsModule) => {
        // 确保DOM元素已渲染且有尺寸
        if (chartRef.value && chartRef.value.clientWidth > 0 && chartRef.value.clientHeight > 0) {
          chart = echartsModule.init(chartRef.value)
          // 初始化时先显示空图表，等数据获取后再更新
          updateChart()
        } else {
          // 如果DOM元素还没有尺寸，稍后再试
          setTimeout(() => {
            if (chartRef.value && chartRef.value.clientWidth > 0 && chartRef.value.clientHeight > 0) {
              chart = echartsModule.init(chartRef.value)
              // 初始化时先显示空图表，等数据获取后再更新
              updateChart()
            }
          }, 100)
        }
      })
    }
    
    // 更新图表数据
    const updateChart = () => {
      if (!chart) return
      
      // 准备图表数据（按时间分组的库存变化）
      let rawDates = Object.keys(materialInventoryStats.value)
      let inventoryData = rawDates.map(date => 
        materialInventoryStats.value[date] || 0
      )
      
      // 将 MM-dd 格式的日期转换为完整的日期格式
      const today = new Date();
      const currentYear = today.getFullYear();
      const currentMonth = today.getMonth(); // 0-based
      
      // 将 MM-dd 转换为 YYYY-MM-dd 格式，智能处理跨年情况
      let dates = rawDates.map(rawDate => {
        const [month, day] = rawDate.split('-').map(Number);
        let year = currentYear;
        
        // 如果当前是1月份且数据是12月份的，则认为是去年的数据
        if (currentMonth === 0 && month === 12) {
          year = currentYear - 1;
        }
        
        const fullDate = `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
        return fullDate;
      });
      
      // 确保日期按升序排列
      const dateValuePairs = dates.map((date, index) => ({
        date,
        value: inventoryData[index]
      })).sort((a, b) => new Date(a.date) - new Date(b.date));
      
      dates = dateValuePairs.map(item => item.date);
      inventoryData = dateValuePairs.map(item => item.value);
      
      // 计算线性回归预测
      const calculateLinearRegression = (values) => {
        if (values.length < 2) return [];
        
        // 使用索引作为x值
        const xValues = Array.from({length: values.length}, (_, i) => i);
        const yValues = values;

        const n = xValues.length;
        
        // 计算平均值
        const xMean = xValues.reduce((a, b) => a + b, 0) / n;
        const yMean = yValues.reduce((a, b) => a + b, 0) / n;
        
        // 计算斜率和截距
        let numerator = 0;
        let denominator = 0;
        for (let i = 0; i < n; i++) {
          numerator += (xValues[i] - xMean) * (yValues[i] - yMean);
          denominator += Math.pow(xValues[i] - xMean, 2);
        }
        
        if (denominator === 0) return [];
        
        const slope = numerator / denominator;
        const intercept = yMean - slope * xMean;
        
        // 预测未来3个时间点
        const futurePoints = [];
        for (let i = 1; i <= 3; i++) {
          const nextX = xValues[n - 1] + i; // 假设x是递增的时间序列
          const predictedY = slope * nextX + intercept;
          futurePoints.push(Math.max(0, Math.round(predictedY))); // 确保非负值
        }
        
        return futurePoints;
      };
      
      // 计算线性回归预测
      const prediction = calculateLinearRegression(inventoryData);
      const predictedDates = [];
      const lastDate = dates.length > 0 ? new Date(dates[dates.length - 1]) : new Date();
      for (let i = 1; i <= 3; i++) {
        const nextDate = new Date(lastDate);
        nextDate.setDate(nextDate.getDate() + i);
        predictedDates.push(nextDate.toISOString().split('T')[0]); // YYYY-MM-DD格式
      }
      const extendedDates = [...dates, ...predictedDates];
      
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'cross'
          }
        },
        legend: {
          data: [currentUser.role === 'admin' ? '库存总量' : '出库数量', 'AI预测']
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: [
          {
            type: 'category',
            data: extendedDates,
            axisTick: {
              alignWithLabel: true
            }
          }
        ],
        yAxis: [
          {
            type: 'value',
            min: 'dataMin', // 设置Y轴最小值为数据最小值
            max: function(value) {
              // 避免浮点数精度问题，对计算结果进行四舍五入
              return Math.ceil(value.max * 1.1);
            },
            axisLabel: {
              // 格式化Y轴标签，避免显示过多小数位
              formatter: function(value) {
                return Math.round(value * 100) / 100; // 保留两位小数
              }
            }
          }
        ],
        series: [
          {
            name: currentUser.role === 'admin' ? '库存总量' : '出库数量',
            type: 'line',
            smooth: true,
            data: [...inventoryData, ...Array(3).fill(null)], // 填充null使预测数据不会连接到历史数据
            itemStyle: {
              color: '#00AE42'
            },
            lineStyle: {
              color: '#00AE42'
            },
            showSymbol: true
          },
          {
            name: 'AI预测',
            type: 'line',
            smooth: true,
            data: [...Array(dates.length).fill(null), ...prediction], // 在历史数据位置填充null
            itemStyle: {
              color: '#FF6B6B'
            },
            lineStyle: {
              color: '#FF6B6B',
              type: 'dashed'
            },
            showSymbol: true,
            symbol: 'circle',
            symbolSize: 6
          }
        ]
      }
      
      chart.setOption(option)
      
      // 尝试手动触发图表渲染
      setTimeout(() => {
        if (chart) {
          chart.resize()
        }
      }, 100)
    }
    
    // 窗口大小改变时重置图表
    const resizeChart = () => {
      if (chart) {
        chart.resize()
      }
    }
    

    // 获取仪表盘统计数据
    const fetchDashboardStats = async () => {
      if (currentUser.role === 'admin') {
        try {
          const statsResponse = await getAdminStats()
          if (statsResponse.code === 200) {
            dashboardStats.value = statsResponse.data
          }
          
          const inventoryResponse = await getMaterialInventoryStats()
          if (inventoryResponse.code === 200) {
            materialInventoryStats.value = inventoryResponse.data
            // 数据获取完成后，确保图表被更新
            nextTick(() => {
              updateChart()
            })
          } else {
            // 如果API调用失败，仍然尝试更新图表以显示默认数据
            nextTick(() => {
              updateChart()
            })
          }
        } catch (error) {
          console.error('获取仪表盘数据失败:', error)
          // 出错时也尝试更新图表以显示默认数据
          nextTick(() => {
            updateChart()
          })
        }
      }
    }
    
    // 获取库存预警信息
    const fetchInventoryWarnings = async () => {
      if (currentUser.role === 'admin') {
        try {
          const warningsResponse = await getInventoryWarnings()
          if (warningsResponse.code === 200) {
            console.log('库存预警信息:', warningsResponse);
          }
        } catch (error) {
          console.error('获取库存预警信息失败:', error)
        }
      }
    }
    
    onMounted(() => {
      // 确保DOM元素已渲染后再初始化图表
      nextTick(() => {
        initChart()
        // 获取仪表盘数据
        fetchDashboardStats()
        // 获取库存预警信息
        fetchInventoryWarnings()
        // 获取每日报告数据
        fetchDailyReport()
      })
      window.addEventListener('resize', resizeChart)
    })
    
    // 刷新数据
    const refreshData = () => {
      fetchDashboardStats()
      fetchInventoryWarnings()
      fetchDailyReport()
      nextTick(() => {
        updateChart()
      })
    }
    
    // 获取每日报告数据
    const fetchDailyReport = async () => {
      if (currentUser.role === 'admin') {
        try {
          const response = await getDailyReport(reportDate.value)
          if (response.code === 200) {
            dailyReportData.value = response.data
          }
        } catch (error) {
          console.error('获取每日报告数据失败:', error)
        }
      }
    }
    
    const router = useRouter()
    
    // 跳转到每日报告页面
    const goToDailyReport = () => {
      router.push('/daily-report')
    }
    
    return {
      chartRef,
      currentUser,
      chartTitle,
      dataTitle,
      dataList,
      dashboardStats,
      materialInventoryStats,
      dailyReportData,
      reportDate,
      fetchDailyReport,
      fetchInventoryWarnings,
      refreshData,
      goToDailyReport,
      router
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  display: flex;
  flex-direction: column;
  min-height: calc(100vh - 120px);
  gap: 20px;
  padding: 20px;
  padding-top: 80px; /* 为固定头部留出空间 */
}

.daily-report-container {
  margin-bottom: 20px;
}

.daily-report-card {
  width: 100%;
}

.daily-report-content {
  padding-top: 10px;
}

.stat-card {
  text-align: center;
  padding: 15px;
  background: #f9f9f9;
  border-radius: 8px;
  border: 1px solid #ebeef5;
  box-shadow: 0 2px 4px rgba(0,0,0,0.12), 0 0 6px rgba(0,0,0,0.04);
  transition: all 0.3s;
}

.stat-card:hover {
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}

.stat-title {
  font-size: 14px;
  color: #666;
  margin-bottom: 5px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 5px;
}

.stat-desc {
  font-size: 12px;
  color: #999;
}

.main-content-container {
  display: flex;
  flex-direction: column;
  flex: 1;
  gap: 20px;
  height: calc(100% - 150px); /* 减去顶部每日报告区域的高度 */
}

.chart-container {
  flex: 1;
  height: 50%;
}

.data-container {
  flex: 1;
  height: 50%;
}

.chart-card,
.data-card {
  height: 100%;
}

.chart-card {
  display: flex;
  flex-direction: column;
}

.chart-wrapper {
  flex: 1;
  min-height: 300px;
  height: 100%;
}

.card-header {
  font-weight: bold;
  font-size: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.data-content {
  height: calc(100% - 20px);
  overflow-y: auto;
}

.data-item {
  padding: 15px 0;
  border-bottom: 1px solid #eee;
}

.data-item:last-child {
  border-bottom: none;
}

.data-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 5px;
}

.data-value {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

@media (max-width: 768px) {
  .dashboard-container {
    flex-direction: column;
  }
  
  .main-content-container {
    height: auto;
  }
  
  .chart-container,
  .data-container {
    height: 400px;
  }
}

/* 针对较大屏幕的响应式设计 */
@media (min-width: 1200px) {
  .dashboard-container {
    flex-direction: column;
  }
  
  .main-content-container {
    height: calc(100% - 150px);
  }
  
  .chart-container,
  .data-container {
    height: 100%;
  }
}
</style>