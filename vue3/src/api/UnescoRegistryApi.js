import request from "@/utils/request";

export function getUnescoRegistryPage(params, callbacks = {}) {
  return request.get('/unesco-registry/page', params, callbacks);
}

export function getUnescoRegistryFrontPage(params, callbacks = {}) {
  return request.get('/unesco-registry/front/page', params, callbacks);
}

export function getUnescoRegistryStatistics(callbacks = {}) {
  return request.get('/unesco-registry/statistics', null, callbacks);
}

export function getInscriptionYears(callbacks = {}) {
  return request.get('/unesco-registry/years', null, callbacks);
}

export function getChinaRegistry(callbacks = {}) {
  return request.get('/unesco-registry/china', null, callbacks);
}

export function getUnescoRegistryDetail(id, callbacks = {}) {
  return request.get(`/unesco-registry/${id}`, null, callbacks);
}

export function getSameYearItems(id, inscriptionYear, callbacks = {}) {
  return request.get(`/unesco-registry/${id}/same-year`, { inscriptionYear }, callbacks);
}

export function createUnescoRegistry(params, callbacks = {}) {
  return request.post('/unesco-registry', params, callbacks);
}

export function updateUnescoRegistry(params, callbacks = {}) {
  return request.put('/unesco-registry', params, callbacks);
}

export function deleteUnescoRegistry(id, callbacks = {}) {
  return request.delete(`/unesco-registry/${id}`, callbacks);
}

export function updateUnescoRegistryStatus(id, status, callbacks = {}) {
  return request.put(`/unesco-registry/${id}/status?status=${status}`, null, callbacks);
}
