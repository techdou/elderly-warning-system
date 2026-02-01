import request from '@/utils/request'

// 获取网格员列表
export function getWorkerList(params) {
  return request({
    url: '/worker/list',
    method: 'get',
    params
  })
}

// 获取网格员详情
export function getWorkerDetail(id) {
  return request({
    url: `/worker/${id}`,
    method: 'get'
  })
}

// 新增网格员
export function addWorker(data) {
  return request({
    url: '/worker',
    method: 'post',
    data
  })
}

// 修改网格员
export function updateWorker(id, data) {
  return request({
    url: `/worker/${id}`,
    method: 'put',
    data
  })
}

// 删除网格员
export function deleteWorker(id) {
  return request({
    url: `/worker/${id}`,
    method: 'delete'
  })
}

// 获取网格员负责的老年人
export function getWorkerElderly(id) {
  return request({
    url: `/worker/${id}/elderly`,
    method: 'get'
  })
}
