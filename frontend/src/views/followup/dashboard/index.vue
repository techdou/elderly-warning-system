<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card blue">
          <div class="stat-icon"><el-icon><User /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.elderlyCount }}</div>
            <div class="stat-title">管辖老年人</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card green">
          <div class="stat-icon"><el-icon><Finished /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.todayTask }}</div>
            <div class="stat-title">今日待随访</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card orange">
          <div class="stat-icon"><el-icon><Bell /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.alertCount }}</div>
            <div class="stat-title">待处理预警</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card purple">
          <div class="stat-icon"><el-icon><Check /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.completedRate }}%</div>
            <div class="stat-title">本月完成率</div>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 今日任务 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <div class="page-card">
          <div class="card-header">
            <h3 class="card-title">今日随访任务</h3>
            <el-button type="primary" link @click="goTaskList">查看全部</el-button>
          </div>
          <el-table :data="todayTasks" stripe max-height="300">
            <el-table-column prop="elderlyName" label="老年人" width="100" />
            <el-table-column prop="taskType" label="任务类型" width="100" />
            <el-table-column prop="planTime" label="计划时间" width="100" />
            <el-table-column label="操作" width="80" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" size="small" @click="goCollect(row.id)">
                  采集
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
      
      <el-col :span="12">
        <div class="page-card">
          <div class="card-header">
            <h3 class="card-title">待处理预警</h3>
            <el-button type="primary" link @click="goAlertList">查看全部</el-button>
          </div>
          <el-table :data="pendingAlerts" stripe max-height="300">
            <el-table-column prop="elderlyName" label="老年人" width="100" />
            <el-table-column prop="alertType" label="预警类型" width="100" />
            <el-table-column prop="riskLevel" label="风险等级" width="80">
              <template #default="{ row }">
                <el-tag :type="getRiskLevelType(row.riskLevel)" size="small">
                  {{ getRiskLevelText(row.riskLevel) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80" fixed="right">
              <template #default="{ row }">
                <el-button type="warning" size="small" @click="goHandle(row.id)">
                  处置
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
    </el-row>
    
    <!-- 工作统计 -->
    <div class="page-card">
      <h3 class="card-title">本月工作统计</h3>
      <div ref="workChartRef" class="chart-container"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { getFollowupDashboardStats } from '@/api/statistics'
import { getFollowupTaskList } from '@/api/followup'
import { getAlertList } from '@/api/alert'

const router = useRouter()
const workChartRef = ref()
let workChart = null
const loading = ref(false)

const statistics = reactive({
  elderlyCount: 0,
  todayTask: 0,
  alertCount: 0,
  completedRate: 0
})

const todayTasks = ref([])

const pendingAlerts = ref([])

const getRiskLevelType = (level) => {
  const types = { low: 'success', medium: 'warning', high: 'danger' }
  return types[level] || 'info'
}

const getRiskLevelText = (level) => {
  const texts = { low: '低', medium: '中', high: '高' }
  return texts[level] || level
}

const goTaskList = () => router.push('/followup/task')
const goAlertList = () => router.push('/followup/alert')
const goCollect = (id) => router.push(`/followup/task/collect/${id}`)
const goHandle = (id) => router.push(`/followup/alert/handle/${id}`)

const initWorkChart = () => {
  workChart = echarts.init(workChartRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['随访次数', '预警处置', '上门服务'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: Array.from({ length: 24 }, (_, i) => `${i + 1}日`)
    },
    yAxis: { type: 'value' },
    series: [
      { name: '随访次数', type: 'bar', data: Array.from({ length: 24 }, () => Math.floor(Math.random() * 10) + 5) },
      { name: '预警处置', type: 'bar', data: Array.from({ length: 24 }, () => Math.floor(Math.random() * 5)) },
      { name: '上门服务', type: 'bar', data: Array.from({ length: 24 }, () => Math.floor(Math.random() * 3)) }
    ]
  }
  workChart.setOption(option)
}

const fetchDashboardData = async () => {
  loading.value = true
  try {
    // 获取统计数据
    const statsRes = await getFollowupDashboardStats()
    if (statsRes.data) {
      statistics.elderlyCount = statsRes.data.elderlyCount || 0
      statistics.todayTask = statsRes.data.todayTask || 0
      statistics.alertCount = statsRes.data.alertCount || 0
      statistics.completedRate = statsRes.data.completedRate || 0
    }
    
    // 获取今日任务
    const today = new Date().toISOString().split('T')[0]
    const taskRes = await getFollowupTaskList({ planDate: today, status: 0, size: 5 })
    todayTasks.value = (taskRes.data?.list || []).map(item => ({
      id: item.id,
      elderlyName: item.elderlyName,
      taskType: item.taskType === 'regular' ? '定期随访' : 
                item.taskType === 'medication' ? '用药随访' : 
                item.taskType === 'assessment' ? '健康评估' : item.taskType,
      planTime: item.planTime
    }))
    
    // 获取待处理预警
    const alertRes = await getAlertList({ status: 0, size: 5 })
    pendingAlerts.value = (alertRes.data?.list || []).map(item => ({
      id: item.id,
      elderlyName: item.elderlyName,
      alertType: item.alertType === 'blood_pressure' ? '血压异常' : 
                 item.alertType === 'blood_sugar' ? '血糖异常' : 
                 item.alertType === 'medication' ? '漏服药物' : item.alertType,
      riskLevel: item.riskLevel
    }))
  } catch (error) {
    console.error('获取首页数据失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  initWorkChart()
  fetchDashboardData()
  window.addEventListener('resize', () => workChart?.resize())
})

onUnmounted(() => {
  workChart?.dispose()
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
    
    .chart-container { height: 300px; }
  }
}
</style>
