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
        label-width="120px"
        class="user-form"
      >
        <div class="form-row">
          <el-form-item label="用户名" prop="username" class="form-item">
            <el-input 
              v-model="form.username" 
              placeholder="请输入用户名" 
              size="large"
              class="form-input"
            />
          </el-form-item>
          
          <el-form-item label="密码" prop="password" class="form-item">
            <el-input 
              v-model="form.password" 
              type="password" 
              placeholder="留空则不修改密码" 
              size="large"
              class="form-input"
            />
          </el-form-item>
        </div>
        
        <div class="form-row">
          <el-form-item label="真实姓名" prop="realName" class="form-item">
            <el-input 
              v-model="form.realName" 
              placeholder="请输入真实姓名" 
              size="large"
              class="form-input"
            />
          </el-form-item>
          
          <el-form-item label="角色" prop="role" class="form-item">
            <el-select 
              v-model="form.role" 
              placeholder="请选择角色" 
              size="large"
              class="form-select"
            >
              <el-option label="管理员" value="admin" />
              <el-option label="普通用户" value="user" />
            </el-select>
          </el-form-item>
        </div>
        
        <div class="form-row">
          <el-form-item label="邮箱" prop="email" class="form-item">
            <el-input 
              v-model="form.email" 
              placeholder="请输入邮箱" 
              size="large"
              class="form-input"
            />
          </el-form-item>
          
          <el-form-item label="手机号" prop="phone" class="form-item">
            <el-input 
              v-model="form.phone" 
              placeholder="请输入手机号" 
              size="large"
              class="form-input"
            />
          </el-form-item>
        </div>
        
        <div class="form-actions">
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
            size="large" 
            @click="onCancel"
            class="cancel-button"
          >
            <el-icon><Close /></el-icon>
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
import { Edit, Check, Close } from '@element-plus/icons-vue'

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
      password: '',
      realName: '',
      role: '',
      email: '',
      phone: ''
    })
    
    const rules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 2, max: 20, message: '用户名长度为2-20个字符', trigger: 'blur' }
      ],
      realName: [
        { required: true, message: '请输入真实姓名', trigger: 'blur' }
      ],
      role: [
        { required: true, message: '请选择角色', trigger: 'change' }
      ],
      email: [
        { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
      ],
      phone: [
        { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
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
            // 清空密码字段，避免显示旧密码
            form.password = ''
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
          // 如果密码为空，则不更新密码
          const updateData = { ...form }
          if (!updateData.password) {
            delete updateData.password
          }
          
          updateUser(updateData)
            .then(response => {
              if (response.code === 200) {
                ElMessage.success('更新成功')
                router.push('/users')
              } else {
                ElMessage.error(response.msg || '更新失败')
              }
            })
            .catch(() => {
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
      onCancel,
      Edit,
      Check,
      Close
    }
  }
}
</script>

<style scoped>
.user-edit {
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

.user-form {
  padding: var(--spacing-xl);
}

.form-row {
  display: flex;
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-lg);
  flex-wrap: wrap;
}

.form-item {
  flex: 1;
  min-width: 250px;
}

.form-input,
.form-select {
  width: 100%;
  transition: var(--transition-all);
  border-radius: var(--border-radius-md);
}

.form-input:focus,
.form-select:focus {
  box-shadow: 0 0 0 2px rgba(0, 174, 66, 0.2);
}

.form-actions {
  display: flex;
  gap: var(--spacing-md);
  margin-top: var(--spacing-xl);
  padding-top: var(--spacing-lg);
  border-top: 1px solid var(--border-color);
}

.submit-button,
.cancel-button {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  padding: 0 var(--spacing-lg);
}

@media (max-width: 768px) {
  .form-row {
    flex-direction: column;
  }
  
  .form-item {
    min-width: 100%;
  }
  
  .form-actions {
    flex-direction: column;
  }
  
  .submit-button,
  .cancel-button {
    width: 100%;
    justify-content: center;
  }
}
</style>