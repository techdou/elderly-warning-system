import request from '@/utils/request'

export function uploadFile(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/file/upload',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

// 获取老年人列表
export function getElderlyList(params) {
  return request({
    url: '/elderly/list',
    method: 'get',
    params
  })
}

// 获取老年人详情
export function getElderlyDetail(id) {
  return request({
    url: `/elderly/${id}`,
    method: 'get'
  })
}

// 新增老年人档案
export function addElderly(data) {
  return request({
    url: '/elderly',
    method: 'post',
    data
  })
}

// 修改老年人档案
export function updateElderly(id, data) {
  return request({
    url: `/elderly/${id}`,
    method: 'put',
    data
  })
}

// 删除老年人档案
export function deleteElderly(id) {
  return request({
    url: `/elderly/${id}`,
    method: 'delete'
  })
}

// 绑定家属
export function bindFamily(elderlyId, familyUserId, relationship, authScope = {}) {
  return request({
    url: `/elderly/${elderlyId}/bindFamily`,
    method: 'post',
    data: {
      familyUserId,
      relationship,
      canFillReport: authScope.canFillReport ?? 1,
      canReceiveAlert: authScope.canReceiveAlert ?? 1,
      canViewMedicalOrder: authScope.canViewMedicalOrder ?? 1
    }
  })
}

// 解绑家属
export function unbindFamily(elderlyId, familyUserId) {
  return request({
    url: `/elderly/${elderlyId}/unbindFamily`,
    method: 'delete',
    data: { familyUserId }
  })
}

// 获取老年人的慢性病列表
export function getElderlyDiseases(elderlyId) {
  return request({
    url: `/elderly/${elderlyId}/diseases`,
    method: 'get'
  })
}

// 添加慢性病
export function addElderlyDisease(elderlyId, data) {
  return request({
    url: `/elderly/${elderlyId}/diseases`,
    method: 'post',
    data
  })
}

// 获取家属绑定的老年人列表
export function getFamilyElderlyList() {
  return request({
    url: '/elderly/family/bindList',
    method: 'get'
  })
}

// 获取网格员管辖的老年人列表
export function getGridElderlyList(params) {
  return request({
    url: '/elderly/grid/list',
    method: 'get',
    params
  })
}

// 根据身份证号查询老年人
export function getElderlyByIdCard(idCard) {
  return request({
    url: '/elderly/findByIdCard',
    method: 'get',
    params: { idCard }
  })
}

// 绑定老年人（通过身份证号查找并绑定）
export function bindElderlyByIdCard(data) {
  return request({
    url: '/elderly/bindByIdCard',
    method: 'post',
    data
  })
}

// 更新监护人授权范围
export function updateFamilyAuthScope(elderlyId, familyUserId, data) {
  return request({
    url: `/elderly/${elderlyId}/family/${familyUserId}/auth`,
    method: 'put',
    data
  })
}
