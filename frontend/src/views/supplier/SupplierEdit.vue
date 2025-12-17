<template>
  <div class="supplier-edit">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>编辑供应商</span>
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
          <el-button type="primary" @click="onSubmit" :loading="loading">更新</el-button>
          <el-button @click="onCancel">取消</el-button>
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