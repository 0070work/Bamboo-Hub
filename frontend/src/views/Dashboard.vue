<template>
  <div class="modern-dashboard">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">仪表盘</h1>
      <div class="page-actions">
        <el-date-picker
          v-model="selectedDate"
          type="date"
          placeholder="选择日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          size="default"
          @change="handleDateChange"
          class="date-picker"
        />
        <el-button
          type="primary"
          size="default"
          @click="refreshData"
          :loading="loading"
          class="refresh-button"
        >
          <el-icon><Refresh /></el-icon>
          <span>刷新数据</span>
        </el-button>
      </div>
    </div>

    <!-- 周报摘要和材料种类智能分析区域（仅管理员可见） -->
    <div class="report-category-grid" v-if="currentUser.role === 'admin'">
      <!-- 周报摘要 - 左侧，占二分之一 -->
      <div class="weekly-report-container">
        <el-card class="modern-card fixed-height-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">
                <el-icon><DataAnalysis /></el-icon>
                周报摘要
              </span>
              <div class="header-actions">
                <el-button @click="goToWeeklyReport" class="modern-button primary">
                  <el-icon><Document /></el-icon>
                  查看完整报告
                </el-button>
              </div>
            </div>
          </template>
          <div class="weekly-report-content">
            <div class="stat-grid">
              <el-card class="modern-stat-card">
                <div class="stat-icon">
                  <el-icon class="icon-lg"><ArrowUp /></el-icon>
                </div>
                <div class="stat-content">
                  <div class="stat-title">入库数量</div>
                  <div class="stat-value">{{ weeklyReportData.totalInbound || 0 }}</div>
                  <div class="stat-desc">本周入库</div>
                </div>
              </el-card>
              <el-card class="modern-stat-card">
                <div class="stat-icon">
                  <el-icon class="icon-lg"><ArrowDown /></el-icon>
                </div>
                <div class="stat-content">
                  <div class="stat-title">出库数量</div>
                  <div class="stat-value">{{ weeklyReportData.totalOutbound || 0 }}</div>
                  <div class="stat-desc">本周出库</div>
                </div>
              </el-card>
              <el-card class="modern-stat-card">
                <div class="stat-icon">
                  <el-icon class="icon-lg"><TrendCharts /></el-icon>
                </div>
                <div class="stat-content">
                  <div class="stat-title">库存净变</div>
                  <div class="stat-value">{{ weeklyReportData.totalStockChange || 0 }}</div>
                  <div class="stat-desc">入库 - 出库</div>
                </div>
              </el-card>
              <el-card class="modern-stat-card">
                <div class="stat-icon">
                  <el-icon class="icon-lg"><Timer /></el-icon>
                </div>
                <div class="stat-content">
                  <div class="stat-title">待审批</div>
                  <div class="stat-value">{{ weeklyReportData.pendingApplications || 0 }}</div>
                  <div class="stat-desc">待处理申请</div>
                </div>
              </el-card>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 材料分类图表 - 右侧，占二分之一 -->
      <div class="category-chart-container">
        <el-card class="chart-card fixed-height-card">
          <template #header>
            <div class="chart-header">
              <span class="chart-title">材料智能分析</span>
            </div>
          </template>
          <div ref="categoryChartRef" class="chart-container"></div>
        </el-card>
      </div>
    </div>

    <!-- 概览卡片区域 -->
    <div class="overview-cards">
      <el-card
        v-for="(card, index) in userOverviewCards"
        :key="card.key"
        class="overview-card"
        :class="`card-${card.type}`"
        @mouseenter="cardHover(index, true)"
        @mouseleave="cardHover(index, false)"
      >
        <div class="card-header">
          <div class="card-title">
            <el-icon :size="24" class="card-icon">
              <component :is="card.icon" />
            </el-icon>
            <span>{{ card.title }}</span>
          </div>
          <div class="card-trend" v-if="card.trend !== undefined">
            <el-icon :size="16" :class="card.trend > 0 ? 'trend-up' : 'trend-down'">
              <component :is="card.trend > 0 ? TrendingUpIcon : TrendingDownIcon" />
            </el-icon>
            <span :class="card.trend > 0 ? 'trend-up' : 'trend-down'">
              {{ Math.abs(card.trend) }}%
            </span>
          </div>
        </div>
        <div class="card-value">
          <transition name="count-up">
            <span :key="card.value" class="value">{{ card.value.toLocaleString() }}</span>
          </transition>
        </div>
        <div class="card-desc">{{ card.description }}</div>
      </el-card>
    </div>

    <!-- 图表和数据区域 -->
    <div class="charts-grid">
      <!-- AI 库存预测图表（仅管理员可见） -->
      <el-card class="chart-card" v-if="currentUser.role === 'admin'">
        <template #header>
          <div class="chart-header">
            <span class="chart-title">
              <el-icon><TrendCharts /></el-icon>
              AI 库存预测
            </span>
          </div>
        </template>
        <div ref="chartRef" class="chart-wrapper"></div>
      </el-card>

      <!-- 预警信息（仅管理员可见）- 放在AI库存预测右边 -->
      <el-card class="warning-card" v-if="currentUser.role === 'admin'">
        <template #header>
          <div class="chart-header">
            <span class="chart-title">
              <el-icon><Warning /></el-icon>
              预警信息
            </span>
          </div>
        </template>
        <div class="warning-list">
          <div
            v-for="warning in userWarnings"
            :key="warning.id"
            class="warning-item"
            :class="`warning-${warning.level}`"
          >
            <div class="warning-icon">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="warning-content">
              <div class="warning-title">{{ warning.title }}</div>
              <div class="warning-desc">{{ warning.description }}</div>
            </div>
            <div class="warning-actions">
              <el-button size="small" type="text" @click="handleWarningAction(warning)">
                <span>处理</span>
                <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </div>
          <div v-if="userWarnings.length === 0" class="empty-warnings">
            <el-empty description="暂无预警信息" class="empty-state" />
          </div>
        </div>
      </el-card>

      <!-- 快捷操作和最近活动 - 同一行显示 -->
      <div class="actions-activity-row">
        <!-- 快捷操作 -->
        <el-card class="chart-card quick-actions-card">
          <template #header>
            <div class="chart-header">
              <span class="chart-title">
                <el-icon><Operation /></el-icon>
                快捷操作
              </span>
            </div>
          </template>
          <div class="quick-actions-grid">
            <div
              v-for="action in userQuickActions"
              :key="action.key"
              class="quick-action-item"
              :class="`action-${action.type}`"
              @click="handleQuickAction(action)"
            >
              <div class="quick-action-icon">
                <el-icon v-if="action.icon === 'Plus'">
                  <Plus />
                </el-icon>
                <el-icon v-else-if="action.icon === 'Check'">
                  <Check />
                </el-icon>
                <el-icon v-else-if="action.icon === 'Edit'">
                  <Edit />
                </el-icon>
                <el-icon v-else-if="action.icon === 'Document'">
                  <Document />
                </el-icon>
                <el-icon v-else-if="action.icon === 'TrendCharts'">
                  <TrendCharts />
                </el-icon>
                <el-icon v-else-if="action.icon === 'User'">
                  <User />
                </el-icon>
                <el-icon v-else-if="action.icon === 'Tickets'">
                  <Tickets />
                </el-icon>
                <el-icon v-else-if="action.icon === 'Warning'">
                  <Warning />
                </el-icon>
                <el-icon v-else-if="action.icon === 'Key'">
                  <Key />
                </el-icon>
              </div>
              <div class="quick-action-content">
                <div class="quick-action-title">{{ action.title }}</div>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 最近活动 -->
        <el-card class="activity-card">
          <template #header>
            <div class="chart-header">
              <span class="chart-title">{{
                currentUser.role === 'admin' ? '最近活动' : '我的活动'
              }}</span>
              <el-button size="small" type="text" class="chart-action">
                <span>{{ currentUser.role === 'admin' ? '查看全部' : '查看详情' }}</span>
                <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </template>
          <div class="activity-list">
            <div
              v-for="activity in userActivities"
              :key="activity.id"
              class="activity-item"
              :class="`activity-${activity.type}`"
            >
              <div class="activity-icon">
                <el-icon v-if="activity.icon === 'Check'">
                  <Check />
                </el-icon>
                <el-icon v-else-if="activity.icon === 'Plus'">
                  <Plus />
                </el-icon>
                <el-icon v-else-if="activity.icon === 'Delete'">
                  <Delete />
                </el-icon>
                <el-icon v-else-if="activity.icon === 'Warning'">
                  <Warning />
                </el-icon>
              </div>
              <div class="activity-content">
                <div class="activity-title">{{ activity.title }}</div>
                <div class="activity-desc">{{ activity.description }}</div>
                <div class="activity-time">{{ activity.time }}</div>
              </div>
              <div class="activity-status" v-if="activity.status">
                <el-tag :type="activity.statusType" size="small">{{ activity.status }}</el-tag>
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, computed, nextTick, markRaw } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import {
  getAdminStats,
  getMaterialInventoryStats,
  getInventoryWarnings,
  getMaterialCategoryStats,
} from '@/api/dashboard';
import { getWeeklyReport } from '@/api/dailyReport';
// 导入Element Plus图标组件
import * as ElIcons from '@element-plus/icons-vue';

