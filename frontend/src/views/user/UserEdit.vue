<template>
  <div class="user-edit">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>编辑用户</span>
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
          <el-input v-model="form.username" />
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="留空则不修改密码" />
        </el-form-item>
        
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" />
        </el-form-item>
        
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="管理员" value="admin" />
            <el-option label="普通用户" value="user" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" />
        </el-form-item>
        
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="onSubmit" :loading="loading">更新</el-button>
          <el-button @click="onCancel">取消</el-button>
        </el-form-item>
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
      password: '',
      realName: '',
      role: '',
      email: '',
      phone: ''
    })
    
    const rules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' }
      ],
      realName: [
        { required: true, message: '请输入真实姓名', trigger: 'blur' }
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

.user-edit {
  background-color: #fff;
  padding: 20px;
  border-radius: 4px;
}
</style>