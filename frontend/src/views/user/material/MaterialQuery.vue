<template>
  <div class="material-query">
    <!-- 顶部区域：页面标题 -->
    <div class="header-section">
      <h1 class="page-title">{{ $t('userQuery.materialTitle') }}</h1>
    </div>

    <!-- 搜索与筛选区域 -->
    <el-card class="filter-card" shadow="never">
      <div class="filter-container">
        <!-- 搜索框 -->
        <div class="search-box">
          <el-input
            v-model="searchForm.keyword"
            :placeholder="$t('userQuery.materialName') + ' / ' + $t('userQuery.category') + ' / ' + $t('userQuery.color')"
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

        <!-- 材料类型筛选 -->
        <el-select
          v-model="searchForm.type"
          :placeholder="$t('userQuery.category')"
          size="default"
          clearable
          class="filter-select"
        >
          <el-option label="PLA" value="PLA" />
          <el-option label="ABS" value="ABS" />
          <el-option label="PETG" value="PETG" />
          <el-option label="TPU" value="TPU" />
        </el-select>

        <!-- 颜色筛选 -->
        <el-input
          v-model="searchForm.color"
          :placeholder="$t('userQuery.color')"
          size="default"
          clearable
          class="filter-input"
        />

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
        class="material-table"
        :empty-text="$t('common.noData')"
      >
        <!-- ID列 -->
        <el-table-column prop="id" label="ID" width="80" sortable />

        <!-- 材料名称列 -->
        <el-table-column prop="name" :label="$t('userQuery.materialName')" min-width="150" show-overflow-tooltip />

        <!-- 类别列 -->
        <el-table-column prop="type" :label="$t('userQuery.category')" min-width="100">
          <template #default="scope">
            <el-tag :type="getTypeTagType(scope.row.type)" size="small">
              {{ scope.row.type }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 品牌列 -->
        <el-table-column prop="brand" :label="$t('userQuery.brand')" min-width="100" show-overflow-tooltip />

        <!-- 颜色列 -->
        <el-table-column prop="color" :label="$t('userQuery.color')" min-width="80" />

        <!-- 固定操作列 -->
        <el-table-column :label="$t('common.actions')" width="100" fixed="right" align="center">
          <template #default="scope">
            <div class="action-links">
              <el-button
                type="primary"
                plain
                size="small"
                @click="handleView(scope.row)"
                class="view-link"
              >
                {{ $t('common.detail') }}
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <el-empty
        v-if="tableData.length === 0 && !loading"
        :description="$t('common.noData')"
        class="empty-state"
      />
    </el-card>

    <!-- 底部分页栏 -->
    <div class="pagination-section">
      <div class="pagination-left">
        <span class="total-text"
          >{{ $t('common.total') }} <span class="total-number">{{ total }}</span> {{ $t('common.items') }}</span
        >
      </div>
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        class="material-pagination"
      />
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue';
import { useI18n } from 'vue-i18n';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Search, Filter, Refresh } from '@element-plus/icons-vue';
import { getMaterialStockList } from '@/api/material';

export default {
  name: 'MaterialQuery',
  components: {
    Search,
    Filter,
    Refresh,
  },
  setup() {
    const { t } = useI18n();

    // 加载状态
    const loading = ref(false);

    // 表格数据
    const tableData = ref([]);

    // 搜索表单
    const searchForm = reactive({
      keyword: '',
      type: '',
      color: '',
    });

    // 分页
    const currentPage = ref(1);
    const pageSize = ref(10);
    const total = ref(0);

    // 获取材料列表
    const fetchMaterialList = async () => {
      loading.value = true;
      try {
        const params = {
          page: currentPage.value,
          limit: pageSize.value,
          keyword: searchForm.keyword || undefined,
          type: searchForm.type || undefined,
          color: searchForm.color || undefined,
        };

        const response = await getMaterialStockList(params);
        if (response.code === 200) {
          tableData.value = response.data;
          total.value = response.count;
        } else {
          ElMessage.error(response.msg || t('userQuery.fetchFailed'));
        }
      } catch {
        ElMessage.error(t('userQuery.fetchFailed'));
      } finally {
        loading.value = false;
      }
    };

    // 搜索
    const handleSearch = () => {
      currentPage.value = 1;
      fetchMaterialList();
    };

    // 重置
    const handleReset = () => {
      searchForm.keyword = '';
      searchForm.type = '';
      searchForm.color = '';
      currentPage.value = 1;
      fetchMaterialList();
    };

    // 查看详情
    const handleView = (row) => {
      ElMessageBox.alert(
        `<strong>${t('userQuery.materialName')}：</strong>${row.name}<br/>
        <strong>${t('userQuery.category')}：</strong>${row.type}<br/>
        <strong>${t('userQuery.brand')}：</strong>${row.brand || '无'}<br/>
        <strong>${t('userQuery.color')}：</strong>${row.color || '无'}<br/>
        <strong>${t('userQuery.weight')}：</strong>${row.weight ? row.weight + ' kg' : '无'}<br/>
        <strong>${t('userQuery.diameter')}：</strong>${row.diameter ? row.diameter + ' mm' : '无'}<br/>
        <strong>${t('userQuery.meltingPoint')}：</strong>${row.meltingPoint ? row.meltingPoint + ' °C' : '无'}<br/>
        <strong>${t('userQuery.description')}：</strong>${row.description || '无'}`,
        t('userQuery.materialDetail'),
        {
          dangerouslyUseHTMLString: true,
          confirmButtonText: t('common.confirm'),
        },
      );
    };

    // 分页
    const handleSizeChange = (val) => {
      pageSize.value = val;
      currentPage.value = 1;
      fetchMaterialList();
    };

    const handleCurrentChange = (val) => {
      currentPage.value = val;
      fetchMaterialList();
    };

    // 获取类型标签样式
    const getTypeTagType = (type) => {
      const typeMap = {
        PLA: 'success',
        ABS: 'warning',
        PETG: 'primary',
        TPU: 'info',
      };
      return typeMap[type] || 'info';
    };

    onMounted(() => {
      fetchMaterialList();
    });

    return {
      loading,
      tableData,
      searchForm,
      currentPage,
      pageSize,
      total,
      handleSearch,
      handleReset,
      handleView,
      handleSizeChange,
      handleCurrentChange,
      getTypeTagType,
    };
  },
};
</script>

<style scoped>
.material-query {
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

.filter-input {
  width: 120px;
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

.action-links {
  display: flex;
  justify-content: center;
  gap: 8px;
}

.view-link {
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

/* 响应式设计 */
@media (max-width: 1200px) {
  .filter-container {
    flex-direction: column;
    align-items: stretch;
  }

  .search-box {
    width: 100%;
    max-width: none;
  }

  .filter-select,
  .filter-input {
    width: 100%;
  }
}

@media (max-width: 768px) {
  .material-query {
    padding: 12px;
  }

  .header-section {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }

  .pagination-section {
    flex-direction: column;
    gap: 12px;
  }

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
