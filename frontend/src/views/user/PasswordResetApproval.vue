<template>
  <div class="password-reset-approval">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>密码重置审批</span>
        </div>
      </template>
      
      <!-- 表格数据 -->
      <el-table :data="tableData" border style="width: 100%">
        <el-table-column prop="id" label="申请ID" width="80" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="createTime" label="申请时间" width="180">
          <template #default="scope">
            {{ scope.row.createTime ? scope.row.createTime.replace('T', ' ') : '' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleApprove(scope.row)">批准</el-button>
            <el-button size="small" type="danger" @click="handleReject(scope.row)">拒绝</el-button>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPendingResetRequests, approvePasswordReset, rejectPasswordReset } from '@/api/user'

export default {
  name: 'PasswordResetApproval',
  setup() {
    const tableData = ref([])
    
    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })
    
    // 获取待审批的密码重置申请列表
    const fetchPendingRequests = () => {
      const params = {
        page: pagination.currentPage,
        limit: pagination.pageSize
      }
      
      getPendingResetRequests(params)
        .then(response => {
          if (response.code === 200) {
            tableData.value = response.data
            pagination.total = response.count
          } else {
            ElMessage.error(response.msg || '获取申请列表失败')
          }
        })
        .catch(() => {
          ElMessage.error('获取申请列表失败')
        })
    }
    
    // 批准密码重置申请
    const handleApprove = (row) => {
      ElMessageBox.confirm(`确定要将用户 "${row.username}" 的密码重置为123456吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 获取当前登录用户ID（从localStorage中获取）
        const currentUser = JSON.parse(localStorage.getItem('user') || '{}')
        const approverId = currentUser.id || 1
        
        approvePasswordReset(row.id, { approverId })
          .then(response => {
            if (response.code === 200) {
              ElMessage.success('密码重置成功')
              // 重新加载数据
              fetchPendingRequests()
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
    
    // 拒绝密码重置申请
    const handleReject = (row) => {
      ElMessageBox.confirm(`确定要拒绝用户 "${row.username}" 的密码重置申请吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 获取当前登录用户ID（从localStorage中获取）
        const currentUser = JSON.parse(localStorage.getItem('user') || '{}')
        const approverId = currentUser.id || 1
        
        rejectPasswordReset(row.id, { approverId })
          .then(response => {
            if (response.code === 200) {
              ElMessage.success('已拒绝密码重置申请')
              // 重新加载数据
              fetchPendingRequests()
            } else {
              ElMessage.error(response.msg || '拒绝申请失败')
            }
          })
          .catch(() => {
            ElMessage.error('拒绝申请失败')
          })
      }).catch(() => {
        // 取消操作
      })
    }
    
    // 分页相关
    const handleSizeChange = (val) => {
      pagination.pageSize = val
      fetchPendingRequests()
    }
    
    const handleCurrentChange = (val) => {
      pagination.currentPage = val
      fetchPendingRequests()
    }
    
    onMounted(() => {
      // 页面加载时获取待审批的密码重置申请
      fetchPendingRequests()
    })
    
    return {
      tableData,
      pagination,
      handleApprove,
      handleReject,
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

.password-reset-approval {
  background-color: #fff;
  padding: 20px;
  border-radius: 4px;
}
</style>