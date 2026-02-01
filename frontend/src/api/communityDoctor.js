import request from '@/utils/request'

/**
 * 社区医生管理 API
 */

// 获取社区医生列表
export function getCommunityDoctorList(params) {
  return request({
    url: '/community-doctor/list',
    method: 'get',
    params
  })
}

// 根据社区ID获取签约医生
export function getDoctorsByCommunity(communityId) {
  return request({
    url: `/community-doctor/by-community/${communityId}`,
    method: 'get'
  })
}

// 获取所有医生列表（下拉选择用）
export function getAllDoctors() {
  return request({
    url: '/community-doctor/doctors',
    method: 'get'
  })
}

// 新增社区医生关联
export function addCommunityDoctor(data) {
  return request({
    url: '/community-doctor',
    method: 'post',
    data
  })
}

// 更新社区医生关联
export function updateCommunityDoctor(id, data) {
  return request({
    url: `/community-doctor/${id}`,
    method: 'put',
    data
  })
}

// 设置/取消主责医生
export function setPrimaryDoctor(id, isPrimary) {
  return request({
    url: `/community-doctor/${id}/primary`,
    method: 'put',
    params: { isPrimary }
  })
}

// 删除社区医生关联
export function deleteCommunityDoctor(id) {
  return request({
    url: `/community-doctor/${id}`,
    method: 'delete'
  })
}
