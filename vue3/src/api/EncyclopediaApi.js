import request from "@/utils/request";

export function getEncyclopediaPage(params, callbacks = {}) {
  return request.get('/encyclopedia/page', params, callbacks);
}

export function getEncyclopediaByType(params, callbacks = {}) {
  return request.get('/encyclopedia/front/list', params, callbacks);
}

export function getEncyclopediaById(id, callbacks = {}) {
  return request.get(`/encyclopedia/${id}`, null, callbacks);
}

export function createEncyclopedia(params, callbacks = {}) {
  return request.post('/encyclopedia', params, callbacks);
}

export function updateEncyclopedia(params, callbacks = {}) {
  return request.put('/encyclopedia', params, callbacks);
}

export function deleteEncyclopedia(id, callbacks = {}) {
  return request.delete(`/encyclopedia/${id}`, callbacks);
}

export function updateEncyclopediaStatus(id, status, callbacks = {}) {
  return request.put(`/encyclopedia/${id}/status?status=${status}`, null, callbacks);
}
