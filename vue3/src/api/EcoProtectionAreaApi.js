import request from "@/utils/request";

/**
 * 分页查询国家级文化生态保护区列表
 */
export function getEcoProtectionAreaPage(params, callbacks = {}) {
  return request.get('/eco-protection-area/page', params, callbacks);
}

/**
 * 获取所有启用的列表（前台使用）
 */
export function getEnabledEcoProtectionAreas(callbacks = {}) {
  return request.get('/eco-protection-area/list/enabled', null, callbacks);
}

/**
 * 根据ID获取详情
 */
export function getEcoProtectionAreaById(id, callbacks = {}) {
  return request.get(`/eco-protection-area/${id}`, null, callbacks);
}

/**
 * 创建
 */
export function createEcoProtectionArea(params, callbacks = {}) {
  return request.post('/eco-protection-area', params, callbacks);
}

/**
 * 更新
 */
export function updateEcoProtectionArea(params, callbacks = {}) {
  return request.put('/eco-protection-area', params, callbacks);
}

/**
 * 删除
 */
export function deleteEcoProtectionArea(id, callbacks = {}) {
  return request.delete(`/eco-protection-area/${id}`, callbacks);
}

/**
 * 更新状态
 */
export function updateEcoProtectionAreaStatus(id, status, callbacks = {}) {
  return request.put(`/eco-protection-area/${id}/status?status=${status}`, null, callbacks);
}
