import request from '@/api/request';

// 获取管理员仪表盘统计数据
export function getAdminStats() {
  return request({
    url: '/dashboard/admin-stats',
    method: 'get',
  });
}

// 获取材料库存统计数据
export function getMaterialInventoryStats() {
  return request({
    url: '/dashboard/material-inventory-stats',
    method: 'get',
  });
}

// 获取库存预警信息
export function getInventoryWarnings() {
  return request({
    url: '/dashboard/inventory-warnings',
    method: 'get',
  });
}

// 预测特定材料的库存
export function predictInventory(materialId) {
  return request({
    url: `/dashboard/predict-inventory/${materialId}`,
    method: 'get',
  });
}

// 获取材料分类统计数据
export function getMaterialCategoryStats() {
  return request({
    url: '/dashboard/material-category-stats',
    method: 'get',
  });
}

// 获取四维度加权库存预警信息
export function getFourDimensionWarnings() {
  return request({
    url: '/dashboard/inventory-warnings-v2',
    method: 'get',
  });
}

// 获取特定材料的四维度预警详情
export function predictInventoryV2(materialId) {
  return request({
    url: `/dashboard/predict-inventory-v2/${materialId}`,
    method: 'get',
  });
}

// LSTM深度学习预测
export function predictWithLSTM(materialId) {
  return request({
    url: `/lstm/predict/${materialId}`,
    method: 'get',
  });
}

// LSTM批量预测
export function predictBatchWithLSTM(materialIds) {
  return request({
    url: '/lstm/predict/batch',
    method: 'post',
    data: materialIds,
  });
}

// 手动触发LSTM模型训练（异步，返回taskId）
export function trainModel() {
  return request({
    url: '/lstm/train',
    method: 'post',
  });
}

// 查询训练任务状态
export function getTrainingStatus(taskId) {
  return request({
    url: `/lstm/train/status/${taskId}`,
    method: 'get',
  });
}

// 获取LSTM模型性能指标
export function getModelMetrics() {
  return request({
    url: '/lstm/metrics',
    method: 'get',
  });
}
