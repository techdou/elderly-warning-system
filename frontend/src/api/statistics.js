import request from '@/utils/request'

// 获取医生首页统计数据
export function getDoctorDashboardStats() {
  return request({
    url: '/statistics/doctor/dashboard',
    method: 'get'
  })
}

// 获取管理员首页统计数据
export function getAdminDashboardStats() {
  return request({
    url: '/statistics/admin/dashboard',
    method: 'get'
  })
}

// 获取家属首页统计数据
export function getFamilyDashboardStats() {
  return request({
    url: '/statistics/family/dashboard',
    method: 'get'
  })
}

// 获取随访员首页统计数据
export function getFollowupDashboardStats() {
  return request({
    url: '/statistics/followup/dashboard',
    method: 'get'
  })
}

// 获取系统统计概览
export function getSystemOverview() {
  return request({
    url: '/statistics/overview',
    method: 'get'
  })
}

// 获取预警统计
export function getAlertStatisticsData(params) {
  return request({
    url: '/statistics/alert',
    method: 'get',
    params
  })
}

// 获取随访统计
export function getFollowupStatisticsData(params) {
  return request({
    url: '/statistics/followup',
    method: 'get',
    params
  })
}
