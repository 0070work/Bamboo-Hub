<template>
  <div class="inventory-add">
    <div class="page-title">
      <el-icon><Plus /></el-icon>
      <span>新增库存记录</span>
    </div>
    
    <el-card class="inventory-card">
      <el-form 
        :model="form" 
        :rules="rules" 
        ref="formRef" 
        label-width="120px"
        class="inventory-form"
      >
        <div class="form-row">
          <el-form-item label="材料" prop="materialId" class="form-item">
            <el-select 
              v-model="form.materialId" 
              placeholder="请选择材料" 
              filterable
              remote
              :remote-method="searchMaterials"
              :loading="materialLoading"
              size="large"
              class="form-select"
            >
              <el-option
                v-for="material in materialOptions"
                :key="material.id"
                :label="material.name"
                :value="material.id"
              >
                <div style="display: flex; justify-content: space-between; align-items: center;">
                  <span style="font-weight: bold;">{{ material.name }}</span>
                  <div style="font-size: 12px; color: #8492a6;">
                    <span v-if="material.type">{{ material.type }}</span>
                    <span v-if="material.color" style="margin: 0 4px;">|</span>
                    <span v-if="material.color">{{ material.color }}</span>
                    <span v-if="material.brand" style="margin: 0 4px;">|</span>
                    <span v-if="material.brand">{{ material.brand }}</span>
                    <span style="margin: 0 4px;">|</span>
                    库存：{{ material.stockQuantity || 0 }}kg
                  </div>
                </div>
              </el-option>
            </el-select>
          </el-form-item>
        </div>
        
        <div class="form-row">
          <el-form-item label="批次" prop="batchId" class="form-item">
            <el-select 
              v-model="form.batchId" 
              placeholder="请选择批次（可选，不选则创建新批次）" 
              filterable
              clearable
              remote
              :remote-method="searchBatches"
              :loading="batchLoading"
              size="large"
              class="form-select"
              @change="onBatchChange"
            >
              <el-option
                v-for="batch in batchOptions"
                :key="batch.id"
                :label="batch.batchNumber"
                :value="batch.id"
              >
                <div style="display: flex; justify-content: space-between; align-items: center;">
                  <span style="font-weight: bold;">{{ batch.batchNumber }}</span>
                  <div style="font-size: 12px; color: #8492a6;">
                    <span>有效期：{{ batch.expiryDate || '无' }}</span>
                    <span style="margin: 0 4px;">|</span>
                    <span>库存：{{ batch.quantity || 0 }}kg</span>
                  </div>
                </div>
              </el-option>
            </el-select>
            <div v-if="!form.batchId" class="batch-hint">
              <el-alert
                title="不选择批次将创建新批次"
                type="info"
                :closable="false"
                show-icon
              />
            </div>
          </el-form-item>
        </div>
        
        <div class="form-row">
          <el-form-item label="数量" prop="quantity" class="form-item">
            <el-input-number 
              v-model="form.quantity" 
              :min="0" 
              placeholder="请输入数量"
              size="large"
              class="form-input-number"
            />
          </el-form-item>
        </div>
        
        <div class="form-row">
          <el-form-item label="项目" prop="projectId" class="form-item">
            <el-select 
              v-model="form.projectId" 
              placeholder="请选择项目（可选）" 
              filterable
              clearable
              size="large"
              class="form-select"
            >
              <el-option
                v-for="project in projects"
                :key="project.id"
                :label="project.name"
                :value="project.id"
              >
              </el-option>
            </el-select>
          </el-form-item>
        </div>
        
        <div class="form-row">
          <el-form-item label="类型" prop="type" class="form-item">
            <el-radio-group 
              v-model="form.type"
              class="radio-group"
            >
              <el-radio label="in" class="radio-item">入库</el-radio>
              <el-radio label="out" class="radio-item">出库</el-radio>
            </el-radio-group>
          </el-form-item>
        </div>
        
        <!-- 单位已统一为kg，无需选择 -->
        <input type="hidden" v-model="form.unit" value="kg" />
        
        <div class="form-row">
          <el-form-item label="备注" prop="remark" class="form-item full-width">
            <el-input 
              v-model="form.remark" 
              type="textarea" 
              placeholder="请输入备注"
              size="large"
              rows="3"
              class="form-textarea"
            />
          </el-form-item>
        </div>
        
        <div class="form-actions">
          <el-button 
            type="primary" 
            size="large" 
            @click="handleSubmit" 
            :loading="submitLoading"
            class="submit-button"
          >
            <el-icon><Check /></el-icon>
            <span>提交</span>
          </el-button>
          <el-button 
            size="large" 
            @click="handleCancel"
            class="cancel-button"
          >
            <el-icon><Close /></el-icon>
            <span>取消</span>
          </el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { addInventory } from '@/api/inventory'
import { getMaterialStockList } from '@/api/material'
import { getProjectList } from '@/api/project'
import { getInventoryBatchList } from '@/api/inventory'
import { Plus, Check, Close } from '@element-plus/icons-vue'

