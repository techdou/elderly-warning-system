import request from '@/utils/request'

// 获取沟通对象列表
export function getContactList() {
  return request({
    url: '/contact/contacts',
    method: 'get'
  })
}

// 获取消息列表
export function getMessages(contactId, elderlyId) {
  return request({
    url: '/contact/messages',
    method: 'get',
    params: { contactId, elderlyId }
  })
}

// 发送消息
export function sendMessage(data) {
  return request({
    url: '/contact/send',
    method: 'post',
    data
  })
}
