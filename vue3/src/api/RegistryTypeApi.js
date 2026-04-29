import request from "@/utils/request";

export function getAllRegistryTypes(callbacks = {}) {
  return request.get('/registry-type/list', null, callbacks);
}

export function getEnabledRegistryTypes(callbacks = {}) {
  return request.get('/registry-type/list/enabled', null, callbacks);
}

export function createRegistryType(params, callbacks = {}) {
  return request.post('/registry-type', params, callbacks);
}

export function updateRegistryType(params, callbacks = {}) {
  return request.put('/registry-type', params, callbacks);
}

export function deleteRegistryType(id, callbacks = {}) {
  return request.delete(`/registry-type/${id}`, callbacks);
}

export function updateRegistryTypeStatus(id, status, callbacks = {}) {
  return request.put(`/registry-type/${id}/status?status=${status}`, null, callbacks);
}
