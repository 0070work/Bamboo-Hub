<template>
  <div class="inventory-statistics-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">库存统计</h1>
      <p class="page-subtitle">联合查询材料信息和库存数据，提供全面的库存统计分析</p>
    </div>

    <!-- 统计概览卡片 -->
    <div class="statistics-overview">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-icon blue">
              <el-icon><Collection /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ statistics.totalMaterials }}</div>
              <div class="stat-label">材料种类</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-icon green">
              <el-icon><Box /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ statistics.totalStock }}</div>
              <div class="stat-label">总库存量(kg)</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-icon orange">
              <el-icon><Money /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">¥{{ formatNumber(statistics.totalValue) }}</div>
              <div class="stat-label">库存总价值</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-icon red">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ statistics.lowStockCount }}</div>
              <div class="stat-label">低库存材料</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 材料库存统计表格 -->
    <el-card class="statistics-table-card" shadow="never">
      <template #header>
        <div class="table-header">
          <span class="table-title">材料库存明细</span>
          <div class="table-actions">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索材料名称、类型、品牌"
              prefix-icon="Search"
              clearable
              @clear="handleSearch"
              @input="handleSearch"
              style="width: 280px"
            />
            <el-button type="primary" @click="exportData">
              <el-icon><Download /></el-icon>
              导出Excel
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="filteredData" stripe border v-loading="loading" style="width: 100%">
        <el-table-column prop="materialId" label="ID" width="60" />
        <el-table-column prop="materialName" label="材料名称" min-width="150" />
        <el-table-column prop="type" label="类型" width="100" />
        <el-table-column prop="brand" label="品牌" width="120" />
        <el-table-column prop="color" label="颜色" width="100" />
        <el-table-column prop="stockQuantity" label="库存数量(kg)" width="120" align="right">
          <template #default="scope">
            <span :class="getStockClass(scope.row.stockQuantity)">
              {{ scope.row.stockQuantity }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="unitPrice" label="单价(¥)" width="100" align="right">
          <template #default="scope">
            {{ formatNumber(scope.row.unitPrice) }}
          </template>
        </el-table-column>
        <el-table-column prop="totalValue" label="库存价值(¥)" width="120" align="right">
          <template #default="scope">
            <span class="value-highlight">{{ formatNumber(scope.row.totalValue) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="batchCount" label="批次数量" width="100" align="center" />
        <el-table-column prop="expiryWarning" label="预警状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getWarningType(scope.row)" size="small">
              {{ getWarningText(scope.row) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 图表区域 -->
    <div class="charts-section">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card class="chart-card" shadow="never">
            <template #header>
              <span class="chart-title">材料类型库存分布</span>
            </template>
            <div ref="typeChartRef" class="chart-container"></div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card class="chart-card" shadow="never">
            <template #header>
              <span class="chart-title">品牌库存占比</span>
            </template>
            <div ref="brandChartRef" class="chart-container"></div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted, nextTick } from 'vue';
import { ElMessage } from 'element-plus';
import * as echarts from 'echarts';
import { Collection, Box, Money, Warning, Download } from '@element-plus/icons-vue';
import { getInventoryStatistics } from '@/api/inventory';

export default {
  name: 'InventoryStatistics',
  components: {
    Collection,
    Box,
    Money,
    Warning,
    Download,
  },
  setup() {
    const loading = ref(false);
    const searchKeyword = ref('');
    const currentPage = ref(1);
    const pageSize = ref(10);
    const total = ref(0);
    const typeChartRef = ref(null);
    const brandChartRef = ref(null);

    // 统计数据
    const statistics = reactive({
      totalMaterials: 0,
      totalStock: 0,
      totalValue: 0,
      lowStockCount: 0,
    });

    // 表格数据
    const tableData = ref([]);

    // 过滤后的数据
    const filteredData = computed(() => {
      if (!searchKeyword.value) {
        return tableData.value;
      }
      const keyword = searchKeyword.value.toLowerCase();
      return tableData.value.filter(
        (item) =>
          item.materialName?.toLowerCase().includes(keyword) ||
          item.type?.toLowerCase().includes(keyword) ||
          item.brand?.toLowerCase().includes(keyword),
      );
    });

    // 获取库存统计
    const fetchStatistics = async () => {
      loading.value = true;
      try {
        const response = await getInventoryStatistics({
          page: currentPage.value,
          limit: pageSize.value,
        });
        if (response.code === 200) {
          const data = response.data;
          statistics.totalMaterials = data.totalMaterials || 0;
          statistics.totalStock = data.totalStock || 0;
          statistics.totalValue = data.totalValue || 0;
          statistics.lowStockCount = data.lowStockCount || 0;
          tableData.value = data.list || [];
          total.value = data.total || 0;

          // 渲染图表
          nextTick(() => {
            renderCharts(data.typeDistribution, data.brandDistribution);
          });
        }
      } catch (error) {
        console.error('获取库存统计失败:', error);
        ElMessage.error('获取库存统计失败');
      } finally {
        loading.value = false;
      }
    };

    // 渲染图表
    const renderCharts = (typeData, brandData) => {
      // 类型分布饼图
      if (typeChartRef.value) {
        const typeChart = echarts.init(typeChartRef.value);
        typeChart.setOption({
          tooltip: { trigger: 'item' },
          legend: { bottom: '5%' },
          series: [
            {
              type: 'pie',
              radius: ['40%', '70%'],
              avoidLabelOverlap: false,
              itemStyle: {
                borderRadius: 10,
                borderColor: '#fff',
                borderWidth: 2,
              },
              label: { show: false },
              emphasis: {
                label: { show: true, fontSize: 16, fontWeight: 'bold' },
              },
              data: typeData || [],
            },
          ],
        });
      }

      // 品牌分布饼图
      if (brandChartRef.value) {
        const brandChart = echarts.init(brandChartRef.value);
        brandChart.setOption({
          tooltip: { trigger: 'item' },
          legend: { bottom: '5%' },
          series: [
            {
              type: 'pie',
              radius: ['40%', '70%'],
              avoidLabelOverlap: false,
              itemStyle: {
                borderRadius: 10,
                borderColor: '#fff',
                borderWidth: 2,
              },
              label: { show: false },
              emphasis: {
                label: { show: true, fontSize: 16, fontWeight: 'bold' },
              },
              data: brandData || [],
            },
          ],
        });
      }
    };

    // 获取库存样式
    const getStockClass = (quantity) => {
      if (quantity < 5) return 'stock-danger';
      if (quantity < 10) return 'stock-warning';
      return 'stock-normal';
    };

    // 获取预警类型
    const getWarningType = (row) => {
      if (row.stockQuantity < 5) return 'danger';
      if (row.stockQuantity < 10) return 'warning';
      if (row.nearExpiryCount > 0) return 'warning';
      return 'success';
    };

    // 获取预警文本
    const getWarningText = (row) => {
      if (row.stockQuantity < 5) return '库存不足';
      if (row.stockQuantity < 10) return '库存偏低';
      if (row.nearExpiryCount > 0) return '即将过期';
      return '正常';
    };

    // 格式化数字
    const formatNumber = (num) => {
      if (!num) return '0.00';
      return Number(num).toFixed(2);
    };

    // 搜索
    const handleSearch = () => {
      currentPage.value = 1;
      fetchStatistics();
    };

    // 导出数据
    const exportData = () => {
      ElMessage.success('导出功能开发中...');
    };

    // 分页
    const handleSizeChange = (val) => {
      pageSize.value = val;
      fetchStatistics();
    };

    const handleCurrentChange = (val) => {
      currentPage.value = val;
      fetchStatistics();
    };

    onMounted(() => {
      fetchStatistics();
    });

    return {
      loading,
      searchKeyword,
      currentPage,
      pageSize,
      total,
      statistics,
      tableData,
      filteredData,
      typeChartRef,
      brandChartRef,
      getStockClass,
      getWarningType,
      getWarningText,
      formatNumber,
      handleSearch,
      exportData,
      handleSizeChange,
      handleCurrentChange,
    };
  },
};
</script>

<style scoped>
.inventory-statistics-page {
  padding: 20px;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 8px 0;
}

.page-subtitle {
  font-size: 14px;
  color: #6b7280;
  margin: 0;
}

.statistics-overview {
  margin-bottom: 24px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 12px;
  border: none;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  font-size: 24px;
}

.stat-icon.blue {
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
  color: white;
}

.stat-icon.green {
  background: linear-gradient(135deg, #10b981, #059669);
  color: white;
}

.stat-icon.orange {
  background: linear-gradient(135deg, #f59e0b, #d97706);
  color: white;
}

.stat-icon.red {
  background: linear-gradient(135deg, #ef4444, #dc2626);
  color: white;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #6b7280;
}

.statistics-table-card {
  margin-bottom: 24px;
  border-radius: 12px;
  border: none;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.table-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.table-actions {
  display: flex;
  gap: 12px;
}

.stock-normal {
  color: #10b981;
  font-weight: 600;
}

.stock-warning {
  color: #f59e0b;
  font-weight: 600;
}

.stock-danger {
  color: #ef4444;
  font-weight: 600;
}

.value-highlight {
  color: #3b82f6;
  font-weight: 600;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e5e7eb;
}

.charts-section {
  margin-top: 24px;
}

.chart-card {
  border-radius: 12px;
  border: none;
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.chart-container {
  height: 300px;
}
</style>
