import request from '@/utils/request'

// 获取支付订单列表（分页）
export function getPaymentList(params) {
  return request({ url: '/payment/list', method: 'get', params })
}

// 获取患者支付订单
export function getPatientPayments(elderlyId) {
  return request({ url: `/payment/patient/${elderlyId}`, method: 'get' })
}

// 获取订单详情
export function getPaymentDetail(id) {
  return request({ url: `/payment/${id}`, method: 'get' })
}

// 创建支付订单
export function createPaymentOrder(data) {
  return request({ url: '/payment/order', method: 'post', data })
}

// 支付订单
export function payOrder(id, paymentMethod, transNo) {
  return request({ url: `/payment/${id}/pay`, method: 'post', data: { paymentMethod, transNo } })
}

// 申请退款
export function refundOrder(id, refundAmount, reason) {
  return request({ url: `/payment/${id}/refund`, method: 'post', data: { refundAmount, reason } })
}

// 取消订单
export function cancelPaymentOrder(id, reason) {
  return request({ url: `/payment/${id}/cancel`, method: 'post', data: { reason } })
}

// 查询订单流水
export function getPaymentRecords(id) {
  return request({ url: `/payment/${id}/records`, method: 'get' })
}

// 统计
export function getPaymentStats() {
  return request({ url: '/payment/stats', method: 'get' })
}
