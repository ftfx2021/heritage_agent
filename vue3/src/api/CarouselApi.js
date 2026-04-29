/**
 * 轮播图相关API接口
 * @author system
 */

import request from '@/utils/request'

/**
 * 创建轮播图
 */
export function createCarousel(params, callbacks) {
  return request.post('/carousel/create', params, callbacks)
}

/**
 * 获取轮播图详情
 */
export function getCarouselDetail(params, callbacks) {
  return request.get(`/carousel/${params.id}`, null, callbacks)
}

/**
 * 分页查询轮播图列表
 */
export function getCarouselPage(params, callbacks) {
  return request.get('/carousel/page', params, callbacks)
}

/**
 * 更新轮播图
 */
export function updateCarousel(params, callbacks) {
  const { id, ...updateData } = params
  return request.put(`/carousel/${id}`, updateData, callbacks)
}

/**
 * 删除轮播图
 */
export function deleteCarousel(params, callbacks) {
  return request.delete(`/carousel/${params.id}`, callbacks)
}

/**
 * 获取启用的轮播图列表（前台首页使用）
 */
export function getActiveCarousels(callbacks) {
  return request.get('/carousel/active', null, callbacks)
}
