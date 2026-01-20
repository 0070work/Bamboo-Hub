<template>
  <div class="user-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户列表</span>
          <el-button type="primary" style="background-color: #00ae42; border-color: #00ae42;" @click="handleAdd">添加用户</el-button>
        </div>
      </template>
      
      <!-- 搜索条件 -->
      <el-form :model="searchForm" inline>
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" style="background-color: #00ae42; border-color: #00ae42;" @click="handleSearch">搜索</el-button>
          <el-button style="background-color: #00ae42; border-color: #00ae42;" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 表格数据 -->
      <el-table :data="tableData" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="realName" label="真实姓名" />
        <el-table-column prop="role" label="角色" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ scope.row.createTime ? scope.row.createTime.replace('T', ' ') : '' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="scope">
            <el-button size="small" style="background-color: #00ae42; border-color: #00ae42;" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="warning" @click="handleResetPassword(scope.row)">重置密码</el-button>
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
import { getUserList, deleteUser, approvePasswordReset } from '@/api/user'

export default {
  name: 'UserListView',
  setup() {
    const router = useRouter()
    const tableData = ref([])
    
    const searchForm = reactive({
      username: ''
    })
    
    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })
    
    // 获取用户列表
    const fetchUserList = () => {
      const params = {
        page: pagination.currentPage,
        limit: pagination.pageSize,
        username: searchForm.username || undefined
      }
      
      getUserList(params)
        .then(response => {
          if (response.code === 200) {
            tableData.value = response.data
            pagination.total = response.count
          } else {
            ElMessage.error(response.msg || '获取用户列表失败')
          }
        })
        .catch(() => {
          ElMessage.error('获取用户列表失败')
        })
    }
    
    // 搜索
    const handleSearch = () => {
      pagination.currentPage = 1
      fetchUserList()
    }
    
    // 重置
    const handleReset = () => {
      searchForm.username = ''
      pagination.currentPage = 1
      fetchUserList()
    }
    
    // 添加用户
    const handleAdd = () => {
      router.push('/user/add')
    }
    
    // 编辑用户
    const handleEdit = (row) => {
      router.push(`/user/edit/${row.id}`)
    }
    
    // 重置用户密码
    const handleResetPassword = (row) => {
      ElMessageBox.confirm(`确定要将用户 "${row.username}" 的密码重置为123456吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        approvePasswordReset(row.id)
          .then(response => {
            if (response.code === 200) {
              ElMessage.success('密码重置成功')
            } else {
              ElMessage.error(response.msg || '密码重置失败')
            }
          })
          .catch(() => {
            ElMessage.error('密码重置失败')
          })
      }).catch(() => {
        // 取消操作
      })
    }
    
    // 删除用户
    const handleDelete = (row) => {
      ElMessageBox.confirm(`确定要删除用户 "${row.username}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteUser(row.id)
          .then(response => {
            if (response.code === 200) {
              ElMessage.success('删除成功')
              fetchUserList()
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
      fetchUserList()
    }
    
    const handleCurrentChange = (val) => {
      pagination.currentPage = val
      fetchUserList()
    }
    
    onMounted(() => {
      fetchUserList()
    })
    
    return {
      tableData,
      searchForm,
      pagination,
      handleSearch,
      handleReset,
      handleAdd,
      handleEdit,
      handleResetPassword,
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

.user-list {
  background-color: #fff;
  padding: 20px;
  border-radius: 4px;
}
</style>