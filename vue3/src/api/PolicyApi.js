import request from "@/utils/request";

/**
 * 分页查询政策列表（后台）
 */
export function getPolicyPage(params, callbacks = {}) {
  return request.get('/policy/page', params, callbacks);
}

/**
 * 前台分页查询政策列表
 */
export function getEnabledPolicyPage(params, callbacks = {}) {
  return request.get('/policy/front/page', params, callbacks);
}

/**
 * 获取发布年份列表
 */
export function getPolicyYears(callbacks = {}) {
  return request.get('/policy/years', null, callbacks);
}

/**
 * 根据ID获取政策详情
 */
export function getPolicyById(id, callbacks = {}) {
  return request.get(`/policy/${id}`, null, callbacks);
}

/**
 * 创建政策
 */
export function createPolicy(params, callbacks = {}) {
  return request.post('/policy', params, callbacks);
}

/**
 * 更新政策
 */
export function updatePolicy(params, callbacks = {}) {
  return request.put('/policy', params, callbacks);
}

/**
 * 删除政策
 */
export function deletePolicy(id, callbacks = {}) {
  return request.delete(`/policy/${id}`, callbacks);
}

/**
 * 更新政策状态
 */
export function updatePolicyStatus(id, status, callbacks = {}) {
  return request.put(`/policy/${id}/status?status=${status}`, null, callbacks);
}
