import request from "@/utils/request";

export function getContractingStatePage(params, callbacks = {}) {
  return request.get('/contracting-state/page', params, callbacks);
}

export function getEnabledContractingStates(callbacks = {}) {
  return request.get('/contracting-state/list/enabled', null, callbacks);
}

export function createContractingState(params, callbacks = {}) {
  return request.post('/contracting-state', params, callbacks);
}

export function updateContractingState(params, callbacks = {}) {
  return request.put('/contracting-state', params, callbacks);
}

export function deleteContractingState(id, callbacks = {}) {
  return request.delete(`/contracting-state/${id}`, callbacks);
}

export function updateContractingStateStatus(id, status, callbacks = {}) {
  return request.put(`/contracting-state/${id}/status?status=${status}`, null, callbacks);
}
