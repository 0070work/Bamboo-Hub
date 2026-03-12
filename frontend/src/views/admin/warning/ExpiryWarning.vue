<template>
  <div class="expiry-warning">
    <!-- 顶部区域：页面标题 -->
    <div class="header-section">
      <h1 class="page-title">过期预警</h1>
    </div>

    <!-- 搜索与筛选区域 -->
    <el-card class="filter-card" shadow="never">
      <div class="filter-container">
        <!-- 搜索框 -->
        <div class="search-box">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索材料名称、批次号"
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
          placeholder="过期状态"
          size="default"
          clearable
          class="filter-select"
        >
          <el-option label="已过期" value="overdue" />
          <el-option label="即将过期" value="near" />
          <el-option label="正常" value="normal" />
        </el-select>

        <!-- 日期范围选择器 -->
        <div class="date-range-box">
          <el-date-picker
            v-model="searchForm.startDate"
            type="date"
            placeholder="开始日期"
            size="default"
            value-format="YYYY-MM-DD"
            class="date-picker"
          />
          <span class="date-separator">至</span>
          <el-date-picker
            v-model="searchForm.endDate"
            type="date"
            placeholder="结束日期"
            size="default"
            value-format="YYYY-MM-DD"
            class="date-picker"
          />
        </div>

        <!-- 操作按钮 -->
        <div class="filter-actions">
          <el-button type="primary" size="default" @click="handleSearch" class="filter-btn">
            <el-icon><Filter /></el-icon>
            <span>筛选</span>
          </el-button>
          <el-button size="default" @click="resetFilter" class="reset-btn">
            <el-icon><Refresh /></el-icon>
            <span>重置</span>
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 数据操作工具栏 -->
    <div class="toolbar-section">
      <div class="toolbar-left">
        <span class="total-text"
          >共 <span class="total-number">{{ filteredWarnings.length }}</span> 条记录</span
        >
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
        empty-text="暂无数据"
      >
        <!-- 材料名称列 -->
        <el-table-column
          prop="materialName"
          label="材料名称"
          min-width="150"
          show-overflow-tooltip
        />

        <!-- 批次号列 -->
        <el-table-column prop="batchNo" label="批次号" width="120" />

        <!-- 过期日期列 -->
        <el-table-column prop="expiryDate" label="过期日期" width="120">
          <template #default="scope">
            <span :class="getExpiryClass(scope.row.expiryDate)">
              {{ formatDate(scope.row.expiryDate) }}
            </span>
          </template>
        </el-table-column>

        <!-- 数量列 -->
        <el-table-column prop="quantity" label="数量(kg)" width="100" align="right" />

        <!-- 剩余天数列 -->
        <el-table-column prop="daysUntilExpiry" label="剩余天数" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getExpiryTagType(scope.row.daysUntilExpiry)" size="small">
              {{ scope.row.daysUntilExpiry }}天
            </el-tag>
          </template>
        </el-table-column>

        <!-- 仓库位置列 -->
        <el-table-column prop="warehouseLocation" label="仓库位置" width="120" />

        <!-- 固定操作列 -->
        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="scope">
            <el-button
              type="primary"
              plain
              size="small"
              @click="handleAction(scope.row)"
              class="action-button"
            >
              <el-icon><Edit /></el-icon>
              <span>处理</span>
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

    // 过滤后的预警
    const filteredWarnings = computed(() => {
      let result = warnings.value;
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
            const batch = item.batch || {};
            const material = item.material || {};
            data.push({
              id: batch.id,
              materialName: material.name || '未知材料',
              batchNo: batch.batchNumber || '-',
              expiryDate: batch.expiryDate,
              quantity: batch.quantity || 0,
              daysUntilExpiry: item.daysToExpiry || calculateDaysUntilExpiry(batch.expiryDate),
              warehouseLocation: batch.warehouseLocation || '-',
            });
          });
        }

        // 处理已过期的材料
        if (expiredRes.code === 200 && expiredRes.data) {
          expiredRes.data.forEach((item) => {
            const batch = item.batch || {};
            const material = item.material || {};
            data.push({
              id: batch.id,
              materialName: material.name || '未知材料',
              batchNo: batch.batchNumber || '-',
              expiryDate: batch.expiryDate,
              quantity: batch.quantity || 0,
              daysUntilExpiry: -Math.abs(item.daysExpired || 0),
              warehouseLocation: batch.warehouseLocation || '-',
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
      ElMessage.info(`处理材料: ${row.materialName}`);
      router.push('/inventory');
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
      formatDate,
      getExpiryClass,
      getExpiryTagType,
      handleSearch,
      resetFilter,
      handleAction,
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
  gap: 10px;
}

.total-text {
  font-size: 14px;
  color: #606266;
}

.total-number {
  color: #409eff;
  font-weight: 600;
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
