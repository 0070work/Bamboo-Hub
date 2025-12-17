<template>
  <div class="inventory-add">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>新增库存记录</span>
        </div>
      </template>
      
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="材料名称" prop="materialName">
          <el-input v-model="form.materialName" placeholder="请输入材料名称"></el-input>
        </el-form-item>
        
        <el-form-item label="项目名称" prop="projectName">
          <el-input v-model="form.projectName" placeholder="请输入项目名称"></el-input>
        </el-form-item>
        
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="form.quantity" :min="0" placeholder="请输入数量"></el-input-number>
        </el-form-item>
        
        <el-form-item label="单位" prop="unit">
          <el-select v-model="form.unit" placeholder="请选择单位">
            <el-option label="克(g)" value="g"></el-option>
            <el-option label="千克(kg)" value="kg"></el-option>
            <el-option label="米(m)" value="m"></el-option>
            <el-option label="卷" value="卷"></el-option>
            <el-option label="件" value="件"></el-option>
          </el-select>
        </el-form-item>
        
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
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { addInventory } from '@/api/inventory'

export default {
  name: 'InventoryAdd',
  setup() {
    const router = useRouter()
    const formRef = ref(null)
    const submitLoading = ref(false)
    
    // 表单数据
    const form = reactive({
      materialName: '',
      projectName: '',
      quantity: 0,
      unit: '',
      remark: ''
    })
    
    // 表单验证规则
    const rules = {
      materialName: [
        { required: true, message: '请输入材料名称', trigger: 'blur' }
      ],
      projectName: [
        { required: true, message: '请输入项目名称', trigger: 'blur' }
      ],
      quantity: [
        { required: true, message: '请输入数量', trigger: 'blur' }
      ],
      unit: [
        { required: true, message: '请选择单位', trigger: 'change' }
      ]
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
    
    // 取消
    const handleCancel = () => {
      router.push('/inventory')
    }
    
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