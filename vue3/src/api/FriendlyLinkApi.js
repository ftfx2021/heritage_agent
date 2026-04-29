/**
 * 友情链接相关API接口
 * @author system
 */

import request from '@/utils/request'

/**
 * 创建友情链接
 */
export function createFriendlyLink(params, callbacks) {
  return request.post('/friendly-link/create', params, callbacks)
}

/**
 * 获取友情链接详情
 */
export function getFriendlyLinkDetail(params, callbacks) {
  return request.get(`/friendly-link/${params.id}`, null, callbacks)
}

/**
 * 分页查询友情链接列表
 */
export function getFriendlyLinkPage(params, callbacks) {
  return request.get('/friendly-link/page', params, callbacks)
}

/**
 * 更新友情链接
 */
export function updateFriendlyLink(params, callbacks) {
  const { id, ...updateData } = params
  return request.put(`/friendly-link/${id}`, updateData, callbacks)
}

/**
 * 删除友情链接
 */
export function deleteFriendlyLink(params, callbacks) {
  return request.delete(`/friendly-link/${params.id}`, callbacks)
}

/**
 * 获取启用的友情链接列表（前台首页使用）
 */
export function getActiveFriendlyLinks(callbacks) {
  return request.get('/friendly-link/active', null, callbacks)
}