// 打印所有可用的图标名称
console.log('Element Plus Icons:', Object.keys(ElIcons));

// 从ElIcons中解构需要的图标
const {
  DataAnalysis,
  TrendingUp,
  TrendingDown,
  Calendar,
  Refresh,
  Document,
  ArrowUp,
  ArrowDown,
  Operation,
  Timer,
  CheckCircle,
  Download,
  ArrowRight,
  Warning,
  Check,
  Plus,
  Delete,
  Edit,
  TrendCharts,
  User,
  Tickets,
  // eslint-disable-next-line no-unused-vars
  Key,
} = ElIcons;
import * as echarts from 'echarts';

// 直接使用导入的图标组件
const DataAnalysisIcon = DataAnalysis ? markRaw(DataAnalysis) : null;
const TrendingUpIcon = TrendingUp ? markRaw(TrendingUp) : null;
const TrendingDownIcon = TrendingDown ? markRaw(TrendingDown) : null;
const CalendarIcon = Calendar ? markRaw(Calendar) : null;
const RefreshIcon = Refresh ? markRaw(Refresh) : null;
const DocumentIcon = Document ? markRaw(Document) : null;
const ArrowUpIcon = ArrowUp ? markRaw(ArrowUp) : null;
const ArrowDownIcon = ArrowDown ? markRaw(ArrowDown) : null;
const OperationIcon = Operation ? markRaw(Operation) : null;
const TimerIcon = Timer ? markRaw(Timer) : null;
const CheckCircleIcon = CheckCircle ? markRaw(CheckCircle) : null;
const DownloadIcon = Download ? markRaw(Download) : null;
const ArrowRightIcon = ArrowRight ? markRaw(ArrowRight) : null;
const WarningIcon = Warning ? markRaw(Warning) : null;
const CheckIcon = Check ? markRaw(Check) : null;
const PlusIcon = Plus ? markRaw(Plus) : null;
const DeleteIcon = Delete ? markRaw(Delete) : null;
const EditIcon = Edit ? markRaw(Edit) : null;
const TrendChartsIcon = TrendCharts ? markRaw(TrendCharts) : null;
const UserIcon = User ? markRaw(User) : null;
const TicketsIcon = Tickets ? markRaw(Tickets) : null;

