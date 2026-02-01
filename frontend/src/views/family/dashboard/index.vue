<template>
  <div class="dashboard">
    <!-- 老年人选择 -->
    <div class="page-card">
      <div class="elderly-selector">
        <span class="label">当前关注：</span>
        <el-select v-model="currentElderlyId" placeholder="请选择老年人" @change="handleElderlyChange">
          <el-option
            v-for="item in elderlyList"
            :key="item.id"
            :label="item.name"
            :value="item.id"
          />
        </el-select>
      </div>
    </div>
    
    <!-- 健康概况 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="health-card">
          <div class="health-icon blood-pressure">
            <el-icon><Odometer /></el-icon>
          </div>
          <div class="health-info">
            <div class="health-label">血压</div>
            <div class="health-value">{{ latestHealth.bloodPressure || '--' }}</div>
            <div class="health-unit">mmHg</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="health-card">
          <div class="health-icon blood-sugar">
            <el-icon><Sugar /></el-icon>
          </div>
          <div class="health-info">
            <div class="health-label">血糖</div>
            <div class="health-value">{{ latestHealth.bloodSugar || '--' }}</div>
            <div class="health-unit">mmol/L</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="health-card">
          <div class="health-icon heart-rate">
            <el-icon><Timer /></el-icon>
          </div>
          <div class="health-info">
            <div class="health-label">心率</div>
            <div class="health-value">{{ latestHealth.heartRate || '--' }}</div>
            <div class="health-unit">次/分</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="health-card">
          <div class="health-icon record-time">
            <el-icon><Clock /></el-icon>
          </div>
          <div class="health-info">
            <div class="health-label">记录时间</div>
            <div class="health-value small">{{ latestHealth.recordTime || '--' }}</div>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 快捷操作 -->
    <div class="page-card">
      <h3 class="card-title">快捷操作</h3>
      <div class="quick-actions">
        <div class="action-item" @click="goRecord">
          <el-icon><Edit /></el-icon>
          <span>健康填报</span>
        </div>
        <div class="action-item" @click="goTrend">
          <el-icon><TrendCharts /></el-icon>
          <span>健康趋势</span>
        </div>
        <div class="action-item" @click="goAlert">
          <el-icon><Bell /></el-icon>
          <span>预警消息</span>
          <el-badge v-if="alertCount > 0" :value="alertCount" class="action-badge" />
        </div>
        <div class="action-item" @click="goFollowup">
          <el-icon><Notebook /></el-icon>
          <span>随访记录</span>
        </div>
      </div>
    </div>
    
    <!-- 健康趋势图 -->
    <div class="page-card">
      <h3 class="card-title">近7天血压趋势</h3>
      <div ref="trendChartRef" class="chart-container"></div>
    </div>
    
    <!-- 最近预警 -->
    <div class="page-card">
      <div class="card-header">
        <h3 class="card-title">最近预警</h3>
        <el-button type="primary" link @click="goAlert">查看全部</el-button>
      </div>
      <el-empty v-if="recentAlerts.length === 0" description="暂无预警消息" />
      <div v-else class="alert-list">
        <div
          v-for="alert in recentAlerts"
          :key="alert.id"
          class="alert-item"
          :class="alert.riskLevel"
        >
          <div class="alert-info">
            <span class="alert-type">{{ alert.alertType }}</span>
            <span class="alert-desc">{{ alert.description }}</span>
          </div>
          <div class="alert-time">{{ alert.createTime }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { getFamilyElderlyList } from '@/api/elderly'
import { getLatestHealth, getHealthTrend } from '@/api/health'
import { getAlertList } from '@/api/alert'

const router = useRouter()
const trendChartRef = ref()
let trendChart = null
const loading = ref(false)

const currentElderlyId = ref(null)
const alertCount = ref(0)

const elderlyList = ref([])

const latestHealth = reactive({
  bloodPressure: '--',
  bloodSugar: '--',
  heartRate: '--',
  recordTime: '--'
})

const recentAlerts = ref([])
const healthTrendData = ref({ dates: [], highBP: [], lowBP: [] })

const handleElderlyChange = async (id) => {
  await fetchLatestHealth(id)
  await fetchRecentAlerts(id)
  await fetchHealthTrend(id)
}

const goRecord = () => router.push('/family/health/record')
const goTrend = () => router.push('/family/health/trend')
const goAlert = () => router.push('/family/alert')
const goFollowup = () => router.push('/family/followup')

const initTrendChart = () => {
  trendChart = echarts.init(trendChartRef.value)
  updateChart()
}

const updateChart = () => {
  if (!trendChart) return
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['收缩压', '舒张压'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: healthTrendData.value.dates
    },
    yAxis: {
      type: 'value',
      min: 60,
      max: 160,
      axisLabel: { formatter: '{value} mmHg' }
    },
    series: [
      {
        name: '收缩压',
        type: 'line',
        data: healthTrendData.value.highBP,
        markLine: {
          data: [{ yAxis: 140, name: '高压警戒线' }],
          lineStyle: { color: '#f56c6c' }
        }
      },
      {
        name: '舒张压',
        type: 'line',
        data: healthTrendData.value.lowBP,
        markLine: {
          data: [{ yAxis: 90, name: '低压警戒线' }],
          lineStyle: { color: '#e6a23c' }
        }
      }
    ]
  }
  trendChart.setOption(option)
}

