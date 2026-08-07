<template>
  <div class="application-add">
    <div class="page-header">
      <h2 class="page-title">
        <el-icon class="title-icon"><Plus /></el-icon>
        {{ $t('application.addTitle') }}
      </h2>
      <p class="page-description">{{ $t('application.addDescription') }}</p>
    </div>

    <el-card class="modern-card">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px" class="modern-form">
        <div class="form-grid">
          <el-form-item :label="$t('application.material')" prop="materialId" class="form-item">
            <el-select
              v-model="form.materialId"
              :placeholder="$t('application.materialPlaceholder')"
              filterable
              remote
              :remote-method="searchMaterials"
              :loading="materialLoading"
              class="modern-select"
              @change="onMaterialChange"
            >
              <el-option
                v-for="item in materialOptions"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              >
                <span style="float: left">{{ item.name }}</span>
                <span style="float: right; color: #8492a6; font-size: 13px"
                  >{{ $t('userQuery.stock') }}：{{ item.stockQuantity }}kg</span
                >
              </el-option>
            </el-select>
          </el-form-item>

          <el-form-item :label="$t('application.quantity')" prop="quantity" class="form-item">
            <el-input-number
              v-model="form.quantity"
              :min="1"
              :max="currentMaterialStock"
              :placeholder="$t('application.quantityPlaceholder')"
              class="modern-input-number"
            ></el-input-number>
            <div v-if="currentMaterialStock > 0" class="stock-hint">
              {{ $t('application.currentStock') }}：{{ currentMaterialStock }}kg
            </div>
          </el-form-item>

          <!-- 单位已统一为kg，无需选择 -->
          <input type="hidden" v-model="form.unit" value="kg" />

          <el-form-item :label="$t('project.name')" prop="projectId" class="form-item">
            <el-select
              v-model="form.projectId"
              :placeholder="$t('application.projectPlaceholder')"
              filterable
              remote
              :remote-method="searchProjects"
              :loading="projectLoading"
              class="modern-select"
            >
              <el-option
                v-for="item in projectOptions"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              >
              </el-option>
            </el-select>
          </el-form-item>

          <el-form-item :label="$t('application.reason')" prop="reason" class="form-item full-width">
            <el-input
              v-model="form.reason"
              type="textarea"
              :placeholder="$t('application.reasonPlaceholder')"
              :rows="4"
              class="modern-textarea"
            ></el-input>
          </el-form-item>
        </div>

        <el-form-item class="form-actions">
          <el-button @click="handleSubmit" :loading="submitLoading" class="modern-button primary">
            <el-icon><Check /></el-icon>
            {{ $t('application.submit') }}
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
import { useI18n } from 'vue-i18n';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';

import { addApplication } from '@/api/application';
import { getMaterialStockList } from '@/api/material';
import { getProjectList } from '@/api/project';

export default {
  name: 'ApplicationAdd',
  setup() {
    const { t } = useI18n();
    const router = useRouter();
    const formRef = ref(null);
    const submitLoading = ref(false);

    // 下拉选项数据
    const materialOptions = ref([]);
    const projectOptions = ref([]);
    const materialLoading = ref(false);
    const projectLoading = ref(false);

    // 当前选中材料的库存
    const currentMaterialStock = ref(0);

    // 表单数据 - 与 material_application 表字段对应
    const form = reactive({
      materialId: '', // 材料 ID
      quantity: 1, // 申请数量
      unit: 'kg', // 单位
      projectId: '', // 项目 ID
      reason: '', // 申请理由 (对应 application_reason)
    });

    // 表单验证规则
    const rules = {
      materialId: [{ required: true, message: t('application.materialRequired'), trigger: 'change' }],
      quantity: [{ required: true, message: t('application.quantityRequired'), trigger: 'blur' }],
      projectId: [{ required: true, message: t('application.projectRequired'), trigger: 'change' }],
      reason: [{ required: true, message: t('application.reasonRequired'), trigger: 'blur' }],
    };

    // 搜索材料
    const searchMaterials = async (query) => {
      materialLoading.value = true;
      try {
        const response = await getMaterialStockList({ page: 1, limit: 100, keyword: query });
        if (response.code === 200) {
          materialOptions.value = response.data.map((item) => ({
            id: item.id,
            name: `${item.name} - ${item.type} - ${item.color} - ${item.brand}`,
            stockQuantity: item.stockQuantity || 0,
          }));
        }
      } catch (error) {
        console.error('获取材料列表失败:', error);
      } finally {
        materialLoading.value = false;
      }
    };

    // 材料选择变更时
    const onMaterialChange = (materialId) => {
      // 找到选中的材料
      const selectedMaterial = materialOptions.value.find((item) => item.id === materialId);
      if (selectedMaterial) {
        currentMaterialStock.value = selectedMaterial.stockQuantity;

        // 重置数量选择
        form.quantity = 1;
      }
    };

    // 搜索项目
    const searchProjects = async (query) => {
      projectLoading.value = true;
      try {
        const response = await getProjectList({ page: 1, limit: 100, name: query });
        if (response.code === 200) {
          projectOptions.value = response.data.map((item) => ({
            id: item.id,
            name: item.name,
          }));
        }
      } catch (error) {
        console.error('获取项目列表失败:', error);
      } finally {
        projectLoading.value = false;
      }
    };

    // 提交表单
    const handleSubmit = () => {
      formRef.value.validate(async (valid) => {
        if (valid) {
          submitLoading.value = true;
          try {
            const response = await addApplication(form);
            if (response.code === 200) {
              ElMessage.success(t('application.addSuccess'));
              router.push('/my-applications');
            } else {
              ElMessage.error(response.msg || t('application.addFailed'));
            }
          } catch {
            ElMessage.error(t('application.addFailed'));
          } finally {
            submitLoading.value = false;
          }
        }
      });
    };

    // 取消
    const handleCancel = () => {
      router.push('/my-applications');
    };

    // 组件挂载时加载默认数据
    onMounted(() => {
      searchMaterials('');
      searchProjects('');
    });

    return {
      formRef,
      submitLoading,
      materialOptions,
      projectOptions,
      materialLoading,
      projectLoading,
      currentMaterialStock,
      form,
      rules,
      searchMaterials,
      onMaterialChange,
      searchProjects,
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

.stock-hint {
  margin-top: 8px;
  font-size: 12px;
  color: #67c23a;
  line-height: 1.5;
}

.stock-hint.warning {
  color: #e6a23c;
}
</style>
