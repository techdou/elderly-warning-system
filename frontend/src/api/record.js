import request from '@/utils/request'

// 获取诊疗记录列表
export function getMedicalRecordList(params) {
  return request({
    url: '/medical-record/list',
    method: 'get',
    params
  })
}

// 获取诊疗记录详情
export function getMedicalRecordDetail(id) {
  return request({
    url: `/medical-record/${id}`,
    method: 'get'
  })
}

// 创建诊疗记录
export function createMedicalRecord(data) {
  return request({
    url: '/medical-record',
    method: 'post',
    data
  })
}

// 修改诊疗记录
export function updateMedicalRecord(id, data) {
  return request({
    url: `/medical-record/${id}`,
    method: 'put',
    data
  })
}

// 删除诊疗记录
export function deleteMedicalRecord(id) {
  return request({
    url: `/medical-record/${id}`,
    method: 'delete'
  })
}

// 获取患者的诊疗记录
export function getPatientRecords(patientId) {
  return request({
    url: `/medical-record/patient/${patientId}`,
    method: 'get'
  })
}
