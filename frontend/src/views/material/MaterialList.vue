<template>
  <div class="material-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>材料列表</span>
          <div>
                    <el-button color="#00ae42" @click="handleAdd">添加材料</el-button>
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
      <el-form :model="searchForm" inline>
        <el-form-item label="材料名称">
          <el-input v-model="searchForm.name" placeholder="请输入材料名称" />
        </el-form-item>
        <el-form-item label="材料类型">
          <el-select v-model="searchForm.type" placeholder="请选择材料类型" clearable>
            <el-option 
              v-for="option in materialTypeOptions" 
              :key="option.value" 
              :label="option.label" 
              :value="option.value" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="品牌">
          <el-select v-model="searchForm.brand" placeholder="请选择品牌" clearable>
            <el-option 
              v-for="option in materialBrandOptions" 
              :key="option.value" 
              :label="option.label" 
              :value="option.value" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="批次号">
          <el-input v-model="searchForm.batchNumber" placeholder="请输入批次号" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 表格数据 -->
      <el-table :data="tableData" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="材料名称" />
        <el-table-column prop="type" label="类型" />
        <el-table-column prop="brand" label="品牌" />
        <el-table-column prop="color" label="颜色" />
        <el-table-column prop="weight" label="重量(kg)" />
        <el-table-column prop="meltingPoint" label="熔点(°C)" />
        <el-table-column prop="diameter" label="直径(mm)" />
        <el-table-column prop="stockQuantity" label="库存数量" />
        <el-table-column prop="unitPrice" label="单价" />
        <el-table-column prop="batchNumber" label="批次号" />
        <el-table-column prop="productionDate" label="生产日期" width="120">
          <template #default="scope">
            {{ scope.row.productionDate || '' }}
          </template>
        </el-table-column>
        <el-table-column prop="expiryDate" label="有效期" width="120">
          <template #default="scope">
            {{ scope.row.expiryDate || '' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ scope.row.createTime ? scope.row.createTime.replace('T', ' ') : '' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.currentPage"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; justify-content: flex-end;"
      />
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
import { getMaterialList, deleteMaterial, getMaterialTypes } from '@/api/material'
import { exportExcelWithHeaders } from '@/utils/exportExcel'

export default {
  name: 'MaterialListView',
  setup() {
    const router = useRouter()
    const tableData = ref([])
    
    const materialTypeOptions = ref([])
    const materialBrandOptions = ref([])
    
    const searchForm = reactive({
      name: '',
      type: '',
      brand: '',
      batchNumber: ''
    })
    
    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })
    
    // 获取材料类型列表
    const fetchMaterialTypes = async () => {
      try {
        const response = await getMaterialTypes()
        if (response.code === 200) {
          materialTypeOptions.value = response.data.map(type => ({
            value: type,
            label: type
          }))
        }
      } catch (error) {
        ElMessage.error('获取材料类型失败')
      }
    }
    
    // 获取材料品牌列表
    const fetchMaterialBrands = async () => {
      try {
        const response = await getMaterialList({ page: 1, limit: 10000 }) // 获取所有材料
        if (response.code === 200) {
          const brands = [...new Set(response.data
            .map(item => item.brand)
            .filter(brand => brand && brand.trim() !== ''))]
            .sort()
          
          materialBrandOptions.value = brands.map(brand => ({
            value: brand,
            label: brand
          }))
        }
      } catch (error) {
        ElMessage.error('获取材料品牌失败')
      }
    }
    
    // 获取材料列表
    const fetchMaterialList = () => {
      const params = {
        page: pagination.currentPage,
        limit: pagination.pageSize,
        name: searchForm.name || undefined,
        type: searchForm.type || undefined,
        brand: searchForm.brand || undefined,
        batchNumber: searchForm.batchNumber || undefined
      }
      
      getMaterialList(params)
        .then(response => {
          if (response.code === 200) {
            tableData.value = response.data
            pagination.total = response.count
          } else {
            ElMessage.error(response.msg || '获取材料列表失败')
          }
        })
        .catch(() => {
          ElMessage.error('获取材料列表失败')
        })
    }
    
    // 搜索
    const handleSearch = () => {
      pagination.currentPage = 1
      fetchMaterialList()
    }
    
    // 重置
    const handleReset = () => {
      searchForm.name = ''
      searchForm.type = ''
      searchForm.brand = ''
      searchForm.batchNumber = ''
      pagination.currentPage = 1
      fetchMaterialList()
    }
    
    // 添加材料
    const handleAdd = () => {
      router.push('/material/add')
    }
    
    // 编辑材料
    const handleEdit = (row) => {
      router.push(`/material/edit/${row.id}`)
    }
    
    // 删除材料
    const handleDelete = (row) => {
      ElMessageBox.confirm(`确定要删除材料 "${row.name}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteMaterial(row.id)
          .then(response => {
            if (response.code === 200) {
              ElMessage.success('删除成功')
              fetchMaterialList()
            } else {
              ElMessage.error(response.msg || '删除失败')
            }
          })
          .catch(() => {
            ElMessage.error('删除失败')
          })
      }).catch(() => {
        // 取消删除
      })
    }
    
    // 分页相关
    const handleSizeChange = (val) => {
      pagination.pageSize = val
      fetchMaterialList()
    }
    
    const handleCurrentChange = (val) => {
      pagination.currentPage = val
      fetchMaterialList()
    }
    
    onMounted(() => {
      fetchMaterialTypes()
      fetchMaterialBrands()
      fetchMaterialList()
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
        'name': '材料名称',
        'type': '类型',
        'brand': '品牌',
        'color': '颜色',
        'weight': '重量(kg)',
        'meltingPoint': '熔点(°C)',
        'diameter': '直径(mm)',
        'stockQuantity': '库存数量',
        'unitPrice': '单价',
        'batchNumber': '批次号',
        'productionDate': '生产日期',
        'expiryDate': '有效期',
        'createTime': '创建时间'
      };
      
      // 转换数据格式以匹配表头
      const exportData = tableData.value.map(item => {
        return {
          ...item,
          weight: item.weight || '',
          meltingPoint: item.meltingPoint || '',
          diameter: item.diameter || '',
          stockQuantity: item.stockQuantity || '',
          unitPrice: item.unitPrice || '',
          productionDate: item.productionDate || '',
          expiryDate: item.expiryDate || '',
          createTime: item.createTime ? item.createTime.replace('T', ' ') : ''
        };
      });
      
      // 如果指定了日期范围，则使用它
      const range = dateRange || exportDateRange.value;
      exportExcelWithHeaders(exportData, '材料列表', headers, 'Sheet1', range);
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
      searchForm,
      pagination,
      materialTypeOptions,
      materialBrandOptions,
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
      handleCurrentChange,
      fetchMaterialTypes,
      fetchMaterialBrands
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

.material-list {
  background-color: #fff;
  padding: 20px;
  border-radius: 4px;
}
</style>