import request from '@/utils/request'

// ====== 药品信息 ======

// 获取药品列表（分页）
export function getDrugList(params) {
  return request({ url: '/drug/list', method: 'get', params })
}

// 获取所有在售药品（用于处方选品）
export function getAvailableDrugs() {
  return request({ url: '/drug/available', method: 'get' })
}

// 获取药品详情
export function getDrugDetail(id) {
  return request({ url: `/drug/${id}`, method: 'get' })
}

// 新增药品
export function createDrug(data) {
  return request({ url: '/drug', method: 'post', data })
}

// 修改药品
export function updateDrug(id, data) {
  return request({ url: `/drug/${id}`, method: 'put', data })
}

// 删除药品
export function deleteDrug(id) {
  return request({ url: `/drug/${id}`, method: 'delete' })
}

// 修改上下架状态
export function updateDrugStatus(id, status) {
  return request({ url: `/drug/${id}/status`, method: 'put', data: { status } })
}

// 库存调整
export function adjustDrugStock(id, delta, reason) {
  return request({ url: `/drug/${id}/stock`, method: 'put', data: { delta, reason } })
}

// ====== 处方管理 ======

// 获取处方列表（分页）
export function getPrescriptionList(params) {
  return request({ url: '/prescription/list', method: 'get', params })
}

// 获取患者处方列表
export function getPatientPrescriptions(elderlyId) {
  return request({ url: `/prescription/patient/${elderlyId}`, method: 'get' })
}

// 获取处方详情（含明细）
export function getPrescriptionDetail(id) {
  return request({ url: `/prescription/${id}`, method: 'get' })
}

// 开具处方
export function createPrescription(data) {
  return request({ url: '/prescription', method: 'post', data })
}

// 确认取药
export function confirmPickup(id) {
  return request({ url: `/prescription/${id}/pickup`, method: 'put', data: {} })
}

// 作废处方
export function cancelPrescription(id, reason) {
  return request({ url: `/prescription/${id}/cancel`, method: 'put', data: { reason } })
}
