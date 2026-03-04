<template>
  <div class="user-list">
    <h1 class="page-title">
      <el-icon><User /></el-icon>
      <span>用户管理</span>
    </h1>
    
    <el-card class="user-card">
      <!-- 功能区 -->
      <div class="function-section mb-24">
        <div class="function-container">
          <el-input 
            v-model="searchForm.keyword" 
            placeholder="搜索用户名、真实姓名、邮箱" 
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
          <el-dropdown class="export-dropdown">
            <el-button type="primary" size="large" class="export-button">
              <el-icon><Download /></el-icon>
              <span>导出Excel</span>
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleExport()">全部导出</el-dropdown-item>
                <el-dropdown-item @click="showExportDialog()">按日期导出</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-button 
            type="primary" 
            size="large" 
            @click="handleAdd"
            class="add-user-button"
          >
            <el-icon><Plus /></el-icon>
            <span>添加用户</span>
          </el-button>
          <el-button 
            type="warning" 
            size="large"
            @click="showResetPasswordDialog"
            class="reset-password-button"
          >
            <el-icon><Key /></el-icon>
            <span>重置密码</span>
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
              <!-- 用户名 -->
              <el-form-item label="用户名" class="sidebar-filter-item">
                <el-input v-model="searchForm.username" placeholder="请输入用户名" size="small" />
              </el-form-item>
              
              <!-- 真实姓名 -->
              <el-form-item label="真实姓名" class="sidebar-filter-item">
                <el-input v-model="searchForm.realName" placeholder="请输入真实姓名" size="small" />
              </el-form-item>
              
              <!-- 角色 -->
              <el-form-item label="角色" class="sidebar-filter-item">
                <el-select v-model="searchForm.role" placeholder="请选择角色" clearable size="small">
                  <el-option label="管理员" value="admin" />
                  <el-option label="普通用户" value="user" />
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
      
      <!-- 表格数据 -->
      <el-table 
        :data="tableData" 
        style="width: 100%"
        stripe
        :row-class-name="tableRowClassName"
        class="user-table"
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
        <el-table-column label="操作" width="280" fixed="right">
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
          style="width: 100%;"
          @change="onStartDateChange"
        />
      </el-form-item>
      <el-form-item label="时间范围">
        <el-radio-group v-model="exportDateRange.rangeType" @change="onRangeTypeChange" class="range-group">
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
          style="width: 100%;"
        />
      </el-form-item>
      <el-form-item label="结束日期" v-else>
        <el-input
          v-model="computedEndDate"
          readonly
          placeholder="自动计算的结束日期"
          size="large"
          style="width: 100%;"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer gap-12">
        <el-button size="large" @click="closeExportDialog">取消</el-button>
        <el-button type="primary" size="large" @click="confirmExportByDate">确定</el-button>
      </div>
    </template>
  </el-dialog>
  
  <!-- 重置密码对话框 -->
  <el-dialog 
    v-model="resetPasswordDialogVisible" 
    title="重置密码" 
    width="500px" 
    :before-close="closeResetPasswordDialog"
    class="reset-password-dialog"
  >
    <el-form :model="resetPasswordForm" class="reset-password-form">
      <el-form-item label="选择用户">
        <el-select v-model="resetPasswordForm.userId" placeholder="请选择用户" style="width: 100%">
          <el-option 
            v-for="user in tableData" 
            :key="user.id" 
            :label="user.username + ' (' + user.realName + ')'" 
            :value="user.id" 
          />
        </el-select>
      </el-form-item>
      <el-form-item label="重置密码为">
        <el-input v-model="resetPasswordForm.newPassword" type="password" placeholder="请输入新密码" style="width: 100%" />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer gap-12">
        <el-button size="large" @click="closeResetPasswordDialog">取消</el-button>
        <el-button type="primary" size="large" @click="confirmResetPassword">确定</el-button>
      </div>
    </template>
  </el-dialog>
</div>
</template>

<script>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserList, deleteUser, requestPasswordReset, getPendingResetRequests, approvePasswordReset } from '@/api/user'
import { exportExcelWithHeaders } from '@/utils/exportExcel'

