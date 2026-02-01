import request from '@/utils/request'

// 获取问诊列表
export function getConsultationList(params) {
  return request({
    url: '/consultation/list',
    method: 'get',
    params
  })
}

// 获取问诊详情
export function getConsultationDetail(id) {
  return request({
    url: `/consultation/${id}`,
    method: 'get'
  })
}

// 创建问诊
export function createConsultation(data) {
  return request({
    url: '/consultation',
    method: 'post',
    data
  })
}

// 回复问诊
export function replyConsultation(id, data) {
  return request({
    url: `/consultation/${id}/reply`,
    method: 'post',
    data
  })
}

// 完成问诊
export function completeConsultation(id, data) {
  return request({
    url: `/consultation/${id}/complete`,
    method: 'put',
    data
  })
}

// 获取问诊消息列表
export function getConsultationMessages(id) {
  return request({
    url: `/consultation/${id}/messages`,
    method: 'get'
  })
}
