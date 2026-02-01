import request from '@/utils/request'

// 获取系统配置
export function getSystemConfig(category) {
  return request({
    url: '/config',
    method: 'get',
    params: { category }
  })
}

// 更新系统配置
export function updateSystemConfig(category, data) {
  return request({
    url: `/config/${category}`,
    method: 'put',
    data
  })
}

// 获取基础配置
export function getBasicConfig() {
  return request({
    url: '/config/basic',
    method: 'get'
  })
}

// 保存基础配置
export function saveBasicConfig(data) {
  return request({
    url: '/config/basic',
    method: 'put',
    data
  })
}

// 获取预警配置
export function getAlertConfig() {
  return request({
    url: '/config/alert',
    method: 'get'
  })
}

// 保存预警配置
export function saveAlertConfig(data) {
  return request({
    url: '/config/alert',
    method: 'put',
    data
  })
}

// 获取安全配置
export function getSecurityConfig() {
  return request({
    url: '/config/security',
    method: 'get'
  })
}

// 保存安全配置
export function saveSecurityConfig(data) {
  return request({
    url: '/config/security',
    method: 'put',
    data
  })
}

// 获取备份配置
export function getBackupConfig() {
  return request({
    url: '/config/backup',
    method: 'get'
  })
}

// 保存备份配置
export function saveBackupConfig(data) {
  return request({
    url: '/config/backup',
    method: 'put',
    data
  })
}

// 获取备份历史
export function getBackupHistory(params) {
  return request({
    url: '/backup/history',
    method: 'get',
    params
  })
}

// 执行手动备份
export function executeBackup() {
  return request({
    url: '/backup/execute',
    method: 'post'
  })
}

// 下载备份文件
export function downloadBackup(id) {
  return request({
    url: `/backup/${id}/download`,
    method: 'get',
    responseType: 'blob'
  })
}

// 恢复备份
export function restoreBackup(id) {
  return request({
    url: `/backup/${id}/restore`,
    method: 'post'
  })
}
