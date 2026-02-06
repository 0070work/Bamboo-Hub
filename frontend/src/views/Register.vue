<template>
  <div class="register-container">
    <div class="register-wrapper">
      <!-- 左侧展示区域 -->
      <div class="register-left">
        <div class="left-content">
          <h1>3D打印材料管理系统</h1>
          <p class="subtitle">创建新账户，开始管理您的3D打印材料</p>
          <div class="image-placeholder">
            <img src="@/assets/images/login-illustration.png" alt="3D Printing" class="illustration-image" />
          </div>
        </div>
      </div>
      
      <!-- 右侧注册表单 -->
      <div class="register-right">
        <div class="register-box">
          <div class="register-header">
            <h2>用户注册</h2>
            <p class="subtitle">请填写以下信息完成注册</p>
          </div>
          
          <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules" class="register-form">
            <el-form-item prop="username">
              <el-input 
                v-model="registerForm.username" 
                placeholder="请输入用户名"
                size="large"
                class="register-input"
              >
                <template #prefix>
                  <el-icon><User /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item prop="password">
              <el-input 
                v-model="registerForm.password" 
                type="password"
                placeholder="请输入密码"
                show-password
                size="large"
                class="register-input"
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item prop="realName">
              <el-input 
                v-model="registerForm.realName" 
                placeholder="请输入真实姓名"
                size="large"
                class="register-input"
              >
                <template #prefix>
                  <el-icon><UserFilled /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item prop="email">
              <el-input 
                v-model="registerForm.email" 
                placeholder="请输入邮箱"
                size="large"
                class="register-input"
              >
                <template #prefix>
                  <el-icon><Message /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item prop="phone">
              <el-input 
                v-model="registerForm.phone" 
                placeholder="请输入手机号"
                size="large"
                class="register-input"
              >
                <template #prefix>
                  <el-icon><Phone /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item>
              <el-button 
                type="primary" 
                size="large"
                class="register-button"
                @click="handleRegister"
                :loading="loading"
              >
                注册
              </el-button>
            </el-form-item>
            
            <el-form-item>
              <el-button 
                type="default" 
                size="large"
                class="login-button"
                @click="goToLogin"
              >
                返回登录
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '@/api/user'

export default {
  name: 'RegisterView',
  setup() {
    const router = useRouter()
    const registerFormRef = ref(null)
    const loading = ref(false)
    
    const registerForm = reactive({
      username: '',
      password: '',
      realName: '',
      email: '',
      phone: ''
    })
    
    const registerRules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' }
      ],
      realName: [
        { required: true, message: '请输入真实姓名', trigger: 'blur' }
      ],
      email: [
        { required: true, message: '请输入邮箱', trigger: 'blur' },
        { type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] }
      ],
      phone: [
        { required: true, message: '请输入手机号', trigger: 'blur' }
      ]
    }
    
    const handleRegister = () => {
      registerFormRef.value.validate((valid) => {
        if (valid) {
          loading.value = true
          register(registerForm)
            .then(response => {
              if (response.code === 200) {
                ElMessage.success('注册成功')
                router.push('/login')
              } else {
                ElMessage.error(response.msg || '注册失败')
              }
            })
            .catch(() => {
              ElMessage.error('注册失败')
            })
            .finally(() => {
              loading.value = false
            })
        }
      })
    }
    
    const goToLogin = () => {
      router.push('/login')
    }
    
    return {
      registerFormRef,
      registerForm,
      registerRules,
      loading,
      handleRegister,
      goToLogin
    }
  }
}
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background-color: var(--background-light);
  overflow: hidden;
}

.register-wrapper {
  display: flex;
  width: 100%;
  max-width: 1200px;
  height: 600px;
  box-shadow: var(--card-shadow-hover);
  border: 1px solid var(--border-color);
  border-radius: calc(var(--border-radius) + 4px);
  overflow: hidden;
  position: relative;
  animation: fadeIn 0.5s ease-out forwards;
}

@keyframes fadeIn {
  0% {
    opacity: 0;
    transform: translateY(20px);
  }
  100% {
    opacity: 1;
    transform: translateY(0);
  }
}

.register-left {
  flex: 1;
  background-color: var(--primary-color);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  padding: 40px;
  transform: translateX(-100%);
  animation: slideInLeft 0.8s ease-out forwards;
}

@keyframes slideInLeft {
  0% {
    transform: translateX(-100%);
  }
  100% {
    transform: translateX(0);
  }
}

.left-content {
  text-align: center;
  max-width: 400px;
}

.left-content h1 {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 20px;
  color: white;
  line-height: 1.2;
}

.left-content .subtitle {
  font-size: 18px;
  margin-bottom: 40px;
  opacity: 0.9;
  color: white;
}

.image-placeholder {
  margin-top: 30px;
}

.illustration-image {
  max-width: 100%;
  height: auto;
  border-radius: var(--border-radius);
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.2);
}

.register-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: var(--background-white);
  padding: 40px;
}

.register-box {
  width: 100%;
  max-width: 400px;
  animation: slideInRight 0.8s ease-out forwards;
}

@keyframes slideInRight {
  0% {
    opacity: 0;
    transform: translateX(20px);
  }
  100% {
    opacity: 1;
    transform: translateX(0);
  }
}

.register-header {
  text-align: center;
  margin-bottom: 40px;
}

.register-header h2 {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0 0 8px 0;
  line-height: 1.2;
}

.register-header .subtitle {
  font-size: 16px;
  color: var(--text-secondary);
  margin: 0;
  font-weight: normal;
}

.register-form {
  margin-top: 20px;
}

.register-input {
  height: 48px;
  margin-bottom: 20px;
}

.register-button,
.login-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  margin-top: 8px;
  transition: var(--transition);
}

.register-button:hover,
.login-button:hover {
  transform: translateY(-1px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .register-wrapper {
    flex-direction: column;
    height: auto;
    min-height: 100vh;
    box-shadow: none;
    border: none;
    border-radius: 0;
  }
  
  .register-left {
    display: none;
  }
  
  .register-right {
    padding: 60px 24px;
    min-height: 100vh;
  }
  
  .register-box {
    max-width: 400px;
  }
}

@media (max-width: 480px) {
  .register-right {
    padding: 40px 16px;
  }
  
  .register-header h2 {
    font-size: 24px;
  }
  
  .register-header .subtitle {
    font-size: 14px;
  }
}
</style>