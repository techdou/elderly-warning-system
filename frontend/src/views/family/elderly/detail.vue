<template>
  <div class="page-container">
    <el-page-header @back="goBack" title="返回" :content="elderlyInfo.name + ' - 档案详情'" />
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 左侧：基本信息 -->
      <el-col :span="8">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>基本信息</span>
              <el-button type="primary" size="small" @click="handleEdit">编辑</el-button>
            </div>
          </template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="姓名">{{ elderlyInfo.name }}</el-descriptions-item>
            <el-descriptions-item label="性别">{{ elderlyInfo.gender === 1 ? '男' : '女' }}</el-descriptions-item>
            <el-descriptions-item label="年龄">{{ elderlyInfo.age }}岁</el-descriptions-item>
            <el-descriptions-item label="身份证号">{{ elderlyInfo.idCard }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ elderlyInfo.phone }}</el-descriptions-item>
            <el-descriptions-item label="家庭住址">{{ elderlyInfo.address }}</el-descriptions-item>
            <el-descriptions-item label="所属社区">{{ elderlyInfo.community }}</el-descriptions-item>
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
            <el-descriptions-item label="血型">{{ elderlyInfo.bloodType }}</el-descriptions-item>
            <el-descriptions-item label="过敏史">{{ elderlyInfo.allergies || '无' }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>负责人员</template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="网格员">{{ elderlyInfo.workerName }}</el-descriptions-item>
            <el-descriptions-item label="网格员电话">{{ elderlyInfo.workerPhone }}</el-descriptions-item>
            <el-descriptions-item label="责任医生">{{ elderlyInfo.doctorName || '未分配' }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <!-- 右侧信息 -->
      <el-col :span="16">
        <el-card>
          <template #header>最近健康数据</template>
          <el-row :gutter="16">
            <el-col :span="8">
              <div class="health-item">
                <div class="icon blood-pressure"><el-icon><TrendCharts /></el-icon></div>
                <div class="info">
                  <div class="label">血压</div>
                  <div class="value">{{ healthData.bloodPressure }}</div>
                  <div class="time">{{ healthData.bpTime }}</div>
                </div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="health-item">
                <div class="icon blood-sugar"><el-icon><Odometer /></el-icon></div>
                <div class="info">
                  <div class="label">血糖</div>
                  <div class="value">{{ healthData.bloodSugar }} mmol/L</div>
                  <div class="time">{{ healthData.bsTime }}</div>
                </div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="health-item">
                <div class="icon heart-rate"><el-icon><Monitor /></el-icon></div>
                <div class="info">
                  <div class="label">心率</div>
                  <div class="value">{{ healthData.heartRate }} 次/分</div>
                  <div class="time">{{ healthData.hrTime }}</div>
                </div>
              </div>
            </el-col>
          </el-row>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>用药记录</template>
          <el-table :data="medications" border>
            <el-table-column prop="name" label="药品名称" />
            <el-table-column prop="dosage" label="用量" width="100" />
            <el-table-column prop="frequency" label="频率" width="100" />
            <el-table-column prop="startDate" label="开始日期" width="120" />
            <el-table-column prop="remark" label="备注" />
          </el-table>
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
              <el-card shadow="never">
                <p><strong>{{ record.type }}</strong> - {{ record.worker }}</p>
                <p>{{ record.content }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { TrendCharts, Odometer, Monitor } from '@element-plus/icons-vue'
import { getElderlyDetail } from '@/api/elderly'
import { getLatestHealth, getMedicationList } from '@/api/health'
import { getFollowupRecordList } from '@/api/followup'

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
  community: '',
  diseases: [],
  riskLevel: '',
  bloodType: '',
  allergies: '',
  workerName: '',
  workerPhone: '',
  doctorName: ''
})

const healthData = reactive({
  bloodPressure: '-',
  bpTime: '-',
  bloodSugar: '-',
  bsTime: '-',
  heartRate: '-',
  hrTime: '-'
})

const medications = ref([])

const followupRecords = ref([])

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

const handleEdit = () => {
  router.push(`/family/elderly?edit=${route.params.id}`)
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

const fetchMedications = async () => {
  try {
    const res = await getMedicationList({ elderlyId: route.params.id })
    medications.value = res.data?.records || res.data?.list || res.data || []
  } catch (error) {
    console.error('获取用药记录失败:', error)
  }
}

const fetchFollowupRecords = async () => {
  try {
    const res = await getFollowupRecordList({ elderlyId: route.params.id, size: 5 })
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

onMounted(() => {
  elderlyInfo.id = route.params.id
  fetchElderlyDetail()
  fetchLatestHealth()
  fetchMedications()
  fetchFollowupRecords()
})
</script>

<style lang="scss" scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.mr-1 {
  margin-right: 4px;
}

.health-item {
  display: flex;
  align-items: center;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  
  .icon {
    width: 50px;
    height: 50px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 24px;
    margin-right: 12px;
    
    &.blood-pressure {
      background: #fef0f0;
      color: #f56c6c;
    }
    
    &.blood-sugar {
      background: #fdf6ec;
      color: #e6a23c;
    }
    
    &.heart-rate {
      background: #f0f9eb;
      color: #67c23a;
    }
  }
  
  .info {
    .label {
      font-size: 12px;
      color: #909399;
    }
    
    .value {
      font-size: 18px;
      font-weight: bold;
      margin: 4px 0;
    }
    
    .time {
      font-size: 11px;
      color: #c0c4cc;
    }
  }
}
</style>
