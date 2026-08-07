<template>
  <div class="expiry-warning">
    <!-- 顶部区域：页面标题 -->
    <div class="header-section">
      <h1 class="page-title">{{ $t('warning.expiryTitle') }}</h1>
    </div>

    <!-- 统计卡片区域 -->
    <div class="stats-section">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card class="stat-card" shadow="never">
            <div class="stat-content">
              <div class="stat-icon danger">
                <el-icon><Timer /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.overdue }}</div>
                <div class="stat-label">{{ $t('warning.expired') }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="stat-card" shadow="never">
            <div class="stat-content">
              <div class="stat-icon warning">
                <el-icon><Timer /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.nearExpiry }}</div>
                <div class="stat-label">{{ $t('warning.nearExpiry') }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="stat-card" shadow="never">
            <div class="stat-content">
              <div class="stat-icon info">
                <el-icon><Timer /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.total }}</div>
                <div class="stat-label">{{ $t('warning.totalWarnings') }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 搜索与筛选区域 -->
    <el-card class="filter-card" shadow="never">
      <div class="filter-container">
        <!-- 搜索框 -->
        <div class="search-box">
          <el-input
            v-model="searchForm.keyword"
            :placeholder="$t('warning.expirySearchPlaceholder')"
            size="default"
            clearable
            @keyup.enter="handleSearch"
            @clear="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>

        <!-- 过期状态筛选 -->
        <el-select
          v-model="searchForm.expiryStatus"
          :placeholder="$t('warning.expiryStatus')"
          size="default"
          clearable
          class="filter-select"
        >
          <el-option :label="$t('warning.expired')" value="overdue" />
          <el-option :label="$t('warning.nearExpiry')" value="near" />
          <el-option :label="$t('warning.levelNormal')" value="normal" />
        </el-select>

        <!-- 日期范围选择器 -->
        <div class="date-range-box">
          <el-date-picker
            v-model="searchForm.startDate"
            type="date"
            :placeholder="$t('common.startDate')"
            size="default"
            value-format="YYYY-MM-DD"
            class="date-picker"
          />
          <span class="date-separator">{{ $t('common.to') }}</span>
          <el-date-picker
            v-model="searchForm.endDate"
            type="date"
            :placeholder="$t('common.endDate')"
            size="default"
            value-format="YYYY-MM-DD"
            class="date-picker"
          />
        </div>

        <!-- 操作按钮 -->
        <div class="filter-actions">
          <el-button type="primary" size="default" @click="handleSearch" class="filter-btn">
            <el-icon><Filter /></el-icon>
            <span>{{ $t('common.filter') }}</span>
          </el-button>
          <el-button size="default" @click="resetFilter" class="reset-btn">
            <el-icon><Refresh /></el-icon>
            <span>{{ $t('common.reset') }}</span>
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 数据操作工具栏 -->
    <div class="toolbar-section">
      <div class="toolbar-left">
        <span class="total-text">{{ totalCountText }}</span>
        <el-checkbox v-model="showProcessed" class="show-processed-checkbox">
          {{ $t('warning.showProcessed') }}
        </el-checkbox>
        <el-button
          v-if="getProcessedWarnings().length > 0"
          type="danger"
          link
          size="small"
          @click="clearProcessed"
        >
          {{ $t('warning.clearProcessed') }}
        </el-button>
      </div>
    </div>

    <!-- 过期预警表格 -->
    <el-card class="data-card" shadow="never" v-loading="loading">
      <el-table
        :data="filteredWarnings"
        style="width: 100%"
        stripe
        border
        class="warning-table"
        :empty-text="$t('common.noData')"
      >
        <!-- 材料名称列 -->
        <el-table-column
          prop="materialName"
          :label="$t('material.name')"
          min-width="150"
          show-overflow-tooltip
        />

        <!-- 批次号列 -->
        <el-table-column prop="batchNo" :label="$t('warning.batchNo')" width="120" />

        <!-- 过期日期列 -->
        <el-table-column prop="expiryDate" :label="$t('warning.expiryDate')" width="120">
          <template #default="scope">
            <span :class="getExpiryClass(scope.row.expiryDate)">
              {{ formatDate(scope.row.expiryDate) }}
            </span>
          </template>
        </el-table-column>

        <!-- 数量列 -->
        <el-table-column prop="quantity" :label="$t('warning.quantity')" width="100" align="right" />

        <!-- 剩余天数列 -->
        <el-table-column prop="daysUntilExpiry" :label="$t('warning.remainingDays')" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getExpiryTagType(scope.row.daysUntilExpiry)" size="small">
              {{ $t('warning.daysFormat', { days: scope.row.daysUntilExpiry }) }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 仓库位置列 -->
        <el-table-column prop="warehouseLocation" :label="$t('warning.warehouseLocation')" width="120" />

        <!-- 风险分数列 -->
        <el-table-column prop="score" :label="$t('warning.riskScore')" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getScoreType(scope.row.score)" size="small">
              {{ $t('warning.scoreFormat', { score: scope.row.score }) }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 固定操作列 -->
        <el-table-column :label="$t('common.actions')" width="120" fixed="right" align="center">
          <template #default="scope">
            <el-button
              type="primary"
              plain
              size="small"
              @click="handleAction(scope.row)"
              class="action-button"
            >
              <el-icon><Edit /></el-icon>
              <span>{{ $t('common.process') }}</span>
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import { useI18n } from 'vue-i18n';
import { ElMessage } from 'element-plus';
import { Timer, Filter, Refresh, Search, Edit } from '@element-plus/icons-vue';
import { getExpiringMaterials, getExpiredMaterials } from '@/api/expiryWarning';

export default {
  name: 'ExpiryWarning',
  components: {
    Timer,
    Filter,
    Refresh,
    Search,
    Edit,
  },
  setup() {
    const router = useRouter();
    const { t } = useI18n();

    // 加载状态
    const loading = ref(false);

    // 搜索表单
    const searchForm = reactive({
      keyword: '',
      expiryStatus: '',
      startDate: '',
      endDate: '',
    });

    // 预警数据
    const warnings = ref([]);

    // 是否显示已处理的预警
    const showProcessed = ref(false);

    // 已处理的预警ID列表（从本地存储读取）
    const getProcessedWarnings = () => {
      const processed = localStorage.getItem('processedExpiryWarnings');
      return processed ? JSON.parse(processed) : [];
    };

    // 保存已处理的预警ID到本地存储
    const saveProcessedWarning = (id) => {
      const processed = getProcessedWarnings();
      if (!processed.includes(id)) {
        processed.push(id);
        localStorage.setItem('processedExpiryWarnings', JSON.stringify(processed));
      }
    };

    // 清除所有已处理记录
    const clearProcessed = () => {
      localStorage.removeItem('processedExpiryWarnings');
      ElMessage.success(t('warning.cleared'));
      fetchWarnings();
    };

    // 过滤后的预警（根据showProcessed决定是否排除已处理的）
    const filteredWarnings = computed(() => {
      const processedIds = getProcessedWarnings();
      let result = warnings.value;

      // 如果不显示已处理的，则过滤掉
      if (!showProcessed.value) {
        result = result.filter((item) => !processedIds.includes(item.id));
      }

      if (searchForm.keyword) {
        const keyword = searchForm.keyword.toLowerCase();
        result = result.filter(
          (item) =>
            item.materialName.toLowerCase().includes(keyword) ||
            item.batchNo.toLowerCase().includes(keyword),
        );
      }
      if (searchForm.expiryStatus) {
        result = result.filter((item) => {
          if (searchForm.expiryStatus === 'overdue') return item.daysUntilExpiry < 0;
          if (searchForm.expiryStatus === 'near')
            return item.daysUntilExpiry >= 0 && item.daysUntilExpiry <= 30;
          if (searchForm.expiryStatus === 'normal') return item.daysUntilExpiry > 30;
          return true;
        });
      }
      return result;
    });

    // 统计数据（基于过滤后的数据）
    const stats = computed(() => {
      const data = filteredWarnings.value;
      return {
        overdue: data.filter((item) => item.daysUntilExpiry < 0).length,
        nearExpiry: data.filter((item) => item.daysUntilExpiry >= 0 && item.daysUntilExpiry <= 30).length,
        total: data.length,
      };
    });

    // 总数文本
    const totalCountText = computed(() => {
      return t('warning.totalCount', { count: filteredWarnings.value.length });
    });

    // 获取过期预警数据
    const fetchWarnings = async () => {
      try {
        // 获取即将过期和已过期的材料
        const [expiringRes, expiredRes] = await Promise.all([
          getExpiringMaterials({ days: 30 }),
          getExpiredMaterials(),
        ]);

        const data = [];

        // 处理即将过期的材料
        if (expiringRes.code === 200 && expiringRes.data) {
          expiringRes.data.forEach((item) => {
            const record = item.record || {};
            const material = item.material || {};
            data.push({
              id: record.id,
              materialName: material.name || t('warning.unknownMaterial'),
              batchNo: record.batchNumber || '-',
              expiryDate: record.expiryDate,
              quantity: record.quantity || 0,
              daysUntilExpiry: item.daysToExpiry || calculateDaysUntilExpiry(record.expiryDate),
              warehouseLocation: record.warehouseLocation || '-',
              score: item.score || 0,
            });
          });
        }

        // 处理已过期的材料
        if (expiredRes.code === 200 && expiredRes.data) {
          expiredRes.data.forEach((item) => {
            const record = item.record || {};
            const material = item.material || {};
            data.push({
              id: record.id,
              materialName: material.name || t('warning.unknownMaterial'),
              batchNo: record.batchNumber || '-',
              expiryDate: record.expiryDate,
              quantity: record.quantity || 0,
              daysUntilExpiry: -Math.abs(item.daysExpired || 0),
              warehouseLocation: record.warehouseLocation || '-',
              score: item.score || 0,
            });
          });
        }

        warnings.value = data;
      } catch (error) {
        console.error('获取过期预警失败:', error);
        warnings.value = [];
      }
    };

    // 计算剩余天数
    const calculateDaysUntilExpiry = (expiryDate) => {
      if (!expiryDate) return 0;
      const expiry = new Date(expiryDate);
      const today = new Date();
      const diffTime = expiry - today;
      return Math.ceil(diffTime / (1000 * 60 * 60 * 24));
    };

    // 格式化日期
    const formatDate = (dateStr) => {
      if (!dateStr) return '-';
      const date = new Date(dateStr);
      return date.toLocaleDateString('zh-CN');
    };

    // 获取过期日期样式
    const getExpiryClass = (expiryDate) => {
      const days = getDaysUntilExpiry(expiryDate);
      if (days < 0) return 'expiry-overdue';
      if (days <= 7) return 'expiry-urgent';
      if (days <= 30) return 'expiry-warning';
      return 'expiry-normal';
    };

    // 获取剩余天数
    const getDaysUntilExpiry = (expiryDate) => {
      if (!expiryDate) return 0;
      const expiry = new Date(expiryDate);
      const today = new Date();
      const diffTime = expiry - today;
      return Math.ceil(diffTime / (1000 * 60 * 60 * 24));
    };

    // 获取过期标签类型
    const getExpiryTagType = (days) => {
      if (days < 0) return 'danger';
      if (days <= 7) return 'danger';
      if (days <= 30) return 'warning';
      return 'info';
    };

    // 获取分数标签类型
    const getScoreType = (score) => {
      if (score < 25) return 'danger';
      if (score < 45) return 'warning';
      if (score < 65) return '';
      return 'success';
    };

    // 搜索和筛选
    const handleSearch = () => {
      // 计算属性自动处理
    };

    const resetFilter = () => {
      searchForm.keyword = '';
      searchForm.expiryStatus = '';
      searchForm.startDate = '';
      searchForm.endDate = '';
    };

    // 处理预警
    const handleAction = (row) => {
      // 标记为已处理
      saveProcessedWarning(row.id);
      ElMessage.success(t('warning.processedMaterial', { name: row.materialName }));
      // 刷新列表，已处理的将被过滤掉
      fetchWarnings();
    };

    onMounted(() => {
      loading.value = true;
      fetchWarnings().finally(() => {
        loading.value = false;
      });
    });

    return {
      loading,
      searchForm,
      warnings,
      filteredWarnings,
      stats,
      showProcessed,
      totalCountText,
      formatDate,
      getExpiryClass,
      getExpiryTagType,
      getScoreType,
      handleSearch,
      resetFilter,
      handleAction,
      clearProcessed,
      getProcessedWarnings,
    };
  },
};
</script>

<style scoped>
.expiry-warning {
  padding: 20px;
  background-color: #fffbeb;
  min-height: 100vh;
}

/* 顶部区域 */
.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 0 4px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

/* 筛选卡片 */
.filter-card {
  margin-bottom: 20px;
  border-radius: 8px;
}

.filter-container {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: nowrap;
  justify-content: space-between;
}

.search-box {
  flex: 1;
  min-width: 200px;
  max-width: 280px;
}

.filter-select {
  width: 120px;
}

.date-range-box {
  display: flex;
  align-items: center;
  gap: 4px;
}

.date-picker {
  width: 130px;
}

.date-separator {
  color: #909399;
  font-size: 14px;
}

.filter-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: auto;
}

.filter-btn,
.reset-btn {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 工具栏 */
.toolbar-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding: 0 4px;
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.total-text {
  font-size: 14px;
  color: #606266;
}

.total-number {
  color: #409eff;
  font-weight: 600;
}

.show-processed-checkbox {
  margin-left: 8px;
}

/* 统计卡片样式 */
.stats-section {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 8px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 8px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.stat-icon.danger {
  background-color: #fef2f2;
  color: #ef4444;
}

.stat-icon.warning {
  background-color: #fffbeb;
  color: #f59e0b;
}

.stat-icon.info {
  background-color: #eff6ff;
  color: #3b82f6;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #1f2937;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: #6b7280;
  margin-top: 4px;
}

/* 数据卡片 */
.data-card {
  border-radius: 8px;
}

/* 预警表格 */
.warning-table {
  width: 100%;
  border-radius: 8px;
  overflow: hidden;
}

.expiry-overdue {
  color: #ef4444;
  font-weight: 600;
}

.expiry-urgent {
  color: #ef4444;
  font-weight: 600;
}

.expiry-warning {
  color: #f59e0b;
  font-weight: 600;
}

.expiry-normal {
  color: #10b981;
}

/* 处理按钮样式 */
.action-button {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .filter-container {
    flex-wrap: wrap;
  }

  .search-box {
    width: 100%;
  }

  .filter-select,
  .date-picker {
    width: 100%;
  }

  .date-range-box {
    width: 100%;
  }
}

@media (max-width: 768px) {
  .expiry-warning {
    padding: 12px;
  }

  .header-section {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }

  .toolbar-section {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }
}
</style>
