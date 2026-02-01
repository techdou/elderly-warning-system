<template>
  <div class="health-trend">
    <div class="page-card">
      <!-- 筛选条件 -->
      <div class="filter-bar">
        <el-select v-model="currentElderlyId" placeholder="选择老年人" @change="loadData">
          <el-option v-for="item in elderlyList" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
        <el-select v-model="indicator" placeholder="选择指标" @change="loadData">
          <el-option label="血压" value="blood_pressure" />
          <el-option label="血糖" value="blood_sugar" />
          <el-option label="心率" value="heart_rate" />
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          @change="loadData"
        />
      </div>
      
      <!-- 趋势图表 -->
      <div ref="chartRef" class="trend-chart"></div>
      
      <!-- 数据分析 -->
      <div class="analysis-section">
        <h4>数据分析</h4>
        <el-row :gutter="20">
          <el-col :span="6">
            <div class="analysis-card">
              <div class="analysis-label">平均值</div>
              <div class="analysis-value">{{ analysis.average }}</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="analysis-card">
              <div class="analysis-label">最高值</div>
              <div class="analysis-value danger">{{ analysis.max }}</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="analysis-card">
              <div class="analysis-label">最低值</div>
              <div class="analysis-value">{{ analysis.min }}</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="analysis-card">
              <div class="analysis-label">趋势</div>
              <div class="analysis-value" :class="analysis.trend">
                <el-icon v-if="analysis.trend === 'up'"><Top /></el-icon>
                <el-icon v-else-if="analysis.trend === 'down'"><Bottom /></el-icon>
                <el-icon v-else><Minus /></el-icon>
                {{ analysis.trendText }}
              </div>
            </div>
          </el-col>
        </el-row>
        
        <div class="analysis-suggestion" v-if="analysis.suggestion">
          <el-alert :title="analysis.suggestion" type="info" :closable="false" />
        </div>
      </div>
    </div>
    
    <!-- 历史记录表格 -->
    <div class="page-card">
      <h3>历史记录</h3>
      <el-table :data="historyData" stripe max-height="400">
        <el-table-column prop="recordTime" label="记录时间" width="180" />
        <el-table-column v-if="indicator === 'blood_pressure'" label="血压">
          <template #default="{ row }">
            <span :class="getBpClass(row.bloodPressureHigh)">
              {{ row.bloodPressureHigh }}/{{ row.bloodPressureLow }} mmHg
            </span>
          </template>
        </el-table-column>
        <el-table-column v-if="indicator === 'blood_sugar'" prop="bloodSugar" label="血糖">
          <template #default="{ row }">
            <span :class="getBsClass(row.bloodSugar)">
              {{ row.bloodSugar }} mmol/L
            </span>
          </template>
        </el-table-column>
        <el-table-column v-if="indicator === 'heart_rate'" prop="heartRate" label="心率">
          <template #default="{ row }">
            <span :class="getHrClass(row.heartRate)">
              {{ row.heartRate }} 次/分
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, watch } from 'vue'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import { getHealthTrend } from '@/api/health'
import { getFamilyElderlyList } from '@/api/elderly'

const chartRef = ref()
let chart = null
const loading = ref(false)

const currentElderlyId = ref(null)
const indicator = ref('blood_pressure')
const dateRange = ref([
  dayjs().subtract(7, 'day').format('YYYY-MM-DD'),
  dayjs().format('YYYY-MM-DD')
])

const elderlyList = ref([])

const analysis = reactive({
  average: '-',
  max: '-',
  min: '-',
  trend: 'stable',
  trendText: '稳定',
  suggestion: ''
})

const historyData = ref([])

const getBpClass = (value) => value >= 140 ? 'danger' : value >= 130 ? 'warning' : ''
const getBsClass = (value) => value >= 11.1 ? 'danger' : value >= 7.0 ? 'warning' : ''
const getHrClass = (value) => value >= 100 || value < 60 ? 'warning' : ''

const initChart = () => {
  chart = echarts.init(chartRef.value)
  updateChart()
}

