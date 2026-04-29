import request from "@/utils/request";

export function getAcademicPage(params, callbacks = {}) {
  return request.get('/academic/page', params, callbacks);
}

export function getAcademicByCategoryPage(params, callbacks = {}) {
  return request.get('/academic/front/page', params, callbacks);
}

export function getAcademicById(id, callbacks = {}) {
  return request.get(`/academic/${id}`, null, callbacks);
}

export function createAcademic(params, callbacks = {}) {
  return request.post('/academic', params, callbacks);
}

export function updateAcademic(params, callbacks = {}) {
  return request.put('/academic', params, callbacks);
}

export function deleteAcademic(id, callbacks = {}) {
  return request.delete(`/academic/${id}`, callbacks);
}

export function updateAcademicStatus(id, status, callbacks = {}) {
  return request.put(`/academic/${id}/status?status=${status}`, null, callbacks);
}
