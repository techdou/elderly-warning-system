import request from '@/utils/request'

// 创建上报
export function createReport(data) {
  return request({
    url: '/grid-report',
    method: 'post',
    data
  })
}

// 获取我发起的上报列表
export function getMyReports(params) {
  return request({
    url: '/grid-report/my-created',
    method: 'get',
    params
  })
}

// 获取待处理的上报列表
export function getPendingReports(params) {
  return request({
    url: '/grid-report/pending',
    method: 'get',
    params
  })
}

// 获取上报详情
export function getReportDetail(id) {
  return request({
    url: `/grid-report/${id}`,
    method: 'get'
  })
}

// 处理上报
export function handleReport(id, data) {
  return request({
    url: `/grid-report/${id}/handle`,
    method: 'put',
    data
  })
}
