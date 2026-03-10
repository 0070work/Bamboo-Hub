import request from '@/api/request';

// 获取申请列表（管理员）
export function getApplicationList(params) {
  return request({
    url: '/application/list',
    method: 'get',
    params,
  });
}

// 提交申请
export function addApplication(data) {
  return request({
    url: '/application/add',
    method: 'post',
    data,
  });
}

// 获取我的申请列表（普通用户）
export function getMyApplicationList(params) {
  return request({
    url: '/application/my-list',
    method: 'get',
    params,
  });
}

// 审批申请
export function approveApplication(data) {
  return request({
    url: '/application/approve',
    method: 'put',
    data,
  });
}
