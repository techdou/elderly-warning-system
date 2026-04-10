import request from '@/utils/request'

// 绑定患者（通过身份证号，患者可无账号）
export function bindGuardian(data) {
  return request({ url: '/guardian/bind', method: 'post', data })
}

// 更新授权范围
export function updateGuardianAuth(bindingId, data) {
  return request({ url: `/guardian/binding/${bindingId}/auth`, method: 'put', data })
}

// 解绑
export function unbindGuardian(bindingId) {
  return request({ url: `/guardian/binding/${bindingId}`, method: 'delete' })
}

// 当前监护人绑定的患者列表
export function getMyPatients() {
  return request({ url: '/guardian/my/patients', method: 'get' })
}

// 某患者的监护人列表
export function getElderlyGuardians(elderlyId) {
  return request({ url: `/guardian/elderly/${elderlyId}/guardians`, method: 'get' })
}

// 检查当前监护人权限
export function checkGuardianPermission(elderlyId) {
  return request({ url: '/guardian/check-permission', method: 'get', params: { elderlyId } })
}
