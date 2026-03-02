<template>
  <div class="application-add">
    <div class="page-header">
      <h2 class="page-title">
        <el-icon class="title-icon"><Plus /></el-icon>
        申请耗材
      </h2>
      <p class="page-description">提交耗材申请，确保项目所需材料及时供应</p>
    </div>
    
    <el-card class="modern-card">
      <el-form 
        :model="form" 
        :rules="rules" 
        ref="formRef" 
        label-width="120px"
        class="modern-form"
      >
        <div class="form-grid">
          <el-form-item label="材料名称" prop="materialId" class="form-item">
            <el-select 
              v-model="form.materialId" 
              placeholder="请选择材料" 
              filterable
              remote
              :remote-method="searchMaterials"
              :loading="materialLoading"
              class="modern-select"
            >
              <el-option 
                v-for="item in materialOptions" 
                :key="item.id" 
                :label="item.name" 
                :value="item.id">
              </el-option>
            </el-select>
          </el-form-item>
          
          <el-form-item label="申请数量" prop="quantity" class="form-item">
            <el-input-number 
              v-model="form.quantity" 
              :min="1" 
              placeholder="请输入申请数量"
              class="modern-input-number"
            ></el-input-number>
          </el-form-item>
          
          <!-- 单位已统一为kg，无需选择 -->
          <input type="hidden" v-model="form.unit" value="kg" />
          
          <el-form-item label="供应商" prop="supplierId" class="form-item">
            <el-select 
              v-model="form.supplierId" 
              placeholder="请选择供应商" 
              filterable
              remote
              :remote-method="searchSuppliers"
              :loading="supplierLoading"
              class="modern-select"
            >
              <el-option 
                v-for="item in supplierOptions" 
                :key="item.id" 
                :label="item.name" 
                :value="item.id">
              </el-option>
            </el-select>
          </el-form-item>
          
          <el-form-item label="项目名称" prop="projectId" class="form-item">
            <el-select 
              v-model="form.projectId" 
              placeholder="请选择项目" 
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
                :value="item.id">
              </el-option>
            </el-select>
          </el-form-item>
          
          <el-form-item label="申请理由" prop="reason" class="form-item full-width">
            <el-input 
              v-model="form.reason" 
              type="textarea" 
              placeholder="请输入申请理由"
              :rows="4"
              class="modern-textarea"
            ></el-input>
          </el-form-item>
        </div>
        
        <el-form-item class="form-actions">
          <el-button 
            @click="handleSubmit" 
            :loading="submitLoading"
            class="modern-button primary"
          >
            <el-icon><Check /></el-icon>
            提交申请
          </el-button>
          <el-button 
            @click="handleCancel"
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
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import { addApplication } from '@/api/application'
import { getMaterialList } from '@/api/material'
import { getSupplierList } from '@/api/supplier'
import { getProjectList } from '@/api/project'

export default {
  name: 'ApplicationAdd',
  setup() {
    const router = useRouter()
    const formRef = ref(null)
    const submitLoading = ref(false)
    
    // 下拉选项数据
    const materialOptions = ref([])
    const supplierOptions = ref([])
    const projectOptions = ref([])
    const materialLoading = ref(false)
    const supplierLoading = ref(false)
    const projectLoading = ref(false)
    
    // 表单数据
    const form = reactive({
      materialId: '',
      quantity: 1,
      unit: 'kg',
      supplierId: '',
      projectId: '',
      reason: ''
    })
    
    // 表单验证规则
    const rules = {
      materialId: [
        { required: true, message: '请选择材料', trigger: 'change' }
      ],
      quantity: [
        { required: true, message: '请输入申请数量', trigger: 'blur' }
      ],

      supplierId: [
        { required: true, message: '请选择供应商', trigger: 'change' }
      ],
      projectId: [
        { required: true, message: '请选择项目', trigger: 'change' }
      ],
      reason: [
        { required: true, message: '请输入申请理由', trigger: 'blur' }
      ]
    }
    
    // 搜索材料
    const searchMaterials = async (query) => {
      materialLoading.value = true
      try {
        const response = await getMaterialList({ page: 1, limit: 100, name: query })
        if (response.code === 200) {
          materialOptions.value = response.data.map(item => ({
            id: item.id,
            name: `${item.name} - ${item.type} - ${item.color} - ${item.brand}`
          }))
        }
      } catch (error) {
        console.error('获取材料列表失败:', error)
      } finally {
        materialLoading.value = false
      }
    }
    
    // 搜索供应商
    const searchSuppliers = async (query) => {
      supplierLoading.value = true
      try {
        const response = await getSupplierList({ page: 1, limit: 100, name: query })
        if (response.code === 200) {
          supplierOptions.value = response.data.map(item => ({
            id: item.id,
            name: item.name
          }))
        }
      } catch (error) {
        console.error('获取供应商列表失败:', error)
      } finally {
        supplierLoading.value = false
      }
    }
    
    // 搜索项目
    const searchProjects = async (query) => {
      projectLoading.value = true
      try {
        const response = await getProjectList({ page: 1, limit: 100, name: query })
        if (response.code === 200) {
          projectOptions.value = response.data.map(item => ({
            id: item.id,
            name: item.name
          }))
        }
      } catch (error) {
        console.error('获取项目列表失败:', error)
      } finally {
        projectLoading.value = false
      }
    }
    
    // 提交表单
    const handleSubmit = () => {
      formRef.value.validate(async (valid) => {
        if (valid) {
          submitLoading.value = true
          try {
            const response = await addApplication(form)
            if (response.code === 200) {
              ElMessage.success('申请提交成功')
              router.push('/my-applications')
            } else {
              ElMessage.error(response.msg || '申请提交失败')
            }
          } catch (error) {
            ElMessage.error('申请提交失败')
          } finally {
            submitLoading.value = false
          }
        }
      })
    }
    
    // 取消
    const handleCancel = () => {
      router.push('/my-applications')
    }
    
    // 组件挂载时加载默认数据
    onMounted(() => {
      searchMaterials('')
      searchSuppliers('')
      searchProjects('')
    })
    
    return {
      formRef,
      submitLoading,
      materialOptions,
      supplierOptions,
      projectOptions,
      materialLoading,
      supplierLoading,
      projectLoading,
      form,
      rules,
      searchMaterials,
      searchSuppliers,
      searchProjects,
      handleSubmit,
      handleCancel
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
</style>