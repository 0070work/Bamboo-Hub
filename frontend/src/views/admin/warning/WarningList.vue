<template>
  <div class="warning-management">
    <h1 class="page-title">
      <el-icon><Warning /></el-icon>
      <span>预警信息</span>
    </h1>

    <el-card class="warning-card">
      <!-- 功能区 -->
      <div class="function-section mb-24">
        <div class="function-container">
          <el-input
            v-model="searchForm.keyword"
            :placeholder="currentType === 'expiry' ? '搜索材料名称、批次号' : '搜索材料名称、类型、品牌'"
            size="large"
            class="search-input"
            prefix-icon="Search"
          />
          <el-button
            type="primary"
            size="large"
            @click="handleSearch"
            class="search-button"
          >
            搜索
          </el-button>
          <el-button
            type="primary"
            size="large"
            plain
            class="filter-button"
            @click="showAdvancedFilter = !showAdvancedFilter"
            title="筛选"
          >
            <el-icon><Filter /></el-icon>
          </el-button>
          <el-button
            type="primary"
            size="large"
            plain
            class="reset-filter-button"
            @click="resetFilter"
            title="重置筛选"
          >
            <el-icon><Refresh /></el-icon>
          </el-button>
        </div>

        <!-- 右侧筛选面板 -->
        <div class="filter-sidebar" :class="{ 'active': showAdvancedFilter }">
          <div class="filter-sidebar-header">
            <h3 class="filter-sidebar-title">筛选条件</h3>
            <el-button
              type="text"
              size="small"
              @click="showAdvancedFilter = false"
              class="close-button"
            >
              <el-icon><Close /></el-icon>
            </el-button>
          </div>
          <div class="filter-sidebar-content">
            <el-form :model="searchForm" class="sidebar-filter-form">
              <el-form-item v-if="currentType === 'expiry'" label="过期状态" class="sidebar-filter-item">
                <el-select v-model="searchForm.expiryStatus" placeholder="请选择过期状态" clearable size="small">
                  <el-option label="已过期" value="overdue"></el-option>
                  <el-option label="即将过期" value="near"></el-option>
                  <el-option label="正常" value="normal"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item v-else label="库存状态" class="sidebar-filter-item">
                <el-select v-model="searchForm.stockStatus" placeholder="请选择库存状态" clearable size="small">
                  <el-option label="库存不足" value="danger"></el-option>
                  <el-option label="库存偏低" value="warning"></el-option>
                </el-select>
              </el-form-item>
            </el-form>
          </div>
          <div class="filter-sidebar-footer">
            <el-button size="small" @click="resetFilter" class="reset-filter-btn">重置筛选</el-button>
            <el-button type="primary" size="small" @click="applyFilter">应用筛选</el-button>
          </div>
        </div>

        <!-- 遮罩层 -->
        <div v-if="showAdvancedFilter" class="filter-overlay" @click="showAdvancedFilter = false"></div>
      </div>

      <!-- 操作按钮 -->
      <div class="action-section mb-24 flex-between">
        <div class="total-count">
          共 <span class="text-primary">{{ pagination.total }}</span> 条记录
        </div>
      </div>

      <!-- 预警类型切换卡片 -->
      <div class="warning-type-cards mb-24">
        <el-row :gutter="20">
          <el-col :span="12">
            <div
              class="type-card"
              :class="{ 'active': currentType === 'expiry' }"
              @click="switchType('expiry')"
            >
              <div class="type-icon red">
                <el-icon><Timer /></el-icon>
              </div>
              <div class="type-info">
                <div class="type-name">过期预警</div>
                <div class="type-count">
                  待处理: <span class="warning-num">{{ expiryWarnings.length }}</span>
                  <el-badge :value="expiryWarnings.length" :max="99" class="badge" v-if="expiryWarnings.length > 0" />
                </div>
              </div>
              <div class="type-arrow">
                <el-icon><ArrowRight /></el-icon>
              </div>
            </div>
          </el-col>
          <el-col :span="12">
            <div
              class="type-card"
              :class="{ 'active': currentType === 'inventory' }"
              @click="switchType('inventory')"
            >
              <div class="type-icon orange">
                <el-icon><Box /></el-icon>
              </div>
              <div class="type-info">
                <div class="type-name">库存预警</div>
                <div class="type-count">
                  待处理: <span class="warning-num">{{ inventoryWarnings.length }}</span>
                  <el-badge :value="inventoryWarnings.length" :max="99" class="badge" v-if="inventoryWarnings.length > 0" />
                </div>
              </div>
              <div class="type-arrow">
                <el-icon><ArrowRight /></el-icon>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- 过期预警表格 -->
      <el-table
        v-if="currentType === 'expiry'"
        :data="filteredExpiryWarnings"
        stripe
        border
        v-loading="loading"
        class="warning-table"
      >
        <el-table-column prop="materialName" label="材料名称" min-width="150" />
        <el-table-column prop="batchNo" label="批次号" width="120" />
        <el-table-column prop="expiryDate" label="过期日期" width="120">
          <template #default="scope">
            <span :class="getExpiryClass(scope.row.expiryDate)">
              {{ formatDate(scope.row.expiryDate) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量(kg)" width="100" align="right" />
        <el-table-column prop="daysUntilExpiry" label="剩余天数" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getExpiryTagType(scope.row.daysUntilExpiry)" size="small">
              {{ scope.row.daysUntilExpiry }}天
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="warehouseLocation" label="仓库位置" width="120" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleAction(scope.row)">
              处理
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 库存预警表格 -->
      <el-table
        v-else
        :data="filteredInventoryWarnings"
        stripe
        border
        v-loading="loading"
        class="warning-table"
      >
        <el-table-column prop="materialName" label="材料名称" min-width="150" />
        <el-table-column prop="type" label="类型" width="100" />
        <el-table-column prop="brand" label="品牌" width="120" />
        <el-table-column prop="currentStock" label="当前库存(kg)" width="120" align="right">
          <template #default="scope">
            <span :class="getStockClass(scope.row.currentStock)">
              {{ scope.row.currentStock }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="minStock" label="最低库存(kg)" width="120" align="right" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleAction(scope.row)">
              处理
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper mt-24">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.limit"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Warning, Timer, Box, Filter, Refresh, Search, Close, ArrowRight } from '@element-plus/icons-vue'
import { getInventoryWarnings } from '@/api/dashboard'
import { getMaterialList } from '@/api/material'

export default {
  name: 'WarningList',
  components: {
    Warning,
    Timer,
    Box,
    Filter,
    Refresh,
    // eslint-disable-next-line vue/no-unused-components
    Search,
    Close,
    ArrowRight
  },
  setup() {
    const router = useRouter()

    // 当前预警类型
    const currentType = ref('expiry')

    // 加载状态
    const loading = ref(false)

    // 搜索表单
    const searchForm = reactive({
      keyword: '',
      expiryStatus: '',
      stockStatus: ''
    })

    // 显示高级筛选
    const showAdvancedFilter = ref(false)

    // 分页
    const pagination = reactive({
      page: 1,
      limit: 10,
      total: 0
    })

    // 过期预警数据
    const expiryWarnings = ref([])

    // 库存预警数据
    const inventoryWarnings = ref([])

    // 过滤后的过期预警
    const filteredExpiryWarnings = computed(() => {
      let result = expiryWarnings.value
      if (searchForm.keyword) {
        const keyword = searchForm.keyword.toLowerCase()
        result = result.filter(item => 
          item.materialName.toLowerCase().includes(keyword) ||
          item.batchNo.toLowerCase().includes(keyword)
        )
      }
      if (searchForm.expiryStatus) {
        result = result.filter(item => {
          if (searchForm.expiryStatus === 'overdue') return item.daysUntilExpiry < 0
          if (searchForm.expiryStatus === 'near') return item.daysUntilExpiry >= 0 && item.daysUntilExpiry <= 30
          if (searchForm.expiryStatus === 'normal') return item.daysUntilExpiry > 30
          return true
        })
      }
      return result
    })

    // 过滤后的库存预警
    const filteredInventoryWarnings = computed(() => {
      let result = inventoryWarnings.value
      if (searchForm.keyword) {
        const keyword = searchForm.keyword.toLowerCase()
        result = result.filter(item => 
          item.materialName.toLowerCase().includes(keyword) ||
          (item.type && item.type.toLowerCase().includes(keyword)) ||
          (item.brand && item.brand.toLowerCase().includes(keyword))
        )
      }
      if (searchForm.stockStatus) {
        result = result.filter(item => {
          if (searchForm.stockStatus === 'danger') return item.currentStock < 5
          if (searchForm.stockStatus === 'warning') return item.currentStock >= 5 && item.currentStock < 10
          return true
        })
      }
      return result
    })

    // 切换预警类型
    const switchType = (type) => {
      currentType.value = type
      pagination.page = 1
      searchForm.keyword = ''
      searchForm.expiryStatus = ''
      searchForm.stockStatus = ''
      updatePagination()
    }

    // 更新分页总数
    const updatePagination = () => {
      if (currentType.value === 'expiry') {
        pagination.total = filteredExpiryWarnings.value.length
      } else {
        pagination.total = filteredInventoryWarnings.value.length
      }
    }

    // 获取过期预警数据
    const fetchExpiryWarnings = async () => {
      try {
        // 获取材料列表，筛选出即将过期的材料
        const response = await getMaterialList({ page: 1, limit: 100 })
        if (response.code === 200) {
          // 模拟过期预警数据（实际应该从库存批次接口获取）
          expiryWarnings.value = [
            {
              id: 1,
              materialName: '快过期 PLA',
              batchNo: 'BATCH001',
              expiryDate: '2026-03-15',
              quantity: 25,
              daysUntilExpiry: 6,
              warehouseLocation: 'A-01-02'
            },
            {
              id: 2,
              materialName: '已过期 PLA',
              batchNo: 'BATCH002',
              expiryDate: '2026-02-01',
              quantity: 30,
              daysUntilExpiry: -36,
              warehouseLocation: 'A-01-03'
            }
          ]
          updatePagination()
        }
      } catch (error) {
        console.error('获取过期预警失败:', error)
      }
    }

    // 获取库存预警数据
    const fetchInventoryWarnings = async () => {
      try {
        const response = await getInventoryWarnings()
        if (response.code === 200) {
          // 后端返回的数据在 warnings 字段中
          const warnings = response.warnings || []
          // 转换数据格式以匹配表格列
          inventoryWarnings.value = warnings.map(w => ({
            materialId: w.materialId,
            materialName: w.materialName,
            type: w.type || '-',
            brand: w.brand || '-',
            currentStock: w.currentStock || 0,
            minStock: w.minStock || 10,
            status: w.currentStock < 5 ? '库存不足' : (w.currentStock < 10 ? '库存偏低' : '正常')
          }))
          updatePagination()
        }
      } catch (error) {
        console.error('获取库存预警失败:', error)
        // 失败时使用空数组，不显示错误
        inventoryWarnings.value = []
        updatePagination()
      }
    }

    // 格式化日期
    const formatDate = (dateStr) => {
      if (!dateStr) return '-'
      const date = new Date(dateStr)
      return date.toLocaleDateString('zh-CN')
    }

    // 获取过期日期样式
    const getExpiryClass = (expiryDate) => {
      const days = getDaysUntilExpiry(expiryDate)
      if (days < 0) return 'expiry-overdue'
      if (days <= 7) return 'expiry-urgent'
      if (days <= 30) return 'expiry-warning'
      return 'expiry-normal'
    }

    // 获取剩余天数
    const getDaysUntilExpiry = (expiryDate) => {
      if (!expiryDate) return 0
      const expiry = new Date(expiryDate)
      const today = new Date()
      const diffTime = expiry - today
      return Math.ceil(diffTime / (1000 * 60 * 60 * 24))
    }

    // 获取过期标签类型
    const getExpiryTagType = (days) => {
      if (days < 0) return 'danger'
      if (days <= 7) return 'danger'
      if (days <= 30) return 'warning'
      return 'info'
    }

    // 获取库存样式
    const getStockClass = (stock) => {
      if (stock < 5) return 'stock-danger'
      if (stock < 10) return 'stock-warning'
      return 'stock-normal'
    }

    // 获取状态标签类型
    const getStatusType = (status) => {
      const typeMap = {
        '库存不足': 'danger',
        '库存偏低': 'warning',
        '正常': 'success'
      }
      return typeMap[status] || 'info'
    }

    // 搜索
    const handleSearch = () => {
      pagination.page = 1
      updatePagination()
    }

    // 重置筛选
    const resetFilter = () => {
      searchForm.keyword = ''
      searchForm.expiryStatus = ''
      searchForm.stockStatus = ''
      pagination.page = 1
      updatePagination()
    }

    // 应用筛选
    const applyFilter = () => {
      showAdvancedFilter.value = false
      updatePagination()
    }

    // 分页
    const handleSizeChange = (val) => {
      pagination.limit = val
    }

    const handlePageChange = (val) => {
      pagination.page = val
    }

    // 处理预警
    const handleAction = (row) => {
      ElMessage.info(`处理材料: ${row.materialName}`)
      if (currentType.value === 'expiry') {
        router.push('/inventory')
      } else {
        router.push('/materials')
      }
    }

    onMounted(() => {
      loading.value = true
      Promise.all([fetchExpiryWarnings(), fetchInventoryWarnings()])
        .finally(() => {
          loading.value = false
        })
    })

    return {
      currentType,
      loading,
      searchForm,
      showAdvancedFilter,
      pagination,
      expiryWarnings,
      inventoryWarnings,
      filteredExpiryWarnings,
      filteredInventoryWarnings,
      switchType,
      formatDate,
      getExpiryClass,
      getExpiryTagType,
      getStockClass,
      getStatusType,
      handleSearch,
      resetFilter,
      applyFilter,
      handleSizeChange,
      handlePageChange,
      handleAction
    }
  }
}
</script>

<style scoped>
.warning-management {
  padding: 20px;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 24px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 24px 0;
}

.warning-card {
  border-radius: 12px;
  border: none;
}

.function-section {
  position: relative;
}

.function-container {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.search-input {
  width: 300px;
}

.filter-sidebar {
  position: fixed;
  top: 0;
  right: -320px;
  width: 320px;
  height: 100vh;
  background: white;
  box-shadow: -2px 0 8px rgba(0, 0, 0, 0.1);
  z-index: 1000;
  transition: right 0.3s ease;
  display: flex;
  flex-direction: column;
}

.filter-sidebar.active {
  right: 0;
}

.filter-sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #e5e7eb;
}

.filter-sidebar-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
}

.filter-sidebar-content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}

