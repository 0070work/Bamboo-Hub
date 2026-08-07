<template>
  <div class="user-add">
    <div class="page-title">
      <el-icon><Plus /></el-icon>
      <span>{{ $t('userMgmt.addTitle') }}</span>
    </div>

    <el-card class="user-card">
      <el-form ref="formRef" :model="form" :rules="rules" class="user-form">
        <div class="form-grid">
          <el-form-item :label="$t('userMgmt.username')" prop="username" class="form-item">
            <el-input v-model="form.username" :placeholder="$t('userMgmt.usernamePlaceholder')" size="large" />
          </el-form-item>

          <el-form-item :label="$t('userMgmt.realName')" prop="realName" class="form-item">
            <el-input v-model="form.realName" :placeholder="$t('userMgmt.realNamePlaceholder')" size="large" />
          </el-form-item>

          <el-form-item :label="$t('userMgmt.password')" prop="password" class="form-item">
            <el-input
              v-model="form.password"
              type="password"
              :placeholder="$t('userMgmt.passwordPlaceholder')"
              size="large"
            />
          </el-form-item>

          <el-form-item :label="$t('userMgmt.confirmPassword')" prop="confirmPassword" class="form-item">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              :placeholder="$t('userMgmt.confirmPasswordPlaceholder')"
              size="large"
            />
          </el-form-item>

          <el-form-item :label="$t('userMgmt.email')" prop="email" class="form-item">
            <el-input v-model="form.email" :placeholder="$t('userMgmt.emailPlaceholder')" size="large" />
          </el-form-item>

          <el-form-item :label="$t('userMgmt.phone')" prop="phone" class="form-item">
            <el-input v-model="form.phone" :placeholder="$t('userMgmt.phonePlaceholder')" size="large" />
          </el-form-item>

          <el-form-item :label="$t('userMgmt.role')" prop="role" class="form-item">
            <el-select
              v-model="form.role"
              :placeholder="$t('userMgmt.rolePlaceholder')"
              size="large"
              style="width: 100%"
            >
              <el-option :label="$t('userMgmt.admin')" value="admin" />
              <el-option :label="$t('userMgmt.user')" value="user" />
            </el-select>
          </el-form-item>
        </div>

        <div class="form-actions gap-16">
          <el-button
            type="primary"
            size="large"
            @click="onSubmit"
            :loading="loading"
            class="submit-button"
          >
            <el-icon><Check /></el-icon>
            <span>{{ $t('common.save') }}</span>
          </el-button>
          <el-button type="danger" size="large" @click="onCancel" class="cancel-button">
            <el-icon><ArrowLeft /></el-icon>
            <span>{{ $t('common.cancel') }}</span>
          </el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, computed } from 'vue';
import { useRouter } from 'vue-router';
import { useI18n } from 'vue-i18n';
import { ElMessage } from 'element-plus';
import { addUser } from '@/api/user';

export default {
  name: 'UserAddView',
  setup() {
    const router = useRouter();
    const { t } = useI18n();
    const formRef = ref(null);
    const loading = ref(false);

    const form = reactive({
      username: '',
      realName: '',
      password: '',
      confirmPassword: '',
      email: '',
      phone: '',
      role: 'user',
    });

    // 验证密码强度
    const validatePasswordStrength = (rule, value, callback) => {
      if (!value) {
        callback(new Error(t('userMgmt.passwordRequired')));
        return;
      }
      const minLength = 6;
      const hasLetter = /[a-zA-Z]/.test(value);
      const hasNumber = /\d/.test(value);
      const hasSpecial = /[!@#$%^&*(),.?":{}|<>]/.test(value);

      if (value.length < minLength) {
        callback(new Error(t('userMgmt.passwordTooShort', { min: minLength })));
        return;
      }
      if (!hasLetter) {
        callback(new Error(t('userMgmt.passwordNeedLetter')));
        return;
      }
      if (!hasNumber) {
        callback(new Error(t('userMgmt.passwordNeedNumber')));
        return;
      }
      if (!hasSpecial) {
        callback(new Error(t('userMgmt.passwordNeedSpecial')));
        return;
      }
      callback();
    };

    const rules = computed(() => ({
      username: [{ required: true, message: t('userMgmt.usernameRequired'), trigger: 'blur' }],
      realName: [{ required: true, message: t('userMgmt.realNameRequired'), trigger: 'blur' }],
      password: [
        { required: true, message: t('userMgmt.passwordRequired'), trigger: 'blur' },
        { validator: validatePasswordStrength, trigger: 'blur' },
      ],
      confirmPassword: [
        { required: true, message: t('userMgmt.confirmPasswordRequired'), trigger: 'blur' },
        {
          validator: (rule, value, callback) => {
            if (value !== form.password) {
              callback(new Error(t('userMgmt.passwordMismatch')));
            } else {
              callback();
            }
          },
          trigger: 'blur',
        },
      ],
      email: [
        { required: true, message: t('userMgmt.emailRequired'), trigger: 'blur' },
        { type: 'email', message: t('userMgmt.emailFormat'), trigger: 'blur' },
      ],
      phone: [
        { required: true, message: t('userMgmt.phoneRequired'), trigger: 'blur' },
        { pattern: /^1[3-9]\d{9}$/, message: t('userMgmt.phoneFormat'), trigger: 'blur' },
      ],
      role: [{ required: true, message: t('userMgmt.roleRequired'), trigger: 'change' }],
    }));

    const onSubmit = () => {
      formRef.value.validate((valid) => {
        if (valid) {
          loading.value = true;
          addUser(form)
            .then((response) => {
              if (response.code === 200) {
                ElMessage.success(t('userMgmt.addSuccess'));
                router.push('/users');
              } else {
                ElMessage.error(response.msg || t('userMgmt.addFailed'));
              }
            })
            .catch(() => {
              ElMessage.error(t('userMgmt.addFailed'));
            })
            .finally(() => {
              loading.value = false;
            });
        }
      });
    };

    const onCancel = () => {
      router.push('/users');
    };

    return {
      formRef,
      form,
      rules,
      loading,
      onSubmit,
      onCancel,
    };
  },
};
</script>

<style scoped>
.user-add {
  padding: 24px;
  min-height: calc(100vh - 120px);
}

.user-card {
  border-radius: calc(var(--border-radius) + 4px);
  overflow: hidden;
}

/* 表单样式 */
.user-form {
  padding: 0 24px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
  margin-bottom: 32px;
}

.form-item {
  display: flex;
  flex-direction: column;
}

.user-form .el-form-item {
  margin-bottom: 0;
}

.user-form .el-form-item__label {
  font-weight: 500;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.user-form .el-input__inner {
  border-radius: var(--border-radius);
  transition: var(--transition);
}

.user-form .el-input__inner:focus {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(13, 148, 136, 0.1);
}

/* 表单操作按钮样式 */
.form-actions {
  display: flex;
  justify-content: flex-start;
  align-items: center;
  padding: 24px;
  background-color: var(--background-light);
  border-top: 1px solid var(--border-color);
  margin-top: 24px;
}

.submit-button,
.cancel-button {
  display: flex;
  align-items: center;
  gap: 8px;
  transition: var(--transition);
  padding: 12px 24px;
}

.submit-button:hover,
.cancel-button:hover {
  transform: translateY(-1px);
  box-shadow: var(--card-shadow);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .user-add {
    padding: 16px;
    min-height: calc(100vh - 100px);
  }

  .user-form {
    padding: 0 16px;
  }

  .form-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .form-actions {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
    padding: 16px;
  }

  .submit-button,
  .cancel-button {
    width: 100%;
    justify-content: center;
  }
}
</style>
