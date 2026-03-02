<template>
  <div class="user-list">
    <h1 class="page-title">
      <el-icon><User /></el-icon>
      <span>用户管理</span>
    </h1>
    
    <el-card class="user-card">
      <!-- 搜索条件 -->
      <div class="search-section mb-24">
        <el-form :model="searchForm" class="search-form">
          <div class="search-row gap-16">
            <el-form-item label="用户名" class="search-item">
              <el-input v-model="searchForm.username" placeholder="请输入用户名" size="large" />
            </el-form-item>
            <div class="search-actions gap-12">
              <el-button type="primary" size="large" @click="handleSearch">
                <el-icon><Search /></el-icon>
                <span>搜索</span>
              </el-button>
              <el-button size="large" @click="handleReset">
                <el-icon><Refresh /></el-icon>
                <span>重置</span>
              </el-button>
            </div>
            <div class="export-section">
              <el-button type="success" size="large" class="export-button">
                <el-icon><Download /></el-icon>
                <span>导出Excel</span>
              </el-button>
            </div>
          </div>
        </el-form>
      </div>
      
      <!-- 操作按钮 -->
      <div class="action-section mb-24 flex-between">
        <div class="total-count">
          共 <span class="text-primary">{{ pagination.total }}</span> 条记录
        </div>
        <div class="action-buttons">
          <el-button type="primary" size="large" @click="handleAdd" class="add-button">
            <el-icon><Plus /></el-icon>
            <span>添加用户</span>
          </el-button>
        </div>
      </div>
      
      <!-- 表格数据 -->
      <el-table 
        :data="tableData" 
        style="width: 100%"
        stripe
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="realName" label="真实姓名" min-width="120" />
        <el-table-column prop="role" label="角色" min-width="100">
          <template #default="scope">
            <el-tag :type="scope.row.role === 'admin' ? 'primary' : 'success'" size="small">
              {{ scope.row.role === 'admin' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="150" />
        <el-table-column prop="phone" label="手机号" min-width="120" />
        <el-table-column prop="createTime" label="创建时间" width="200">
          <template #default="scope">
            {{ scope.row.createTime ? scope.row.createTime.replace('T', ' ') : '' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="scope">
            <div class="table-actions gap-8">
              <el-button 
                size="small" 
                type="primary" 
                link 
                @click="handleEdit(scope.row)"
                class="edit-button"
              >
                <el-icon><Edit /></el-icon>
                <span>编辑</span>
              </el-button>
              <el-button 
                size="small" 
                type="warning" 
                link 
                @click="handleResetPassword(scope.row)"
                class="reset-button"
              >
                <el-icon><Key /></el-icon>
                <span>重置密码</span>
              </el-button>
              <el-button 
                size="small" 
                type="danger" 
                link 
                @click="handleDelete(scope.row)"
                class="delete-button"
              >
                <el-icon><Delete /></el-icon>
                <span>删除</span>
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-section mt-24">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          class="user-pagination"
        />
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserList, deleteUser, requestPasswordReset, getPendingResetRequests, approvePasswordReset } from '@/api/user'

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
        // 先创建密码重置申请
        requestPasswordReset({
          username: row.username,
          email: row.email,
          phone: row.phone
        }).then(createResponse => {
          if (createResponse.code === 200) {
            // 获取待审批的重置申请列表
            getPendingResetRequests().then(listResponse => {
              if (listResponse.code === 200) {
                // 查找刚创建的申请
                const resetRequest = listResponse.data.find(req => req.userId === row.id && req.status === 'pending');
                if (resetRequest) {
                  // 批准该申请
                  approvePasswordReset(resetRequest.id, {
                    // 假设当前管理员ID为1
                    approverId: 1
                  }).then(approveResponse => {
                    if (approveResponse.code === 200) {
                      ElMessage.success('密码重置成功');
                    } else {
                      ElMessage.error(approveResponse.msg || '密码重置失败');
                    }
                  }).catch(() => {
                    ElMessage.error('密码重置失败');
                  });
                } else {
                  ElMessage.error('未找到密码重置申请');
                }
              } else {
                ElMessage.error('获取重置申请列表失败');
              }
            }).catch(() => {
              ElMessage.error('获取重置申请列表失败');
            });
          } else {
            ElMessage.error(createResponse.msg || '创建重置申请失败');
          }
        }).catch(() => {
          ElMessage.error('创建重置申请失败');
        });
      }).catch(() => {
        // 取消操作
      });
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
.user-list {
  background-color: var(--bg-color);
  padding: var(--page-padding);
  min-height: 100vh;
}

.page-title {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  font-size: var(--text-xl);
  font-weight: var(--font-bold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-lg);
  padding-bottom: var(--spacing-md);
  border-bottom: 1px solid var(--border-color);
}

.user-card {
  border-radius: var(--border-radius-lg);
  box-shadow: var(--box-shadow-sm);
  border: none;
  overflow: hidden;
  transition: var(--transition-all);
}

.user-card:hover {
  box-shadow: var(--box-shadow-md);
}

.search-section {
  background-color: var(--bg-card);
  padding: var(--spacing-lg);
  border-radius: var(--border-radius-md);
  margin-bottom: var(--spacing-lg);
}

.search-form {
  width: 100%;
}

.search-row {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  flex-wrap: wrap;
  justify-content: space-between;
}

.export-section {
  display: flex;
  align-items: center;
}

.search-item {
  flex: 1;
  min-width: 200px;
}

.search-actions {
  display: flex;
  gap: var(--spacing-sm);
}

.action-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-lg);
  padding: 0 var(--spacing-lg);
}

.total-count {
  font-size: var(--text-sm);
  color: var(--text-secondary);
}

.total-count .text-primary {
  color: var(--primary-color);
  font-weight: var(--font-semibold);
}

.action-buttons {
  display: flex;
  gap: var(--spacing-sm);
}

.add-button {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
}

.table-actions {
  display: flex;
  gap: var(--spacing-xs);
}

.edit-button,
.reset-button,
.delete-button {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  transition: var(--transition-all);
}

.edit-button:hover {
  color: var(--primary-color);
}

.reset-button:hover {
  color: var(--warning-color);
}

.delete-button:hover {
  color: var(--danger-color);
}

.pagination-section {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-top: var(--spacing-lg);
  padding: var(--spacing-lg);
  background-color: var(--bg-card);
  border-top: 1px solid var(--border-color);
}

.user-pagination {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

@media (max-width: 768px) {
  .search-row {
    flex-direction: column;
    align-items: stretch;
  }
  
  .action-section {
    flex-direction: column;
    align-items: stretch;
    gap: var(--spacing-md);
  }
  
  .pagination-section {
    justify-content: center;
  }
}
</style>