import request from '@/utils/request'

// 获取完整三级树（社区→小区→楼栋）
export function getGridTree() {
  return request({ url: '/grid-management/tree', method: 'get' })
}

// 获取指定父节点的子节点
export function getGridChildren(parentId) {
  return request({ url: '/grid-management/children', method: 'get', params: { parentId } })
}

// 为网格员分配小网格
export function assignWorkerGridScopes(workerId, smallGridIds) {
  return request({ url: `/grid-management/worker/${workerId}/scopes`, method: 'put', data: { smallGridIds } })
}

// 查询网格员负责的小网格列表
export function getWorkerGridScopes(workerId) {
  return request({ url: `/grid-management/worker/${workerId}/scopes`, method: 'get' })
}

// 小网格随访负载统计
export function getGridLoadStats(communityId) {
  return request({ url: '/grid-management/load-stats', method: 'get', params: { communityId } })
}
