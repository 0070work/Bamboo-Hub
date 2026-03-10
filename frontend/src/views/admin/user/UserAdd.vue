<template>
  <div class="user-add">
    <div class="page-title">
      <el-icon><Plus /></el-icon>
      <span>添加用户</span>
    </div>

    <el-card class="user-card">
      <el-form ref="formRef" :model="form" :rules="rules" class="user-form">
        <div class="form-grid">
          <el-form-item label="用户名" prop="username" class="form-item">
            <el-input v-model="form.username" placeholder="请输入用户名" size="large" />
          </el-form-item>

          <el-form-item label="真实姓名" prop="realName" class="form-item">
            <el-input v-model="form.realName" placeholder="请输入真实姓名" size="large" />
          </el-form-item>

          <el-form-item label="密码" prop="password" class="form-item">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              size="large"
            />
          </el-form-item>

          <el-form-item label="确认密码" prop="confirmPassword" class="form-item">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="请确认密码"
              size="large"
            />
          </el-form-item>

          <el-form-item label="邮箱" prop="email" class="form-item">
            <el-input v-model="form.email" placeholder="请输入邮箱" size="large" />
          </el-form-item>

          <el-form-item label="手机号" prop="phone" class="form-item">
            <el-input v-model="form.phone" placeholder="请输入手机号" size="large" />
          </el-form-item>

          <el-form-item label="角色" prop="role" class="form-item">
            <el-select
              v-model="form.role"
              placeholder="请选择角色"
              size="large"
              style="width: 100%"
            >
              <el-option label="管理员" value="admin" />
              <el-option label="普通用户" value="user" />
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
            <span>提交</span>
          </el-button>
          <el-button type="danger" size="large" @click="onCancel" class="cancel-button">
            <el-icon><ArrowLeft /></el-icon>
            <span>取消</span>
          </el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { addUser } from '@/api/user';

export default {
  name: 'UserAddView',
  setup() {
    const router = useRouter();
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
        callback(new Error('请输入密码'));
        return;
      }
      const minLength = 6;
      const hasLetter = /[a-zA-Z]/.test(value);
      const hasNumber = /\d/.test(value);
      const hasSpecial = /[!@#$%^&*(),.?":{}|<>]/.test(value);

      if (value.length < minLength) {
        callback(new Error(`密码长度至少${minLength}位`));
        return;
      }
      if (!hasLetter) {
        callback(new Error('密码必须包含字母'));
        return;
      }
      if (!hasNumber) {
        callback(new Error('密码必须包含数字'));
        return;
      }
      if (!hasSpecial) {
        callback(new Error('密码必须包含特殊字符'));
        return;
      }
      callback();
    };

    const rules = {
      username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
      realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { validator: validatePasswordStrength, trigger: 'blur' },
      ],
      confirmPassword: [
        { required: true, message: '请确认密码', trigger: 'blur' },
        {
          validator: (rule, value, callback) => {
            if (value !== form.password) {
              callback(new Error('两次输入密码不一致'));
            } else {
              callback();
            }
          },
          trigger: 'blur',
        },
      ],
      email: [
        { required: true, message: '请输入邮箱', trigger: 'blur' },
        { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' },
      ],
      phone: [
        { required: true, message: '请输入手机号', trigger: 'blur' },
        { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' },
      ],
      role: [{ required: true, message: '请选择角色', trigger: 'change' }],
    };

    const onSubmit = () => {
      formRef.value.validate((valid) => {
        if (valid) {
          loading.value = true;
          addUser(form)
            .then((response) => {
              if (response.code === 200) {
                ElMessage.success('添加成功');
                router.push('/users');
              } else {
                ElMessage.error(response.msg || '添加失败');
              }
            })
            .catch(() => {
              ElMessage.error('添加失败');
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