export default {
  name: 'InventoryAdd',
  setup() {
    const router = useRouter()
    const formRef = ref(null)
    const submitLoading = ref(false)
    
    // 材料和项目列表
    const materialOptions = ref([])
    const batchOptions = ref([])
    const projects = ref([])
    const materialLoading = ref(false)
    const batchLoading = ref(false)
    
    // 表单数据
    const form = reactive({
      materialId: null,
      batchId: null,
      projectId: null,
      // 默认为入库
      type: 'in',
      quantity: 0,
      unit: 'kg',
      remark: ''
    })
    
    // 表单验证规则
    const rules = {
      materialId: [
        { required: true, message: '请选择材料', trigger: 'change' }
      ],
      projectId: [
        { required: false, trigger: 'change' }  // 项目改为可选
      ],
      quantity: [
        { required: true, message: '请输入数量', trigger: 'blur' },
        { type: 'number', min: 0.01, message: '数量必须大于 0', trigger: 'blur' }
      ]
    }
    
    // 提交表单
    const handleSubmit = () => {
      formRef.value.validate(async (valid) => {
        if (valid) {
          submitLoading.value = true
          try {
            // 将类型从 'in'/'out' 转换为 '入库'/'出库'
            const submitData = {
              ...form,
              type: form.type === 'in' ? '入库' : '出库'
            }
            const response = await addInventory(submitData)
            if (response.code === 200) {
              ElMessage.success('新增成功')
              router.push('/inventory')
            } else {
              ElMessage.error(response.msg || '新增失败')
            }
          } catch (error) {
            ElMessage.error('新增失败')
          } finally {
            submitLoading.value = false
          }
        }
      })
    }
    
    // 获取材料列表
    const fetchMaterials = async () => {
      try {
        const response = await getMaterialStockList({ page: 1, limit: 1000 })
        if (response.code === 200) {
          materialOptions.value = response.data.map(item => ({
            id: item.id,
            name: item.name,
            type: item.type,
            color: item.color,
            brand: item.brand,
            stockQuantity: item.stockQuantity || 0
          }))
        }
      } catch (error) {
        ElMessage.error('获取材料列表失败')
      }
    }

    // 搜索材料
    const searchMaterials = async (query) => {
      materialLoading.value = true
      try {
        const response = await getMaterialStockList({ page: 1, limit: 100, keyword: query || '' })
        if (response.code === 200) {
          materialOptions.value = response.data.map(item => ({
            id: item.id,
            name: item.name,
            type: item.type,
            color: item.color,
            brand: item.brand,
            stockQuantity: item.stockQuantity || 0
          }))
        }
      } catch (error) {
        ElMessage.error('搜索材料失败')
      } finally {
        materialLoading.value = false
      }
    }
    
    // 搜索批次
    const searchBatches = async (query) => {
      batchLoading.value = true
      try {
        const response = await getInventoryBatchList({ page: 1, limit: 100, batchNumber: query || '' })
        if (response.code === 200) {
          batchOptions.value = response.data.map(item => ({
            id: item.id,
            batchNumber: item.batchNumber,
            expiryDate: item.expiryDate,
            quantity: item.quantity
          }))
        }
      } catch (error) {
        ElMessage.error('搜索批次失败')
      } finally {
        batchLoading.value = false
      }
    }
    
    // 批次变更时
    const onBatchChange = (batchId) => {
      if (batchId) {
        const selectedBatch = batchOptions.value.find(batch => batch.id === batchId)
        if (selectedBatch) {
          ElMessage.success(`已选择批次：${selectedBatch.batchNumber}`)
        }
      }
    }
    
    // 获取项目列表
    const fetchProjects = async () => {
      try {
        const response = await getProjectList({ page: 1, limit: 1000 })
        if (response.code === 200) {
          projects.value = response.data
        }
      } catch (error) {
        ElMessage.error('获取项目列表失败')
      }
    }
    
    // 取消
    const handleCancel = () => {
      router.push('/inventory')
    }
    
    // 初始化加载
    onMounted(() => {
      fetchMaterials()
      fetchProjects()
    })
    
    return {
      formRef,
      submitLoading,
      materialOptions,
      batchOptions,
      projects,
      materialLoading,
      batchLoading,
      form,
      rules,
      handleSubmit,
      handleCancel,
      searchMaterials,
      searchBatches,
      onBatchChange,
      Plus,
      Check,
      Close
    }
  }
}
</script>

<style scoped>
.inventory-add {
  background-color: var(--bg-color);
  padding: var(--page-padding);
  min-height: 100vh;
}

.page-title {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  font-size: var(--text-xl);
  font-weight: var(--font-bold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-lg);
  padding-bottom: var(--spacing-md);
  border-bottom: 1px solid var(--border-color);
}

.inventory-card {
  border-radius: var(--border-radius-lg);
  box-shadow: var(--box-shadow-sm);
  border: none;
  overflow: hidden;
  transition: var(--transition-all);
}

.inventory-card:hover {
  box-shadow: var(--box-shadow-md);
}

.inventory-form {
  padding: var(--spacing-xl);
}

.form-row {
  display: flex;
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-lg);
  flex-wrap: wrap;
}

.form-item {
  flex: 1;
  min-width: 250px;
}

.form-item.full-width {
  flex: 100%;
  min-width: 100%;
}

.form-select,
.form-input-number,
.form-textarea {
  width: 100%;
  border-radius: var(--border-radius-md);
  transition: var(--transition-all);
}

.form-select:focus,
.form-input-number:focus,
.form-textarea:focus {
  box-shadow: 0 0 0 2px rgba(0, 174, 66, 0.2);
}

.radio-group {
  display: flex;
  gap: var(--spacing-lg);
  align-items: center;
}

.radio-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  font-size: var(--text-sm);
}

.form-actions {
  display: flex;
  gap: var(--spacing-md);
  margin-top: var(--spacing-xl);
  padding-top: var(--spacing-lg);
  border-top: 1px solid var(--border-color);
}

.submit-button,
.cancel-button {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  padding: 0 var(--spacing-lg);
}

@media (max-width: 768px) {
  .form-row {
    flex-direction: column;
  }
  
  .form-item {
    min-width: 100%;
  }
  
  .radio-group {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--spacing-md);
  }
  
  .form-actions {
    flex-direction: column;
  }
  
  .submit-button,
.cancel-button {
  width: 100%;
  justify-content: center;
}
}

.batch-hint {
  margin-top: 8px;
  width: 100%;
}
</style>