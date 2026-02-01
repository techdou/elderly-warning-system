import request from '@/utils/request'

// 获取所有社区/网格列表（简化后的扁平列表）
export function getAllCommunities() {
  return request({
    url: '/community/tree',
    method: 'get'
  })
}

// 获取社区树形结构（兼容旧代码，现返回扁平列表）
export function getCommunityTree() {
  return getAllCommunities()
}

// 获取社区列表
export function getCommunityList(params) {
  return request({
    url: '/community/list',
    method: 'get',
    params
  })
}

// 获取社区详情
export function getCommunityDetail(id) {
  return request({
    url: `/community/${id}`,
    method: 'get'
  })
}

// 新增社区
export function addCommunity(data) {
  return request({
    url: '/community',
    method: 'post',
    data
  })
}

// 修改社区
export function updateCommunity(id, data) {
  return request({
    url: `/community/${id}`,
    method: 'put',
    data
  })
}

// 删除社区
export function deleteCommunity(id) {
  return request({
    url: `/community/${id}`,
    method: 'delete'
  })
}

// 获取网格员列表
export function getGridWorkerList(params) {
  return request({
    url: '/community/worker/list',
    method: 'get',
    params
  })
}

// 获取网格员详情
export function getGridWorkerDetail(id) {
  return request({
    url: `/community/worker/${id}`,
    method: 'get'
  })
}

// 新增网格员
export function addGridWorker(data) {
  return request({
    url: '/community/worker',
    method: 'post',
    data
  })
}

// 修改网格员
export function updateGridWorker(id, data) {
  return request({
    url: `/community/worker/${id}`,
    method: 'put',
    data
  })
}

// 删除网格员
export function deleteGridWorker(id) {
  return request({
    url: `/community/worker/${id}`,
    method: 'delete'
  })
}

// 分配网格员到社区
export function assignWorker(workerId, communityId) {
  return request({
    url: `/community/worker/${workerId}/assign`,
    method: 'post',
    data: { communityId }
  })
}
