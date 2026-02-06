<template>
  <div class="user-add">
    <div class="page-title">
      <el-icon><UserFilled /></el-icon>
      <span>添加用户</span>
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
              placeholder="请输入密码" 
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
            <span>提交</span>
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
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { addUser } from '@/api/user'
import { UserFilled, Check, Close } from '@element-plus/icons-vue'

export default {
  name: 'UserAddView',
  setup() {
    const router = useRouter()
    const formRef = ref(null)
    const loading = ref(false)
    
    const form = reactive({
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
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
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
    
    const onSubmit = () => {
      formRef.value.validate((valid) => {
        if (valid) {
          loading.value = true
          addUser(form)
            .then(response => {
              if (response.code === 200) {
                ElMessage.success('添加成功')
                router.push('/users')
              } else {
                ElMessage.error(response.msg || '添加失败')
              }
            })
            .catch(() => {
              ElMessage.error('添加失败')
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
    
    return {
      formRef,
      form,
      rules,
      loading,
      onSubmit,
      onCancel,
      UserFilled,
      Check,
      Close
    }
  }
}
</script>

<style scoped>
.user-add {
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