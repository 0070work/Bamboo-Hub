<template>
  <div class="warning-management">
    <!-- 顶部区域：页面标题 -->
    <div class="header-section">
      <h1 class="page-title">预警信息</h1>
    </div>

    <!-- 预警类型 Tabs -->
    <el-card class="warning-card" shadow="never">
      <el-tabs v-model="currentType" type="border-card" class="warning-tabs">
        <!-- 过期预警标签页 -->
        <el-tab-pane name="expiry">
          <template #label>
            <span class="tab-label">
              <el-icon><Timer /></el-icon>
              过期预警
              <el-badge
                :value="filteredExpiryWarnings.length"
                :max="99"
                class="tab-badge"
                v-if="filteredExpiryWarnings.length > 0"
              />
            </span>
          </template>

          <!-- 过期预警内容 -->
          <div class="tab-content">
            <!-- 搜索与筛选区域 -->
            <el-card class="filter-card" shadow="never">
              <div class="filter-container">
                <!-- 搜索框 -->
                <div class="search-box">
                  <el-input
                    v-model="expirySearchForm.keyword"
                    placeholder="搜索材料名称、批次号"
                    size="default"
                    clearable
                    @keyup.enter="handleExpirySearch"
                    @clear="handleExpirySearch"
                  >
                    <template #prefix>
                      <el-icon><Search /></el-icon>
                    </template>
                  </el-input>
                </div>

                <!-- 过期状态筛选 -->
                <el-select
                  v-model="expirySearchForm.expiryStatus"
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
                    v-model="expirySearchForm.startDate"
                    type="date"
                    placeholder="开始日期"
                    size="default"
                    value-format="YYYY-MM-DD"
                    class="date-picker"
                  />
                  <span class="date-separator">至</span>
                  <el-date-picker
                    v-model="expirySearchForm.endDate"
                    type="date"
                    placeholder="结束日期"
                    size="default"
                    value-format="YYYY-MM-DD"
                    class="date-picker"
                  />
                </div>

                <!-- 操作按钮 -->
                <div class="filter-actions">
                  <el-button
                    type="primary"
                    size="default"
                    @click="handleExpirySearch"
                    class="filter-btn"
                  >
                    <el-icon><Filter /></el-icon>
                    <span>筛选</span>
                  </el-button>
                  <el-button size="default" @click="resetExpiryFilter" class="reset-btn">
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
                  <span class="total-number">{{ filteredExpiryWarnings.length }}</span> 条记录</span
                >
              </div>
            </div>

            <!-- 过期预警表格 -->
            <el-table
              :data="filteredExpiryWarnings"
              style="width: 100%"
              stripe
              border
              v-loading="loading"
              class="warning-table"
              empty-text="暂无数据"
            >
              <!-- 序号列 -->
              <el-table-column type="index" label="序号" width="60" align="center" />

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
          </div>
        </el-tab-pane>

        <!-- 库存预警标签页 -->
        <el-tab-pane name="inventory">
          <template #label>
            <span class="tab-label">
              <el-icon><Box /></el-icon>
              库存预警
              <el-badge
                :value="filteredInventoryWarnings.length"
                :max="99"
                class="tab-badge"
                v-if="filteredInventoryWarnings.length > 0"
              />
            </span>
          </template>

          <!-- 库存预警内容 -->
          <div class="tab-content">
            <!-- 搜索与筛选区域 -->
            <el-card class="filter-card" shadow="never">
              <div class="filter-container">
                <!-- 搜索框 -->
                <div class="search-box">
                  <el-input
                    v-model="inventorySearchForm.keyword"
                    placeholder="搜索材料名称、类型、品牌"
                    size="default"
                    clearable
                    @keyup.enter="handleInventorySearch"
                    @clear="handleInventorySearch"
                  >
                    <template #prefix>
                      <el-icon><Search /></el-icon>
                    </template>
                  </el-input>
                </div>

                <!-- 库存状态筛选 -->
                <el-select
                  v-model="inventorySearchForm.stockStatus"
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
                    v-model="inventorySearchForm.startDate"
                    type="date"
                    placeholder="开始日期"
                    size="default"
                    value-format="YYYY-MM-DD"
                    class="date-picker"
                  />
                  <span class="date-separator">至</span>
                  <el-date-picker
                    v-model="inventorySearchForm.endDate"
                    type="date"
                    placeholder="结束日期"
                    size="default"
                    value-format="YYYY-MM-DD"
                    class="date-picker"
                  />
                </div>

                <!-- 操作按钮 -->
                <div class="filter-actions">
                  <el-button
                    type="primary"
                    size="default"
                    @click="handleInventorySearch"
                    class="filter-btn"
                  >
                    <el-icon><Filter /></el-icon>
                    <span>筛选</span>
                  </el-button>
                  <el-button size="default" @click="resetInventoryFilter" class="reset-btn">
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
                  <span class="total-number">{{ filteredInventoryWarnings.length }}</span>
                  条记录</span
                >
              </div>
            </div>

            <!-- 库存预警表格 -->
            <el-table
              :data="filteredInventoryWarnings"
              style="width: 100%"
              stripe
              border
              v-loading="loading"
              class="warning-table"
              empty-text="暂无数据"
            >
              <!-- 序号列 -->
              <el-table-column type="index" label="序号" width="60" align="center" />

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
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Timer, Box, Filter, Refresh, Search, Edit } from '@element-plus/icons-vue';
import { getInventoryWarnings } from '@/api/dashboard';
import { getMaterialList } from '@/api/material';
import { getExpiringMaterials, getExpiredMaterials } from '@/api/expiryWarning';
import { getInventoryBatchList } from '@/api/inventory';

