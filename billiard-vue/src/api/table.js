import request from '../utils/request'

export function getTableList(params) {
  return request({
    url: '/tables',
    method: 'get',
    params
  })
}

export function getTableAll(params) {
  return request({
    url: '/tables/all',
    method: 'get',
    params
  })
}

export function getTableById(id) {
  return request({
    url: `/tables/${id}`,
    method: 'get'
  })
}

export function addTable(data) {
  return request({
    url: '/tables',
    method: 'post',
    data
  })
}

export function updateTable(data) {
  return request({
    url: '/tables',
    method: 'put',
    data
  })
}

export function deleteTable(id) {
  return request({
    url: `/tables/${id}`,
    method: 'delete'
  })
}
