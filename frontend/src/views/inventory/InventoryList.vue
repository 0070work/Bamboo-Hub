<template>
  <div class="inventory-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>库存管理</span>
          <div>
                    <el-button color="#00ae42" @click="handleAdd">新增库存记录</el-button>
                    <el-dropdown>
                      <el-button color="#006cae">
                        导出Excel<i class="el-icon-arrow-down el-icon--right"></i>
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
      </template>
      
      <!-- 搜索条件 -->
      <el-form :inline="true" :model="searchForm" class="demo-form-inline">
        <el-form-item label="材料名称">
          <el-input v-model="searchForm.materialName" placeholder="材料名称"></el-input>
        </el-form-item>
        <el-form-item label="项目名称">
          <el-input v-model="searchForm.projectName" placeholder="项目名称"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 库存列表 -->
      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="materialName" label="材料名称"></el-table-column>
        <el-table-column prop="projectName" label="项目名称"></el-table-column>
        <el-table-column prop="quantity" label="数量"></el-table-column>
        <el-table-column prop="unit" label="单位"></el-table-column>
        <el-table-column prop="createTime" label="创建时间"></el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="currentPage"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total">
      </el-pagination>
    </el-card>
  
  <!-- 导出日期筛选对话框 -->
  <el-dialog v-model="exportDialogVisible" title="按日期导出" width="500px" :before-close="closeExportDialog">
    <el-form :model="exportDateRange" label-width="100px">
      <el-form-item label="起始日期">
        <el-date-picker
          v-model="exportDateRange.startDate"
          type="date"
          placeholder="选择起始日期"
          style="width: 100%;"
          @change="onStartDateChange"
        />
      </el-form-item>
      <el-form-item label="时间范围">
        <el-radio-group v-model="exportDateRange.rangeType" @change="onRangeTypeChange">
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
          style="width: 100%;"
        />
      </el-form-item>
      <el-form-item label="结束日期" v-else>
        <el-input
          v-model="computedEndDate"
          readonly
          placeholder="自动计算的结束日期"
          style="width: 100%;"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="closeExportDialog">取消</el-button>
        <el-button color="#00ae42" @click="confirmExportByDate">确定</el-button>
      </span>
    </template>
  </el-dialog>
  
</div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getInventoryList, deleteInventory } from '@/api/inventory'
import { exportExcelWithHeaders } from '@/utils/exportExcel'

