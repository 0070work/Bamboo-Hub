<template>
  <div class="profile-edit-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">
        <el-icon class="title-icon"><UserFilled /></el-icon>
        {{ $t('profile.title') }}
      </h1>
      <p class="page-description">{{ $t('profile.description') }}</p>
    </div>

    <!-- 基本信息和修改密码并排 -->
    <div class="profile-content">
      <!-- 左侧：基本信息卡片 -->
      <el-card class="profile-card info-card">
        <template #header>
          <div class="card-header">
            <span class="card-title">
              <el-icon><User /></el-icon>
              {{ $t('profile.personalInfo') }}
            </span>
          </div>
        </template>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          class="profile-form"
        >
          <el-form-item :label="$t('profile.username')" prop="username">
            <el-input v-model="form.username" disabled class="modern-input">
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item :label="$t('profile.realName')" prop="realName">
            <el-input
              v-model="form.realName"
              :placeholder="$t('profile.realNamePlaceholder')"
              class="modern-input"
              maxlength="20"
              show-word-limit
            >
              <template #prefix>
                <el-icon><Avatar /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item :label="$t('profile.email')" prop="email">
            <el-input
              v-model="form.email"
              :placeholder="$t('profile.emailPlaceholder')"
              class="modern-input"
            >
              <template #prefix>
                <el-icon><Message /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item :label="$t('profile.phone')" prop="phone">
            <el-input
              v-model="form.phone"
              :placeholder="$t('profile.phonePlaceholder')"
              class="modern-input"
              maxlength="11"
              show-word-limit
            >
              <template #prefix>
                <el-icon><Phone /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item class="form-actions">
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              @click="onSubmit"
              class="submit-button"
            >
              <el-icon><Check /></el-icon>
              <span>{{ $t('common.save') }}</span>
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 右侧：修改密码卡片 -->
      <el-card class="profile-card password-card">
        <template #header>
          <div class="card-header">
            <span class="card-title">
              <el-icon><Key /></el-icon>
              {{ $t('profile.changePassword') }}
            </span>
          </div>
        </template>

        <el-form
          ref="passwordFormRef"
          :model="passwordForm"
          :rules="passwordRules"
          label-position="top"
          class="password-form"
        >
          <div class="password-intro">
            <el-alert
              :title="$t('profile.securityTip')"
              :description="$t('profile.securityDescription')"
              type="info"
              :closable="false"
              show-icon
            />
          </div>

          <el-form-item :label="$t('profile.oldPassword')" prop="currentPassword">
            <el-input
              v-model="passwordForm.currentPassword"
              type="password"
              :placeholder="$t('profile.oldPasswordPlaceholder')"
              class="modern-input"
              show-password
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item :label="$t('profile.newPassword')" prop="newPassword">
            <el-input
              v-model="passwordForm.newPassword"
              type="password"
              :placeholder="$t('profile.newPasswordPlaceholder')"
              class="modern-input"
              show-password
            >
              <template #prefix>
                <el-icon><Key /></el-icon>
              </template>
            </el-input>
            <div class="password-strength" v-if="passwordForm.newPassword">
              <div class="strength-bar">
                <div
                  class="strength-fill"
                  :class="passwordStrengthClass"
                  :style="{ width: passwordStrength + '%' }"
                ></div>
              </div>
              <span class="strength-text">{{ passwordStrengthText }}</span>
            </div>
          </el-form-item>

          <el-form-item :label="$t('profile.confirmPassword')" prop="confirmPassword">
            <el-input
              v-model="passwordForm.confirmPassword"
              type="password"
              :placeholder="$t('profile.confirmPasswordPlaceholder')"
              class="modern-input"
              show-password
            >
              <template #prefix>
                <el-icon><CircleCheck /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item class="form-actions">
            <el-button
              type="warning"
              size="large"
              :loading="passwordLoading"
              @click="onPasswordSubmit"
              class="submit-button"
            >
              <el-icon><Key /></el-icon>
              <span>{{ $t('profile.changePassword') }}</span>
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed, markRaw } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { updateUser } from '@/api/user';

// Element Plus 图标
import {
  UserFilled,
  User,
  Avatar,
  Message,
  Phone,
  Check,
  Lock,
  Key,
  CircleCheck,
} from '@element-plus/icons-vue';

