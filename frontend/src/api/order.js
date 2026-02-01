import request from '@/utils/request'

// 获取医嘱列表
export function getOrderList(params) {
  return request({
    url: '/order/list',
    method: 'get',
    params
  })
}

// 获取医嘱详情
export function getOrderDetail(id) {
  return request({
    url: `/order/${id}`,
    method: 'get'
  })
}

// 创建医嘱
export function createOrder(data) {
  return request({
    url: '/order',
    method: 'post',
    data
  })
}

// 修改医嘱
export function updateOrder(id, data) {
  return request({
    url: `/order/${id}`,
    method: 'put',
    data
  })
}

// 删除医嘱
export function deleteOrder(id) {
  return request({
    url: `/order/${id}`,
    method: 'delete'
  })
}

// 更新医嘱执行状态
export function updateOrderStatus(id, status) {
  return request({
    url: `/order/${id}/status`,
    method: 'put',
    data: { status }
  })
}

// 获取患者的医嘱列表
export function getPatientOrders(patientId) {
  return request({
    url: `/order/patient/${patientId}`,
    method: 'get'
  })
}
