import request from '@/api/request';

// 获取库存列表
export function getInventoryList(params) {
  return request({
    url: '/inventory/list',
    method: 'get',
    params,
  });
}

// 获取库存记录详情
export function getInventoryById(id) {
  return request({
    url: `/inventory/${id}`,
    method: 'get',
  });
}

// 更新库存记录
export function updateInventory(data) {
  return request({
    url: '/inventory/update',
    method: 'put',
    data,
  });
}

// 删除库存记录
export function deleteInventory(id) {
  return request({
    url: `/inventory/delete/${id}`,
    method: 'delete',
  });
}

// ==================== 新的库存操作接口 ====================

// 采购入库
export function purchaseInbound(data) {
  return request({
    url: '/inventory/purchase',
    method: 'post',
    data,
  });
}

// 归还入库
export function returnInbound(data) {
  return request({
    url: '/inventory/return-in',
    method: 'post',
    data,
  });
}

// 领用出库
export function consumeOutbound(data) {
  return request({
    url: '/inventory/consume',
    method: 'post',
    data,
  });
}

// 项目归还
export function returnFromProject(data) {
  return request({
    url: '/inventory/return-out',
    method: 'post',
    data,
  });
}

// 报废处理
export function scrapMaterial(data) {
  return request({
    url: '/inventory/scrap',
    method: 'post',
    data,
  });
}

// 更新生命周期状态
export function updateLifecycleStatus(id, data) {
  return request({
    url: `/inventory/lifecycle/${id}`,
    method: 'put',
    data,
  });
}

// ==================== 查询统计接口 ====================

// 获取库存统计
export function getStockStatistics() {
  return request({
    url: '/inventory/statistics',
    method: 'get',
  });
}

// 获取过期预警
export function getExpiryWarning(days = 90) {
  return request({
    url: '/inventory/expiry-warning',
    method: 'get',
    params: { days },
  });
}

// 获取项目材料使用情况
export function getProjectMaterialUsage(projectId) {
  return request({
    url: `/inventory/project-usage/${projectId}`,
    method: 'get',
  });
}

// 获取材料当前库存
export function getCurrentStock(materialId) {
  return request({
    url: `/inventory/stock/${materialId}`,
    method: 'get',
  });
}

// 获取项目下的出库记录
export function getConsumeRecordsByProject(projectId) {
  return request({
    url: `/inventory/project/${projectId}/records`,
    method: 'get',
  });
}

// 获取材料的批次库存列表
export function getBatchStockByMaterial(materialId) {
  return request({
    url: `/inventory/batch-stock/${materialId}`,
    method: 'get',
  });
}

// ==================== 兼容旧接口（保留但标记为废弃） ====================

// 获取库存统计（旧接口，兼容用）
export function getInventoryStatistics(params) {
  return request({
    url: '/inventory/statistics',
    method: 'get',
    params,
  });
}

// 新增库存记录（旧接口，兼容用）
export function addInventory(data) {
  return request({
    url: '/inventory/purchase',
    method: 'post',
    data,
  });
}

// 归还材料到仓库（旧接口，兼容用）
export function returnInventory(data) {
  return request({
    url: '/inventory/return-in',
    method: 'post',
    data,
  });
}

// 确认材料消耗（旧接口，兼容用）
export function consumeInventory(data) {
  return request({
    url: '/inventory/consume',
    method: 'post',
    data,
  });
}

// 获取项目材料使用记录（旧接口，兼容用）
export function getProjectMaterials(projectId) {
  return request({
    url: `/inventory/project/${projectId}/records`,
    method: 'get',
  });
}

// ==================== 新增兼容函数 ====================

// 获取即将过期的材料（兼容 ExpiryWarning.vue）
export function getExpiringMaterials(params) {
  return request({
    url: '/expiry-warning/expiring',
    method: 'get',
    params,
  });
}

// 获取已过期的材料（兼容 ExpiryWarning.vue）
export function getExpiredMaterials(params) {
  return request({
    url: '/expiry-warning/expired',
    method: 'get',
    params,
  });
}

// 获取项目库存记录（兼容 ProjectMaterialManage.vue）
export function getProjectInventoryRecords(projectId) {
  return request({
    url: `/inventory/project/${projectId}/records`,
    method: 'get',
  });
}
