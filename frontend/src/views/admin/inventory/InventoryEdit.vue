<template>
  <div class="inventory-edit">
    <!-- 页面标题区域 -->
    <div class="page-header">
      <div class="page-title">
        <el-icon class="title-icon"><Edit /></el-icon>
        <span class="title-text">{{ $t('inventory.editTitle') }}</span>
      </div>
      <el-tag type="info" effect="plain" class="page-tag">
        <el-icon><InfoFilled /></el-icon>
        <span>{{ $t('inventory.modifyRecordInfo') }}</span>
      </el-tag>
    </div>

    <el-card class="inventory-card" shadow="hover">
      <!-- 生命周期状态显示 -->
      <div class="lifecycle-header" v-if="originalData.lifecycleStatus">
        <div class="lifecycle-info">
          <span class="lifecycle-label">{{ $t('inventory.currentStatus') }}</span>
          <el-tag
            :type="getLifecycleStatusType(originalData.lifecycleStatus)"
            size="large"
            effect="dark"
          >
            <el-icon
              ><component :is="getLifecycleStatusIcon(originalData.lifecycleStatus)"
            /></el-icon>
            {{ getLifecycleStatusText(originalData.lifecycleStatus) }}
          </el-tag>
        </div>
        <el-button
          v-if="canChangeStatus"
          type="primary"
          size="small"
          @click="showStatusDialog = true"
        >
          <el-icon><Switch /></el-icon>
          {{ $t('inventory.changeStatus') }}
        </el-button>
      </div>

      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="100px"
        class="inventory-form"
        status-icon
      >
        <!-- 第一行：材料和批次信息 -->
        <div class="form-row">
          <el-form-item :label="$t('inventory.material')" prop="materialId" class="form-item required-item">
            <el-select
              v-model="form.materialId"
              :placeholder="$t('inventory.materialPlaceholder')"
              filterable
              remote
              :remote-method="searchMaterials"
              :loading="materialLoading"
              class="form-select"
              @change="onMaterialChange"
              clearable
              disabled
            >
              <el-option
                v-for="material in materialOptions"
                :key="material.id"
                :label="material.name"
                :value="material.id"
              >
                <div class="material-option">
                  <div class="material-main">
                    <span class="material-name">{{ material.name }}</span>
                    <el-tag
                      v-if="material.stockQuantity < 10"
                      type="danger"
                      size="small"
                      class="stock-tag"
                    >
                      {{ $t('inventory.stockInsufficientShort') }}
                    </el-tag>
                  </div>
                  <div class="material-info">
                    <span v-if="material.type" class="info-item">{{ material.type }}</span>
                    <span v-if="material.color" class="info-separator">|</span>
                    <span v-if="material.color" class="info-item">{{ material.color }}</span>
                    <span v-if="material.brand" class="info-separator">|</span>
                    <span v-if="material.brand" class="info-item">{{ material.brand }}</span>
                    <span class="info-separator">|</span>
                    <span :class="['stock-quantity', { 'low-stock': material.stockQuantity < 10 }]">
                      {{ $t('inventory.stock') }}{{ material.stockQuantity || 0 }}kg
                    </span>
                  </div>
                </div>
              </el-option>
            </el-select>
            <div class="field-hint">{{ $t('inventory.materialCannotModify') }}</div>
          </el-form-item>

          <el-form-item :label="$t('inventory.batchNumber')" prop="batchNumber" class="form-item">
            <el-input
              v-model="form.batchNumber"
              :placeholder="$t('inventory.batchNumberPlaceholder')"
              class="form-input"
              clearable
            />
          </el-form-item>
        </div>

        <!-- 第二行：生产日期和有效期 -->
        <div class="form-row">
          <el-form-item :label="$t('inventory.productionDate')" prop="productionDate" class="form-item">
            <el-date-picker
              v-model="form.productionDate"
              type="date"
              :placeholder="$t('inventory.productionDatePlaceholder')"
              class="form-datepicker"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>

          <el-form-item :label="$t('inventory.expiryDate')" prop="expiryDate" class="form-item">
            <el-date-picker
              v-model="form.expiryDate"
              type="date"
              :placeholder="$t('inventory.expiryDatePlaceholder')"
              class="form-datepicker"
              value-format="YYYY-MM-DD"
            />
            <div v-if="expiryWarning" class="expiry-warning">
              <el-alert :title="expiryWarning" type="warning" :closable="false" show-icon />
            </div>
          </el-form-item>
        </div>

        <!-- 第三行：操作类型和数量 -->
        <div class="form-row">
          <el-form-item :label="$t('inventory.type')" prop="type" class="form-item required-item">
            <el-radio-group v-model="form.type" class="radio-group" disabled>
              <el-radio-button label="purchase" class="radio-item">
                <el-icon><Download /></el-icon>
                <span>{{ $t('inventory.purchaseInbound') }}</span>
              </el-radio-button>
              <el-radio-button label="return_in" class="radio-item">
                <el-icon><RefreshLeft /></el-icon>
                <span>{{ $t('inventory.returnInbound') }}</span>
              </el-radio-button>
              <el-radio-button label="consume" class="radio-item">
                <el-icon><Upload /></el-icon>
                <span>{{ $t('inventory.consumeOutbound') }}</span>
              </el-radio-button>
              <el-radio-button label="scrap" class="radio-item">
                <el-icon><Delete /></el-icon>
                <span>{{ $t('inventory.scrap') }}</span>
              </el-radio-button>
            </el-radio-group>
            <div class="field-hint">{{ $t('inventory.typeCannotModify') }}</div>
          </el-form-item>

          <el-form-item :label="$t('inventory.quantity')" prop="quantity" class="form-item required-item">
            <el-input-number
              v-model="form.quantity"
              :min="0"
              :max="999999"
              :precision="2"
              :step="1"
              :placeholder="$t('inventory.quantityPlaceholder')"
              class="form-input-number"
              controls-position="right"
            />
            <span class="unit-label">kg</span>
          </el-form-item>
        </div>

        <!-- 第四行：单价和总价 -->
        <div class="form-row">
          <el-form-item :label="$t('inventory.unitPrice')" prop="unitPrice" class="form-item">
            <el-input-number
              v-model="form.unitPrice"
              :min="0"
              :precision="2"
              :step="1"
              :placeholder="$t('inventory.unitPricePlaceholder')"
              class="form-input-number"
              controls-position="right"
              @change="calculateTotalPrice"
            />
            <span class="unit-label">{{ $t('inventory.yuanPerKg') }}</span>
          </el-form-item>

          <el-form-item :label="$t('inventory.totalPrice')" prop="totalPrice" class="form-item">
            <el-input-number
              v-model="form.totalPrice"
              :min="0"
              :precision="2"
              :step="0.01"
              :placeholder="$t('inventory.unitPricePlaceholder')"
              class="form-input-number"
              controls-position="right"
            />
            <span class="unit-label">{{ $t('inventory.yuan') }}</span>
          </el-form-item>
        </div>

        <!-- 第五行：项目和仓库位置 -->
        <div class="form-row">
          <el-form-item :label="$t('inventory.relatedProject')" prop="projectId" class="form-item">
            <el-select
              v-model="form.projectId"
              :placeholder="$t('inventory.projectPlaceholder')"
              filterable
              clearable
              class="form-select"
            >
              <el-option
                v-for="project in projects"
                :key="project.id"
                :label="project.name"
                :value="project.id"
              >
                <div class="project-option">
                  <span class="project-name">{{ project.name }}</span>
                  <el-tag
                    v-if="project.status"
                    :type="getProjectStatusType(project.status)"
                    size="small"
                  >
                    {{ project.status }}
                  </el-tag>
                </div>
              </el-option>
            </el-select>
          </el-form-item>

          <el-form-item :label="$t('inventory.warehouseLocation')" prop="warehouseLocation" class="form-item">
            <el-select
              v-model="form.warehouseLocation"
              :placeholder="$t('inventory.warehouseLocationPlaceholder')"
              filterable
              allow-create
              default-first-option
              class="form-select"
              clearable
            >
              <el-option label="A-01-01" value="A-01-01" />
              <el-option label="A-01-02" value="A-01-02" />
              <el-option label="A-01-03" value="A-01-03" />
              <el-option label="A-02-01" value="A-02-01" />
              <el-option label="A-02-02" value="A-02-02" />
              <el-option label="B-01-01" value="B-01-01" />
              <el-option label="B-01-02" value="B-01-02" />
              <el-option label="B-02-01" value="B-02-01" />
            </el-select>
          </el-form-item>
        </div>

        <!-- 第六行：供应商 -->
        <div class="form-row">
          <el-form-item :label="$t('inventory.supplier')" prop="supplier" class="form-item">
            <el-input
              v-model="form.supplier"
              :placeholder="$t('inventory.supplierPlaceholder')"
              class="form-input"
              clearable
            />
          </el-form-item>

          <el-form-item :label="$t('inventory.operator')" prop="operatorName" class="form-item">
            <el-input
              v-model="form.operatorName"
              :placeholder="$t('inventory.operatorPlaceholder')"
              class="form-input"
              clearable
            />
          </el-form-item>
        </div>

        <!-- 备注 -->
        <div class="form-row">
          <el-form-item :label="$t('inventory.remark')" prop="remark" class="form-item full-width">
            <el-input
              v-model="form.remark"
              type="textarea"
              :placeholder="$t('inventory.remarkPlaceholder')"
              :rows="2"
              class="form-textarea"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
        </div>

        <!-- 操作确认提示 -->
        <div v-if="form.materialId && form.quantity > 0" class="operation-summary">
          <el-divider content-position="center">
            <el-icon><Check /></el-icon>
            <span>{{ $t('inventory.operationConfirm') }}</span>
          </el-divider>
          <el-descriptions :column="3" border size="small" class="summary-descriptions">
            <el-descriptions-item :label="$t('inventory.material')">{{
              selectedMaterial?.name || '-'
            }}</el-descriptions-item>
            <el-descriptions-item :label="$t('inventory.type')">
              <el-tag :type="getOperationTypeTag(form.type)">
                {{ getOperationTypeText(form.type) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item :label="$t('inventory.quantity')">{{ form.quantity }} kg</el-descriptions-item>
            <el-descriptions-item :label="$t('inventory.unitPrice')"
              >{{ form.unitPrice || 0 }} {{ $t('inventory.yuanPerKg') }}</el-descriptions-item
            >
            <el-descriptions-item :label="$t('inventory.totalPrice')">{{ form.totalPrice || 0 }} {{ $t('inventory.yuan') }}</el-descriptions-item>
            <el-descriptions-item :label="$t('inventory.batchNumber')">{{
              form.batchNumber || $t('inventory.unitPricePlaceholder')
            }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 操作按钮 -->
        <div class="form-actions">
          <el-button
            type="primary"
            @click="handleSubmit"
            :loading="submitLoading"
            class="submit-button"
          >
            <el-icon><Check /></el-icon>
            <span>{{ $t('inventory.confirmUpdate') }}</span>
          </el-button>
          <el-button @click="handleReset" class="reset-button">
            <el-icon><RefreshLeft /></el-icon>
            <span>{{ $t('common.reset') }}</span>
          </el-button>
          <el-button @click="handleCancel" class="cancel-button">
            <el-icon><Close /></el-icon>
            <span>{{ $t('inventory.cancelReturn') }}</span>
          </el-button>
        </div>
      </el-form>
    </el-card>

    <!-- 状态变更对话框 -->
    <el-dialog v-model="showStatusDialog" :title="$t('inventory.changeLifecycleStatus')" width="400px">
      <el-form :model="statusForm" label-width="100px">
        <el-form-item :label="$t('inventory.currentStatusLabel')">
          <el-tag :type="getLifecycleStatusType(originalData.lifecycleStatus)">
            {{ getLifecycleStatusText(originalData.lifecycleStatus) }}
          </el-tag>
        </el-form-item>
        <el-form-item :label="$t('inventory.newStatus')" required>
          <el-select v-model="statusForm.newStatus" :placeholder="$t('inventory.selectNewStatus')">
            <el-option
              v-for="status in availableStatuses"
              :key="status.value"
              :label="status.label"
              :value="status.value"
            >
              <el-tag :type="getLifecycleStatusType(status.value)" size="small">
                {{ status.label }}
              </el-tag>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('inventory.changeReason')">
          <el-input
            v-model="statusForm.reason"
            type="textarea"
            :rows="3"
            :placeholder="$t('inventory.changeReasonPlaceholder')"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showStatusDialog = false">{{ $t('common.cancel') }}</el-button>
        <el-button type="primary" @click="handleStatusChange" :loading="statusLoading">
          {{ $t('common.confirmChange') }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useI18n } from 'vue-i18n';
import { ElMessage, ElMessageBox } from 'element-plus';
import { getInventoryById, updateInventory, updateLifecycleStatus } from '@/api/inventory';
import { getMaterialStockList } from '@/api/material';
import { getProjectList } from '@/api/project';
import {
  Edit,
  Check,
  Close,
  InfoFilled,
  Box,
  Document,
  Download,
  Upload,
  RefreshLeft,
  Switch,
  Delete,
  Collection,
  Warning,
  CircleCheck,
  Remove,
} from '@element-plus/icons-vue';

export default {
  name: 'InventoryEdit',
  components: {
    Edit,
    Check,
    Close,
    InfoFilled,
    Box,
    Document,
    Download,
    Upload,
    RefreshLeft,
    Switch,
    Delete,
    Collection,
    Warning,
    CircleCheck,
    Remove,
  },
  setup() {
    const route = useRoute();
    const router = useRouter();
    const { t } = useI18n();
    const formRef = ref(null);
    const submitLoading = ref(false);
    const showStatusDialog = ref(false);
    const statusLoading = ref(false);

    // 材料和项目列表
    const materialOptions = ref([]);
    const projects = ref([]);
    const materialLoading = ref(false);

    // 原始数据备份
    const originalData = ref({});

    // 表单数据
    const form = reactive({
      id: null,
      materialId: null,
      projectId: null,
      batchNumber: '',
      productionDate: null,
      expiryDate: null,
      type: 'purchase',
      quantity: 0,
      unit: 'kg',
      unitPrice: null,
      totalPrice: null,
      warehouseLocation: '',
      supplier: '',
      operatorName: '',
      remark: '',
    });

    // 状态变更表单
    const statusForm = reactive({
      newStatus: '',
      reason: '',
    });

    // 选中的材料信息
    const selectedMaterial = computed(() => {
      return materialOptions.value.find((m) => m.id === form.materialId) || null;
    });

    // 计算总价
    const calculateTotalPrice = () => {
      if (form.unitPrice && form.quantity) {
        form.totalPrice = parseFloat((form.unitPrice * form.quantity).toFixed(2));
      }
    };

    // 过期警告
    const expiryWarning = computed(() => {
      if (!form.expiryDate) return '';
      const expiry = new Date(form.expiryDate);
      const today = new Date();
      const diffDays = Math.ceil((expiry - today) / (1000 * 60 * 60 * 24));
      if (diffDays < 0) return t('inventory.batchExpired');
      if (diffDays <= 30) return `${t('inventory.batchWillExpireIn')} ${diffDays} ${t('inventory.days')}`;
      return '';
    });

    // 是否可以变更状态
    const canChangeStatus = computed(() => {
      const currentStatus = originalData.value.lifecycleStatus;
      return currentStatus && ['in_stock', 'in_use'].includes(currentStatus);
    });

    // 可用状态列表
    const availableStatuses = computed(() => {
      const currentStatus = originalData.value.lifecycleStatus;
      const allStatuses = [
        { value: 'in_stock', label: t('inventory.inStock') },
        { value: 'in_use', label: t('inventory.inUse') },
        { value: 'returned', label: t('inventory.returned') },
        { value: 'scrapped', label: t('inventory.scrapped') },
      ];
      // 根据当前状态过滤可用状态
      if (currentStatus === 'in_stock') {
        return allStatuses.filter((s) => ['in_use', 'scrapped'].includes(s.value));
      }
      if (currentStatus === 'in_use') {
        return allStatuses.filter((s) => ['returned', 'scrapped'].includes(s.value));
      }
      return [];
    });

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
        in_stock: t('inventory.inStock'),
        in_use: t('inventory.inUse'),
        returned: t('inventory.returned'),
        scrapped: t('inventory.scrapped'),
      };
      return textMap[status] || status;
    };

    // 获取生命周期状态图标
    const getLifecycleStatusIcon = (status) => {
      const iconMap = {
        in_stock: 'Box',
        in_use: 'Collection',
        returned: 'CircleCheck',
        scrapped: 'Delete',
      };
      return iconMap[status] || 'InfoFilled';
    };

    // 获取操作类型标签类型
    const getOperationTypeTag = (type) => {
      const tagMap = {
        purchase: 'success',
        return_in: 'info',
        consume: 'warning',
        scrap: 'danger',
      };
      return tagMap[type] || 'info';
    };

    // 获取操作类型文本
    const getOperationTypeText = (type) => {
      const textMap = {
        purchase: t('inventory.purchaseInbound'),
        return_in: t('inventory.returnInbound'),
        consume: t('inventory.consumeOutbound'),
        scrap: t('inventory.scrap'),
      };
      return textMap[type] || type;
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
          console.error(`${t('inventory.searchMaterialFailed')}:`, error);
        } finally {
          materialLoading.value = false;
        }
      } else {
        materialOptions.value = [];
      }
    };

    // 材料变更处理
    const onMaterialChange = async (materialId) => {
      if (materialId) {
        await searchMaterials('');
      }
    };

    // 获取项目列表
    const fetchProjects = async () => {
      try {
        const response = await getProjectList({ page: 1, limit: 1000 });
        if (response.code === 200) {
          projects.value = response.data || [];
        }
      } catch {
        ElMessage.error(t('inventory.getProjectListFailed'));
      }
    };

    // 获取项目状态类型
    const getProjectStatusType = (status) => {
      const statusMap = {
        [t('inventory.ongoing')]: 'primary',
        [t('inventory.completed')]: 'success',
        [t('inventory.paused')]: 'warning',
        [t('inventory.cancelled')]: 'danger',
      };
      return statusMap[status] || 'info';
    };

    // 获取库存记录详情
    const fetchInventoryDetail = async () => {
      try {
        const id = route.params.id;
        const response = await getInventoryById(id);
        if (response.code === 200) {
          const data = response.data;
          // 备份原始数据
          originalData.value = { ...data };

          form.id = data.id;
          form.materialId = data.materialId;
          form.projectId = data.projectId;
          form.batchNumber = data.batchNumber || '';
          form.productionDate = data.productionDate;
          form.expiryDate = data.expiryDate;
          form.type = data.type || 'purchase';
          form.quantity = data.quantity;
          form.unit = data.unit || 'kg';
          // 处理单价和总价
          const rawUnitPrice = data.unitPrice;
          const rawTotalPrice = data.totalPrice;
          form.unitPrice =
            rawUnitPrice !== null && rawUnitPrice !== undefined && rawUnitPrice !== ''
              ? parseFloat(rawUnitPrice)
              : null;
          form.totalPrice =
            rawTotalPrice !== null && rawTotalPrice !== undefined && rawTotalPrice !== ''
              ? parseFloat(rawTotalPrice)
              : null;
          form.warehouseLocation = data.warehouseLocation || '';
          form.supplier = data.supplier || '';
          form.operatorName = data.operatorName || '';
          form.remark = data.remark;

          // 加载材料列表（包含当前材料）
          if (data.materialId) {
            await searchMaterials('');
            if (!materialOptions.value.find((m) => m.id === data.materialId)) {
              materialOptions.value.push({
                id: data.materialId,
                name: data.materialName || t('inventory.unknownMaterial'),
                stockQuantity: 0,
              });
            }
          }
        } else {
          ElMessage.error(response.msg || t('inventory.getDetailFailed'));
        }
      } catch {
        ElMessage.error(t('inventory.getDetailFailed'));
      }
    };

    // 表单验证规则
    const rules = computed(() => ({
      materialId: [{ required: true, message: t('inventory.materialRequired'), trigger: 'change' }],
      type: [{ required: true, message: t('inventory.typeRequired'), trigger: 'change' }],
      quantity: [
        { required: true, message: t('inventory.quantityRequired'), trigger: 'blur' },
        {
          validator: (rule, value, callback) => {
            if (value <= 0) {
              callback(new Error(t('inventory.quantityGreaterThanZero')));
            } else {
              callback();
            }
          },
          trigger: 'blur',
        },
      ],
    }));

    // 提交表单
    const handleSubmit = () => {
      formRef.value.validate(async (valid) => {
        if (valid) {
          submitLoading.value = true;
          try {
            const submitData = {
              ...form,
              originalQuantity: originalData.value.quantity,
              originalType: originalData.value.type,
            };
            const response = await updateInventory(submitData);
            if (response.code === 200) {
              ElMessage.success(t('inventory.updateSuccess'));
              router.push('/inventory');
            } else {
              ElMessage.error(response.msg || t('inventory.updateFailed'));
            }
          } catch {
            ElMessage.error(t('inventory.updateFailed'));
          } finally {
            submitLoading.value = false;
          }
        }
      });
    };

    // 状态变更
    const handleStatusChange = async () => {
      if (!statusForm.newStatus) {
        ElMessage.warning(t('inventory.selectNewStatus'));
        return;
      }
      statusLoading.value = true;
      try {
        const response = await updateLifecycleStatus(form.id, {
          status: statusForm.newStatus,
          reason: statusForm.reason,
        });
        if (response.code === 200) {
          ElMessage.success(t('inventory.statusChangeSuccess'));
          originalData.value.lifecycleStatus = statusForm.newStatus;
          showStatusDialog.value = false;
          statusForm.newStatus = '';
          statusForm.reason = '';
        } else {
          ElMessage.error(response.msg || t('inventory.statusChangeFailed'));
        }
      } catch {
        ElMessage.error(t('inventory.statusChangeFailed'));
      } finally {
        statusLoading.value = false;
      }
    };

    // 重置表单
    const handleReset = () => {
      ElMessageBox.confirm(t('inventory.confirmResetFormLost'), t('inventory.confirmReset'), {
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('common.cancel'),
        type: 'warning',
      })
        .then(() => {
          fetchInventoryDetail();
          ElMessage.info(t('inventory.formReset'));
        })
        .catch(() => {});
    };

    // 取消
    const handleCancel = () => {
      ElMessageBox.confirm(t('inventory.confirmCancelEditLost'), t('inventory.confirmCancel'), {
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('inventory.continueEdit'),
        type: 'warning',
      })
        .then(() => {
          router.push('/inventory');
        })
        .catch(() => {});
    };

    // 初始化加载
    onMounted(() => {
      fetchProjects();
      fetchInventoryDetail();
    });

    return {
      formRef,
      submitLoading,
      showStatusDialog,
      statusLoading,
      materialOptions,
      projects,
      materialLoading,
      form,
      statusForm,
      rules,
      selectedMaterial,
      originalData,
      expiryWarning,
      canChangeStatus,
      availableStatuses,
      getLifecycleStatusType,
      getLifecycleStatusText,
      getLifecycleStatusIcon,
      getOperationTypeTag,
      getOperationTypeText,
      searchMaterials,
      onMaterialChange,
      getProjectStatusType,
      handleSubmit,
      handleStatusChange,
      handleReset,
      handleCancel,
      calculateTotalPrice,
    };
  },
};
</script>

