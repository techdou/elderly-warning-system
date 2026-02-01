<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card blue">
          <div class="stat-icon">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.elderlyCount }}</div>
            <div class="stat-title">老年人总数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card green">
          <div class="stat-icon">
            <el-icon><UserFilled /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.workerCount }}</div>
            <div class="stat-title">随访人员数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card orange">
          <div class="stat-icon">
            <el-icon><Bell /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.alertCount }}</div>
            <div class="stat-title">待处理预警</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card purple">
          <div class="stat-icon">
            <el-icon><Finished /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.taskCount }}</div>
            <div class="stat-title">今日随访任务</div>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 图表区域 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <div class="page-card">
          <h3 class="card-title">预警趋势</h3>
          <div ref="alertChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="page-card">
          <h3 class="card-title">慢性病分布</h3>
          <div ref="diseaseChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 最新预警 -->
    <div class="page-card">
      <div class="card-header">
        <h3 class="card-title">最新预警</h3>
        <el-button type="primary" link @click="goAlertList">查看更多</el-button>
      </div>
      <el-table :data="recentAlerts" stripe>
        <el-table-column prop="elderlyName" label="老年人姓名" width="120" />
        <el-table-column prop="alertType" label="预警类型" width="120" />
        <el-table-column prop="riskLevel" label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag :type="getRiskLevelType(row.riskLevel)">
              {{ getRiskLevelText(row.riskLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="预警描述" />
        <el-table-column prop="createTime" label="预警时间" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { getAdminDashboardStats } from '@/api/statistics'
import { getAlertList } from '@/api/alert'

const router = useRouter()

const alertChartRef = ref()
const diseaseChartRef = ref()
let alertChart = null
let diseaseChart = null
const loading = ref(false)

const statistics = reactive({
  elderlyCount: 0,
  workerCount: 0,
  alertCount: 0,
  taskCount: 0
})

const recentAlerts = ref([])

const getRiskLevelType = (level) => {
  const types = { low: 'success', medium: 'warning', high: 'danger' }
  return types[level] || 'info'
}

const getRiskLevelText = (level) => {
  const texts = { low: '低风险', medium: '中风险', high: '高风险' }
  return texts[level] || level
}

const getStatusType = (status) => {
  const types = { pending: 'danger', processing: 'warning', completed: 'success' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { pending: '待处理', processing: '处理中', completed: '已完成' }
  return texts[status] || status
}

const goAlertList = () => {
  router.push('/admin/alert-monitor')
}

const initAlertChart = () => {
  alertChart = echarts.init(alertChartRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['高风险', '中风险', '低风险'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月']
    },
    yAxis: { type: 'value' },
    series: [
      { name: '高风险', type: 'line', data: [12, 15, 8, 20, 18, 14, 23], itemStyle: { color: '#f56c6c' } },
      { name: '中风险', type: 'line', data: [35, 42, 38, 45, 50, 48, 55], itemStyle: { color: '#e6a23c' } },
      { name: '低风险', type: 'line', data: [80, 75, 90, 85, 92, 88, 95], itemStyle: { color: '#67c23a' } }
    ]
  }
  alertChart.setOption(option)
}

const initDiseaseChart = () => {
  diseaseChart = echarts.init(diseaseChartRef.value)
  const option = {
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'vertical', left: 'left' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: false, position: 'center' },
      emphasis: {
        label: { show: true, fontSize: 20, fontWeight: 'bold' }
      },
      labelLine: { show: false },
      data: [
        { value: 435, name: '高血压' },
        { value: 310, name: '糖尿病' },
        { value: 234, name: '心血管疾病' },
        { value: 155, name: '慢性呼吸疾病' },
        { value: 122, name: '其他' }
      ]
    }]
  }
  diseaseChart.setOption(option)
}

const handleResize = () => {
  alertChart?.resize()
  diseaseChart?.resize()
}

const fetchDashboardData = async () => {
  loading.value = true
  try {
    // 获取统计数据
    const statsRes = await getAdminDashboardStats()
    if (statsRes.data) {
      statistics.elderlyCount = statsRes.data.elderlyCount || 0
      statistics.workerCount = statsRes.data.workerCount || 0
      statistics.alertCount = statsRes.data.alertCount || 0
      statistics.taskCount = statsRes.data.taskCount || 0
    }
    
    // 获取最新预警
    const alertRes = await getAlertList({ size: 5 })
    recentAlerts.value = (alertRes.data?.list || []).map(item => ({
      id: item.id,
      elderlyName: item.elderlyName,
      alertType: item.alertType === 'blood_pressure' ? '血压异常' : 
                 item.alertType === 'blood_sugar' ? '血糖异常' : 
                 item.alertType === 'heart_rate' ? '心率异常' : item.alertType,
      riskLevel: item.riskLevel,
      description: item.title || item.description,
      createTime: item.alertTime,
      status: item.status === 0 ? 'pending' : item.status === 1 ? 'processing' : 'completed'
    }))
  } catch (error) {
    console.error('获取首页数据失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  initAlertChart()
  initDiseaseChart()
  fetchDashboardData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  alertChart?.dispose()
  diseaseChart?.dispose()
})
</script>

<style lang="scss" scoped>
.dashboard {
  .stat-row {
    margin-bottom: 20px;
  }
  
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
    
    .stat-icon {
      font-size: 48px;
      margin-right: 20px;
    }
    
    .stat-info {
      .stat-value {
        font-size: 32px;
        font-weight: bold;
        color: #303133;
      }
      
      .stat-title {
        font-size: 14px;
        color: #606266;
        margin-top: 5px;
      }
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
      margin: 0 0 15px 0;
    }
    
    .chart-container {
      height: 300px;
    }
  }
}
</style>
