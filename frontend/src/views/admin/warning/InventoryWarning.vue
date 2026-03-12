<template>
  <div class="inventory-warning">
    <!-- 顶部区域：页面标题 -->
    <div class="header-section">
      <h1 class="page-title">库存预警</h1>
    </div>

    <!-- 搜索与筛选区域 -->
    <el-card class="filter-card" shadow="never">
      <div class="filter-container">
        <!-- 搜索框 -->
        <div class="search-box">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索材料名称、类型、品牌"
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

        <!-- 库存状态筛选 -->
        <el-select
          v-model="searchForm.stockStatus"
          placeholder="库存状态"
          size="default"
          clearable
          class="filter-select"
        >
          <el-option label="库存不足" value="danger" />
          <el-option label="库存偏低" value="warning" />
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
          >共
          <span class="total-number">{{ filteredWarnings.length }}</span>
          条记录</span
        >
      </div>
    </div>

    <!-- 库存预警表格 -->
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

        <!-- 类型列 -->
        <el-table-column prop="type" label="类型" width="100" />

        <!-- 品牌列 -->
        <el-table-column prop="brand" label="品牌" width="120" />

        <!-- 当前库存列 -->
        <el-table-column prop="currentStock" label="当前库存(kg)" width="120" align="right">
          <template #default="scope">
            <span :class="getStockClass(scope.row.currentStock)">
              {{ scope.row.currentStock }}
            </span>
          </template>
        </el-table-column>

        <!-- 最低库存列 -->
        <el-table-column prop="minStock" label="最低库存(kg)" width="120" align="right" />

        <!-- 状态列 -->
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>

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
import { Box, Filter, Refresh, Search, Edit } from '@element-plus/icons-vue';
import { getInventoryWarnings } from '@/api/dashboard';

export default {
  name: 'InventoryWarning',
  components: {
    Box,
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
      stockStatus: '',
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
            (item.type && item.type.toLowerCase().includes(keyword)) ||
            (item.brand && item.brand.toLowerCase().includes(keyword)),
        );
      }
      if (searchForm.stockStatus) {
        result = result.filter((item) => {
          if (searchForm.stockStatus === 'danger') return item.currentStock < 5;
          if (searchForm.stockStatus === 'warning')
            return item.currentStock >= 5 && item.currentStock < 10;
          return true;
        });
      }
      return result;
    });

    // 获取库存预警数据
    const fetchWarnings = async () => {
      try {
        const response = await getInventoryWarnings();
        if (response.code === 200) {
          // 后端返回的数据在 warnings 字段中
          const data = response.warnings || [];
          // 转换数据格式以匹配表格列
          warnings.value = data.map((w) => {
            const currentStock = w.currentStock || 0;
            // 设置最低库存阈值为10
            const minStock = 10;
            let status = '正常';
            if (currentStock < 5) {
              status = '库存不足';
            } else if (currentStock < minStock) {
              status = '库存偏低';
            }
            return {
              materialId: w.materialId,
              materialName: w.materialName,
              type: w.type || '-',
              brand: w.brand || '-',
              currentStock: currentStock,
              minStock: minStock,
              status: status,
            };
          });
        }
      } catch (error) {
        console.error('获取库存预警失败:', error);
        // 失败时使用空数组，不显示错误
        warnings.value = [];
      }
    };

    // 获取库存样式
    const getStockClass = (stock) => {
      if (stock < 5) return 'stock-danger';
      if (stock < 10) return 'stock-warning';
      return 'stock-normal';
    };

    // 获取状态标签类型
    const getStatusType = (status) => {
      const typeMap = {
        库存不足: 'danger',
        库存偏低: 'warning',
        正常: 'success',
      };
      return typeMap[status] || 'info';
    };

    // 搜索和筛选
    const handleSearch = () => {
      // 计算属性自动处理
    };

    const resetFilter = () => {
      searchForm.keyword = '';
      searchForm.stockStatus = '';
      searchForm.startDate = '';
      searchForm.endDate = '';
    };

    // 处理预警
    const handleAction = (row) => {
      ElMessage.info(`处理材料: ${row.materialName}`);
      router.push('/materials');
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
      getStockClass,
      getStatusType,
      handleSearch,
      resetFilter,
      handleAction,
    };
  },
};
</script>

<style scoped>
.inventory-warning {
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

.stock-danger {
  color: #ef4444;
  font-weight: 600;
}

.stock-warning {
  color: #f59e0b;
  font-weight: 600;
}

.stock-normal {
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
  .inventory-warning {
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
