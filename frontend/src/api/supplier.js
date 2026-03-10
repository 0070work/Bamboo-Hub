import request from './request';

// 获取供应商列表
export function getSupplierList(params) {
  return request({
    url: '/supplier/list',
    method: 'get',
    params,
  });
}

// 获取供应商详情
export function getSupplierById(id) {
  return request({
    url: `/supplier/${id}`,
    method: 'get',
  });
}

// 添加供应商
export function addSupplier(data) {
  return request({
    url: '/supplier/add',
    method: 'post',
    data,
  });
}

// 更新供应商
export function updateSupplier(data) {
  return request({
    url: '/supplier/update',
    method: 'put',
    data,
  });
}

// 删除供应商
export function deleteSupplier(id) {
  return request({
    url: `/supplier/delete/${id}`,
    method: 'delete',
  });
}
