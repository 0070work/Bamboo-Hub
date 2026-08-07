<template>
  <div class="project-edit">
    <div class="page-header">
      <h2 class="page-title">
        <el-icon class="title-icon"><Edit /></el-icon>
        {{ $t('project.editTitle') }}
      </h2>
      <p class="page-description">{{ $t('project.editDescription') }}</p>
    </div>

    <el-card class="modern-card">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px" class="modern-form">
        <div class="form-grid">
          <el-form-item :label="$t('project.name')" prop="name" class="form-item">
            <el-input
              v-model="form.name"
              :placeholder="$t('project.namePlaceholder')"
              class="modern-input"
            ></el-input>
          </el-form-item>

          <el-form-item :label="$t('project.status')" prop="status" class="form-item">
            <el-select v-model="form.status"               :placeholder="$t('project.statusPlaceholder')" class="modern-select">
              <el-option :label="$t('project.statusInProgress')" value="in_progress"></el-option>
              <el-option :label="$t('project.statusCompleted')" value="completed"></el-option>
              <el-option :label="$t('project.statusPaused')" value="paused"></el-option>
            </el-select>
          </el-form-item>

          <el-form-item :label="$t('project.manager')" prop="manager" class="form-item">
            <el-input
              v-model="form.manager"
              :placeholder="$t('project.managerPlaceholder')"
              class="modern-input"
            ></el-input>
          </el-form-item>

          <el-form-item :label="$t('project.startDate')" prop="startDate" class="form-item">
            <el-date-picker
              v-model="form.startDate"
              type="date"
              :placeholder="$t('project.startDatePlaceholder')"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              class="modern-datepicker"
            >
            </el-date-picker>
          </el-form-item>

          <el-form-item :label="$t('project.endDate')" prop="endDate" class="form-item">
            <el-date-picker
              v-model="form.endDate"
              type="date"
              :placeholder="$t('project.endDatePlaceholder')"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              class="modern-datepicker"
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
              class="modern-input-number"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item :label="$t('project.actualCost')" prop="actualCost" class="form-item">
            <el-input-number
              v-model="form.actualCost"
              :min="0"
              :precision="2"
              controls-position="right"
              :placeholder="$t('project.actualCostPlaceholder')"
              class="modern-input-number"
              style="width: 100%"
            />
          </el-form-item>
        </div>

        <el-form-item :label="$t('project.description')" prop="description" class="form-item full-width">
          <el-input
            v-model="form.description"
            type="textarea"
            :placeholder="$t('project.descriptionPlaceholder')"
            class="modern-textarea"
            :rows="4"
          ></el-input>
        </el-form-item>

        <el-form-item class="form-actions">
          <el-button
            type="primary"
            @click="handleSubmit"
            :loading="submitLoading"
            class="modern-button primary"
          >
            <el-icon><Check /></el-icon>
            {{ $t('common.submitUpdate') }}
          </el-button>
          <el-button @click="handleCancel" class="modern-button">
            <el-icon><Close /></el-icon>
            {{ $t('common.cancel') }}
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useI18n } from 'vue-i18n';
import { ElMessage } from 'element-plus';

import { getProjectById, updateProject } from '@/api/project';

export default {
  name: 'ProjectEdit',
  setup() {
    const route = useRoute();
    const router = useRouter();
    const { t } = useI18n();
    const formRef = ref(null);
    const submitLoading = ref(false);

    // 表单数据
    const form = reactive({
      id: null,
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

    // 获取项目详情
    const fetchProjectDetail = async () => {
      try {
        const id = route.params.id;
        const response = await getProjectById(id);
        if (response.code === 200) {
          const data = response.data;
          form.id = data.id;
          form.name = data.name;
          form.description = data.description;
          form.status = data.status;
          form.manager = data.manager;
          form.startDate = data.startDate;
          form.endDate = data.endDate;
          form.budget = data.budget;
          form.actualCost = data.actualCost;
        } else {
          ElMessage.error(response.msg || t('project.fetchDetailFailed'));
        }
      } catch {
        ElMessage.error(t('project.fetchDetailFailed'));
      }
    };

    // 提交表单
    const handleSubmit = () => {
      formRef.value.validate(async (valid) => {
        if (valid) {
          submitLoading.value = true;
          try {
            const response = await updateProject(form);
            if (response.code === 200) {
              ElMessage.success(t('project.editSuccess'));
              router.push('/projects');
            } else {
              ElMessage.error(response.msg || t('project.editFailed'));
            }
          } catch {
            ElMessage.error(t('project.editFailed'));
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

    // 初始化加载
    onMounted(() => {
      fetchProjectDetail();
    });

    return {
      formRef,
      submitLoading,
      form,
      rules,
      handleSubmit,
      handleCancel,
    };
  },
};
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
