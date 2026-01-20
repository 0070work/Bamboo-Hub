<template>
  <div class="daily-report">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>每日报告</span>
        </div>
      </template>
      
      <el-form :model="searchForm" inline>
        <el-form-item label="选择日期">
          <el-date-picker
            v-model="searchForm.date"
            type="date"
            placeholder="选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchDailyReport">查询</el-button>
          <el-button @click="resetDate">今天</el-button>
        </el-form-item>
      </el-form>
      
      <div v-if="report" class="report-content">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-title">入库数量</div>
              <div class="stat-value">{{ report.totalInbound || 0 }}</div>
              <div class="stat-desc">今日入库总量</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-title">出库数量</div>
              <div class="stat-value">{{ report.totalOutbound || 0 }}</div>
              <div class="stat-desc">今日出库总量</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-title">库存净变</div>
              <div class="stat-value">{{ report.totalStockChange || 0 }}</div>
              <div class="stat-desc">入库-出库</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-title">总消耗成本</div>
              <div class="stat-value">¥{{ report.totalOutboundCost || 0 }}</div>
              <div class="stat-desc">今日出库成本</div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-title">待审批</div>
              <div class="stat-value">{{ report.pendingApplications || 0 }}</div>
              <div class="stat-desc">待处理申请</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-title">已批准</div>
              <div class="stat-value">{{ report.approvedApplications || 0 }}</div>
              <div class="stat-desc">今日批准数</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-title">活跃项目</div>
              <div class="stat-value">{{ report.activeProjects || 0 }}</div>
              <div class="stat-desc">进行中项目</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-title">新增项目</div>
              <div class="stat-value">{{ report.newProjectsToday || 0 }}</div>
              <div class="stat-desc">今日新增</div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="12">
            <el-card>
              <template #header>
                <span>材料使用情况</span>
              </template>
              <el-table :data="materialUsageList" style="width: 100%">
                <el-table-column prop="name" label="材料名称" />
                <el-table-column prop="usage" label="使用量" />
              </el-table>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card>
              <template #header>
                <span>项目使用情况</span>
              </template>
              <el-table :data="projectUsageList" style="width: 100%">
                <el-table-column prop="name" label="项目名称" />
                <el-table-column prop="usage" label="使用量" />
              </el-table>
            </el-card>
          </el-col>
        </el-row>
      </div>
      
      <div v-else class="no-data">
        <el-empty description="暂无报告数据，请选择日期查询" />
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getDailyReport } from '@/api/dailyReport'

export default {
  name: 'DailyReport',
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
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-card {
  text-align: center;
}

.stat-title {
  font-size: 14px;
  color: #606266;
  margin-bottom: 10px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.stat-desc {
  font-size: 12px;
  color: #909399;
}

.report-content {
  margin-top: 20px;
}

.no-data {
  text-align: center;
  padding: 40px 0;
}
</style>