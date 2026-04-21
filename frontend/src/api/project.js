import request from '@/api/request';

// 获取项目列表
export function getProjectList(params) {
  return request({
    url: '/project/list',
    method: 'get',
    params,
  });
}

// 新增项目
export function addProject(data) {
  return request({
    url: '/project/add',
    method: 'post',
    data,
  });
}

// 获取项目详情
export function getProjectById(id) {
  return request({
    url: `/project/${id}`,
    method: 'get',
  });
}

// 更新项目
export function updateProject(data) {
  return request({
    url: '/project/update',
    method: 'put',
    data,
  });
}

// 删除项目
export function deleteProject(id) {
  return request({
    url: `/project/delete/${id}`,
    method: 'delete',
  });
}

// 获取项目统计信息
export function getProjectStatistics(id) {
  return request({
    url: `/project/${id}/statistics`,
    method: 'get',
  });
}

// 获取我的项目列表（普通用户）
export function getMyProjects(params) {
  return request({
    url: '/project/my-projects',
    method: 'get',
    params,
  });
}

// 获取项目耗材使用详情（普通用户）
export function getProjectMaterialUsage(id) {
  return request({
    url: `/project/${id}/material-usage`,
    method: 'get',
  });
}
