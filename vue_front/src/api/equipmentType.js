import request from '../utils/request'

export function getEquipmentTypes(roomId) {
  return request.get('/equipment-types', { params: { roomId } })
}

export function getEquipmentTypeById(id) {
  return request.get(`/equipment-types/${id}`)
}

export function getEquipmentInstances(typeId) {
  return request.get(`/equipment-types/${typeId}/instances`)
}

export function createEquipmentType(data) {
  return request.post('/equipment-types', data)
}

export function updateEquipmentType(id, data) {
  return request.put(`/equipment-types/${id}`, data)
}

export function deleteEquipmentType(id) {
  return request.delete(`/equipment-types/${id}`)
}

export function addInstancesForType(typeId, count) {
  return request.post(`/equipment-types/${typeId}/instances`, null, { params: { count } })
}
