<template>
  <div class="inventory-management">
    <!-- 顶部区域：页面标题与全局操作 -->
    <div class="header-section">
      <div class="header-left">
        <h1 class="page-title">{{ $t('inventory.title') }}</h1>
      </div>
      <div class="header-actions">
        <el-dropdown class="operation-dropdown" @command="handleOperation">
          <el-button type="primary" size="default" class="add-btn">
            <el-icon><Plus /></el-icon>
            <span>{{ $t('inventory.operation') }}</span>
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="purchase">
                <el-icon><Download /></el-icon>
                <span>{{ $t('inventory.purchaseInbound') }}</span>
              </el-dropdown-item>
              <el-dropdown-item command="return_in">
                <el-icon><RefreshLeft /></el-icon>
                <span>{{ $t('inventory.returnInbound') }}</span>
              </el-dropdown-item>
              <el-dropdown-item command="consume">
                <el-icon><Upload /></el-icon>
                <span>{{ $t('inventory.consumeOutbound') }}</span>
              </el-dropdown-item>
              <el-dropdown-item command="scrap">
                <el-icon><Delete /></el-icon>
                <span>{{ $t('inventory.scrap') }}</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <el-dropdown class="export-dropdown">
          <el-button type="primary" size="default" plain class="export-btn">
            <el-icon><Download /></el-icon>
            <span>{{ $t('common.export') }}</span>
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="handleExport()">{{ $t('inventory.exportAll') }}</el-dropdown-item>
              <el-dropdown-item @click="showExportDialog()">{{ $t('inventory.exportByDate') }}</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <!-- 搜索与筛选区域 -->
    <el-card class="filter-card" shadow="never">
      <div class="filter-container">
        <!-- 材料名称搜索框 -->
        <div class="search-box">
          <el-input
            v-model="searchForm.materialName"
            :placeholder="$t('inventory.materialNamePlaceholder')"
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

        <!-- 项目名称搜索框 -->
        <div class="search-box">
          <el-input
            v-model="searchForm.projectName"
            :placeholder="$t('inventory.projectNamePlaceholder')"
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

        <!-- 操作类型筛选 -->
        <el-select
          v-model="searchForm.type"
          :placeholder="$t('inventory.typePlaceholder')"
          size="default"
          clearable
          class="filter-select"
        >
          <el-option :label="$t('inventory.purchaseInbound')" value="purchase" />
          <el-option :label="$t('inventory.returnInbound')" value="return_in" />
          <el-option :label="$t('inventory.consumeOutbound')" value="consume" />
          <el-option :label="$t('inventory.returnOutbound')" value="return_out" />
          <el-option :label="$t('inventory.scrap')" value="scrap" />
        </el-select>

        <!-- 日期范围选择器 -->
        <div class="date-range-box">
          <el-date-picker
            v-model="searchForm.startDate"
            type="date"
            :placeholder="$t('inventory.startDatePlaceholder')"
            size="default"
            value-format="YYYY-MM-DD"
            class="date-picker"
          />
          <span class="date-separator">{{ $t('inventory.to') }}</span>
          <el-date-picker
            v-model="searchForm.endDate"
            type="date"
            :placeholder="$t('inventory.endDatePlaceholder')"
            size="default"
            value-format="YYYY-MM-DD"
            class="date-picker"
          />
        </div>

        <!-- 操作按钮 -->
        <div class="filter-actions">
          <el-button type="primary" size="default" @click="handleSearch" class="filter-btn">
            <el-icon><Filter /></el-icon>
            <span>{{ $t('common.search') }}</span>
          </el-button>
          <el-button size="default" @click="handleReset" class="reset-btn">
            <el-icon><Refresh /></el-icon>
            <span>{{ $t('common.reset') }}</span>
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 核心数据展示区：表格 -->
    <el-card class="data-card" shadow="never" v-loading="loading">
      <el-table
        :data="tableData"
        style="width: 100%"
        stripe
        border
        row-key="id"
        class="inventory-table"
        :empty-text="$t('inventory.noData')"
      >
        <!-- 材料名称列 -->
        <el-table-column
          prop="materialName"
          :label="$t('inventory.materialName')"
          min-width="150"
          show-overflow-tooltip
        />

        <!-- 批次号列 -->
        <el-table-column prop="batchNumber" :label="$t('inventory.batchNumber')" min-width="120">
          <template #default="scope">
            <el-tag v-if="scope.row.batchNumber" type="info" size="small">{{
              scope.row.batchNumber
            }}</el-tag>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>

        <!-- 数量列 -->
        <el-table-column prop="quantity" :label="$t('inventory.quantity')" min-width="100" sortable>
          <template #default="scope">
            <span :class="getQuantityClass(scope.row)">{{ scope.row.quantity }}</span>
          </template>
        </el-table-column>

        <!-- 单位列 -->
        <el-table-column prop="unit" :label="$t('inventory.unit')" min-width="80" />

        <!-- 单价列 -->
        <el-table-column prop="unitPrice" :label="$t('inventory.unitPrice')" min-width="120">
          <template #default="scope">
            <span v-if="scope.row.unitPrice && scope.row.unitPrice > 0"
              >{{ scope.row.unitPrice }} {{ $t('inventory.yuanPerKg') }}</span
            >
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>

        <!-- 操作类型列 -->
        <el-table-column prop="type" :label="$t('inventory.type')" min-width="100">
          <template #default="scope">
            <el-tag :type="getTypeTagType(scope.row.type)" size="small">
              {{ getTypeText(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 生命周期状态列 -->
        <el-table-column prop="status" :label="$t('inventory.status')" min-width="100">
          <template #default="scope">
            <el-tag
              v-if="scope.row.type === 'consume'"
              :type="getStatusTagType(scope.row.status)"
              size="small"
            >
              {{ getStatusText(scope.row.status) }}
            </el-tag>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>

        <!-- 项目名称列 -->
        <el-table-column prop="projectName" :label="$t('inventory.relatedProject')" min-width="150" show-overflow-tooltip>
          <template #default="scope">
            <span v-if="scope.row.projectName">{{ scope.row.projectName }}</span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>

        <!-- 仓库位置列 -->
        <el-table-column prop="warehouseLocation" :label="$t('inventory.location')" min-width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.warehouseLocation" type="info" size="small">{{
              scope.row.warehouseLocation
            }}</el-tag>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>

        <!-- 有效期列 -->
        <el-table-column prop="expiryDate" :label="$t('inventory.expiryDate')" min-width="120">
          <template #default="scope">
            <el-tag
              v-if="scope.row.expiryDate"
              :type="getExpiryTagType(scope.row.expiryDate)"
              size="small"
            >
              {{ scope.row.expiryDate }}
            </el-tag>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>

        <!-- 创建时间列 -->
        <el-table-column prop="createTime" :label="$t('inventory.createTime')" min-width="160" sortable>
          <template #default="scope">
            {{ scope.row.createTime ? scope.row.createTime.replace('T', ' ') : '' }}
          </template>
        </el-table-column>

        <!-- 固定操作列 -->
        <el-table-column :label="$t('common.actions')" width="150" fixed="right" align="center">
          <template #default="scope">
            <div class="action-links">
              <el-button
                type="primary"
                plain
                size="small"
                @click="handleEdit(scope.row)"
                class="edit-link"
                >{{ $t('common.edit') }}</el-button
              >
              <el-button
                type="danger"
                plain
                size="small"
                @click="handleDelete(scope.row)"
                class="delete-link"
                >{{ $t('common.delete') }}</el-button
              >
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <el-empty
        v-if="tableData.length === 0 && !loading"
        :description="$t('inventory.noData')"
        class="empty-state"
      >
        <el-button type="primary" @click="handleOperation('purchase')">{{ $t('inventory.addNow') }}</el-button>
      </el-empty>
    </el-card>

    <!-- 底部分页栏 -->
    <div class="pagination-section">
      <div class="pagination-left">
        <span class="total-text"
          >{{ $t('inventory.total') }} <span class="total-number">{{ pagination.total }}</span> {{ $t('inventory.items') }}</span
        >
      </div>
      <el-pagination
        v-model:current-page="pagination.currentPage"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        class="inventory-pagination"
      />
    </div>

    <!-- 删除确认弹窗 -->
    <el-dialog v-model="deleteDialogVisible" :title="$t('inventory.deleteConfirm')" width="400px" class="delete-dialog">
      <div class="delete-content">
        <el-icon class="warning-icon"><Warning /></el-icon>
        <p class="delete-message">{{ $t('inventory.deleteMessage') }}</p>
        <p class="delete-tip">{{ $t('inventory.deleteTip') }}</p>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="deleteDialogVisible = false">{{ $t('common.cancel') }}</el-button>
          <el-button type="danger" :loading="deleteLoading" @click="confirmDelete">{{ $t('common.confirm') }}</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 导出日期筛选对话框 -->
    <el-dialog
      v-model="exportDialogVisible"
      :title="$t('inventory.exportByDate')"
      width="500px"
      :before-close="closeExportDialog"
      class="export-dialog"
    >
      <el-form :model="exportDateRange" class="export-form">
        <el-form-item :label="$t('inventory.startDate')">
          <el-date-picker
            v-model="exportDateRange.startDate"
            type="date"
            :placeholder="$t('inventory.startDatePlaceholder')"
            size="large"
            style="width: 100%"
            @change="onStartDateChange"
          />
        </el-form-item>
        <el-form-item :label="$t('inventory.timeRange')">
          <el-radio-group
            v-model="exportDateRange.rangeType"
            @change="onRangeTypeChange"
            class="range-group"
          >
            <el-radio label="custom">{{ $t('inventory.customEndDate') }}</el-radio>
            <el-radio label="7days">{{ $t('inventory.7days') }}</el-radio>
            <el-radio label="30days">{{ $t('inventory.30days') }}</el-radio>
            <el-radio label="90days">{{ $t('inventory.90days') }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item :label="$t('inventory.endDate')" v-if="exportDateRange.rangeType === 'custom'">
          <el-date-picker
            v-model="exportDateRange.endDate"
            type="date"
            :placeholder="$t('inventory.endDatePlaceholder')"
            size="large"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item :label="$t('inventory.endDate')" v-else>
          <el-input
            v-model="computedEndDate"
            readonly
            :placeholder="$t('inventory.autoComputedEndDate')"
            size="large"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button size="large" @click="closeExportDialog">{{ $t('common.cancel') }}</el-button>
          <el-button type="primary" size="large" @click="confirmExportByDate">{{ $t('common.confirm') }}</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useI18n } from 'vue-i18n';
import { ElMessage } from 'element-plus';
import {
  Plus,
  Download,
  ArrowDown,
  Search,
  Filter,
  Refresh,
  Delete,
  Warning,
  Upload,
  RefreshLeft,
} from '@element-plus/icons-vue';
import { getInventoryList, deleteInventory } from '@/api/inventory';
import { exportExcelWithHeaders } from '@/utils/exportExcel';

export default {
  name: 'InventoryManagement',
  components: {
    Plus,
    Download,
    ArrowDown,
    Search,
    Filter,
    Refresh,
    Delete,
    Warning,
    Upload,
    RefreshLeft,
  },
  setup() {
    const router = useRouter();
    const { t } = useI18n();

    // 加载状态
    const loading = ref(false);

    // 表格数据
    const tableData = ref([]);

    // 选中的行
    // 搜索表单
    const searchForm = reactive({
      materialName: '',
      projectName: '',
      type: '',
      startDate: '',
      endDate: '',
    });

    // 分页
    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0,
    });

    // 删除相关
    const deleteDialogVisible = ref(false);
    const deleteLoading = ref(false);
    const currentRow = ref(null);

    // 导出相关
    const exportDialogVisible = ref(false);
    const exportDateRange = ref({ startDate: '', endDate: '', rangeType: 'custom' });
    const computedEndDate = ref('');

    // 获取操作类型标签样式
    const getTypeTagType = (type) => {
      const typeMap = {
        purchase: 'success',
        return_in: 'success',
        consume: 'danger',
        return_out: 'warning',
        scrap: 'info',
      };
      return typeMap[type] || 'info';
    };

    // 获取操作类型文本
    const getTypeText = (type) => {
      const typeMap = {
        purchase: t('inventory.purchaseInbound'),
        return_in: t('inventory.returnInbound'),
        consume: t('inventory.consumeOutbound'),
        return_out: t('inventory.returnOutbound'),
        scrap: t('inventory.scrap'),
      };
      return typeMap[type] || type;
    };

    // 获取状态标签样式
    const getStatusTagType = (status) => {
      const statusMap = {
        completed: 'success',
        in_use: 'primary',
        partial_returned: 'warning',
        returned: 'info',
        scrapped: 'danger',
      };
      return statusMap[status] || 'info';
    };

    // 获取状态文本
    const getStatusText = (status) => {
      const statusMap = {
        completed: t('inventory.completed'),
        in_use: t('inventory.inUse'),
        partial_returned: t('inventory.partialReturned'),
        returned: t('inventory.returned'),
        scrapped: t('inventory.scrapped'),
      };
      return statusMap[status] || status;
    };

    // 获取过期标签类型
    const getExpiryTagType = (expiryDate) => {
      const today = new Date();
      const expiry = new Date(expiryDate);
      const sevenDaysLater = new Date(today.getTime() + 7 * 24 * 60 * 60 * 1000);
      if (expiry < today) return 'danger';
      if (expiry <= sevenDaysLater) return 'warning';
      return 'success';
    };

    // 获取库存列表
    const fetchInventoryList = async () => {
      loading.value = true;
      try {
        const params = {
          page: pagination.currentPage,
          limit: pagination.pageSize,
          materialName: searchForm.materialName || undefined,
          projectName: searchForm.projectName || undefined,
          type: searchForm.type || undefined,
          startDate: searchForm.startDate || undefined,
          endDate: searchForm.endDate || undefined,
        };

        const response = await getInventoryList(params);
        if (response.code === 200) {
          tableData.value = response.data.map((item) => ({ ...item, selected: false }));
          pagination.total = response.count;
        } else {
          ElMessage.error(response.msg || t('inventory.fetchListFailed'));
        }
      } catch {
        ElMessage.error(t('inventory.fetchListFailed'));
      } finally {
        loading.value = false;
      }
    };

    // 搜索
    const handleSearch = () => {
      pagination.currentPage = 1;
      fetchInventoryList();
    };

    // 重置
    const handleReset = () => {
      searchForm.materialName = '';
      searchForm.projectName = '';
      searchForm.type = '';
      searchForm.startDate = '';
      searchForm.endDate = '';
      pagination.currentPage = 1;
      fetchInventoryList();
    };

    // 处理库存操作
    const handleOperation = (command) => {
      router.push({
        path: '/inventory/add',
        query: { type: command },
      });
    };

    // 编辑库存
    const handleEdit = (row) => {
      router.push(`/inventory/edit/${row.id}`);
    };

    // 删除库存
    const handleDelete = (row) => {
      currentRow.value = row;
      deleteDialogVisible.value = true;
    };

    // 确认删除
    const confirmDelete = async () => {
      if (!currentRow.value) return;

      deleteLoading.value = true;
      try {
        const response = await deleteInventory(currentRow.value.id);
        if (response.code === 200) {
          ElMessage.success(t('inventory.deleteSuccess'));
          deleteDialogVisible.value = false;
          fetchInventoryList();
        } else {
          ElMessage.error(response.msg || t('inventory.deleteFailed'));
        }
      } catch {
        ElMessage.error(t('inventory.deleteFailed'));
      } finally {
        deleteLoading.value = false;
        currentRow.value = null;
      }
    };

    // 分页
    const handleSizeChange = (val) => {
      pagination.pageSize = val;
      fetchInventoryList();
    };

    const handleCurrentChange = (val) => {
      pagination.currentPage = val;
      fetchInventoryList();
    };

    // 获取数量样式类
    const getQuantityClass = (row) => {
      if (row.type === 'consume' || row.type === 'scrap') return 'quantity-negative';
      return 'quantity-normal';
    };

    // 导出
    const handleExport = () => {
      if (tableData.value.length === 0) {
        ElMessage.warning(t('inventory.noDataToExport'));
        return;
      }

      const headers = {
        id: t('inventory.id'),
        materialName: t('inventory.materialName'),
        batchNumber: t('inventory.batchNumber'),
        quantity: t('inventory.quantity'),
        unit: t('inventory.unit'),
        unitPrice: t('inventory.unitPrice'),
        type: t('inventory.type'),
        status: t('inventory.status'),
        projectName: t('inventory.relatedProject'),
        warehouseLocation: t('inventory.location'),
        expiryDate: t('inventory.expiryDate'),
        createTime: t('inventory.createTime'),
      };

      const exportData = tableData.value.map((item) => ({
        ...item,
        type: getTypeText(item.type),
        status: getStatusText(item.status),
        createTime: item.createTime ? item.createTime.replace('T', ' ') : '',
      }));

      exportExcelWithHeaders(exportData, t('inventory.inventoryList'), headers, 'Sheet1');
      ElMessage.success(t('inventory.exportSuccess'));
    };

    // 显示导出对话框
    const showExportDialog = () => {
      exportDialogVisible.value = true;
    };

    // 关闭导出对话框
    const closeExportDialog = () => {
      exportDialogVisible.value = false;
      exportDateRange.value = { startDate: '', endDate: '', rangeType: 'custom' };
    };

    // 日期变化
    const onStartDateChange = () => {
      if (exportDateRange.value.rangeType !== 'custom' && exportDateRange.value.startDate) {
        computeEndDate();
      }
    };

    const onRangeTypeChange = () => {
      if (exportDateRange.value.rangeType !== 'custom' && exportDateRange.value.startDate) {
        computeEndDate();
      } else {
        computedEndDate.value = '';
      }
    };

    const computeEndDate = () => {
      if (!exportDateRange.value.startDate || exportDateRange.value.rangeType === 'custom') {
        computedEndDate.value = '';
        return;
      }

      const startDate = new Date(exportDateRange.value.startDate);
      let daysToAdd = 0;

      switch (exportDateRange.value.rangeType) {
        case '7days':
          daysToAdd = 7;
          break;
        case '30days':
          daysToAdd = 30;
          break;
        case '90days':
          daysToAdd = 90;
          break;
      }

      const endDate = new Date(startDate);
      endDate.setDate(startDate.getDate() + daysToAdd);

      const year = endDate.getFullYear();
      const month = String(endDate.getMonth() + 1).padStart(2, '0');
      const day = String(endDate.getDate()).padStart(2, '0');
      computedEndDate.value = `${year}-${month}-${day}`;
    };

    // 确认按日期导出
    const confirmExportByDate = () => {
      let exportParams = { ...exportDateRange.value };

      if (exportDateRange.value.rangeType !== 'custom') {
        if (!exportDateRange.value.startDate) {
          ElMessage.warning(t('inventory.selectStartDate'));
          return;
        }
        exportParams.endDate = computedEndDate.value;
      } else {
        if (!exportDateRange.value.startDate || !exportDateRange.value.endDate) {
          ElMessage.warning(t('inventory.selectStartAndEndDate'));
          return;
        }
      }

      handleExport();
      exportDialogVisible.value = false;
    };

    onMounted(() => {
      fetchInventoryList();
    });

    return {
      loading,
      tableData,
      searchForm,
      pagination,
      deleteDialogVisible,
      deleteLoading,
      exportDialogVisible,
      exportDateRange,
      computedEndDate,
      fetchInventoryList,
      handleSearch,
      handleReset,
      handleOperation,
      handleEdit,
      handleDelete,
      confirmDelete,
      handleSizeChange,
      handleCurrentChange,
      getQuantityClass,
      handleExport,
      showExportDialog,
      closeExportDialog,
      onStartDateChange,
      onRangeTypeChange,
      confirmExportByDate,
      getTypeTagType,
      getTypeText,
      getStatusTagType,
      getStatusText,
      getExpiryTagType,
      t,
    };
  },
};
</script>

