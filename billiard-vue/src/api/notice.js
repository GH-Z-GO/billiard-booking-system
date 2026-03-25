import request from '../utils/request'

export function getNoticeList(params) {
  return request({
    url: '/notices',
    method: 'get',
    params
  })
}

export function getNoticeLatest() {
  return request({
    url: '/notices/latest',
    method: 'get'
  })
}

export function getNoticeById(id) {
  return request({
    url: `/notices/${id}`,
    method: 'get'
  })
}

export function addNotice(data) {
  return request({
    url: '/notices',
    method: 'post',
    data
  })
}

export function updateNotice(data) {
  return request({
    url: '/notices',
    method: 'put',
    data
  })
}

export function deleteNotice(id) {
  return request({
    url: `/notices/${id}`,
    method: 'delete'
  })
}
