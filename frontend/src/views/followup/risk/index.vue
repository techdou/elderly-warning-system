<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <span>AI辅助评估</span>
      </template>

      <el-row :gutter="20">
        <!-- 左侧：选择老人和评估 -->
        <el-col :span="8">
          <el-card shadow="never">
            <template #header>选择评估对象</template>
            <el-form :model="form" label-width="80px">
              <el-form-item label="选择老人">
                <el-select v-model="form.elderlyId" placeholder="请选择老人" filterable @change="loadElderlyData">
                  <el-option v-for="item in elderlyList" :key="item.id" :label="item.name" :value="item.id" />
                </el-select>
              </el-form-item>
            </el-form>

            <div v-if="selectedElderly" class="elderly-info">
              <el-descriptions :column="2" border size="small">
                <el-descriptions-item label="姓名">{{ selectedElderly.name }}</el-descriptions-item>
                <el-descriptions-item label="年龄">{{ selectedElderly.age }}岁</el-descriptions-item>
                <el-descriptions-item label="慢性病" :span="2">
                  <el-tag v-for="d in selectedElderly.diseases" :key="d" size="small" class="mr-1">{{ d }}</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="当前风险" :span="2">
                  <el-tag :type="getRiskType(selectedElderly.riskLevel)">{{ getRiskLabel(selectedElderly.riskLevel) }}</el-tag>
                </el-descriptions-item>
              </el-descriptions>
            </div>

            <div v-if="selectedElderly" class="health-data">
              <h4>最近健康数据</h4>
              <el-form label-width="100px" size="small">
                <el-form-item label="收缩压">
                  <el-input-number v-model="healthForm.systolic" :min="60" :max="250" /> mmHg
                </el-form-item>
                <el-form-item label="舒张压">
                  <el-input-number v-model="healthForm.diastolic" :min="40" :max="150" /> mmHg
                </el-form-item>
                <el-form-item label="血糖">
                  <el-input-number v-model="healthForm.bloodSugar" :min="2" :max="30" :precision="1" :step="0.1" /> mmol/L
                </el-form-item>
                <el-form-item label="心率">
                  <el-input-number v-model="healthForm.heartRate" :min="40" :max="180" /> 次/分
                </el-form-item>
              </el-form>
            </div>

            <div class="action-area">
              <el-button type="primary" size="large" :loading="assessing" :disabled="!selectedElderly" @click="handleAssess">
                <el-icon><Promotion /></el-icon>开始AI综合评估
              </el-button>
            </div>
          </el-card>
        </el-col>

        <!-- 右侧：评估结果 -->
        <el-col :span="16">
          <div v-if="!assessResult && !trendResult && !healthReport" class="no-result">
            <el-empty description="请选择老人并点击「开始评估」，系统将调用多个AI模型进行综合分析" />
          </div>

          <!-- 评估结果标签页 -->
          <el-tabs v-else v-model="activeTab" type="border-card">
            <!-- 风险评估结果 -->
            <el-tab-pane label="风险评估" name="risk">
              <div v-if="assessResult" class="result-content">
                <div class="risk-level-display" :class="assessResult.riskLevel">
                  <div class="level-icon">
                    <el-icon v-if="assessResult.riskLevel === 'high'"><Warning /></el-icon>
                    <el-icon v-else-if="assessResult.riskLevel === 'medium'"><InfoFilled /></el-icon>
                    <el-icon v-else><SuccessFilled /></el-icon>
                  </div>
                  <div class="level-text">
                    <div class="level">{{ getRiskLabel(assessResult.riskLevel) }}</div>
                    <div class="score">风险评分：{{ assessResult.score }}分</div>
                  </div>
                </div>

                <!-- ML模型评估详情 -->
                <div v-if="assessResult.mlDetails" class="ml-details">
                  <h4>
                    <el-icon><DataAnalysis /></el-icon>
                    机器学习模型评估
                  </h4>
                  <el-row :gutter="12">
                    <el-col :span="8">
                      <div class="ml-model-card primary">
                        <div class="model-name">
                          <span class="model-badge">主模型</span>
                          随机森林
                        </div>
                        <div class="model-result">
                          <el-tag :type="getRiskType(assessResult.mlDetails.randomForest?.prediction)">
                            {{ getRiskLabel(assessResult.mlDetails.randomForest?.prediction) }}
                          </el-tag>
                          <span class="confidence">置信度: {{ ((assessResult.mlDetails.randomForest?.confidence || 0) * 100).toFixed(1) }}%</span>
                        </div>
                      </div>
                    </el-col>
                    <el-col :span="8">
                      <div class="ml-model-card">
                        <div class="model-name">逻辑回归</div>
                        <div class="model-result">
                          <el-tag :type="getRiskType(assessResult.mlDetails.logisticRegression?.prediction)">
                            {{ getRiskLabel(assessResult.mlDetails.logisticRegression?.prediction) }}
                          </el-tag>
                          <span class="confidence">置信度: {{ ((assessResult.mlDetails.logisticRegression?.confidence || 0) * 100).toFixed(1) }}%</span>
                        </div>
                      </div>
                    </el-col>
                    <el-col :span="8">
                      <div class="ml-model-card">
                        <div class="model-name">决策树</div>
                        <div class="model-result">
                          <el-tag :type="getRiskType(assessResult.mlDetails.decisionTree?.prediction)">
                            {{ getRiskLabel(assessResult.mlDetails.decisionTree?.prediction) }}
                          </el-tag>
                          <span class="confidence">置信度: {{ ((assessResult.mlDetails.decisionTree?.confidence || 0) * 100).toFixed(1) }}%</span>
                        </div>
                      </div>
                    </el-col>
                  </el-row>
                  <div class="ml-probabilities" v-if="assessResult.mlDetails.probabilities">
                    <div class="prob-title">风险概率分布</div>
                    <div class="prob-bars">
                      <div class="prob-item">
                        <span class="prob-label">低风险</span>
                        <el-progress :percentage="(assessResult.mlDetails.probabilities.low * 100).toFixed(1)" status="success" />
                      </div>
                      <div class="prob-item">
                        <span class="prob-label">中风险</span>
                        <el-progress :percentage="(assessResult.mlDetails.probabilities.medium * 100).toFixed(1)" status="warning" />
                      </div>
                      <div class="prob-item">
                        <span class="prob-label">高风险</span>
                        <el-progress :percentage="(assessResult.mlDetails.probabilities.high * 100).toFixed(1)" status="exception" />
                      </div>
                    </div>
                  </div>
                </div>

                <div class="risk-factors">
                  <h4>风险因素分析</h4>
                  <div v-for="(factor, index) in assessResult.factors" :key="index" class="factor-item">
                    <div class="factor-name">{{ factor.name }}</div>
                    <el-progress :percentage="factor.weight" :color="getFactorColor(factor.weight)" />
                    <div class="factor-desc">{{ factor.description }}</div>
                  </div>
                </div>

                <div class="suggestions">
                  <h4>健康建议</h4>
                  <el-alert
                    v-for="(suggestion, index) in assessResult.suggestions"
                    :key="index"
                    :title="suggestion"
                    type="info"
                    :closable="false"
                    show-icon
                    style="margin-bottom: 8px;"
                  />
                </div>
              </div>
              <el-empty v-else description="风险评估中..." />
            </el-tab-pane>

            <!-- 趋势分析结果 -->
            <el-tab-pane label="趋势分析" name="trend">
              <div v-if="trendResult" class="trend-content">
                <el-row :gutter="16">
                  <el-col :span="8" v-for="(item, key) in trendResult" :key="key">
                    <el-card shadow="hover" class="trend-card">
                      <template #header>
                        <div class="trend-header">
                          <span>{{ getTrendLabel(key) }}</span>
                          <el-tag :type="getTrendTagType(item.trend)" size="small">{{ getTrendText(item.trend) }}</el-tag>
                        </div>
                      </template>
                      <div class="trend-stats">
                        <div class="stat-item">
                          <span class="label">平均值</span>
                          <span class="value">{{ item.average || '-' }}</span>
                        </div>
                        <div class="stat-item">
                          <span class="label">最高值</span>
                          <span class="value">{{ item.max_value || '-' }}</span>
                        </div>
                        <div class="stat-item">
                          <span class="label">最低值</span>
                          <span class="value">{{ item.min_value || '-' }}</span>
                        </div>
                        <div class="stat-item">
                          <span class="label">数据量</span>
                          <span class="value">{{ item.data_count || 0 }}条</span>
                        </div>
                      </div>
                      <div v-if="item.analysis" class="trend-analysis">
                        <p>{{ item.analysis }}</p>
                      </div>
                      <el-alert v-if="item.warning" :title="item.warning" type="warning" :closable="false" show-icon />
                    </el-card>
                  </el-col>
                </el-row>
              </div>
              <el-empty v-else description="趋势分析中..." />
            </el-tab-pane>

            <!-- 健康报告 -->
            <el-tab-pane label="健康报告" name="report">
              <div v-if="healthReport" class="report-content">
                <div class="report-header">
                  <div class="health-score" :class="getScoreClass(healthReport.healthScore)">
                    <div class="score-value">{{ healthReport.healthScore }}</div>
                    <div class="score-label">健康评分</div>
                  </div>
                  <div class="report-meta">
                    <p><strong>评估周期：</strong>近30天</p>
                    <p><strong>数据完整度：</strong>{{ healthReport.dataCompleteness || '-' }}%</p>
                    <p><strong>综合评价：</strong>{{ healthReport.overallAssessment || '暂无' }}</p>
                  </div>
                </div>

                <div v-if="healthReport.warnings && healthReport.warnings.length > 0" class="report-warnings">
                  <h4>健康预警</h4>
                  <el-alert
                    v-for="(warning, index) in healthReport.warnings"
                    :key="index"
                    :title="warning"
                    type="warning"
                    :closable="false"
                    show-icon
                    style="margin-bottom: 8px;"
                  />
                </div>

                <div v-if="healthReport.suggestions && healthReport.suggestions.length > 0" class="report-suggestions">
                  <h4>健康建议</h4>
                  <el-alert
                    v-for="(suggestion, index) in healthReport.suggestions"
                    :key="index"
                    :title="suggestion"
                    type="success"
                    :closable="false"
                    show-icon
                    style="margin-bottom: 8px;"
                  />
                </div>
              </div>
              <el-empty v-else description="健康报告生成中..." />
            </el-tab-pane>
          </el-tabs>

          <!-- 操作按钮 -->
          <div v-if="assessResult || trendResult || healthReport" class="result-actions">
            <el-button type="primary" @click="handleCreateTask">创建随访任务</el-button>
            <el-button @click="handleSaveReport">保存评估报告</el-button>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Promotion, Warning, InfoFilled, SuccessFilled, DataAnalysis } from '@element-plus/icons-vue'