export default {
  name: 'ProfileEditView',
  components: {
    UserFilled,
    User,
    Avatar,
    Message,
    Phone,
    Check,
    Lock,
    Key,
    CircleCheck,
  },
  setup() {
    const { t } = useI18n();
    const router = useRouter();
    const formRef = ref(null);
    const passwordFormRef = ref(null);
    const loading = ref(false);
    const passwordLoading = ref(false);
    const currentUser = ref({});

    // 基本信息表单
    const form = reactive({
      id: null,
      username: '',
      realName: '',
      email: '',
      phone: '',
    });

    // 密码修改表单
    const passwordForm = reactive({
      currentPassword: '',
      newPassword: '',
      confirmPassword: '',
    });

    // 密码强度计算
    const passwordStrength = computed(() => {
      const password = passwordForm.newPassword;
      if (!password) return 0;

      let strength = 0;
      if (password.length >= 6) strength += 20;
      if (password.length >= 10) strength += 10;
      if (/[a-z]/.test(password)) strength += 20;
      if (/[A-Z]/.test(password)) strength += 20;
      if (/\d/.test(password)) strength += 15;
      if (/[^a-zA-Z0-9]/.test(password)) strength += 15;

      return Math.min(strength, 100);
    });

    const passwordStrengthClass = computed(() => {
      const strength = passwordStrength.value;
      if (strength < 40) return 'weak';
      if (strength < 70) return 'medium';
      return 'strong';
    });

    const passwordStrengthText = computed(() => {
      const strength = passwordStrength.value;
      if (strength < 40) return t('profile.weak');
      if (strength < 70) return t('profile.medium');
      return t('profile.strong');
    });

    // 基本信息验证规则
    const rules = {
      realName: [
        { required: true, message: t('profile.realNameRequired'), trigger: 'blur' },
        { min: 2, max: 20, message: t('profile.realNameLength'), trigger: 'blur' },
      ],
      email: [
        { type: 'email', message: t('profile.emailInvalid'), trigger: ['blur', 'change'] },
      ],
      phone: [
        { pattern: /^1[3-9]\d{9}$/, message: t('profile.phoneInvalid'), trigger: 'blur' },
      ],
    };

    // 密码验证规则
    const validateConfirmPassword = (rule, value, callback) => {
      if (passwordForm.newPassword && !value) {
        callback(new Error(t('profile.confirmPasswordRequired')));
      } else if (passwordForm.newPassword && value !== passwordForm.newPassword) {
        callback(new Error(t('profile.passwordMismatch')));
      } else {
        callback();
      }
    };

    const passwordRules = {
      currentPassword: [{ required: true, message: t('profile.oldPasswordRequired'), trigger: 'blur' }],
      newPassword: [
        { required: true, message: t('profile.newPasswordRequired'), trigger: 'blur' },
        { min: 6, message: t('profile.passwordLength'), trigger: 'blur' },
      ],
      confirmPassword: [
        { required: true, message: t('profile.confirmPasswordRequired'), trigger: 'blur' },
        { validator: validateConfirmPassword, trigger: 'blur' },
      ],
    };

    // 获取当前用户信息
    const fetchCurrentUser = () => {
      const userStr = sessionStorage.getItem('user');
      if (userStr) {
        const user = JSON.parse(userStr);
        currentUser.value = user;
        form.id = user.id;
        form.username = user.username;
        form.realName = user.realName || '';
        form.email = user.email || '';
        form.phone = user.phone || '';
      } else {
        ElMessage.error(t('profile.notLoggedIn'));
        router.push('/login');
      }
    };

    // 提交基本信息修改
    const onSubmit = () => {
      formRef.value.validate((valid) => {
        if (valid) {
          loading.value = true;

          const updateData = {
            id: form.id,
            realName: form.realName,
            email: form.email,
            phone: form.phone,
          };

          updateUser(updateData)
            .then((response) => {
              if (response.code === 200) {
                ElMessage.success(t('profile.saveSuccess'));

                // 更新会话存储的用户信息
                const userStr = sessionStorage.getItem('user');
                if (userStr) {
                  const user = JSON.parse(userStr);
                  user.realName = form.realName;
                  user.email = form.email;
                  user.phone = form.phone;
                  sessionStorage.setItem('user', JSON.stringify(user));
                }
              } else {
                ElMessage.error(response.msg || t('profile.updateFailed'));
              }
            })
            .catch(() => {
              ElMessage.error(t('profile.updateFailed'));
            })
            .finally(() => {
              loading.value = false;
            });
        }
      });
    };

    // 提交密码修改
    const onPasswordSubmit = () => {
      passwordFormRef.value.validate((valid) => {
        if (valid) {
          passwordLoading.value = true;

          const passwordData = {
            id: form.id,
            currentPassword: passwordForm.currentPassword,
            newPassword: passwordForm.newPassword,
          };

          updateUser(passwordData)
            .then((response) => {
              if (response.code === 200) {
                ElMessage.success(t('profile.passwordChangeSuccess'));
                passwordForm.currentPassword = '';
                passwordForm.newPassword = '';
                passwordForm.confirmPassword = '';
                setTimeout(() => {
                  sessionStorage.removeItem('user');
                  router.push('/login');
                }, 1500);
              } else {
                ElMessage.error(response.msg || t('profile.passwordChangeFailed'));
              }
            })
            .catch(() => {
              ElMessage.error(t('profile.passwordChangeFailed'));
            })
            .finally(() => {
              passwordLoading.value = false;
            });
        }
      });
    };

    onMounted(() => {
      fetchCurrentUser();
    });

    return {
      formRef,
      passwordFormRef,
      form,
      passwordForm,
      rules,
      passwordRules,
      loading,
      passwordLoading,
      currentUser,
      passwordStrength,
      passwordStrengthClass,
      passwordStrengthText,
      onSubmit,
      onPasswordSubmit,
    };
  },
};
</script>

