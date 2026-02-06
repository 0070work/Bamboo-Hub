<template>
  <div class="daily-report">
    <!-- 标题区域 -->
    <div class="page-title">
      <el-icon><DataAnalysis /></el-icon>
      <span>每日报告</span>
    </div>
    <div class="page-description">查看指定日期的库存和申请统计数据</div>
    
    <!-- 搜索区域 - 第二排 -->
    <div class="search-section">
      <div class="flex-between">
        <el-form 
          :model="searchForm" 
          inline
          class="search-form"
        >
          <el-form-item label="选择日期" class="search-item">
            <el-date-picker
              v-model="searchForm.date"
              type="date"
              placeholder="选择日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              class="modern-datepicker"
            />
          </el-form-item>
          <el-form-item class="search-actions">
            <el-button 
              type="primary" 
              size="large"
              @click="fetchDailyReport"
              class="search-button"
            >
              <el-icon><Search /></el-icon>
              <span>查询</span>
            </el-button>
            <el-button 
              size="large"
              @click="resetDate"
              class="reset-button"
            >
              <el-icon><Calendar /></el-icon>
              <span>今天</span>
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
    
    <!-- 内容区域 -->
    <div class="content-section">
      <div v-if="report" class="report-content">
        <!-- 第一行统计卡片 -->
        <div class="stat-grid">
          <div class="stat-card">
            <div class="stat-icon">
              <el-icon class="icon-lg"><ArrowUp /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-title">入库数量</div>
              <div class="stat-value">{{ report.totalInbound || 0 }}</div>
              <div class="stat-desc">今日入库总量</div>
            </div>
          </div>
          
          <div class="stat-card">
            <div class="stat-icon">
              <el-icon class="icon-lg"><ArrowDown /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-title">出库数量</div>
              <div class="stat-value">{{ report.totalOutbound || 0 }}</div>
              <div class="stat-desc">今日出库总量</div>
            </div>
          </div>
          
          <div class="stat-card">
            <div class="stat-icon">
              <el-icon class="icon-lg"><TrendCharts /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-title">库存净变</div>
              <div class="stat-value">{{ report.totalStockChange || 0 }}</div>
              <div class="stat-desc">入库-出库</div>
            </div>
          </div>
          
          <div class="stat-card">
            <div class="stat-icon">
              <el-icon class="icon-lg"><Money /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-title">总消耗成本</div>
              <div class="stat-value">¥{{ report.totalOutboundCost || 0 }}</div>
              <div class="stat-desc">今日出库成本</div>
            </div>
          </div>
        </div>
        
        <!-- 第二行统计卡片 -->
        <div class="stat-grid">
          <div class="stat-card">
            <div class="stat-icon">
              <el-icon class="icon-lg"><Timer /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-title">待审批</div>
              <div class="stat-value">{{ report.pendingApplications || 0 }}</div>
              <div class="stat-desc">待处理申请</div>
            </div>
          </div>
          
          <div class="stat-card">
            <div class="stat-icon">
              <el-icon class="icon-lg"><CheckCircle /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-title">已批准</div>
              <div class="stat-value">{{ report.approvedApplications || 0 }}</div>
              <div class="stat-desc">今日批准数</div>
            </div>
          </div>
          
          <div class="stat-card">
            <div class="stat-icon">
              <el-icon class="icon-lg"><Operation /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-title">活跃项目</div>
              <div class="stat-value">{{ report.activeProjects || 0 }}</div>
              <div class="stat-desc">进行中项目</div>
            </div>
          </div>
          
          <div class="stat-card">
            <div class="stat-icon">
              <el-icon class="icon-lg"><Plus /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-title">新增项目</div>
              <div class="stat-value">{{ report.newProjectsToday || 0 }}</div>
              <div class="stat-desc">今日新增</div>
            </div>
          </div>
        </div>
        
        <!-- 表格部分 -->
        <div class="table-grid">
          <div class="table-section">
            <div class="table-header">
              <el-icon><Goods /></el-icon>
              <span>材料使用情况</span>
            </div>
            <el-table 
              :data="materialUsageList" 
              style="width: 100%"
              class="modern-table"
            >
              <el-table-column prop="name" label="材料名称" min-width="180" />
              <el-table-column prop="usage" label="使用量" width="120" />
            </el-table>
          </div>
          
          <div class="table-section">
            <div class="table-header">
              <el-icon><Briefcase /></el-icon>
              <span>项目使用情况</span>
            </div>
            <el-table 
              :data="projectUsageList" 
              style="width: 100%"
              class="modern-table"
            >
              <el-table-column prop="name" label="项目名称" min-width="180" />
              <el-table-column prop="usage" label="使用量" width="120" />
            </el-table>
          </div>
        </div>
      </div>
      
      <div v-else class="no-data">
        <el-empty description="暂无报告数据，请选择日期查询" />
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'

import { getDailyReport } from '@/api/dailyReport'
import {
  DataAnalysis,
  Search,
  Calendar,
  ArrowUp,
  ArrowDown,
  TrendCharts,
  Money,
  Timer,
  CheckCircle,
  Operation,
  Plus,
  Goods,
  Briefcase
} from '@element-plus/icons-vue'

