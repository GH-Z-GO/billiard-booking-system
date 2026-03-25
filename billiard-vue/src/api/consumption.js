import request from '../utils/request'

export function getConsumptionList(params) {
  return request({
    url: '/consumptions',
    method: 'get',
    params
  })
}

export function getConsumptionById(id) {
  return request({
    url: `/consumptions/${id}`,
    method: 'get'
  })
}

export function addConsumption(data) {
  return request({
    url: '/consumptions',
    method: 'post',
    data
  })
}

export function deleteConsumption(id) {
  return request({
    url: `/consumptions/${id}`,
    method: 'delete'
  })
}
