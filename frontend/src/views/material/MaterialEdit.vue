<template>
  <div class="material-edit">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>编辑材料</span>
        </div>
      </template>
      
      <el-form 
        ref="formRef" 
        :model="form" 
        :rules="rules" 
        label-width="120px"
        style="max-width: 600px;"
      >
        <el-form-item label="材料名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        
        <el-form-item label="材料类型" prop="type">
          <el-input v-model="form.type" />
        </el-form-item>
        
        <el-form-item label="品牌" prop="brand">
          <el-input v-model="form.brand" />
        </el-form-item>
        
        <el-form-item label="颜色" prop="color">
          <el-input v-model="form.color" />
        </el-form-item>
        
        <el-form-item label="重量(kg)" prop="weight">
          <el-input-number 
            v-model="form.weight" 
            :min="0" 
            :precision="2" 
            controls-position="right" 
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="熔点(°C)" prop="meltingPoint">
          <el-input-number 
            v-model="form.meltingPoint" 
            :min="0" 
            :precision="2" 
            controls-position="right" 
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="直径(mm)" prop="diameter">
          <el-input-number 
            v-model="form.diameter" 
            :min="0" 
            :precision="2" 
            controls-position="right" 
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="库存数量" prop="stockQuantity">
          <el-input-number 
            v-model="form.stockQuantity" 
            :min="0" 
            controls-position="right" 
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="单价" prop="unitPrice">
          <el-input-number 
            v-model="form.unitPrice" 
            :min="0" 
            :precision="2" 
            controls-position="right" 
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="供应商ID" prop="supplierId">
          <el-input-number 
            v-model="form.supplierId" 
            :min="0" 
            controls-position="right" 
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input 
            v-model="form.description" 
            type="textarea"
            :rows="3"
          />
        </el-form-item>
        
        <el-form-item label="批次号" prop="batchNumber">
          <el-input v-model="form.batchNumber" placeholder="请输入批次号" />
        </el-form-item>
        
        <el-form-item label="生产日期" prop="productionDate">
          <el-date-picker
            v-model="form.productionDate"
            type="date"
            placeholder="选择生产日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="有效期" prop="expiryDate">
          <el-date-picker
            v-model="form.expiryDate"
            type="date"
            placeholder="选择有效期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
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
import { getMaterialById, updateMaterial } from '@/api/material'

export default {
  name: 'MaterialEditView',
  props: ['id'],
  setup(props) {
    const router = useRouter()
    const route = useRoute()
    const formRef = ref(null)
    const loading = ref(false)
    
    const form = reactive({
      id: null,
      name: '',
      type: '',
      brand: '',
      color: '',
      weight: 0,
      meltingPoint: null,
      diameter: null,
      stockQuantity: 0,
      unitPrice: 0,
      supplierId: null,
      description: '',
      batchNumber: '',
      productionDate: '',
      expiryDate: ''
    })
    
    const rules = {
      name: [
        { required: true, message: '请输入材料名称', trigger: 'blur' }
      ],
      type: [
        { required: true, message: '请输入材料类型', trigger: 'blur' }
      ],
      meltingPoint: [
        { required: false, message: '请输入熔点', trigger: 'blur' }
      ],
      diameter: [
        { required: false, message: '请输入直径', trigger: 'blur' }
      ],
      stockQuantity: [
        { required: true, message: '请输入库存数量', trigger: 'blur' }
      ],
      unitPrice: [
        { required: true, message: '请输入单价', trigger: 'blur' }
      ]
    }
    
    // 获取材料详情
    const fetchMaterialDetail = () => {
      const materialId = props.id || route.params.id
      if (!materialId) {
        ElMessage.error('参数错误')
        router.push('/materials')
        return
      }
      
      getMaterialById(materialId)
        .then(response => {
          if (response.code === 200 && response.data) {
            Object.assign(form, response.data)
          } else {
            ElMessage.error(response.msg || '获取材料信息失败')
            router.push('/materials')
          }
        })
        .catch(() => {
          ElMessage.error('获取材料信息失败')
          router.push('/materials')
        })
    }
    
    const onSubmit = () => {
      formRef.value.validate((valid) => {
        if (valid) {
          loading.value = true
          updateMaterial(form)
            .then(response => {
              if (response.code === 200) {
                ElMessage.success('更新成功')
                router.push('/materials')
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
      router.push('/materials')
    }
    
    onMounted(() => {
      fetchMaterialDetail()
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

.material-edit {
  background-color: #fff;
  padding: 20px;
  border-radius: 4px;
}
</style>