import { assessRisk, analyzeTrend, getHealthReport, saveRiskReport } from '@/api/ai'
import { addFollowupTask } from '@/api/followup'
import { getGridElderlyList } from '@/api/elderly'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()

const form = reactive({
  elderlyId: null
})

const healthForm = reactive({
  systolic: 130,
  diastolic: 85,
  bloodSugar: 6.5,
  heartRate: 75
})

const elderlyList = ref([])
const selectedElderly = ref(null)
const assessing = ref(false)
const assessResult = ref(null)
const trendResult = ref(null)
const healthReport = ref(null)
const activeTab = ref('risk')

const getRiskType = (level) => {
  const map = { high: 'danger', medium: 'warning', low: 'success' }
  return map[level] || 'info'
}

const getRiskLabel = (level) => {
  const map = { high: '高风险', medium: '中风险', low: '低风险' }
  return map[level] || '未评估'
}

const getFactorColor = (weight) => {
  if (weight >= 70) return '#f56c6c'
  if (weight >= 40) return '#e6a23c'
  return '#67c23a'
}

const getTrendLabel = (key) => {
  const map = {
    blood_pressure: '血压趋势',
    blood_sugar: '血糖趋势',
    heart_rate: '心率趋势'
  }
  return map[key] || key
}

const getTrendText = (trend) => {
  const map = {
    increasing: '上升趋势',
    decreasing: '下降趋势',
    stable: '保持稳定',
    fluctuating: '波动较大',
    unknown: '数据不足'
  }
  return map[trend] || '未知'
}

