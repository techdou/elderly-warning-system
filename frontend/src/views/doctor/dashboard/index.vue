<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card blue">
          <div class="stat-icon"><el-icon><User /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.patientCount }}</div>
            <div class="stat-title">关注患者</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card orange">
          <div class="stat-icon"><el-icon><Bell /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.highRiskCount }}</div>
            <div class="stat-title">高风险预警</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card green">
          <div class="stat-icon"><el-icon><ChatDotRound /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.consultCount }}</div>
            <div class="stat-title">待处理问诊</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card purple">
          <div class="stat-icon"><el-icon><Document /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.todayOrder }}</div>
            <div class="stat-title">今日医嘱</div>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 高风险患者列表 -->
    <div class="page-card">
      <div class="card-header">
        <h3 class="card-title">高风险患者</h3>
        <el-button type="primary" link @click="goAlertList">查看全部</el-button>
      </div>
      <el-table :data="highRiskPatients" stripe>
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="age" label="年龄" width="80" />
        <el-table-column prop="diseases" label="慢性病" width="150" />
        <el-table-column prop="alertType" label="预警类型" width="120" />
        <el-table-column prop="riskDesc" label="风险描述" />
        <el-table-column prop="createTime" label="预警时间" width="150" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="goPatientDetail(row.id)">
              查看
            </el-button>
            <el-button type="warning" size="small" @click="goHandle(row.alertId)">
              处理
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <!-- 待处理问诊 -->
    <div class="page-card">
      <div class="card-header">
        <h3 class="card-title">待处理问诊</h3>
        <el-button type="primary" link @click="goConsultList">查看全部</el-button>
      </div>
      <el-table :data="pendingConsults" stripe>
        <el-table-column prop="patientName" label="患者姓名" width="100" />
        <el-table-column prop="consultType" label="问诊类型" width="100" />
        <el-table-column prop="chiefComplaint" label="主诉" />
        <el-table-column prop="applyTime" label="申请时间" width="150" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="goConsultDetail(row.id)">
              接诊
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <!-- 数据分析 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <div class="page-card">
          <h3 class="card-title">本周工作量</h3>
          <div ref="workloadChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="page-card">
          <h3 class="card-title">患者病情分布</h3>
          <div ref="diseaseChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { getDoctorDashboardStats } from '@/api/statistics'
import { getAlertList } from '@/api/alert'
import { getConsultationList } from '@/api/consultation'

const router = useRouter()
const workloadChartRef = ref()
const diseaseChartRef = ref()
let workloadChart = null
let diseaseChart = null
const loading = ref(false)

const statistics = reactive({
  patientCount: 0,
  highRiskCount: 0,
  consultCount: 0,
  todayOrder: 0
})

const highRiskPatients = ref([])

const pendingConsults = ref([])

const goAlertList = () => router.push('/doctor/alert')
const goConsultList = () => router.push('/doctor/consultation')
const goPatientDetail = (id) => router.push(`/doctor/patient/${id}`)
const goHandle = (id) => router.push(`/doctor/alert/handle/${id}`)
const goConsultDetail = (id) => router.push(`/doctor/consultation/${id}`)

const initCharts = () => {
  // 工作量图表
  workloadChart = echarts.init(workloadChartRef.value)
  workloadChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['问诊', '预警处理', '医嘱'] },
    xAxis: { type: 'category', data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'] },
    yAxis: { type: 'value' },
    series: [
      { name: '问诊', type: 'bar', data: [8, 12, 10, 15, 9, 5, 3] },
      { name: '预警处理', type: 'bar', data: [5, 8, 6, 10, 7, 3, 2] },
      { name: '医嘱', type: 'bar', data: [10, 15, 12, 18, 14, 6, 4] }
    ]
  })
  
  // 病情分布图表
  diseaseChart = echarts.init(diseaseChartRef.value)
  diseaseChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', left: 'left' },
    series: [{
      type: 'pie',
      radius: '60%',
      data: [
        { value: 45, name: '高血压' },
        { value: 35, name: '糖尿病' },
        { value: 28, name: '心血管病' },
        { value: 22, name: '慢性呼吸病' },
        { value: 26, name: '其他' }
      ]
    }]
  })
}

const fetchDashboardData = async () => {
  loading.value = true
  try {
    // 获取统计数据
    const statsRes = await getDoctorDashboardStats()
    if (statsRes.data) {
      statistics.patientCount = statsRes.data.patientCount || 0
      statistics.highRiskCount = statsRes.data.highRiskCount || 0
      statistics.consultCount = statsRes.data.consultCount || 0
      statistics.todayOrder = statsRes.data.todayOrder || 0
    }
    
    // 获取高风险患者
    const alertRes = await getAlertList({ riskLevel: 'high', status: 0, size: 5 })
    highRiskPatients.value = (alertRes.data?.list || []).map(item => ({
      id: item.elderlyId,
      alertId: item.id,
      name: item.elderlyName,
      age: item.elderlyAge || '-',
      diseases: (item.diseases || []).join('、'),
      alertType: item.alertType === 'blood_pressure' ? '血压危急' : 
                 item.alertType === 'blood_sugar' ? '血糖异常' : 
                 item.alertType === 'heart_rate' ? '心率异常' : item.alertType,
      riskDesc: item.title || item.description,
      createTime: item.alertTime
    }))
    
    // 获取待处理问诊（0-待接诊）
    const consultRes = await getConsultationList({ status: 0, size: 5 })
    pendingConsults.value = (consultRes.data?.list || []).map(item => ({
      id: item.id,
      patientName: item.patientName,
      consultType: item.consultType || '图文问诊',
      chiefComplaint: item.subject || item.description,
      applyTime: item.createTime
    }))
  } catch (error) {
    console.error('获取首页数据失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  initCharts()
  fetchDashboardData()
  window.addEventListener('resize', () => {
    workloadChart?.resize()
    diseaseChart?.resize()
  })
})

onUnmounted(() => {
  workloadChart?.dispose()
  diseaseChart?.dispose()
})
</script>

<style lang="scss" scoped>
.dashboard {
  .stat-row { margin-bottom: 20px; }
  
  .stat-card {
    display: flex;
    align-items: center;
    padding: 20px;
    border-radius: 8px;
    border: 1px solid #e4e7ed;
    
    &.blue { 
      background: #f0f7ff; 
      border-color: #d9ecff;
      .stat-icon { color: #409eff; }
    }
    &.green { 
      background: #f0f9eb; 
      border-color: #e1f3d8;
      .stat-icon { color: #67c23a; }
    }
    &.orange { 
      background: #fdf6ec; 
      border-color: #faecd8;
      .stat-icon { color: #e6a23c; }
    }
    &.purple { 
      background: #f5f0ff; 
      border-color: #e9e0f7;
      .stat-icon { color: #9b59b6; }
    }
    
    .stat-icon { font-size: 48px; margin-right: 20px; }
    .stat-info {
      .stat-value { font-size: 32px; font-weight: bold; color: #303133; }
      .stat-title { font-size: 14px; color: #606266; margin-top: 5px; }
    }
  }
  
  .page-card {
    background-color: #fff;
    border-radius: 8px;
    padding: 20px;
    margin-bottom: 20px;
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 15px;
    }
    
    .card-title {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin: 0;
    }
    
    .chart-container { height: 280px; }
  }
}
</style>
