<template>
  <div class="project-detail">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>项目详情</span>
          <el-button @click="handleBack">返回</el-button>
        </div>
      </template>

      <!-- 项目基本信息 -->
      <el-descriptions :column="2" border>
        <el-descriptions-item label="项目ID">{{ projectDetail.id }}</el-descriptions-item>
        <el-descriptions-item label="项目名称">{{ projectDetail.name }}</el-descriptions-item>
        <el-descriptions-item label="项目描述">{{ projectDetail.description }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ projectDetail.status }}</el-descriptions-item>
        <el-descriptions-item label="负责人">{{ projectDetail.manager }}</el-descriptions-item>
        <el-descriptions-item label="开始日期">{{ projectDetail.startDate }}</el-descriptions-item>
        <el-descriptions-item label="预计完成日期">{{ projectDetail.endDate }}</el-descriptions-item>
        <el-descriptions-item label="项目预算">{{ projectDetail.budget || 0 }} kg</el-descriptions-item>
        <el-descriptions-item label="实际消耗">{{ projectDetail.actualCost || 0 }} kg</el-descriptions-item>
        <el-descriptions-item label="预算状态">
          <el-tag
            :type="projectDetail.actualCost && projectDetail.budget ? (projectDetail.actualCost > projectDetail.budget ? 'danger' : 'success') : 'info'"
            effect="dark"
          >
            {{ projectDetail.actualCost && projectDetail.budget ? (projectDetail.actualCost > projectDetail.budget ? '超预算' : '预算内') : '未设置预算' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ projectDetail.createTime }}</el-descriptions-item>
      </el-descriptions>

      <!-- 项目统计信息 -->
      <el-card class="statistic-card" shadow="never">
        <template #header>
          <span>项目统计</span>
        </template>
        <el-row :gutter="20">
          <el-col :span="6">
            <el-statistic title="总申请数" :value="statistics.totalApplications" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="未审批申请" :value="statistics.pendingApplications" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="已批准申请" :value="statistics.approvedApplications" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="总消耗量" :value="statistics.totalConsumption" suffix="kg" />
          </el-col>
        </el-row>
      </el-card>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProjectById } from '@/api/project'
import { getProjectStatistics } from '@/api/project'

export default {
  name: 'ProjectDetailView',
  setup() {
    const route = useRoute()
    const router = useRouter()
    const loading = ref(false)

    // 项目详情数据
    const projectDetail = reactive({
      id: null,
      name: '',
      description: '',
      status: '',
      manager: '',
      startDate: '',
      endDate: '',
      createTime: ''
    })

    // 项目统计信息
    const statistics = reactive({
      totalApplications: 0,
      pendingApplications: 0,
      approvedApplications: 0,
      totalConsumption: 0
    })

    // 获取项目详情
    const fetchProjectDetail = async () => {
      const projectId = route.params.id
      if (!projectId) {
        ElMessage.error('参数错误')
        router.push('/projects')
        return
      }

      try {
        loading.value = true
        // 获取项目基本信息
        const projectResponse = await getProjectById(projectId)
        if (projectResponse.code === 200) {
          Object.assign(projectDetail, projectResponse.data)
        } else {
          ElMessage.error(projectResponse.msg || '获取项目详情失败')
          router.push('/projects')
          return
        }

        // 获取项目统计信息
        const statisticsResponse = await getProjectStatistics(projectId)
        if (statisticsResponse.code === 200) {
          Object.assign(statistics, statisticsResponse.data)
        } else {
          ElMessage.error(statisticsResponse.msg || '获取项目统计信息失败')
        }
      } catch (error) {
        ElMessage.error('获取项目信息失败')
      } finally {
        loading.value = false
      }
    }

    // 返回上一页
    const handleBack = () => {
      router.go(-1)
    }

    onMounted(() => {
      fetchProjectDetail()
    })

    return {
      projectDetail,
      statistics,
      loading,
      handleBack
    }
  }
}
</script>

<style scoped>
.project-detail {
  padding: 20px;
}

.statistic-card {
  margin-top: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>