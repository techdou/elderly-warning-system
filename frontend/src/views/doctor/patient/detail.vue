<template>
  <div class="page-container">
    <el-page-header @back="goBack" title="返回" :content="patientInfo.name + ' - 患者详情'" />
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="8">
        <el-card>
          <template #header>基本信息</template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="姓名">{{ patientInfo.name }}</el-descriptions-item>
            <el-descriptions-item label="性别">{{ patientInfo.gender === 1 ? '男' : '女' }}</el-descriptions-item>
            <el-descriptions-item label="年龄">{{ patientInfo.age }}岁</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ patientInfo.phone }}</el-descriptions-item>
            <el-descriptions-item label="家庭住址">{{ patientInfo.address }}</el-descriptions-item>
            <el-descriptions-item label="慢性病">
              <el-tag v-for="d in patientInfo.diseases" :key="d" size="small" class="mr-1">{{ d }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="风险等级">
              <el-tag :type="getRiskType(patientInfo.riskLevel)">{{ getRiskLabel(patientInfo.riskLevel) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="过敏史">{{ patientInfo.allergies || '无' }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>当前用药</template>
          <div v-for="med in currentMedications" :key="med.id" class="med-item">
            <div class="med-name">{{ med.name }}</div>
            <div class="med-dosage">{{ med.dosage }} - {{ med.frequency }}</div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>健康数据趋势</span>
              <el-radio-group v-model="trendType" size="small">
                <el-radio-button label="bp">血压</el-radio-button>
                <el-radio-button label="bs">血糖</el-radio-button>
                <el-radio-button label="hr">心率</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="chartRef" style="height: 300px;"></div>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>诊疗记录</template>
          <el-timeline>
            <el-timeline-item
              v-for="record in medicalRecords"
              :key="record.id"
              :timestamp="record.time"
              placement="top"
            >
              <el-card shadow="never">
                <p><strong>{{ record.type }}</strong></p>
                <p>{{ record.diagnosis }}</p>
                <p v-if="record.prescription" class="prescription">处方：{{ record.prescription }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span>医嘱</span>
              <el-button type="primary" size="small" @click="handleAddOrder">新增医嘱</el-button>
            </div>
          </template>
          <el-table :data="orders" border>
            <el-table-column prop="createTime" label="开具时间" width="160" />
            <el-table-column prop="type" label="类型" width="100" />
            <el-table-column prop="content" label="医嘱内容" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === '执行中' ? 'success' : 'info'" size="small">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { getElderlyDetail } from '@/api/elderly'
import { getMedicationList, getHealthTrend } from '@/api/health'
import { getPatientRecords } from '@/api/record'
import { getPatientOrders } from '@/api/order'

const route = useRoute()
const router = useRouter()
const loading = ref(false)

const chartRef = ref(null)
let chart = null
const trendType = ref('bp')
const healthTrendData = ref({ dates: [], bp: { high: [], low: [] }, bs: [], hr: [] })

const patientInfo = reactive({
  id: '',
  name: '',
  gender: 1,
  age: 0,
  phone: '',
  address: '',
  diseases: [],
  riskLevel: '',
  allergies: ''
})

const currentMedications = ref([])

const medicalRecords = ref([])

const orders = ref([])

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

const handleAddOrder = () => {
  router.push(`/doctor/order?patientId=${route.params.id}`)
}

const initChart = () => {
  if (!chartRef.value) return
  
  chart = echarts.init(chartRef.value)
  updateChart()
}

const updateChart = () => {
  if (!chart) return
  
  const dates = healthTrendData.value.dates
  
  let option = {}
  
  if (trendType.value === 'bp') {
    option = {
      tooltip: { trigger: 'axis' },
      legend: { data: ['收缩压', '舒张压'] },
      xAxis: { type: 'category', data: dates },
      yAxis: { type: 'value', min: 60, max: 180 },
      series: [
        { name: '收缩压', type: 'line', data: healthTrendData.value.bp.high, smooth: true },
        { name: '舒张压', type: 'line', data: healthTrendData.value.bp.low, smooth: true }
      ]
    }
  } else if (trendType.value === 'bs') {
    option = {
      tooltip: { trigger: 'axis' },
      legend: { data: ['血糖'] },
      xAxis: { type: 'category', data: dates },
      yAxis: { type: 'value', min: 4, max: 12 },
      series: [
        { name: '血糖', type: 'line', data: healthTrendData.value.bs, smooth: true, areaStyle: {} }
      ]
    }
  } else {
    option = {
      tooltip: { trigger: 'axis' },
      legend: { data: ['心率'] },
      xAxis: { type: 'category', data: dates },
      yAxis: { type: 'value', min: 50, max: 120 },
      series: [
        { name: '心率', type: 'line', data: healthTrendData.value.hr, smooth: true }
      ]
    }
  }
  
  chart.setOption(option)
}

const fetchPatientDetail = async () => {
  loading.value = true
  try {
    const res = await getElderlyDetail(route.params.id)
    if (res.data) {
      Object.assign(patientInfo, res.data)
    }
  } catch (error) {
    console.error('获取患者详情失败:', error)
    ElMessage.error('获取患者详情失败')
  } finally {
    loading.value = false
  }
}

const fetchMedications = async () => {
  try {
    const res = await getMedicationList({ elderlyId: route.params.id })
    currentMedications.value = res.data?.records || res.data?.list || res.data || []
  } catch (error) {
    console.error('获取用药记录失败:', error)
  }
}

const fetchMedicalRecords = async () => {
  try {
    const res = await getPatientRecords(route.params.id)
    medicalRecords.value = (res.data || []).map(item => ({
      id: item.id,
      time: item.visitTime,
      type: item.type === 'first' ? '初诊' : item.type === 'followup' ? '复诊' : '会诊',
      diagnosis: item.diagnosis,
      prescription: item.prescription
    }))
  } catch (error) {
    console.error('获取诊疗记录失败:', error)
  }
}

const fetchOrders = async () => {
  try {
    const res = await getPatientOrders(route.params.id)
    orders.value = (res.data || []).map(item => ({
      id: item.id,
      createTime: item.createTime,
      type: item.type === 'medication' ? '药物' : item.type === 'examination' ? '检查' : '生活',
      content: item.content,
      status: item.status === 'active' ? '执行中' : item.status === 'completed' ? '已完成' : '待执行'
    }))
  } catch (error) {
    console.error('获取医嘱失败:', error)
  }
}

const fetchHealthTrend = async () => {
  try {
    const res = await getHealthTrend(route.params.id, { days: 7 })
    if (res.data && res.data.records) {
      const records = res.data.records
      healthTrendData.value.dates = records.map(r => r.recordTime?.split(' ')[0]?.slice(5) || '')
      healthTrendData.value.bp.high = records.map(r => r.bloodPressureHigh || null)
      healthTrendData.value.bp.low = records.map(r => r.bloodPressureLow || null)
      healthTrendData.value.bs = records.map(r => r.bloodSugar || null)
      healthTrendData.value.hr = records.map(r => r.heartRate || null)
      updateChart()
    }
  } catch (error) {
    console.error('获取健康趋势失败:', error)
  }
}

watch(trendType, () => {
  updateChart()
})

onMounted(() => {
  patientInfo.id = route.params.id
  initChart()
  fetchPatientDetail()
  fetchMedications()
  fetchMedicalRecords()
  fetchOrders()
  fetchHealthTrend()
})
</script>

<style lang="scss" scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.mr-1 {
  margin-right: 4px;
}

.med-item {
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
  
  &:last-child {
    border-bottom: none;
  }
  
  .med-name {
    font-weight: 500;
  }
  
  .med-dosage {
    font-size: 12px;
    color: #909399;
    margin-top: 4px;
  }
}

.prescription {
  font-size: 13px;
  color: #409eff;
}
</style>
