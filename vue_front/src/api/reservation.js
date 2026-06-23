import request from '../utils/request'

export function createReservation(data) {
  return request.post('/reservations', data)
}

export function cancelReservation(id) {
  return request.put(`/reservations/${id}/cancel`)
}

export function approveReservation(id, status) {
  return request.put(`/reservations/${id}/approve`, null, { params: { status } })
}

export function checkinReservation(id) {
  return request.put(`/reservations/${id}/checkin`)
}

export function getMyReservations() {
  return request.get('/reservations/my')
}

export function getReservationList(params) {
  return request.get('/reservations', { params })
}

export function getReservationById(id) {
  return request.get(`/reservations/${id}`)
}
