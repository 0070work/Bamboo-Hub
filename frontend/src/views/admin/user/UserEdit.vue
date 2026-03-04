<template>
  <div class="user-edit">
    <div class="page-title">
      <el-icon><Edit /></el-icon>
      <span>编辑用户</span>
    </div>
    
    <el-card class="user-card">
      <el-form 
        ref="formRef" 
        :model="form" 
        :rules="rules" 
        class="user-form"
      >
        <div class="form-grid">
          <el-form-item label="用户名" prop="username" class="form-item">
            <el-input v-model="form.username" placeholder="请输入用户名" size="large" disabled />
          </el-form-item>
          
          <el-form-item label="真实姓名" prop="realName" class="form-item">
            <el-input v-model="form.realName" placeholder="请输入真实姓名" size="large" />
          </el-form-item>
          
          <el-form-item label="邮箱" prop="email" class="form-item">
            <el-input v-model="form.email" type="email" placeholder="请输入邮箱" size="large" />
          </el-form-item>
          
          <el-form-item label="手机号" prop="phone" class="form-item">
            <el-input v-model="form.phone" placeholder="请输入手机号" size="large" />
          </el-form-item>
          
          <el-form-item label="角色" prop="role" class="form-item">
            <el-select v-model="form.role" placeholder="请选择角色" size="large" style="width: 100%">
              <el-option label="管理员" value="admin" />
              <el-option label="普通用户" value="user" />
            </el-select>
          </el-form-item>
        </div>
        
        <div class="form-actions gap-16">
          <el-button 
            type="primary" 
            size="large" 
            @click="onSubmit" 
            :loading="loading"
            class="submit-button"
          >
            <el-icon><Check /></el-icon>
            <span>更新</span>
          </el-button>
          <el-button 
            type="danger" 
            size="large" 
            @click="onCancel"
            class="cancel-button"
          >
            <el-icon><ArrowLeft /></el-icon>
            <span>取消</span>
          </el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'

import { getUserById, updateUser } from '@/api/user'

export default {
  name: 'UserEditView',
  props: ['id'],
  setup(props) {
    const router = useRouter()
    const route = useRoute()
    const formRef = ref(null)
    const loading = ref(false)
    
    const form = reactive({
      id: null,
      username: '',
      realName: '',
      email: '',
      phone: '',
      role: 'user'
    })
    
    const rules = {
      realName: [
        { required: true, message: '请输入真实姓名', trigger: 'blur' }
      ],
      email: [
        { required: true, message: '请输入邮箱', trigger: 'blur' },
        { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
      ],
      phone: [
        { required: true, message: '请输入手机号', trigger: 'blur' },
        { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
      ],
      role: [
        { required: true, message: '请选择角色', trigger: 'change' }
      ]
    }
    
    // 获取用户详情
    const fetchUserDetail = () => {
      const userId = props.id || route.params.id
      if (!userId) {
        ElMessage.error('参数错误')
        router.push('/users')
        return
      }
      
      getUserById(userId)
        .then(response => {
          if (response.code === 200 && response.data) {
            Object.assign(form, response.data)
          } else {
            ElMessage.error(response.msg || '获取用户信息失败')
            router.push('/users')
          }
        })
        .catch(() => {
          ElMessage.error('获取用户信息失败')
          router.push('/users')
        })
    }
    
    const onSubmit = () => {
      formRef.value.validate((valid) => {
        if (valid) {
          loading.value = true
          updateUser(form)
            .then(response => {
              if (response.code === 200) {
                ElMessage.success('更新成功')
                router.push('/user')
              } else {
                ElMessage.error(response.msg || '更新失败')
              }
            })
            .catch((error) => {
              console.error('更新失败:', error)
              ElMessage.error('更新失败')
            })
            .finally(() => {
              loading.value = false
            })
        }
      })
    }
    
    const onCancel = () => {
      router.push('/users')
    }
    
    onMounted(() => {
      fetchUserDetail()
    })
    
    return {
      formRef,
      form,
      rules,
      loading,
      onSubmit,
      onCancel
    }
  }
}
</script>

<style scoped>
.user-edit {
  padding: 24px;
  min-height: calc(100vh - 120px);
}

.user-card {
  border-radius: calc(var(--border-radius) + 4px);
  overflow: hidden;
}

/* 表单样式 */
.user-form {
  padding: 0 24px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
  margin-bottom: 32px;
}

.form-item {
  display: flex;
  flex-direction: column;
}

.form-item.full-width {
  grid-column: 1 / -1;
}

.user-form .el-form-item {
  margin-bottom: 0;
}

.user-form .el-form-item__label {
  font-weight: 500;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.user-form .el-input__inner,
.user-form .el-select {
  border-radius: var(--border-radius);
  transition: var(--transition);
}

.user-form .el-input__inner:focus,
.user-form .el-select.is-focus .el-input__inner {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(13, 148, 136, 0.1);
}

/* 表单操作按钮样式 */
.form-actions {
  display: flex;
  justify-content: flex-start;
  align-items: center;
  padding: 24px;
  background-color: var(--background-light);
  border-top: 1px solid var(--border-color);
  margin-top: 24px;
}

.submit-button,
.cancel-button {
  display: flex;
  align-items: center;
  gap: 8px;
  transition: var(--transition);
  padding: 12px 24px;
}

.submit-button:hover,
.cancel-button:hover {
  transform: translateY(-1px);
  box-shadow: var(--card-shadow);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .user-edit {
    padding: 16px;
    min-height: calc(100vh - 100px);
  }
  
  .user-form {
    padding: 0 16px;
  }
  
  .form-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .form-actions {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
    padding: 16px;
  }
  
  .submit-button,
  .cancel-button {
    width: 100%;
    justify-content: center;
  }
}
</style>