import request from '@/utils/request'

/**
 * AI 风险评估
 * @param {Object} data 健康数据
 * @param {number} data.elderlyId 老年人ID
 * @param {number} data.systolic 收缩压
 * @param {number} data.diastolic 舒张压
 * @param {number} data.bloodSugar 血糖
 * @param {number} data.heartRate 心率
 * @param {number} data.age 年龄
 * @param {boolean} data.hasHypertension 是否有高血压
 * @param {boolean} data.hasDiabetes 是否有糖尿病
 * @param {boolean} data.hasHeartDisease 是否有心血管疾病
 */
export function assessRisk(data) {
  return request({
    url: '/ai/risk/assess',
    method: 'post',
    data
  })
}

/**
 * 获取 AI 服务状态
 */
export function getAiStatus() {
  return request({
    url: '/ai/status',
    method: 'get'
  })
}

// =====================================================
// 模型管理 API
// =====================================================

/**
 * 获取模型配置
 * @param {string} category 分类（blood_pressure, blood_sugar, heart_rate, model）
 */
export function getModelConfig(category) {
  return request({
    url: '/ai/model/config',
    method: 'get',
    params: { category }
  })
}

/**
 * 获取阈值配置
 */
export function getModelThresholds() {
  return request({
    url: '/ai/model/thresholds',
    method: 'get'
  })
}

/**
 * 更新模型配置
 * @param {Object} data 配置数据
 * @param {string} data.configKey 配置键
 * @param {string} data.configValue 配置值
 */
export function updateModelConfig(data) {
  return request({
    url: '/ai/model/config',
    method: 'put',
    data
  })
}

/**
 * 批量更新模型配置
 * @param {Object} data 配置数据
 * @param {Object} data.updates 更新的配置 {key: value}
 * @param {string} data.reason 修改原因
 * @param {number} data.operatorId 操作人ID
 * @param {string} data.operatorName 操作人姓名
 */
export function batchUpdateModelConfig(data) {
  return request({
    url: '/ai/model/config/batch',
    method: 'put',
    data
  })
}

/**
 * 获取模型统计
 * @param {Object} params 查询参数
 * @param {string} params.startDate 开始日期
 * @param {string} params.endDate 结束日期
 * @param {string} params.assessmentType 评估类型
 */
export function getModelStats(params) {
  return request({
    url: '/ai/model/stats',
    method: 'get',
    params
  })
}

/**
 * 获取统计摘要
 */
export function getModelStatsSummary() {
  return request({
    url: '/ai/model/stats/summary',
    method: 'get'
  })
}

/**
 * 获取评估日志
 * @param {Object} params 查询参数
 */
export function getAssessmentLogs(params) {
  return request({
    url: '/ai/model/logs',
    method: 'get',
    params
  })
}

/**
 * 创建优化记录
 * @param {Object} data 优化记录数据
 */
export function createOptimizationLog(data) {
  return request({
    url: '/ai/model/optimize',
    method: 'post',
    data
  })
}

/**
 * 获取优化记录
 * @param {Object} params 查询参数
 */
export function getOptimizationLogs(params) {
  return request({
    url: '/ai/model/optimize/logs',
    method: 'get',
    params
  })
}

/**
 * 获取机器学习模型信息
 * 返回逻辑回归和决策树模型的详细信息
 */
export function getMlModelInfo() {
  return request({
    url: '/ai/model/ml-info',
    method: 'get'
  })
}

/**
 * 获取特征重要性
 * 返回决策树模型中各特征的重要性分数
 */
export function getFeatureImportance() {
  return request({
    url: '/ai/model/feature-importance',
    method: 'get'
  })
}

// =====================================================
// 健康分析 API
// =====================================================

/**
 * 趋势分析
 * @param {Object} data 分析参数
 * @param {number} data.elderlyId 老年人ID
 * @param {string} data.indicator 指标（blood_pressure, blood_sugar, heart_rate）
 * @param {number} data.days 天数
 */
export function analyzeTrend(data) {
  return request({
    url: '/ai/analysis/trend',
    method: 'post',
    data
  })
}

/**
 * 健康预测
 * @param {Object} data 预测参数
 * @param {number} data.elderlyId 老年人ID
 * @param {string} data.indicator 指标
 * @param {number} data.daysAhead 预测天数
 */
export function predictHealth(data) {
  return request({
    url: '/ai/analysis/predict',
    method: 'post',
    data
  })
}

/**
 * 获取健康报告
 * @param {number} elderlyId 老年人ID
 * @param {number} days 天数
 */
export function getHealthReport(elderlyId, days = 30) {
  return request({
    url: `/ai/analysis/report/${elderlyId}`,
    method: 'get',
    params: { days }
  })
}

/**
 * 保存风险评估报告
 * @param {Object} data 报告数据
 * @param {number} data.elderlyId 老年人ID
 * @param {string} data.riskLevel 风险等级
 * @param {number} data.riskScore 风险评分
 * @param {Array} data.factors 风险因素
 * @param {Array} data.suggestions 健康建议
 * @param {Object} data.trendData 趋势数据
 * @param {Object} data.healthReport 健康报告
 * @param {Object} data.healthData 健康数据
 */
export function saveRiskReport(data) {
  return request({
    url: '/ai/report/save',
    method: 'post',
    data
  })
}
