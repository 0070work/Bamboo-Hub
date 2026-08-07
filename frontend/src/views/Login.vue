<template>
  <div class="login-container">
    <div class="login-wrapper">
      <!-- 左侧展示区域 -->
      <div class="login-left">
        <div class="left-content">
          <h1><span class="brand-title">{{ $t('common.appFullName') }}</span></h1>
          <p class="subtitle">{{ $t('common.appSubtitle') }}</p>
          <div class="image-placeholder">
            <img
              src="@/assets/images/login-illustration.png"
              alt="3D Printing"
              class="illustration-image"
            />
          </div>
        </div>
      </div>

      <!-- 右侧登录表单 -->
      <div class="login-right">
        <div class="login-box">
          <div class="login-header">
            <h2>{{ $t('login.title') }}</h2>
            <p class="subtitle">{{ $t('login.subtitle') }}</p>
          </div>

          <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" class="login-form">
            <el-form-item prop="username">
              <el-input
                v-model="loginForm.username"
                :placeholder="$t('login.usernamePlaceholder')"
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
                :placeholder="$t('login.passwordPlaceholder')"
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

            <!-- 验证码输入框 -->
            <el-form-item prop="captcha" class="captcha-item">
              <el-input
                v-model="loginForm.captcha"
                :placeholder="$t('login.captchaPlaceholder')"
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
                  alt="captcha"
                  class="captcha-image"
                  :title="$t('login.clickRefresh')"
                />
                <el-icon class="refresh-icon" @click="refreshCaptcha" :title="$t('login.clickRefresh')">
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
                {{ $t('login.loginBtn') }}
              </el-button>
            </el-form-item>

            <el-form-item class="action-links">
              <div class="links-container">
                <el-button class="register-button" @click="goToRegister"> {{ $t('login.registerBtn') }} </el-button>
                <el-button class="forgot-password-button" @click="goToForgotPassword">
                  {{ $t('login.forgotPassword') }}
                </el-button>
              </div>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useI18n } from 'vue-i18n';
import { login } from '@/api/user';

export default {
  name: 'LoginView',
  setup() {
    const router = useRouter();
    const { t } = useI18n();
    const loginFormRef = ref(null);
    const loading = ref(false);

    const captchaUrl = ref('/api/auth/captcha?' + Date.now());

    const loginForm = reactive({
      username: '',
      password: '',
      captcha: '',
    });

    const loginRules = {
      username: [{ required: true, message: t('login.usernameRequired'), trigger: 'blur' }],
      password: [{ required: true, message: t('login.passwordRequired'), trigger: 'blur' }],
      captcha: [
        { required: true, message: t('login.captchaRequired'), trigger: 'blur' },
        { len: 4, message: t('login.captchaLength'), trigger: 'blur' }
      ]
    };

    const refreshCaptcha = () => {
      captchaUrl.value = '/api/auth/captcha?' + Date.now();
    };

    const handleLogin = () => {
      loginFormRef.value.validate((valid) => {
        if (valid) {
          loading.value = true;
          login(loginForm)
            .then((response) => {
              if (response.code === 200) {
                ElMessage.success(t('common.loginSuccess'));
                sessionStorage.setItem('user', JSON.stringify(response.data));
                router.push('/dashboard');
              } else {
                ElMessage.error(response.msg || t('common.loginFailed'));
                refreshCaptcha();
              }
            })
            .catch(() => {
              ElMessage.error(t('common.loginFailed'));
              refreshCaptcha();
            })
            .finally(() => {
              loading.value = false;
            });
        }
      });
    };

    const goToRegister = () => {
      router.push('/register');
    };

    const goToForgotPassword = () => {
      router.push('/forgot-password');
    };

    onMounted(() => {
      refreshCaptcha();
    });

    return {
      loginFormRef,
      loginForm,
      loginRules,
      loading,
      captchaUrl,
      handleLogin,
      goToRegister,
      goToForgotPassword,
      refreshCaptcha,
    };
  },
};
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
