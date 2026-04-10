import request from './config'

// 根据字典类型查询字典数据列表
export function getDictData(dictType) {
  return request({
    url: `/dict/data/${dictType}`,
    method: 'get'
  })
}

// 查询所有字典类型
export function getDictTypes() {
  return request({
    url: '/dict/types',
    method: 'get'
  })
}
