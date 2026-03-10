import request from '@/api/request';

// 获取即将过期的材料列表
export function getExpiringMaterials(params) {
  return request({
    url: '/expiry-warning/expiring',
    method: 'get',
    params,
  });
}

// 获取已过期的材料列表
export function getExpiredMaterials() {
  return request({
    url: '/expiry-warning/expired',
    method: 'get',
  });
}
