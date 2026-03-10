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
        <el-button
          type="danger"
          size="default"
          :disabled="selectedRows.length === 0"
          @click="handleBatchDelete"
          class="batch-delete-btn"
        >
          <el-icon><Delete /></el-icon>
          <span>批量删除</span>
          <span v-if="selectedRows.length > 0" class="selected-count"
            >({{ selectedRows.length }})</span
          >
        </el-button>
        <el-button
          type="primary"
          size="default"
          plain
          :disabled="selectedRows.length === 0"
          @click="handleBatchInbound"
          class="batch-btn"
        >
          <el-icon><CircleCheck /></el-icon>
          <span>批量入库</span>
        </el-button>
      </div>
      <div class="toolbar-right">
        <el-radio-group v-model="viewMode" size="default">
          <el-radio-button label="table">
            <el-icon><Grid /></el-icon>
          </el-radio-button>
          <el-radio-button label="card">
            <el-icon><Menu /></el-icon>
          </el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <!-- 核心数据展示区：表格视图 -->
    <el-card v-if="viewMode === 'table'" class="data-card" shadow="never" v-loading="loading">
      <el-table
        :data="tableData"
        style="width: 100%"
        stripe
        border
        @selection-change="handleSelectionChange"
        class="material-table"
        empty-text="暂无数据"
      >
        <!-- 多选框列（第一列，带全选功能） -->
        <el-table-column
          type="selection"
          width="55"
          align="center"
          fixed="left"
          reserve-selection
        />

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

    <!-- 卡片视图 -->
    <el-card v-else class="data-card card-view" shadow="never" v-loading="loading">
      <div v-if="tableData.length > 0" class="card-grid">
        <div
          v-for="item in tableData"
          :key="item.id"
          class="material-card-item"
          @click="toggleSelection(item)"
        >
          <div class="card-header">
            <el-checkbox v-model="item.selected" @click.stop />
            <span class="card-no">ID: {{ item.id }}</span>
          </div>
          <div class="card-body">
            <h3 class="card-name">{{ item.name }}</h3>
            <div class="card-tags">
              <el-tag :type="getTypeTagType(item.type)" size="small">{{ item.type }}</el-tag>
              <el-tag v-if="item.brand" type="info" size="small">{{ item.brand }}</el-tag>
            </div>
            <div class="card-info">
              <span class="info-label">颜色：</span>
              <span class="info-value">{{ item.color || '-' }}</span>
            </div>
            <div class="card-info">
              <span class="info-label">重量：</span>
              <span class="info-value">{{ item.weight ? item.weight + 'kg' : '-' }}</span>
            </div>
            <div class="card-price" v-if="item.unitPrice">
              <span class="price-label">单价：</span>
              <span class="price-value">¥{{ item.unitPrice }}</span>
            </div>
          </div>
          <div class="card-footer">
            <el-button type="primary" link size="small" @click.stop="handleEdit(item)"
              >编辑</el-button
            >
            <el-button type="danger" link size="small" @click.stop="handleDelete(item)"
              >删除</el-button
            >
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无数据" class="empty-state">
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
          <el-select v-model="formData.type" placeholder="请选择材料类别" style="width: 100%">
            <el-option
              v-for="item in materialTypeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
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
import { ref, reactive, onMounted, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Plus,
  Download,
  ArrowDown,
  Search,
  Filter,
  Refresh,
  Delete,
  CircleCheck,
  Grid,
  Menu,
  Warning,
} from '@element-plus/icons-vue';
import {
  getMaterialList,
  deleteMaterial,
  getMaterialTypes,
  addMaterial,
  updateMaterial,
} from '@/api/material';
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
    Grid,
    Menu,
    Warning,
  },
  setup() {
    // 加载状态
    const loading = ref(false);

    // 表格数据
    const tableData = ref([]);

    // 选中的行
    const selectedRows = ref([]);

    // 视图模式：table 或 card
    const viewMode = ref('table');

    // 材料类型选项
    const materialTypeOptions = ref([]);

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
      } catch (error) {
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
      } catch (error) {
        ElMessage.error('获取材料类型失败');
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

    // 多选变化
    const handleSelectionChange = (selection) => {
      selectedRows.value = selection;
    };

    // 卡片视图切换选择
    const toggleSelection = (item) => {
      item.selected = !item.selected;
      if (item.selected) {
        selectedRows.value.push(item);
      } else {
        selectedRows.value = selectedRows.value.filter((row) => row.id !== item.id);
      }
    };

    // 新增材料
    const handleAdd = () => {
      dialogTitle.value = '新增材料';
      resetForm();
      dialogVisible.value = true;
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
            } else {
              ElMessage.error(response.msg || '操作失败');
            }
          } catch (error) {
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
      } catch (error) {
        ElMessage.error('删除失败');
      } finally {
        deleteLoading.value = false;
        currentRow.value = null;
      }
    };

    // 批量删除
    const handleBatchDelete = () => {
      if (selectedRows.value.length === 0) return;

      ElMessageBox.confirm(
        `确定要删除选中的 ${selectedRows.value.length} 个材料吗？`,
        '批量删除确认',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
        },
      )
        .then(async () => {
          try {
            const ids = selectedRows.value.map((row) => row.id);
            // 这里应该调用批量删除API
            for (const id of ids) {
              await deleteMaterial(id);
            }
            ElMessage.success('批量删除成功');
            selectedRows.value = [];
            fetchMaterialList();
          } catch (error) {
            ElMessage.error('批量删除失败');
          }
        })
        .catch(() => {});
    };

    // 批量入库
    const handleBatchInbound = () => {
      ElMessage.info('批量入库功能开发中');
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
      fetchMaterialList();
    });

    return {
      loading,
      tableData,
      selectedRows,
      viewMode,
      materialTypeOptions,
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
      fetchMaterialList,
      handleSearch,
      handleReset,
      handleSelectionChange,
      toggleSelection,
      handleAdd,
      handleEdit,
      handleSubmit,
      handleDelete,
      confirmDelete,
      handleBatchDelete,
      handleBatchInbound,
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

/* 卡片视图 */
.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
  padding: 8px;
}

.material-card-item {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  background-color: #fff;
}

.material-card-item:hover {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  border-color: #409eff;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.card-no {
  font-size: 12px;
  color: #909399;
}

.card-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 12px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.card-stock {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.stock-label {
  font-size: 13px;
  color: #606266;
  flex-shrink: 0;
}

.card-progress {
  flex: 1;
}

.stock-value {
  font-size: 13px;
  font-weight: 500;
  min-width: 30px;
  text-align: right;
}

.card-price {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.price-label {
  font-size: 13px;
  color: #606266;
}

.price-value {
  font-size: 14px;
  font-weight: 600;
  color: #f56c6c;
}

.card-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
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

  .card-grid {
    grid-template-columns: 1fr;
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