<style scoped>
.profile-edit-page {
  padding: 24px;
  background-color: #fffbeb;
  min-height: 100vh;
}

/* 页面标题 */
.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 8px 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-icon {
  color: #0d9488;
}

.page-description {
  font-size: 14px;
  color: #64748b;
  margin: 0;
}

/* 内容区域布局 - 两列并排 */
.profile-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
  align-items: stretch;
}

/* 让卡片高度一致 */
.profile-content > .el-card {
  display: flex;
  flex-direction: column;
}

.profile-content > .el-card :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.profile-content > .el-card .profile-form,
.profile-content > .el-card .password-form {
  flex: 1;
  display: flex;
  flex-direction: column;
}

/* 将按钮推到最底部 */
.profile-content > .el-card .form-actions {
  margin-top: auto;
  margin-bottom: 0;
  padding-top: 24px;
}

/* 卡片样式 */
.profile-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
}

.profile-card :deep(.el-card__header) {
  padding: 16px 20px;
  border-bottom: 1px solid #e2e8f0;
}

.profile-card :deep(.el-card__body) {
  padding: 24px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 表单样式 */
.profile-form,
.password-form {
  max-width: 100%;
}

.profile-form :deep(.el-form-item__label),
.password-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #374151;
  padding-bottom: 4px;
}

.modern-input :deep(.el-input__wrapper) {
  border-radius: 8px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.modern-input :deep(.el-input__inner) {
  height: 40px;
}

.modern-input :deep(.el-input__prefix) {
  color: #9ca3af;
}

/* 表单操作按钮 */
.submit-button {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

/* 密码区域 */
.password-intro {
  margin-bottom: 20px;
}

/* 密码强度指示器 */
.password-strength {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.strength-bar {
  flex: 1;
  height: 4px;
  background-color: #e2e8f0;
  border-radius: 2px;
  overflow: hidden;
}

.strength-fill {
  height: 100%;
  border-radius: 2px;
  transition: all 0.3s ease;
}

.strength-fill.weak {
  background-color: #ef4444;
}

.strength-fill.medium {
  background-color: #f59e0b;
}

.strength-fill.strong {
  background-color: #10b981;
}

.strength-text {
  font-size: 12px;
  color: #64748b;
  min-width: 20px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .profile-edit-page {
    padding: 16px;
  }

  .profile-content {
    grid-template-columns: 1fr;
  }

  .page-title {
    font-size: 20px;
  }
}
</style>
