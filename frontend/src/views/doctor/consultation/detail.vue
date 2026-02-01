<template>
  <div class="page-container">
    <el-page-header @back="goBack" title="返回" content="问诊详情" />

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="consultation-header">
              <span class="subject">{{ consultation.subject }}</span>
              <el-tag :type="getStatusType(consultation.status)">{{ getStatusName(consultation.status) }}</el-tag>
            </div>
          </template>

          <el-descriptions :column="2" border>
            <el-descriptions-item label="发起人">{{ consultation.patientName }}</el-descriptions-item>
            <el-descriptions-item label="关联老人">{{ consultation.elderlyName }}</el-descriptions-item>
            <el-descriptions-item label="发起时间">{{ consultation.createTime }}</el-descriptions-item>
            <el-descriptions-item label="完成时间">{{ consultation.completeTime || '-' }}</el-descriptions-item>
            <el-descriptions-item label="症状描述" :span="2">{{ consultation.description }}</el-descriptions-item>
          </el-descriptions>

          <el-divider>对话记录</el-divider>

          <div class="chat-container">
            <div v-for="msg in messages" :key="msg.id" :class="['chat-message', msg.role]">
              <div class="message-avatar">
                <el-avatar :size="36" :style="{ background: msg.role === 'patient' ? '#67c23a' : '#409eff' }">
                  {{ msg.role === 'patient' ? '患' : '医' }}
                </el-avatar>
              </div>
              <div class="message-body">
                <div class="message-header">
                  <span class="name">{{ msg.role === 'patient' ? consultation.patientName : '李医生' }}</span>
                  <span class="time">{{ msg.time }}</span>
                </div>
                <div class="message-content">{{ msg.content }}</div>
              </div>
            </div>
          </div>

          <div v-if="consultation.status !== 'completed'" class="reply-area">
            <el-input v-model="replyContent" type="textarea" :rows="3" placeholder="输入回复内容..." />
            <div class="reply-actions">
              <el-button type="primary" @click="handleSend">发送</el-button>
              <el-button type="warning" @click="handleComplete">结束问诊</el-button>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card>
          <template #header>老人信息</template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="姓名">{{ elderlyInfo.name }}</el-descriptions-item>
            <el-descriptions-item label="年龄">{{ elderlyInfo.age }}岁</el-descriptions-item>
            <el-descriptions-item label="慢性病">
              <el-tag v-for="d in elderlyInfo.diseases" :key="d" size="small" class="mr-1">{{ d }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="当前用药">{{ elderlyInfo.medications }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>最近健康数据</template>
          <div class="health-list">
            <div class="health-item">
              <span class="label">血压</span>
              <span class="value">{{ healthData.bloodPressure }}</span>
            </div>
            <div class="health-item">
              <span class="label">血糖</span>
              <span class="value">{{ healthData.bloodSugar }} mmol/L</span>
            </div>
            <div class="health-item">
              <span class="label">心率</span>
              <span class="value">{{ healthData.heartRate }} 次/分</span>
            </div>
          </div>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>历史问诊</template>
          <div v-for="item in historyList" :key="item.id" class="history-item">
            <div class="subject">{{ item.subject }}</div>
            <div class="time">{{ item.time }}</div>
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

const route = useRoute()
const router = useRouter()

const consultation = reactive({
  id: '',
  subject: '血压最近控制不稳定',
  patientName: '王小明',
  elderlyName: '王大爷',
  createTime: '2026-01-24 09:00',
  completeTime: null,
  status: 'processing',
  description: '我父亲最近一周血压波动较大，早上150左右，下午又降到120，请问需要调整用药吗？'
})

const messages = ref([
  { id: 1, role: 'patient', content: '我父亲最近一周血压波动较大，早上150左右，下午又降到120，请问需要调整用药吗？', time: '09:00' },
  { id: 2, role: 'doctor', content: '血压波动在一定范围内是正常的。请问老人是否按时服药？有没有其他不适症状？', time: '10:15' },
  { id: 3, role: 'patient', content: '按时服药的，每天早上吃一片氨氯地平。没有其他明显不适。', time: '10:30' },
  { id: 4, role: 'doctor', content: '那暂时不需要调整用药。建议继续监测血压，每天早晚各测一次，记录下来。如果持续偏高或出现头晕、头痛等症状，建议来院复诊。', time: '11:00' }
])

const replyContent = ref('')

const elderlyInfo = reactive({
  name: '王大爷',
  age: 72,
  diseases: ['高血压', '糖尿病'],
  medications: '氨氯地平片 5mg/日'
})

const healthData = reactive({
  bloodPressure: '145/90 mmHg',
  bloodSugar: '6.8',
  heartRate: '75'
})

const historyList = ref([
  { id: 1, subject: '血糖偏高咨询', time: '2026-01-15' },
  { id: 2, subject: '关于降压药的问题', time: '2025-12-20' }
])

const getStatusType = (status) => {
  const map = { pending: 'warning', processing: 'primary', completed: 'success' }
  return map[status] || 'info'
}

const getStatusName = (status) => {
  const map = { pending: '待回复', processing: '进行中', completed: '已完成' }
  return map[status] || status
}

const goBack = () => {
  router.back()
}

const handleSend = () => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  
  messages.value.push({
    id: Date.now(),
    role: 'doctor',
    content: replyContent.value,
    time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  })
  
  replyContent.value = ''
  ElMessage.success('发送成功')
}

const handleComplete = () => {
  consultation.status = 'completed'
  consultation.completeTime = new Date().toLocaleString()
  ElMessage.success('问诊已结束')
}

onMounted(() => {
  consultation.id = route.params.id
})
</script>

<style lang="scss" scoped>
.consultation-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  .subject {
    font-size: 16px;
    font-weight: 500;
  }
}

.chat-container {
  max-height: 400px;
  overflow-y: auto;
  padding: 16px 0;
}

.chat-message {
  display: flex;
  margin-bottom: 20px;
  
  &.patient {
    .message-body {
      margin-left: 12px;
    }
  }
  
  &.doctor {
    flex-direction: row-reverse;
    
    .message-body {
      margin-right: 12px;
      align-items: flex-end;
      
      .message-content {
        background: #ecf5ff;
      }
    }
  }
  
  .message-body {
    display: flex;
    flex-direction: column;
    max-width: 70%;
    
    .message-header {
      margin-bottom: 4px;
      
      .name {
        font-weight: 500;
        margin-right: 8px;
      }
      
      .time {
        font-size: 12px;
        color: #909399;
      }
    }
    
    .message-content {
      background: #f5f7fa;
      padding: 10px 14px;
      border-radius: 8px;
      line-height: 1.5;
    }
  }
}

.reply-area {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
  
  .reply-actions {
    margin-top: 12px;
    display: flex;
    gap: 8px;
  }
}

.mr-1 {
  margin-right: 4px;
}

.health-list {
  .health-item {
    display: flex;
    justify-content: space-between;
    padding: 10px 0;
    border-bottom: 1px solid #ebeef5;
    
    &:last-child {
      border-bottom: none;
    }
    
    .label {
      color: #909399;
    }
    
    .value {
      font-weight: 500;
    }
  }
}

.history-item {
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
  
  &:last-child {
    border-bottom: none;
  }
  
  .subject {
    font-size: 14px;
  }
  
  .time {
    font-size: 12px;
    color: #909399;
    margin-top: 4px;
  }
}
</style>
