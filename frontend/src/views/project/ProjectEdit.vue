<template>
  <div class="project-edit">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>编辑项目</span>
        </div>
      </template>
      
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="项目名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入项目名称"></el-input>
        </el-form-item>
        
        <el-form-item label="项目描述" prop="description">
          <el-input v-model="form.description" type="textarea" placeholder="请输入项目描述"></el-input>
        </el-form-item>
        
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态">
            <el-option label="进行中" value="进行中"></el-option>
            <el-option label="已完成" value="已完成"></el-option>
            <el-option label="已暂停" value="已暂停"></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="负责人" prop="manager">
          <el-input v-model="form.manager" placeholder="请输入负责人"></el-input>
        </el-form-item>
        
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker
            v-model="form.startDate"
            type="date"
            placeholder="请选择开始日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD">
          </el-date-picker>
        </el-form-item>
        
        <el-form-item label="预计完成日期" prop="endDate">
          <el-date-picker
            v-model="form.endDate"
            type="date"
            placeholder="请选择预计完成日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD">
          </el-date-picker>
        </el-form-item>
        
        <el-form-item label="项目预算(kg)" prop="budget">
          <el-input-number
            v-model="form.budget"
            :min="0"
            :precision="2"
            controls-position="right"
            placeholder="请输入项目预算(kg)"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="实际消耗(kg)" prop="actualCost">
          <el-input-number
            v-model="form.actualCost"
            :min="0"
            :precision="2"
            controls-position="right"
            placeholder="请输入实际消耗(kg)"
            style="width: 100%"
          />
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
import { getProjectById, updateProject } from '@/api/project'

export default {
  name: 'ProjectEdit',
  setup() {
    const route = useRoute()
    const router = useRouter()
    const formRef = ref(null)
    const submitLoading = ref(false)
    
    // 表单数据
    const form = reactive({
      id: null,
      name: '',
      description: '',
      status: '进行中',
      manager: '',
      startDate: '',
      endDate: '',
      budget: null,
      actualCost: null
    })
    
    // 表单验证规则
    const rules = {
      name: [
        { required: true, message: '请输入项目名称', trigger: 'blur' }
      ],
      status: [
        { required: true, message: '请选择状态', trigger: 'change' }
      ],
      manager: [
        { required: true, message: '请输入负责人', trigger: 'blur' }
      ],
      startDate: [
        { required: true, message: '请选择开始日期', trigger: 'change' }
      ]
    }
    
    // 获取项目详情
    const fetchProjectDetail = async () => {
      try {
        const id = route.params.id
        const response = await getProjectById(id)
        if (response.code === 200) {
          const data = response.data
          form.id = data.id
          form.name = data.name
          form.description = data.description
          form.status = data.status
          form.manager = data.manager
          form.startDate = data.startDate
          form.endDate = data.endDate
          form.budget = data.budget
          form.actualCost = data.actualCost
        } else {
          ElMessage.error(response.msg || '获取项目详情失败')
        }
      } catch (error) {
        ElMessage.error('获取项目详情失败')
      }
    }
    
    // 提交表单
    const handleSubmit = () => {
      formRef.value.validate(async (valid) => {
        if (valid) {
          submitLoading.value = true
          try {
            const response = await updateProject(form)
            if (response.code === 200) {
              ElMessage.success('更新成功')
              router.push('/project/list')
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
      router.push('/project/list')
    }
    
    // 初始化加载
    onMounted(() => {
      fetchProjectDetail()
    })
    
    return {
      formRef,
      submitLoading,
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