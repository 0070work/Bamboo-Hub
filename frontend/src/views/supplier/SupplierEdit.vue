<template>
  <div class="supplier-edit">
    <div class="page-header">
      <h2 class="page-title">
        <el-icon class="title-icon"><Edit /></el-icon>
        编辑供应商
      </h2>
      <p class="page-description">更新供应商信息，确保数据准确完整</p>
    </div>
    
    <el-card class="modern-card">
      <el-form 
        ref="formRef" 
        :model="form" 
        :rules="rules" 
        label-width="120px"
        class="modern-form"
      >
        <div class="form-grid">
          <el-form-item label="供应商名称" prop="name" class="form-item">
            <el-input 
              v-model="form.name"
              placeholder="请输入供应商名称"
              class="modern-input"
            />
          </el-form-item>
          
          <el-form-item label="联系人" prop="contactPerson" class="form-item">
            <el-input 
              v-model="form.contactPerson"
              placeholder="请输入联系人姓名"
              class="modern-input"
            />
          </el-form-item>
          
          <el-form-item label="联系电话" prop="phone" class="form-item">
            <el-input 
              v-model="form.phone"
              placeholder="请输入联系电话"
              class="modern-input"
            />
          </el-form-item>
          
          <el-form-item label="邮箱" prop="email" class="form-item">
            <el-input 
              v-model="form.email"
              placeholder="请输入邮箱地址"
              class="modern-input"
            />
          </el-form-item>
          
          <el-form-item label="地址" prop="address" class="form-item full-width">
            <el-input 
              v-model="form.address"
              placeholder="请输入详细地址"
              class="modern-input"
            />
          </el-form-item>
          
          <el-form-item label="描述" prop="description" class="form-item full-width">
            <el-input 
              v-model="form.description" 
              type="textarea"
              :rows="4"
              placeholder="请输入供应商描述"
              class="modern-textarea"
            />
          </el-form-item>
        </div>
        
        <el-form-item class="form-actions">
          <el-button 
            @click="onSubmit" 
            :loading="loading"
            class="modern-button primary"
          >
            <el-icon><Check /></el-icon>
            提交更新
          </el-button>
          <el-button 
            @click="onCancel"
            class="modern-button"
          >
            <el-icon><Close /></el-icon>
            取消
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'

import { getSupplierById, updateSupplier } from '@/api/supplier'

export default {
  name: 'SupplierEditView',
  props: ['id'],
  setup(props) {
    const router = useRouter()
    const route = useRoute()
    const formRef = ref(null)
    const loading = ref(false)
    
    const form = reactive({
      id: null,
      name: '',
      contactPerson: '',
      phone: '',
      email: '',
      address: '',
      description: ''
    })
    
    const rules = {
      name: [
        { required: true, message: '请输入供应商名称', trigger: 'blur' }
      ],
      contactPerson: [
        { required: true, message: '请输入联系人', trigger: 'blur' }
      ],
      phone: [
        { required: true, message: '请输入联系电话', trigger: 'blur' }
      ]
    }
    
    // 获取供应商详情
    const fetchSupplierDetail = () => {
      const supplierId = props.id || route.params.id
      if (!supplierId) {
        ElMessage.error('参数错误')
        router.push('/suppliers')
        return
      }
      
      getSupplierById(supplierId)
        .then(response => {
          if (response.code === 200 && response.data) {
            Object.assign(form, response.data)
          } else {
            ElMessage.error(response.msg || '获取供应商信息失败')
            router.push('/suppliers')
          }
        })
        .catch(() => {
          ElMessage.error('获取供应商信息失败')
          router.push('/suppliers')
        })
    }
    
    const onSubmit = () => {
      formRef.value.validate((valid) => {
        if (valid) {
          loading.value = true
          updateSupplier(form)
            .then(response => {
              if (response.code === 200) {
                ElMessage.success('更新成功')
                router.push('/suppliers')
              } else {
                ElMessage.error(response.msg || '更新失败')
              }
            })
            .catch(() => {
              ElMessage.error('更新失败')
            })
            .finally(() => {
              loading.value = false
            })
        }
      })
    }
    
    const onCancel = () => {
      router.push('/suppliers')
    }
    
    onMounted(() => {
      fetchSupplierDetail()
    })
    
    return {
      formRef,
      form,
      rules,
      loading,
      onSubmit,
      onCancel
    }
  }
}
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