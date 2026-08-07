<template>
  <div class="my-application-list">
    <!-- 顶部区域：页面标题 -->
    <div class="header-section">
      <h1 class="page-title">{{ $t('application.myApplications') }}</h1>
      <el-button type="primary" size="default" @click="handleAdd" class="add-btn">
        <el-icon><Plus /></el-icon>
        <span>{{ $t('application.addTitle') }}</span>
      </el-button>
    </div>

    <!-- 搜索与筛选区域 -->
    <el-card class="filter-card" shadow="never">
      <div class="filter-container">
        <!-- 搜索框 -->
        <div class="search-box">
          <el-input
            v-model="searchForm.keyword"
            :placeholder="$t('application.searchPlaceholder')"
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

        <!-- 状态筛选 -->
        <el-select
          v-model="searchForm.status"
          :placeholder="$t('application.status')"
          size="default"
          clearable
          class="filter-select"
        >
          <el-option :label="$t('application.statusPending')" value="待审批" />
          <el-option :label="$t('application.statusApproved')" value="已批准" />
          <el-option :label="$t('application.statusRejected')" value="已拒绝" />
        </el-select>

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
        class="application-table"
        :empty-text="$t('common.noData')"
      >
        <!-- ID列 -->
        <el-table-column prop="id" label="ID" width="80" sortable />

        <!-- 材料名称列 -->
        <el-table-column
          prop="materialName"
          :label="$t('application.material')"
          min-width="150"
          show-overflow-tooltip
        />

        <!-- 申请数量列 -->
        <el-table-column prop="quantity" :label="$t('application.quantity')" min-width="100">
          <template #default="scope"> {{ scope.row.quantity }} {{ scope.row.unit }} </template>
        </el-table-column>

        <!-- 项目名称列 -->
        <el-table-column
          prop="projectName"
          :label="$t('project.name')"
          min-width="150"
          show-overflow-tooltip
        />

        <!-- 状态列 -->
        <el-table-column prop="status" :label="$t('application.status')" min-width="100">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)" size="small" class="status-tag">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 审批意见列 -->
        <el-table-column prop="comment" :label="$t('application.comment')" min-width="150" show-overflow-tooltip>
          <template #default="scope">
            {{ scope.row.comment || '-' }}
          </template>
        </el-table-column>

        <!-- 申请时间列 -->
        <el-table-column prop="createTime" :label="$t('application.applyTime')" min-width="160" sortable>
          <template #default="scope">
            {{ scope.row.createTime ? scope.row.createTime.replace('T', ' ') : '' }}
          </template>
        </el-table-column>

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
        :description="$t('application.noApplications')"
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
        class="application-pagination"
      />
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus, Search, Filter, Refresh } from '@element-plus/icons-vue';
import { getMyApplicationList } from '@/api/application';

export default {
  name: 'MyApplicationList',
  components: {
    Plus,
    Search,
    Filter,
    Refresh,
  },
  setup() {
    const { t } = useI18n();
    const router = useRouter();

    // 加载状态
    const loading = ref(false);

    // 表格数据
    const tableData = ref([]);

    // 搜索表单
    const searchForm = reactive({
      keyword: '',
      status: '',
    });

    // 分页
    const currentPage = ref(1);
    const pageSize = ref(10);
    const total = ref(0);

    // 获取状态标签类型
    const getStatusTagType = (status) => {
      switch (status) {
        case '待审批':
          return 'warning';
        case '已批准':
          return 'success';
        case '已拒绝':
          return 'danger';
        default:
          return 'info';
      }
    };

    // 获取我的申请列表
    const fetchMyApplicationList = async () => {
      loading.value = true;
      try {
        const params = {
          page: currentPage.value,
          limit: pageSize.value,
          keyword: searchForm.keyword || undefined,
          status: searchForm.status || undefined,
        };

        const response = await getMyApplicationList(params);
        if (response.code === 200) {
          tableData.value = response.data;
          total.value = response.count;
        } else {
          ElMessage.error(response.msg || t('application.fetchFailed'));
        }
      } catch {
        ElMessage.error(t('application.fetchFailed'));
      } finally {
        loading.value = false;
      }
    };

    // 搜索
    const handleSearch = () => {
      currentPage.value = 1;
      fetchMyApplicationList();
    };

    // 重置
    const handleReset = () => {
      searchForm.keyword = '';
      searchForm.status = '';
      currentPage.value = 1;
      fetchMyApplicationList();
    };

    // 申请耗材
    const handleAdd = () => {
      router.push('/application/add');
    };

    // 查看详情
    const handleView = (row) => {
      ElMessageBox.alert(
        `<strong>${t('application.myApplications')} ID：</strong>${row.id}<br/>
        <strong>${t('application.material')}：</strong>${row.materialName}<br/>
        <strong>${t('application.quantity')}：</strong>${row.quantity} ${row.unit}<br/>
        <strong>${t('project.name')}：</strong>${row.projectName}<br/>
        <strong>${t('application.reason')}：</strong>${row.reason || '无'}<br/>
        <strong>${t('application.status')}：</strong>${row.status}<br/>
        <strong>${t('application.comment')}：</strong>${row.comment || '无'}<br/>
        <strong>${t('application.applyTime')}：</strong>${row.createTime ? row.createTime.replace('T', ' ') : '无'}`,
        t('application.applicationDetail'),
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
      fetchMyApplicationList();
    };

    const handleCurrentChange = (val) => {
      currentPage.value = val;
      fetchMyApplicationList();
    };

    onMounted(() => {
      fetchMyApplicationList();
    });

    return {
      loading,
      tableData,
      searchForm,
      currentPage,
      pageSize,
      total,
      getStatusTagType,
      handleSearch,
      handleReset,
      handleAdd,
      handleView,
      handleSizeChange,
      handleCurrentChange,
    };
  },
};
</script>

<style scoped>
.my-application-list {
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

.add-btn {
  display: flex;
  align-items: center;
  gap: 4px;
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
  width: 140px;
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
.application-table {
  width: 100%;
}

.status-tag {
  font-weight: 500;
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

  .filter-select {
    width: 100%;
  }
}

@media (max-width: 768px) {
  .my-application-list {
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
