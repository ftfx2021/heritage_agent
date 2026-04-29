import request from "@/utils/request";

/**
 * 全局搜索
 * @param {object} params - { keyword, type, startDate, endDate, current, size }
 * @param {object} callbacks - 回调函数
 */
export function globalSearch(params, callbacks = {}) {
  return request.get('/search', params, { showDefaultMsg: false, ...callbacks });
}

/**
 * 搜索结果各类型数量统计
 * @param {object} params - { keyword, startDate, endDate }
 * @param {object} callbacks - 回调函数
 */
export function searchCount(params, callbacks = {}) {
  return request.get('/search/count', params, { showDefaultMsg: false, ...callbacks });
}
