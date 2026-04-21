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

    <!-- 快捷操作和材料智能分析（同一行） -->
    <el-row :gutter="20" class="top-section">
      <!-- 快捷操作区域（所有用户可见） -->
      <el-col :xs="24" :sm="24" :md="currentUser.role === 'admin' ? 12 : 12" :lg="currentUser.role === 'admin' ? 12 : 12">
        <el-card class="modern-card quick-actions-card" :class="{ 'user-quick-actions': currentUser.role !== 'admin' }">
          <template #header>
            <div class="card-header">
              <span class="card-title">
                <el-icon><Operation /></el-icon>
                快捷操作
              </span>
            </div>
          </template>
          <div class="quick-actions-grid-compact" :class="{ 'user-grid': currentUser.role !== 'admin' }">
            <div
              v-for="action in userQuickActions"
              :key="action.key"
              class="quick-action-item-compact"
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
      </el-col>

      <!-- 材料分类图表（仅管理员可见） -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12" v-if="currentUser.role === 'admin'">
        <el-card class="chart-card analysis-card">
          <template #header>
            <div class="chart-header">
              <span class="chart-title">材料智能分析</span>
            </div>
          </template>
          <div ref="categoryChartRef" class="chart-container-small"></div>
        </el-card>
      </el-col>

      <!-- 使用提示（仅普通用户可见） -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12" v-if="currentUser.role !== 'admin'">
        <el-card class="modern-card tips-card-compact">
          <template #header>
            <div class="card-header">
              <span class="card-title">
                <el-icon><InfoFilled /></el-icon>
                使用提示
              </span>
            </div>
          </template>
          <div class="tips-list-compact">
            <div class="tip-item-compact">
              <div class="tip-icon-compact">
                <el-icon><Check /></el-icon>
              </div>
              <div class="tip-content-compact">
                <div class="tip-title-compact">提交耗材申请</div>
                <div class="tip-desc-compact">在"提交申请"页面选择所需材料和数量</div>
              </div>
            </div>
            <div class="tip-item-compact">
              <div class="tip-icon-compact">
                <el-icon><Timer /></el-icon>
              </div>
              <div class="tip-content-compact">
                <div class="tip-title-compact">等待审批</div>
                <div class="tip-desc-compact">申请提交后请等待管理员审批</div>
              </div>
            </div>
            <div class="tip-item-compact">
              <div class="tip-icon-compact">
                <el-icon><Box /></el-icon>
              </div>
              <div class="tip-content-compact">
                <div class="tip-title-compact">领取材料</div>
                <div class="tip-desc-compact">审批通过后可到仓库领取材料</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 概览卡片区域 -->
    <div class="overview-cards">
      <el-card
        v-for="card in userOverviewCards"
        :key="card.key"
        class="overview-card"
        :class="`card-${card.type}`"
        @mouseenter="cardHover(card.key, true)"
        @mouseleave="cardHover(card.key, false)"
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
      <!-- 智能库存预测图表（仅管理员可见） -->
      <el-card class="chart-card" v-if="currentUser.role === 'admin'">
        <template #header>
          <div class="chart-header">
            <span class="chart-title">
              <el-icon><TrendCharts /></el-icon>
              智能库存预测
            </span>
            <div class="prediction-info" v-if="materialInventoryStats && materialInventoryStats.trend">
              <el-tag size="small" :type="materialInventoryStats.trend === '上升' ? 'success' : (materialInventoryStats.trend === '下降' ? 'danger' : 'info')">
                趋势：{{ materialInventoryStats.trend }}
              </el-tag>
              <el-tag size="small" type="success" v-if="lstmPredictionData && lstmPredictionData.confidence > 0" style="margin-left: 8px;">
                置信度：{{ (lstmPredictionData.confidence * 100).toFixed(0) }}%
              </el-tag>
              <el-tag size="small" :type="lstmPredictionData.warningLevel === 'CRITICAL' ? 'danger' : (lstmPredictionData.warningLevel === 'HIGH' ? 'warning' : 'info')" v-if="lstmPredictionData && lstmPredictionData.warningLevel" style="margin-left: 8px;">
                {{ lstmPredictionData.warningLevelText || lstmPredictionData.warningLevel }}
              </el-tag>
              <div class="training-status" v-if="trainingModel" style="margin-left: 8px; display: flex; align-items: center; gap: 8px;">
                <el-progress :percentage="trainingProgress" :stroke-width="6" style="width: 120px;" />
                <span style="font-size: 12px; color: #909399; white-space: nowrap;">{{ trainingMessage }}</span>
              </div>
              <el-button size="small" type="primary" :loading="trainingModel" @click="handleTrainModel" :disabled="trainingModel" style="margin-left: 8px;">
                <el-icon><Refresh /></el-icon>
                {{ trainingModel ? '训练中...' : '重新训练' }}
              </el-button>
            </div>
          </div>
        </template>
        <div ref="chartRef" class="chart-wrapper"></div>
      </el-card>

      <!-- 预警信息（仅管理员可见）- 放在智能库存预测右边 -->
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

    </div>
  </div>