export default {
  name: 'DashboardView',
  components: {
    ...(CalendarIcon && { Calendar: CalendarIcon }),
    ...(RefreshIcon && { Refresh: RefreshIcon }),
    ...(DocumentIcon && { Document: DocumentIcon }),
    ...(ArrowUpIcon && { ArrowUp: ArrowUpIcon }),
    ...(ArrowDownIcon && { ArrowDown: ArrowDownIcon }),
    ...(OperationIcon && { Operation: OperationIcon }),
    ...(TimerIcon && { Timer: TimerIcon }),
    ...(CheckCircleIcon && { CheckCircle: CheckCircleIcon }),
    ...(DownloadIcon && { Download: DownloadIcon }),
    ...(ArrowRightIcon && { ArrowRight: ArrowRightIcon }),
    ...(WarningIcon && { Warning: WarningIcon }),
    ...(CheckIcon && { Check: CheckIcon }),
    ...(PlusIcon && { Plus: PlusIcon }),
    ...(DeleteIcon && { Delete: DeleteIcon }),
    ...(EditIcon && { Edit: EditIcon }),
    ...(TrendingUpIcon && { TrendingUp: TrendingUpIcon }),
    ...(TrendingDownIcon && { TrendingDown: TrendingDownIcon }),
    ...(TrendChartsIcon && { TrendCharts: TrendChartsIcon }),
    ...(UserIcon && { User: UserIcon }),
    ...(TicketsIcon && { Tickets: TicketsIcon }),
  },
  setup() {
    const router = useRouter();
    const currentUser = JSON.parse(localStorage.getItem('user') || '{}');
    const loading = ref(false);
    const selectedDate = ref(new Date().toISOString().split('T')[0]);

    // 图表引用
    const chartRef = ref(null);
    const categoryChartRef = ref(null);
    let chart = null;
    let categoryChart = null;

    // 数据
    const dashboardStats = ref({});
    const materialInventoryStats = ref({});
    const weeklyReportData = ref({});
    const materialCategoryStats = ref([]);

    // 图表标题
    const chartTitle = computed(() => {
      return currentUser.role === 'admin' ? 'AI预测库存变化趋势' : 'AI预测出库数量统计';
    });

    // 概览卡片数据
    const overviewCards = ref([
      {
        key: 'totalMaterials',
        title: '材料种类',
        value: 0,
        trend: 12,
        description: '总材料种类数',
        icon: DataAnalysisIcon,
        type: 'primary',
        hover: false,
      },
      {
        key: 'totalInventory',
        title: '库存总量',
        value: 0,
        trend: -5,
        description: '当前库存总量',
        icon: TrendingUpIcon,
        type: 'success',
        hover: false,
      },
      {
        key: 'pendingApplications',
        title: '待审批',
        value: 0,
        trend: 8,
        description: '待处理申请数',
        icon: TimerIcon,
        type: 'warning',
        hover: false,
      },
      {
        key: 'expiredMaterials',
        title: '已过期',
        value: 0,
        trend: 3,
        description: '已过期材料数',
        icon: WarningIcon,
        type: 'danger',
        hover: false,
      },
    ]);

    // 最近活动数据
    const recentActivities = ref([
      {
        id: 1,
        title: '材料入库',
        description: 'PLA材料入库 50kg',
        time: '10分钟前',
        type: 'success',
        icon: 'Check',
        status: '已完成',
        statusType: 'success',
      },
      {
        id: 2,
        title: '申请提交',
        description: '张三提交了耗材申请',
        time: '30分钟前',
        type: 'info',
        icon: 'Plus',
        status: '待审批',
        statusType: 'warning',
      },
      {
        id: 3,
        title: '材料出库',
        description: 'ABS材料出库 20kg',
        time: '2小时前',
        type: 'info',
        icon: 'Delete',
        status: '已完成',
        statusType: 'success',
      },
      {
        id: 4,
        title: '库存预警',
        description: 'PETG材料库存不足',
        time: '4小时前',
        type: 'warning',
        icon: 'Warning',
        status: '待处理',
        statusType: 'warning',
      },
    ]);

    // 根据用户角色计算活动信息
    const userActivities = computed(() => {
      if (currentUser.role === 'admin') {
        return recentActivities.value;
      } else {
        // 普通用户只看到与自己相关的活动
        return recentActivities.value.filter((activity) => {
          // 这里可以根据实际业务逻辑过滤，比如只显示用户申请相关的活动
          // 例如，普通用户只看到申请和出库活动
          return activity.title === '申请提交' || activity.title === '材料出库';
        });
      }
    });

    // 预警信息
    const warnings = ref([
      {
        id: 1,
        title: '库存不足',
        description: 'PLA 材料库存低于预警阈值',
        level: 'warning',
        type: 'inventory',
        icon: 'Warning',
      },
      {
        id: 2,
        title: '材料过期',
        description: 'ABS 材料已过期，请注意检查',
        level: 'danger',
        type: 'expiry',
        icon: 'Warning',
      },
    ]);

    // 根据用户角色计算预警信息
    const userWarnings = computed(() => {
      if (currentUser.role === 'admin') {
        return warnings.value;
      } else {
        // 普通用户只看到与自己相关的预警
        return warnings.value.filter((warning) => {
          // 这里可以根据实际业务逻辑过滤，比如只显示用户申请相关的预警
          // 例如，普通用户只看到库存不足的预警
          return warning.level === 'warning';
        });
      }
    });

    // 快捷操作
    const quickActions = ref([
      {
        key: 'addMaterial',
        title: '添加材料',
        icon: 'Plus',
        type: 'primary',
      },
      {
        key: 'addUser',
        title: '添加用户',
        icon: 'User',
        type: 'success',
      },
      {
        key: 'addProject',
        title: '添加项目',
        icon: 'Document',
        type: 'warning',
      },
      {
        key: 'viewReports',
        title: '查看报表',
        icon: 'TrendCharts',
        type: 'info',
      },
      {
        key: 'handleWarnings',
        title: '预警处理',
        icon: 'Warning',
        type: 'danger',
      },
      {
        key: 'passwordResetApproval',
        title: '密码重置审批',
        icon: 'Key',
        type: 'primary',
      },
    ]);

    // 根据用户角色计算快捷操作
    const userQuickActions = computed(() => {
      if (currentUser.role === 'admin') {
        return quickActions.value;
      } else {
        // 普通用户的快捷操作
        return [
          {
            key: 'addApplication',
            title: '提交申请',
            icon: 'Plus',
            type: 'primary',
          },
          {
            key: 'viewMaterials',
            title: '材料查询',
            icon: 'Check',
            type: 'success',
          },
          {
            key: 'viewMyApplications',
            title: '我的申请',
            icon: 'Tickets',
            type: 'warning',
          },
          {
            key: 'viewReports',
            title: '查看报表',
            icon: 'TrendCharts',
            type: 'info',
          },
        ];
      }
    });

    // 根据用户角色计算概览卡片
    const userOverviewCards = computed(() => {
      if (currentUser.role === 'admin') {
        return overviewCards.value;
      } else {
        // 普通用户只看到与自己相关的概览
        return [
          {
            key: 'totalMaterials',
            title: '材料种类',
            value: overviewCards.value[0].value,
            trend: overviewCards.value[0].trend,
            description: '总材料种类数',
            icon: DataAnalysis,
            type: 'primary',
            hover: false,
          },
          {
            key: 'totalInventory',
            title: '库存总量',
            value: overviewCards.value[1].value,
            trend: overviewCards.value[1].trend,
            description: '当前库存总量',
            icon: TrendingUp,
            type: 'success',
            hover: false,
          },
        ];
      }
    });

    // 卡片悬停效果
    const cardHover = (index, hover) => {
      overviewCards.value[index].hover = hover;
    };

    // 处理日期变化
    const handleDateChange = () => {
      fetchData();
    };

    // 刷新数据
    const refreshData = () => {
      loading.value = true;
      fetchData().finally(() => {
        loading.value = false;
      });
    };

    // 处理快捷操作
    const handleQuickAction = (action) => {
      switch (action.key) {
        // 管理员操作
        case 'addMaterial':
          router.push('/materials/add');
          break;
        case 'addUser':
          router.push('/users/add');
          break;
        case 'addProject':
          router.push('/projects/add');
          break;
        // 普通用户操作
        case 'addApplication':
          router.push('/application/add');
          break;
        case 'viewMaterials':
          router.push('/user/materials');
          break;
        case 'viewMyApplications':
          router.push('/my-applications');
          break;
        // 公共操作
        case 'viewReports':
          router.push('/daily-report');
          break;
        case 'handleWarnings':
          router.push('/warnings');
          break;
        case 'passwordResetApproval':
          router.push('/approvals');
          break;
        default:
          break;
      }
    };

    // 处理预警操作
    const handleWarningAction = (warning) => {
      // 根据预警类型跳转到对应页面
      if (warning.type === 'inventory') {
        // 库存预警跳转到库存预警页面
        router.push('/inventory/warnings');
      } else if (warning.type === 'expiry') {
        // 过期预警跳转到过期预警页面
        router.push('/materials/expiry-warning');
      } else if (warning.level === 'danger') {
        // 危险级别预警默认跳转到过期预警
        router.push('/materials/expiry-warning');
      } else {
        // 其他预警跳转到库存预警
        router.push('/inventory/warnings');
      }
    };

    // 跳转到每日报告页面
    const goToWeeklyReport = () => {
      router.push('/daily-report');
    };

    // 获取一周的开始日期（周一）
    function getWeekStart(date) {
      const d = new Date(date);
      const day = d.getDay();
      const diff = d.getDate() - day + (day === 0 ? -6 : 1);
      return new Date(d.setDate(diff)).toISOString().split('T')[0];
    }

    // 初始化AI预测图表
    const initChart = () => {
      if (chartRef.value) {
        chart = echarts.init(chartRef.value);
        updateChart();

        window.addEventListener('resize', () => {
          chart.resize();
        });
      }
    };

    // 初始化材料分类图表
    const initCategoryChart = () => {
      if (categoryChartRef.value) {
        categoryChart = echarts.init(categoryChartRef.value);
        updateCategoryChart();

        window.addEventListener('resize', () => {
          categoryChart.resize();
        });
      }
    };

    // 更新AI预测图表
    const updateChart = () => {
      if (!chart) return;

      // 准备图表数据（按时间分组的库存变化）
      let rawDates = Object.keys(materialInventoryStats.value);
      let inventoryData = rawDates.map((date) => materialInventoryStats.value[date] || 0);

      // 将 MM-dd 格式的日期转换为完整的日期格式
      const today = new Date();
      const currentYear = today.getFullYear();
      const currentMonth = today.getMonth(); // 0-based

      // 将 MM-dd 转换为 YYYY-MM-dd 格式，智能处理跨年情况
      let dates = rawDates.map((rawDate) => {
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
      const dateValuePairs = dates
        .map((date, index) => ({
          date,
          value: inventoryData[index],
        }))
        .sort((a, b) => new Date(a.date) - new Date(b.date));

      dates = dateValuePairs.map((item) => item.date);
      inventoryData = dateValuePairs.map((item) => item.value);

      // 计算线性回归预测
      const calculateLinearRegression = (values) => {
        if (values.length < 2) return [];

        // 使用索引作为x值
        const xValues = Array.from({ length: values.length }, (_, i) => i);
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
          // 假设x是递增的时间序列
          const nextX = xValues[n - 1] + i;
          const predictedY = slope * nextX + intercept;
          // 确保非负值
          futurePoints.push(Math.max(0, Math.round(predictedY)));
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
        // YYYY-MM-DD格式
        predictedDates.push(nextDate.toISOString().split('T')[0]);
      }
      const extendedDates = [...dates, ...predictedDates];

      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'cross',
          },
        },
        legend: {
          data: [currentUser.role === 'admin' ? '库存总量' : '出库数量', 'AI预测'],
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true,
        },
        xAxis: [
          {
            type: 'category',
            data: extendedDates,
            axisTick: {
              alignWithLabel: true,
            },
          },
        ],
        yAxis: [
          {
            type: 'value',
            // 设置Y轴最小值为数据最小值
            min: 'dataMin',
            max: function (value) {
              // 避免浮点数精度问题，对计算结果进行四舍五入
              return Math.ceil(value.max * 1.1);
            },
            axisLabel: {
              // 格式化Y轴标签，避免显示过多小数位
              formatter: function (value) {
                // 保留两位小数
                return Math.round(value * 100) / 100;
              },
            },
          },
        ],
        series: [
          {
            name: currentUser.role === 'admin' ? '库存总量' : '出库数量',
            type: 'line',
            smooth: true,
            // 填充null使预测数据不会连接到历史数据
            data: [...inventoryData, ...Array(3).fill(null)],
            itemStyle: {
              color: '#0D9488',
            },
            lineStyle: {
              color: '#0D9488',
            },
            showSymbol: true,
          },
          {
            name: 'AI预测',
            type: 'line',
            smooth: true,
            // 在历史数据位置填充null
            data: [...Array(dates.length).fill(null), ...prediction],
            itemStyle: {
              color: '#F97316',
            },
            lineStyle: {
              color: '#F97316',
              type: 'dashed',
            },
            showSymbol: true,
            symbol: 'circle',
            symbolSize: 6,
          },
        ],
      };

      chart.setOption(option);
    };

    // 更新材料分类图表
    const updateCategoryChart = () => {
      if (!categoryChart) return;

      // 使用真实数据
      const chartData = materialCategoryStats.value || [];

      const option = {
        tooltip: {
          trigger: 'item',
          backgroundColor: 'rgba(255, 255, 255, 0.95)',
          borderColor: '#E2E8F0',
          borderWidth: 1,
          textStyle: {
            color: '#1E293B',
            fontSize: 13,
          },
          formatter: '{b}: {c}kg ({d}%)',
        },
        legend: {
          orient: 'vertical',
          right: 5,
          top: 'middle',
          itemGap: 12,
          itemWidth: 12,
          itemHeight: 12,
          textStyle: {
            color: '#64748B',
            fontSize: 12,
            lineHeight: 16,
          },
          // 禁用图例的点击筛选功能
          selectedMode: false,
          // 自定义图例显示格式
          formatter: function (name) {
            const item = chartData.find((item) => item.name === name);
            if (item) {
              // 限制名称长度，避免过长
              const maxNameLength = 6;
              const displayName =
                name.length > maxNameLength ? name.substring(0, maxNameLength) + '...' : name;
              return `${displayName}  ${item.value}kg  ${item.percent}%`;
            }
            return name;
          },
        },
        series: [
          {
            name: '材料分类',
            type: 'pie',
            radius: ['35%', '65%'],
            center: ['32%', '50%'],
            avoidLabelOverlap: true,
            itemStyle: {
              borderRadius: 8,
              borderColor: '#fff',
              borderWidth: 2,
            },
            label: {
              show: false, // 隐藏外部标签，避免与图例重叠
            },
            emphasis: {
              label: {
                show: true,
                position: 'center',
                formatter: '{b}\n{d}%',
                fontSize: 14,
                fontWeight: 'bold',
                color: '#1E293B',
              },
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.2)',
              },
            },
            labelLine: {
              show: false,
            },
            data: chartData,
          },
        ],
      };

      categoryChart.setOption(option);
    };

    // 获取数据
    const fetchData = async () => {
      try {
        // 获取统计数据（管理员和普通用户都需要）
        const statsResponse = await getAdminStats();
        if (statsResponse.code === 200) {
          const data = statsResponse.data;
          dashboardStats.value = data;
          overviewCards.value[0].value = data.totalMaterials || 0;
          overviewCards.value[1].value = data.totalInventory || 0;
          overviewCards.value[2].value = data.pendingApplications || 0;
          overviewCards.value[3].value = data.expiredMaterials || 0;
        }

        // 获取库存统计数据
        const inventoryResponse = await getMaterialInventoryStats();
        if (inventoryResponse.code === 200) {
          materialInventoryStats.value = inventoryResponse.data;
        }

        // 获取预警数据
        const warningsResponse = await getInventoryWarnings();
        if (warningsResponse.code === 200) {
          // 处理预警数据
        }

        // 获取周报数据（本周一到今天）
        const weekStart = getWeekStart(new Date());
        const today = new Date().toISOString().split('T')[0];
        const reportResponse = await getWeeklyReport(weekStart, today);
        if (reportResponse.code === 200) {
          weeklyReportData.value = reportResponse.data;
        }

        // 获取材料分类数据
        const categoryResponse = await getMaterialCategoryStats();
        if (categoryResponse.code === 200) {
          materialCategoryStats.value = categoryResponse.data;
        }

        // 更新图表
        nextTick(() => {
          updateChart();
          updateCategoryChart();
          if (categoryChart) categoryChart.resize();
        });
      } catch (error) {
        console.error('获取数据失败:', error);
        ElMessage.error('获取数据失败');
      }
    };

    // 组件挂载时初始化
    onMounted(() => {
      nextTick(() => {
        fetchData();
        initChart();
        initCategoryChart();
      });
    });

    return {
      currentUser,
      loading,
      selectedDate,
      chartRef,
      categoryChartRef,
      chartTitle,
      weeklyReportData,
      overviewCards,
      userOverviewCards,
      recentActivities,
      userActivities,
      warnings,
      userWarnings,
      quickActions,
      userQuickActions,
      cardHover,
      handleDateChange,
      refreshData,
      handleQuickAction,
      handleWarningAction,
      goToWeeklyReport,
      TrendingUpIcon,
      TrendingDownIcon,
    };
  },
};
</script>

