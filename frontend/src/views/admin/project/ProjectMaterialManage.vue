<template>
  <div class="project-material-manage">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="page-title-left">
        <el-button class="back-button" @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          <span></span>
        </el-button>
        <div class="page-title">
          <el-icon class="title-icon"><Box /></el-icon>
          <span class="title-text">项目材料管理</span>
        </div>
      </div>
      <el-tag type="info" effect="plain" class="page-tag">
        <el-icon><InfoFilled /></el-icon>
        <span>{{ projectName || '加载中...' }}</span>
      </el-tag>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon blue">
            <el-icon><Collection /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.totalMaterials }}</div>
            <div class="stat-label">材料种类</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon orange">
            <el-icon><Upload /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ formatNumber(stats.totalOut) }} kg</div>
            <div class="stat-label">已领取总量</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon green">
            <el-icon><Check /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ formatNumber(stats.totalConsumed) }} kg</div>
            <div class="stat-label">已消耗</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon purple">
            <el-icon><Box /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ formatNumber(stats.totalInUse) }} kg</div>
            <div class="stat-label">使用中</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 材料列表 -->
    <el-card class="material-list-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="header-title">材料使用明细</span>
          <div class="header-actions">
            <el-button type="primary" size="small" @click="handleAddMaterial">
              <el-icon><Plus /></el-icon>
              <span>领用材料</span>
            </el-button>
            <el-button size="small" @click="fetchProjectMaterials">
              <el-icon><Refresh /></el-icon>
              <span>刷新</span>
            </el-button>
          </div>
        </div>
      </template>

      <el-table
        :data="materialList"
        style="width: 100%"
        v-loading="loading"
        stripe
        border
        class="material-table"
      >
        <el-table-column prop="materialName" label="材料名称" min-width="150" />

        <el-table-column prop="batchNumber" label="批次号" min-width="120">
          <template #default="scope">
            <el-tag v-if="scope.row.batchNumber" type="info" size="small">
              {{ scope.row.batchNumber }}
            </el-tag>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>

        <el-table-column prop="quantity" label="领取数量" min-width="100" align="right">
          <template #default="scope">
            <span class="quantity-out">{{ formatNumber(scope.row.quantity) }} kg</span>
          </template>
        </el-table-column>

        <el-table-column prop="consumedQuantity" label="已消耗" min-width="100" align="right">
          <template #default="scope">
            <span class="quantity-consumed"
              >{{ formatNumber(scope.row.consumedQuantity || 0) }} kg</span
            >
          </template>
        </el-table-column>

        <el-table-column prop="returnedQuantity" label="已归还" min-width="100" align="right">
          <template #default="scope">
            <span class="quantity-returned"
              >{{ formatNumber(scope.row.returnedQuantity || 0) }} kg</span
            >
          </template>
        </el-table-column>

        <el-table-column label="剩余" min-width="100" align="right">
          <template #default="scope">
            <span :class="['quantity-remaining', { zero: getRemainingQuantity(scope.row) <= 0 }]">
              {{ formatNumber(getRemainingQuantity(scope.row)) }} kg
            </span>
          </template>
        </el-table-column>

        <el-table-column prop="lifecycleStatus" label="状态" min-width="100" align="center">
          <template #default="scope">
            <el-tag :type="getLifecycleStatusType(scope.row.lifecycleStatus)" size="small">
              {{ getLifecycleStatusText(scope.row.lifecycleStatus) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="operatorName" label="操作人" min-width="100" />

        <el-table-column prop="createTime" label="领取时间" min-width="150">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="280" align="center" fixed="right">
          <template #default="scope">
            <div class="action-buttons">
              <el-button
                v-if="canConsume(scope.row)"
                type="success"
                size="small"
                @click="handleConsume(scope.row)"
              >
                <el-icon><Check /></el-icon>
                <span>确认消耗</span>
              </el-button>
              <el-button
                v-if="canReturn(scope.row)"
                type="warning"
                size="small"
                @click="handleReturn(scope.row)"
              >
                <el-icon><RefreshLeft /></el-icon>
                <span>归还</span>
              </el-button>
              <el-button
                v-if="canScrap(scope.row)"
                type="danger"
                size="small"
                @click="handleScrap(scope.row)"
              >
                <el-icon><Delete /></el-icon>
                <span>报废</span>
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && materialList.length === 0" description="暂无材料记录" />
    </el-card>

    <!-- 领用材料对话框 -->
    <el-dialog
      v-model="consumeDialogVisible"
      title="领用材料"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="consumeForm" label-width="100px" :rules="consumeRules" ref="consumeFormRef">
        <el-form-item label="材料" prop="materialId">
          <el-select
            v-model="consumeForm.materialId"
            placeholder="选择材料"
            filterable
            remote
            :remote-method="searchMaterials"
            :loading="materialLoading"
            style="width: 100%"
            @change="onMaterialChange"
          >
            <el-option
              v-for="material in materialOptions"
              :key="material.id"
              :label="material.name"
              :value="material.id"
            >
              <div class="material-option">
                <span>{{ material.name }}</span>
                <span class="material-stock"
                  >库存: {{ formatNumber(material.stockQuantity) }}kg</span
                >
              </div>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="可用库存">
          <el-input v-model="selectedMaterialStock" disabled>
            <template #append>kg</template>
          </el-input>
        </el-form-item>
        <el-form-item label="领用数量" prop="quantity">
          <el-input-number
            v-model="consumeForm.quantity"
            :min="0.01"
            :max="selectedMaterialStock"
            :precision="2"
            :step="1"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="consumeForm.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="consumeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitConsume" :loading="submitLoading">
          确认领用
        </el-button>
      </template>
    </el-dialog>

    <!-- 归还对话框 -->
    <el-dialog
      v-model="returnDialogVisible"
      title="归还材料"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="returnForm" label-width="100px" :rules="returnRules" ref="returnFormRef">
        <el-form-item label="材料">
          <el-input v-model="returnForm.materialName" disabled />
        </el-form-item>
        <el-form-item label="剩余数量">
          <el-input :model-value="formatNumber(returnForm.remainingQuantity)" disabled>
            <template #append>kg</template>
          </el-input>
        </el-form-item>
        <el-form-item label="归还数量" prop="quantity">
          <el-input-number
            v-model="returnForm.quantity"
            :min="0.01"
            :max="returnForm.remainingQuantity"
            :precision="2"
            :step="1"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="仓库位置" prop="warehouseLocation">
          <el-select
            v-model="returnForm.warehouseLocation"
            placeholder="选择仓库位置"
            style="width: 100%"
          >
            <el-option label="A-01-01" value="A-01-01" />
            <el-option label="A-01-02" value="A-01-02" />
            <el-option label="A-02-01" value="A-02-01" />
            <el-option label="B-01-01" value="B-01-01" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="returnForm.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="returnDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReturn" :loading="submitLoading">
          确认归还
        </el-button>
      </template>
    </el-dialog>

    <!-- 消耗确认对话框 -->
    <el-dialog
      v-model="confirmConsumeDialogVisible"
      title="确认材料消耗"
      width="400px"
      :close-on-click-modal="false"
    >
      <el-form :model="confirmConsumeForm" label-width="100px">
        <el-form-item label="材料">
          <el-input v-model="confirmConsumeForm.materialName" disabled />
        </el-form-item>
        <el-form-item label="剩余数量">
          <el-input :model-value="formatNumber(confirmConsumeForm.remainingQuantity)" disabled>
            <template #append>kg</template>
          </el-input>
        </el-form-item>
        <el-form-item label="消耗数量">
          <el-input-number
            v-model="confirmConsumeForm.quantity"
            :min="0.01"
            :max="confirmConsumeForm.remainingQuantity"
            :precision="2"
            :step="1"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="confirmConsumeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitConfirmConsume" :loading="submitLoading">
          确认消耗
        </el-button>
      </template>
    </el-dialog>

    <!-- 报废对话框 -->
    <el-dialog
      v-model="scrapDialogVisible"
      title="报废材料"
      width="400px"
      :close-on-click-modal="false"
    >
      <el-form :model="scrapForm" label-width="100px">
        <el-form-item label="材料">
          <el-input v-model="scrapForm.materialName" disabled />
        </el-form-item>
        <el-form-item label="剩余数量">
          <el-input :model-value="formatNumber(scrapForm.remainingQuantity)" disabled>
            <template #append>kg</template>
          </el-input>
        </el-form-item>
        <el-form-item label="报废数量">
          <el-input-number
            v-model="scrapForm.quantity"
            :min="0.01"
            :max="scrapForm.remainingQuantity"
            :precision="2"
            :step="1"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="报废原因">
          <el-input
            v-model="scrapForm.reason"
            type="textarea"
            :rows="2"
            placeholder="请输入报废原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="scrapDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="submitScrap" :loading="submitLoading">
          确认报废
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import {
  getProjectInventoryRecords,
  consumeOutbound,
  returnInbound,
  scrapMaterial,
  updateLifecycleStatus,
} from '@/api/inventory';
import { getMaterialStockList } from '@/api/material';
import { getProjectList } from '@/api/project';
import {
  Box,
  InfoFilled,
  Refresh,
  Check,
  RefreshLeft,
  Plus,
  Delete,
  Collection,
  Upload,
  ArrowLeft,
} from '@element-plus/icons-vue';

export default {
  name: 'ProjectMaterialManage',
  components: {
    Box,
    InfoFilled,
    Refresh,
    Check,
    RefreshLeft,
    Plus,
    Delete,
    Collection,
    Upload,
    ArrowLeft,
  },
  setup() {
    const route = useRoute();
    const router = useRouter();
    const projectId = route.params.id;

    const loading = ref(false);
    const submitLoading = ref(false);
    const materialList = ref([]);
    const projectName = ref('');
    const materialOptions = ref([]);
    const materialLoading = ref(false);
    const selectedMaterialStock = ref(0);

    // 领用对话框
    const consumeDialogVisible = ref(false);
    const consumeFormRef = ref(null);
    const consumeForm = reactive({
      materialId: null,
      quantity: 1,
      remark: '',
    });
    const consumeRules = {
      materialId: [{ required: true, message: '请选择材料', trigger: 'change' }],
      quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
    };

    // 归还对话框
    const returnDialogVisible = ref(false);
    const returnFormRef = ref(null);
    const returnForm = reactive({
      recordId: null,
      materialName: '',
      remainingQuantity: 0,
      quantity: 1,
      warehouseLocation: 'A-01-01',
      remark: '',
    });
    const returnRules = {
      quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
      warehouseLocation: [{ required: true, message: '请选择仓库位置', trigger: 'change' }],
    };

    // 消耗确认对话框
    const confirmConsumeDialogVisible = ref(false);
    const confirmConsumeForm = reactive({
      recordId: null,
      materialName: '',
      remainingQuantity: 0,
      quantity: 1,
    });

    // 报废对话框
    const scrapDialogVisible = ref(false);
    const scrapForm = reactive({
      recordId: null,
      materialName: '',
      remainingQuantity: 0,
      quantity: 1,
      reason: '',
    });

    // 统计数据
    const stats = computed(() => {
      const totalMaterials = new Set(materialList.value.map((item) => item.materialId)).size;
      const totalOut = materialList.value
        .filter((item) => item.type === 'consume')
        .reduce((sum, item) => sum + (item.quantity || 0), 0);
      const totalConsumed = materialList.value.reduce(
        (sum, item) => sum + (item.consumedQuantity || 0),
        0,
      );
      const totalInUse = materialList.value
        .filter((item) => item.lifecycleStatus === 'in_use')
        .reduce((sum, item) => {
          const remaining =
            (item.quantity || 0) - (item.consumedQuantity || 0) - (item.returnedQuantity || 0);
          return sum + remaining;
        }, 0);

      return {
        totalMaterials,
        totalOut,
        totalConsumed,
        totalInUse,
      };
    });

    // 获取项目信息
    const fetchProjectInfo = async () => {
      try {
        const response = await getProjectList({ page: 1, limit: 1000 });
        if (response.code === 200) {
          const project = response.data.find((p) => p.id === Number(projectId));
          if (project) {
            projectName.value = project.name;
          }
        }
      } catch (error) {
        console.error('获取项目信息失败:', error);
      }
    };

    // 获取项目材料列表
    const fetchProjectMaterials = async () => {
      loading.value = true;
      try {
        const response = await getProjectInventoryRecords(projectId);
        if (response.code === 200) {
          materialList.value = response.data || [];
        } else {
          ElMessage.error(response.msg || '获取材料列表失败');
        }
      } catch {
        ElMessage.error('获取材料列表失败');
      } finally {
        loading.value = false;
      }
    };

    // 搜索材料
    const searchMaterials = async (query) => {
      if (query !== '') {
        materialLoading.value = true;
        try {
          const response = await getMaterialStockList({ keyword: query });
          if (response.code === 200) {
            materialOptions.value = response.data || [];
          }
        } catch (error) {
          console.error('搜索材料失败:', error);
        } finally {
          materialLoading.value = false;
        }
      } else {
        materialOptions.value = [];
      }
    };

    // 材料变更
    const onMaterialChange = (materialId) => {
      const material = materialOptions.value.find((m) => m.id === materialId);
      if (material) {
        selectedMaterialStock.value = material.stockQuantity || 0;
      }
    };

    // 获取剩余数量
    const getRemainingQuantity = (row) => {
      return (row.quantity || 0) - (row.consumedQuantity || 0) - (row.returnedQuantity || 0);
    };

    // 获取生命周期状态类型
    const getLifecycleStatusType = (status) => {
      const typeMap = {
        in_stock: 'success',
        in_use: 'primary',
        returned: 'info',
        scrapped: 'danger',
      };
      return typeMap[status] || 'info';
    };

    // 获取生命周期状态文本
    const getLifecycleStatusText = (status) => {
      const textMap = {
        in_stock: '在库',
        in_use: '使用中',
        returned: '已归还',
        scrapped: '已报废',
      };
      return textMap[status] || status;
    };

    // 判断是否可以消耗
    const canConsume = (row) => {
      const remaining = getRemainingQuantity(row);
      return remaining > 0 && row.type === 'consume';
    };

    // 判断是否可以归还
    const canReturn = (row) => {
      const remaining = getRemainingQuantity(row);
      return remaining > 0 && row.type === 'consume';
    };

    // 判断是否可以报废
    const canScrap = (row) => {
      const remaining = getRemainingQuantity(row);
      return remaining > 0;
    };

    // 格式化数字
    const formatNumber = (num) => {
      if (num === null || num === undefined) return '0.00';
      return Number(num).toFixed(2);
    };

    // 格式化日期时间
    const formatDateTime = (datetime) => {
      if (!datetime) return '-';
      const date = new Date(datetime);
      return date.toLocaleString('zh-CN');
    };

    // 处理领用材料
    const handleAddMaterial = () => {
      consumeForm.materialId = null;
      consumeForm.quantity = 1;
      consumeForm.remark = '';
      selectedMaterialStock.value = 0;
      materialOptions.value = [];
      consumeDialogVisible.value = true;
    };

    // 提交领用
    const submitConsume = async () => {
      consumeFormRef.value.validate(async (valid) => {
        if (!valid) return;

        if (consumeForm.quantity <= 0 || consumeForm.quantity > selectedMaterialStock.value) {
          ElMessage.warning('请输入有效的领用数量');
          return;
        }

        submitLoading.value = true;
        try {
          const response = await consumeOutbound({
            materialId: consumeForm.materialId,
            projectId: Number(projectId),
            quantity: consumeForm.quantity,
            remark: consumeForm.remark,
          });

          if (response.code === 200) {
            ElMessage.success('领用成功');
            consumeDialogVisible.value = false;
            fetchProjectMaterials();
          } else {
            ElMessage.error(response.msg || '领用失败');
          }
        } catch {
          ElMessage.error('领用失败');
        } finally {
          submitLoading.value = false;
        }
      });
    };

    // 处理归还
    const handleReturn = (row) => {
      const remaining = getRemainingQuantity(row);
      returnForm.recordId = row.id;
      returnForm.materialName = row.materialName;
      returnForm.remainingQuantity = remaining;
      returnForm.quantity = Math.min(1, remaining);
      returnForm.warehouseLocation = row.warehouseLocation || 'A-01-01';
      returnForm.remark = '';

      returnDialogVisible.value = true;
    };

    // 提交归还
    const submitReturn = async () => {
      returnFormRef.value.validate(async (valid) => {
        if (!valid) return;

        if (returnForm.quantity <= 0 || returnForm.quantity > returnForm.remainingQuantity) {
          ElMessage.warning('请输入有效的归还数量');
          return;
        }

        submitLoading.value = true;
        try {
          const response = await returnInbound({
            parentRecordId: returnForm.recordId,
            quantity: returnForm.quantity,
            warehouseLocation: returnForm.warehouseLocation,
            remark: returnForm.remark,
          });

          if (response.code === 200) {
            ElMessage.success('归还成功');
            returnDialogVisible.value = false;
            fetchProjectMaterials();
          } else {
            ElMessage.error(response.msg || '归还失败');
          }
        } catch {
          ElMessage.error('归还失败');
        } finally {
          submitLoading.value = false;
        }
      });
    };

    // 处理消耗确认
    const handleConsume = (row) => {
      const remaining = getRemainingQuantity(row);
      confirmConsumeForm.recordId = row.id;
      confirmConsumeForm.materialName = row.materialName;
      confirmConsumeForm.remainingQuantity = remaining;
      confirmConsumeForm.quantity = remaining;

      confirmConsumeDialogVisible.value = true;
    };

    // 提交消耗确认
    const submitConfirmConsume = async () => {
      if (
        confirmConsumeForm.quantity <= 0 ||
        confirmConsumeForm.quantity > confirmConsumeForm.remainingQuantity
      ) {
        ElMessage.warning('请输入有效的消耗数量');
        return;
      }

      submitLoading.value = true;
      try {
        // 调用更新生命周期状态API，将材料标记为已消耗
        // 获取当前记录的信息
        const currentRecord = materialList.value.find(
          (item) => item.id === confirmConsumeForm.recordId,
        );
        const currentConsumed = currentRecord ? currentRecord.consumedQuantity || 0 : 0;
        const currentReturned = currentRecord ? currentRecord.returnedQuantity || 0 : 0;
        const currentScrapped = currentRecord ? currentRecord.scrappedQuantity || 0 : 0;

        // 更新消耗数量
        const newConsumedQty = currentConsumed + confirmConsumeForm.quantity;

        // 检查是否全部处理完毕
        const totalProcessed = newConsumedQty + currentReturned + currentScrapped;
        const isCompleted = totalProcessed >= confirmConsumeForm.remainingQuantity;

        const response = await updateLifecycleStatus(confirmConsumeForm.recordId, {
          status: isCompleted ? 'completed' : 'in_use',
          consumedQuantity: newConsumedQty,
          returnedQuantity: currentReturned,
          scrappedQuantity: currentScrapped,
        });

        if (response.code === 200) {
          ElMessage.success('消耗确认成功');
          confirmConsumeDialogVisible.value = false;
          fetchProjectMaterials();
        } else {
          ElMessage.error(response.msg || '消耗确认失败');
        }
      } catch {
        ElMessage.error('消耗确认失败');
      } finally {
        submitLoading.value = false;
      }
    };

    // 处理报废
    const handleScrap = (row) => {
      const remaining = getRemainingQuantity(row);
      scrapForm.recordId = row.id;
      scrapForm.materialName = row.materialName;
      scrapForm.remainingQuantity = remaining;
      scrapForm.quantity = remaining;
      scrapForm.reason = '';

      scrapDialogVisible.value = true;
    };

    // 提交报废
    const submitScrap = async () => {
      if (scrapForm.quantity <= 0 || scrapForm.quantity > scrapForm.remainingQuantity) {
        ElMessage.warning('请输入有效的报废数量');
        return;
      }

      submitLoading.value = true;
      try {
        const response = await scrapMaterial({
          parentRecordId: scrapForm.recordId,
          quantity: scrapForm.quantity,
          remark: scrapForm.reason,
        });

        if (response.code === 200) {
          ElMessage.success('报废成功');
          scrapDialogVisible.value = false;
          fetchProjectMaterials();
        } else {
          ElMessage.error(response.msg || '报废失败');
        }
      } catch {
        ElMessage.error('报废失败');
      } finally {
        submitLoading.value = false;
      }
    };

    // 返回上一页
    const goBack = () => {
      router.back();
    };

    onMounted(() => {
      fetchProjectInfo();
      fetchProjectMaterials();
    });

    return {
      loading,
      submitLoading,
      materialList,
      projectName,
      stats,
      materialOptions,
      materialLoading,
      selectedMaterialStock,
      consumeDialogVisible,
      consumeFormRef,
      consumeForm,
      consumeRules,
      returnDialogVisible,
      returnFormRef,
      returnForm,
      returnRules,
      confirmConsumeDialogVisible,
      confirmConsumeForm,
      scrapDialogVisible,
      scrapForm,
      fetchProjectMaterials,
      searchMaterials,
      onMaterialChange,
      getRemainingQuantity,
      getLifecycleStatusType,
      getLifecycleStatusText,
      canConsume,
      canReturn,
      canScrap,
      formatNumber,
      formatDateTime,
      handleAddMaterial,
      submitConsume,
      handleReturn,
      submitReturn,
      handleConsume,
      submitConfirmConsume,
      handleScrap,
      submitScrap,
      goBack,
    };
  },
};
</script>

<style scoped>
.project-material-manage {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e4e7ed;
}

.page-title-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.back-button {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 8px 16px;
  border: 1px solid #dcdfe6;
  background-color: #fff;
  color: #606266;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.back-button:hover {
  color: #409eff;
  border-color: #c6e2ff;
  background-color: #ecf5ff;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.title-icon {
  font-size: 24px;
  color: #409eff;
}

.title-text {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
}

.stat-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  font-size: 16px;
}

.stat-icon.blue {
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
  color: white;
}

.stat-icon.orange {
  background: linear-gradient(135deg, #f59e0b, #d97706);
  color: white;
}

.stat-icon.green {
  background: linear-gradient(135deg, #10b981, #059669);
  color: white;
}

.stat-icon.purple {
  background: linear-gradient(135deg, #8b5cf6, #6d28d9);
  color: white;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #6b7280;
}

.material-list-card {
  margin-top: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-title {
  font-size: 16px;
  font-weight: 600;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.quantity-out {
  color: #f59e0b;
  font-weight: 500;
}

.quantity-consumed {
  color: #10b981;
  font-weight: 500;
}

.quantity-returned {
  color: #3b82f6;
  font-weight: 500;
}

.quantity-remaining {
  color: #f56c6c;
  font-weight: 600;
}

.quantity-remaining.zero {
  color: #909399;
}

.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: center;
  flex-wrap: wrap;
}

.text-muted {
  color: #909399;
}

.material-option {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.material-stock {
  font-size: 12px;
  color: #909399;
}
</style>
