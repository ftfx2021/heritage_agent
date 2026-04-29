import request from "@/utils/request";

/**
 * 分页查询保护示范基地列表
 */
export function getEcoDemoBasePage(params, callbacks = {}) {
  return request.get('/eco-demo-base/page', params, callbacks);
}

/**
 * 获取所有启用的列表（前台使用）
 */
export function getEnabledEcoDemoBases(callbacks = {}) {
  return request.get('/eco-demo-base/list/enabled', null, callbacks);
}

/**
 * 创建
 */
export function createEcoDemoBase(params, callbacks = {}) {
  return request.post('/eco-demo-base', params, callbacks);
}

/**
 * 更新
 */
export function updateEcoDemoBase(params, callbacks = {}) {
  return request.put('/eco-demo-base', params, callbacks);
}

/**
 * 删除
 */
export function deleteEcoDemoBase(id, callbacks = {}) {
  return request.delete(`/eco-demo-base/${id}`, callbacks);
}

/**
 * 更新状态
 */
export function updateEcoDemoBaseStatus(id, status, callbacks = {}) {
  return request.put(`/eco-demo-base/${id}/status?status=${status}`, null, callbacks);
}
