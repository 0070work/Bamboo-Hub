<template>
  <div class="supplier-edit">
    <div class="page-header">
      <h2 class="page-title">
        <el-icon class="title-icon"><Edit /></el-icon>
        {{ $t('supplier.editTitle') }}
      </h2>
      <p class="page-description">{{ $t('supplier.editDescription') }}</p>
    </div>

    <el-card class="modern-card">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" class="modern-form">
        <div class="form-grid">
          <el-form-item :label="$t('supplier.name')" prop="name" class="form-item">
            <el-input v-model="form.name" :placeholder="$t('supplier.namePlaceholder')" class="modern-input" />
          </el-form-item>

          <el-form-item :label="$t('supplier.contact')" prop="contactPerson" class="form-item">
            <el-input
              v-model="form.contactPerson"
              :placeholder="$t('supplier.contactPlaceholder')"
              class="modern-input"
            />
          </el-form-item>

          <el-form-item :label="$t('supplier.phone')" prop="phone" class="form-item">
            <el-input v-model="form.phone" :placeholder="$t('supplier.phonePlaceholder')" class="modern-input" />
          </el-form-item>

          <el-form-item :label="$t('supplier.email')" prop="email" class="form-item">
            <el-input v-model="form.email" :placeholder="$t('supplier.emailPlaceholder')" class="modern-input" />
          </el-form-item>

          <el-form-item :label="$t('supplier.address')" prop="address" class="form-item full-width">
            <el-input v-model="form.address" :placeholder="$t('supplier.addressPlaceholder')" class="modern-input" />
          </el-form-item>

          <el-form-item :label="$t('supplier.description')" prop="description" class="form-item full-width">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="4"
              :placeholder="$t('supplier.descriptionPlaceholder')"
              class="modern-textarea"
            />
          </el-form-item>
        </div>

        <el-form-item class="form-actions">
          <el-button @click="onSubmit" :loading="loading" class="modern-button primary">
            <el-icon><Check /></el-icon>
            {{ $t('common.save') }}
          </el-button>
          <el-button @click="onCancel" class="modern-button">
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
import { useRouter, useRoute } from 'vue-router';
import { useI18n } from 'vue-i18n';
import { ElMessage } from 'element-plus';

import { getSupplierById, updateSupplier } from '@/api/supplier';

export default {
  name: 'SupplierEditView',
  props: ['id'],
  setup(props) {
    const router = useRouter();
    const route = useRoute();
    const { t } = useI18n();
    const formRef = ref(null);
    const loading = ref(false);

    const form = reactive({
      id: null,
      name: '',
      contactPerson: '',
      phone: '',
      email: '',
      address: '',
      description: '',
    });

    const rules = {
      name: [{ required: true, message: t('supplier.nameRequired'), trigger: 'blur' }],
      contactPerson: [{ required: true, message: t('supplier.contactRequired'), trigger: 'blur' }],
      phone: [{ required: true, message: t('supplier.phoneRequired'), trigger: 'blur' }],
      email: [
        { required: true, message: t('supplier.emailRequired'), trigger: 'blur' },
        { type: 'email', message: t('supplier.emailFormat'), trigger: 'blur' },
      ],
    };

    // 获取供应商详情
    const fetchSupplierDetail = () => {
      const supplierId = props.id || route.params.id;
      if (!supplierId) {
        ElMessage.error(t('supplier.paramError'));
        router.push('/suppliers');
        return;
      }

      getSupplierById(supplierId)
        .then((response) => {
          if (response.code === 200 && response.data) {
            Object.assign(form, response.data);
          } else {
            ElMessage.error(response.msg || t('supplier.fetchDetailFailed'));
            router.push('/suppliers');
          }
        })
        .catch(() => {
          ElMessage.error(t('supplier.fetchDetailFailed'));
          router.push('/suppliers');
        });
    };

    const onSubmit = () => {
      formRef.value.validate((valid) => {
        if (valid) {
          loading.value = true;
          updateSupplier(form)
            .then((response) => {
              if (response.code === 200) {
                ElMessage.success(t('supplier.editSuccess'));
                router.push('/suppliers');
              } else {
                ElMessage.error(response.msg || t('supplier.editFailed'));
              }
            })
            .catch(() => {
              ElMessage.error(t('supplier.editFailed'));
            })
            .finally(() => {
              loading.value = false;
            });
        }
      });
    };

    const onCancel = () => {
      router.push('/suppliers');
    };

    onMounted(() => {
      fetchSupplierDetail();
    });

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
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.supplier-edit {
  background-color: #fff;
  padding: 20px;
  border-radius: 4px;
}
</style>
