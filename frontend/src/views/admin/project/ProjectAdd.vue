<template>
  <div class="project-add">
    <div class="page-title">
      <el-icon><Plus /></el-icon>
      <span>{{ $t('project.addTitle') }}</span>
    </div>

    <el-card class="project-card">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px" class="project-form">
        <div class="form-row">
          <el-form-item :label="$t('project.name')" prop="name" class="form-item">
            <el-input
              v-model="form.name"
              :placeholder="$t('project.namePlaceholder')"
              size="large"
              class="form-input"
            />
          </el-form-item>

          <el-form-item :label="$t('project.status')" prop="status" class="form-item">
            <el-select
              v-model="form.status"
              :placeholder="$t('project.statusPlaceholder')"
              size="large"
              class="form-select"
            >
              <el-option :label="$t('project.statusInProgress')" value="in_progress"></el-option>
              <el-option :label="$t('project.statusCompleted')" value="completed"></el-option>
              <el-option :label="$t('project.statusPaused')" value="paused"></el-option>
            </el-select>
          </el-form-item>
        </div>

        <div class="form-row">
          <el-form-item :label="$t('project.manager')" prop="manager" class="form-item">
            <el-input
              v-model="form.manager"
              :placeholder="$t('project.managerPlaceholder')"
              size="large"
              class="form-input"
            />
          </el-form-item>

          <el-form-item :label="$t('project.startDate')" prop="startDate" class="form-item">
            <el-date-picker
              v-model="form.startDate"
              type="date"
              :placeholder="$t('project.startDatePlaceholder')"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              size="large"
              class="form-datepicker"
            >
            </el-date-picker>
            <div class="form-tip">{{ $t('project.defaultToday') }}</div>
          </el-form-item>
        </div>

        <div class="form-row">
          <el-form-item :label="$t('project.endDate')" prop="endDate" class="form-item">
            <el-date-picker
              v-model="form.endDate"
              type="date"
              :placeholder="$t('project.endDatePlaceholder')"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              size="large"
              class="form-datepicker"
            >
            </el-date-picker>
          </el-form-item>

          <el-form-item :label="$t('project.budget')" prop="budget" class="form-item">
            <el-input-number
              v-model="form.budget"
              :min="0"
              :precision="2"
              controls-position="right"
              :placeholder="$t('project.budgetPlaceholder')"
              size="large"
              class="form-input-number"
            />
          </el-form-item>
        </div>

        <div class="form-row">
          <el-form-item :label="$t('project.actualCost')" prop="actualCost" class="form-item">
            <el-input-number
              v-model="form.actualCost"
              :min="0"
              :precision="2"
              controls-position="right"
              :placeholder="$t('project.actualCostPlaceholder')"
              size="large"
              class="form-input-number"
            />
          </el-form-item>
        </div>

        <div class="form-row">
          <el-form-item :label="$t('project.description')" prop="description" class="form-item full-width">
            <el-input
              v-model="form.description"
              type="textarea"
              :placeholder="$t('project.descriptionPlaceholder')"
              size="large"
              rows="4"
              class="form-textarea"
            />
          </el-form-item>
        </div>

        <div class="form-actions">
          <el-button
            type="primary"
            size="large"
            @click="handleSubmit"
            :loading="submitLoading"
            class="submit-button"
          >
            <el-icon><Check /></el-icon>
            <span>{{ $t('common.submit') }}</span>
          </el-button>
          <el-button size="large" @click="handleCancel" class="cancel-button">
            <el-icon><Close /></el-icon>
            <span>{{ $t('common.cancel') }}</span>
          </el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useI18n } from 'vue-i18n';
import { ElMessage } from 'element-plus';
import { addProject } from '@/api/project';
import { Plus, Check, Close } from '@element-plus/icons-vue';

