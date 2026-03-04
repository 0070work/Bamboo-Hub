<template>
  <div class="material-edit">
    <div class="page-title">
      <el-icon><Edit /></el-icon>
      <span>编辑材料</span>
    </div>
    
    <el-card class="material-card">
      <el-form 
        ref="formRef" 
        :model="form" 
        :rules="rules" 
        class="material-form"
      >
        <div class="form-grid">
          <el-form-item label="材料名称" prop="name" class="form-item">
            <el-input v-model="form.name" placeholder="请输入材料名称" size="large" />
          </el-form-item>
          
          <el-form-item label="材料类型" prop="type" class="form-item">
            <el-input v-model="form.type" placeholder="请输入材料类型" size="large" />
          </el-form-item>
          
          <el-form-item label="品牌" prop="brand" class="form-item">
            <el-input v-model="form.brand" placeholder="请输入品牌" size="large" />
          </el-form-item>
          
          <el-form-item label="颜色" prop="color" class="form-item">
            <el-input v-model="form.color" placeholder="请输入颜色" size="large" />
          </el-form-item>
          
          <el-form-item label="重量(kg)" prop="weight" class="form-item">
            <el-input-number 
              v-model="form.weight" 
              :min="0" 
              :precision="2" 
              controls-position="right" 
              size="large"
              style="width: 100%"
            />
          </el-form-item>
          
          <el-form-item label="熔点(°C)" prop="meltingPoint" class="form-item">
            <el-input-number 
              v-model="form.meltingPoint" 
              :min="0" 
              :precision="2" 
              controls-position="right" 
              size="large"
              style="width: 100%"
            />
          </el-form-item>
          
          <el-form-item label="直径(mm)" prop="diameter" class="form-item">
            <el-input-number 
              v-model="form.diameter" 
              :min="0" 
              :precision="2" 
              controls-position="right" 
              size="large"
              style="width: 100%"
            />
          </el-form-item>
          
          <el-form-item label="库存数量" prop="stockQuantity" class="form-item">
            <el-input-number 
              v-model="form.stockQuantity" 
              :min="0" 
              controls-position="right" 
              size="large"
              style="width: 100%"
            />
          </el-form-item>
          
          <el-form-item label="单价" prop="unitPrice" class="form-item">
            <el-input-number 
              v-model="form.unitPrice" 
              :min="0" 
              :precision="2" 
              controls-position="right" 
              size="large"
              style="width: 100%"
            />
          </el-form-item>
          
          <el-form-item label="供应商ID" prop="supplierId" class="form-item">
            <el-input-number 
              v-model="form.supplierId" 
              :min="0" 
              controls-position="right" 
              size="large"
              style="width: 100%"
            />
          </el-form-item>
          
          <el-form-item label="批次号" prop="batchNumber" class="form-item">
            <el-input v-model="form.batchNumber" placeholder="请输入批次号" size="large" />
          </el-form-item>
          
          <el-form-item label="生产日期" prop="productionDate" class="form-item">
            <el-date-picker
              v-model="form.productionDate"
              type="date"
              placeholder="选择生产日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              size="large"
              style="width: 100%"
            />
          </el-form-item>
          
          <el-form-item label="有效期" prop="expiryDate" class="form-item">
            <el-date-picker
              v-model="form.expiryDate"
              type="date"
              placeholder="选择有效期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              size="large"
              style="width: 100%"
            />
          </el-form-item>
          
          <el-form-item label="描述" prop="description" class="form-item full-width">
            <el-input 
              v-model="form.description" 
              type="textarea"
              :rows="4"
              placeholder="请输入材料描述"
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
            <span>更新</span>
          </el-button>
          <el-button 
            type="danger" 
            size="large" 
            @click="onCancel"
            class="cancel-button"
          >
            <el-icon><ArrowLeft /></el-icon>
            <span>取消</span>
          </el-button>
        </div>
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
          // 转换数值类型为字符串，以匹配后端BigDecimal类型
          const submitData = {
            ...form,
            weight: form.weight.toString(),
            meltingPoint: form.meltingPoint ? form.meltingPoint.toString() : null,
            diameter: form.diameter ? form.diameter.toString() : null,
            unitPrice: form.unitPrice.toString()
          }
          updateMaterial(submitData)
            .then(response => {
              if (response.code === 200) {
                ElMessage.success('更新成功')
                router.push('/materials')
              } else {
                ElMessage.error(response.msg || '更新失败')
              }
            })
            .catch((error) => {
              console.error('更新失败:', error)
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