export default {
  name: 'UserListView',
  setup() {
    const router = useRouter()
    const tableData = ref([])
    
    const searchForm = reactive({
      keyword: '',
      username: '',
      realName: '',
      role: ''
    })
    
    const showAdvancedFilter = ref(false)
    
    // 监听筛选面板状态变化，控制左侧导航栏显示/隐藏
    watch(showAdvancedFilter, (newValue) => {
      const homeElement = document.querySelector('.sidebar-container')
      if (homeElement) {
        if (newValue) {
          homeElement.style.display = 'none'
          // 同时调整主内容区域的margin-left
          const mainElement = document.querySelector('.el-main')
          if (mainElement) {
            mainElement.style.marginLeft = '0'
          }
        } else {
          homeElement.style.display = 'block'
          // 恢复主内容区域的margin-left
          const mainElement = document.querySelector('.el-main')
          if (mainElement) {
            mainElement.style.marginLeft = '200px'
          }
        }
      }
    })
    
    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })
    
    // 表格行样式
    const tableRowClassName = () => {
      return '';
    };
    
    // 响应式变量用于日期筛选
    const exportDateRange = ref({
      startDate: '',
      endDate: '',
      // 默认为自定义
      rangeType: 'custom'
    });
    
    // 计算得出的结束日期
    const computedEndDate = ref('');
    
    const exportDialogVisible = ref(false);
    
    // 重置密码相关
    const resetPasswordDialogVisible = ref(false);
    const resetPasswordForm = reactive({
      userId: '',
      newPassword: '123456'
    });
    
    // 获取用户列表
    const fetchUserList = () => {
      const params = {
        page: pagination.currentPage,
        limit: pagination.pageSize,
        keyword: searchForm.keyword || undefined,
        username: searchForm.username || undefined,
        realName: searchForm.realName || undefined,
        role: searchForm.role || undefined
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
      searchForm.keyword = ''
      searchForm.username = ''
      searchForm.realName = ''
      searchForm.role = ''
      pagination.currentPage = 1
      fetchUserList()
    }
    
    // 重置筛选（只重置筛选条件，不重置关键词）
    const resetFilter = () => {
      searchForm.username = ''
      searchForm.realName = ''
      searchForm.role = ''
      pagination.currentPage = 1
      fetchUserList()
    }
    
    // 应用筛选
    const applyFilter = () => {
      showAdvancedFilter.value = false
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
    
    // 删除用户
    const handleDelete = (row) => {
      ElMessageBox.confirm(`确定要删除用户 "${row.username}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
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
        'username': '用户名',
        'realName': '真实姓名',
        'role': '角色',
        'email': '邮箱',
        'phone': '手机号',
        'createTime': '创建时间'
      };
      
      // 转换数据格式以匹配表头
      const exportData = tableData.value.map(item => {
        return {
          ...item,
          role: item.role === 'admin' ? '管理员' : '普通用户',
          createTime: item.createTime ? item.createTime.replace('T', ' ') : ''
        };
      });
      
      // 如果指定了日期范围，则使用它
      const range = dateRange || exportDateRange.value;
      exportExcelWithHeaders(exportData, '用户列表', headers, 'Sheet1', range);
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
      exportDateRange.value = { startDate: '', endDate: '', rangeType: 'custom' };
      computedEndDate.value = '';
    };
    
    // 显示重置密码对话框
    const showResetPasswordDialog = () => {
      resetPasswordForm.userId = '';
      resetPasswordForm.newPassword = '123456';
      resetPasswordDialogVisible.value = true;
    };
    
    // 关闭重置密码对话框
    const closeResetPasswordDialog = () => {
      resetPasswordDialogVisible.value = false;
    };
    
    // 确认重置密码
    const confirmResetPassword = () => {
      if (!resetPasswordForm.userId) {
        ElMessage.warning('请选择用户');
        return;
      }
      
      if (!resetPasswordForm.newPassword) {
        ElMessage.warning('请输入新密码');
        return;
      }
      
      // 查找选中的用户
      const selectedUser = tableData.value.find(user => user.id === resetPasswordForm.userId);
      if (!selectedUser) {
        ElMessage.error('用户不存在');
        return;
      }
      
      ElMessageBox.confirm(`确定要将用户 "${selectedUser.username}" 的密码重置为 "${resetPasswordForm.newPassword}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }).then(() => {
        // 先创建密码重置申请
        requestPasswordReset({
          username: selectedUser.username,
          email: selectedUser.email,
          phone: selectedUser.phone
        }).then(createResponse => {
          if (createResponse.code === 200) {
            // 获取待审批的重置申请列表
            getPendingResetRequests().then(listResponse => {
              if (listResponse.code === 200) {
                // 查找刚创建的申请
                const resetRequest = listResponse.data.find(req => req.userId === selectedUser.id && req.status === 'pending');
                if (resetRequest) {
                  // 批准该申请
                  approvePasswordReset(resetRequest.id, {
                    // 假设当前管理员ID为1
                    approverId: 1
                  }).then(approveResponse => {
                    if (approveResponse.code === 200) {
                      ElMessage.success('密码重置成功');
                      resetPasswordDialogVisible.value = false;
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
    };
    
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
      showAdvancedFilter,
      exportDateRange,
      exportDialogVisible,
      computedEndDate,
      resetPasswordDialogVisible,
      resetPasswordForm,
      tableRowClassName,
      handleSearch,
      handleReset,
      resetFilter,
      applyFilter,
      handleExport,
      showExportDialog,
      confirmExportByDate,
      closeExportDialog,
      showResetPasswordDialog,
      closeResetPasswordDialog,
      confirmResetPassword,
      onStartDateChange,
      onRangeTypeChange,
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

.function-section {
  background-color: var(--bg-card);
  padding: var(--spacing-lg);
  border-radius: var(--border-radius-md);
  margin-bottom: var(--spacing-lg);
}

.function-container {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

/* 移除所有按钮的左右边距，统一使用gap控制间距 */
.search-button,
.filter-button,
.reset-filter-button,
.export-dropdown,
.add-user-button,
.reset-password-button {
  margin-left: 0;
  margin-right: 0;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .function-container {
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
  }
  
  .search-input {
    width: 100%;
  }
  
  .search-button,
  .filter-button,
  .reset-filter-button,
  .export-dropdown,
  .add-user-button,
  .reset-password-button {
    margin-top: 0;
  }
}

.search-input {
  width: 50%;
  min-width: 300px;
  border-radius: var(--border-radius-md) 0 0 var(--border-radius-md);
}

.search-input .el-input__inner:focus {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(13, 148, 136, 0.1);
}

.search-button {
  border-radius: 0 var(--border-radius-md) var(--border-radius-md) 0;
  box-shadow: none;
}

.filter-button {
  border-radius: var(--border-radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 40px;
  box-shadow: none;
}

.reset-filter-button {
  border-radius: var(--border-radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 40px;
  box-shadow: none;
  background-color: var(--danger-color) !important;
  border-color: var(--danger-color) !important;
  color: white !important;
}

.reset-filter-button:hover {
  background-color: var(--danger-hover) !important;
  border-color: var(--danger-hover) !important;
  color: white !important;
  border-color: var(--danger-color) !important;
  color: white !important;
}

.export-dropdown {
  /* 使用function-container的gap控制间距 */
}

.export-button {
  border-radius: var(--border-radius-md);
  box-shadow: none;
}

.add-user-button {
  border-radius: var(--border-radius-md);
  box-shadow: none;
  /* 使用function-container的gap控制间距 */
}

.reset-password-button {
  border-radius: var(--border-radius-md);
  box-shadow: none;
  /* 使用function-container的gap控制间距 */
}

/* 统一所有按钮的基础样式 */
.search-button,
.filter-button,
.reset-filter-button,
.export-button,
.add-user-button,
.reset-password-button {
  transition: all 0.3s ease;
}

.search-button:hover,
.filter-button:hover,
.reset-filter-button:hover,
.export-button:hover,
.add-user-button:hover,
.reset-password-button:hover {
  transform: translateY(-1px);
}

.filter-button:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
}

/* 右侧筛选面板 */
.filter-sidebar {
  position: fixed;
  top: 0;
  right: -300px;
  width: 300px;
  height: 100vh;
  background-color: #ffffff;
  border-left: 1px solid #ebeef5;
  box-shadow: -2px 0 10px rgba(0, 0, 0, 0.1);
  transition: right 0.3s ease;
  z-index: 9999;
  display: flex;
  flex-direction: column;
}

.filter-sidebar.active {
  right: 0;
}

.filter-sidebar-header {
  padding: 20px;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #f5f7fa;
}

.filter-sidebar-title {
  margin: 0;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.close-button {
  padding: 4px;
  margin-right: -8px;
}

.filter-sidebar-content {
  padding: 20px;
  flex: 1;
  overflow-y: auto;
}

.sidebar-filter-form {
  width: 100%;
}

.sidebar-filter-item {
  margin-bottom: 16px;
}

.filter-sidebar-footer {
  padding: 20px;
  border-top: 1px solid #ebeef5;
  display: flex;
  gap: 10px;
  justify-content: space-between;
  background-color: #f5f7fa;
}

.filter-sidebar-footer .el-button {
  width: 120px;
  height: 36px;
  font-size: 14px;
}

.filter-sidebar-footer .reset-filter-btn {
  background-color: var(--danger-color) !important;
  border-color: var(--danger-color) !important;
  color: white !important;
}

.filter-sidebar-footer .reset-filter-btn:hover {
  background-color: var(--danger-hover) !important;
  border-color: var(--danger-hover) !important;
  color: white !important;
}

/* 遮罩层 */
.filter-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.3);
  z-index: 9998;
  transition: opacity 0.3s ease;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .filter-sidebar {
    width: 280px;
    right: -280px;
  }
}

/* 确保主内容区域不会被侧边栏遮挡 */
.user-card {
  position: relative;
  z-index: 1;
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

.table-actions {
  display: flex;
  gap: var(--spacing-xs);
  flex-wrap: wrap;
}

.edit-button,
.reset-button,
.delete-button {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  transition: var(--transition-all);
  border-radius: var(--border-radius-md);
  padding: 6px 12px;
  font-size: 14px;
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

/* 导出对话框样式 */
.export-dialog .el-dialog__header {
  background-color: var(--background-light);
  border-bottom: 1px solid var(--border-color);
}

.export-dialog .el-dialog__title {
  font-weight: 600;
  color: var(--text-primary);
}

.range-group {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-top: 8px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .function-container {
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
  }
  
  .search-input {
    width: 100%;
  }
  
  .search-button,
  .filter-button,
  .reset-filter-button,
  .export-dropdown,
  .add-user-button,
  .reset-password-button {
    margin-top: 0;
  }
  
  .action-section {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
  }
  
  .action-buttons {
    justify-content: flex-start;
  }
}

@media (max-width: 768px) {
  .user-list {
    padding: 16px;
  }
  
  .search-section {
    padding: 16px;
  }
  
  .range-group {
    flex-direction: column;
    gap: 8px;
  }
  
  .action-buttons {
    flex-direction: column;
  }
  
  .add-button {
    width: 100%;
    justify-content: center;
  }
  
  .el-table {
    font-size: 13px;
  }
  
  .el-table th,
  .el-table td {
    padding: 10px 8px;
  }
  
  .table-actions {
    flex-direction: column;
    gap: 4px;
  }
  
  .edit-button,
  .reset-button,
  .delete-button {
    justify-content: center;
  }
  
  .pagination-section {
    justify-content: center;
  }
  
  .function-container {
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
  }
  
  .search-input {
    width: 100%;
  }
  
  .search-button,
  .filter-button,
  .reset-filter-button,
  .export-dropdown,
  .add-user-button,
  .reset-password-button {
    margin-top: 0;
  }
}
</style>