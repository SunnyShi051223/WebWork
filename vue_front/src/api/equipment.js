import request from '../utils/request'

export function getEquipmentList(params) {
  return request.get('/equipments', { params })
}

export function getEquipmentById(id) {
  return request.get(`/equipments/${id}`)
}

export function getEquipmentInstances(baseNo) {
  return request.get(`/equipment-types/${baseNo}/instances`)
}

export function createEquipment(data) {
  return request.post('/equipments', data)
}

export function batchCreateEquipment(data) {
  return request.post('/equipments/batch', data)
}

export function updateEquipment(id, data) {
  return request.put(`/equipments/${id}`, data)
}

export function updateEquipmentStatus(id, status) {
  return request.put(`/equipments/${id}/status`, null, { params: { status } })
}

export function deleteEquipment(id) {
  return request.delete(`/equipments/${id}`)
}

export function getRoomStatistics(params) {
  return request.get('/equipments/statistics/rooms', { params })
}

export function getUsageStatistics(params) {
  return request.get('/equipments/statistics/usage', { params })
}

export function getRoomUsageStatistics(params) {
  return request.get('/equipments/statistics/room-usage', { params })
}
