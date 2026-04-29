import request from "@/utils/request";

/**
 * 分页查询机构列表
 */
export function getOrganizationPage(params, callbacks = {}) {
  return request.get('/organization/page', params, callbacks);
}

/**
 * 获取所有启用的机构列表（前台使用）
 */
export function getEnabledOrganizations(callbacks = {}) {
  return request.get('/organization/list/enabled', null, callbacks);
}

/**
 * 根据ID获取机构详情
 */
export function getOrganizationById(id, callbacks = {}) {
  return request.get(`/organization/${id}`, null, callbacks);
}

/**
 * 创建机构
 */
export function createOrganization(params, callbacks = {}) {
  return request.post('/organization', params, callbacks);
}

/**
 * 更新机构
 */
export function updateOrganization(params, callbacks = {}) {
  return request.put('/organization', params, callbacks);
}

/**
 * 删除机构
 */
export function deleteOrganization(id, callbacks = {}) {
  return request.delete(`/organization/${id}`, callbacks);
}

/**
 * 更新机构状态
 */
export function updateOrganizationStatus(id, status, callbacks = {}) {
  return request.put(`/organization/${id}/status?status=${status}`, null, callbacks);
}
