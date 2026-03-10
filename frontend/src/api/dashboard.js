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
