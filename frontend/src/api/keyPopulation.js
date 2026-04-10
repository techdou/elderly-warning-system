import request from '@/utils/request'

export function getElderlyTags(elderlyId) {
  return request({
    url: `/key-population/elderly/${elderlyId}/tags`,
    method: 'get'
  })
}

export function replaceElderlyTags(elderlyId, data) {
  return request({
    url: `/key-population/elderly/${elderlyId}/tags`,
    method: 'put',
    data
  })
}

export function getTagPolicies() {
  return request({
    url: '/key-population/tag-policy/list',
    method: 'get'
  })
}

export function saveTagPolicy(data) {
  return request({
    url: '/key-population/tag-policy',
    method: 'post',
    data
  })
}

export function getMentalAssessmentList(params) {
  return request({
    url: '/key-population/mental/assessment/list',
    method: 'get',
    params
  })
}

export function addMentalAssessment(data) {
  return request({
    url: '/key-population/mental/assessment',
    method: 'post',
    data
  })
}

export function getMentalIncidentList(params) {
  return request({
    url: '/key-population/mental/incident/list',
    method: 'get',
    params
  })
}

export function reportMentalIncident(data) {
  return request({
    url: '/key-population/mental/incident',
    method: 'post',
    data
  })
}

export function getCombinedRisk(elderlyId) {
  return request({
    url: `/key-population/elderly/${elderlyId}/combined-risk`,
    method: 'get'
  })
}

export function generateDenseTask(elderlyId) {
  return request({
    url: `/key-population/elderly/${elderlyId}/generate-task`,
    method: 'post'
  })
}

// 获取重点人群老年人列表
export function getKeyPersonElderlyList(params) {
  return request({
    url: '/key-population/elderly/list',
    method: 'get',
    params
  })
}

// 更新事件处置状态
export function updateIncidentStatus(id, status, handleRemark) {
  return request({
    url: `/key-population/mental/incident/${id}/status`,
    method: 'put',
    params: { status, handleRemark }
  })
}

// 删除/停用标签政策
export function deleteTagPolicy(id) {
  return request({
    url: `/key-population/tag-policy/${id}`,
    method: 'delete'
  })
}
