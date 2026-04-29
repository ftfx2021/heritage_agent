import request from "@/utils/request";

export function getNewsPage(params, callbacks = {}) {
  return request.get('/news/page', params, callbacks);
}

export function getFeaturedNews(limit = 6, callbacks = {}) {
  return request.get('/news/front/featured', { limit }, callbacks);
}

export function getNewsByCategoryPage(params, callbacks = {}) {
  return request.get('/news/front/page', params, callbacks);
}

export function getLatestByCategory(params, callbacks = {}) {
  return request.get('/news/front/latest', params, callbacks);
}

export function getNewsById(id, callbacks = {}) {
  return request.get(`/news/${id}`, null, callbacks);
}

export function createNews(params, callbacks = {}) {
  return request.post('/news', params, callbacks);
}

export function updateNews(params, callbacks = {}) {
  return request.put('/news', params, callbacks);
}

export function deleteNews(id, callbacks = {}) {
  return request.delete(`/news/${id}`, callbacks);
}

export function updateNewsStatus(id, status, callbacks = {}) {
  return request.put(`/news/${id}/status?status=${status}`, null, callbacks);
}

export function updateNewsFeatured(id, isFeatured, callbacks = {}) {
  return request.put(`/news/${id}/featured?isFeatured=${isFeatured}`, null, callbacks);
}