<style scoped>
.inventory-edit {
  background-color: var(--bg-color, #f5f7fa);
  padding: 12px;
  min-height: auto;
}

/* 页面头部 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid var(--border-color, #e4e7ed);
}

.page-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.title-icon {
  font-size: 20px;
  color: var(--primary-color, #409eff);
}

.title-text {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary, #303133);
}

.page-tag {
  font-size: 12px;
}

/* 生命周期头部 */
.lifecycle-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background-color: #f8f9fa;
  border-bottom: 1px solid var(--border-color, #e4e7ed);
  margin: -20px -20px 20px -20px;
}

.lifecycle-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.lifecycle-label {
  font-size: 14px;
  color: var(--text-secondary, #606266);
}

/* 卡片样式 */
.inventory-card {
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  border: none;
  overflow: hidden;
}

.inventory-form {
  padding: 16px;
}

/* 表单行 */
.form-row {
  display: flex;
  gap: 16px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.form-item {
  flex: 1;
  min-width: 280px;
  margin-bottom: 4px;
}

.form-item.full-width {
  flex: 100%;
  min-width: 100%;
}

.required-item :deep(.el-form-item__label)::before {
  content: '*';
  color: #f56c6c;
  margin-right: 4px;
}

/* 表单控件 */
.form-select,
.form-input,
.form-datepicker,
.form-input-number {
  width: 100%;
}

.form-input-number {
  width: 160px;
}

.unit-label {
  margin-left: 8px;
  color: var(--text-secondary, #606266);
  font-size: 13px;
}

.field-hint {
  font-size: 12px;
  color: var(--text-secondary, #909399);
  margin-top: 4px;
}

/* 过期警告 */
.expiry-warning {
  margin-top: 6px;
}

/* 材料选项样式 */
.material-option {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: 4px 0;
}

.material-main {
  display: flex;
  align-items: center;
  gap: 6px;
}

.material-name {
  font-weight: 500;
  font-size: 13px;
  color: var(--text-primary, #303133);
}

.stock-tag {
  font-size: 10px;
  padding: 0 4px;
  height: 18px;
}

.material-info {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--text-secondary, #909399);
}

.info-separator {
  color: var(--border-color, #dcdfe6);
}

.stock-quantity {
  font-weight: 500;
}

.stock-quantity.low-stock {
  color: #f56c6c;
  font-weight: 600;
}

/* 单选按钮组 */
.radio-group {
  display: flex;
  gap: 12px;
}

.radio-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.radio-item :deep(.el-radio-button__inner) {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 8px 16px;
  font-size: 13px;
}

/* 项目选项 */
.project-option {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 4px 0;
}

.project-name {
  font-weight: 500;
  font-size: 13px;
}

/* 操作确认摘要 */
.operation-summary {
  margin: 16px 0;
  padding: 12px;
  background-color: #f8f9fa;
  border-radius: 6px;
}

.summary-descriptions {
  margin-top: 8px;
}

/* 操作按钮 */
.form-actions {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid var(--border-color, #e4e7ed);
}

.submit-button,
.reset-button,
.cancel-button {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 0 20px;
  height: 36px;
  font-size: 13px;
  font-weight: 500;
}

.submit-button {
  min-width: 100px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .inventory-edit {
    padding: 8px;
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .title-text {
    font-size: 16px;
  }

  .lifecycle-header {
    flex-direction: column;
    gap: 8px;
    align-items: flex-start;
  }

  .inventory-form {
    padding: 12px;
  }

  .form-row {
    flex-direction: column;
    gap: 8px;
    margin-bottom: 8px;
  }

  .form-item {
    min-width: 100%;
    margin-bottom: 2px;
  }

  .form-input-number {
    width: 100%;
  }

  .radio-group {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .radio-item :deep(.el-radio-button__inner) {
    width: 100%;
    justify-content: center;
  }

  .form-actions {
    flex-direction: column;
    gap: 8px;
    margin-top: 16px;
    padding-top: 12px;
  }

  .submit-button,
  .reset-button,
  .cancel-button {
    width: 100%;
    justify-content: center;
    height: 32px;
  }
}
</style>