export default {
  name: 'ProjectAdd',
  setup() {
    const router = useRouter();
    const { t } = useI18n();
    const formRef = ref(null);
    const submitLoading = ref(false);

    // 表单数据
    const form = reactive({
      name: '',
      description: '',
      status: 'in_progress',
      manager: '',
      startDate: '',
      endDate: '',
      budget: null,
      actualCost: null,
    });

    // 验证日期逻辑
    const validateDateRange = (rule, value, callback) => {
      if (!value) {
        callback();
        return;
      }
      if (form.startDate && form.endDate) {
        const start = new Date(form.startDate);
        const end = new Date(form.endDate);
        if (end < start) {
          callback(new Error(t('project.endDateBeforeStart')));
          return;
        }
      }
      callback();
    };

    // 表单验证规则
    const rules = {
      name: [{ required: true, message: t('project.nameRequired'), trigger: 'blur' }],
      status: [{ required: true, message: t('project.statusRequired'), trigger: 'change' }],
      manager: [{ required: true, message: t('project.managerRequired'), trigger: 'blur' }],
      startDate: [
        { required: true, message: t('project.startDateRequired'), trigger: 'change' },
        { validator: validateDateRange, trigger: 'change' },
      ],
      endDate: [{ validator: validateDateRange, trigger: 'change' }],
    };

    // 提交表单
    const handleSubmit = () => {
      formRef.value.validate(async (valid) => {
        if (valid) {
          submitLoading.value = true;
          try {
            const response = await addProject(form);
            if (response.code === 200) {
              ElMessage.success(t('project.addSuccess'));
              router.push('/projects');
            } else {
              ElMessage.error(response.msg || t('project.addFailed'));
            }
          } catch {
            ElMessage.error(t('project.addFailed'));
          } finally {
            submitLoading.value = false;
          }
        }
      });
    };

    // 取消
    const handleCancel = () => {
      router.push('/projects');
    };

    // 页面加载时设置默认开始日期为当天
    onMounted(() => {
      const today = new Date();
      const year = today.getFullYear();
      const month = String(today.getMonth() + 1).padStart(2, '0');
      const day = String(today.getDate()).padStart(2, '0');
      form.startDate = `${year}-${month}-${day}`;
    });

    return {
      formRef,
      submitLoading,
      form,
      rules,
      handleSubmit,
      handleCancel,
      Plus,
      Check,
      Close,
    };
  },
};
</script>

<style scoped>
.project-add {
  background-color: var(--bg-color);
  padding: var(--page-padding);
  min-height: 100vh;
}

.page-title {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  font-size: var(--text-xl);
  font-weight: var(--font-bold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-lg);
  padding-bottom: var(--spacing-md);
  border-bottom: 1px solid var(--border-color);
}

.project-card {
  border-radius: var(--border-radius-lg);
  box-shadow: var(--box-shadow-sm);
  border: none;
  overflow: hidden;
  transition: var(--transition-all);
}

.project-card:hover {
  box-shadow: var(--box-shadow-md);
}

.project-form {
  padding: var(--spacing-xl);
}

.form-row {
  display: flex;
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-lg);
  flex-wrap: wrap;
}

.form-item {
  flex: 1;
  min-width: 250px;
}

.form-item.full-width {
  flex: 100%;
  min-width: 100%;
}

.form-input,
.form-select,
.form-datepicker,
.form-input-number,
.form-textarea {
  width: 100%;
  border-radius: var(--border-radius-md);
  transition: var(--transition-all);
}

.form-input:focus,
.form-select:focus,
.form-datepicker:focus,
.form-input-number:focus,
.form-textarea:focus {
  box-shadow: 0 0 0 2px rgba(0, 174, 66, 0.2);
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  line-height: 1.4;
}

.form-actions {
  display: flex;
  gap: var(--spacing-md);
  margin-top: var(--spacing-xl);
  padding-top: var(--spacing-lg);
  border-top: 1px solid var(--border-color);
}

.submit-button,
.cancel-button {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  padding: 0 var(--spacing-lg);
}

@media (max-width: 768px) {
  .form-row {
    flex-direction: column;
  }

  .form-item {
    min-width: 100%;
  }

  .form-actions {
    flex-direction: column;
  }

  .submit-button,
  .cancel-button {
    width: 100%;
    justify-content: center;
  }
}
</style>
