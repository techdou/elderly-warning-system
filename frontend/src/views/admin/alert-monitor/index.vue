<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <span>预警监控</span>
      </template>

      <!-- 统计概览 -->
      <el-row :gutter="16" class="stat-row">
        <el-col :span="4">
          <div class="stat-card total">
            <div class="stat-value">{{ stats.total }}</div>
            <div class="stat-label">今日预警总数</div>
          </div>
        </el-col>
        <el-col :span="4">
          <div class="stat-card urgent">
            <div class="stat-value">{{ stats.urgent }}</div>
            <div class="stat-label">紧急</div>
          </div>
        </el-col>
        <el-col :span="4">
          <div class="stat-card serious">
            <div class="stat-value">{{ stats.serious }}</div>
            <div class="stat-label">严重</div>
          </div>
        </el-col>
        <el-col :span="4">
          <div class="stat-card normal">
            <div class="stat-value">{{ stats.normal }}</div>
            <div class="stat-label">一般</div>
          </div>
        </el-col>
        <el-col :span="4">
          <div class="stat-card pending">
            <div class="stat-value">{{ stats.pending }}</div>
            <div class="stat-label">待处理</div>
          </div>
        </el-col>
        <el-col :span="4">
          <div class="stat-card handled">
            <div class="stat-value">{{ stats.handled }}</div>
            <div class="stat-label">已处理</div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <!-- 实时预警列表 -->
        <el-col :span="14">
          <el-card shadow="never">
            <template #header>
              <div class="card-header">
                <span>实时预警</span>
                <el-switch v-model="autoRefresh" active-text="自动刷新" />
              </div>
            </template>
            
            <el-table :data="alertList" border max-height="500">
              <el-table-column prop="time" label="时间" width="90">
                <template #default="{ row }">
                  <span class="alert-time">{{ formatTime(row.time) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="level" label="级别" width="70">
                <template #default="{ row }">
                  <el-tag :type="getLevelType(row.level)" size="small">{{ getLevelName(row.level) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="elderlyName" label="老人" width="80" />
              <el-table-column prop="type" label="类型" width="80" />
              <el-table-column prop="content" label="内容" show-overflow-tooltip />
              <el-table-column prop="status" label="状态" width="70">
                <template #default="{ row }">
                  <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusName(row.status) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="handler" label="处理人" width="80" />
            </el-table>
          </el-card>
        </el-col>

        <!-- 预警分布 -->
        <el-col :span="10">
          <el-card shadow="never">
            <template #header>预警类型分布</template>
            <div ref="typeChartRef" style="height: 200px;"></div>
          </el-card>

          <el-card shadow="never" style="margin-top: 20px;">
            <template #header>社区预警分布</template>
            <div ref="communityChartRef" style="height: 200px;"></div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 趋势图 -->
      <el-card style="margin-top: 20px;">
        <template #header>
          <div class="card-header">
            <span>预警趋势</span>
            <el-radio-group v-model="trendRange" size="small">
              <el-radio-button label="week">近7天</el-radio-button>
              <el-radio-button label="month">近30天</el-radio-button>
            </el-radio-group>
          </div>
        </template>
        <div ref="trendChartRef" style="height: 300px;"></div>
      </el-card>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, watch } from 'vue'
import * as echarts from 'echarts'
import { getAlertList, getAlertStatistics } from '@/api/alert'

const stats = reactive({
  total: 0,
  urgent: 0,
  serious: 0,
  normal: 0,
  pending: 0,
  handled: 0
})

const autoRefresh = ref(true)
const trendRange = ref('week')
const alertList = ref([])
const loading = ref(false)

const typeChartRef = ref(null)
const communityChartRef = ref(null)
const trendChartRef = ref(null)

let typeChart = null
let communityChart = null
let trendChart = null
let refreshTimer = null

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

const formatTime = (time) => {
  return time.split(' ')[1] || time
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getAlertList({ current: 1, size: 20 })
    alertList.value = (res.data?.records || res.data?.list || []).map(item => ({
      id: item.id,
      time: item.alertTime,
      level: item.riskLevel === 'high' ? 'urgent' : item.riskLevel === 'medium' ? 'serious' : 'normal',
      elderlyName: item.elderlyName,
      type: item.alertType === 'blood_pressure' ? '血压异常' : 
            item.alertType === 'blood_sugar' ? '血糖异常' : 
            item.alertType === 'heart_rate' ? '心率异常' : item.alertType,
      content: item.title || item.description,
      status: item.status === 0 ? 'pending' : item.status === 1 ? 'processing' : 'handled',
      handler: item.handlerName || '-'
    }))
  } catch (error) {
    console.error('获取预警列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchStats = async () => {
  try {
    const res = await getAlertStatistics()
    if (res.data) {
      stats.total = res.data.total || 0
      stats.urgent = res.data.high || 0
      stats.serious = res.data.medium || 0
      stats.normal = res.data.low || 0
      stats.pending = res.data.pending || 0
      stats.handled = res.data.handled || 0
    }
  } catch (error) {
    console.error('获取预警统计失败:', error)
  }
}

const initCharts = () => {
  // 类型分布图
  if (typeChartRef.value) {
    typeChart = echarts.init(typeChartRef.value)
    typeChart.setOption({
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        data: [
          { value: 42, name: '血压异常', itemStyle: { color: '#f56c6c' } },
          { value: 35, name: '血糖异常', itemStyle: { color: '#e6a23c' } },
          { value: 18, name: '心率异常', itemStyle: { color: '#409eff' } },
          { value: 12, name: '体温异常', itemStyle: { color: '#67c23a' } }
        ]
      }]
    })
  }

  // 社区分布图
  if (communityChartRef.value) {
    communityChart = echarts.init(communityChartRef.value)
    communityChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: ['幸福社区', '和平社区', '阳光社区', '温馨社区'] },
      yAxis: { type: 'value' },
      series: [{
        type: 'bar',
        data: [28, 22, 18, 15],
        itemStyle: { color: '#409eff' }
      }]
    })
  }

  // 趋势图
  if (trendChartRef.value) {
    trendChart = echarts.init(trendChartRef.value)
    trendChart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['紧急', '严重', '一般'] },
      xAxis: { type: 'category', data: ['01-18', '01-19', '01-20', '01-21', '01-22', '01-23', '01-24'] },
      yAxis: { type: 'value' },
      series: [
        { name: '紧急', type: 'line', data: [2, 3, 1, 4, 2, 3, 5], itemStyle: { color: '#f56c6c' } },
        { name: '严重', type: 'line', data: [8, 10, 7, 12, 9, 11, 12], itemStyle: { color: '#e6a23c' } },
        { name: '一般', type: 'line', data: [20, 25, 18, 28, 22, 26, 28], itemStyle: { color: '#67c23a' } }
      ]
    })
  }
}