.filter-sidebar-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 20px;
  border-top: 1px solid #e5e7eb;
}

.filter-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 999;
}

.action-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.total-count {
  font-size: 14px;
  color: #6b7280;
}

.text-primary {
  color: #3b82f6;
  font-weight: 600;
}

/* 预警类型卡片样式 */
.warning-type-cards {
  margin-bottom: 24px;
}

.type-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 12px;
  background: white;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.type-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

.type-card.active {
  border-color: #ef4444;
  background: linear-gradient(135deg, #fef2f2, #ffffff);
}

.type-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  font-size: 24px;
}

.type-icon.red {
  background: linear-gradient(135deg, #ef4444, #dc2626);
  color: white;
}

.type-icon.orange {
  background: linear-gradient(135deg, #f59e0b, #d97706);
  color: white;
}

.type-info {
  flex: 1;
}

.type-name {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 4px;
}

.type-count {
  font-size: 14px;
  color: #6b7280;
  display: flex;
  align-items: center;
  gap: 8px;
}

.warning-num {
  color: #ef4444;
  font-weight: 600;
}

.type-arrow {
  font-size: 20px;
  color: #9ca3af;
}

.type-card.active .type-arrow {
  color: #ef4444;
}

.warning-table {
  border-radius: 8px;
  overflow: hidden;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 24px;
}

.mt-24 {
  margin-top: 24px;
}

.mb-24 {
  margin-bottom: 24px;
}

.flex-between {
  display: flex;
  justify-content: space-between;
  align-items: center;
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
</style>
