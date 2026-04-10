import request from '@/utils/request'

export function getWorkerScopes(workerId) {
  return request({
    url: `/grid-scope/worker/${workerId}`,
    method: 'get'
  })
}

export function replaceWorkerScopes(workerId, data) {
  return request({
    url: `/grid-scope/worker/${workerId}`,
    method: 'put',
    data
  })
}

export function getSmallGridWorkload(params) {
  return request({
    url: '/grid-scope/workload/small-grid',
    method: 'get',
    params
  })
}
