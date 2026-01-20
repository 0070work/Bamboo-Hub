<template>
  <div class="inventory-edit">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>编辑库存记录</span>
        </div>
      </template>
      
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="材料" prop="materialId">
          <el-select v-model="form.materialId" placeholder="请选择材料" filterable>
            <el-option
              v-for="material in materials"
              :key="material.id"
              :label="material.name"
              :value="material.id">
            </el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="项目" prop="projectId">
          <el-select v-model="form.projectId" placeholder="请选择项目" filterable>
            <el-option
              v-for="project in projects"
              :key="project.id"
              :label="project.name"
              :value="project.id">
            </el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio label="in">入库</el-radio>
            <el-radio label="out">出库</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="form.quantity" :min="0" placeholder="请输入数量"></el-input-number>
        </el-form-item>
        
        <!-- 单位已统一为kg，无需选择 -->
        <input type="hidden" v-model="form.unit" value="kg" />
        
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注"></el-input>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading">提交</el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getInventoryById, updateInventory } from '@/api/inventory'
import { getMaterialList } from '@/api/material'
import { getProjectList } from '@/api/project'

export default {
  name: 'InventoryEdit',
  setup() {
    const route = useRoute()
    const router = useRouter()
    const formRef = ref(null)
    const submitLoading = ref(false)
    const materials = ref([])
    const projects = ref([])
    
    // 表单数据
    const form = reactive({
      id: null,
      materialId: null,
      projectId: null,
      type: 'in', // 默认为入库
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
        { required: true, message: '请选择项目', trigger: 'change' }
      ],
      quantity: [
        { required: true, message: '请输入数量', trigger: 'blur' }
      ],

    }
    
    // 获取材料列表
    const fetchMaterials = async () => {
      try {
        const response = await getMaterialList({ page: 1, limit: 1000 })
        if (response.code === 200) {
          materials.value = response.data
        }
      } catch (error) {
        ElMessage.error('获取材料列表失败')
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
    
    // 获取库存记录详情
    const fetchInventoryDetail = async () => {
      try {
        const id = route.params.id
        const response = await getInventoryById(id)
        if (response.code === 200) {
          const data = response.data
          form.id = data.id
          form.materialId = data.materialId
          form.projectId = data.projectId
          form.quantity = data.quantity
          form.unit = data.unit
          form.remark = data.remark
        } else {
          ElMessage.error(response.msg || '获取库存记录详情失败')
        }
      } catch (error) {
        ElMessage.error('获取库存记录详情失败')
      }
    }
    
    // 提交表单
    const handleSubmit = () => {
      formRef.value.validate(async (valid) => {
        if (valid) {
          submitLoading.value = true
          try {
            const response = await updateInventory(form)
            if (response.code === 200) {
              ElMessage.success('更新成功')
              router.push('/inventory')
            } else {
              ElMessage.error(response.msg || '更新失败')
            }
          } catch (error) {
            ElMessage.error('更新失败')
          } finally {
            submitLoading.value = false
          }
        }
      })
    }
    
    // 取消
    const handleCancel = () => {
      router.push('/inventory')
    }
    
    // 初始化加载
    onMounted(() => {
      fetchMaterials()
      fetchProjects()
      fetchInventoryDetail()
    })
    
    return {
      formRef,
      submitLoading,
      materials,
      projects,
      form,
      rules,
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