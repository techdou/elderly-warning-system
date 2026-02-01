import request from '@/utils/request'

// 获取预警事件列表
export function getAlertList(params) {
  return request({
    url: '/alert/list',
    method: 'get',
    params
  })
}

// 获取预警事件详情
export function getAlertDetail(id) {
  return request({
    url: `/alert/${id}`,
    method: 'get'
  })
}

// 处置预警事件
export function handleAlert(id, data) {
  return request({
    url: `/alert/${id}/handle`,
    method: 'post',
    data
  })
}

// 确认预警事件
export function confirmAlert(id) {
  return request({
    url: `/alert/${id}/confirm`,
    method: 'put'
  })
}

// 关闭预警事件
export function closeAlert(id, data) {
  return request({
    url: `/alert/${id}/close`,
    method: 'put',
    data
  })
}

// 获取预警规则列表
export function getAlertRuleList(params) {
  return request({
    url: '/alert/rule/list',
    method: 'get',
    params
  })
}

// 获取预警规则详情
export function getAlertRuleDetail(id) {
  return request({
    url: `/alert/rule/${id}`,
    method: 'get'
  })
}

// 新增预警规则
export function addAlertRule(data) {
  return request({
    url: '/alert/rule',
    method: 'post',
    data
  })
}

// 修改预警规则
export function updateAlertRule(id, data) {
  return request({
    url: `/alert/rule/${id}`,
    method: 'put',
    data
  })
}

// 删除预警规则
export function deleteAlertRule(id) {
  return request({
    url: `/alert/rule/${id}`,
    method: 'delete'
  })
}

// 获取预警统计
export function getAlertStatistics(params) {
  return request({
    url: '/alert/statistics',
    method: 'get',
    params
  })
}

// 获取处置记录
export function getAlertHandleList(alertId) {
  return request({
    url: `/alert/${alertId}/handles`,
    method: 'get'
  })
}