</template>

<script>
import { ref, onMounted, computed, nextTick, markRaw, watch } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import {
  getAdminStats,
  getMaterialInventoryStats,
  getInventoryWarnings,
  getMaterialCategoryStats,
  predictWithLSTM,
  trainModel,
  getTrainingStatus,
} from '@/api/dashboard';
import { getWeeklyReport } from '@/api/dailyReport';
// 导入Element Plus图标组件
import * as ElIcons from '@element-plus/icons-vue';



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
  InfoFilled,
  Close,
  Box,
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
const InfoFilledIcon = InfoFilled ? markRaw(InfoFilled) : null;
const CloseIcon = Close ? markRaw(Close) : null;
const BoxIcon = Box ? markRaw(Box) : null;

/**
 * 仪表盘视图组件
 * 提供系统概览、数据统计、快捷操作等功能
 * 根据用户角色(admin/user)显示不同的内容
 *
 * 管理员功能：
 * - 系统统计数据展示（材料种类、库存总量、待审批、已过期）
 * - 智能库存预测变化趋势图表
 * - 材料智能分析图表
 * - 快捷操作（添加材料、添加用户、添加项目等）
 * - 最近活动列表
 * - 预警信息
 *
 * 普通用户功能：
 * - 系统概览（材料种类、库存总量）
 * - 快捷操作（提交申请、材料查询、我的申请）
 * - 使用提示
 */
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
    ...(InfoFilledIcon && { InfoFilled: InfoFilledIcon }),
    ...(CloseIcon && { Close: CloseIcon }),
    ...(BoxIcon && { Box: BoxIcon }),
  },
  setup() {
    const router = useRouter();
    const currentUser = JSON.parse(sessionStorage.getItem('user') || '{}');
    const loading = ref(false);
    const selectedDate = ref(new Date().toISOString().split('T')[0]);

    // 图表引用
    const chartRef = ref(null);
    const categoryChartRef = ref(null);
    let chart = null;
    let categoryChart = null;

    // 数据
    const dashboardStats = ref({});
    // 智能库存预测数据
    const materialInventoryStats = ref({
      historical: {},
      prediction: {},
      trend: '',
    });
    const weeklyReportData = ref({});
    const materialCategoryStats = ref([]);

    // LSTM预测数据
    const lstmPredictionData = ref({});
    const trainingModel = ref(false);
    const trainingProgress = ref(0);
    const trainingMessage = ref('');
    let pollingTimer = null;

    /**
     * 图表标题
     * 根据用户角色返回不同的标题
     * @returns {string} 管理员显示"智能库存预测变化趋势"，普通用户显示"智能库存预测出库数量统计"
     */
    const chartTitle = computed(() => {
      return currentUser.role === 'admin' ? '智能库存预测变化趋势' : '智能库存预测出库数量统计';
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

    /**
     * 根据用户角色计算活动信息
     * 管理员看到所有活动，普通用户只看到与自己相关的活动
     * @returns {Array} 活动列表
     */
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

    /**
     * 根据用户角色计算预警信息
     * 管理员看到所有预警，普通用户只看到与自己相关的预警
     * @returns {Array} 预警列表
     */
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

    /**
     * 根据用户角色计算快捷操作
     * 管理员有完整的快捷操作，普通用户只有部分操作
     * @returns {Array} 快捷操作列表
     */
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
        ];
      }
    });

    // 用户统计数据
    const userStats = ref({
      totalApplications: 0,
      pendingApplications: 0,
      approvedApplications: 0,
      rejectedApplications: 0,
      monthlyApplications: 0,
    });

    // 热门材料数据
    const hotMaterials = ref([]);

    // 最近申请记录
    const recentUserApplications = ref([]);

    /**
     * 根据用户角色计算概览卡片
     * 管理员看到所有卡片，普通用户只看到系统概览卡片
     * @returns {Array} 概览卡片列表
     */
    const userOverviewCards = computed(() => {
      if (currentUser.role === 'admin') {
        return overviewCards.value;
      } else {
        // 普通用户只看到系统概览卡片
        return [
          {
            key: 'totalMaterials',
            title: '材料种类',
            value: overviewCards.value[0].value,
            trend: overviewCards.value[0].trend,
            description: '系统总材料种类数',
            icon: DataAnalysis,
            type: 'primary',
            hover: false,
          },
          {
            key: 'totalInventory',
            title: '库存总量',
            value: overviewCards.value[1].value,
            trend: overviewCards.value[1].trend,
            description: '当前系统库存总量',
            icon: TrendingUp,
            type: 'success',
            hover: false,
          },
        ];
      }
    });

    // 卡片悬停效果
    const cardHover = (cardKey, hover) => {
      const card = overviewCards.value.find(c => c.key === cardKey);
      if (card) card.hover = hover;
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

    // 手动训练LSTM模型
    const handleTrainModel = async () => {
      if (trainingModel.value) return;

      trainingModel.value = true;
      trainingProgress.value = 0;
      trainingMessage.value = '启动训练任务...';

      try {
        const response = await trainModel();
        if (response.code !== 200) {
          ElMessage.error('启动训练失败: ' + (response.msg || '未知错误'));
          trainingModel.value = false;
          return;
        }

        const taskId = response.data;
        ElMessage.success('训练任务已启动，请耐心等待...');
        startPolling(taskId);
      } catch (error) {
        console.error('训练请求失败:', error);
        ElMessage.error('启动训练失败，请检查后端服务');
        trainingModel.value = false;
      }
    };

    const startPolling = (taskId) => {
      pollingTimer = setInterval(async () => {
        try {
          const statusResponse = await getTrainingStatus(taskId);
          if (statusResponse.code !== 200 || !statusResponse.data) {
            stopPolling();
            ElMessage.error('查询训练状态失败');
            trainingModel.value = false;
            return;
          }

          const task = statusResponse.data;
          trainingProgress.value = task.progress || 0;
          trainingMessage.value = task.message || '';

          if (task.status === 'COMPLETED') {
            stopPolling();
            trainingModel.value = false;
            ElMessage.success('模型训练完成并已成功加载');
            await fetchData();
            if (chart) {
              chart.dispose();
              chart = null;
            }
            await nextTick();
            initChart();
          } else if (task.status === 'FAILED') {
            stopPolling();
            trainingModel.value = false;
            ElMessage.error('训练失败: ' + task.message);
          }
        } catch (error) {
          console.error('轮询训练状态失败:', error);
          stopPolling();
          trainingModel.value = false;
          ElMessage.error('轮询失败，请重试');
        }
      }, 2000);
    };

    const stopPolling = () => {
      if (pollingTimer) {
        clearInterval(pollingTimer);
        pollingTimer = null;
      }
    };

    // 处理快捷操作
    const handleQuickAction = (action) => {
      switch (action.key) {
        // 管理员操作
        case 'addMaterial':
          router.push('/material/add');
          break;
        case 'addUser':
          router.push('/user/add');
          break;
        case 'addProject':
          router.push('/project/add');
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
          router.push('/expiry-warning');
          break;
        case 'passwordResetApproval':
          router.push('/password-approval');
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
        router.push('/inventory-warning');
      } else if (warning.type === 'expiry') {
        // 过期预警跳转到过期预警页面
        router.push('/expiry-warning');
      } else if (warning.level === 'danger') {
        // 危险级别预警默认跳转到过期预警
        router.push('/expiry-warning');
      } else {
        // 其他预警跳转到库存预警
        router.push('/inventory-warning');
      }
    };

    // 跳转到每日报告页面
    const goToWeeklyReport = () => {
      router.push('/daily-report');
    };

    // 跳转到我的申请页面
    const goToMyApplications = () => {
      router.push('/my-applications');
    };

    // 跳转到提交申请页面
    const goToAddApplication = () => {
      router.push('/application/add');
    };

    // 跳转到材料查询页面
    const goToMaterialQuery = () => {
      router.push('/user/materials');
    };

    // 获取申请状态类型
    const getStatusType = (status) => {
      const typeMap = {
        pending: 'warning',
        approved: 'success',
        rejected: 'danger',
        completed: 'info',
      };
      return typeMap[status] || 'info';
    };

    // 获取申请状态文本
    const getStatusText = (status) => {
      const textMap = {
        pending: '待审批',
        approved: '已通过',
        rejected: '已拒绝',
        completed: '已完成',
      };
      return textMap[status] || status;
    };

    // 获取一周的开始日期（周一）
    function getWeekStart(date) {
      const d = new Date(date);
      const day = d.getDay();
      const diff = d.getDate() - day + (day === 0 ? -6 : 1);
      return new Date(d.setDate(diff)).toISOString().split('T')[0];
    }

    // 初始化智能库存预测图表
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

    // 更新智能库存预测图表
    const updateChart = () => {
      if (!chart) return;

      // 准备图表数据（按时间分组的库存变化）
      const statsData = materialInventoryStats.value;
      if (!statsData || !statsData.historical) {
        return;
      }

      // 获取历史数据（后端已返回 yyyy-MM-dd 格式）
      let rawDates = Object.keys(statsData.historical);
      let inventoryData = rawDates.map((date) => statsData.historical[date] || 0);

      // 确保日期按升序排列（后端返回的 yyyy-MM-dd 格式可以直接排序）
      const dateValuePairs = rawDates
        .map((date, index) => ({
          date,
          value: inventoryData[index],
        }))
        .sort((a, b) => new Date(a.date) - new Date(b.date));

      let dates = dateValuePairs.map((item) => item.date);
      inventoryData = dateValuePairs.map((item) => item.value);

      // 使用后端返回的LSTM预测数据
      const predictionData = statsData.prediction || {};
      const predictedDates = Object.keys(predictionData).sort((a, b) => new Date(a) - new Date(b));
      const predictionValues = predictedDates.map(date => predictionData[date] || 0);

      // 后端已返回完整日期格式 yyyy-MM-dd，直接使用
      const extendedDates = [...dates, ...predictedDates];

      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'cross',
          },
        },
        legend: {
          data: [currentUser.role === 'admin' ? '库存总量' : '出库数量', 'LSTM预测'],
          top: 0,
          left: 'center',
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          top: 40,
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
            min: 'dataMin',
            max: function (value) {
              return Math.ceil(value.max * 1.1);
            },
          },
        ],
        series: [
          {
            name: currentUser.role === 'admin' ? '库存总量' : '出库数量',
            type: 'line',
            smooth: true,
            data: [...inventoryData, ...Array(7).fill(null)],
            itemStyle: {
              color: '#0D9488',
            },
            lineStyle: {
              color: '#0D9488',
            },
            showSymbol: true,
          },
          {
            name: 'LSTM预测',
            type: 'line',
            smooth: true,
            data: [...Array(dates.length).fill(null), ...predictionValues],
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

    // 获取用户统计数据
    const fetchUserStats = async () => {
      try {
        // 模拟获取用户统计数据，实际项目中应该调用API
        // const response = await getUserStats();
        // if (response.code === 200) {
        //   userStats.value = response.data;
        // }

        // 模拟数据
        userStats.value = {
          totalApplications: 12,
          pendingApplications: 2,
          approvedApplications: 9,
          rejectedApplications: 1,
          monthlyApplications: 3,
        };

        // 模拟热门材料数据
        hotMaterials.value = [
          { id: 1, name: 'PLA 白色', type: 'PLA', stock: 150 },
          { id: 2, name: 'ABS 黑色', type: 'ABS', stock: 80 },
          { id: 3, name: 'PETG 透明', type: 'PETG', stock: 45 },
          { id: 4, name: 'TPU 柔性', type: 'TPU', stock: 25 },
          { id: 5, name: 'PLA+ 红色', type: 'PLA+', stock: 60 },
        ];

        // 模拟最近申请记录
        recentUserApplications.value = [
          {
            id: 1,
            materialName: 'PLA 白色',
            quantity: 5,
            status: 'pending',
            createTime: '2026-03-11',
          },
          {
            id: 2,
            materialName: 'ABS 黑色',
            quantity: 3,
            status: 'approved',
            createTime: '2026-03-10',
          },
          {
            id: 3,
            materialName: 'PETG 透明',
            quantity: 2,
            status: 'completed',
            createTime: '2026-03-08',
          },
          {
            id: 4,
            materialName: 'TPU 柔性',
            quantity: 1,
            status: 'rejected',
            createTime: '2026-03-05',
          },
        ];
      } catch (error) {

      }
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

        // 获取库存统计数据（LSTM深度学习预测）
        const inventoryResponse = await getMaterialInventoryStats();
        if (inventoryResponse.code === 200) {
          const responseData = inventoryResponse.data;
          if (responseData && responseData.historical) {
            materialInventoryStats.value = {
              historical: responseData.historical,
              prediction: responseData.prediction || {},
              trend: responseData.trend || '平稳',
            };
          } else {
            materialInventoryStats.value = {
              historical: responseData || {},
              prediction: {},
              trend: '平稳',
            };
          }
        }

        // 获取LSTM深度学习预测数据（使用第一个有数据的材料）
        if (currentUser.role === 'admin') {
          try {
            const materialIds = Object.keys(materialInventoryStats.value.historical);
            if (materialIds.length > 0) {
              const firstMaterialId = materialIds[0]; // 使用第一个有数据的材料
              const lstmResponse = await predictWithLSTM(firstMaterialId);
              if (lstmResponse.code === 200) {
                lstmPredictionData.value = lstmResponse.data;
                // 将LSTM预测数据合并到图表数据中
                if (lstmResponse.data.predictions) {
                  materialInventoryStats.value.prediction = {
                    ...materialInventoryStats.value.prediction,
                    ...lstmResponse.data.predictions,
                  };
                }
              }
            }
          } catch (lstmError) {
            console.warn('LSTM预测获取失败:', lstmError);
          }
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

        // 普通用户获取个人统计数据
        if (currentUser.role !== 'admin') {
          await fetchUserStats();
        }

        // 更新图表
        nextTick(() => {
          updateChart();
          updateCategoryChart();
          if (categoryChart) categoryChart.resize();
        });
      } catch (error) {
        ElMessage.error('获取数据失败');
      }
    };

    // 监听 materialInventoryStats 变化，更新图表
    watch(
      () => materialInventoryStats.value,
      (newVal) => {
        if (newVal && newVal.historical && Object.keys(newVal.historical).length > 0) {
          nextTick(() => {
            // 如果图表已初始化则更新，否则初始化
            if (chart) {
              updateChart();
            } else {
              initChart();
            }
          });
        }
      },
      { deep: true }
    );

    // 组件挂载时初始化
    onMounted(() => {
      nextTick(() => {
        fetchData().then(() => {
          // 数据获取完成后再初始化图表
          initChart();
          initCategoryChart();
        });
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
      userStats,
      hotMaterials,
      recentUserApplications,
      materialInventoryStats,
      lstmPredictionData,
      trainingModel,
      trainingProgress,
      trainingMessage,
      cardHover,
      handleDateChange,
      refreshData,
      handleTrainModel,
      handleQuickAction,
      handleWarningAction,
      goToWeeklyReport,
      goToMyApplications,
      goToAddApplication,
      goToMaterialQuery,
      getStatusType,
      getStatusText,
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

/* 顶部区域：快捷操作和材料智能分析 */
.top-section {
  margin-bottom: 32px;
}

.quick-actions-card,
.analysis-card {
  height: 360px;
  display: flex;
  flex-direction: column;
}

.quick-actions-card :deep(.el-card__body),
.analysis-card :deep(.el-card__body) {
  flex: 1;
  padding: 16px;
}

/* 紧凑快捷操作网格 */
.quick-actions-grid-compact {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  height: 100%;
}

.quick-action-item-compact {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 8px;
  border-radius: 10px;
  border: 1px solid #e7e5e4;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.06);
  transition: all 0.3s;
  cursor: pointer;
}

.quick-action-item-compact:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
  background: #f0fdfa;
}

.quick-action-item-compact .quick-action-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  font-size: 20px;
}

.quick-action-item-compact .quick-action-title {
  font-size: 13px;
  font-weight: 500;
  color: #1e293b;
  text-align: center;
}

/* 小型图表容器 */
.chart-container-small {
  height: 280px;
  width: 100%;
}

/* 每日报告和材料分类网格布局 */
.report-category-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 32px;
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

.prediction-info {
  display: flex;
  align-items: center;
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

/* 用户快捷操作样式 */
.user-quick-actions {
  height: 18rem;
}

.user-quick-actions :deep(.el-card__body) {
  padding: 1rem;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.user-grid {
  grid-template-columns: repeat(3, 1fr);
  gap: 0.75rem;
  flex: 1;
  align-content: center;
}

/* 用户信息卡片 */
.user-info-card {
  height: auto;
  min-height: 200px;
}

.user-info-content {
  padding: 8px 0;
}

.user-avatar-section {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f1f5f9;
}

.user-avatar {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: linear-gradient(135deg, #0d9488 0%, #14b8a6 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.user-details {
  flex: 1;
}

.user-name {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 4px;
}

.user-role {
  font-size: 13px;
}

.user-stats {
  display: flex;
  justify-content: space-around;
  text-align: center;
}

.user-stat-item {
  flex: 1;
}

.user-stat-item .stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #0d9488;
  line-height: 1;
  margin-bottom: 4px;
}

.user-stat-item .stat-label {
  font-size: 12px;
  color: #64748b;
}

/* 热门材料卡片 */
.hot-materials-card {
  height: auto;
  min-height: 200px;
}

.hot-materials-list {
  padding: 8px 0;
}

.hot-material-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px solid #f1f5f9;
  cursor: pointer;
  transition: background-color 0.2s;
}

.hot-material-item:last-child {
  border-bottom: none;
}

.hot-material-item:hover {
  background-color: #f8fafc;
  margin: 0 -12px;
  padding-left: 12px;
  padding-right: 12px;
}

.material-rank {
  width: 24px;
  height: 24px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  flex-shrink: 0;
}

.rank-1 {
  background-color: #fef3c7;
  color: #d97706;
}

.rank-2 {
  background-color: #f3f4f6;
  color: #6b7280;
}

.rank-3 {
  background-color: #fef2f2;
  color: #dc2626;
}

.material-rank:not(.rank-1):not(.rank-2):not(.rank-3) {
  background-color: #f8fafc;
  color: #94a3b8;
}

.material-info {
  flex: 1;
  min-width: 0;
}

.material-name {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.material-type {
  font-size: 12px;
  color: #64748b;
}

.material-stock {
  flex-shrink: 0;
}

.empty-hot-materials {
  padding: 20px 0;
}

/* 申请记录卡片 */
.user-applications-card {
  min-height: 400px;
}

.applications-list {
  max-height: 350px;
  overflow-y: auto;
}

.application-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #f1f5f9;
}

.application-item:last-child {
  border-bottom: none;
}

.application-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.status-pending {
  background-color: #fffbeb;
  color: #f97316;
}

.status-approved {
  background-color: #ecfdf5;
  color: #059669;
}

.status-rejected {
  background-color: #fef2f2;
  color: #e11d48;
}

.status-completed {
  background-color: #f0fdfa;
  color: #0d9488;
}

.application-content {
  flex: 1;
  min-width: 0;
}

.application-title {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
  margin-bottom: 4px;
}

.application-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #64748b;
}

.application-quantity {
  white-space: nowrap;
}

.application-date {
  white-space: nowrap;
}

.application-status {
  flex-shrink: 0;
}

.empty-applications {
  padding: 40px 0;
}

/* 提示卡片 */
.tips-card {
  min-height: 400px;
}

.tips-list {
  padding: 8px 0;
}

.tip-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px 0;
  border-bottom: 1px solid #f1f5f9;
}

.tip-item:last-child {
  border-bottom: none;
}

.tip-icon {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background-color: #f0fdfa;
  color: #0d9488;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.tip-content {
  flex: 1;
}

.tip-title {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
  margin-bottom: 2px;
}

.tip-desc {
  font-size: 12px;
  color: #64748b;
}

/* 紧凑版使用提示样式 */
.tips-card-compact {
  height: 18rem;
}

.tips-card-compact :deep(.el-card__body) {
  padding: 1rem;
}

.tips-list-compact {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.tip-item-compact {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.5rem;
  border-radius: 0.5rem;
  transition: background-color 0.2s;
}

.tip-item-compact:hover {
  background-color: #f8fafc;
}

.tip-icon-compact {
  width: 2.25rem;
  height: 2.25rem;
  border-radius: 0.5rem;
  background-color: #f0fdfa;
  color: #0d9488;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.tip-content-compact {
  flex: 1;
  min-width: 0;
}

.tip-title-compact {
  font-size: 0.875rem;
  font-weight: 500;
  color: #1e293b;
  margin-bottom: 0.125rem;
}

.tip-desc-compact {
  font-size: 0.75rem;
  color: #64748b;
}

/* 快捷操作颜色样式 */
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
@media (max-width: 1200px) {
  .user-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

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

  /* 快捷操作和材料分类网格在小屏幕上改为垂直排列 */
  .report-category-grid {
    grid-template-columns: 1fr;
  }

  .quick-actions-grid-compact {
    grid-template-columns: repeat(2, 1fr);
  }

  .user-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .quick-actions-card,
  .analysis-card {
    height: auto;
    min-height: 300px;
    margin-bottom: 16px;
  }

  .overview-cards {
    grid-template-columns: 1fr;
  }

  .charts-grid {
    grid-template-columns: 1fr;
  }

  .warning-card {
    grid-column: 1;
    grid-row: 2;
  }

  .action-buttons {
    grid-template-columns: repeat(2, 1fr);
  }

  .user-stats {
    gap: 8px;
  }

  .user-stat-item .stat-value {
    font-size: 20px;
  }
}

@media (max-width: 480px) {
  .quick-actions-grid-compact {
    grid-template-columns: repeat(2, 1fr);
  }

  .user-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 8px;
  }

  .quick-action-item-compact {
    padding: 8px 4px;
  }

  .quick-action-item-compact .quick-action-icon {
    width: 32px;
    height: 32px;
    font-size: 16px;
  }

  .quick-action-item-compact .quick-action-title {
    font-size: 11px;
  }

  .action-buttons {
    grid-template-columns: 1fr;
  }

  .application-meta {
    flex-direction: column;
    gap: 2px;
  }
}
</style>
