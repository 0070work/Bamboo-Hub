import request from '@/api/request';

// 获取库存列表
export function getInventoryList(params) {
  return request({
    url: '/inventory/list',
    method: 'get',
    params,
  });
}

// 新增库存记录
export function addInventory(data) {
  return request({
    url: '/inventory/add',
    method: 'post',
    data,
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

// 获取库存批次列表
export function getInventoryBatchList(params) {
  return request({
    url: '/inventory-batch/list',
    method: 'get',
    params,
  });
}

// 获取库存统计
export function getInventoryStatistics(params) {
  return request({
    url: '/inventory/statistics',
    method: 'get',
    params,
  });
}