<style scoped>
.modern-dashboard {
  padding: 24px;
  background-color: #fffbeb;
  min-height: 100vh;
}

/* 页面标题 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.page-actions {
  display: flex;
  gap: 16px;
  align-items: center;
}

.date-picker {
  width: 200px;
}

.refresh-button {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 每日报告和材料分类网格布局 */
.report-category-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 32px;
}

.weekly-report-container {
  margin-bottom: 0;
}

.category-chart-container {
  display: flex;
  flex-direction: column;
}

/* 固定高度卡片 */
.fixed-height-card {
  height: 420px;
  display: flex;
  flex-direction: column;
}

.fixed-height-card .el-card__body {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.daily-report-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.stat-grid {
  flex: 1;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

/* 图表容器尺寸 */
.chart-container {
  height: 100%;
  min-height: 320px;
  width: 100%;
  margin-top: 20px;
}

.modern-card {
  border-radius: 12px;
  border: none;
  box-shadow:
    0 4px 6px -1px rgba(0, 0, 0, 0.1),
    0 2px 4px -1px rgba(0, 0, 0, 0.06);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.card-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 概览卡片特定样式 - 防止文本换行 */
.overview-card .card-header {
  min-width: 0;
}

.overview-card .card-title {
  flex: 1;
  min-width: 0;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
}

.modern-stat-card {
  border-radius: 8px;
  border: 1px solid #e7e5e4;
  box-shadow:
    0 2px 4px rgba(0, 0, 0, 0.08),
    0 0 6px rgba(0, 0, 0, 0.04);
  transition: all 0.3s;
  text-align: center;
}

.modern-stat-card:hover {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  background: #f0fdfa;
}

.stat-icon {
  margin-bottom: 12px;
  color: #0d9488;
}

.icon-lg {
  font-size: 24px;
}

.stat-title {
  font-size: 14px;
  color: #78716c;
  margin-bottom: 5px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #0d9488;
  margin-bottom: 5px;
}

.stat-desc {
  font-size: 12px;
  color: #a8a29e;
}

/* 概览卡片 */
.overview-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 20px;
  margin-bottom: 32px;
}

.overview-card {
  border-radius: 12px;
  border: none;
  box-shadow:
    0 4px 6px -1px rgba(0, 0, 0, 0.1),
    0 2px 4px -1px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  overflow: hidden;
  position: relative;
}

.overview-card:hover {
  transform: translateY(-4px);
  box-shadow:
    0 10px 15px -3px rgba(0, 0, 0, 0.1),
    0 4px 6px -2px rgba(0, 0, 0, 0.05);
}

.overview-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  border-radius: 12px 12px 0 0;
}

.overview-card.card-primary::before {
  background-color: #0d9488;
}

.overview-card.card-success::before {
  background-color: #059669;
}

.overview-card.card-warning::before {
  background-color: #f97316;
}

.overview-card.card-danger::before {
  background-color: #e11d48;
}

.card-icon {
  color: #94a3b8;
}

.card-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  font-weight: 500;
}

