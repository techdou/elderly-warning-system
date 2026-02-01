import request from '@/utils/request'

// 获取健康记录列表
export function getHealthRecordList(params) {
  return request({
    url: '/health/record/list',
    method: 'get',
    params
  })
}

// 获取健康记录详情
export function getHealthRecordDetail(id) {
  return request({
    url: `/health/record/${id}`,
    method: 'get'
  })
}

// 新增健康记录
export function addHealthRecord(data) {
  return request({
    url: '/health/record',
    method: 'post',
    data
  })
}

// 获取健康趋势数据
export function getHealthTrend(elderlyId, params) {
  return request({
    url: `/health/trend/${elderlyId}`,
    method: 'get',
    params
  })
}

// 获取用药记录列表
export function getMedicationList(params) {
  return request({
    url: '/health/medication/list',
    method: 'get',
    params
  })
}

// 新增用药记录
export function addMedication(data) {
  return request({
    url: '/health/medication',
    method: 'post',
    data
  })
}

// 修改用药记录
export function updateMedication(id, data) {
  return request({
    url: `/health/medication/${id}`,
    method: 'put',
    data
  })
}

// 删除用药记录
export function deleteMedication(id) {
  return request({
    url: `/health/medication/${id}`,
    method: 'delete'
  })
}

// 获取症状记录列表
export function getSymptomList(params) {
  return request({
    url: '/health/symptom/list',
    method: 'get',
    params
  })
}

// 新增症状记录
export function addSymptom(data) {
  return request({
    url: '/health/symptom',
    method: 'post',
    data
  })
}

// 获取最新健康数据
export function getLatestHealth(elderlyId) {
  return request({
    url: `/health/latest/${elderlyId}`,
    method: 'get'
  })
}
