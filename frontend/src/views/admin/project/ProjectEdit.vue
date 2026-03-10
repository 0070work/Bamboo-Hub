<template>
  <div class="project-edit">
    <div class="page-header">
      <h2 class="page-title">
        <el-icon class="title-icon"><Edit /></el-icon>
        编辑项目
      </h2>
      <p class="page-description">更新项目信息，确保数据准确完整</p>
    </div>

    <el-card class="modern-card">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px" class="modern-form">
        <div class="form-grid">
          <el-form-item label="项目名称" prop="name" class="form-item">
            <el-input
              v-model="form.name"
              placeholder="请输入项目名称"
              class="modern-input"
            ></el-input>
          </el-form-item>

          <el-form-item label="状态" prop="status" class="form-item">
            <el-select v-model="form.status" placeholder="请选择状态" class="modern-select">
              <el-option label="进行中" value="in_progress"></el-option>
              <el-option label="已完成" value="completed"></el-option>
              <el-option label="已暂停" value="paused"></el-option>
            </el-select>
          </el-form-item>

          <el-form-item label="负责人" prop="manager" class="form-item">
            <el-input
              v-model="form.manager"
              placeholder="请输入负责人"
              class="modern-input"
            ></el-input>
          </el-form-item>

          <el-form-item label="开始日期" prop="startDate" class="form-item">
            <el-date-picker
              v-model="form.startDate"
              type="date"
              placeholder="请选择开始日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              class="modern-datepicker"
            >
            </el-date-picker>
          </el-form-item>

          <el-form-item label="预计完成日期" prop="endDate" class="form-item">
            <el-date-picker
              v-model="form.endDate"
              type="date"
              placeholder="请选择预计完成日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              class="modern-datepicker"
            >
            </el-date-picker>
          </el-form-item>

          <el-form-item label="项目预算(kg)" prop="budget" class="form-item">
            <el-input-number
              v-model="form.budget"
              :min="0"
              :precision="2"
              controls-position="right"
              placeholder="请输入项目预算(kg)"
              class="modern-input-number"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item label="实际消耗(kg)" prop="actualCost" class="form-item">
            <el-input-number
              v-model="form.actualCost"
              :min="0"
              :precision="2"
              controls-position="right"
              placeholder="请输入实际消耗(kg)"
              class="modern-input-number"
              style="width: 100%"
            />
          </el-form-item>
        </div>

        <el-form-item label="项目描述" prop="description" class="form-item full-width">
          <el-input
            v-model="form.description"
            type="textarea"
            placeholder="请输入项目描述"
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
            提交更新
          </el-button>
          <el-button @click="handleCancel" class="modern-button">
            <el-icon><Close /></el-icon>
            取消
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';

import { getProjectById, updateProject } from '@/api/project';

export default {
  name: 'ProjectEdit',
  setup() {
    const route = useRoute();
    const router = useRouter();
    const formRef = ref(null);
    const submitLoading = ref(false);

    // 表单数据
    const form = reactive({
      id: null,
      name: '',
      description: '',
      status: '进行中',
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
          callback(new Error('预计完成日期不能早于开始日期'));
          return;
        }
      }
      callback();
    };

    // 表单验证规则
    const rules = {
      name: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
      status: [{ required: true, message: '请选择状态', trigger: 'change' }],
      manager: [{ required: true, message: '请输入负责人', trigger: 'blur' }],
      startDate: [
        { required: true, message: '请选择开始日期', trigger: 'change' },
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
          ElMessage.error(response.msg || '获取项目详情失败');
        }
      } catch (error) {
        ElMessage.error('获取项目详情失败');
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
              ElMessage.success('更新成功');
              router.push('/projects');
            } else {
              ElMessage.error(response.msg || '更新失败');
            }
          } catch (error) {
            ElMessage.error('更新失败');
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
