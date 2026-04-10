<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>精神状态监测</span>
          <el-button type="primary" size="small" @click="openIncidentDialog">异常事件上报</el-button>
        </div>
      </template>

      <el-row :gutter="16">
        <el-col :span="8">
          <el-card shadow="never">
            <template #header>评估对象</template>
            <el-form label-width="90px" size="default">
              <el-form-item label="老年人">
                <el-select v-model="selectedElderlyId" placeholder="请选择老人" filterable @change="onElderlyChange">
                  <el-option v-for="item in elderlyList" :key="item.id" :label="item.name" :value="item.id" />
                </el-select>
              </el-form-item>
            </el-form>

            <div v-if="selectedElderly" class="elderly-meta">
              <el-descriptions :column="1" border size="small">
                <el-descriptions-item label="姓名">{{ selectedElderly.name }}</el-descriptions-item>
                <el-descriptions-item label="年龄">{{ selectedElderly.age }}岁</el-descriptions-item>
                <el-descriptions-item label="联系方式">{{ selectedElderly.phone || '-' }}</el-descriptions-item>
                <el-descriptions-item label="地址">{{ selectedElderly.address || '-' }}</el-descriptions-item>
              </el-descriptions>
            </div>

            <el-divider content-position="left">精神评估打分</el-divider>
            <el-form :model="assessmentForm" label-width="110px" size="small">
              <el-form-item label="情绪稳定性">
                <el-rate v-model="assessmentForm.emotionStability" :max="5" show-score />
              </el-form-item>
              <el-form-item label="睡眠质量">
                <el-rate v-model="assessmentForm.sleepQuality" :max="5" show-score />
              </el-form-item>
              <el-form-item label="冲动行为">
                <el-rate v-model="assessmentForm.impulseBehavior" :max="5" show-score />
              </el-form-item>
              <el-form-item label="认知状态">
                <el-rate v-model="assessmentForm.cognitiveStatus" :max="5" show-score />
              </el-form-item>
              <el-form-item label="备注">
                <el-input v-model="assessmentForm.remark" type="textarea" :rows="3" placeholder="可填写观察说明" />
              </el-form-item>
            </el-form>

            <div class="risk-preview">
              <span>评分总分：{{ scoreTotal }}</span>
              <el-tag :type="riskTypeMap[previewRisk] || 'info'">{{ riskLabelMap[previewRisk] || '未评估' }}</el-tag>
            </div>

            <el-button type="primary" :disabled="!selectedElderlyId" :loading="assessmentSaving" style="width: 100%" @click="submitAssessment">
              提交精神评估
            </el-button>
          </el-card>
        </el-col>

        <el-col :span="16">
          <el-row :gutter="12" class="mb-12">
            <el-col :span="8">
              <el-card shadow="hover" class="risk-card">
                <div class="risk-title">慢病风险</div>
                <el-tag :type="riskTypeMap[combinedRisk.chronicRisk] || 'info'" size="large">
                  {{ riskLabelMap[combinedRisk.chronicRisk] || '未评估' }}
                </el-tag>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card shadow="hover" class="risk-card">
                <div class="risk-title">精神风险</div>
                <el-tag :type="riskTypeMap[combinedRisk.mentalRisk] || 'info'" size="large">
                  {{ riskLabelMap[combinedRisk.mentalRisk] || '未评估' }}
                </el-tag>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card shadow="hover" class="risk-card">
                <div class="risk-title">综合风险</div>
                <el-tag :type="riskTypeMap[combinedRisk.combinedRisk] || 'info'" size="large">
                  {{ riskLabelMap[combinedRisk.combinedRisk] || '未评估' }}
                </el-tag>
              </el-card>
            </el-col>
          </el-row>

          <el-tabs v-model="rightTab" type="border-card">
            <el-tab-pane label="评估记录" name="assessment">
              <el-table v-loading="assessmentLoading" :data="assessmentList" border stripe>
                <el-table-column prop="assessmentTime" label="评估时间" width="170" />
                <el-table-column label="情绪" width="60" align="center" prop="emotionStability" />
                <el-table-column label="睡眠" width="60" align="center" prop="sleepQuality" />
                <el-table-column label="冲动" width="60" align="center" prop="impulseBehavior" />
                <el-table-column label="认知" width="60" align="center" prop="cognitiveStatus" />
                <el-table-column label="风险等级" width="90" align="center">
                  <template #default="{ row }">
                    <el-tag :type="riskTypeMap[row.mentalRiskLevel] || 'info'" size="small">
                      {{ riskLabelMap[row.mentalRiskLevel] || row.mentalRiskLevel }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
              </el-table>
            </el-tab-pane>

            <el-tab-pane label="异常事件" name="incident">
              <el-table v-loading="incidentLoading" :data="incidentList" border stripe>
                <el-table-column prop="incidentTime" label="发生时间" width="170" />
                <el-table-column label="事件类型" width="120">
                  <template #default="{ row }">{{ incidentTypeLabel(row.incidentType) }}</template>
                </el-table-column>
                <el-table-column label="严重程度" width="90">
                  <template #default="{ row }">
                    <el-tag :type="riskTypeMap[row.severityLevel] || 'info'" size="small">
                      {{ riskLabelMap[row.severityLevel] || row.severityLevel }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="紧急" width="70" align="center">
                  <template #default="{ row }">
                    <el-tag :type="row.urgent === 1 ? 'danger' : 'info'" size="small">{{ row.urgent === 1 ? '是' : '否' }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="description" label="描述" min-width="180" show-overflow-tooltip />
                <el-table-column label="处置状态" width="95" align="center">
                  <template #default="{ row }">
                    <el-tag :type="incidentStatusType(row.status)" size="small">{{ incidentStatusLabel(row.status) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="160" fixed="right">
                  <template #default="{ row }">
                    <el-button v-if="row.status === 0" link type="warning" @click="changeIncidentStatus(row, 1)">标记处理中</el-button>
                    <el-button v-if="row.status !== 2" link type="success" @click="openHandleDialog(row)">完成处置</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
          </el-tabs>
        </el-col>
      </el-row>
    </el-card>

    <el-dialog v-model="incidentDialogVisible" title="精神异常事件上报" width="520px">
      <el-form :model="incidentForm" :rules="incidentRules" ref="incidentFormRef" label-width="110px">
        <el-form-item label="老年人" prop="elderlyId">
          <el-select v-model="incidentForm.elderlyId" placeholder="请选择老人" filterable style="width: 100%">
            <el-option v-for="item in elderlyList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="事件类型" prop="incidentType">
          <el-select v-model="incidentForm.incidentType" style="width: 100%">
            <el-option label="攻击行为" value="aggressive" />
            <el-option label="幻觉妄想" value="hallucination" />
            <el-option label="妄想行为" value="delusion" />
            <el-option label="失联走失" value="lost_contact" />
            <el-option label="其他异常" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="严重程度" prop="severityLevel">
          <el-select v-model="incidentForm.severityLevel" style="width: 100%">
            <el-option label="中风险" value="medium" />
            <el-option label="高风险" value="high" />
            <el-option label="紧急" value="urgent" />
          </el-select>
        </el-form-item>
        <el-form-item label="是否紧急" prop="urgent">
          <el-switch v-model="incidentForm.urgent" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="事件描述" prop="description">
          <el-input v-model="incidentForm.description" type="textarea" :rows="4" maxlength="300" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="incidentDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="incidentSaving" @click="submitIncident">提交上报</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="handleDialogVisible" title="完成事件处置" width="460px">
      <el-form :model="handleForm" label-width="90px">
        <el-form-item label="处置备注">
          <el-input v-model="handleForm.handleRemark" type="textarea" :rows="4" maxlength="200" show-word-limit placeholder="请输入处置过程与结果" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="handling" @click="submitHandle">确认完成</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getElderlyList } from '@/api/elderly'
import {
  addMentalAssessment,
  getCombinedRisk,
  getMentalAssessmentList,
  getMentalIncidentList,
  reportMentalIncident,
  updateIncidentStatus
} from '@/api/keyPopulation'

const route = useRoute()

const riskTypeMap = { low: 'success', medium: 'warning', high: 'danger', urgent: 'danger' }
const riskLabelMap = { low: '低风险', medium: '中风险', high: '高风险', urgent: '紧急' }

const elderlyList = ref([])
const selectedElderlyId = ref(null)
const selectedElderly = computed(() => elderlyList.value.find(item => item.id === selectedElderlyId.value) || null)

const assessmentForm = reactive({
  emotionStability: 1,
  sleepQuality: 1,
  impulseBehavior: 1,
  cognitiveStatus: 1,
  remark: ''
})
const scoreTotal = computed(() =>
  (assessmentForm.emotionStability || 1)
  + (assessmentForm.sleepQuality || 1)
  + (assessmentForm.impulseBehavior || 1)
  + (assessmentForm.cognitiveStatus || 1)
)
const previewRisk = computed(() => {
  if (scoreTotal.value >= 17) return 'urgent'
  if (scoreTotal.value >= 13) return 'high'
  if (scoreTotal.value >= 8) return 'medium'
  return 'low'
})
const assessmentSaving = ref(false)

const rightTab = ref('assessment')
const combinedRisk = reactive({ chronicRisk: null, mentalRisk: null, combinedRisk: null })

const assessmentLoading = ref(false)
const assessmentList = ref([])

const incidentLoading = ref(false)
const incidentList = ref([])

const incidentDialogVisible = ref(false)
const incidentFormRef = ref()
const incidentSaving = ref(false)
const incidentForm = reactive({
  elderlyId: null,
  incidentType: 'aggressive',
  severityLevel: 'high',
  urgent: 0,
  description: ''
})
const incidentRules = {
  elderlyId: [{ required: true, message: '请选择老人', trigger: 'change' }],
  incidentType: [{ required: true, message: '请选择事件类型', trigger: 'change' }],
  description: [{ required: true, message: '请填写事件描述', trigger: 'blur' }]
}

const handleDialogVisible = ref(false)
const handling = ref(false)
const currentIncidentId = ref(null)
const handleForm = reactive({ handleRemark: '' })

const loadElderlyOptions = async () => {
  try {
    const res = await getElderlyList({ current: 1, size: 300 })
    elderlyList.value = res.data?.records || []

    const queryId = Number(route.query.elderlyId)
    if (queryId) {
      selectedElderlyId.value = queryId
    } else if (elderlyList.value.length > 0) {
      selectedElderlyId.value = elderlyList.value[0].id
    }
    if (selectedElderlyId.value) {
      onElderlyChange()
    }
  } catch (error) {
    ElMessage.error('加载老年人列表失败')
  }
}

const loadCombinedRisk = async () => {
  if (!selectedElderlyId.value) return
  try {
    const res = await getCombinedRisk(selectedElderlyId.value)
    Object.assign(combinedRisk, res.data || { chronicRisk: null, mentalRisk: null, combinedRisk: null })
  } catch {
    Object.assign(combinedRisk, { chronicRisk: null, mentalRisk: null, combinedRisk: null })
  }
}

const loadAssessmentList = async () => {
  if (!selectedElderlyId.value) return
  assessmentLoading.value = true
  try {
    const res = await getMentalAssessmentList({ current: 1, size: 20, elderlyId: selectedElderlyId.value })
    assessmentList.value = res.data?.records || []
  } catch {
    ElMessage.error('加载评估记录失败')
  } finally {
    assessmentLoading.value = false
  }
}

const loadIncidentList = async () => {
  if (!selectedElderlyId.value) return
  incidentLoading.value = true
  try {
    const res = await getMentalIncidentList({ current: 1, size: 20, elderlyId: selectedElderlyId.value })
    incidentList.value = res.data?.records || []
  } catch {
    ElMessage.error('加载异常事件失败')
  } finally {
    incidentLoading.value = false
  }
}

const onElderlyChange = async () => {
  await Promise.all([loadCombinedRisk(), loadAssessmentList(), loadIncidentList()])
}

const submitAssessment = async () => {
  if (!selectedElderlyId.value) {
    ElMessage.warning('请先选择老年人')
    return
  }
  assessmentSaving.value = true
  try {
    await addMentalAssessment({ elderlyId: selectedElderlyId.value, ...assessmentForm })
    ElMessage.success('评估已提交')
    assessmentForm.emotionStability = 1
    assessmentForm.sleepQuality = 1
    assessmentForm.impulseBehavior = 1
    assessmentForm.cognitiveStatus = 1
    assessmentForm.remark = ''
    await onElderlyChange()
  } catch {
    ElMessage.error('提交评估失败')
  } finally {
    assessmentSaving.value = false
  }
}

const incidentTypeLabel = (code) => {
  const map = {
    aggressive: '攻击行为',
    hallucination: '幻觉妄想',
    delusion: '妄想行为',
    lost_contact: '失联走失',
    other: '其他异常'
  }
  return map[code] || code
}
const incidentStatusLabel = (status) => {
  const map = { 0: '待处理', 1: '处理中', 2: '已处理' }
  return map[status] || '未知'
}
const incidentStatusType = (status) => {
  if (status === 0) return 'danger'
  if (status === 1) return 'warning'
  if (status === 2) return 'success'
  return 'info'
}

const openIncidentDialog = () => {
  incidentFormRef.value?.resetFields()
  incidentForm.elderlyId = selectedElderlyId.value || null
  incidentForm.incidentType = 'aggressive'
  incidentForm.severityLevel = 'high'
  incidentForm.urgent = 0
  incidentForm.description = ''
  incidentDialogVisible.value = true
}

const submitIncident = async () => {
  const valid = await incidentFormRef.value?.validate().catch(() => false)
  if (!valid) return
  incidentSaving.value = true
  try {
    await reportMentalIncident(incidentForm)
    ElMessage.success('异常事件上报成功，已触发高优先级流程')
    incidentDialogVisible.value = false
    if (incidentForm.elderlyId === selectedElderlyId.value) {
      await onElderlyChange()
    }
  } catch {
    ElMessage.error('上报失败')
  } finally {
    incidentSaving.value = false
  }
}

const changeIncidentStatus = async (row, status) => {
  try {
    await updateIncidentStatus(row.id, status, status === 1 ? '已转处理中' : '')
    ElMessage.success(status === 1 ? '已标记处理中' : '状态更新成功')
    await loadIncidentList()
  } catch {
    ElMessage.error('更新状态失败')
  }
}

const openHandleDialog = (row) => {
  currentIncidentId.value = row.id
  handleForm.handleRemark = ''
  handleDialogVisible.value = true
}

const submitHandle = async () => {
  if (!currentIncidentId.value) return
  handling.value = true
  try {
    await updateIncidentStatus(currentIncidentId.value, 2, handleForm.handleRemark)
    ElMessage.success('已完成处置')
    handleDialogVisible.value = false
    await onElderlyChange()
  } catch {
    ElMessage.error('处置提交失败')
  } finally {
    handling.value = false
  }
}

onMounted(() => {
  loadElderlyOptions()
})
</script>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.elderly-meta {
  margin-bottom: 12px;
}
.risk-preview {
  margin: 10px 0 14px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 13px;
  color: var(--el-text-color-secondary);
}
.mb-12 {
  margin-bottom: 12px;
}
.risk-card {
  text-align: center;
}
.risk-title {
  margin-bottom: 10px;
  color: var(--el-text-color-secondary);
}
</style>
