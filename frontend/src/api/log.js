import request from '@/utils/request'

// 获取操作日志列表
export function getLogList(params) {
  return request({
    url: '/log/list',
    method: 'get',
    params
  })
}

// 获取操作日志详情
export function getLogDetail(id) {
  return request({
    url: `/log/${id}`,
    method: 'get'
  })
}

// 获取登录日志列表
export function getLoginLogList(params) {
  return request({
    url: '/log/login/list',
    method: 'get',
    params
  })
}

// 导出日志
export function exportLog(params) {
  return request({
    url: '/log/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}
