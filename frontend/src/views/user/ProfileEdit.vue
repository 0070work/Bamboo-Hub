<template>
  <div class="profile-edit">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>个人资料</span>
        </div>
      </template>
      
      <el-form 
        ref="formRef" 
        :model="form" 
        :rules="rules" 
        label-width="120px"
        style="max-width: 600px;"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" disabled />
        </el-form-item>
        
        <el-form-item label="当前密码" prop="currentPassword">
          <el-input v-model="form.currentPassword" type="password" placeholder="请输入当前密码" />
        </el-form-item>
        
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="form.newPassword" type="password" placeholder="留空则不修改密码" />
        </el-form-item>
        
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" placeholder="再次输入新密码" />
        </el-form-item>
        
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" />
        </el-form-item>
        
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" />
        </el-form-item>
        
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="onSubmit" :loading="loading">更新资料</el-button>
          <el-button @click="onCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { updateUser } from '@/api/user'

export default {
  name: 'ProfileEditView',
  setup() {
    const router = useRouter()
    const formRef = ref(null)
    const loading = ref(false)
    
    const form = reactive({
      id: null,
      username: '',
      currentPassword: '',
      newPassword: '',
      confirmPassword: '',
      realName: '',
      email: '',
      phone: ''
    })
    
    const validateConfirmPassword = (rule, value, callback) => {
      if (form.newPassword && !value) {
        callback(new Error('请确认新密码'))
      } else if (form.newPassword && value !== form.newPassword) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }
    
    const rules = {
      currentPassword: [
        { required: true, message: '请输入当前密码', trigger: 'blur' }
      ],
      realName: [
        { required: true, message: '请输入真实姓名', trigger: 'blur' }
      ],
      newPassword: [
        { min: 6, message: '密码长度至少6位', trigger: 'blur' }
      ],
      confirmPassword: [
        { validator: validateConfirmPassword, trigger: 'blur' }
      ],
      email: [
        { type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] }
      ]
    }
    
    // 获取当前用户信息
    const fetchCurrentUser = () => {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        const user = JSON.parse(userStr)
        form.id = user.id
        form.username = user.username
        form.realName = user.realName || ''
        form.email = user.email || ''
        form.phone = user.phone || ''
      } else {
        ElMessage.error('未登录')
        router.push('/login')
      }
    }
    
    const onSubmit = () => {
      formRef.value.validate((valid) => {
        if (valid) {
          loading.value = true
          
          // 构造更新数据
          const updateData = {
            id: form.id,
            realName: form.realName,
            email: form.email,
            phone: form.phone
          }
          
          // 如果填写了新密码，则添加到更新数据中
          if (form.newPassword) {
            updateData.currentPassword = form.currentPassword
            updateData.newPassword = form.newPassword
          }
          
          // 调用更新接口
          updateUser(updateData)
            .then(response => {
              if (response.code === 200) {
                ElMessage.success('更新成功')
                
                // 更新本地存储的用户信息
                const userStr = localStorage.getItem('user')
                if (userStr) {
                  const user = JSON.parse(userStr)
                  user.realName = form.realName
                  user.email = form.email
                  user.phone = form.phone
                  localStorage.setItem('user', JSON.stringify(user))
                }
                
                // 清空密码字段
                form.currentPassword = ''
                form.newPassword = ''
                form.confirmPassword = ''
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
      router.go(-1)
    }
    
    onMounted(() => {
      fetchCurrentUser()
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
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.profile-edit {
  background-color: #fff;
  padding: 20px;
  border-radius: 4px;
}
</style>