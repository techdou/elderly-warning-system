<template>
  <div class="page-container">
    <el-page-header @back="goBack" title="返回" content="预警详情" />

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="alert-header">
              <el-tag :type="getLevelType(alertInfo.level)" size="large">{{ alertInfo.level }}</el-tag>
              <span class="alert-title">{{ alertInfo.title }}</span>
            </div>
          </template>

          <el-descriptions :column="2" border>
            <el-descriptions-item label="预警时间">{{ alertInfo.time }}</el-descriptions-item>
            <el-descriptions-item label="预警类型">{{ alertInfo.type }}</el-descriptions-item>
            <el-descriptions-item label="关联老人">{{ alertInfo.elderlyName }}</el-descriptions-item>
            <el-descriptions-item label="当前状态">
              <el-tag :type="getStatusType(alertInfo.status)">{{ alertInfo.status }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="预警内容" :span="2">
              {{ alertInfo.content }}
            </el-descriptions-item>
            <el-descriptions-item label="触发指标" :span="2">
              {{ alertInfo.indicator }}
            </el-descriptions-item>
          </el-descriptions>

          <el-divider>处理过程</el-divider>

          <el-timeline>
            <el-timeline-item
              v-for="step in handleSteps"
              :key="step.id"
              :timestamp="step.time"
              :type="step.type"
              placement="top"
            >
              <h4>{{ step.title }}</h4>
              <p>{{ step.content }}</p>
              <p class="handler">处理人：{{ step.handler }}</p>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card>
          <template #header>老人信息</template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="姓名">{{ elderlyInfo.name }}</el-descriptions-item>
            <el-descriptions-item label="年龄">{{ elderlyInfo.age }}岁</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ elderlyInfo.phone }}</el-descriptions-item>
            <el-descriptions-item label="慢性病">
              <el-tag v-for="d in elderlyInfo.diseases" :key="d" size="small" class="mr-1">{{ d }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="风险等级">
              <el-tag :type="getRiskType(elderlyInfo.riskLevel)">{{ getRiskLabel(elderlyInfo.riskLevel) }}</el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>相关健康数据</template>
          <div class="health-data">
            <div class="data-item">
              <span class="label">血压</span>
              <span class="value danger">{{ healthData.bloodPressure }}</span>
            </div>
            <div class="data-item">
              <span class="label">血糖</span>
              <span class="value">{{ healthData.bloodSugar }} mmol/L</span>
            </div>
            <div class="data-item">
              <span class="label">心率</span>
              <span class="value">{{ healthData.heartRate }} 次/分</span>
            </div>
            <div class="data-item">
              <span class="label">测量时间</span>
              <span class="value time">{{ healthData.measureTime }}</span>
            </div>
          </div>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>网格员信息</template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="姓名">{{ workerInfo.name }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ workerInfo.phone }}</el-descriptions-item>
            <el-descriptions-item label="负责区域">{{ workerInfo.area }}</el-descriptions-item>
          </el-descriptions>
          <div class="contact-actions">
            <el-button type="primary" @click="handleCall">
              <el-icon><Phone /></el-icon>拨打电话
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Phone } from '@element-plus/icons-vue'
import { getAlertDetail, getAlertHandleList } from '@/api/alert'

const route = useRoute()
const router = useRouter()
const loading = ref(false)

const alertInfo = reactive({
  id: '',
  title: '',
  type: '',
  level: '',
  time: '',
  status: '',
  elderlyName: '',
  content: '',
  indicator: ''
})

const handleSteps = ref([])

const elderlyInfo = reactive({
  name: '',
  age: 0,
  phone: '',
  diseases: [],
  riskLevel: ''
})

const healthData = reactive({
  bloodPressure: '',
  bloodSugar: '',
  heartRate: '',
  measureTime: ''
})

const workerInfo = reactive({
  name: '',
  phone: '',
  area: ''
})

const getLevelType = (level) => {
  const map = { '紧急': 'danger', '严重': 'warning', '一般': 'info' }
  return map[level] || 'info'
}

const getStatusType = (status) => {
  const map = { '待处理': 'danger', '处理中': 'warning', '已处理': 'success' }
  return map[status] || 'info'
}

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

const handleCall = () => {
  ElMessage.info(`正在拨打电话：${workerInfo.phone}`)
}

const fetchAlertDetail = async () => {
  loading.value = true
  try {
    const res = await getAlertDetail(route.params.id)
    if (res.data) {
      const data = res.data
      alertInfo.id = data.id
      alertInfo.title = data.title || '预警事件'
      alertInfo.type = data.alertType === 'blood_pressure' ? '血压异常' : 
                       data.alertType === 'blood_sugar' ? '血糖异常' : 
                       data.alertType === 'heart_rate' ? '心率异常' : data.alertType
      alertInfo.level = data.riskLevel === 'high' ? '紧急' : 
                        data.riskLevel === 'medium' ? '严重' : '一般'
      alertInfo.time = data.alertTime
      alertInfo.status = data.status === 2 ? '已处理' : data.status === 1 ? '处理中' : '待处理'
      alertInfo.elderlyName = data.elderlyName
      alertInfo.content = data.description
      alertInfo.indicator = data.triggerValue
      
      // 设置老人信息
      if (data.elderly) {
        elderlyInfo.name = data.elderly.name
        elderlyInfo.age = data.elderly.age
        elderlyInfo.phone = data.elderly.phone
        elderlyInfo.diseases = data.elderly.diseases || []
        elderlyInfo.riskLevel = data.elderly.riskLevel
      }
      
      // 设置健康数据
      if (data.healthData) {
        healthData.bloodPressure = data.healthData.bloodPressure || ''
        healthData.bloodSugar = data.healthData.bloodSugar || ''
        healthData.heartRate = data.healthData.heartRate || ''
        healthData.measureTime = data.healthData.measureTime || ''
      }
      
      // 设置网格员信息
      if (data.worker) {
        workerInfo.name = data.worker.name
        workerInfo.phone = data.worker.phone
        workerInfo.area = data.worker.area
      }
    }
  } catch (error) {
    console.error('获取预警详情失败:', error)
    ElMessage.error('获取预警详情失败')
  } finally {
    loading.value = false
  }
}

const fetchHandleSteps = async () => {
  try {
    const res = await getAlertHandleList(route.params.id)
    handleSteps.value = (res.data || []).map((item, index) => ({
      id: item.id || index + 1,
      time: item.handleTime,
      type: index === 0 ? 'danger' : index === res.data.length - 1 ? 'success' : 'primary',
      title: item.handleType || '处置记录',
      content: item.handleContent,
      handler: item.handlerName
    }))
  } catch (error) {
    console.error('获取处置记录失败:', error)
  }
}

onMounted(() => {
  fetchAlertDetail()
  fetchHandleSteps()
})
</script>

<style lang="scss" scoped>
.alert-header {
  display: flex;
  align-items: center;
  
  .alert-title {
    margin-left: 12px;
    font-size: 18px;
    font-weight: bold;
  }
}

.handler {
  font-size: 12px;
  color: #909399;
}

.mr-1 {
  margin-right: 4px;
}

.health-data {
  .data-item {
    display: flex;
    justify-content: space-between;
    padding: 12px 0;
    border-bottom: 1px solid #ebeef5;
    
    &:last-child {
      border-bottom: none;
    }
    
    .label {
      color: #909399;
    }
    
    .value {
      font-weight: 500;
      
      &.danger {
        color: #f56c6c;
      }
      
      &.time {
        font-size: 13px;
        color: #606266;
      }
    }
  }
}

.contact-actions {
  margin-top: 16px;
  text-align: center;
}
</style>
