<template>
  <div class="login-container">
    <div class="login-wrapper">
      <!-- 左侧展示区域 -->
      <div class="login-left">
        <div class="left-content">
          <h1><span class="brand-title">竹笋(Bamboo Hub)</span></h1>
          <p class="subtitle">3D打印耗材管理系统</p>
          <div class="image-placeholder">
            <img src="@/assets/images/login-illustration.png" alt="3D Printing" class="illustration-image" />
          </div>
        </div>
      </div>
      
      <!-- 右侧登录表单 -->
      <div class="login-right">
        <div class="login-box">
          <div class="login-header">
            <h2>欢迎回来</h2>
            <p class="subtitle">请登录您的账户</p>
          </div>
          
          <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" class="login-form">
            <el-form-item prop="username">
              <el-input 
                v-model="loginForm.username" 
                placeholder="请输入用户名"
                size="large"
                class="login-input"
              >
                <template #prefix>
                  <el-icon><User /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item prop="password">
              <el-input 
                v-model="loginForm.password" 
                type="password"
                placeholder="请输入密码"
                show-password
                size="large"
                class="login-input"
                @keyup.enter="handleLogin"
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            
            <!-- 验证码输入框（已禁用） -->
            <!--
            <el-form-item prop="captcha" class="captcha-item">
              <el-input 
                v-model="loginForm.captcha" 
                placeholder="请输入验证码"
                maxlength="4"
                size="large"
                class="captcha-input"
                @keyup.enter="handleLogin"
              >
                <template #prefix>
                  <el-icon><Key /></el-icon>
                </template>
              </el-input>
              <div class="captcha-container">
                <img 
                  :src="captchaUrl" 
                  @click="refreshCaptcha" 
                  alt="验证码" 
                  class="captcha-image"
                  title="点击刷新验证码"
                />
                <el-icon class="refresh-icon" @click="refreshCaptcha" title="刷新验证码">
                  <Refresh />
                </el-icon>
              </div>
            </el-form-item>
            -->
            
            <el-form-item>
              <el-button 
                type="primary" 
                size="large"
                class="login-button"
                @click="handleLogin"
                :loading="loading"
              >
                登录
              </el-button>
            </el-form-item>
            
            <el-form-item class="action-links">
              <div class="links-container">
                <el-button 
                  class="register-button"
                  @click="goToRegister"
                >
                  立即注册
                </el-button>
                <el-button 
                  class="forgot-password-button"
                  @click="showForgotPasswordDialog"
                >
                  忘记密码？
                </el-button>
              </div>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
    
    <!-- 忘记密码对话框 -->
    <el-dialog v-model="forgotPasswordDialogVisible" title="忘记密码" width="400px">
      <el-form ref="forgotPasswordFormRef" :model="forgotPasswordForm" :rules="forgotPasswordRules">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="forgotPasswordForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="forgotPasswordForm.email" placeholder="请输入注册时使用的邮箱" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="forgotPasswordForm.phone" placeholder="请输入注册时使用的手机号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="forgotPasswordDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForgotPasswordRequest">提交申请</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { login, requestPasswordReset } from '@/api/user'

export default {
  name: 'LoginView',
  setup() {
    const router = useRouter()
    const loginFormRef = ref(null)
    const forgotPasswordFormRef = ref(null)
    const loading = ref(false)
    const forgotPasswordDialogVisible = ref(false)
    
    // 验证码URL
    const captchaUrl = ref('/api/auth/captcha?' + Date.now())
    
    const loginForm = reactive({
      username: '',
      password: '',
      // 添加验证码字段
      captcha: ''
    })
    
    const forgotPasswordForm = reactive({
      username: '',
      email: '',
      phone: ''
    })
    
    const loginRules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' }
      ]
      // 验证码校验已禁用
      // captcha: [
      //   { required: true, message: '请输入验证码', trigger: 'blur' },
      //   { len: 4, message: '验证码为4位数字', trigger: 'blur' }
      // ]
    }
    
    const forgotPasswordRules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' }
      ],
      email: [
        { required: true, message: '请输入邮箱', trigger: 'blur' },
        { type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] }
      ],
      phone: [
        { required: true, message: '请输入手机号', trigger: 'blur' }
      ]
    }
    
    // 刷新验证码
    const refreshCaptcha = () => {
      // 添加时间戳确保图片重新加载
      captchaUrl.value = '/api/auth/captcha?' + Date.now()
    }
    
    const handleLogin = () => {
      loginFormRef.value.validate((valid) => {
        if (valid) {
          loading.value = true
          login(loginForm)
            .then(response => {
              if (response.code === 200) {
                ElMessage.success('登录成功')
                // 保存用户信息到本地存储
                localStorage.setItem('user', JSON.stringify(response.data))
                router.push('/dashboard');
              } else {
                ElMessage.error(response.msg || '登录失败')
                // 登录失败时刷新验证码
                refreshCaptcha()
              }
            })
            .catch(() => {
              ElMessage.error('登录失败')
              // 登录失败时刷新验证码
              refreshCaptcha()
            })
            .finally(() => {
              loading.value = false
            })
        }
      })
    }
    
    const goToRegister = () => {
      router.push('/register')
    }
    
    const showForgotPasswordDialog = () => {
      forgotPasswordDialogVisible.value = true
    }
    
    const submitForgotPasswordRequest = () => {
      forgotPasswordFormRef.value.validate((valid) => {
        if (valid) {
          // 调用后端API提交密码重置申请
          requestPasswordReset(forgotPasswordForm)
            .then(response => {
              if (response.code === 200) {
                ElMessageBox.alert(
                  '您的密码重置申请已提交，请等待管理员审批。审批通过后，您的密码将重置为123456。',
                  '申请已提交',
                  {
                    confirmButtonText: '确定',
                    type: 'success'
                  }
                ).then(() => {
                  forgotPasswordDialogVisible.value = false
                })
              } else {
                ElMessage.error(response.msg || '提交失败')
              }
            })
            .catch(() => {
              ElMessage.error('提交失败')
            })
        }
      })
    }
    
    // 页面加载时获取验证码
    onMounted(() => {
      refreshCaptcha()
    })
    
    return {
      loginFormRef,
      forgotPasswordFormRef,
      loginForm,
      forgotPasswordForm,
      loginRules,
      forgotPasswordRules,
      loading,
      forgotPasswordDialogVisible,
      // 返回验证码URL
      captchaUrl,
      handleLogin,
      goToRegister,
      showForgotPasswordDialog,
      submitForgotPasswordRequest,
      // 返回刷新验证码方法
      refreshCaptcha
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background-color: var(--background-light);
  overflow: hidden;
  background-image: url('@/assets/images/bg.png');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
}