const getTrendTagType = (trend) => {
  const map = {
    increasing: 'danger',
    decreasing: 'success',
    stable: 'success',
    fluctuating: 'warning',
    unknown: 'info'
  }
  return map[trend] || 'info'
}

const getScoreClass = (score) => {
  if (score >= 80) return 'good'
  if (score >= 60) return 'medium'
  return 'poor'
}

const loadElderlyData = (id) => {
  const elderly = elderlyList.value.find(e => e.id === id)
  if (elderly) {
    selectedElderly.value = elderly
    healthForm.systolic = elderly.latestBP?.systolic || 130
    healthForm.diastolic = elderly.latestBP?.diastolic || 85
    healthForm.bloodSugar = elderly.latestBS || 6.5
    healthForm.heartRate = elderly.latestHR || 75
  }
  // 清空之前的结果
  assessResult.value = null
  trendResult.value = null
  healthReport.value = null
}

const handleAssess = async () => {
  assessing.value = true
  activeTab.value = 'risk'
  
  // 清空之前的结果
  assessResult.value = null
  trendResult.value = null
  healthReport.value = null
  
  const elderlyId = selectedElderly.value.id
  const diseases = selectedElderly.value.diseases || []
  
  // 并行调用三个AI模型
  try {
    // 1. 风险评估
    const riskPromise = assessRisk({
      elderlyId: elderlyId,
      systolic: healthForm.systolic,
      diastolic: healthForm.diastolic,
      bloodSugar: healthForm.bloodSugar,
      heartRate: healthForm.heartRate,
      age: selectedElderly.value.age,
      hasHypertension: diseases.includes('高血压'),
      hasDiabetes: diseases.includes('糖尿病'),
      hasHeartDisease: diseases.includes('冠心病') || diseases.includes('心脏病')
    })

    // 2. 趋势分析（三个指标并行）
    const trendPromises = [
      analyzeTrend({ elderlyId, indicator: 'blood_pressure', days: 30 }),
      analyzeTrend({ elderlyId, indicator: 'blood_sugar', days: 30 }),
      analyzeTrend({ elderlyId, indicator: 'heart_rate', days: 30 })
    ]

    // 3. 健康报告
    const reportPromise = getHealthReport(elderlyId, 30)

    // 等待所有请求完成
    const [riskRes, ...trendResponses] = await Promise.all([
      riskPromise,
      ...trendPromises
    ])
    
    // 处理风险评估结果
    const riskResult = riskRes.data
    const factors = []
    if (riskResult.factors && Array.isArray(riskResult.factors)) {
      riskResult.factors.forEach((factor, index) => {
        factors.push({
          name: factor.split('：')[0] || factor.split(':')[0] || `因素${index + 1}`,
          weight: Math.min(100, 30 + index * 15),
          description: factor
        })
      })
    }
    if (factors.length === 0) {
      factors.push({ name: '血压', weight: healthForm.systolic >= 140 ? 60 : 20, description: healthForm.systolic >= 140 ? '血压偏高' : '血压正常' })
      factors.push({ name: '血糖', weight: healthForm.bloodSugar >= 7.0 ? 55 : 15, description: healthForm.bloodSugar >= 7.0 ? '血糖偏高' : '血糖正常' })
      factors.push({ name: '心率', weight: (healthForm.heartRate >= 100 || healthForm.heartRate <= 50) ? 50 : 10, description: '心率评估' })
    }
    // 解析ML模型详情
    let mlDetails = null
    // 解析ML模型详情
    if (riskResult.assessmentDetails?.ml_model) {
      const ml = riskResult.assessmentDetails.ml_model
      mlDetails = {
        randomForest: ml.model_details?.random_forest,
        logisticRegression: ml.model_details?.logistic_regression,
        decisionTree: ml.model_details?.decision_tree,
        probabilities: ml.probabilities,
        confidence: ml.confidence
      }
    }
    
    assessResult.value = {
      riskLevel: riskResult.riskLevel || 'low',
      score: Math.round(riskResult.score) || 0,
      factors: factors,
      suggestions: riskResult.suggestions || ['继续保持良好的生活习惯'],
      mlDetails: mlDetails
    }
    
    // 同步更新左侧显示的当前风险
    selectedElderly.value.riskLevel = assessResult.value.riskLevel

    // 处理趋势分析结果
    const [bpTrend, bsTrend, hrTrend] = trendResponses
    trendResult.value = {
      blood_pressure: bpTrend.data || {},
      blood_sugar: bsTrend.data || {},
      heart_rate: hrTrend.data || {}
    }

    // 处理健康报告结果
    try {
      const reportRes = await reportPromise
      healthReport.value = reportRes.data || {}
    } catch (e) {
      console.error('健康报告获取失败:', e)
      healthReport.value = { healthScore: 0, overallAssessment: '报告生成失败' }
    }

    ElMessage.success('AI 综合评估完成')
  } catch (error) {
    console.error('AI 评估失败:', error)
    ElMessage.error('AI 评估失败，请检查 AI 服务是否正常运行')
  } finally {
    assessing.value = false
  }
}

