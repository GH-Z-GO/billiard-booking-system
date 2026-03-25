import request from '../utils/request'

export function getStatsOverview() {
  return request({
    url: '/stats/overview',
    method: 'get'
  })
}