export default {
  name: 'WarningList',
  components: {
    Timer,
    Box,
    Filter,
    Refresh,
    Search,
    Edit,
  },
  setup() {
    const router = useRouter();

    // 当前预警类型
    const currentType = ref('expiry');

    // 加载状态
    const loading = ref(false);

    // 过期预警搜索表单
    const expirySearchForm = reactive({
      keyword: '',
      expiryStatus: '',
      startDate: '',
      endDate: '',
    });

    // 库存预警搜索表单
    const inventorySearchForm = reactive({
      keyword: '',
      stockStatus: '',
      startDate: '',
      endDate: '',
    });

    // 过期预警数据
    const expiryWarnings = ref([]);

    // 库存预警数据
    const inventoryWarnings = ref([]);

    // 过滤后的过期预警
    const filteredExpiryWarnings = computed(() => {
      let result = expiryWarnings.value;
      if (expirySearchForm.keyword) {
        const keyword = expirySearchForm.keyword.toLowerCase();
        result = result.filter(
          (item) =>
            item.materialName.toLowerCase().includes(keyword) ||
            item.batchNo.toLowerCase().includes(keyword),
        );
      }
      if (expirySearchForm.expiryStatus) {
        result = result.filter((item) => {
          if (expirySearchForm.expiryStatus === 'overdue') return item.daysUntilExpiry < 0;
          if (expirySearchForm.expiryStatus === 'near')
            return item.daysUntilExpiry >= 0 && item.daysUntilExpiry <= 30;
          if (expirySearchForm.expiryStatus === 'normal') return item.daysUntilExpiry > 30;
          return true;
        });
      }
      return result;
    });

    // 过滤后的库存预警
    const filteredInventoryWarnings = computed(() => {
      let result = inventoryWarnings.value;
      if (inventorySearchForm.keyword) {
        const keyword = inventorySearchForm.keyword.toLowerCase();
        result = result.filter(
          (item) =>
            item.materialName.toLowerCase().includes(keyword) ||
            (item.type && item.type.toLowerCase().includes(keyword)) ||
            (item.brand && item.brand.toLowerCase().includes(keyword)),
        );
      }
      if (inventorySearchForm.stockStatus) {
        result = result.filter((item) => {
          if (inventorySearchForm.stockStatus === 'danger') return item.currentStock < 5;
          if (inventorySearchForm.stockStatus === 'warning')
            return item.currentStock >= 5 && item.currentStock < 10;
          return true;
        });
      }
      return result;
    });

    // 获取过期预警数据
    const fetchExpiryWarnings = async () => {
      try {
        // 获取即将过期和已过期的材料
        const [expiringRes, expiredRes] = await Promise.all([
          getExpiringMaterials({ days: 30 }),
          getExpiredMaterials(),
        ]);

        const warnings = [];

        // 处理即将过期的材料
        if (expiringRes.code === 200 && expiringRes.data) {
          expiringRes.data.forEach((item) => {
            const batch = item.batch || {};
            const material = item.material || {};
            warnings.push({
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
            warnings.push({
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

        expiryWarnings.value = warnings;
      } catch (error) {
        console.error('获取过期预警失败:', error);
        expiryWarnings.value = [];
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

    // 获取库存预警数据
    const fetchInventoryWarnings = async () => {
      try {
        const response = await getInventoryWarnings();
        if (response.code === 200) {
          // 后端返回的数据在 warnings 字段中
          const warnings = response.warnings || [];
          // 转换数据格式以匹配表格列
          inventoryWarnings.value = warnings.map((w) => {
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
        inventoryWarnings.value = [];
      }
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

    // 过期预警搜索和筛选
    const handleExpirySearch = () => {
      // 计算属性自动处理
    };

    const resetExpiryFilter = () => {
      expirySearchForm.keyword = '';
      expirySearchForm.expiryStatus = '';
      expirySearchForm.startDate = '';
      expirySearchForm.endDate = '';
    };

    // 库存预警搜索和筛选
    const handleInventorySearch = () => {
      // 计算属性自动处理
    };

    const resetInventoryFilter = () => {
      inventorySearchForm.keyword = '';
      inventorySearchForm.stockStatus = '';
      inventorySearchForm.startDate = '';
      inventorySearchForm.endDate = '';
    };

    // 处理预警
    const handleAction = (row) => {
      ElMessage.info(`处理材料: ${row.materialName}`);
      if (currentType.value === 'expiry') {
        router.push('/inventory');
      } else {
        router.push('/materials');
      }
    };

    onMounted(() => {
      loading.value = true;
      Promise.all([fetchExpiryWarnings(), fetchInventoryWarnings()]).finally(() => {
        loading.value = false;
      });
    });

    return {
      currentType,
      loading,
      expirySearchForm,
      inventorySearchForm,
      expiryWarnings,
      inventoryWarnings,
      filteredExpiryWarnings,
      filteredInventoryWarnings,
      formatDate,
      getExpiryClass,
      getExpiryTagType,
      getStockClass,
      getStatusType,
      handleExpirySearch,
      resetExpiryFilter,
      handleInventorySearch,
      resetInventoryFilter,
      handleAction,
    };
  },
};
</script>

<style scoped>
.warning-management {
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

/* 预警卡片 */
.warning-card {
  border-radius: 8px;
  border: none;
}

.warning-tabs {
  border-radius: 8px;
  overflow: hidden;
}

.warning-tabs :deep(.el-tabs__header) {
  margin-bottom: 0;
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 6px;
}

.tab-badge {
  margin-left: 4px;
}

.tab-content {
  padding: 20px;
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
  .warning-management {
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
