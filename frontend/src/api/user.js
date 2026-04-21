import request from './request';

/**
 * 用户管理 API 接口
 * 提供用户的增删改查、登录注册及密码重置功能
 */

/**
 * 获取用户列表（分页）
 * @param {Object} params - 查询参数
 * @param {number} [params.page=1] - 页码
 * @param {number} [params.limit=10] - 每页数量
 * @param {string} [params.keyword] - 关键词搜索（支持用户名、真实姓名）
 * @param {string} [params.role] - 角色筛选（admin/user）
 * @returns {Promise<Object>} 返回用户列表和总数 { code, msg, data: [], count }
 */
export function getUserList(params) {
  return request({
    url: '/user/list',
    method: 'get',
    params,
  });
}

/**
 * 获取用户详情
 * @param {number} id - 用户ID
 * @returns {Promise<Object>} 返回用户详情 { code, msg, data: User }
 */
export function getUserById(id) {
  return request({
    url: `/user/${id}`,
    method: 'get',
  });
}

/**
 * 添加用户（管理员）
 * @param {Object} data - 用户信息
 * @param {string} data.username - 用户名
 * @param {string} data.password - 密码
 * @param {string} [data.realName] - 真实姓名
 * @param {string} [data.email] - 邮箱
 * @param {string} [data.phone] - 手机号
 * @param {string} [data.role='user'] - 角色（admin/user）
 * @returns {Promise<Object>} 返回添加结果 { code, msg, data: User }
 */
export function addUser(data) {
  return request({
    url: '/user/add',
    method: 'post',
    data,
  });
}

/**
 * 用户注册
 * @param {Object} data - 注册信息
 * @param {string} data.username - 用户名
 * @param {string} data.password - 密码
 * @param {string} [data.realName] - 真实姓名
 * @param {string} [data.email] - 邮箱
 * @param {string} [data.phone] - 手机号
 * @param {string} [data.captcha] - 验证码
 * @returns {Promise<Object>} 返回注册结果 { code, msg, data: User }
 */
export function register(data) {
  return request({
    url: '/user/register',
    method: 'post',
    data,
  });
}

/**
 * 更新用户信息
 * @param {Object} data - 用户信息（必须包含id）
 * @param {number} data.id - 用户ID
 * @param {string} [data.realName] - 真实姓名
 * @param {string} [data.email] - 邮箱
 * @param {string} [data.phone] - 手机号
 * @param {string} [data.role] - 角色（admin/user）
 * @param {string} [data.currentPassword] - 当前密码（修改密码时必填）
 * @param {string} [data.newPassword] - 新密码（修改密码时必填）
 * @returns {Promise<Object>} 返回更新结果 { code, msg }
 */
export function updateUser(data) {
  return request({
    url: '/user/update',
    method: 'put',
    data,
  });
}

/**
 * 删除用户（逻辑删除）
 * @param {number} id - 用户ID
 * @returns {Promise<Object>} 返回删除结果 { code, msg }
 */
export function deleteUser(id) {
  return request({
    url: `/user/delete/${id}`,
    method: 'delete',
  });
}

/**
 * 用户登录
 * @param {Object} data - 登录信息
 * @param {string} data.username - 用户名
 * @param {string} data.password - 密码
 * @param {string} [data.captcha] - 验证码
 * @returns {Promise<Object>} 返回登录结果 { code, msg, data: { token, user } }
 */
export function login(data) {
  return request({
    url: '/user/login',
    method: 'post',
    data,
  });
}

/**
 * 提交密码重置申请
 * @param {Object} data - 申请信息
 * @param {string} data.username - 用户名
 * @param {string} [data.reason] - 申请原因
 * @returns {Promise<Object>} 返回申请结果 { code, msg }
 */
export function requestPasswordReset(data) {
  return request({
    url: '/user/reset-password/request',
    method: 'post',
    data,
  });
}

/**
 * 获取待审批的密码重置申请列表（管理员）
 * @param {Object} params - 查询参数
 * @param {number} [params.page=1] - 页码
 * @param {number} [params.limit=10] - 每页数量
 * @returns {Promise<Object>} 返回申请列表 { code, msg, data: [], count }
 */
export function getPendingResetRequests(params) {
  return request({
    url: '/user/reset-password/pending',
    method: 'get',
    params,
  });
}

/**
 * 管理员批准密码重置申请
 * @param {number} requestId - 申请ID
 * @param {Object} data - 审批信息
 * @param {string} [data.newPassword] - 新密码（不传则自动生成）
 * @returns {Promise<Object>} 返回审批结果 { code, msg, data: { newPassword } }
 */
export function approvePasswordReset(requestId, data) {
  return request({
    url: `/user/reset-password/approve/${requestId}`,
    method: 'post',
    data,
  });
}

/**
 * 管理员拒绝密码重置申请
 * @param {number} requestId - 申请ID
 * @param {Object} data - 拒绝信息
 * @param {string} [data.rejectReason] - 拒绝原因
 * @returns {Promise<Object>} 返回拒绝结果 { code, msg }
 */
export function rejectPasswordReset(requestId, data) {
  return request({
    url: `/user/reset-password/reject/${requestId}`,
    method: 'post',
    data,
  });
}

/**
 * 管理员直接重置用户密码
 * @param {number} userId - 用户ID
 * @returns {Promise<Object>} 返回重置结果 { code, msg, data: { newPassword } }
 */
export function adminResetPassword(userId) {
  return request({
    url: `/user/reset-password/admin/${userId}`,
    method: 'post',
    data: {},
  });
}
