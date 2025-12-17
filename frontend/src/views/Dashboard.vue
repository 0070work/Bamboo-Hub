<template>
  <div class="dashboard-container">
    <!-- 左侧图表区域 -->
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
    
    <!-- 右侧数据区域 -->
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
</template>

<script>
import { ref, onMounted, computed, nextTick } from 'vue'

export default {
  name: 'DashboardView',
  setup() {
    const chartRef = ref(null)
    const currentUser = JSON.parse(localStorage.getItem('user') || '{}')
    
    // 图表标题
    const chartTitle = computed(() => {
      return currentUser.role === 'admin' ? '库存总量统计' : '出库数量统计'
    })
    
    // 数据标题
    const dataTitle = computed(() => {
      return currentUser.role === 'admin' ? '系统概览' : '材料信息'
    })
    
    // 右侧数据列表
    const dataList = computed(() => {
      if (currentUser.role === 'admin') {
        return [
          { key: 'totalUsers', label: '用户总数', value: '25' },
          { key: 'totalSuppliers', label: '供应商数量', value: '8' },
          { key: 'totalProjects', label: '项目总数', value: '12' },
          { key: 'activeProjects', label: '进行中项目', value: '5' },
          { key: 'totalApplications', label: '申请总数', value: '42' },
          { key: 'pendingApplications', label: '待处理申请', value: '3' }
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
          updateChart()
        } else {
          // 如果DOM元素还没有尺寸，稍后再试
          setTimeout(() => {
            if (chartRef.value && chartRef.value.clientWidth > 0 && chartRef.value.clientHeight > 0) {
              chart = echartsModule.init(chartRef.value)
              updateChart()
            }
          }, 100)
        }
      })
    }
    
    // 更新图表数据
    const updateChart = () => {
      if (!chart) return
      
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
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
            data: ['PLA', 'ABS', 'PETG', 'TPU', '尼龙', '碳纤维', '金属', '木质'],
            axisTick: {
              alignWithLabel: true
            }
          }
        ],
        yAxis: [
          {
            type: 'value'
          }
        ],
        series: [
          {
            name: currentUser.role === 'admin' ? '库存总量' : '出库数量',
            type: 'bar',
            barWidth: '60%',
            data: currentUser.role === 'admin' 
              ? [150, 120, 80, 60, 90, 70, 40, 50] 
              : [30, 25, 20, 15, 18, 12, 8, 10],
            itemStyle: {
              color: '#00AE42'
            }
          }
        ]
      }
      
      chart.setOption(option)
    }
    
    // 窗口大小改变时重置图表
    const resizeChart = () => {
      if (chart) {
        chart.resize()
      }
    }
    
    onMounted(() => {
      // 确保DOM元素已渲染后再初始化图表
      nextTick(() => {
        initChart()
      })
      window.addEventListener('resize', resizeChart)
    })
    
    return {
      chartRef,
      chartTitle,
      dataTitle,
      dataList
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  display: flex;
  height: calc(100vh - 120px);
  gap: 20px;
  padding: 20px;
}

.chart-container {
  flex: 7;
  height: 100%;
}

.data-container {
  flex: 3;
  height: 100%;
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
  min-height: 0;
}

.card-header {
  font-weight: bold;
  font-size: 16px;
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
  
  .chart-container,
  .data-container {
    flex: none;
    width: 100%;
  }
}
</style>