const handleCreateTask = async () => {
  if (!selectedElderly.value) {
    ElMessage.warning('请先选择老人')
    return
  }
  
  ElMessageBox.confirm(
    `确定为 ${selectedElderly.value.name} 创建随访任务吗？`,
    '创建随访任务',
    { type: 'info' }
  ).then(async () => {
    try {
      // 根据风险等级确定任务类型
      const taskType = assessResult.value?.riskLevel === 'high' ? 2 : 1 // 2-异常随访，1-定期随访
      const planTime = new Date()
      planTime.setDate(planTime.getDate() + (assessResult.value?.riskLevel === 'high' ? 1 : 7)) // 高风险1天内，其他7天内
      
      // 从用户store获取当前登录用户ID作为workerId
      const userStore = useUserStore()
      await addFollowupTask({
        elderlyId: selectedElderly.value.id,
        workerId: userStore.userInfo?.id || userStore.userId,
        taskType: taskType,
        taskSource: 3, // AI评估触发
        planTime: planTime.toISOString().slice(0, 16).replace('T', ' '),
        description: `AI风险评估触发的${taskType === 2 ? '异常' : '定期'}随访任务。风险等级：${getRiskLabel(assessResult.value?.riskLevel)}，评分：${assessResult.value?.score}分。`
      })
      ElMessage.success('随访任务创建成功')
      
      // 询问是否跳转到任务列表
      ElMessageBox.confirm('是否跳转到随访任务列表？', '提示', { type: 'success' }).then(() => {
        router.push('/followup/task')
      }).catch(() => {})
    } catch (error) {
      console.error('创建随访任务失败:', error)
      ElMessage.error('创建随访任务失败')
    }
  }).catch(() => {})
}

