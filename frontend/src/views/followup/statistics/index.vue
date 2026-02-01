<template>
  <div class="work-statistics">
    <!-- 统计概览 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card blue">
          <div class="stat-value">{{ statistics.totalFollowup }}</div>
          <div class="stat-title">本月随访次数</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card green">
          <div class="stat-value">{{ statistics.completedTask }}</div>
          <div class="stat-title">已完成任务</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card orange">
          <div class="stat-value">{{ statistics.alertHandle }}</div>
          <div class="stat-title">预警处置数</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card purple">
          <div class="stat-value">{{ statistics.homeService }}</div>
          <div class="stat-title">上门服务次数</div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 图表区域 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <div class="page-card">
          <h3>随访趋势</h3>
          <div ref="trendChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="page-card">
          <h3>任务完成情况</h3>
          <div ref="taskChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>
    
    <el-row :gutter="20">
      <el-col :span="12">
        <div class="page-card">
          <h3>预警处置统计</h3>
          <div ref="alertChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="page-card">
          <h3>工作量排名</h3>
          <el-table :data="workloadRank" stripe>
            <el-table-column type="index" label="排名" width="60" />
            <el-table-column prop="name" label="网格员" />
            <el-table-column prop="followupCount" label="随访次数" width="100" />
            <el-table-column prop="alertCount" label="预警处置" width="100" />
            <el-table-column prop="totalScore" label="综合评分" width="100">
              <template #default="{ row }">
                <el-rate v-model="row.totalScore" disabled :max="5" />
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { getWorkStatistics } from '@/api/followup'

const trendChartRef = ref()
const taskChartRef = ref()
const alertChartRef = ref()
let trendChart = null
let taskChart = null
let alertChart = null
const loading = ref(false)

const statistics = reactive({
  totalFollowup: 0,
  completedTask: 0,
  alertHandle: 0,
  homeService: 0
})

const workloadRank = ref([])

const initCharts = () => {
  // 随访趋势图
  trendChart = echarts.init(trendChartRef.value)
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: Array.from({ length: 24 }, (_, i) => `${i + 1}日`) },
    yAxis: { type: 'value' },
    series: [{
      name: '随访次数',
      type: 'line',
      smooth: true,
      areaStyle: { opacity: 0.3 },
      data: Array.from({ length: 24 }, () => Math.floor(Math.random() * 10) + 3)
    }]
  })
  
  // 任务完成情况
  taskChart = echarts.init(taskChartRef.value)
  taskChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', left: 'left' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      data: [
        { value: 142, name: '已完成' },
        { value: 8, name: '执行中' },
        { value: 6, name: '待执行' }
      ]
    }]
  })
  
  // 预警处置统计
  alertChart = echarts.init(alertChartRef.value)
  alertChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['高风险', '中风险', '低风险'] },
    xAxis: { type: 'category', data: ['第1周', '第2周', '第3周', '第4周'] },
    yAxis: { type: 'value' },
    series: [
      { name: '高风险', type: 'bar', stack: 'total', data: [2, 3, 1, 2], itemStyle: { color: '#f56c6c' } },
      { name: '中风险', type: 'bar', stack: 'total', data: [5, 6, 4, 5], itemStyle: { color: '#e6a23c' } },
      { name: '低风险', type: 'bar', stack: 'total', data: [8, 7, 9, 6], itemStyle: { color: '#67c23a' } }
    ]
  })
}

const handleResize = () => {
  trendChart?.resize()
  taskChart?.resize()
  alertChart?.resize()
}

const fetchStatistics = async () => {
  loading.value = true
  try {
    const res = await getWorkStatistics()
    if (res.data) {
      statistics.totalFollowup = res.data.totalFollowup || 0
      statistics.completedTask = res.data.completedTask || 0
      statistics.alertHandle = res.data.alertHandle || 0
      statistics.homeService = res.data.homeService || 0
      
      if (res.data.workloadRank) {
        workloadRank.value = res.data.workloadRank
      }
      
      // 更新图表数据
      if (res.data.trendData && trendChart) {
        trendChart.setOption({
          xAxis: { data: res.data.trendData.dates || [] },
          series: [{ data: res.data.trendData.values || [] }]
        })
      }
      
      if (res.data.taskData && taskChart) {
        taskChart.setOption({
          series: [{ data: res.data.taskData }]
        })
      }
      
      if (res.data.alertData && alertChart) {
        alertChart.setOption({
          series: res.data.alertData
        })
      }
    }
  } catch (error) {
    console.error('获取工作统计失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  initCharts()
  fetchStatistics()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  taskChart?.dispose()
  alertChart?.dispose()
})
</script>

<style lang="scss" scoped>
.work-statistics {
  .stat-row { margin-bottom: 20px; }
  
  .stat-card {
    padding: 25px;
    border-radius: 8px;
    text-align: center;
    border: 1px solid #e4e7ed;
    
    &.blue { background: #f0f7ff; border-color: #d9ecff; }
    &.green { background: #f0f9eb; border-color: #e1f3d8; }
    &.orange { background: #fdf6ec; border-color: #faecd8; }
    &.purple { background: #f5f0ff; border-color: #e9e0f7; }
    
    .stat-value { font-size: 36px; font-weight: bold; color: #303133; }
    .stat-title { font-size: 14px; margin-top: 8px; color: #606266; }
  }
  
  .page-card {
    background-color: #fff;
    border-radius: 8px;
    padding: 20px;
    margin-bottom: 20px;
    
    h3 { margin: 0 0 15px 0; font-size: 16px; }
    
    .chart-container { height: 280px; }
  }
}
</style>
