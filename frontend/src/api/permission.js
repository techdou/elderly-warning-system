import request from '@/utils/request'

// 获取权限列表
export function getPermissionList(params) {
  return request({
    url: '/permission/list',
    method: 'get',
    params
  })
}

// 获取权限树
export function getPermissionTree() {
  return request({
    url: '/permission/tree',
    method: 'get'
  })
}

// 获取权限详情
export function getPermissionDetail(id) {
  return request({
    url: `/permission/${id}`,
    method: 'get'
  })
}

// 新增权限
export function addPermission(data) {
  return request({
    url: '/permission',
    method: 'post',
    data
  })
}

// 修改权限
export function updatePermission(id, data) {
  return request({
    url: `/permission/${id}`,
    method: 'put',
    data
  })
}

// 删除权限
export function deletePermission(id) {
  return request({
    url: `/permission/${id}`,
    method: 'delete'
  })
}
