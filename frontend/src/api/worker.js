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

// 获取可分配的老人列表
export function getAssignableElderly(id) {
  return request({
    url: `/worker/${id}/assignable-elderly`,
    method: 'get'
  })
}

// 分配老人给网格员
export function assignElderly(id, elderlyIds) {
  return request({
    url: `/worker/${id}/assign-elderly`,
    method: 'post',
    data: { elderlyIds }
  })
}

// 获取下级网格员列表（社区管理员用）
export function getSubWorkers(params) {
  return request({
    url: '/worker/sub-workers',
    method: 'get',
    params
  })
}
