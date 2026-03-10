import request from './request';

// 获取用户列表
export function getUserList(params) {
  return request({
    url: '/user/list',
    method: 'get',
    params,
  });
}

// 获取用户详情
export function getUserById(id) {
  return request({
    url: `/user/${id}`,
    method: 'get',
  });
}

// 添加用户
export function addUser(data) {
  return request({
    url: '/user/add',
    method: 'post',
    data,
  });
}

// 用户注册
export function register(data) {
  return request({
    url: '/user/register',
    method: 'post',
    data,
  });
}

// 更新用户
export function updateUser(data) {
  return request({
    url: '/user/update',
    method: 'put',
    data,
  });
}

// 删除用户
export function deleteUser(id) {
  return request({
    url: `/user/delete/${id}`,
    method: 'delete',
  });
}

// 用户登录
export function login(data) {
  return request({
    url: '/user/login',
    method: 'post',
    data,
  });
}

// 提交密码重置申请
export function requestPasswordReset(data) {
  return request({
    url: '/user/reset-password/request',
    method: 'post',
    data,
  });
}

// 获取待审批的密码重置申请列表
export function getPendingResetRequests(params) {
  return request({
    url: '/user/reset-password/pending',
    method: 'get',
    params,
  });
}

// 管理员批准密码重置申请
export function approvePasswordReset(requestId, data) {
  return request({
    url: `/user/reset-password/approve/${requestId}`,
    method: 'post',
    data,
  });
}

// 管理员拒绝密码重置申请
export function rejectPasswordReset(requestId, data) {
  return request({
    url: `/user/reset-password/reject/${requestId}`,
    method: 'post',
    data,
  });
}

// 管理员直接重置用户密码
export function adminResetPassword(userId) {
  return request({
    url: `/user/reset-password/admin/${userId}`,
    method: 'post',
    data: {},
  });
}