const updateChart = () => {
  const dates = historyData.value.map(d => d.recordTime.split(' ')[0]).reverse()
  
  let option = {}
  
  if (indicator.value === 'blood_pressure') {
    const highData = historyData.value.map(d => d.bloodPressureHigh).reverse()
    const lowData = historyData.value.map(d => d.bloodPressureLow).reverse()
    
    option = {
      title: { text: '血压趋势图', left: 'center' },
      tooltip: { trigger: 'axis' },
      legend: { data: ['收缩压', '舒张压'], top: 30 },
      grid: { top: 80, bottom: 30 },
      xAxis: { type: 'category', data: dates },
      yAxis: { type: 'value', min: 60, max: 160, name: 'mmHg' },
      series: [
        {
          name: '收缩压', type: 'line', data: highData,
          markLine: { data: [{ yAxis: 140, name: '高压警戒', lineStyle: { color: '#f56c6c' } }] }
        },
        {
          name: '舒张压', type: 'line', data: lowData,
          markLine: { data: [{ yAxis: 90, name: '低压警戒', lineStyle: { color: '#e6a23c' } }] }
        }
      ]
    }
  } else if (indicator.value === 'blood_sugar') {
    const data = historyData.value.map(d => d.bloodSugar).reverse()
    
    option = {
      title: { text: '血糖趋势图', left: 'center' },
      tooltip: { trigger: 'axis' },
      grid: { top: 60, bottom: 30 },
      xAxis: { type: 'category', data: dates },
      yAxis: { type: 'value', min: 3, max: 15, name: 'mmol/L' },
      series: [{
        name: '血糖', type: 'line', data,
        markLine: {
          data: [
            { yAxis: 7.0, name: '空腹警戒', lineStyle: { color: '#e6a23c' } },
            { yAxis: 11.1, name: '高危', lineStyle: { color: '#f56c6c' } }
          ]
        }
      }]
    }
  } else {
    const data = historyData.value.map(d => d.heartRate).reverse()
    
    option = {
      title: { text: '心率趋势图', left: 'center' },
      tooltip: { trigger: 'axis' },
      grid: { top: 60, bottom: 30 },
      xAxis: { type: 'category', data: dates },
      yAxis: { type: 'value', min: 50, max: 120, name: '次/分' },
      series: [{
        name: '心率', type: 'line', data,
        areaStyle: { opacity: 0.3 },
        markLine: {
          data: [
            { yAxis: 60, name: '正常下限', lineStyle: { color: '#67c23a' } },
            { yAxis: 100, name: '正常上限', lineStyle: { color: '#e6a23c' } }
          ]
        }
      }]
    }
  }
  
  chart.setOption(option, true)
}

const loadData = async () => {
  if (!currentElderlyId.value) return
  
  loading.value = true
  try {
    const res = await getHealthTrend(currentElderlyId.value, {
      indicator: indicator.value,
      startDate: dateRange.value[0],
      endDate: dateRange.value[1]
    })
    
    if (res.data) {
      historyData.value = res.data.records || []
      
      // 更新分析数据
      if (res.data.analysis) {
        analysis.average = res.data.analysis.average || '-'
        analysis.max = res.data.analysis.max || '-'
        analysis.min = res.data.analysis.min || '-'
        analysis.trend = res.data.analysis.trend || 'stable'
        analysis.trendText = res.data.analysis.trendText || '稳定'
        analysis.suggestion = res.data.analysis.suggestion || ''
      }
      
      updateChart()
    }
  } catch (error) {
    console.error('获取健康趋势数据失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchElderlyList = async () => {
  try {
    const res = await getFamilyElderlyList()
    elderlyList.value = res.data || []
    if (elderlyList.value.length > 0 && !currentElderlyId.value) {
      currentElderlyId.value = elderlyList.value[0].id
      loadData()
    }
  } catch (error) {
    console.error('获取老人列表失败:', error)
  }
}

watch(indicator, () => {
  updateChart()
})

onMounted(() => {
  initChart()
  fetchElderlyList()
  window.addEventListener('resize', () => chart?.resize())
})

onUnmounted(() => {
  chart?.dispose()
})
</script>

<style lang="scss" scoped>
.health-trend {
  .page-card {
    background-color: #fff;
    border-radius: 8px;
    padding: 20px;
    margin-bottom: 20px;
    
    h3 {
      margin: 0 0 15px 0;
      font-size: 16px;
    }
  }
  
  .filter-bar {
    display: flex;
    gap: 15px;
    margin-bottom: 20px;
  }
  
  .trend-chart {
    height: 350px;
  }
  
  .analysis-section {
    margin-top: 20px;
    
    h4 {
      margin: 0 0 15px 0;
      font-size: 15px;
      color: #303133;
    }
    
    .analysis-card {
      text-align: center;
      padding: 20px;
      background-color: #f5f7fa;
      border-radius: 8px;
      
      .analysis-label {
        font-size: 13px;
        color: #909399;
        margin-bottom: 8px;
      }
      
      .analysis-value {
        font-size: 20px;
        font-weight: bold;
        color: #303133;
        
        &.danger { color: #f56c6c; }
        &.warning { color: #e6a23c; }
        &.up { color: #f56c6c; }
        &.down { color: #67c23a; }
        &.stable { color: #409eff; }
      }
    }
    
    .analysis-suggestion {
      margin-top: 20px;
    }
  }
  
  .danger { color: #f56c6c; font-weight: bold; }
  .warning { color: #e6a23c; }
}
</style>
