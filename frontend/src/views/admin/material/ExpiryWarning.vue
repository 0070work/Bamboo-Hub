<template>
  <div class="expiry-warning">
    <h1 class="page-title">
      <el-icon><Warning /></el-icon>
      <span>材料过期预警</span>
    </h1>

    <el-card class="modern-card">
      <!-- 统计概览 -->
      <el-row :gutter="16" class="stats-row">
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-icon warning">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.expiring7Days }}</div>
              <div class="stat-label">7天内过期</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-icon danger">
              <el-icon><WarningFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.expiring30Days }}</div>
              <div class="stat-label">30天内过期</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-icon error">
              <el-icon><CircleCloseFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.expired }}</div>
              <div class="stat-label">已过期</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-icon success">
              <el-icon><CircleCheckFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.safe }}</div>
              <div class="stat-label">安全库存</div>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 操作区域 -->
      <div class="function-section mb-24">
        <div class="function-container">
          <div class="total-count">
            共
            <span class="text-primary">{{
              activeTab === 'expiring' ? expiringTotal : expiredTotal
            }}</span>
            条记录
          </div>
          <div class="action-buttons">
            <el-button type="primary" size="large" @click="refreshData" class="modern-button">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
            <el-dropdown class="export-dropdown">
              <el-button size="large" class="modern-button">
                <el-icon><Download /></el-icon>
                导出 Excel
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="exportData(activeTab)">
                    <el-icon><Document /></el-icon>
                    导出当前数据
                  </el-dropdown-item>
                  <el-dropdown-item @click="showExportDialog">
                    <el-icon><Calendar /></el-icon>
                    按日期导出
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </div>

      <!-- 标签页内容 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange" class="modern-tabs">
        <el-tab-pane label="即将过期" name="expiring">
          <el-alert
            title="即将过期的材料"
            type="warning"
            description="以下材料在指定时间内即将过期，请及时处理"
            show-icon
            class="mb-20"
          />

          <!-- 表格数据 -->
          <el-table
            :data="expiringMaterials"
            v-loading="expiringLoading"
            style="width: 100%"
            class="modern-table"
            stripe
            border
          >
            <el-table-column prop="id" label="记录ID" width="80" />
            <el-table-column prop="materialName" label="材料名称" min-width="150" />
            <el-table-column prop="materialType" label="类型" min-width="100" />
            <el-table-column prop="batchNumber" label="批次号" min-width="120">
              <template #default="scope">
                <el-tag v-if="scope.row.batchNumber" type="info" size="small">
                  {{ scope.row.batchNumber }}
                </el-tag>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="expiryDate" label="有效期" width="120">
              <template #default="scope">
                {{ scope.row.expiryDate || '-' }}
              </template>
            </el-table-column>
            <el-table-column label="距离过期" width="120" align="center">
              <template #default="scope">
                <el-tag :type="getDaysToExpiryTagType(scope.row.expiryDate)" class="status-tag">
                  {{ getDaysToExpiry(scope.row.expiryDate) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量(kg)" min-width="100" align="right">
              <template #default="scope">
                {{ formatNumber(scope.row.quantity) }}
              </template>
            </el-table-column>
            <el-table-column prop="warehouseLocation" label="仓库位置" min-width="120" />
            <el-table-column prop="lifecycleStatus" label="状态" min-width="100" align="center">
              <template #default="scope">
                <el-tag :type="getLifecycleStatusType(scope.row.lifecycleStatus)" size="small">
                  {{ getLifecycleStatusText(scope.row.lifecycleStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" align="center" fixed="right">
              <template #default="scope">
                <el-button type="primary" size="small" @click="handleProcess(scope.row)">
                  处理
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="expiringPage"
              v-model:page-size="expiringPageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="expiringTotal"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleExpiringSizeChange"
              @current-change="handleExpiringCurrentChange"
              class="modern-pagination"
            />
          </div>
        </el-tab-pane>

        <el-tab-pane label="已过期" name="expired">
          <el-alert
            title="已过期的材料"
            type="error"
            description="以下材料已过期，请立即处理"
            show-icon
            class="mb-20"
          />

          <!-- 表格数据 -->
          <el-table
            :data="expiredMaterials"
            v-loading="expiredLoading"
            style="width: 100%"
            class="modern-table"
            stripe
            border
          >
            <el-table-column prop="id" label="记录ID" width="80" />
            <el-table-column prop="materialName" label="材料名称" min-width="150" />
            <el-table-column prop="materialType" label="类型" min-width="100" />
            <el-table-column prop="batchNumber" label="批次号" min-width="120">
              <template #default="scope">
                <el-tag v-if="scope.row.batchNumber" type="info" size="small">
                  {{ scope.row.batchNumber }}
                </el-tag>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="expiryDate" label="有效期" width="120">
              <template #default="scope">
                {{ scope.row.expiryDate || '-' }}
              </template>
            </el-table-column>
            <el-table-column label="过期天数" width="120" align="center">
              <template #default="scope">
                <el-tag type="error" class="status-tag">
                  已过期 {{ getDaysSinceExpiry(scope.row.expiryDate) }} 天
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量(kg)" min-width="100" align="right">
              <template #default="scope">
                {{ formatNumber(scope.row.quantity) }}
              </template>
            </el-table-column>
            <el-table-column prop="warehouseLocation" label="仓库位置" min-width="120" />
            <el-table-column prop="lifecycleStatus" label="状态" min-width="100" align="center">
              <template #default="scope">
                <el-tag :type="getLifecycleStatusType(scope.row.lifecycleStatus)" size="small">
                  {{ getLifecycleStatusText(scope.row.lifecycleStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" align="center" fixed="right">
              <template #default="scope">
                <el-button type="danger" size="small" @click="handleScrap(scope.row)">
                  报废
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="expiredPage"
              v-model:page-size="expiredPageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="expiredTotal"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleExpiredSizeChange"
              @current-change="handleExpiredCurrentChange"
              class="modern-pagination"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 处理对话框 -->
    <el-dialog
      v-model="processDialogVisible"
      title="处理即将过期材料"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="processForm" label-width="100px">
        <el-form-item label="材料">
          <el-input v-model="processForm.materialName" disabled />
        </el-form-item>
        <el-form-item label="批次号">
          <el-input v-model="processForm.batchNumber" disabled />
        </el-form-item>
        <el-form-item label="有效期">
          <el-input v-model="processForm.expiryDate" disabled />
        </el-form-item>
        <el-form-item label="当前数量">
          <el-input :model-value="formatNumber(processForm.quantity)" disabled>
            <template #append>kg</template>
          </el-input>
        </el-form-item>
        <el-form-item label="处理方式">
          <el-radio-group v-model="processForm.processType">
            <el-radio label="priority_use">优先使用</el-radio>
            <el-radio label="return">退库</el-radio>
            <el-radio label="scrap">报废</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="processForm.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitProcess" :loading="submitLoading">
          确认处理
        </el-button>
      </template>
    </el-dialog>

    <!-- 导出日期筛选对话框 -->
    <el-dialog
      v-model="exportDialogVisible"
      title="按日期导出"
      width="500px"
      :before-close="closeExportDialog"
      class="export-dialog"
    >
      <el-form :model="exportDateRange" class="export-form">
        <el-form-item label="起始日期">
          <el-date-picker
            v-model="exportDateRange.startDate"
            type="date"
            placeholder="选择起始日期"
            size="large"
            style="width: 100%"
            @change="onStartDateChange"
          />
        </el-form-item>
        <el-form-item label="时间范围">
          <el-radio-group
            v-model="exportDateRange.rangeType"
            @change="onRangeTypeChange"
            class="range-group"
          >
            <el-radio label="custom">自定义结束日期</el-radio>
            <el-radio label="7days">7天</el-radio>
            <el-radio label="30days">30天</el-radio>
            <el-radio label="90days">90天</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="结束日期" v-if="exportDateRange.rangeType === 'custom'">
          <el-date-picker
            v-model="exportDateRange.endDate"
            type="date"
            placeholder="选择结束日期"
            size="large"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束日期" v-else>
          <el-input
            v-model="computedEndDate"
            readonly
            placeholder="自动计算的结束日期"
            size="large"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer gap-12">
          <el-button size="large" @click="closeExportDialog">取消</el-button>
          <el-button type="primary" size="large" @click="confirmExportByDate">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, nextTick, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { getExpiringMaterials, getExpiredMaterials, updateLifecycleStatus } from '@/api/inventory';
import { exportExcelWithHeaders } from '@/utils/exportExcel';
import {
  Warning,
  Download,
  ArrowDown,
  Refresh,
  Document,
  Calendar,
  Clock,
  WarningFilled,
  CircleCloseFilled,
  CircleCheckFilled,
} from '@element-plus/icons-vue';

export default {
  name: 'ExpiryWarningView',
  components: {
    Warning,
    Download,
    ArrowDown,
    Refresh,
    Document,
    Calendar,
    Clock,
    WarningFilled,
    CircleCloseFilled,
    CircleCheckFilled,
  },
  setup() {
    const activeTab = ref('expiring');

    // 即将过期材料相关
    const expiringMaterials = ref([]);
    const expiringLoading = ref(false);
    const expiringPage = ref(1);
    const expiringPageSize = ref(10);
    const expiringTotal = ref(0);

    // 已过期材料相关
    const expiredMaterials = ref([]);
    const expiredLoading = ref(false);
    const expiredPage = ref(1);
    const expiredPageSize = ref(10);
    const expiredTotal = ref(0);

    // 处理对话框
    const processDialogVisible = ref(false);
    const submitLoading = ref(false);
    const processForm = reactive({
      recordId: null,
      materialName: '',
      batchNumber: '',
      expiryDate: '',
      quantity: 0,
      processType: 'priority_use',
      remark: '',
    });

    // 响应式变量用于日期筛选
    const exportDateRange = ref({
      startDate: '',
      endDate: '',
      rangeType: 'custom',
    });

    // 计算得出的结束日期
    const computedEndDate = ref('');

    const exportDialogVisible = ref(false);

    // 统计数据
    const stats = computed(() => {
      const allMaterials = [...expiringMaterials.value, ...expiredMaterials.value];
      const expiring7Days = allMaterials.filter((item) => {
        const days = getDaysToExpiryNumber(item.expiryDate);
        return days > 0 && days <= 7;
      }).length;
      const expiring30Days = allMaterials.filter((item) => {
        const days = getDaysToExpiryNumber(item.expiryDate);
        return days > 0 && days <= 30;
      }).length;
      const expired = allMaterials.filter((item) => {
        const days = getDaysToExpiryNumber(item.expiryDate);
        return days <= 0;
      }).length;
      const safe = allMaterials.filter((item) => {
        const days = getDaysToExpiryNumber(item.expiryDate);
        return days > 30;
      }).length;

      return { expiring7Days, expiring30Days, expired, safe };
    });

    // 获取即将过期的材料
    const fetchExpiringMaterials = async () => {
      expiringLoading.value = true;
      try {
        const params = {
          days: 30,
          page: expiringPage.value,
          limit: expiringPageSize.value,
        };
        const response = await getExpiringMaterials(params);
        if (response.code === 200) {
          expiringMaterials.value = response.data || [];
          expiringTotal.value = response.count || 0;
        } else {
          ElMessage.error(response.msg || '获取即将过期材料失败');
        }
      } catch {
        ElMessage.error('获取即将过期材料失败');
      } finally {
        expiringLoading.value = false;
      }
    };

    // 获取已过期的材料
    const fetchExpiredMaterials = async () => {
      expiredLoading.value = true;
      try {
        const params = {
          page: expiredPage.value,
          limit: expiredPageSize.value,
        };
        const response = await getExpiredMaterials(params);
        if (response.code === 200) {
          expiredMaterials.value = response.data || [];
          expiredTotal.value = response.count || 0;
        } else {
          ElMessage.error(response.msg || '获取已过期材料失败');
        }
      } catch {
        ElMessage.error('获取已过期材料失败');
      } finally {
        expiredLoading.value = false;
      }
    };

    // 计算距离过期天数（数字）
    const getDaysToExpiryNumber = (expiryDate) => {
      if (!expiryDate) return 999;
      const today = new Date();
      today.setHours(0, 0, 0, 0);
      const expiry = new Date(expiryDate);
      expiry.setHours(0, 0, 0, 0);
      const diffTime = expiry.getTime() - today.getTime();
      return Math.ceil(diffTime / (1000 * 60 * 60 * 24));
    };

    // 计算距离过期天数（文本）
    const getDaysToExpiry = (expiryDate) => {
      const days = getDaysToExpiryNumber(expiryDate);
      if (days <= 0) return '已过期';
      return `还剩 ${days} 天`;
    };

    // 计算过期天数
    const getDaysSinceExpiry = (expiryDate) => {
      const days = getDaysToExpiryNumber(expiryDate);
      return days <= 0 ? Math.abs(days) : 0;
    };

    // 获取距离过期天数的标签类型
    const getDaysToExpiryTagType = (expiryDate) => {
      const days = getDaysToExpiryNumber(expiryDate);
      if (days <= 0) return 'error';
      if (days <= 3) return 'danger';
      if (days <= 7) return 'warning';
      return 'success';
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

    // 格式化数字
    const formatNumber = (num) => {
      if (num === null || num === undefined) return '0.00';
      return Number(num).toFixed(2);
    };

    // 切换标签页
    const handleTabChange = (tabName) => {
      nextTick(() => {
        if (tabName === 'expiring') {
          fetchExpiringMaterials();
        } else if (tabName === 'expired') {
          fetchExpiredMaterials();
        }
      });
    };

    // 刷新数据
    const refreshData = () => {
      if (activeTab.value === 'expiring') {
        fetchExpiringMaterials();
      } else {
        fetchExpiredMaterials();
      }
    };

    // 即将过期分页相关
    const handleExpiringSizeChange = (val) => {
      expiringPageSize.value = val;
      fetchExpiringMaterials();
    };

    const handleExpiringCurrentChange = (val) => {
      expiringPage.value = val;
      fetchExpiringMaterials();
    };

    // 已过期分页相关
    const handleExpiredSizeChange = (val) => {
      expiredPageSize.value = val;
      fetchExpiredMaterials();
    };

    const handleExpiredCurrentChange = (val) => {
      expiredPage.value = val;
      fetchExpiredMaterials();
    };

    // 处理即将过期材料
    const handleProcess = (row) => {
      processForm.recordId = row.id;
      processForm.materialName = row.materialName;
      processForm.batchNumber = row.batchNumber;
      processForm.expiryDate = row.expiryDate;
      processForm.quantity = row.quantity;
      processForm.processType = 'priority_use';
      processForm.remark = '';
      processDialogVisible.value = true;
    };

    // 提交处理
    const submitProcess = async () => {
      submitLoading.value = true;
      try {
        let response;
        if (processForm.processType === 'scrap') {
          response = await updateLifecycleStatus(processForm.recordId, {
            status: 'scrapped',
            reason: processForm.remark || '过期处理-报废',
          });
        } else {
          // 优先使用或退库，只记录备注
          response = { code: 200, msg: '处理成功' };
        }

        if (response.code === 200) {
          ElMessage.success('处理成功');
          processDialogVisible.value = false;
          fetchExpiringMaterials();
        } else {
          ElMessage.error(response.msg || '处理失败');
        }
      } catch {
        ElMessage.error('处理失败');
      } finally {
        submitLoading.value = false;
      }
    };

    // 处理已过期材料（报废）
    const handleScrap = async (row) => {
      try {
        await ElMessageBox.confirm(`确定要报废材料 "${row.materialName}" 吗？`, '确认报废', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
        });

        const response = await updateLifecycleStatus(row.id, {
          status: 'scrapped',
          reason: '已过期报废',
        });

        if (response.code === 200) {
          ElMessage.success('报废成功');
          fetchExpiredMaterials();
        } else {
          ElMessage.error(response.msg || '报废失败');
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('报废失败');
        }
      }
    };

    // 导出数据函数
    const exportData = async (tabName) => {
      try {
        let data = [];
        let filename = '';

        if (tabName === 'expiring') {
          data = expiringMaterials.value;
          filename = `即将过期材料_${new Date().toISOString().slice(0, 10)}.xlsx`;
        } else {
          data = expiredMaterials.value;
          filename = `已过期材料_${new Date().toISOString().slice(0, 10)}.xlsx`;
        }

        if (data.length === 0) {
          ElMessage.warning('暂无数据可导出');
          return;
        }

        // 准备导出数据
        const exportData = data.map((item) => ({
          记录ID: item.id,
          材料名称: item.materialName,
          类型: item.materialType,
          批次号: item.batchNumber || '-',
          有效期: item.expiryDate || '-',
          '数量(kg)': formatNumber(item.quantity),
          仓库位置: item.warehouseLocation || '-',
          状态: getLifecycleStatusText(item.lifecycleStatus),
          距离过期:
            tabName === 'expiring'
              ? getDaysToExpiry(item.expiryDate)
              : `已过期 ${getDaysSinceExpiry(item.expiryDate)} 天`,
        }));

        const headers = {
          记录ID: '记录ID',
          材料名称: '材料名称',
          类型: '类型',
          批次号: '批次号',
          有效期: '有效期',
          '数量(kg)': '数量(kg)',
          仓库位置: '仓库位置',
          状态: '状态',
          距离过期: '距离过期',
        };
        exportExcelWithHeaders(exportData, filename.replace('.xlsx', ''), headers, 'Sheet1');
        ElMessage.success('导出成功');
      } catch (error) {
        ElMessage.error('导出失败: ' + error.message);
      }
    };

    // 显示导出对话框
    const showExportDialog = () => {
      exportDialogVisible.value = true;
    };

    // 当开始日期改变时，如果选择了预设范围，则自动计算结束日期
    const onStartDateChange = () => {
      if (exportDateRange.value.rangeType !== 'custom' && exportDateRange.value.startDate) {
        computeEndDate();
      }
    };

    // 当范围类型改变时，重新计算结束日期
    const onRangeTypeChange = () => {
      if (exportDateRange.value.rangeType !== 'custom' && exportDateRange.value.startDate) {
        computeEndDate();
      } else {
        computedEndDate.value = '';
      }
    };

    // 根据开始日期和选择的范围类型计算结束日期
    const computeEndDate = () => {
      if (!exportDateRange.value.startDate || exportDateRange.value.rangeType === 'custom') {
        computedEndDate.value = '';
        return;
      }

      const startDate = new Date(exportDateRange.value.startDate);
      let daysToAdd = 0;

      switch (exportDateRange.value.rangeType) {
        case '7days':
          daysToAdd = 7;
          break;
        case '30days':
          daysToAdd = 30;
          break;
        case '90days':
          daysToAdd = 90;
          break;
        default:
          daysToAdd = 0;
      }

      const endDate = new Date(startDate);
      endDate.setDate(startDate.getDate() + daysToAdd);

      // 格式化日期为 YYYY-MM-DD
      const year = endDate.getFullYear();
      const month = String(endDate.getMonth() + 1).padStart(2, '0');
      const day = String(endDate.getDate()).padStart(2, '0');
      computedEndDate.value = `${year}-${month}-${day}`;
    };

    // 确认按日期导出
    const confirmExportByDate = async () => {
      let exportParams = { ...exportDateRange.value };

      if (exportDateRange.value.rangeType !== 'custom') {
        if (!exportDateRange.value.startDate) {
          ElMessage.warning('请选择起始日期');
          return;
        }
        exportParams.endDate = computedEndDate.value;
      } else {
        if (!exportDateRange.value.startDate || !exportDateRange.value.endDate) {
          ElMessage.warning('请选择起始日期和结束日期');
          return;
        }
      }

      await exportDataByDate(exportParams);
      exportDialogVisible.value = false;
    };

    // 按日期导出数据
    const exportDataByDate = async (dateRange) => {
      try {
        let data = [];
        if (activeTab.value === 'expiring') {
          data = expiringMaterials.value;
        } else {
          data = expiredMaterials.value;
        }

        // 根据日期范围筛选数据
        const startDate = new Date(dateRange.startDate);
        const endDate = new Date(dateRange.endDate);
        endDate.setHours(23, 59, 59, 999);

        const filteredData = data.filter((item) => {
          const itemDate = new Date(item.expiryDate);
          return itemDate >= startDate && itemDate <= endDate;
        });

        if (filteredData.length === 0) {
          ElMessage.warning('指定日期范围内暂无数据可导出');
          return;
        }

        // 准备导出数据
        const exportData = filteredData.map((item) => ({
          记录ID: item.id,
          材料名称: item.materialName,
          类型: item.materialType,
          批次号: item.batchNumber || '-',
          有效期: item.expiryDate || '-',
          '数量(kg)': formatNumber(item.quantity),
          仓库位置: item.warehouseLocation || '-',
          状态: getLifecycleStatusText(item.lifecycleStatus),
          距离过期:
            activeTab.value === 'expiring'
              ? getDaysToExpiry(item.expiryDate)
              : `已过期 ${getDaysSinceExpiry(item.expiryDate)} 天`,
        }));

        const headers = {
          记录ID: '记录ID',
          材料名称: '材料名称',
          类型: '类型',
          批次号: '批次号',
          有效期: '有效期',
          '数量(kg)': '数量(kg)',
          仓库位置: '仓库位置',
          状态: '状态',
          距离过期: '距离过期',
        };

        const filename =
          activeTab.value === 'expiring'
            ? `即将过期材料_${dateRange.startDate}_至_${dateRange.endDate}`
            : `已过期材料_${dateRange.startDate}_至_${dateRange.endDate}`;

        exportExcelWithHeaders(exportData, filename, headers, 'Sheet1', dateRange);
        ElMessage.success('导出成功');
      } catch (error) {
        ElMessage.error('导出失败: ' + error.message);
      }
    };

    // 关闭导出对话框
    const closeExportDialog = () => {
      exportDialogVisible.value = false;
      exportDateRange.value = { startDate: '', endDate: '', rangeType: 'custom' };
      computedEndDate.value = '';
    };

    onMounted(() => {
      fetchExpiringMaterials();
    });

    return {
      activeTab,
      expiringMaterials,
      expiringLoading,
      expiringPage,
      expiringPageSize,
      expiringTotal,
      expiredMaterials,
      expiredLoading,
      expiredPage,
      expiredPageSize,
      expiredTotal,
      stats,
      processDialogVisible,
      processForm,
      submitLoading,
      exportDateRange,
      exportDialogVisible,
      computedEndDate,
      getDaysToExpiry,
      getDaysSinceExpiry,
      getDaysToExpiryTagType,
      getLifecycleStatusType,
      getLifecycleStatusText,
      formatNumber,
      handleTabChange,
      refreshData,
      handleExpiringSizeChange,
      handleExpiringCurrentChange,
      handleExpiredSizeChange,
      handleExpiredCurrentChange,
      handleProcess,
      submitProcess,
      handleScrap,
      exportData,
      showExportDialog,
      confirmExportByDate,
      closeExportDialog,
      onStartDateChange,
      onRangeTypeChange,
    };
  },
};
</script>

<style scoped>
.expiry-warning {
  background-color: var(--bg-color);
  padding: var(--page-padding);
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 24px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-title .el-icon {
  font-size: 28px;
  color: var(--primary-color);
}

.stats-row {
  margin-bottom: 24px;
}

.stat-item {
  display: flex;
  align-items: center;
  padding: 16px;
  background-color: #f8fafc;
  border-radius: 12px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  font-size: 20px;
}

.stat-icon.warning {
  background-color: #fef3c7;
  color: #d97706;
}

.stat-icon.danger {
  background-color: #fee2e2;
  color: #dc2626;
}

.stat-icon.error {
  background-color: #fecaca;
  color: #991b1b;
}

.stat-icon.success {
  background-color: #d1fae5;
  color: #059669;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 22px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 2px;
}

.stat-label {
  font-size: 12px;
  color: #6b7280;
}

.modern-card {
  border-radius: var(--border-radius-lg);
  box-shadow: var(--box-shadow-sm);
  border: none;
  overflow: hidden;
  transition: var(--transition-all);
}

.modern-card:hover {
  box-shadow: var(--box-shadow-md);
}

.function-section {
  position: relative;
}

.function-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.total-count {
  font-size: 14px;
  color: #64748b;
}

.total-count .text-primary {
  color: #0d9488;
  font-weight: 600;
}

.action-buttons {
  display: flex;
  gap: 12px;
}

.modern-button {
  transition: var(--transition-all);
}

.modern-button:hover {
  transform: translateY(-1px);
}

.export-dropdown {
  margin-left: 8px;
}

.mb-20 {
  margin-bottom: 20px;
}

.mb-24 {
  margin-bottom: 24px;
}

.modern-tabs {
  margin-top: 16px;
}

.modern-table {
  border-radius: var(--border-radius-md);
  overflow: hidden;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  padding-top: 20px;
  border-top: 1px solid var(--border-color);
  margin-top: 24px;
}

.modern-pagination {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

/* 导出对话框样式 */
.export-dialog .el-dialog__header {
  background-color: var(--background-light);
  border-bottom: 1px solid var(--border-color);
}

.export-dialog .el-dialog__title {
  font-weight: 600;
  color: var(--text-primary);
}

.range-group {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-top: 8px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .function-container {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
  }

  .action-buttons {
    justify-content: flex-start;
  }
}

@media (max-width: 768px) {
  .expiry-warning {
    padding: 16px;
  }

  .page-title {
    font-size: 18px;
  }

  .range-group {
    flex-direction: column;
    gap: 8px;
  }

  .action-buttons {
    flex-direction: column;
  }

  .modern-button {
    width: 100%;
    justify-content: center;
  }

  .el-table {
    font-size: 13px;
  }

  .el-table th,
  .el-table td {
    padding: 10px 8px;
  }

  .pagination-container {
    justify-content: center;
  }
}
</style>
