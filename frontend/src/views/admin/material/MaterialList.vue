<template>
  <div class="material-management">
    <!-- 顶部区域：页面标题与全局操作 -->
    <div class="header-section">
      <h1 class="page-title">材料管理</h1>
      <div class="header-actions">
        <el-button type="primary" size="default" @click="handleAdd" class="add-btn">
          <el-icon><Plus /></el-icon>
          <span>新增材料</span>
        </el-button>
        <el-dropdown class="export-dropdown">
          <el-button type="primary" size="default" plain class="export-btn">
            <el-icon><Download /></el-icon>
            <span>导出</span>
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="handleExport()">全部导出</el-dropdown-item>
              <el-dropdown-item @click="showExportDialog()">按日期导出</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <!-- 搜索与筛选区域 -->
    <el-card class="filter-card" shadow="never">
      <div class="filter-container">
        <!-- 搜索框 -->
        <div class="search-box">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索材料名称或编号"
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

        <!-- 材料类别筛选 -->
        <el-select
          v-model="searchForm.type"
          placeholder="材料类别"
          size="default"
          clearable
          class="filter-select"
        >
          <el-option
            v-for="item in materialTypeOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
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
          <el-button size="default" @click="handleReset" class="reset-btn">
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
          >共 <span class="total-number">{{ pagination.total }}</span> 条记录</span
        >
      </div>
    </div>

    <!-- 核心数据展示区：表格 -->
    <el-card class="data-card" shadow="never" v-loading="loading">
      <el-table
        :data="tableData"
        style="width: 100%"
        stripe
        border
        class="material-table"
        empty-text="暂无数据"
      >
        <!-- ID列 -->
        <el-table-column prop="id" label="ID" width="80" sortable />

        <!-- 材料名称列 -->
        <el-table-column prop="name" label="材料名称" min-width="150" show-overflow-tooltip />

        <!-- 类别列 -->
        <el-table-column prop="type" label="类别" min-width="120">
          <template #default="scope">
            <el-tag :type="getTypeTagType(scope.row.type)" size="small">
              {{ scope.row.type }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 品牌列 -->
        <el-table-column prop="brand" label="品牌" min-width="100" show-overflow-tooltip />

        <!-- 颜色列 -->
        <el-table-column prop="color" label="颜色" min-width="80" />

        <!-- 重量列 -->
        <el-table-column prop="weight" label="重量(kg)" min-width="100" sortable>
          <template #default="scope">
            {{ scope.row.weight || '-' }}
          </template>
        </el-table-column>

        <!-- 单价列 -->
        <el-table-column prop="unitPrice" label="单价(元)" min-width="100" sortable>
          <template #default="scope">
            {{ scope.row.unitPrice ? '¥' + scope.row.unitPrice : '-' }}
          </template>
        </el-table-column>

        <!-- 创建时间列 -->
        <el-table-column prop="createTime" label="创建时间" min-width="160" sortable>
          <template #default="scope">
            {{ scope.row.createTime ? scope.row.createTime.replace('T', ' ') : '' }}
          </template>
        </el-table-column>

        <!-- 固定操作列 -->
        <el-table-column label="操作" width="150" fixed="right" align="center">
          <template #default="scope">
            <div class="action-links">
              <el-button
                type="primary"
                plain
                size="small"
                @click="handleEdit(scope.row)"
                class="edit-link"
              >
                编辑
              </el-button>
              <el-button
                type="danger"
                plain
                size="small"
                @click="handleDelete(scope.row)"
                class="delete-link"
              >
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <el-empty
        v-if="tableData.length === 0 && !loading"
        description="暂无数据"
        class="empty-state"
      >
        <el-button type="primary" @click="handleAdd">立即新增</el-button>
      </el-empty>
    </el-card>

    <!-- 底部分页栏 -->
    <div class="pagination-section">
      <div class="pagination-left">
        <span class="total-text"
          >共 <span class="total-number">{{ pagination.total }}</span> 条</span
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
        class="material-pagination"
      />
    </div>

    <!-- 新增/编辑材料弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :close-on-click-modal="false"
      class="material-dialog"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
        class="material-form"
      >
        <el-form-item label="材料名称" prop="name">
          <el-input
            v-model="formData.name"
            placeholder="请输入材料名称"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="材料类别" prop="type">
          <div class="type-input-wrapper">
            <el-select
              v-if="!isCustomType"
              v-model="formData.type"
              placeholder="请选择材料类别"
              style="flex: 1"
              filterable
              clearable
              @clear="handleTypeClear"
            >
              <el-option
                v-for="item in materialTypeOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
            <el-input
              v-else
              v-model="formData.type"
              placeholder="请输入自定义材料类别"
              style="flex: 1"
              clearable
              @clear="handleTypeClear"
            />
            <el-button
              type="primary"
              link
              @click="toggleTypeInput"
              class="toggle-type-btn"
            >
              {{ isCustomType ? '选择已有' : '自定义' }}
            </el-button>
          </div>
        </el-form-item>
        <el-form-item label="品牌" prop="brand">
          <el-input
            v-model="formData.brand"
            placeholder="请输入品牌"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="颜色" prop="color">
          <el-input
            v-model="formData.color"
            placeholder="请输入颜色"
            maxlength="30"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="重量(kg)" prop="weight">
          <el-input-number v-model="formData.weight" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="熔点(°C)" prop="meltingPoint">
          <el-input-number
            v-model="formData.meltingPoint"
            :min="0"
            :precision="2"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="直径(mm)" prop="diameter">
          <el-input-number
            v-model="formData.diameter"
            :min="0"
            :precision="2"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="单价" prop="unitPrice">
          <el-input-number
            v-model="formData.unitPrice"
            :min="0"
            :precision="2"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="供应商" prop="supplierId">
          <el-select
            v-model="formData.supplierId"
            placeholder="请选择供应商"
            style="width: 100%"
            filterable
          >
            <el-option
              v-for="item in supplierOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入描述"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button @click="resetForm">重置</el-button>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确认</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 删除确认弹窗 -->
    <el-dialog v-model="deleteDialogVisible" title="确认删除" width="400px" class="delete-dialog">
      <div class="delete-content">
        <el-icon class="warning-icon"><Warning /></el-icon>
        <p class="delete-message">确定要删除该材料吗？</p>
        <p class="delete-tip">此操作不可恢复</p>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="deleteDialogVisible = false">取消</el-button>
          <el-button type="danger" :loading="deleteLoading" @click="confirmDelete">确定</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 导出日期筛选对话框 -->
    <el-dialog
      v-model="exportDialogVisible"
      title="按日期导出"
      width="500px"
      :before-close="closeExportDialog"
      class="export-dialog"
    >
      <el-form :model="exportDateRange" class="export-form">
        <el-form-item label="起始日期">
          <el-date-picker
            v-model="exportDateRange.startDate"
            type="date"
            placeholder="选择起始日期"
            size="large"
            style="width: 100%"
            @change="onStartDateChange"
          />
        </el-form-item>
        <el-form-item label="时间范围">
          <el-radio-group
            v-model="exportDateRange.rangeType"
            @change="onRangeTypeChange"
            class="range-group"
          >
            <el-radio label="custom">自定义结束日期</el-radio>
            <el-radio label="7days">7天</el-radio>
            <el-radio label="30days">30天</el-radio>
            <el-radio label="90days">90天</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="结束日期" v-if="exportDateRange.rangeType === 'custom'">
          <el-date-picker
            v-model="exportDateRange.endDate"
            type="date"
            placeholder="选择结束日期"
            size="large"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束日期" v-else>
          <el-input
            v-model="computedEndDate"
            readonly
            placeholder="自动计算的结束日期"
            size="large"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button size="large" @click="closeExportDialog">取消</el-button>
          <el-button type="primary" size="large" @click="confirmExportByDate">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import {
  Plus,
  Download,
  ArrowDown,
  Search,
  Filter,
  Refresh,
  Delete,
  CircleCheck,
  Warning,
} from '@element-plus/icons-vue';
import {
  getMaterialList,
  deleteMaterial,
  getMaterialTypes,
  addMaterial,
  updateMaterial,
} from '@/api/material';
import { getSupplierList } from '@/api/supplier';
import { exportExcelWithHeaders } from '@/utils/exportExcel';

export default {
  name: 'MaterialManagement',
  components: {
    Plus,
    Download,
    ArrowDown,
    Search,
    Filter,
    Refresh,
    Delete,
    CircleCheck,
    Warning,
  },
  setup() {
    // 加载状态
    const loading = ref(false);

    // 表格数据
    const tableData = ref([]);

    // 材料类型选项
    const materialTypeOptions = ref([]);

    // 供应商选项
    const supplierOptions = ref([]);

    // 存放位置选项
    const locationOptions = ref([
      {
        value: 'warehouse1',
        label: '一号仓库',
        children: [
          { value: 'A1', label: 'A1货架' },
          { value: 'A2', label: 'A2货架' },
          { value: 'B1', label: 'B1货架' },
        ],
      },
      {
        value: 'warehouse2',
        label: '二号仓库',
        children: [
          { value: 'C1', label: 'C1货架' },
          { value: 'C2', label: 'C2货架' },
        ],
      },
    ]);

    // 搜索表单
    const searchForm = reactive({
      keyword: '',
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

    // 弹窗相关
    const dialogVisible = ref(false);
    const dialogTitle = ref('新增材料');
    const formRef = ref(null);
    const formData = reactive({
      id: null,
      name: '',
      type: '',
      brand: '',
      color: '',
      weight: 0,
      meltingPoint: 0,
      diameter: 0,
      unitPrice: 0,
      description: '',
    });
    const submitLoading = ref(false);
    const isCustomType = ref(false);

    // 表单校验规则
    const formRules = {
      name: [{ required: true, message: '请输入材料名称', trigger: 'blur' }],
      type: [{ required: true, message: '请选择材料类别', trigger: 'change' }],
    };

    // 删除相关
    const deleteDialogVisible = ref(false);
    const deleteLoading = ref(false);
    const currentRow = ref(null);

    // 导出相关
    const exportDialogVisible = ref(false);
    const exportDateRange = ref({
      startDate: '',
      endDate: '',
      rangeType: 'custom',
    });
    const computedEndDate = ref('');

    // 获取材料列表
    const fetchMaterialList = async () => {
      loading.value = true;
      try {
        const params = {
          page: pagination.currentPage,
          limit: pagination.pageSize,
          keyword: searchForm.keyword || undefined,
          type: searchForm.type || undefined,
          startDate: searchForm.startDate || undefined,
          endDate: searchForm.endDate || undefined,
        };

        const response = await getMaterialList(params);
        if (response.code === 200) {
          tableData.value = response.data.map((item) => ({ ...item, selected: false }));
          pagination.total = response.count;
        } else {
          ElMessage.error(response.msg || '获取材料列表失败');
        }
      } catch {
        ElMessage.error('获取材料列表失败');
      } finally {
        loading.value = false;
      }
    };

    // 获取材料类型
    const fetchMaterialTypes = async () => {
      try {
        const response = await getMaterialTypes();
        if (response.code === 200) {
          materialTypeOptions.value = response.data.map((type) => ({
            value: type,
            label: type,
          }));
        }
      } catch {
        ElMessage.error('获取材料类型失败');
      }
    };

    // 获取供应商列表
    const fetchSuppliers = async () => {
      try {
        const response = await getSupplierList({ page: 1, limit: 1000 });
        if (response.code === 200) {
          supplierOptions.value = response.data || [];
        }
      } catch {
        console.error('获取供应商列表失败');
      }
    };

    // 搜索
    const handleSearch = () => {
      pagination.currentPage = 1;
      fetchMaterialList();
    };

    // 重置
    const handleReset = () => {
      searchForm.keyword = '';
      searchForm.type = '';
      searchForm.startDate = '';
      searchForm.endDate = '';
      pagination.currentPage = 1;
      fetchMaterialList();
    };

    // 新增材料
    const handleAdd = () => {
      dialogTitle.value = '新增材料';
      resetForm();
      dialogVisible.value = true;
    };

    // 切换材料类型输入模式
    const toggleTypeInput = () => {
      isCustomType.value = !isCustomType.value;
      formData.type = '';
    };

    // 清空材料类型
    const handleTypeClear = () => {
      formData.type = '';
    };

    // 编辑材料
    const handleEdit = (row) => {
      dialogTitle.value = '编辑材料';
      resetForm();
      Object.assign(formData, row);
      dialogVisible.value = true;
    };

    // 重置表单
    const resetForm = () => {
      formData.id = null;
      formData.name = '';
      formData.type = '';
      formData.brand = '';
      formData.color = '';
      formData.weight = 0;
      formData.meltingPoint = 0;
      formData.diameter = 0;
      formData.unitPrice = 0;
      formData.description = '';
      isCustomType.value = false;
    };

    // 提交表单
    const handleSubmit = async () => {
      if (!formRef.value) return;

      await formRef.value.validate(async (valid) => {
        if (valid) {
          submitLoading.value = true;
          try {
            const api = formData.id ? updateMaterial : addMaterial;
            const response = await api(formData);
            if (response.code === 200) {
              ElMessage.success(formData.id ? '编辑成功' : '新增成功');
              dialogVisible.value = false;
              fetchMaterialList();
              // 重新获取材料类型列表，确保新类型显示在下拉框中
              fetchMaterialTypes();
            } else {
              ElMessage.error(response.msg || '操作失败');
            }
          } catch {
            ElMessage.error('操作失败');
          } finally {
            submitLoading.value = false;
          }
        }
      });
    };

    // 删除材料
    const handleDelete = (row) => {
      currentRow.value = row;
      deleteDialogVisible.value = true;
    };

    // 确认删除
    const confirmDelete = async () => {
      if (!currentRow.value) return;

      deleteLoading.value = true;
      try {
        const response = await deleteMaterial(currentRow.value.id);
        if (response.code === 200) {
          ElMessage.success('删除成功');
          deleteDialogVisible.value = false;
          fetchMaterialList();
        } else {
          ElMessage.error(response.msg || '删除失败');
        }
      } catch {
        ElMessage.error('删除失败');
      } finally {
        deleteLoading.value = false;
        currentRow.value = null;
      }
    };

    // 分页
    const handleSizeChange = (val) => {
      pagination.pageSize = val;
      fetchMaterialList();
    };

    const handleCurrentChange = (val) => {
      pagination.currentPage = val;
      fetchMaterialList();
    };

    // 获取类型标签样式
    const getTypeTagType = (type) => {
      const typeMap = {
        金属材料: 'success',
        塑料: 'warning',
        电子元件: 'primary',
        工具: 'info',
      };
      return typeMap[type] || 'info';
    };

    // 获取库存百分比
    const getStockPercentage = (row) => {
      const quantity = row.stockQuantity || 0;
      const maxStock = 1000; // 假设最大库存为1000
      return Math.min((quantity / maxStock) * 100, 100);
    };

    // 获取库存颜色
    const getStockColor = (row) => {
      const quantity = row.stockQuantity || 0;
      if (quantity === 0) return '#f56c6c'; // 红色 - 缺货
      if (quantity < 50) return '#e6a23c'; // 黄色 - 不足
      return '#67c23a'; // 绿色 - 充足
    };

    // 获取库存样式类
    const getStockClass = (row) => {
      const quantity = row.stockQuantity || 0;
      if (quantity === 0) return 'stock-out';
      if (quantity < 50) return 'stock-low';
      return 'stock-sufficient';
    };

    // 导出
    const handleExport = () => {
      if (tableData.value.length === 0) {
        ElMessage.warning('暂无数据可导出');
        return;
      }

      const headers = {
        id: 'ID',
        name: '材料名称',
        type: '类别',
        brand: '品牌',
        color: '颜色',
        weight: '重量(kg)',
        meltingPoint: '熔点(°C)',
        diameter: '直径(mm)',
        unitPrice: '单价',
        createTime: '创建时间',
      };

      const exportData = tableData.value.map((item) => ({
        ...item,
        createTime: item.createTime ? item.createTime.replace('T', ' ') : '',
      }));

      exportExcelWithHeaders(exportData, '材料列表', headers, 'Sheet1');
      ElMessage.success('导出成功');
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
          ElMessage.warning('请选择起始日期');
          return;
        }
        exportParams.endDate = computedEndDate.value;
      } else {
        if (!exportDateRange.value.startDate || !exportDateRange.value.endDate) {
          ElMessage.warning('请选择起始日期和结束日期');
          return;
        }
      }

      handleExport();
      exportDialogVisible.value = false;
    };

    onMounted(() => {
      fetchMaterialTypes();
      fetchSuppliers();
      fetchMaterialList();
    });

    return {
      loading,
      tableData,
      materialTypeOptions,
      supplierOptions,
      locationOptions,
      searchForm,
      pagination,
      dialogVisible,
      dialogTitle,
      formRef,
      formData,
      formRules,
      submitLoading,
      deleteDialogVisible,
      deleteLoading,
      exportDialogVisible,
      exportDateRange,
      computedEndDate,
      isCustomType,
      fetchMaterialList,
      handleSearch,
      handleReset,
      handleAdd,
      handleEdit,
      handleSubmit,
      handleDelete,
      confirmDelete,
      handleSizeChange,
      handleCurrentChange,
      getTypeTagType,
      getStockPercentage,
      getStockColor,
      getStockClass,
      handleExport,
      showExportDialog,
      closeExportDialog,
      onStartDateChange,
      onRangeTypeChange,
      confirmExportByDate,
      toggleTypeInput,
      handleTypeClear,
    };
  },
};
</script>

<style scoped>
.material-management {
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

.header-actions {
  display: flex;
  gap: 12px;
}

.add-btn {
  display: flex;
  align-items: center;
  gap: 6px;
}

.export-btn {
  display: flex;
  align-items: center;
  gap: 6px;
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

.batch-delete-btn {
  display: flex;
  align-items: center;
  gap: 4px;
}

.selected-count {
  font-weight: 600;
}

.batch-btn {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 数据卡片 */
.data-card {
  border-radius: 8px;
  margin-bottom: 16px;
  min-height: 400px;
}

/* 表格样式 */
.material-table {
  width: 100%;
}

.material-no {
  color: #409eff;
  font-weight: 500;
  cursor: pointer;
}

.material-no:hover {
  text-decoration: underline;
}

.stock-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.stock-progress {
  width: 60px;
  flex-shrink: 0;
}

.stock-number {
  font-weight: 500;
  min-width: 40px;
  text-align: right;
}

.stock-sufficient {
  color: #67c23a;
}

.stock-low {
  color: #e6a23c;
}

.stock-out {
  color: #f56c6c;
}

.action-links {
  display: flex;
  justify-content: center;
  gap: 8px;
}

.edit-link {
  font-weight: 500;
}

.delete-link {
  font-weight: 500;
}

/* 空状态 */
.empty-state {
  padding: 60px 0;
}

/* 分页栏 */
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

/* 弹窗样式 */
.material-dialog .el-dialog__header {
  border-bottom: 1px solid #ebeef5;
  padding: 20px;
  margin-right: 0;
}

.material-dialog .el-dialog__title {
  font-weight: 600;
  font-size: 18px;
}

.material-form {
  padding: 20px 10px 0;
}

/* 材料类型输入包装器 */
.type-input-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
}

.toggle-type-btn {
  white-space: nowrap;
  flex-shrink: 0;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 12px 20px;
  border-top: 1px solid #ebeef5;
}

/* 删除确认弹窗 */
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

/* 导出对话框 */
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

/* 响应式设计 */
@media (max-width: 1200px) {
  .filter-container {
    flex-direction: column;
    align-items: stretch;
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
  .material-management {
    padding: 12px;
  }

  .header-section {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }

  .header-actions {
    justify-content: flex-end;
  }

  .toolbar-section {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }

  .toolbar-left {
    flex-wrap: wrap;
  }

  .pagination-section {
    flex-direction: column;
    gap: 12px;
  }

  /* 表格在小屏幕下的优化 */
  .data-card .el-table {
    font-size: 12px;
  }

  .data-card .el-table .cell {
    padding: 4px 8px;
    line-height: 1.4;
  }

  .data-card .el-button--small {
    padding: 4px 8px;
    font-size: 11px;
  }
}

/* 表格单元格文本溢出处理 */
.data-card .el-table .cell {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 操作列按钮间距优化 */
.action-links {
  display: flex;
  gap: 4px;
  justify-content: center;
  flex-wrap: nowrap;
}

.action-links .el-button {
  padding: 4px 8px;
}
</style>
