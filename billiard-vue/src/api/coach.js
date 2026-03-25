import request from '../utils/request'

export function getCoachList(params) {
  return request({
    url: '/coaches',
    method: 'get',
    params
  })
}

export function getCoachAll(params) {
  return request({
    url: '/coaches/all',
    method: 'get',
    params
  })
}

export function getCoachById(id) {
  return request({
    url: `/coaches/${id}`,
    method: 'get'
  })
}

export function addCoach(data) {
  return request({
    url: '/coaches',
    method: 'post',
    data
  })
}

export function updateCoach(data) {
  return request({
    url: '/coaches',
    method: 'put',
    data
  })
}

export function deleteCoach(id) {
  return request({
    url: `/coaches/${id}`,
    method: 'delete'
  })
}