.trend-up {
  color: #059669;
}

.trend-down {
  color: #e11d48;
}

.card-value {
  margin-bottom: 8px;
}

.card-value .value {
  font-size: 32px;
  font-weight: 700;
  color: #1e293b;
  line-height: 1;
}

.card-desc {
  font-size: 12px;
  color: #94a3b8;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 图表网格 */
.charts-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 32px;
}

.chart-card {
  border-radius: 12px;
  border: none;
  box-shadow:
    0 4px 6px -1px rgba(0, 0, 0, 0.1),
    0 2px 4px -1px rgba(0, 0, 0, 0.06);
}

/* 快捷操作和活动同行布局 */
.actions-activity-row {
  grid-column: 1 / -1;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.activity-card {
  border-radius: 12px;
  border: none;
  box-shadow:
    0 4px 6px -1px rgba(0, 0, 0, 0.1),
    0 2px 4px -1px rgba(0, 0, 0, 0.06);
}

.warning-card {
  border-radius: 12px;
  border: none;
  box-shadow:
    0 4px 6px -1px rgba(0, 0, 0, 0.1),
    0 2px 4px -1px rgba(0, 0, 0, 0.06);
}

.full-width-card {
  grid-column: 1 / -1;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0;
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  display: flex;
  align-items: center;
  gap: 8px;
}

.chart-action {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #0d9488;
}

.chart-wrapper {
  height: 320px;
  width: 100%;
}

.chart-container {
  height: 100%;
  min-height: 240px;
  width: 100%;
}

/* 快捷操作卡片样式 */
.quick-actions-card {
  display: flex;
  flex-direction: column;
}

.quick-actions-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  flex: 1;
}

