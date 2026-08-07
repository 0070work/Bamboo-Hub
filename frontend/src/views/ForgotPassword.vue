<template>
  <div class="forgot-password-container">
    <div class="forgot-password-wrapper">
      <!-- 左侧展示区域 -->
      <div class="forgot-password-left">
        <div class="left-content">
          <h1>{{ $t('common.systemName') }}</h1>
          <p class="subtitle">{{ $t('forgotPassword.subtitle') }}</p>
          <div class="image-placeholder">
            <img
              src="@/assets/images/login-illustration.png"
              alt="3D Printing"
              class="illustration-image"
            />
          </div>
        </div>
      </div>

      <!-- 右侧忘记密码表单 -->
      <div class="forgot-password-right">
        <div class="forgot-password-box">
          <div class="forgot-password-header">
            <h2>{{ $t('forgotPassword.title') }}</h2>
            <p class="subtitle">{{ $t('forgotPassword.subtitle') }}</p>
          </div>

          <el-form
            ref="forgotPasswordFormRef"
            :model="forgotPasswordForm"
            :rules="forgotPasswordRules"
            class="forgot-password-form"
          >
            <el-form-item prop="username">
              <el-input
                v-model="forgotPasswordForm.username"
                :placeholder="$t('forgotPassword.usernamePlaceholder')"
                size="large"
                class="forgot-password-input"
              >
                <template #prefix>
                  <el-icon><User /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <el-form-item prop="email">
              <el-input
                v-model="forgotPasswordForm.email"
                :placeholder="$t('forgotPassword.emailPlaceholder')"
                size="large"
                class="forgot-password-input"
              >
                <template #prefix>
                  <el-icon><Message /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <el-form-item prop="phone">
              <el-input
                v-model="forgotPasswordForm.phone"
                :placeholder="$t('forgotPassword.phonePlaceholder')"
                size="large"
                class="forgot-password-input"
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
                class="submit-button"
                @click="submitForgotPasswordRequest"
                :loading="loading"
              >
                {{ $t('forgotPassword.submitBtn') }}
              </el-button>
            </el-form-item>

            <el-form-item>
              <el-button type="default" size="large" class="back-button" @click="goToLogin">
                {{ $t('forgotPassword.backToLogin') }}
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useI18n } from 'vue-i18n';
import { requestPasswordReset } from '@/api/user';
import { User, Message, Phone } from '@element-plus/icons-vue';

export default {
  name: 'ForgotPasswordView',
  setup() {
    const router = useRouter();
    const { t } = useI18n();
    const forgotPasswordFormRef = ref(null);
    const loading = ref(false);

    const forgotPasswordForm = reactive({
      username: '',
      email: '',
      phone: '',
    });

    const forgotPasswordRules = {
      username: [{ required: true, message: t('forgotPassword.usernameRequired'), trigger: 'blur' }],
      email: [
        { required: true, message: t('forgotPassword.emailRequired'), trigger: 'blur' },
        { type: 'email', message: t('forgotPassword.emailFormat'), trigger: ['blur', 'change'] },
      ],
      phone: [{ required: true, message: t('forgotPassword.phoneRequired'), trigger: 'blur' }],
    };

    const submitForgotPasswordRequest = () => {
      forgotPasswordFormRef.value.validate((valid) => {
        if (valid) {
          loading.value = true;
          requestPasswordReset(forgotPasswordForm)
            .then((response) => {
              if (response.code === 200) {
                ElMessageBox.alert(
                  t('forgotPassword.submitSuccess'),
                  t('forgotPassword.submitSuccessTitle'),
                  {
                    confirmButtonText: t('common.confirm'),
                    type: 'success',
                  },
                ).then(() => {
                  router.push('/login');
                });
              } else {
                ElMessage.error(response.msg || t('common.submitFailed'));
              }
            })
            .catch(() => {
              ElMessage.error(t('common.submitFailed'));
            })
            .finally(() => {
              loading.value = false;
            });
        }
      });
    };

    const goToLogin = () => {
      router.push('/login');
    };

    return {
      forgotPasswordFormRef,
      forgotPasswordForm,
      forgotPasswordRules,
      loading,
      submitForgotPasswordRequest,
      goToLogin,
      User,
      Message,
      Phone,
    };
  },
};
</script>

<style scoped>
.forgot-password-container {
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

.forgot-password-wrapper {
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

.forgot-password-left {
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

.forgot-password-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: var(--background-white);
  padding: 40px;
}

.forgot-password-box {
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

.forgot-password-header {
  text-align: center;
  margin-bottom: 40px;
}

.forgot-password-header h2 {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0 0 8px 0;
  line-height: 1.2;
}

.forgot-password-header .subtitle {
  font-size: 16px;
  color: var(--text-secondary);
  margin: 0;
  font-weight: normal;
}

.forgot-password-form {
  margin-top: 20px;
}

.forgot-password-input {
  height: 48px;
  margin-bottom: 20px;
}

.submit-button,
.back-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  margin-top: 8px;
  letter-spacing: 1px;
  transition: var(--transition);
}

.submit-button:hover,
.back-button:hover {
  transform: translateY(-1px);
}

@media (max-width: 768px) {
  .forgot-password-wrapper {
    flex-direction: column;
    height: auto;
    min-height: 100vh;
    box-shadow: none;
    border: none;
    border-radius: 0;
  }

  .forgot-password-left {
    display: none;
  }

  .forgot-password-right {
    padding: 60px 24px;
    min-height: 100vh;
  }

  .forgot-password-box {
    max-width: 400px;
  }
}

@media (max-width: 480px) {
  .forgot-password-right {
    padding: 40px 16px;
  }

  .forgot-password-header h2 {
    font-size: 24px;
  }

  .forgot-password-header .subtitle {
    font-size: 14px;
  }
}
</style>
