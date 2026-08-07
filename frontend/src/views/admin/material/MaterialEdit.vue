<template>
  <div class="material-edit">
    <div class="page-title">
      <el-icon><Edit /></el-icon>
      <span>{{ $t('material.editTitle') }}</span>
    </div>

    <el-card class="material-card">
      <el-form ref="formRef" :model="form" :rules="rules" class="material-form">
        <div class="form-grid">
          <el-form-item :label="$t('material.name')" prop="name" class="form-item">
            <el-input v-model="form.name" :placeholder="$t('material.namePlaceholder')" size="large" />
          </el-form-item>

          <el-form-item :label="$t('material.category')" prop="type" class="form-item">
            <el-input v-model="form.type" :placeholder="$t('material.categoryPlaceholder')" size="large" />
          </el-form-item>

          <el-form-item :label="$t('material.brand')" prop="brand" class="form-item">
            <el-input v-model="form.brand" :placeholder="$t('material.brandPlaceholder')" size="large" />
          </el-form-item>

          <el-form-item :label="$t('material.color')" prop="color" class="form-item">
            <el-input v-model="form.color" :placeholder="$t('material.colorPlaceholder')" size="large" />
          </el-form-item>

          <el-form-item :label="$t('material.weight')" prop="weight" class="form-item">
            <el-input-number
              v-model="form.weight"
              :min="0"
              :precision="2"
              controls-position="right"
              size="large"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item :label="$t('material.meltingPoint')" prop="meltingPoint" class="form-item">
            <el-input-number
              v-model="form.meltingPoint"
              :min="0"
              :precision="2"
              controls-position="right"
              size="large"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item :label="$t('material.diameter')" prop="diameter" class="form-item">
            <el-input-number
              v-model="form.diameter"
              :min="0"
              :precision="2"
              controls-position="right"
              size="large"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item :label="$t('material.price')" prop="unitPrice" class="form-item">
            <el-input-number
              v-model="form.unitPrice"
              :min="0"
              :precision="2"
              controls-position="right"
              size="large"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item :label="$t('material.supplierId')" prop="supplierId" class="form-item">
            <el-input-number
              v-model="form.supplierId"
              :min="0"
              controls-position="right"
              size="large"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item :label="$t('material.description')" prop="description" class="form-item full-width">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="4"
              :placeholder="$t('material.descriptionPlaceholder')"
              size="large"
            />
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
            <span>{{ $t('common.update') }}</span>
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
import { ref, reactive, onMounted } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';

import { getMaterialById, updateMaterial } from '@/api/material';

export default {
  name: 'MaterialEditView',
  props: ['id'],
  setup(props) {
    const { t } = useI18n();
    const router = useRouter();
    const route = useRoute();
    const formRef = ref(null);
    const loading = ref(false);

    const form = reactive({
      id: null,
      name: '',
      type: '',
      brand: '',
      color: '',
      weight: 0,
      meltingPoint: null,
      diameter: null,
      unitPrice: 0,
      supplierId: null,
      description: '',
    });

    const rules = {
      name: [{ required: true, message: t('material.nameRequired'), trigger: 'blur' }],
      type: [{ required: true, message: t('material.categoryRequired'), trigger: 'blur' }],
      meltingPoint: [{ required: false, message: t('material.meltingPointRequired'), trigger: 'blur' }],
      diameter: [{ required: false, message: t('material.diameterRequired'), trigger: 'blur' }],
      unitPrice: [{ required: true, message: t('material.priceRequired'), trigger: 'blur' }],
    };

    // 获取材料详情
    const fetchMaterialDetail = () => {
      const materialId = props.id || route.params.id;
      if (!materialId) {
        ElMessage.error(t('material.paramError'));
        router.push('/materials');
        return;
      }

      getMaterialById(materialId)
        .then((response) => {
          if (response.code === 200 && response.data) {
            Object.assign(form, response.data);
          } else {
            ElMessage.error(response.msg || t('material.fetchDetailFailed'));
            router.push('/materials');
          }
        })
        .catch(() => {
          ElMessage.error(t('material.fetchDetailFailed'));
          router.push('/materials');
        });
    };

    const onSubmit = () => {
      formRef.value.validate((valid) => {
        if (valid) {
          loading.value = true;
          // 转换数值类型为字符串，以匹配后端BigDecimal类型
          const submitData = {
            ...form,
            weight: form.weight.toString(),
            meltingPoint: form.meltingPoint ? form.meltingPoint.toString() : null,
            diameter: form.diameter ? form.diameter.toString() : null,
            unitPrice: form.unitPrice.toString(),
          };
          updateMaterial(submitData)
            .then((response) => {
              if (response.code === 200) {
                ElMessage.success(t('material.editSuccess'));
                router.push('/materials');
              } else {
                ElMessage.error(response.msg || t('material.editFailed'));
              }
            })
            .catch((error) => {
              console.error(t('material.editFailed'), error);
              ElMessage.error(t('material.editFailed'));
            })
            .finally(() => {
              loading.value = false;
            });
        }
      });
    };

    const onCancel = () => {
      router.push('/materials');
    };

    onMounted(() => {
      fetchMaterialDetail();
    });

    return {
      formRef,
      form,
      rules,
      loading,
      onSubmit,
      onCancel,
      t,
    };
  },
};
</script>

<style scoped>
.material-edit {
  padding: 24px;
  min-height: calc(100vh - 120px);
}

.material-card {
  border-radius: calc(var(--border-radius) + 4px);
  overflow: hidden;
}

/* 表单样式 */
.material-form {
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

.form-item.full-width {
  grid-column: 1 / -1;
}

.material-form .el-form-item {
  margin-bottom: 0;
}

.material-form .el-form-item__label {
  font-weight: 500;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.material-form .el-input__inner,
.material-form .el-input-number,
.material-form .el-date-picker__input {
  border-radius: var(--border-radius);
  transition: var(--transition);
}

.material-form .el-input__inner:focus,
.material-form .el-input-number.is-focus .el-input__inner {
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
  .material-edit {
    padding: 16px;
    min-height: calc(100vh - 100px);
  }

  .material-form {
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
