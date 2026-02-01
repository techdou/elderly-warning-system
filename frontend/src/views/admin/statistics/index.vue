<template>
  <div class="system-statistics">
    <!-- 时间筛选 -->
    <div class="page-card filter-card">
      <el-radio-group v-model="timeRange" @change="loadData">
        <el-radio-button value="week">本周</el-radio-button>
        <el-radio-button value="month">本月</el-radio-button>
        <el-radio-button value="quarter">本季度</el-radio-button>
        <el-radio-button value="year">本年</el-radio-button>
      </el-radio-group>
    </div>
    
    <!-- 核心指标 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="4">
        <div class="stat-card">
          <div class="stat-icon"><el-icon><User /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ coreStats.elderlyCount }}</div>
            <div class="stat-title">老年人总数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-card">
          <div class="stat-icon"><el-icon><UserFilled /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ coreStats.workerCount }}</div>
            <div class="stat-title">网格员数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-card">
          <div class="stat-icon"><el-icon><Finished /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ coreStats.followupCount }}</div>
            <div class="stat-title">随访次数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-card">
          <div class="stat-icon"><el-icon><Bell /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ coreStats.alertCount }}</div>
            <div class="stat-title">预警事件</div>
          </div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-card">
          <div class="stat-icon"><el-icon><Check /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ coreStats.handleRate }}%</div>
            <div class="stat-title">处理率</div>
          </div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-card">
          <div class="stat-icon"><el-icon><ChatDotRound /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ coreStats.consultCount }}</div>
            <div class="stat-title">问诊次数</div>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 图表 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <div class="page-card">
          <h3>预警趋势分析</h3>
          <div ref="alertTrendRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="page-card">
          <h3>慢性病人群分布</h3>
          <div ref="diseaseDistRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>
    
    <el-row :gutter="20">
      <el-col :span="12">
        <div class="page-card">
          <h3>网格服务覆盖情况</h3>
          <div ref="gridCoverRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="page-card">
          <h3>风险等级分布</h3>
          <div ref="riskDistRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 社区排名 -->
    <div class="page-card">
      <h3>社区服务排名</h3>
      <el-table :data="communityRank" stripe>
        <el-table-column type="index" label="排名" width="60" />
        <el-table-column prop="name" label="社区" />
        <el-table-column prop="elderlyCount" label="老年人数" width="100" />
        <el-table-column prop="followupCount" label="随访次数" width="100" />
        <el-table-column prop="alertCount" label="预警数" width="80" />
        <el-table-column prop="handleRate" label="处理率" width="100">
          <template #default="{ row }">
            <el-progress :percentage="row.handleRate" :stroke-width="8" />
          </template>
        </el-table-column>
        <el-table-column prop="score" label="综合评分" width="120">
          <template #default="{ row }">
            <el-rate v-model="row.score" disabled :max="5" />
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { getSystemOverview, getAlertStatisticsData, getFollowupStatisticsData } from '@/api/statistics'

const timeRange = ref('month')
const alertTrendRef = ref()
const diseaseDistRef = ref()
const gridCoverRef = ref()
const riskDistRef = ref()
let charts = []
const loading = ref(false)

const coreStats = reactive({
  elderlyCount: 0,
  workerCount: 0,
  followupCount: 0,
  alertCount: 0,
  handleRate: 0,
  consultCount: 0
})

const communityRank = ref([])

const initCharts = () => {
  // 预警趋势
  const alertTrendChart = echarts.init(alertTrendRef.value)
  alertTrendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['高风险', '中风险', '低风险'] },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'] },
    yAxis: { type: 'value' },
    series: [
      { name: '高风险', type: 'line', data: [12, 15, 10, 18, 14, 12, 16, 20, 15, 18, 22, 25], itemStyle: { color: '#f56c6c' } },
      { name: '中风险', type: 'line', data: [35, 42, 38, 45, 40, 48, 52, 55, 48, 50, 58, 62], itemStyle: { color: '#e6a23c' } },
      { name: '低风险', type: 'line', data: [80, 75, 82, 78, 85, 80, 88, 92, 85, 90, 95, 100], itemStyle: { color: '#67c23a' } }
    ]
  })
  charts.push(alertTrendChart)
  
  // 疾病分布
  const diseaseDistChart = echarts.init(diseaseDistRef.value)
  diseaseDistChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', left: 'left' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      data: [
        { value: 435, name: '高血压' },
        { value: 310, name: '糖尿病' },
        { value: 234, name: '心血管疾病' },
        { value: 155, name: '慢性呼吸疾病' },
        { value: 122, name: '其他' }
      ]
    }]
  })
  charts.push(diseaseDistChart)
  
  // 网格覆盖
  const gridCoverChart = echarts.init(gridCoverRef.value)
  gridCoverChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: ['科学院', '中关村', '海淀园', '清华园', '北太平庄'] },
    yAxis: [
      { type: 'value', name: '老年人数' },
      { type: 'value', name: '覆盖率%', max: 100 }
    ],
    series: [
      { name: '老年人数', type: 'bar', data: [156, 142, 135, 128, 120] },
      { name: '覆盖率', type: 'line', yAxisIndex: 1, data: [98, 96, 95, 94, 92] }
    ]
  })
  charts.push(gridCoverChart)
  
  // 风险分布
  const riskDistChart = echarts.init(riskDistRef.value)
  riskDistChart.setOption({
    tooltip: { trigger: 'item' },
    series: [{
      type: 'pie',
      radius: '60%',
      data: [
        { value: 85, name: '高风险', itemStyle: { color: '#f56c6c' } },
        { value: 256, name: '中风险', itemStyle: { color: '#e6a23c' } },
        { value: 915, name: '低风险', itemStyle: { color: '#67c23a' } }
      ]
    }]
  })
  charts.push(riskDistChart)
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getSystemOverview({ timeRange: timeRange.value })
    if (res.data) {
      coreStats.elderlyCount = res.data.elderlyCount || 0
      coreStats.workerCount = res.data.workerCount || 0
      coreStats.followupCount = res.data.followupCount || 0
      coreStats.alertCount = res.data.alertCount || 0
      coreStats.handleRate = res.data.handleRate || 0
      coreStats.consultCount = res.data.consultCount || 0
      communityRank.value = res.data.communityRank || []
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  } finally {
    loading.value = false
  }
}

const handleResize = () => charts.forEach(c => c?.resize())

onMounted(() => {
  initCharts()
  loadData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(c => c?.dispose())
})
</script>

<style lang="scss" scoped>
.system-statistics {
  .filter-card { margin-bottom: 20px; }
  .stat-row { margin-bottom: 20px; }
  
  .stat-card {
    background: linear-gradient(135deg, #e8f4fc 0%, #d6eaf8 100%);
    border-radius: 8px;
    padding: 20px;
    display: flex;
    align-items: center;
    gap: 15px;
    border: 1px solid #bee5f7;
    
    .stat-icon {
      width: 50px;
      height: 50px;
      border-radius: 50%;
      background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
      color: #fff;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 24px;
    }
    
    .stat-info {
      .stat-value { font-size: 24px; font-weight: bold; color: #303133; }
      .stat-title { font-size: 13px; color: #606266; margin-top: 5px; }
    }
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
