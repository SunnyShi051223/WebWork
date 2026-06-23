import request from '../utils/request'

export function reportMaintenance(data) {
  return request.post('/maintenance', data)
}

export function processMaintenance(id, status, repairDesc) {
  return request.put(`/maintenance/${id}/process`, null, {
    params: { status, repairDesc }
  })
}

export function getMaintenanceList(params) {
  return request.get('/maintenance', { params })
}

export function getMaintenanceById(id) {
  return request.get(`/maintenance/${id}`)
}