<style scoped>
.inventory-management {
  padding: 20px;
  background-color: #fffbeb;
  min-height: 100vh;
}

.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 0 4px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.add-btn,
.export-btn {
  display: flex;
  align-items: center;
  gap: 6px;
}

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
  min-width: 180px;
  max-width: 220px;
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

.batch-delete-btn {
  display: flex;
  align-items: center;
  gap: 4px;
}

.selected-count {
  font-weight: 600;
}

.data-card {
  border-radius: 8px;
  margin-bottom: 16px;
  min-height: 400px;
}

.inventory-table {
  width: 100%;
}

.quantity-normal {
  color: #67c23a;
  font-weight: 500;
}

.quantity-negative {
  color: #f56c6c;
  font-weight: 500;
}

.text-muted {
  color: #909399;
}

.action-links {
  display: flex;
  justify-content: center;
  gap: 8px;
}

.edit-link,
.delete-link {
  font-weight: 500;
}

.empty-state {
  padding: 60px 0;
}

.pagination-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 4px;
  background-color: #fff;
  border-radius: 8px;
}

.pagination-left {
  font-size: 14px;
  color: #606266;
  margin-left: 1rem;
}

.total-number {
  color: #409eff;
  font-weight: 600;
}

.delete-dialog .el-dialog__header {
  border-bottom: none;
}

.delete-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
}

.warning-icon {
  font-size: 48px;
  color: #e6a23c;
  margin-bottom: 16px;
}

.delete-message {
  font-size: 16px;
  color: #303133;
  margin: 0 0 8px 0;
}

.delete-tip {
  font-size: 13px;
  color: #909399;
  margin: 0;
}

.export-dialog .el-dialog__header {
  border-bottom: 1px solid #ebeef5;
  padding: 20px;
  margin-right: 0;
}

.export-form {
  padding: 20px 10px 0;
}

.range-group {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 12px 20px;
  border-top: 1px solid #ebeef5;
}

@media (max-width: 1200px) {
  .filter-container {
    flex-wrap: wrap;
  }
  .search-box {
    width: 100%;
  }
}

@media (max-width: 768px) {
  .inventory-management {
    padding: 12px;
  }
  .header-section {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }
  .header-left {
    justify-content: space-between;
  }
  .header-actions {
    justify-content: flex-end;
  }
  .toolbar-section {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }
  .pagination-section {
    flex-direction: column;
    gap: 12px;
  }
}
</style>