onMounted(() => {
  getList()
  fetchStats()
  initCharts()
  
  // 自动刷新
  refreshTimer = setInterval(() => {
    if (autoRefresh.value) {
      getList()
      fetchStats()
    }
  }, 30000)
})

onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
})
</script>

<style lang="scss" scoped>
.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  padding: 16px;
  border-radius: 8px;
  text-align: center;
  border: 1px solid #e4e7ed;
  
  &.total {
    background: #f0f7ff;
    border-color: #d9ecff;
    .stat-value { color: #409eff; }
  }
  
  &.urgent {
    background: #fef0f0;
    border-color: #fde2e2;
    .stat-value { color: #f56c6c; }
  }
  
  &.serious {
    background: #fdf6ec;
    border-color: #faecd8;
    .stat-value { color: #e6a23c; }
  }
  
  &.normal {
    background: #f0f9eb;
    border-color: #e1f3d8;
    .stat-value { color: #67c23a; }
  }
  
  &.pending {
    background: #fef5e7;
    border-color: #fce8c3;
    .stat-value { color: #f39c12; }
  }
  
  &.handled {
    background: #ecf5ff;
    border-color: #d9ecff;
    .stat-value { color: #409eff; }
  }
  
  .stat-value {
    font-size: 28px;
    font-weight: bold;
    color: #303133;
  }
  
  .stat-label {
    font-size: 13px;
    margin-top: 4px;
    color: #606266;
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.alert-time {
  font-size: 12px;
  color: #909399;
}
</style>