const handleSaveReport = async () => {
  if (!selectedElderly.value || !assessResult.value) {
    ElMessage.warning('请先完成评估')
    return
  }
  
  try {
    await saveRiskReport({
      elderlyId: selectedElderly.value.id,
      riskLevel: assessResult.value.riskLevel,
      riskScore: assessResult.value.score,
      factors: assessResult.value.factors,
      suggestions: assessResult.value.suggestions,
      trendData: trendResult.value,
      healthReport: healthReport.value,
      healthData: {
        systolic: healthForm.systolic,
        diastolic: healthForm.diastolic,
        bloodSugar: healthForm.bloodSugar,
        heartRate: healthForm.heartRate
      }
    })
    ElMessage.success('评估报告已保存')
  } catch (error) {
    console.error('保存评估报告失败:', error)
    ElMessage.error('保存评估报告失败')
  }
}

const fetchElderlyList = async () => {
  try {
    const res = await getGridElderlyList({ size: 100 })
    // 后端返回的是 records，不是 list
    const list = res.data?.records || res.data?.list || []
    // 处理数据格式
    elderlyList.value = list.map(item => ({
      id: item.id,
      name: item.name,
      age: item.age || calculateAge(item.birthDate),
      diseases: item.diseases || [],
      riskLevel: item.riskLevel || 'low',
      latestBP: item.latestHealthData ? { 
        systolic: item.latestHealthData.bloodPressureHigh, 
        diastolic: item.latestHealthData.bloodPressureLow 
      } : null,
      latestBS: item.latestHealthData?.bloodSugar,
      latestHR: item.latestHealthData?.heartRate
    }))
  } catch (error) {
    console.error('获取老人列表失败:', error)
    // 使用模拟数据作为fallback
    elderlyList.value = [
      { id: 1, name: '王大爷', age: 72, diseases: ['高血压', '糖尿病'], riskLevel: 'high', latestBP: { systolic: 145, diastolic: 92 }, latestBS: 7.2, latestHR: 78 },
      { id: 2, name: '李奶奶', age: 68, diseases: ['高血压'], riskLevel: 'medium', latestBP: { systolic: 138, diastolic: 88 }, latestBS: 5.8, latestHR: 72 },
      { id: 3, name: '张爷爷', age: 75, diseases: ['糖尿病', '冠心病'], riskLevel: 'high', latestBP: { systolic: 152, diastolic: 95 }, latestBS: 8.5, latestHR: 82 },
      { id: 4, name: '刘奶奶', age: 70, diseases: ['高血压'], riskLevel: 'low', latestBP: { systolic: 125, diastolic: 80 }, latestBS: 5.2, latestHR: 70 }
    ]
  }
}