export default {
  name: 'DailyReport',
  components: {
    DataAnalysis,
    Search,
    Calendar,
    ArrowUp,
    ArrowDown,
    TrendCharts,
    Money,
    Timer,
    CheckCircle,
    Operation,
    Plus,
    Goods,
    Briefcase
  },
  setup() {
    const report = ref(null)
    const loading = ref(false)
    
    const searchForm = reactive({
      date: new Date().toISOString().split('T')[0]  // 默认今天
    })
    
    const fetchDailyReport = async () => {
      loading.value = true
      try {
        const response = await getDailyReport(searchForm.date)
        if (response.code === 200) {
          report.value = response.data
          ElMessage.success('获取报告成功')
        } else {
          ElMessage.error(response.msg || '获取报告失败')
        }
      } catch (error) {
        ElMessage.error('获取报告失败')
        console.error(error)
      } finally {
        loading.value = false
      }
    }
    
    const resetDate = () => {
      searchForm.date = new Date().toISOString().split('T')[0]
      fetchDailyReport()
    }
    
    // 将材料使用情况转换为表格格式
    const materialUsageList = computed(() => {
      if (!report.value || !report.value.materialUsage) return []
      return Object.entries(report.value.materialUsage).map(([name, usage]) => ({
        name,
        usage
      }))
    })
    
    // 将项目使用情况转换为表格格式
    const projectUsageList = computed(() => {
      if (!report.value || !report.value.projectUsage) return []
      return Object.entries(report.value.projectUsage).map(([name, usage]) => ({
        name,
        usage
      }))
    })
    
    // 初始化加载今天的数据
    fetchDailyReport()
    
    return {
      report,
      loading,
      searchForm,
      materialUsageList,
      projectUsageList,
      fetchDailyReport,
      resetDate
    }
  }
}
</script>

<style scoped>
.daily-report {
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

.page-description {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 16px;
}

/* 搜索区域样式 */
.search-section {
  width: 100%;
  margin-bottom: 20px;
}

.flex-between {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.search-form {
  width: 100%;
}

.search-item {
  margin-right: 16px;
}

.modern-datepicker {
  width: 200px;
}

.search-button,
.reset-button {
  display: flex;
  align-items: center;
  gap: 8px;
  transition: var(--transition);
}

.search-button:hover,
.reset-button:hover {
  transform: translateY(-1px);
}

/* 内容区域样式 */
.content-section {
  flex: 1;
  min-height: 0;
  width: 100%;
}

.report-content {
  width: 100%;
}

/* 统计卡片样式 */
.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
  margin-bottom: 32px;
}

.stat-card {
  background-color: var(--background-light);
  border-radius: var(--border-radius-lg);
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  transition: var(--transition);
  box-shadow: var(--box-shadow-sm);
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--box-shadow-md);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background-color: var(--primary-color-light);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-icon .icon-lg {
  font-size: 28px;
  color: var(--primary-color);
}

.stat-content {
  flex: 1;
}

.stat-title {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.stat-desc {
  font-size: 12px;
  color: var(--text-tertiary);
}

/* 表格区域样式 */
.table-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 24px;
  margin-top: 32px;
}

.table-section {
  background-color: var(--background-light);
  border-radius: var(--border-radius-lg);
  padding: 24px;
  box-shadow: var(--box-shadow-sm);
}

.table-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-color);
}

.modern-table {
  border-radius: var(--border-radius);
  overflow: hidden;
  width: 100%;
}

.modern-table th {
  font-weight: 600;
  color: var(--text-secondary);
  background-color: var(--background-light) !important;
}

.modern-table td {
  color: var(--text-primary);
}

/* 无数据样式 */
.no-data {
  text-align: center;
  padding: 60px 0;
  background-color: var(--background-light);
  border-radius: var(--border-radius-lg);
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .stat-grid {
    grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
    gap: 16px;
  }
  
  .table-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }
}

@media (max-width: 768px) {
  .daily-report {
    padding: 16px;
    min-height: calc(100vh - 100px);
  }
  
  .page-title {
    font-size: 18px;
  }
  
  .flex-between {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
  }
  
  .search-form {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }
  
  .search-item {
    margin-right: 0;
    width: 100%;
  }
  
  .modern-datepicker {
    width: 100%;
  }
  
  .search-actions {
    display: flex;
    gap: 12px;
    width: 100%;
  }
  
  .search-button,
  .reset-button {
    flex: 1;
    justify-content: center;
  }
  
  .stat-grid {
    grid-template-columns: 1fr;
    gap: 12px;
  }
  
  .stat-card {
    padding: 20px;
    gap: 16px;
  }
  
  .stat-icon {
    width: 50px;
    height: 50px;
  }
  
  .stat-icon .icon-lg {
    font-size: 24px;
  }
  
  .stat-value {
    font-size: 24px;
  }
  
  .table-section {
    padding: 20px;
  }
}
</style>