<template>
  <div class="page-container">
    <el-page-header @back="goBack" title="返回" :content="elderlyInfo.name + ' - 详细信息'" />
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 基本信息 -->
      <el-col :span="8">
        <el-card>
          <template #header>基本信息</template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="姓名">{{ elderlyInfo.name }}</el-descriptions-item>
            <el-descriptions-item label="性别">{{ elderlyInfo.gender === 1 ? '男' : '女' }}</el-descriptions-item>
            <el-descriptions-item label="年龄">{{ elderlyInfo.age }}岁</el-descriptions-item>
            <el-descriptions-item label="身份证号">{{ elderlyInfo.idCard }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ elderlyInfo.phone }}</el-descriptions-item>
            <el-descriptions-item label="家庭住址">{{ elderlyInfo.address }}</el-descriptions-item>
            <el-descriptions-item label="紧急联系人">{{ elderlyInfo.emergencyContact }}</el-descriptions-item>
            <el-descriptions-item label="紧急电话">{{ elderlyInfo.emergencyPhone }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>健康状况</template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="慢性病">
              <el-tag v-for="d in elderlyInfo.diseases" :key="d" size="small" class="mr-1">{{ d }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="风险等级">
              <el-tag :type="getRiskType(elderlyInfo.riskLevel)">{{ getRiskLabel(elderlyInfo.riskLevel) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="生活自理">{{ elderlyInfo.selfCare }}</el-descriptions-item>
            <el-descriptions-item label="用药情况">{{ elderlyInfo.medication }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <!-- 右侧信息 -->
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>最近健康数据</span>
              <el-button type="primary" size="small" @click="handleCollect">采集数据</el-button>
            </div>
          </template>
          <el-row :gutter="16">
            <el-col :span="8">
              <div class="health-item">
                <div class="label">血压</div>
                <div class="value">{{ healthData.bloodPressure }}</div>
                <div class="time">{{ healthData.bpTime }}</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="health-item">
                <div class="label">血糖</div>
                <div class="value">{{ healthData.bloodSugar }} mmol/L</div>
                <div class="time">{{ healthData.bsTime }}</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="health-item">
                <div class="label">心率</div>
                <div class="value">{{ healthData.heartRate }} 次/分</div>
                <div class="time">{{ healthData.hrTime }}</div>
              </div>
            </el-col>
          </el-row>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>随访记录</template>
          <el-timeline>
            <el-timeline-item
              v-for="record in followupRecords"
              :key="record.id"
              :timestamp="record.time"
              placement="top"
            >
              <el-card>
                <p><strong>{{ record.type }}</strong></p>
                <p>{{ record.content }}</p>
                <p class="text-gray">随访人员：{{ record.worker }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>预警记录</template>
          <el-table :data="alertRecords" border>
            <el-table-column prop="time" label="时间" width="160" />
            <el-table-column prop="type" label="预警类型" width="120" />
            <el-table-column prop="level" label="级别" width="80">
              <template #default="{ row }">
                <el-tag :type="row.level === '紧急' ? 'danger' : 'warning'" size="small">{{ row.level }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="content" label="内容" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === '已处理' ? 'success' : 'info'" size="small">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getElderlyDetail } from '@/api/elderly'
import { getFollowupRecordList } from '@/api/followup'
import { getLatestHealth } from '@/api/health'
import { getAlertList } from '@/api/alert'

const route = useRoute()
const router = useRouter()
const loading = ref(false)

const elderlyInfo = reactive({
  id: '',
  name: '',
  gender: 1,
  age: 0,
  idCard: '',
  phone: '',
  address: '',
  emergencyContact: '',
  emergencyPhone: '',
  diseases: [],
  riskLevel: '',
  selfCare: '',
  medication: ''
})

const healthData = reactive({
  bloodPressure: '-',
  bpTime: '-',
  bloodSugar: '-',
  bsTime: '-',
  heartRate: '-',
  hrTime: '-'
})

const followupRecords = ref([])

const alertRecords = ref([])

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

const handleCollect = () => {
  router.push(`/followup/task/collect/${route.params.id}`)
}

const fetchElderlyDetail = async () => {
  loading.value = true
  try {
    const res = await getElderlyDetail(route.params.id)
    if (res.data) {
      Object.assign(elderlyInfo, res.data)
    }
  } catch (error) {
    console.error('获取老人详情失败:', error)
    ElMessage.error('获取老人详情失败')
  } finally {
    loading.value = false
  }
}

const fetchLatestHealth = async () => {
  try {
    const res = await getLatestHealth(route.params.id)
    if (res.data) {
      healthData.bloodPressure = res.data.bloodPressure || '-'
      healthData.bpTime = res.data.bpTime || res.data.recordTime || '-'
      healthData.bloodSugar = res.data.bloodSugar || '-'
      healthData.bsTime = res.data.bsTime || res.data.recordTime || '-'
      healthData.heartRate = res.data.heartRate || '-'
      healthData.hrTime = res.data.hrTime || res.data.recordTime || '-'
    }
  } catch (error) {
    console.error('获取健康数据失败:', error)
  }
}

const fetchFollowupRecords = async () => {
  try {
    const res = await getFollowupRecordList({ elderlyId: route.params.id, size: 10 })
    followupRecords.value = (res.data?.records || res.data?.list || []).map(item => ({
      id: item.id,
      time: item.followupTime,
      type: item.followupType || '定期随访',
      content: item.content,
      worker: item.workerName
    }))
  } catch (error) {
    console.error('获取随访记录失败:', error)
  }
}

const fetchAlertRecords = async () => {
  try {
    const res = await getAlertList({ elderlyId: route.params.id, size: 10 })
    alertRecords.value = (res.data?.records || res.data?.list || []).map(item => ({
      id: item.id,
      time: item.alertTime,
      type: item.alertType === 'blood_pressure' ? '血压异常' : 
            item.alertType === 'blood_sugar' ? '血糖异常' : 
            item.alertType === 'heart_rate' ? '心率异常' : item.alertType,
      level: item.riskLevel === 'high' ? '紧急' : item.riskLevel === 'medium' ? '严重' : '一般',
      content: item.title || item.description,
      status: item.status === 2 ? '已处理' : item.status === 1 ? '处理中' : '待处理'
    }))
  } catch (error) {
    console.error('获取预警记录失败:', error)
  }
}

onMounted(() => {
  elderlyInfo.id = route.params.id
  fetchElderlyDetail()
  fetchLatestHealth()
  fetchFollowupRecords()
  fetchAlertRecords()
})
</script>

<style lang="scss" scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.health-item {
  text-align: center;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  
  .label {
    color: #909399;
    font-size: 14px;
    margin-bottom: 8px;
  }
  
  .value {
    font-size: 20px;
    font-weight: bold;
    color: #303133;
    margin-bottom: 4px;
  }
  
  .time {
    font-size: 12px;
    color: #c0c4cc;
  }
}

.text-gray {
  color: #909399;
  font-size: 12px;
}

.mr-1 {
  margin-right: 4px;
}
</style>
