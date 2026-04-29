import request from "@/utils/request";

/**
 * 获取机构分类树形列表
 */
export function getOrgCategoryTree(callbacks = {}) {
  return request.get('/org/category/tree', null, callbacks);
}

/**
 * 获取所有机构分类列表（平铺）
 */
export function getAllOrgCategories(callbacks = {}) {
  return request.get('/org/category/list', null, callbacks);
}

/**
 * 根据ID获取机构分类详情
 */
export function getOrgCategoryById(id, callbacks = {}) {
  return request.get(`/org/category/${id}`, null, callbacks);
}

/**
 * 创建机构分类
 */
export function createOrgCategory(params, callbacks = {}) {
  return request.post('/org/category', params, callbacks);
}

/**
 * 更新机构分类
 */
export function updateOrgCategory(params, callbacks = {}) {
  return request.put('/org/category', params, callbacks);
}

/**
 * 删除机构分类
 */
export function deleteOrgCategory(id, callbacks = {}) {
  return request.delete(`/org/category/${id}`, callbacks);
}

/**
 * 更新机构分类状态
 */
export function updateOrgCategoryStatus(id, status, callbacks = {}) {
  return request.put(`/org/category/${id}/status?status=${status}`, null, callbacks);
}