const calculateAge = (birthDate) => {
  if (!birthDate) return 0
  const today = new Date()
  const birth = new Date(birthDate)
  let age = today.getFullYear() - birth.getFullYear()
  const m = today.getMonth() - birth.getMonth()
  if (m < 0 || (m === 0 && today.getDate() < birth.getDate())) {
    age--
  }
  return age
}

onMounted(async () => {
  await fetchElderlyList()
  
  if (route.query.elderlyId) {
    form.elderlyId = parseInt(route.query.elderlyId)
    loadElderlyData(form.elderlyId)
  }
})
</script>

<style lang="scss" scoped>
.elderly-info {
  margin: 16px 0;
}

.health-data {
  margin: 16px 0;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  
  h4 {
    margin: 0 0 16px 0;
    font-size: 14px;
  }
}

.action-area {
  text-align: center;
  padding: 20px 0;
}

.mr-1 {
  margin-right: 4px;
}

.no-result {
  padding: 60px 0;
  background: #fafafa;
  border-radius: 8px;
}

.result-actions {
  text-align: center;
  padding: 20px 0;
  margin-top: 20px;
  border-top: 1px solid #ebeef5;
}

.result-content {
  .risk-level-display {
    display: flex;
    align-items: center;
    padding: 20px;
    border-radius: 8px;
    margin-bottom: 20px;
    
    &.high {
      background: linear-gradient(135deg, #fef0f0, #fde2e2);
      .level-icon { color: #f56c6c; }
      .level { color: #f56c6c; }
    }
    
    &.medium {
      background: linear-gradient(135deg, #fdf6ec, #faecd8);
      .level-icon { color: #e6a23c; }
      .level { color: #e6a23c; }
    }
    
    &.low {
      background: linear-gradient(135deg, #f0f9eb, #e1f3d8);
      .level-icon { color: #67c23a; }
      .level { color: #67c23a; }
    }
    
    .level-icon {
      font-size: 48px;
      margin-right: 20px;
    }
    
    .level-text {
      .level {
        font-size: 24px;
        font-weight: bold;
      }
      .score {
        color: #909399;
        margin-top: 4px;
      }
    }
  }
  
  .ml-details {
    margin-bottom: 24px;
    padding: 16px;
    background: linear-gradient(135deg, #f0f5ff 0%, #e6f0ff 100%);
    border-radius: 12px;
    border: 1px solid #d9e4ff;
    
    h4 {
      margin: 0 0 16px 0;
      display: flex;
      align-items: center;
      gap: 8px;
      color: #409eff;
      font-size: 15px;
      
      .el-icon { font-size: 18px; }
    }
    
    .ml-model-card {
      background: #fff;
      border-radius: 8px;
      padding: 14px;
      border: 1px solid #e4e7ed;
      
      &.primary {
        border: 2px solid #409eff;
        background: linear-gradient(135deg, #ecf5ff 0%, #f0f9ff 100%);
      }
      
      .model-name {
        font-size: 13px;
        color: #606266;
        margin-bottom: 10px;
        font-weight: 500;
        
        .model-badge {
          display: inline-block;
          background: #409eff;
          color: #fff;
          font-size: 10px;
          padding: 2px 6px;
          border-radius: 4px;
          margin-right: 6px;
        }
      }
      
      .model-result {
        display: flex;
        align-items: center;
        gap: 12px;
        
        .confidence {
          font-size: 12px;
          color: #909399;
        }
      }
    }
    
    .ml-probabilities {
      margin-top: 16px;
      background: #fff;
      border-radius: 8px;
      padding: 14px;
      border: 1px solid #e4e7ed;
      
      .prob-title {
        font-size: 13px;
        color: #606266;
        margin-bottom: 12px;
        font-weight: 500;
      }
      
      .prob-bars {
        display: flex;
        flex-direction: column;
        gap: 10px;
        
        .prob-item {
          display: flex;
          align-items: center;
          gap: 12px;
          
          .prob-label {
            width: 50px;
            font-size: 12px;
            color: #606266;
          }
          
          .el-progress {
            flex: 1;
          }
        }
      }
    }
  }
  
  .risk-factors {
    margin-bottom: 20px;
    h4 { margin: 0 0 16px 0; }
    
    .factor-item {
      margin-bottom: 16px;
      .factor-name { font-weight: 500; margin-bottom: 4px; }
      .factor-desc { font-size: 12px; color: #909399; margin-top: 4px; }
    }
  }
  
  .suggestions {
    margin-bottom: 20px;
    h4 { margin: 0 0 16px 0; }
  }
}

// 趋势分析样式
.trend-content {
  .trend-card {
    height: 100%;
    
    .trend-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    
    .trend-stats {
      .stat-item {
        display: flex;
        justify-content: space-between;
        padding: 8px 0;
        border-bottom: 1px dashed #ebeef5;
        
        &:last-child { border-bottom: none; }
        
        .label { color: #909399; }
        .value { font-weight: 500; color: #303133; }
      }
    }
    
    .trend-analysis {
      margin-top: 12px;
      padding: 12px;
      background: #f5f7fa;
      border-radius: 4px;
      font-size: 13px;
      color: #606266;
      
      p { margin: 0; }
    }
    
    .el-alert {
      margin-top: 12px;
    }
  }
}

// 健康报告样式
.report-content {
  .report-header {
    display: flex;
    align-items: center;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 8px;
    margin-bottom: 20px;
    
    .health-score {
      width: 100px;
      height: 100px;
      border-radius: 50%;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      margin-right: 30px;
      
      &.good {
        background: linear-gradient(135deg, #67c23a, #85ce61);
        color: white;
      }
      
      &.medium {
        background: linear-gradient(135deg, #e6a23c, #ebb563);
        color: white;
      }
      
      &.poor {
        background: linear-gradient(135deg, #f56c6c, #f78989);
        color: white;
      }
      
      .score-value {
        font-size: 32px;
        font-weight: bold;
      }
      
      .score-label {
        font-size: 12px;
        opacity: 0.9;
      }
    }
    
    .report-meta {
      flex: 1;
      
      p {
        margin: 8px 0;
        color: #606266;
      }
    }
  }
  
  .report-warnings, .report-suggestions {
    margin-bottom: 20px;
    
    h4 {
      margin: 0 0 12px 0;
      color: #303133;
    }
  }
}
</style>
