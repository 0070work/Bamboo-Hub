<template>
  <div class="inventory-add">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>新增库存记录</span>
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
          <el-button type="primary" style="background-color: #00ae42; border-color: #00ae42;" @click="handleSubmit" :loading="submitLoading">提交</el-button>
          <el-button style="background-color: #00ae42; border-color: #00ae42;" @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { addInventory } from '@/api/inventory'
import { getMaterialList } from '@/api/material'
import { getProjectList } from '@/api/project'

export default {
  name: 'InventoryAdd',
  setup() {
    const router = useRouter()
    const formRef = ref(null)
    const submitLoading = ref(false)
    
    // 材料和项目列表
    const materials = ref([])
    const projects = ref([])
    
    // 表单数据
    const form = reactive({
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
    
    // 提交表单
    const handleSubmit = () => {
      formRef.value.validate(async (valid) => {
        if (valid) {
          submitLoading.value = true
          try {
            const response = await addInventory(form)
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