const handleResize = () => {
  trendChart?.resize()
}

const fetchElderlyList = async () => {
  try {
    const res = await getFamilyElderlyList()
    elderlyList.value = res.data || []
    if (elderlyList.value.length > 0 && !currentElderlyId.value) {
      currentElderlyId.value = elderlyList.value[0].id
      await handleElderlyChange(currentElderlyId.value)
    }
  } catch (error) {
    console.error('获取老年人列表失败:', error)
  }
}

const fetchLatestHealth = async (elderlyId) => {
  try {
    const res = await getLatestHealth(elderlyId)
    if (res.data) {
      const data = res.data
      latestHealth.bloodPressure = data.bloodPressureHigh && data.bloodPressureLow 
        ? `${data.bloodPressureHigh}/${data.bloodPressureLow}` : '--'
      latestHealth.bloodSugar = data.bloodSugar || '--'
      latestHealth.heartRate = data.heartRate || '--'
      latestHealth.recordTime = data.recordTime || '--'
    }
  } catch (error) {
    console.error('获取最新健康数据失败:', error)
  }
}

const fetchRecentAlerts = async (elderlyId) => {
  try {
    const res = await getAlertList({ elderlyId, size: 3 })
    recentAlerts.value = (res.data?.records || res.data?.list || []).map(item => ({
      id: item.id,
      alertType: item.alertType === 'blood_pressure' ? '血压异常' : 
                 item.alertType === 'blood_sugar' ? '血糖异常' : 
                 item.alertType === 'medication' ? '用药提醒' : item.alertType,
      description: item.title || item.description,
      riskLevel: item.riskLevel,
      createTime: item.alertTime
    }))
    alertCount.value = res.data?.total || recentAlerts.value.length
  } catch (error) {
    console.error('获取预警列表失败:', error)
  }
}

const fetchHealthTrend = async (elderlyId) => {
  try {
    const res = await getHealthTrend(elderlyId, { days: 7 })
    if (res.data && res.data.records) {
      const records = res.data.records
      healthTrendData.value.dates = records.map(r => r.recordTime?.split(' ')[0]?.slice(5) || '')
      healthTrendData.value.highBP = records.map(r => r.bloodPressureHigh || null)
      healthTrendData.value.lowBP = records.map(r => r.bloodPressureLow || null)
      updateChart()
    }
  } catch (error) {
    console.error('获取健康趋势失败:', error)
  }
}

onMounted(() => {
  initTrendChart()
  fetchElderlyList()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
})
</script>

<style lang="scss" scoped>
.dashboard {
  .page-card {
    background-color: #fff;
    border-radius: 8px;
    padding: 20px;
    margin-bottom: 20px;
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    
    .card-title {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin: 0 0 15px 0;
    }
  }
  
  .elderly-selector {
    display: flex;
    align-items: center;
    
    .label {
      margin-right: 10px;
      color: #606266;
    }
  }
  
  .stat-row {
    margin-bottom: 20px;
  }
  
  .health-card {
    display: flex;
    align-items: center;
    background-color: #fff;
    border-radius: 8px;
    padding: 20px;
    
    .health-icon {
      width: 60px;
      height: 60px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 28px;
      margin-right: 15px;
      
      &.blood-pressure { background-color: #fef0f0; color: #f56c6c; }
      &.blood-sugar { background-color: #fdf6ec; color: #e6a23c; }
      &.heart-rate { background-color: #f0f9eb; color: #67c23a; }
      &.record-time { background-color: #ecf5ff; color: #409eff; }
    }
    
    .health-info {
      .health-label {
        font-size: 14px;
        color: #909399;
      }
      
      .health-value {
        font-size: 24px;
        font-weight: bold;
        color: #303133;
        
        &.small {
          font-size: 14px;
        }
      }
      
      .health-unit {
        font-size: 12px;
        color: #909399;
      }
    }
  }
  
  .quick-actions {
    display: flex;
    gap: 20px;
    
    .action-item {
      flex: 1;
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 20px;
      background-color: #f5f7fa;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s;
      position: relative;
      
      &:hover {
        background-color: #ecf5ff;
        color: #409eff;
      }
      
      .el-icon {
        font-size: 32px;
        margin-bottom: 10px;
      }
      
      .action-badge {
        position: absolute;
        top: 10px;
        right: 30%;
      }
    }
  }
  
  .chart-container {
    height: 300px;
  }
  
  .alert-list {
    .alert-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 12px;
      border-left: 3px solid;
      background-color: #f5f7fa;
      margin-bottom: 10px;
      border-radius: 0 4px 4px 0;
      
      &.low { border-color: #67c23a; }
      &.medium { border-color: #e6a23c; }
      &.high { border-color: #f56c6c; }
      &.info { border-color: #909399; }
      
      .alert-info {
        .alert-type {
          font-weight: 600;
          margin-right: 10px;
        }
        
        .alert-desc {
          color: #606266;
        }
      }
      
      .alert-time {
        color: #909399;
        font-size: 12px;
      }
    }
  }
}
</style>