.login-wrapper {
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

.login-left {
  flex: 1;
  background-color: var(--primary-color);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  padding: 40px;
  transform: translateX(100%);
  animation: slideInRight 0.8s ease-out forwards;
}

@keyframes slideInRight {
  0% {
    transform: translateX(100%);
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

.left-content h1 .brand-title {
  font-size: 32px;
  font-weight: 700;
  opacity: 1;
  color: white;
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

.login-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: var(--background-white);
  padding: 40px;
}

.login-box {
  width: 100%;
  max-width: 400px;
  animation: slideInLeft 0.8s ease-out forwards;
}

@keyframes slideInLeft {
  0% {
    opacity: 0;
    transform: translateX(-20px);
  }
  100% {
    opacity: 1;
    transform: translateX(0);
  }
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.login-header h2 {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0 0 8px 0;
  line-height: 1.2;
}

.login-header .subtitle {
  font-size: 16px;
  color: var(--text-secondary);
  margin: 0;
  font-weight: normal;
}

.login-form {
  margin-top: 20px;
}

.login-input {
  height: 48px;
  margin-bottom: 20px;
}

/* 验证码相关样式 */
.captcha-item {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-bottom: 24px;
}

.captcha-input {
  flex: 1;
  height: 48px;
}

.captcha-container {
  display: flex;
  align-items: center;
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius);
  overflow: hidden;
  background-color: var(--background-light);
}

.captcha-image {
  height: 48px;
  width: 120px;
  cursor: pointer;
  border-right: 1px solid var(--border-color);
}

.captcha-image:hover {
  background-color: var(--primary-light);
}

.refresh-icon {
  height: 48px;
  width: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: var(--text-muted);
  transition: var(--transition);
}

.refresh-icon:hover {
  background-color: var(--primary-light);
  color: var(--primary-color);
}

.login-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  margin-top: 8px;
  letter-spacing: 1px;
  transition: var(--transition);
}

.action-links {
  margin-top: 24px;
}

.links-container {
  display: flex;
  justify-content: space-between;
  width: 100%;
  gap: 12px;
}

.register-button,
.forgot-password-button {
  flex: 1;
  padding: 12px 20px;
  font-size: 14px;
  font-weight: 500;
  border-radius: var(--border-radius);
  transition: var(--transition);
}

.register-button:hover,
.forgot-password-button:hover {
  background-color: var(--background-light);
  transform: translateY(-1px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-wrapper {
    flex-direction: column;
    height: auto;
    min-height: 100vh;
    box-shadow: none;
    border: none;
    border-radius: 0;
  }
  
  .login-left {
    display: none;
  }
  
  .login-right {
    padding: 60px 24px;
    min-height: 100vh;
  }
  
  .login-box {
    max-width: 400px;
  }
  
  .links-container {
    flex-direction: column;
    gap: 12px;
  }
  
  .register-button,
  .forgot-password-button {
    width: 100%;
  }
}

@media (max-width: 480px) {
  .login-right {
    padding: 40px 16px;
  }
  
  .login-header h2 {
    font-size: 24px;
  }
  
  .login-header .subtitle {
    font-size: 14px;
  }
}
</style>