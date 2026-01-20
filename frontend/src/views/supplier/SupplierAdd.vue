<template>
  <div class="supplier-add">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>添加供应商</span>
        </div>
      </template>
      
      <el-form 
        ref="formRef" 
        :model="form" 
        :rules="rules" 
        label-width="120px"
        style="max-width: 600px;"
      >
        <el-form-item label="供应商名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        
        <el-form-item label="联系人" prop="contactPerson">
          <el-input v-model="form.contactPerson" />
        </el-form-item>
        
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" />
        </el-form-item>
        
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" />
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input 
            v-model="form.description" 
            type="textarea"
            :rows="3"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" style="background-color: #00ae42; border-color: #00ae42;" @click="onSubmit" :loading="loading">提交</el-button>
          <el-button style="background-color: #00ae42; border-color: #00ae42;" @click="onCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { addSupplier } from '@/api/supplier'

export default {
  name: 'SupplierAddView',
  setup() {
    const router = useRouter()
    const formRef = ref(null)
    const loading = ref(false)
    
    const form = reactive({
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
    
    const onSubmit = () => {
      formRef.value.validate((valid) => {
        if (valid) {
          loading.value = true
          addSupplier(form)
            .then(response => {
              if (response.code === 200) {
                ElMessage.success('添加成功')
                router.push('/suppliers')
              } else {
                ElMessage.error(response.msg || '添加失败')
              }
            })
            .catch(() => {
              ElMessage.error('添加失败')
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

.supplier-add {
  background-color: #fff;
  padding: 20px;
  border-radius: 4px;
}
</style>