<template>
  <div class="supplier-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>供应商列表</span>
          <el-button type="primary" @click="handleAdd">添加供应商</el-button>
        </div>
      </template>
      
      <!-- 搜索条件 -->
      <el-form :model="searchForm" inline>
        <el-form-item label="供应商名称">
          <el-input v-model="searchForm.name" placeholder="请输入供应商名称" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 表格数据 -->
      <el-table :data="tableData" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="供应商名称" />
        <el-table-column prop="contactPerson" label="联系人" />
        <el-table-column prop="phone" label="联系电话" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="address" label="地址" />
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
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSupplierList, deleteSupplier } from '@/api/supplier'

export default {
  name: 'SupplierListView',
  setup() {
    const router = useRouter()
    const tableData = ref([])
    
    const searchForm = reactive({
      name: ''
    })
    
    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })
    
    // 获取供应商列表
    const fetchSupplierList = () => {
      const params = {
        page: pagination.currentPage,
        limit: pagination.pageSize,
        name: searchForm.name || undefined
      }
      
      getSupplierList(params)
        .then(response => {
          if (response.code === 200) {
            tableData.value = response.data
            pagination.total = response.count
          } else {
            ElMessage.error(response.msg || '获取供应商列表失败')
          }
        })
        .catch(() => {
          ElMessage.error('获取供应商列表失败')
        })
    }
    
    // 搜索
    const handleSearch = () => {
      pagination.currentPage = 1
      fetchSupplierList()
    }
    
    // 重置
    const handleReset = () => {
      searchForm.name = ''
      pagination.currentPage = 1
      fetchSupplierList()
    }
    
    // 添加供应商
    const handleAdd = () => {
      router.push('/supplier/add')
    }
    
    // 编辑供应商
    const handleEdit = (row) => {
      router.push(`/supplier/edit/${row.id}`)
    }
    
    // 删除供应商
    const handleDelete = (row) => {
      ElMessageBox.confirm(`确定要删除供应商 "${row.name}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteSupplier(row.id)
          .then(response => {
            if (response.code === 200) {
              ElMessage.success('删除成功')
              fetchSupplierList()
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
      fetchSupplierList()
    }
    
    const handleCurrentChange = (val) => {
      pagination.currentPage = val
      fetchSupplierList()
    }
    
    onMounted(() => {
      fetchSupplierList()
    })
    
    return {
      tableData,
      searchForm,
      pagination,
      handleSearch,
      handleReset,
      handleAdd,
      handleEdit,
      handleDelete,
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

.supplier-list {
  background-color: #fff;
  padding: 20px;
  border-radius: 4px;
}
</style>