import request from './request';

// 获取材料列表
export function getMaterialList(params) {
  return request({
    url: '/material/list',
    method: 'get',
    params,
  });
}

// 获取材料详情
export function getMaterialById(id) {
  return request({
    url: `/material/${id}`,
    method: 'get',
  });
}

// 添加材料
export function addMaterial(data) {
  return request({
    url: '/material/add',
    method: 'post',
    data,
  });
}

// 更新材料
export function updateMaterial(data) {
  return request({
    url: '/material/update',
    method: 'put',
    data,
  });
}

// 删除材料
export function deleteMaterial(id) {
  return request({
    url: `/material/delete/${id}`,
    method: 'delete',
  });
}

// 获取材料类型列表
export function getMaterialTypes() {
  return request({
    url: '/material/types',
    method: 'get',
  });
}

// 获取材料库存列表（包含库存数量）
export function getMaterialStockList(params) {
  return request({
    url: '/material/stock/list',
    method: 'get',
    params,
  });
}

// 获取材料库存数量
export function getMaterialStock(materialId) {
  return request({
    url: `/material/stock/${materialId}`,
    method: 'get',
  });
}
