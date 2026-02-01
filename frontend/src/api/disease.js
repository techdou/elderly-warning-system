import request from '@/utils/request'

// 获取疾病分类树
export function getDiseaseTree() {
  return request({
    url: '/disease/tree',
    method: 'get'
  })
}

// 获取疾病分类列表
export function getDiseaseList(params) {
  return request({
    url: '/disease/list',
    method: 'get',
    params
  })
}

// 获取疾病详情
export function getDiseaseDetail(id) {
  return request({
    url: `/disease/${id}`,
    method: 'get'
  })
}

// 新增疾病分类
export function addDisease(data) {
  return request({
    url: '/disease',
    method: 'post',
    data
  })
}

// 修改疾病分类
export function updateDisease(id, data) {
  return request({
    url: `/disease/${id}`,
    method: 'put',
    data
  })
}

// 删除疾病分类
export function deleteDisease(id) {
  return request({
    url: `/disease/${id}`,
    method: 'delete'
  })
}

// 获取疾病关联的预警规则
export function getDiseaseAlertRules(diseaseId) {
  return request({
    url: `/disease/${diseaseId}/alert-rules`,
    method: 'get'
  })
}
