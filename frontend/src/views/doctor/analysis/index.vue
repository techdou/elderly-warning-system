<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <span>数据分析</span>
      </template>

      <!-- 时间筛选 -->
      <div class="filter-bar">
        <el-radio-group v-model="timeRange" @change="handleTimeChange">
          <el-radio-button label="week">近一周</el-radio-button>
          <el-radio-button label="month">近一月</el-radio-button>
          <el-radio-button label="quarter">近三月</el-radio-button>
          <el-radio-button label="year">近一年</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 统计卡片 -->
      <el-row :gutter="16" class="stat-row">
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon patient"><el-icon><User /></el-icon></div>
            <div class="stat-info">
              <div class="value">{{ stats.totalPatients }}</div>
              <div class="label">管理患者总数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon consultation"><el-icon><ChatDotRound /></el-icon></div>
            <div class="stat-info">
              <div class="value">{{ stats.consultations }}</div>
              <div class="label">问诊次数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon alert"><el-icon><Bell /></el-icon></div>
            <div class="stat-info">
              <div class="value">{{ stats.alerts }}</div>
              <div class="label">处理预警</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon order"><el-icon><Document /></el-icon></div>
            <div class="stat-info">
              <div class="value">{{ stats.orders }}</div>
              <div class="label">开具医嘱</div>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <!-- 工作量趋势 -->
        <el-col :span="12">
          <el-card shadow="never">
            <template #header>工作量趋势</template>
            <div ref="workloadChartRef" style="height: 300px;"></div>
          </el-card>
        </el-col>

        <!-- 患者风险分布 -->
        <el-col :span="12">
          <el-card shadow="never">
            <template #header>患者风险分布</template>
            <div ref="riskChartRef" style="height: 300px;"></div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px;">
        <!-- 疾病类型分布 -->
        <el-col :span="12">
          <el-card shadow="never">
            <template #header>疾病类型分布</template>
            <div ref="diseaseChartRef" style="height: 300px;"></div>
          </el-card>
        </el-col>

        <!-- 预警类型统计 -->
        <el-col :span="12">
          <el-card shadow="never">
            <template #header>预警类型统计</template>
            <div ref="alertTypeChartRef" style="height: 300px;"></div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import * as echarts from 'echarts'
import { User, ChatDotRound, Bell, Document } from '@element-plus/icons-vue'
import { getDoctorDashboardStats } from '@/api/statistics'

const timeRange = ref('month')
const loading = ref(false)
const stats = reactive({
  totalPatients: 0,
  consultations: 0,
  alerts: 0,
  orders: 0
})

const workloadChartRef = ref(null)
const riskChartRef = ref(null)
const diseaseChartRef = ref(null)
const alertTypeChartRef = ref(null)

let workloadChart = null
let riskChart = null
let diseaseChart = null
let alertTypeChart = null

const handleTimeChange = () => {
  initCharts()
}

const initCharts = () => {
  // 工作量趋势图
  if (workloadChartRef.value) {
    workloadChart = echarts.init(workloadChartRef.value)
    workloadChart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['问诊', '预警处理', '医嘱'] },
      xAxis: {
        type: 'category',
        data: ['1月1日', '1月5日', '1月10日', '1月15日', '1月20日', '1月24日']
      },
      yAxis: { type: 'value' },
      series: [
        { name: '问诊', type: 'line', data: [5, 8, 6, 10, 7, 9], smooth: true },
        { name: '预警处理', type: 'line', data: [3, 5, 4, 6, 4, 5], smooth: true },
        { name: '医嘱', type: 'line', data: [8, 12, 10, 15, 11, 13], smooth: true }
      ]
    })
  }

  // 风险分布图
  if (riskChartRef.value) {
    riskChart = echarts.init(riskChartRef.value)
    riskChart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: 0 },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        data: [
          { value: 25, name: '高风险', itemStyle: { color: '#f56c6c' } },
          { value: 48, name: '中风险', itemStyle: { color: '#e6a23c' } },
          { value: 83, name: '低风险', itemStyle: { color: '#67c23a' } }
        ]
      }]
    })
  }

  // 疾病类型分布
  if (diseaseChartRef.value) {
    diseaseChart = echarts.init(diseaseChartRef.value)
    diseaseChart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      xAxis: { type: 'category', data: ['高血压', '糖尿病', '冠心病', '慢阻肺', '脑血管病', '其他'] },
      yAxis: { type: 'value' },
      series: [{
        type: 'bar',
        data: [
          { value: 85, itemStyle: { color: '#409eff' } },
          { value: 62, itemStyle: { color: '#67c23a' } },
          { value: 45, itemStyle: { color: '#e6a23c' } },
          { value: 28, itemStyle: { color: '#f56c6c' } },
          { value: 22, itemStyle: { color: '#909399' } },
          { value: 15, itemStyle: { color: '#c0c4cc' } }
        ]
      }]
    })
  }

  // 预警类型统计
  if (alertTypeChartRef.value) {
    alertTypeChart = echarts.init(alertTypeChartRef.value)
    alertTypeChart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: 0 },
      series: [{
        type: 'pie',
        radius: '60%',
        data: [
          { value: 42, name: '血压异常' },
          { value: 35, name: '血糖异常' },
          { value: 18, name: '心率异常' },
          { value: 12, name: '体温异常' },
          { value: 8, name: '其他' }
        ]
      }]
    })
  }
}

const fetchStats = async () => {
  loading.value = true
  try {
    const res = await getDoctorDashboardStats({ timeRange: timeRange.value })
    if (res.data) {
      stats.totalPatients = res.data.patientCount || res.data.totalPatients || 0
      stats.consultations = res.data.consultCount || res.data.consultations || 0
      stats.alerts = res.data.alertCount || res.data.alerts || 0
      stats.orders = res.data.orderCount || res.data.orders || 0
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchStats()
  initCharts()
})
</script>

<style lang="scss" scoped>
.filter-bar {
  margin-bottom: 20px;
}

.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  
  .stat-icon {
    width: 60px;
    height: 60px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 28px;
    margin-right: 16px;
    
    &.patient {
      background: #ecf5ff;
      color: #409eff;
    }
    
    &.consultation {
      background: #f0f9eb;
      color: #67c23a;
    }
    
    &.alert {
      background: #fef0f0;
      color: #f56c6c;
    }
    
    &.order {
      background: #fdf6ec;
      color: #e6a23c;
    }
  }
  
  .stat-info {
    .value {
      font-size: 28px;
      font-weight: bold;
      color: #303133;
    }
    
    .label {
      font-size: 14px;
      color: #909399;
      margin-top: 4px;
    }
  }
}
</style>
