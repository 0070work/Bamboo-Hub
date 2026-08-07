<template>
  <div class="my-project-list">
    <!-- 顶部区域：页面标题 -->
    <div class="header-section">
      <h1 class="page-title">{{ $t('menu.myProject') }}</h1>
    </div>

    <!-- 搜索与筛选区域 -->
    <el-card class="filter-card" shadow="never">
      <div class="filter-container">
        <!-- 搜索框 -->
        <div class="search-box">
          <el-input
            v-model="searchForm.keyword"
            :placeholder="$t('project.searchPlaceholder')"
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
          :placeholder="$t('project.status')"
          size="default"
          clearable
          class="filter-select"
        >
          <el-option :label="$t('project.statusInProgress')" value="进行中" />
          <el-option :label="$t('project.statusCompleted')" value="已完成" />
          <el-option :label="$t('project.statusPaused')" value="已暂停" />
          <el-option :label="$t('project.statusPlanning')" value="规划中" />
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
        class="project-table"
        :empty-text="$t('common.noData')"
      >
        <!-- ID列 -->
        <el-table-column prop="id" label="ID" width="80" sortable />

        <!-- 项目名称列 -->
        <el-table-column prop="name" :label="$t('project.name')" min-width="150" show-overflow-tooltip />

        <!-- 项目描述列 -->
        <el-table-column prop="description" :label="$t('project.description')" min-width="200" show-overflow-tooltip>
          <template #default="scope">
            <span class="text-muted">{{ scope.row.description || '-' }}</span>
          </template>
        </el-table-column>

        <!-- 状态列 -->
        <el-table-column prop="status" :label="$t('project.status')" min-width="100">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)" size="small">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 负责人列 -->
        <el-table-column prop="manager" :label="$t('project.manager')" min-width="100" />

        <!-- 项目预算列 -->
        <el-table-column prop="budget" :label="$t('project.budget')" min-width="120">
          <template #default="scope">
            <span>{{ scope.row.budget || 0 }} kg</span>
          </template>
        </el-table-column>

        <!-- 我的申请数列 -->
        <el-table-column prop="myApplicationCount" :label="$t('project.myApplications')" min-width="100" sortable>
          <template #default="scope">
            <el-tag type="primary" effect="plain" size="small">
              {{ scope.row.myApplicationCount || 0 }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 我的耗材使用量列 -->
        <el-table-column prop="myTotalConsumption" :label="$t('project.myConsumption')" min-width="130" sortable>
          <template #default="scope">
            <span :class="['consumption-value', scope.row.myTotalConsumption > 0 ? 'has-consumption' : '']">
              {{ scope.row.myTotalConsumption || 0 }} kg
            </span>
          </template>
        </el-table-column>

        <!-- 创建时间列 -->
        <el-table-column prop="createTime" :label="$t('project.createTime')" min-width="160" sortable>
          <template #default="scope">
            {{ scope.row.createTime ? scope.row.createTime.replace('T', ' ') : '' }}
          </template>
        </el-table-column>

        <!-- 固定操作列 -->
        <el-table-column :label="$t('common.actions')" width="120" fixed="right" align="center">
          <template #default="scope">
            <div class="action-links">
              <el-button
                type="primary"
                plain
                size="small"
                @click="handleViewDetail(scope.row)"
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
        :description="$t('project.noProjects')"
        class="empty-state"
      >
        <template #description>
          <p>{{ $t('project.noProjects') }}</p>
          <p class="empty-tip">{{ $t('project.emptyTip') }}</p>
        </template>
      </el-empty>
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
        class="project-pagination"
      />
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Search, Filter, Refresh } from '@element-plus/icons-vue';
import { getMyProjects } from '@/api/project';

export default {
  name: 'MyProjectList',
  components: {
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
        case '进行中':
          return 'primary';
        case '已完成':
          return 'success';
        case '已暂停':
          return 'warning';
        case '规划中':
          return 'info';
        default:
          return 'info';
      }
    };

    // 获取我的项目列表
    const fetchMyProjects = async () => {
      loading.value = true;
      try {
        const params = {
          page: currentPage.value,
          limit: pageSize.value,
          keyword: searchForm.keyword || undefined,
          status: searchForm.status || undefined,
        };

        const response = await getMyProjects(params);
        if (response.code === 200) {
          tableData.value = response.data;
          total.value = response.count;
        } else {
          ElMessage.error(response.msg || t('project.fetchFailed'));
        }
      } catch {
        ElMessage.error(t('project.fetchFailed'));
      } finally {
        loading.value = false;
      }
    };

    // 搜索
    const handleSearch = () => {
      currentPage.value = 1;
      fetchMyProjects();
    };

    // 重置
    const handleReset = () => {
      searchForm.keyword = '';
      searchForm.status = '';
      currentPage.value = 1;
      fetchMyProjects();
    };

    // 查看项目详情
    const handleViewDetail = (row) => {
      router.push(`/user/projects/${row.id}/detail`);
    };

    // 分页
    const handleSizeChange = (val) => {
      pageSize.value = val;
      currentPage.value = 1;
      fetchMyProjects();
    };

    const handleCurrentChange = (val) => {
      currentPage.value = val;
      fetchMyProjects();
    };

    onMounted(() => {
      fetchMyProjects();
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
      handleViewDetail,
      handleSizeChange,
      handleCurrentChange,
    };
  },
};
</script>

<style scoped>
.my-project-list {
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
.project-table {
  width: 100%;
}

.text-muted {
  color: #909399;
}

.consumption-value {
  color: #606266;
}

.consumption-value.has-consumption {
  color: #409eff;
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

.empty-tip {
  font-size: 13px;
  color: #909399;
  margin-top: 8px;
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
  .my-project-list {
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
