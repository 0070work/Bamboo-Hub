import request from './request';

/**
 * 材料管理 API 接口
 * 提供材料的增删改查及库存相关功能
 */

/**
 * 获取材料列表（分页）
 * @param {Object} params - 查询参数
 * @param {number} [params.page=1] - 页码
 * @param {number} [params.limit=10] - 每页数量
 * @param {string} [params.keyword] - 关键词搜索（支持名称、类型、品牌、颜色）
 * @param {string} [params.name] - 材料名称（精确匹配）
 * @param {string} [params.type] - 材料类型
 * @param {string} [params.brand] - 品牌
 * @param {string} [params.color] - 颜色
 * @param {string} [params.startDate] - 开始日期（YYYY-MM-DD）
 * @param {string} [params.endDate] - 结束日期（YYYY-MM-DD）
 * @returns {Promise<Object>} 返回材料列表和总数 { code, msg, data: [], count }
 */
export function getMaterialList(params) {
  return request({
    url: '/material/list',
    method: 'get',
    params,
  });
}

/**
 * 获取材料详情
 * @param {number} id - 材料ID
 * @returns {Promise<Object>} 返回材料详情 { code, msg, data: Material }
 */
export function getMaterialById(id) {
  return request({
    url: `/material/${id}`,
    method: 'get',
  });
}

/**
 * 添加材料
 * @param {Object} data - 材料信息
 * @param {string} data.name - 材料名称
 * @param {string} data.type - 材料类型
 * @param {string} [data.brand] - 品牌
 * @param {string} [data.color] - 颜色
 * @param {number} [data.weight] - 重量(kg)
 * @param {number} [data.meltingPoint] - 熔点(°C)
 * @param {number} [data.diameter] - 直径(mm)
 * @param {number} [data.unitPrice] - 单价
 * @param {number} [data.supplierId] - 供应商ID
 * @param {string} [data.description] - 描述
 * @returns {Promise<Object>} 返回添加结果 { code, msg, data: Material }
 */
export function addMaterial(data) {
  return request({
    url: '/material/add',
    method: 'post',
    data,
  });
}

/**
 * 更新材料
 * @param {Object} data - 材料信息（必须包含id）
 * @param {number} data.id - 材料ID
 * @param {string} [data.name] - 材料名称
 * @param {string} [data.type] - 材料类型
 * @param {string} [data.brand] - 品牌
 * @param {string} [data.color] - 颜色
 * @param {number} [data.weight] - 重量(kg)
 * @param {number} [data.meltingPoint] - 熔点(°C)
 * @param {number} [data.diameter] - 直径(mm)
 * @param {number} [data.unitPrice] - 单价
 * @param {number} [data.supplierId] - 供应商ID
 * @param {string} [data.description] - 描述
 * @returns {Promise<Object>} 返回更新结果 { code, msg }
 */
export function updateMaterial(data) {
  return request({
    url: '/material/update',
    method: 'put',
    data,
  });
}

/**
 * 删除材料（逻辑删除）
 * @param {number} id - 材料ID
 * @returns {Promise<Object>} 返回删除结果 { code, msg }
 */
export function deleteMaterial(id) {
  return request({
    url: `/material/delete/${id}`,
    method: 'delete',
  });
}

/**
 * 获取材料类型列表
 * @returns {Promise<Object>} 返回材料类型列表 { code, msg, data: string[] }
 */
export function getMaterialTypes() {
  return request({
    url: '/material/types',
    method: 'get',
  });
}

/**
 * 获取材料库存列表（包含库存数量）
 * @param {Object} params - 查询参数
 * @param {number} [params.page=1] - 页码
 * @param {number} [params.limit=10] - 每页数量
 * @param {string} [params.keyword] - 关键词搜索
 * @returns {Promise<Object>} 返回带库存数量的材料列表 { code, msg, data: [], count }
 */
export function getMaterialStockList(params) {
  return request({
    url: '/material/stock/list',
    method: 'get',
    params,
  });
}

/**
 * 获取材料库存数量
 * @param {number} materialId - 材料ID
 * @returns {Promise<Object>} 返回库存数量 { code, msg, data: number }
 */
export function getMaterialStock(materialId) {
  return request({
    url: `/material/stock/${materialId}`,
    method: 'get',
  });
}
