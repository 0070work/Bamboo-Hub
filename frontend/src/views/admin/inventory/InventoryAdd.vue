<template>
  <div class="inventory-add">
    <!-- 页面标题区域 -->
    <div class="page-header">
      <div class="page-title">
        <el-icon class="title-icon"><Plus /></el-icon>
        <span class="title-text">{{ getPageTitle() }}</span>
      </div>
      <el-tag type="info" effect="plain" class="page-tag">
        <el-icon><InfoFilled /></el-icon>
        <span>{{ $t('inventory.fillCompleteInfo') }}</span>
      </el-tag>
    </div>

    <!-- 库存预警提示区域 -->
    <el-alert
      v-if="selectedMaterial && selectedMaterial.stockQuantity < 10 && isOutbound"
      :title="`${$t('inventory.warning')}${selectedMaterial.name} ${$t('inventory.stockInsufficient')}(${$t('inventory.currentStock')}：${selectedMaterial.stockQuantity}kg)`"
      type="warning"
      :closable="false"
      show-icon
      class="stock-warning-alert"
    />

    <el-card class="inventory-card" shadow="hover">
      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="100px"
        class="inventory-form"
        status-icon
      >
        <!-- 操作类型选择 -->
        <div class="form-row">
          <el-form-item :label="$t('inventory.type')" prop="type" class="form-item required-item">
            <el-radio-group v-model="form.type" class="radio-group" @change="onTypeChange">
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
          </el-form-item>
        </div>

        <!-- 材料选择 -->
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
            <!-- 选中材料的库存提示 -->
            <div v-if="selectedMaterial" class="material-stock-hint">
              <el-tag
                :type="selectedMaterial.stockQuantity < 10 ? 'danger' : 'success'"
                size="small"
                effect="light"
              >
                <el-icon><Box /></el-icon>
                {{ $t('inventory.currentStock') }}{{ selectedMaterial.stockQuantity }}kg
              </el-tag>
            </div>
          </el-form-item>
        </div>

        <!-- 批次信息（入库时显示） -->
        <el-collapse-transition>
          <div v-if="isInbound" class="batch-section">
            <div class="form-row">
              <el-form-item :label="$t('inventory.batchNumber')" prop="batchNumber" class="form-item">
                <el-input
                  v-model="form.batchNumber"
                  :placeholder="$t('inventory.batchNumberPlaceholder')"
                  class="form-input"
                  clearable
                >
                  <template #prefix>
                    <el-icon><Document /></el-icon>
                  </template>
                </el-input>
              </el-form-item>

              <el-form-item :label="$t('inventory.productionDate')" prop="productionDate" class="form-item">
                <el-date-picker
                  v-model="form.productionDate"
                  type="date"
                  :placeholder="$t('inventory.productionDatePlaceholder')"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                  class="form-datepicker"
                  :disabled-date="disabledFutureDate"
                />
              </el-form-item>

              <el-form-item :label="$t('inventory.expiryDate')" prop="expiryDate" class="form-item">
                <el-date-picker
                  v-model="form.expiryDate"
                  type="date"
                  :placeholder="$t('inventory.expiryDatePlaceholder')"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                  class="form-datepicker"
                  :disabled-date="disabledPastDate"
                />
                <div v-if="form.expiryDate" class="expiry-hint">
                  <el-tag :type="getExpiryTagType(form.expiryDate)" size="small" effect="light">
                    {{ getExpiryText(form.expiryDate) }}
                  </el-tag>
                </div>
              </el-form-item>
            </div>
          </div>
        </el-collapse-transition>

        <!-- 批次选择（出库时显示） -->
        <el-collapse-transition>
          <div v-if="isOutbound && form.materialId" class="batch-section">
            <div class="form-row">
              <el-form-item :label="$t('inventory.selectBatch')" prop="batchNumber" class="form-item">
                <el-select
                  v-model="form.batchNumber"
                  :placeholder="$t('inventory.selectBatchPlaceholder')"
                  filterable
                  class="form-select"
                  clearable
                  @change="onBatchChange"
                >
                  <el-option
                    v-for="batch in batchStockList"
                    :key="batch.batchNumber"
                    :label="`${batch.batchNumber}（${$t('inventory.stock')}：${batch.remainingQuantity}kg）`"
                    :value="batch.batchNumber"
                  >
                    <div class="batch-option">
                      <div class="batch-main">
                        <span class="batch-number">{{ batch.batchNumber }}</span>
                        <span class="batch-stock">{{ $t('inventory.stock') }}{{ batch.remainingQuantity }}kg</span>
                      </div>
                      <div class="batch-info">
                        <span v-if="batch.warehouseLocation" class="info-item">
                          {{ $t('inventory.location') }}{{ batch.warehouseLocation }}
                        </span>
                        <span v-if="batch.productionDate" class="info-item">
                          {{ $t('inventory.productionDate') }}{{ batch.productionDate }}
                        </span>
                        <span v-if="batch.expiryDate" class="info-item">
                          {{ $t('inventory.expiryDate') }}{{ batch.expiryDate }}
                          <el-tag
                            :type="getExpiryTagType(batch.expiryDate)"
                            size="small"
                            effect="light"
                            class="expiry-tag"
                          >
                            {{ getExpiryText(batch.expiryDate) }}
                          </el-tag>
                        </span>
                      </div>
                    </div>
                  </el-option>
                </el-select>
                <div v-if="batchStockList.length === 0" class="hint-text warning-text">
                  {{ $t('inventory.noBatchStockAvailable') }}
                </div>
                <div v-else-if="!form.batchNumber" class="hint-text">
                  {{ $t('inventory.suggestSelectExpiringBatch') }}
                </div>
              </el-form-item>

              <el-form-item :label="$t('inventory.location')" prop="warehouseLocation" class="form-item">
                <el-input
                  v-model="form.warehouseLocation"
                  :placeholder="$t('inventory.autoFill')"
                  class="form-input"
                  disabled
                />
              </el-form-item>
            </div>
          </div>
        </el-collapse-transition>

        <!-- 关联原出库记录（归还时显示） -->
        <el-collapse-transition>
          <div v-if="form.type === 'return_in'" class="parent-record-section">
            <div class="form-row">
              <el-form-item
                :label="$t('inventory.originalOutboundRecord')"
                prop="parentRecordId"
                class="form-item required-item"
              >
                <el-select
                  v-model="form.parentRecordId"
                  :placeholder="$t('inventory.selectOriginalOutboundRecord')"
                  filterable
                  class="form-select"
                  clearable
                >
                  <el-option
                    v-for="record in consumeRecords"
                    :key="record.id"
                    :label="`${record.materialName} - ${record.quantity}kg - ${record.createTime}`"
                    :value="record.id"
                  />
                </el-select>
                <div class="hint-text">{{ $t('inventory.selectOutboundRecordHint') }}</div>
              </el-form-item>
            </div>
          </div>
        </el-collapse-transition>

        <!-- 数量和单价 -->
        <div class="form-row">
          <el-form-item :label="$t('inventory.quantity')" prop="quantity" class="form-item required-item">
            <el-input-number
              v-model="form.quantity"
              :min="0.01"
              :max="999999"
              :precision="2"
              :step="1"
              :placeholder="$t('inventory.quantityPlaceholder')"
              class="form-input-number"
              controls-position="right"
            />
            <span class="unit-label">kg</span>
            <!-- 出库数量警告 -->
            <div
              v-if="
                isOutbound && selectedMaterial && form.quantity > selectedMaterial.stockQuantity
              "
              class="quantity-warning"
            >
              <el-alert
                :title="`${$t('inventory.warning')}${$t('inventory.outboundQuantity')}(${form.quantity}kg)${$t('inventory.exceedsCurrentStock')}(${selectedMaterial.stockQuantity}kg)`"
                type="error"
                :closable="false"
                show-icon
              />
            </div>
          </el-form-item>

          <el-form-item :label="$t('inventory.unitPrice')" prop="unitPrice" class="form-item">
            <el-input-number
              v-model="form.unitPrice"
              :min="0"
              :precision="2"
              :step="0.01"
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
              :placeholder="$t('inventory.autoCalculate')"
              class="form-input-number"
              controls-position="right"
              disabled
            />
            <span class="unit-label">{{ $t('inventory.yuan') }}</span>
          </el-form-item>
        </div>

        <!-- 项目和仓库位置 -->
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
              <el-tag :type="getOperationTagType(form.type)">
                {{ getOperationText(form.type) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item :label="$t('inventory.quantity')">{{ form.quantity }} kg</el-descriptions-item>
            <el-descriptions-item :label="$t('inventory.unitPrice')"
              >{{ form.unitPrice || 0 }} {{ $t('inventory.yuanPerKg') }}</el-descriptions-item
            >
            <el-descriptions-item :label="$t('inventory.totalPrice')">{{ form.totalPrice || 0 }} {{ $t('inventory.yuan') }}</el-descriptions-item>
            <el-descriptions-item :label="$t('inventory.batchNumber')">{{
              form.batchNumber || $t('inventory.autoGenerate')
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
            :disabled="isSubmitDisabled"
          >
            <el-icon><Check /></el-icon>
            <span>{{ $t('inventory.confirmSubmit') }}</span>
          </el-button>
          <el-button @click="handleReset" class="reset-button">
            <el-icon><RefreshLeft /></el-icon>
            <span>{{ $t('inventory.resetForm') }}</span>
          </el-button>
          <el-button @click="handleCancel" class="cancel-button">
            <el-icon><Close /></el-icon>
            <span>{{ $t('inventory.cancelReturn') }}</span>
          </el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { useI18n } from 'vue-i18n';
import { ElMessage, ElMessageBox } from 'element-plus';
import { purchaseInbound, returnInbound, consumeOutbound, scrapMaterial, getBatchStockByMaterial } from '@/api/inventory';
import { getMaterialStockList } from '@/api/material';
import { getProjectList } from '@/api/project';
import { getConsumeRecordsByProject } from '@/api/inventory';
import {
  Plus,
  Check,
  Close,
  InfoFilled,
  Box,
  Document,
  Download,
  Upload,
  RefreshLeft,
  Delete,
} from '@element-plus/icons-vue';

export default {
  name: 'InventoryAdd',
  components: {
    Plus,
    Check,
    Close,
    InfoFilled,
    Box,
    Document,
    Download,
    Upload,
    RefreshLeft,
    Delete,
  },
  setup() {
    const router = useRouter();
    const route = useRoute();
    const { t } = useI18n();
    const formRef = ref(null);
    const submitLoading = ref(false);

    // 材料和项目列表
    const materialOptions = ref([]);
    const projects = ref([]);
    const consumeRecords = ref([]);
    const materialLoading = ref(false);
    const batchStockList = ref([]);

    // 表单数据
    const form = reactive({
      type: 'purchase',
      materialId: null,
      projectId: null,
      quantity: 0,
      unit: 'kg',
      unitPrice: null,
      totalPrice: null,
      warehouseLocation: '',
      remark: '',
      batchNumber: '',
      productionDate: '',
      expiryDate: '',
      parentRecordId: null,
    });

    // 计算属性：是否为入库操作
    const isInbound = computed(() => {
      return form.type === 'purchase' || form.type === 'return_in';
    });

    // 计算属性：是否为出库操作
    const isOutbound = computed(() => {
      return form.type === 'consume' || form.type === 'scrap';
    });

    // 计算总价
    const calculateTotalPrice = () => {
      if (form.unitPrice && form.quantity) {
        form.totalPrice = parseFloat((form.unitPrice * form.quantity).toFixed(2));
      }
    };

    // 计算选中的材料
    const selectedMaterial = computed(() => {
      if (!form.materialId) return null;
      return materialOptions.value.find((m) => m.id === form.materialId);
    });

    // 计算是否禁用提交按钮
    const isSubmitDisabled = computed(() => {
      if (!form.materialId || form.quantity <= 0) return true;
      // 出库时检查库存是否充足
      if (isOutbound.value && selectedMaterial.value) {
        return form.quantity > selectedMaterial.value.stockQuantity;
      }
      // 归还时必须选择原出库记录
      if (form.type === 'return_in' && !form.parentRecordId) return true;
      return false;
    });

    // 表单验证规则
    const rules = computed(() => ({
      type: [{ required: true, message: t('inventory.typeRequired'), trigger: 'change' }],
      materialId: [{ required: true, message: t('inventory.materialRequired'), trigger: 'change' }],
      quantity: [
        { required: true, message: t('inventory.quantityRequired'), trigger: 'blur' },
        {
          validator: (rule, value, callback) => {
            if (value <= 0) {
              callback(new Error(t('inventory.quantityGreaterThanZero')));
            } else if (
              isOutbound.value &&
              selectedMaterial.value &&
              value > selectedMaterial.value.stockQuantity
            ) {
              callback(
                new Error(`${t('inventory.outboundExceedsStock')} (${selectedMaterial.value.stockQuantity}kg)`),
              );
            } else {
              callback();
            }
          },
          trigger: 'blur',
        },
      ],
      parentRecordId: [
        {
          required: true,
          message: t('inventory.selectOriginalOutboundRecord'),
          trigger: 'change',
          validator: (rule, value, callback) => {
            if (form.type === 'return_in' && !value) {
              callback(new Error(t('inventory.returnMustSelectOutbound')));
            } else {
              callback();
            }
          },
        },
      ],
    }));

    // 获取页面标题
    const getPageTitle = () => {
      const titles = {
        purchase: t('inventory.purchaseInbound'),
        return_in: t('inventory.returnInbound'),
        consume: t('inventory.consumeOutbound'),
        scrap: t('inventory.scrapProcess'),
      };
      return titles[form.type] || t('inventory.inventoryOperation');
    };

    // 获取操作类型文本
    const getOperationText = (type) => {
      const texts = {
        purchase: t('inventory.purchaseInbound'),
        return_in: t('inventory.returnInbound'),
        consume: t('inventory.consumeOutbound'),
        scrap: t('inventory.scrap'),
      };
      return texts[type] || type;
    };

    // 获取操作类型标签样式
    const getOperationTagType = (type) => {
      const types = {
        purchase: 'success',
        return_in: 'success',
        consume: 'danger',
        scrap: 'info',
      };
      return types[type] || 'info';
    };

    // 操作类型变更时的处理
    const onTypeChange = (type) => {
      // 清空相关字段
      form.parentRecordId = null;
      form.batchNumber = '';
      form.productionDate = '';
      form.expiryDate = '';

      // 如果是归还入库，加载出库记录
      if (type === 'return_in') {
        fetchConsumeRecords();
      }
    };

    // 材料变更时的处理
    const onMaterialChange = (materialId) => {
      // 清空批次相关信息
      form.batchNumber = '';
      form.warehouseLocation = '';
      batchStockList.value = [];

      if (materialId) {
        const material = materialOptions.value.find((m) => m.id === materialId);
        if (material) {
          // 检查库存是否充足（如果是出库）
          if (isOutbound.value && material.stockQuantity <= 0) {
            ElMessage.warning(`${t('inventory.warning')}${material.name} ${t('inventory.currentStockIsZero')}`);
          }
          // 如果库存不足，显示警告
          if (material.stockQuantity < 10) {
            ElMessage.warning(
              `${t('inventory.notice')}${material.name} ${t('inventory.stockInsufficient')}(${t('inventory.onlyLeft')} ${material.stockQuantity}kg）`,
            );
          }
          // 如果是出库操作，获取批次库存
          if (isOutbound.value) {
            fetchBatchStock(materialId);
          }
        }
      }
    };

    // 获取批次库存
    const fetchBatchStock = async (materialId) => {
      try {
        const response = await getBatchStockByMaterial(materialId);
        if (response.code === 200) {
          batchStockList.value = response.data || [];
          // 如果只有一个批次，自动选择
          if (batchStockList.value.length === 1) {
            form.batchNumber = batchStockList.value[0].batchNumber;
            form.warehouseLocation = batchStockList.value[0].warehouseLocation || '';
          }
        } else {
          ElMessage.error(response.msg || t('inventory.getBatchStockFailed'));
        }
      } catch {
        ElMessage.error(t('inventory.getBatchStockFailed'));
      }
    };

    // 批次变更时的处理
    const onBatchChange = (batchNumber) => {
      if (batchNumber) {
        const selectedBatch = batchStockList.value.find((b) => b.batchNumber === batchNumber);
        if (selectedBatch) {
          form.warehouseLocation = selectedBatch.warehouseLocation || '';
        }
      } else {
        form.warehouseLocation = '';
      }
    };

    // 禁用未来日期
    const disabledFutureDate = (time) => {
      return time.getTime() > Date.now();
    };

    // 禁用过去日期
    const disabledPastDate = (time) => {
      return time.getTime() < Date.now() - 8.64e7;
    };

    // 获取有效期标签类型
    const getExpiryTagType = (expiryDate) => {
      if (!expiryDate) return 'info';
      const days = Math.ceil((new Date(expiryDate) - new Date()) / (1000 * 60 * 60 * 24));
      if (days < 0) return 'danger';
      if (days < 30) return 'warning';
      if (days < 90) return 'info';
      return 'success';
    };

    // 获取有效期文本
    const getExpiryText = (expiryDate) => {
      if (!expiryDate) return '';
      const days = Math.ceil((new Date(expiryDate) - new Date()) / (1000 * 60 * 60 * 24));
      if (days < 0) return `${t('inventory.expired')} ${Math.abs(days)} ${t('inventory.days')}`;
      if (days === 0) return t('inventory.expireToday');
      if (days < 30) return `${t('inventory.remaining')} ${days} ${t('inventory.days')}`;
      if (days < 90) return `${t('inventory.remainingAbout')} ${Math.floor(days / 30)} ${t('inventory.months')}`;
      return `${t('inventory.remainingAbout')} ${Math.floor(days / 30)} ${t('inventory.months')}`;
    };

    // 获取项目状态标签类型
    const getProjectStatusType = (status) => {
      const statusMap = {
        [t('inventory.ongoing')]: 'primary',
        [t('inventory.completed')]: 'success',
        [t('inventory.paused')]: 'warning',
        [t('inventory.cancelled')]: 'info',
      };
      return statusMap[status] || 'info';
    };

    // 提交表单
    const handleSubmit = () => {
      formRef.value.validate(async (valid) => {
        if (valid) {
          // 出库确认
          if (isOutbound.value) {
            try {
              await ElMessageBox.confirm(
                `${t('inventory.confirm')}${getOperationText(form.type)} ${form.quantity}kg ${selectedMaterial.value?.name}？`,
                t('inventory.operationConfirm'),
                {
                  confirmButtonText: t('common.confirm'),
                  cancelButtonText: t('common.cancel'),
                  type: 'warning',
                },
              );
            } catch {
              return;
            }
          }

          submitLoading.value = true;
          try {
            let response;
            const submitData = { ...form };

            // 根据操作类型调用不同接口
            switch (form.type) {
              case 'purchase':
                response = await purchaseInbound(submitData);
                break;
              case 'return_in':
                response = await returnInbound(submitData);
                break;
              case 'consume':
                response = await consumeOutbound(submitData);
                break;
              case 'scrap':
                response = await scrapMaterial(submitData);
                break;
              default:
                throw new Error(t('inventory.unknownOperationType'));
            }

            if (response.code === 200) {
              ElMessage.success({
                message: `${getOperationText(form.type)}${t('inventory.success')}！`,
                duration: 3000,
              });
              router.push('/inventory');
            } else {
              ElMessage.error({
                message: response.msg || t('inventory.operationFailed'),
                duration: 5000,
              });
            }
          } catch {
            ElMessage.error({
              message: t('inventory.networkError'),
              duration: 5000,
            });
          } finally {
            submitLoading.value = false;
          }
        } else {
          ElMessage.warning(t('inventory.checkFormCorrect'));
        }
      });
    };

    // 重置表单
    const handleReset = () => {
      ElMessageBox.confirm(t('inventory.confirmResetForm'), t('common.tip'), {
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('common.cancel'),
        type: 'warning',
      })
        .then(() => {
          formRef.value.resetFields();
          form.type = 'purchase';
          form.materialId = null;
          form.projectId = null;
          form.quantity = 0;
          form.unitPrice = null;
          form.totalPrice = null;
          form.warehouseLocation = '';
          form.remark = '';
          form.batchNumber = '';
          form.productionDate = '';
          form.expiryDate = '';
          form.parentRecordId = null;
          ElMessage.success(t('inventory.formReset'));
        })
        .catch(() => {});
    };

    // 获取材料列表
    const fetchMaterials = async () => {
      try {
        const response = await getMaterialStockList({ page: 1, limit: 1000 });
        if (response.code === 200) {
          materialOptions.value = response.data.map((item) => ({
            id: item.id,
            name: item.name,
            type: item.type,
            color: item.color,
            brand: item.brand,
            stockQuantity: item.stockQuantity || 0,
          }));
        }
      } catch {
        ElMessage.error(t('inventory.getMaterialListFailed'));
      }
    };

    // 搜索材料
    const searchMaterials = async (query) => {
      materialLoading.value = true;
      try {
        const response = await getMaterialStockList({ page: 1, limit: 100, keyword: query || '' });
        if (response.code === 200) {
          materialOptions.value = response.data.map((item) => ({
            id: item.id,
            name: item.name,
            type: item.type,
            color: item.color,
            brand: item.brand,
            stockQuantity: item.stockQuantity || 0,
          }));
        }
      } catch {
        ElMessage.error(t('inventory.searchMaterialFailed'));
      } finally {
        materialLoading.value = false;
      }
    };

    // 获取项目列表
    const fetchProjects = async () => {
      try {
        const response = await getProjectList({ page: 1, limit: 1000 });
        if (response.code === 200) {
          projects.value = response.data;
        }
      } catch {
        ElMessage.error(t('inventory.getProjectListFailed'));
      }
    };

    // 获取出库记录（用于归还时选择）
    const fetchConsumeRecords = async () => {
      try {
        const response = await getConsumeRecordsByProject(form.projectId || 0);
        if (response.code === 200) {
          consumeRecords.value = response.data || [];
        }
      } catch {
        ElMessage.error(t('inventory.getOutboundRecordFailed'));
      }
    };

    // 取消
    const handleCancel = () => {
      ElMessageBox.confirm(t('inventory.confirmCancelUnsavedLost'), t('common.tip'), {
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
      // 从URL参数获取操作类型
      const typeFromQuery = route.query.type;
      if (typeFromQuery && ['purchase', 'return_in', 'consume', 'scrap'].includes(typeFromQuery)) {
        form.type = typeFromQuery;
      }

      fetchMaterials();
      fetchProjects();

      // 如果是归还入库，加载出库记录
      if (form.type === 'return_in') {
        fetchConsumeRecords();
      }
    });

    return {
      formRef,
      submitLoading,
      materialOptions,
      projects,
      consumeRecords,
      materialLoading,
      batchStockList,
      form,
      rules,
      selectedMaterial,
      isInbound,
      isOutbound,
      isSubmitDisabled,
      handleSubmit,
      handleReset,
      handleCancel,
      searchMaterials,
      onMaterialChange,
      onTypeChange,
      onBatchChange,
      disabledFutureDate,
      disabledPastDate,
      getExpiryTagType,
      getExpiryText,
      getProjectStatusType,
      getPageTitle,
      getOperationText,
      getOperationTagType,
      calculateTotalPrice,
    };
  },
};
</script>

<style scoped>
.inventory-add {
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

/* 库存预警提示 */
.stock-warning-alert {
  margin-bottom: 12px;
  border-radius: 4px;
  padding: 8px 12px;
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

/* 材料库存提示 */
.material-stock-hint {
  margin-top: 4px;
}

/* 批次区域 */
.batch-section {
  margin-bottom: 12px;
}

/* 原出库记录区域 */
.parent-record-section {
  margin-bottom: 12px;
}

.hint-text {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.hint-text.warning-text {
  color: #f56c6c;
}

/* 批次选项样式 */
.batch-option {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 4px 0;
}

.batch-main {
  display: flex;
  align-items: center;
  gap: 12px;
}

.batch-number {
  font-weight: 500;
  font-size: 13px;
  color: var(--text-primary, #303133);
}

.batch-stock {
  font-size: 12px;
  color: #67c23a;
  font-weight: 500;
}

.batch-info {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: var(--text-secondary, #909399);
}

.batch-info .info-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.expiry-tag {
  margin-left: 4px;
}

/* 有效期提示 */
.expiry-hint {
  margin-top: 4px;
}

/* 数量警告 */
.quantity-warning {
  margin-top: 6px;
}

/* 单选按钮组 */
.radio-group {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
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

.submit-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .inventory-add {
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