.quick-action-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  border-radius: 8px;
  border: 1px solid #e7e5e4;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
  cursor: pointer;
}

.quick-action-item:hover {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.quick-action-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.action-primary .quick-action-icon {
  background-color: #eff6ff;
  color: #3b82f6;
}

.action-success .quick-action-icon {
  background-color: #ecfdf5;
  color: #059669;
}

.action-warning .quick-action-icon {
  background-color: #fffbeb;
  color: #f97316;
}

.action-info .quick-action-icon {
  background-color: #f8fafc;
  color: #64748b;
}

.action-danger .quick-action-icon {
  background-color: #fef2f2;
  color: #ef4444;
}

.quick-action-content {
  flex: 1;
}

.quick-action-title {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
}

/* 活动列表 */
.activity-list {
  max-height: 400px;
  overflow-y: auto;
}

.activity-item {
  display: flex;
  gap: 16px;
  padding: 16px 0;
  border-bottom: 1px solid #f1f5f9;
}

.activity-item:last-child {
  border-bottom: none;
}

.activity-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.activity-success .activity-icon {
  background-color: #ecfdf5;
  color: #059669;
}

.activity-info .activity-icon {
  background-color: #eff6ff;
  color: #3b82f6;
}

.activity-warning .activity-icon {
  background-color: #fffbeb;
  color: #f97316;
}

.activity-content {
  flex: 1;
}

.activity-title {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 4px;
}

.activity-desc {
  font-size: 13px;
  color: #64748b;
  margin-bottom: 8px;
}

.activity-time {
  font-size: 12px;
  color: #94a3b8;
}

.activity-status {
  align-self: flex-start;
}

/* 预警列表 */
.warning-list {
  max-height: 400px;
  overflow-y: auto;
}

.warning-item {
  display: flex;
  gap: 16px;
  padding: 16px 0;
  border-bottom: 1px solid #f1f5f9;
}

.warning-item:last-child {
  border-bottom: none;
}

.warning-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.warning-warning .warning-icon {
  background-color: #fffbeb;
  color: #f97316;
}

.warning-danger .warning-icon {
  background-color: #fef2f2;
  color: #e11d48;
}

.warning-content {
  flex: 1;
}

.warning-title {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 4px;
}

.warning-desc {
  font-size: 13px;
  color: #64748b;
}

.warning-actions {
  align-self: center;
}

.empty-warnings {
  padding: 40px 0;
}

/* 动画 */
.count-up-enter-active,
.count-up-leave-active {
  transition: all 0.5s ease;
}

.count-up-enter-from,
.count-up-leave-to {
  opacity: 0;
  transform: translateY(10px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .modern-dashboard {
    padding: 16px;
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }

  .page-actions {
    width: 100%;
    justify-content: space-between;
  }

  .date-picker {
    flex: 1;
  }

  /* 每日报告和材料分类网格在小屏幕上改为垂直排列 */
  .report-category-grid {
    grid-template-columns: 1fr;
  }

  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .overview-cards {
    grid-template-columns: 1fr;
  }

  .charts-grid {
    grid-template-columns: 1fr;
  }

  .activity-card,
  .warning-card {
    grid-column: 1;
  }

  .activity-card {
    grid-row: 2;
  }

  .warning-card {
    grid-row: 3;
  }

  .action-buttons {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 480px) {
  .stat-grid {
    grid-template-columns: 1fr;
  }

  .action-buttons {
    grid-template-columns: 1fr;
  }
}
</style>
