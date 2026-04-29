/**
 * 用户反馈相关API接口
 * @author system
 */

import request from '@/utils/request'

/**
 * 提交反馈（前台）
 */
export function submitFeedback(params, callbacks) {
  return request.post('/feedback/submit', params, callbacks)
}

/**
 * 分页查询反馈列表（后台）
 */
export function getFeedbackPage(params, callbacks) {
  return request.get('/feedback/page', params, callbacks)
}

/**
 * 回复反馈（后台）
 */
export function replyFeedback(params, callbacks) {
  const { id, ...data } = params
  return request.put(`/feedback/${id}/reply`, data, callbacks)
}

/**
 * 删除反馈
 */
export function deleteFeedback(params, callbacks) {
  return request.delete(`/feedback/${params.id}`, callbacks)
}