export default {
  name: 'InventoryList',
  setup() {
    const router = useRouter()
    // 表格数据
    const tableData = ref([])
    const loading = ref(false)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(0)
    
    // 搜索表单
    const searchForm = reactive({
      materialName: '',
      projectName: ''
    })
    
    // 获取库存列表
    const fetchInventoryList = async () => {
      loading.value = true
      try {
        const params = {
          page: currentPage.value,
          limit: pageSize.value,
          materialName: searchForm.materialName,
          projectName: searchForm.projectName
        }
        
        const response = await getInventoryList(params)
        if (response.code === 200) {
          tableData.value = response.data
          total.value = response.count
        } else {
          ElMessage.error(response.msg || '获取库存列表失败')
        }
      } catch (error) {
        ElMessage.error('获取库存列表失败')
      } finally {
        loading.value = false
      }
    }
    
    // 处理搜索
    const handleSearch = () => {
      currentPage.value = 1
      fetchInventoryList()
    }
    
    // 重置搜索
    const handleReset = () => {
      searchForm.materialName = ''
      searchForm.projectName = ''
      currentPage.value = 1
      fetchInventoryList()
    }
    
    // 新增库存记录
    const handleAdd = () => {
      // 跳转到新增页面
      router.push('/inventory/add')
    }
    
    // 编辑库存记录
    const handleEdit = (row) => {
      // 跳转到编辑页面
      router.push(`/inventory/edit/${row.id}`)
    }
    
    // 删除库存记录
    const handleDelete = (row) => {
      ElMessageBox.confirm('确定要删除该库存记录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const response = await deleteInventory(row.id)
          if (response.code === 200) {
            ElMessage.success('删除成功')
            fetchInventoryList()
          } else {
            ElMessage.error(response.msg || '删除失败')
          }
        } catch (error) {
          ElMessage.error('删除失败')
        }
      }).catch(() => {
        // 取消删除
      })
    }
    
    // 分页相关
    const handleSizeChange = (val) => {
      pageSize.value = val
      currentPage.value = 1
      fetchInventoryList()
    }
    
    const handleCurrentChange = (val) => {
      currentPage.value = val
      fetchInventoryList()
    }
    
    // 初始化加载
    onMounted(() => {
      fetchInventoryList()
    })
    
    // 响应式变量用于日期筛选
    const exportDateRange = ref({
      startDate: '',
      endDate: '',
      rangeType: 'custom'  // 默认为自定义
    });
    
    // 计算得出的结束日期
    const computedEndDate = ref('');
    
    const exportDialogVisible = ref(false);
    
    // 显示导出对话框
    const showExportDialog = () => {
      exportDialogVisible.value = true;
    };
    
    // 当开始日期改变时，如果选择了预设范围，则自动计算结束日期
    const onStartDateChange = () => {
      if (exportDateRange.value.rangeType !== 'custom' && exportDateRange.value.startDate) {
        computeEndDate();
      }
    };
    
    // 当范围类型改变时，重新计算结束日期
    const onRangeTypeChange = () => {
      if (exportDateRange.value.rangeType !== 'custom' && exportDateRange.value.startDate) {
        computeEndDate();
      } else {
        computedEndDate.value = '';
      }
    };
    
    // 根据开始日期和选择的范围类型计算结束日期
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
        default:
          daysToAdd = 0;
      }
      
      const endDate = new Date(startDate);
      endDate.setDate(startDate.getDate() + daysToAdd);
      
      // 格式化日期为 YYYY-MM-DD
      const year = endDate.getFullYear();
      const month = String(endDate.getMonth() + 1).padStart(2, '0');
      const day = String(endDate.getDate()).padStart(2, '0');
      computedEndDate.value = `${year}-${month}-${day}`;
    };
    
    // 导出Excel功能
    const handleExport = (dateRange = null) => {
      if (tableData.value.length === 0) {
        ElMessage.warning('暂无数据可导出');
        return;
      }
      
      const headers = {
        'id': 'ID',
        'materialName': '材料名称',
        'projectName': '项目名称',
        'quantity': '数量',
        'unit': '单位',
        'createTime': '创建时间'
      };
      
      // 转换数据格式以匹配表头
      const exportData = tableData.value.map(item => {
        return {
          ...item,
          createTime: item.createTime || ''
        };
      });
      
      // 如果指定了日期范围，则使用它
      const range = dateRange || exportDateRange.value;
      exportExcelWithHeaders(exportData, '库存列表', headers, 'Sheet1', range);
      ElMessage.success('导出成功');
    };
    
    // 确认按日期导出
    const confirmExportByDate = () => {
      let exportParams = { ...exportDateRange.value };
      
      // 如果选择了预设范围，使用计算出的结束日期
      if (exportDateRange.value.rangeType !== 'custom') {
        if (!exportDateRange.value.startDate) {
          ElMessage.warning('请选择起始日期');
          return;
        }
        exportParams.endDate = computedEndDate.value;
      } else {
        // 自定义模式下需要验证结束日期
        if (!exportDateRange.value.startDate || !exportDateRange.value.endDate) {
          ElMessage.warning('请选择起始日期和结束日期');
          return;
        }
      }
      
      handleExport(exportParams);
      exportDialogVisible.value = false;
    };
    
    // 关闭导出对话框
    const closeExportDialog = () => {
      exportDialogVisible.value = false;
      exportDateRange.value = { startDate: '', endDate: '' };
    };
    
    return {
      tableData,
      loading,
      currentPage,
      pageSize,
      total,
      searchForm,
      exportDateRange,
      exportDialogVisible,
      computedEndDate,
      handleSearch,
      handleReset,
      handleAdd,
      handleEdit,
      handleDelete,
      handleExport,
      showExportDialog,
      confirmExportByDate,
      closeExportDialog,
      onStartDateChange,
      onRangeTypeChange,
      handleSizeChange,
      handleCurrentChange
    }
  }
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.demo-form-inline {
  margin-bottom: 20px;
}
</style>