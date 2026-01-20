<template>
  <div class="login-container">
    <div class="login-wrapper">
      <!-- 左侧展示区域 -->
      <div class="login-left">
        <div class="left-content">
          <h1>3D打印材料管理系统</h1>
          <p class="subtitle">高效管理您的3D打印材料</p>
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
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            
            <!-- 验证码输入框 -->
            <el-form-item prop="captcha" class="captcha-item">
              <el-input 
                v-model="loginForm.captcha" 
                placeholder="请输入验证码"
                maxlength="4"
                size="large"
                class="captcha-input"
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
import { User, Lock, Key, Refresh } from '@element-plus/icons-vue'
import { login, requestPasswordReset } from '@/api/user'

export default {
  name: 'LoginView',
  components: {
    User,
    Lock,
    Key,
    Refresh
  },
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
      captcha: ''  // 添加验证码字段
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
      ],
      captcha: [
        { required: true, message: '请输入验证码', trigger: 'blur' },
        { len: 4, message: '验证码为4位数字', trigger: 'blur' }
      ]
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
      captchaUrl,  // 返回验证码URL
      handleLogin,
      goToRegister,
      showForgotPasswordDialog,
      submitForgotPasswordRequest,
      refreshCaptcha  // 返回刷新验证码方法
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
  background-color: #ffffff; /* 保持白色背景 */
  font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif;
  overflow: hidden;
}

.login-wrapper {
  display: flex;
  width: 100%;
  max-width: 1200px;
  height: 600px;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
  border: 1px solid #dcdfe6; /* 添加1px边框 */
  border-radius: 10px;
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
  background-color: #00ae42; /* 使用纯色背景 */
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
  font-weight: 600;
  margin-bottom: 20px;
  color: white; /* 白色文字以适应深色背景 */
}

.left-content .subtitle {
  font-size: 18px;
  margin-bottom: 40px;
  opacity: 0.9;
  color: white; /* 白色文字以适应深色背景 */
}

.image-placeholder {
  margin-top: 30px;
}

.illustration-image {
  max-width: 100%;
  height: auto;
  border-radius: 10px;
}

.login-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #ffffff;
  padding: 40px;
}

.login-box {
  width: 100%;
  max-width: 400px;
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-header h2 {
  font-size: 28px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
}

.login-header .subtitle {
  font-size: 16px;
  color: #666;
  margin: 0;
  font-weight: normal;
}

.login-form {
  margin-top: 20px;
}

.login-input {
  height: 45px;
}

.login-input ::v-deep(.el-input__inner) {
  border-radius: 8px;
  padding-left: 20px;
  font-size: 14px;
  border: 1px solid #dcdfe6;
}

.login-input ::v-deep(.el-input__inner:focus) {
  border-color: #00ae99;
}

/* 验证码相关样式 */
.captcha-item {
  display: flex;
  gap: 10px;
  align-items: center;
}

.captcha-input {
  flex: 1;
}

.captcha-input ::v-deep(.el-input__inner) {
  border-radius: 8px 0 0 8px;
}

.captcha-container {
  display: flex;
  align-items: center;
}

.captcha-image {
  height: 45px;
  width: 100px;
  cursor: pointer;
  border: 1px solid #dcdfe6;
  border-left: none;
  border-radius: 0 0 0 0;
  background-color: #f5f7fa;
}

.captcha-image:hover {
  background-color: #eef1f6;
}

.refresh-icon {
  height: 45px;
  width: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border: 1px solid #dcdfe6;
  border-left: none;
  border-radius: 0 8px 8px 0;
  background-color: #f5f7fa;
  color: #909399;
}

.refresh-icon:hover {
  background-color: #eef1f6;
  color: #00ae99;
}

.login-button {
  width: 100%;
  height: 45px;
  font-size: 16px;
  font-weight: 500;
  margin-top: 10px;
  background-color: #00ae42; /* 使用纯色背景 */
  border: none;
  color: white;
  letter-spacing: 1px;
}

.login-button:hover {
  background-color: #00ae99; /* 使用纯色背景 */
}

.action-links {
  margin-top: 20px;
}

.links-container {
  display: flex;
  justify-content: space-between;
  width: 100%; /* 确保容器宽度与登录按钮一致 */
}

.register-button,
.forgot-password-button {
  color: #333333;
  background-color: #ffffff;
  border: 1px solid #dcdfe6;
  padding: 12px 20px;
  font-size: 14px;
  border-radius: 8px;
  cursor: pointer;
  margin: 0; /* 移除之前的margin设置 */
}

.register-button:hover,
.forgot-password-button:hover {
  background-color: #f5f5f5;
}

/* 对话框样式 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-wrapper {
    flex-direction: column;
    height: auto;
  }
  
  .login-left {
    display: none;
  }
  
  .login-right {
    padding: 60px 20px;
  }
  
  .links-container {
    flex-direction: column;
    gap: 10px;
  }
  
  .register-button,
  .forgot-password-button {
    margin: 0;
  }
}
</style>