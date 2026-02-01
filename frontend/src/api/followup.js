import request from '@/utils/request'

// 获取随访任务列表
export function getFollowupTaskList(params) {
  return request({
    url: '/followup/task/list',
    method: 'get',
    params
  })
}

// 获取随访任务详情
export function getFollowupTaskDetail(id) {
  return request({
    url: `/followup/task/${id}`,
    method: 'get'
  })
}

// 新增随访任务
export function addFollowupTask(data) {
  return request({
    url: '/followup/task',
    method: 'post',
    data
  })
}

// 修改随访任务
export function updateFollowupTask(id, data) {
  return request({
    url: `/followup/task/${id}`,
    method: 'put',
    data
  })
}

// 开始随访任务
export function startFollowupTask(id) {
  return request({
    url: `/followup/task/${id}/start`,
    method: 'post'
  })
}

// 完成随访任务
export function completeFollowupTask(id, data) {
  return request({
    url: `/followup/task/${id}/complete`,
    method: 'post',
    data
  })
}

// 取消随访任务
export function cancelFollowupTask(id, reason) {
  return request({
    url: `/followup/task/${id}/cancel`,
    method: 'post',
    data: { reason }
  })
}

// 获取随访记录列表
export function getFollowupRecordList(params) {
  return request({
    url: '/followup/record/list',
    method: 'get',
    params
  })
}

// 获取随访记录详情
export function getFollowupRecordDetail(id) {
  return request({
    url: `/followup/record/${id}`,
    method: 'get'
  })
}

// 新增随访记录
export function addFollowupRecord(data) {
  return request({
    url: '/followup/record',
    method: 'post',
    data
  })
}

// 获取上门服务列表
export function getHomeServiceList(params) {
  return request({
    url: '/followup/service/list',
    method: 'get',
    params
  })
}

// 新增上门服务记录
export function addHomeService(data) {
  return request({
    url: '/followup/service',
    method: 'post',
    data
  })
}

// 获取工作统计
export function getWorkStatistics(params) {
  return request({
    url: '/followup/statistics',
    method: 'get',
    params
  })
}

// 获取工作日志列表
export function getWorkLogList(params) {
  return request({
    url: '/followup/worklog/list',
    method: 'get',
    params
  })
}

// 获取工作日志详情
export function getWorkLogDetail(id) {
  return request({
    url: `/followup/worklog/${id}`,
    method: 'get'
  })
}

// 新增工作日志
export function addWorkLog(data) {
  return request({
    url: '/followup/worklog',
    method: 'post',
    data
  })
}

// 修改工作日志
export function updateWorkLog(id, data) {
  return request({
    url: `/followup/worklog/${id}`,
    method: 'put',
    data
  })
}

// 删除工作日志
export function deleteWorkLog(id) {
  return request({
    url: `/followup/worklog/${id}`,
    method: 'delete'
  })
}

// 获取上门服务详情
export function getHomeServiceDetail(id) {
  return request({
    url: `/followup/service/${id}`,
    method: 'get'
  })
}

// 开始上门服务
export function startHomeService(id) {
  return request({
    url: `/followup/service/${id}/start`,
    method: 'post'
  })
}

// 完成上门服务
export function completeHomeService(id, data) {
  return request({
    url: `/followup/service/${id}/complete`,
    method: 'post',
    data
  })
}

// 取消上门服务
export function cancelHomeService(id, reason) {
  return request({
    url: `/followup/service/${id}/cancel`,
    method: 'post',
    data: { reason }
  })
}
