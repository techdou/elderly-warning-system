<template>
  <div class="page-container">
    <el-page-header @back="goBack" title="返回" content="预警处理" />

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="alert-header">
              <el-tag :type="getLevelType(alertInfo.level)" size="large">{{ getLevelName(alertInfo.level) }}</el-tag>
              <span class="alert-title">{{ alertInfo.alertType }}预警</span>
              <el-tag :type="getStatusType(alertInfo.status)" style="margin-left: auto;">{{ getStatusName(alertInfo.status) }}</el-tag>
            </div>
          </template>

          <el-descriptions :column="2" border>
            <el-descriptions-item label="患者姓名">{{ alertInfo.patientName }}</el-descriptions-item>
            <el-descriptions-item label="预警时间">{{ alertInfo.alertTime }}</el-descriptions-item>
            <el-descriptions-item label="预警类型">{{ alertInfo.alertType }}</el-descriptions-item>
            <el-descriptions-item label="预警级别">{{ getLevelName(alertInfo.level) }}</el-descriptions-item>
            <el-descriptions-item label="预警内容" :span="2">{{ alertInfo.content }}</el-descriptions-item>
            <el-descriptions-item label="触发指标" :span="2">{{ alertInfo.indicator }}</el-descriptions-item>
          </el-descriptions>

          <el-divider>医疗建议</el-divider>

          <el-form ref="formRef" :model="handleForm" :rules="rules" label-width="100px" v-if="alertInfo.status === 'pending' || alertInfo.status === 'processing'">
            <el-form-item label="处理措施" prop="measures">
              <el-checkbox-group v-model="handleForm.measures">
                <el-checkbox label="调整用药">调整用药</el-checkbox>
                <el-checkbox label="安排复诊">安排复诊</el-checkbox>
                <el-checkbox label="健康指导">健康指导</el-checkbox>
                <el-checkbox label="转诊建议">转诊建议</el-checkbox>
                <el-checkbox label="紧急就医">紧急就医</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            <el-form-item label="处理意见" prop="opinion">
              <el-input v-model="handleForm.opinion" type="textarea" :rows="4" placeholder="请输入详细的处理意见和建议" />
            </el-form-item>
            <el-form-item label="医嘱">
              <el-input v-model="handleForm.order" type="textarea" :rows="3" placeholder="如需开具医嘱请在此输入" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSubmit">提交处理</el-button>
              <el-button @click="handleSave">保存草稿</el-button>
            </el-form-item>
          </el-form>

          <div v-else class="handle-result">
            <h4>处理结果</h4>
            <el-descriptions :column="1" border>
              <el-descriptions-item label="处理措施">{{ alertInfo.handleMeasures?.join('、') }}</el-descriptions-item>
              <el-descriptions-item label="处理意见">{{ alertInfo.handleOpinion }}</el-descriptions-item>
              <el-descriptions-item label="医嘱">{{ alertInfo.handleOrder || '无' }}</el-descriptions-item>
              <el-descriptions-item label="处理医生">{{ alertInfo.handleDoctor }}</el-descriptions-item>
              <el-descriptions-item label="处理时间">{{ alertInfo.handleTime }}</el-descriptions-item>
            </el-descriptions>
          </div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card>
          <template #header>患者信息</template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="姓名">{{ patientInfo.name }}</el-descriptions-item>
            <el-descriptions-item label="年龄">{{ patientInfo.age }}岁</el-descriptions-item>
            <el-descriptions-item label="慢性病">
              <el-tag v-for="d in patientInfo.diseases" :key="d" size="small" class="mr-1">{{ d }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="风险等级">
              <el-tag :type="getRiskType(patientInfo.riskLevel)">{{ getRiskLabel(patientInfo.riskLevel) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="当前用药">{{ patientInfo.medications }}</el-descriptions-item>
          </el-descriptions>
          <el-button type="primary" style="width: 100%; margin-top: 16px;" @click="viewPatient">查看完整病历</el-button>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>最近健康数据</template>
          <div class="health-data-list">
            <div class="health-item">
              <span class="label">血压</span>
              <span class="value" :class="{ danger: true }">{{ healthData.bloodPressure }}</span>
            </div>
            <div class="health-item">
              <span class="label">血糖</span>
              <span class="value">{{ healthData.bloodSugar }} mmol/L</span>
            </div>
            <div class="health-item">
              <span class="label">心率</span>
              <span class="value">{{ healthData.heartRate }} 次/分</span>
            </div>
            <div class="health-item">
              <span class="label">测量时间</span>
              <span class="value time">{{ healthData.measureTime }}</span>
            </div>
          </div>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>历史预警</template>
          <div v-for="item in historyAlerts" :key="item.id" class="history-item">
            <div class="history-header">
              <el-tag :type="getLevelType(item.level)" size="small">{{ getLevelName(item.level) }}</el-tag>
              <span class="time">{{ item.time }}</span>
            </div>
            <div class="history-content">{{ item.content }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getAlertDetail, handleAlert as handleAlertApi } from '@/api/alert'

const route = useRoute()
const router = useRouter()
const loading = ref(false)

const formRef = ref()
const handleForm = reactive({
  measures: [],
  opinion: '',
  order: ''
})

const rules = {
  measures: [{ required: true, message: '请选择处理措施', trigger: 'change' }],
  opinion: [{ required: true, message: '请输入处理意见', trigger: 'blur' }]
}

const alertInfo = reactive({
  id: '',
  patientName: '',
  alertType: '',
  level: '',
  alertTime: '',
  status: 'pending',
  content: '',
  indicator: '',
  handleMeasures: null,
  handleOpinion: null,
  handleOrder: null,
  handleDoctor: null,
  handleTime: null
})

const patientInfo = reactive({
  name: '',
  age: 0,
  diseases: [],
  riskLevel: '',
  medications: ''
})

const healthData = reactive({
  bloodPressure: '',
  bloodSugar: '',
  heartRate: '',
  measureTime: ''
})

const historyAlerts = ref([])

const getLevelType = (level) => {
  const map = { urgent: 'danger', serious: 'warning', normal: 'info' }
  return map[level] || 'info'
}

const getLevelName = (level) => {
  const map = { urgent: '紧急', serious: '严重', normal: '一般' }
  return map[level] || level
}

const getStatusType = (status) => {
  const map = { pending: 'danger', processing: 'warning', handled: 'success' }
  return map[status] || 'info'
}

const getStatusName = (status) => {
  const map = { pending: '待处理', processing: '处理中', handled: '已处理' }
  return map[status] || status
}

const getRiskType = (level) => {
  const map = { high: 'danger', medium: 'warning', low: 'success' }
  return map[level] || 'info'
}

const getRiskLabel = (level) => {
  const map = { high: '高风险', medium: '中风险', low: '低风险' }
  return map[level] || '未评估'
}

const goBack = () => {
  router.back()
}

const viewPatient = () => {
  const patientId = alertInfo.elderlyId || 1
  router.push(`/doctor/patient/${patientId}`)
}

const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    await handleAlertApi(alertInfo.id, {
      handleType: 'doctor_handle',
      handleContent: handleForm.opinion,
      measures: handleForm.measures,
      order: handleForm.order
    })
    ElMessage.success('处理完成')
    router.back()
  } catch (error) {
    console.error('处理预警失败:', error)
    ElMessage.error('处理失败')
  }
}

const handleSave = () => {
  ElMessage.success('草稿已保存')
}

const fetchAlertDetail = async () => {
  loading.value = true
  try {
    const res = await getAlertDetail(route.params.id)
    if (res.data) {
      alertInfo.id = res.data.id
      alertInfo.patientName = res.data.elderlyName
      alertInfo.alertType = res.data.alertType === 'blood_pressure' ? '血压异常' : 
                            res.data.alertType === 'blood_sugar' ? '血糖异常' : 
                            res.data.alertType === 'heart_rate' ? '心率异常' : res.data.alertType
      alertInfo.level = res.data.riskLevel
      alertInfo.alertTime = res.data.alertTime
      alertInfo.status = res.data.status === 0 ? 'pending' : res.data.status === 1 ? 'processing' : 'handled'
      alertInfo.content = res.data.description || res.data.title
      alertInfo.indicator = res.data.triggerValue
      alertInfo.elderlyId = res.data.elderlyId
      
      // 设置患者信息
      if (res.data.elderly) {
        patientInfo.name = res.data.elderly.name
        patientInfo.age = res.data.elderly.age
        patientInfo.diseases = res.data.elderly.diseases || []
        patientInfo.riskLevel = res.data.elderly.riskLevel
        patientInfo.medications = res.data.elderly.medications || ''
      }
      
      // 设置健康数据
      if (res.data.healthData) {
        healthData.bloodPressure = res.data.healthData.bloodPressure || ''
        healthData.bloodSugar = res.data.healthData.bloodSugar || ''
        healthData.heartRate = res.data.healthData.heartRate || ''
        healthData.measureTime = res.data.healthData.measureTime || ''
      }
      
      // 设置历史预警
      if (res.data.historyAlerts) {
        historyAlerts.value = res.data.historyAlerts
      }
      
      // 如果已处理，设置处理结果
      if (res.data.handleResult) {
        alertInfo.handleMeasures = res.data.handleResult.measures
        alertInfo.handleOpinion = res.data.handleResult.opinion
        alertInfo.handleOrder = res.data.handleResult.order
        alertInfo.handleDoctor = res.data.handleResult.doctorName
        alertInfo.handleTime = res.data.handleResult.handleTime
      }
    }
  } catch (error) {
    console.error('获取预警详情失败:', error)
    ElMessage.error('获取预警详情失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchAlertDetail()
})
</script>

<style lang="scss" scoped>
.alert-header {
  display: flex;
  align-items: center;
  
  .alert-title {
    margin-left: 12px;
    font-size: 18px;
    font-weight: bold;
  }
}

.mr-1 {
  margin-right: 4px;
}

.handle-result {
  h4 {
    margin: 0 0 16px 0;
  }
}

.health-data-list {
  .health-item {
    display: flex;
    justify-content: space-between;
    padding: 10px 0;
    border-bottom: 1px solid #ebeef5;
    
    &:last-child {
      border-bottom: none;
    }
    
    .label {
      color: #909399;
    }
    
    .value {
      font-weight: 500;
      
      &.danger {
        color: #f56c6c;
      }
      
      &.time {
        font-size: 13px;
        color: #606266;
      }
    }
  }
}

.history-item {
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
  
  &:last-child {
    border-bottom: none;
  }
  
  .history-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 6px;
    
    .time {
      font-size: 12px;
      color: #909399;
    }
  }
  
  .history-content {
    font-size: 13px;
    color: #606266;
  }
}
</style>
