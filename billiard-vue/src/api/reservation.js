import request from '../utils/request'

export function getReservationList(params) {
  return request({
    url: '/reservations',
    method: 'get',
    params
  })
}

export function getReservationAll(params) {
  return request({
    url: '/reservations/all',
    method: 'get',
    params
  })
}

export function getReservationById(id) {
  return request({
    url: `/reservations/${id}`,
    method: 'get'
  })
}

export function addReservation(data) {
  return request({
    url: '/reservations',
    method: 'post',
    data
  })
}

export function updateReservation(data) {
  return request({
    url: '/reservations',
    method: 'put',
    data
  })
}

export function deleteReservation(id) {
  return request({
    url: `/reservations/${id}`,
    method: 'delete'
  })
}
