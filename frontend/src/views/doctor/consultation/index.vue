<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <span>在线问诊</span>
      </template>

      <!-- 标签页 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="待分配" name="unassigned">
          <template #label>
            <span>待分配 <el-badge :value="unassignedCount" :hidden="unassignedCount === 0" class="tab-badge" /></span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="待处理" name="pending">
          <template #label>
            <span>待处理 <el-badge :value="pendingCount" :hidden="pendingCount === 0" class="tab-badge" /></span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="处理中" name="processing" />
        <el-tab-pane label="已完成" name="completed" />
      </el-tabs>

      <!-- 问诊列表 -->
      <div class="consultation-list">
        <div v-if="consultationList.length === 0" class="empty-tip">
          <el-empty description="暂无问诊记录" />
        </div>
        <div v-for="item in consultationList" :key="item.id" class="consultation-item">
          <div class="item-header">
            <div class="patient-info">
              <el-avatar :size="40">{{ (item.familyName || item.elderlyName || '患').charAt(0) }}</el-avatar>
              <div class="info">
                <div class="name">{{ item.familyName || '家属' }}</div>
                <div class="meta">老人：{{ item.elderlyName || '-' }} · {{ calculateAge(item.elderlyBirthDate) }}岁</div>
              </div>
            </div>
            <div class="time">{{ formatTime(item.createTime) }}</div>
          </div>
          
          <div class="item-content">
            <div class="subject">{{ item.chiefComplaint || '问诊咨询' }}</div>
            <div class="description">{{ item.symptoms || '暂无症状描述' }}</div>
          </div>
          
          <div class="item-footer">
            <div class="status-tag">
              <el-tag :type="getStatusType(item.status)" size="small">{{ getStatusName(item.status) }}</el-tag>
            </div>
            <el-button type="primary" size="small" @click="handleReply(item)">
              {{ activeTab === 'pending' ? '处理' : '查看' }}
            </el-button>
          </div>
        </div>
      </div>

      <el-pagination
        v-model:current-page="queryParams.current"
        v-model:page-size="queryParams.size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="getList"
      />
    </el-card>

    <!-- 回复对话框 -->
    <el-dialog v-model="replyDialogVisible" title="问诊回复" width="700px">
      <div v-if="currentItem" class="reply-dialog-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="家属">{{ currentItem.familyName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="关联老人">{{ currentItem.elderlyName || '-' }}（{{ calculateAge(currentItem.elderlyBirthDate) }}岁）</el-descriptions-item>
          <el-descriptions-item label="主诉" :span="2">{{ currentItem.chiefComplaint || '-' }}</el-descriptions-item>
          <el-descriptions-item label="症状描述" :span="2">{{ currentItem.symptoms || '-' }}</el-descriptions-item>
        </el-descriptions>

        <el-divider>历史对话</el-divider>

        <div class="message-list">
          <div v-for="msg in currentItem.messages" :key="msg.id" :class="['message-item', msg.role]">
            <div class="message-avatar">
              <el-avatar :size="32">{{ msg.role === 'patient' ? '患' : '医' }}</el-avatar>
            </div>
            <div class="message-content">
              <div class="message-text">{{ msg.content }}</div>
              <div class="message-time">{{ msg.time }}</div>
            </div>
          </div>
        </div>

        <el-divider>回复内容</el-divider>

        <el-form :model="replyForm" :rules="replyRules" ref="replyFormRef" label-width="80px">
          <el-form-item label="回复内容" prop="content">
            <div class="input-with-voice">
              <el-input v-model="replyForm.content" type="textarea" :rows="4" placeholder="请输入回复内容" />
              <el-tooltip :content="isRecording ? '点击停止' : '点击开始语音输入'" placement="top">
                <el-button 
                  :type="isRecording ? 'danger' : 'primary'" 
                  :icon="isRecording ? 'VideoPause' : 'Microphone'"
                  circle 
                  class="voice-btn"
                  :class="{ recording: isRecording }"
                  @click="toggleVoiceInput"
                >
                  <el-icon v-if="isRecording"><VideoPause /></el-icon>
                  <el-icon v-else><Microphone /></el-icon>
                </el-button>
              </el-tooltip>
            </div>
            <div v-if="isRecording" class="recording-hint">
              <span class="recording-dot"></span>
              正在录音，请说话...
            </div>
            <div v-if="!speechSupported" class="voice-unsupported">
              您的浏览器不支持语音输入功能
            </div>
          </el-form-item>
          <el-form-item label="快捷回复">
            <div class="quick-reply">
              <el-tag v-for="(reply, idx) in quickReplies" :key="idx" @click="useQuickReply(reply)" class="quick-item">
                {{ reply }}
              </el-tag>
            </div>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="replyDialogVisible = false">取消</el-button>
        <el-button type="warning" @click="handleComplete">结束问诊</el-button>
        <el-button type="primary" @click="handleSendReply">发送回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Microphone, VideoPause } from '@element-plus/icons-vue'
import { getConsultationList, replyConsultation, completeConsultation, getConsultationMessages } from '@/api/consultation'

const activeTab = ref('unassigned')
const pendingCount = ref(0)
const unassignedCount = ref(0)
const loading = ref(false)

const queryParams = reactive({
  current: 1,
  size: 10,
  status: 'unassigned'
})

const total = ref(0)
const consultationList = ref([])

const replyDialogVisible = ref(false)
const currentItem = ref(null)
const replyFormRef = ref()
const replyForm = reactive({
  content: ''
})

const replyRules = {
  content: [{ required: true, message: '请输入回复内容', trigger: 'blur' }]
}

const quickReplies = [
  '建议您到医院做进一步检查。',
  '这种情况属于正常现象，无需担心。',
  '请按时服药，注意休息。',
  '建议调整饮食，少盐少油。'
]

// ========== 语音输入功能 ==========
const isRecording = ref(false)
const speechSupported = ref(true)
let recognition = null

// 初始化语音识别
const initSpeechRecognition = () => {
  const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition
  if (!SpeechRecognition) {
    speechSupported.value = false
    return
  }
  
  recognition = new SpeechRecognition()
  recognition.continuous = true
  recognition.interimResults = true
  recognition.lang = 'zh-CN'
  
  recognition.onresult = (event) => {
    let finalTranscript = ''
    let interimTranscript = ''
    
    for (let i = event.resultIndex; i < event.results.length; i++) {
      const transcript = event.results[i][0].transcript
      if (event.results[i].isFinal) {
        finalTranscript += transcript
      } else {
        interimTranscript += transcript
      }
    }
    
    if (finalTranscript) {
      replyForm.content += finalTranscript
    }
  }
  
  recognition.onerror = (event) => {
    console.error('语音识别错误:', event.error)
    if (event.error === 'not-allowed') {
      ElMessage.error('请允许使用麦克风')
    } else if (event.error !== 'aborted') {
      ElMessage.error('语音识别出错，请重试')
    }
    isRecording.value = false
  }
  
  recognition.onend = () => {
    if (isRecording.value) {
      // 如果还在录音状态，重新开始（处理自动停止的情况）
      try {
        recognition.start()
      } catch (e) {
        isRecording.value = false
      }
    }
  }
}

const toggleVoiceInput = () => {
  if (!speechSupported.value) {
    ElMessage.warning('您的浏览器不支持语音输入功能')
    return
  }
  
  if (isRecording.value) {
    stopRecording()
  } else {
    startRecording()
  }
}

const startRecording = () => {
  if (!recognition) {
    initSpeechRecognition()
  }
  if (!recognition) return
  
  try {
    recognition.start()
    isRecording.value = true
    ElMessage.success('开始语音输入')
  } catch (error) {
    console.error('启动语音识别失败:', error)
    ElMessage.error('启动语音识别失败')
  }
}

const stopRecording = () => {
  if (recognition) {
    recognition.stop()
  }
  isRecording.value = false
  ElMessage.info('语音输入已停止')
}

// 状态映射：前端标签名 -> 后端状态码
const statusMap = {
  'unassigned': 0,  // 待分配
  'pending': 1,     // 待处理（进行中但未回复）
  'processing': 1,  // 处理中
  'completed': 2    // 已完成
}

// 计算年龄
const calculateAge = (birthDate) => {
  if (!birthDate) return '-'
  const birth = new Date(birthDate)
  const now = new Date()
  return now.getFullYear() - birth.getFullYear()
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 16)
}

// 获取状态类型
const getStatusType = (status) => {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return map[status] || 'info'
}

// 获取状态名称
const getStatusName = (status) => {
  const map = { 0: '待分配', 1: '进行中', 2: '已完成', 3: '已取消' }
  return map[status] || '未知'
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getConsultationList({
      ...queryParams,
      status: statusMap[activeTab.value]
    })
    consultationList.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
    
    // 获取待处理数量
    if (res.data?.pendingCount !== undefined) {
      pendingCount.value = res.data.pendingCount
    }
    
    // 获取待分配数量
    if (res.data?.unassignedCount !== undefined) {
      unassignedCount.value = res.data.unassignedCount
    }
  } catch (error) {
    console.error('获取问诊列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  queryParams.current = 1
  getList()
}

const handleReply = async (item) => {
  currentItem.value = { ...item, messages: [] }
  replyForm.content = ''
  replyDialogVisible.value = true
  
  // 加载消息历史
  try {
    const res = await getConsultationMessages(item.id)
    if (res.data && currentItem.value) {
      currentItem.value.messages = res.data
    }
  } catch (error) {
    console.error('获取消息历史失败:', error)
  }
}

const useQuickReply = (reply) => {
  replyForm.content = reply
}

const handleSendReply = async () => {
  await replyFormRef.value.validate()
  try {
    await replyConsultation(currentItem.value.id, { 
      content: replyForm.content,
      senderType: 2 // 医生发送
    })
    ElMessage.success('回复已发送')
    replyDialogVisible.value = false
    getList()
  } catch (error) {
    console.error('回复失败:', error)
    ElMessage.error('回复失败')
  }
}

const handleComplete = async () => {
  try {
    await completeConsultation(currentItem.value.id, { conclusion: replyForm.content || '问诊已完成' })
    ElMessage.success('问诊已结束')
    replyDialogVisible.value = false
    getList()
  } catch (error) {
    console.error('结束问诊失败:', error)
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  getList()
  initSpeechRecognition()
})

onUnmounted(() => {
  if (recognition) {
    recognition.stop()
    recognition = null
  }
})
</script>

<style lang="scss" scoped>
.tab-badge {
  margin-left: 4px;
}

.consultation-list {
  margin: 20px 0;
  min-height: 200px;
}

.empty-tip {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px 0;
}

.consultation-item {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
  
  &:hover {
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  }
  
  .item-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
    
    .patient-info {
      display: flex;
      align-items: center;
      
      .info {
        margin-left: 12px;
        
        .name {
          font-weight: 500;
        }
        
        .meta {
          font-size: 12px;
          color: #909399;
        }
      }
    }
    
    .time {
      font-size: 13px;
      color: #909399;
    }
  }
  
  .item-content {
    margin-bottom: 12px;
    
    .subject {
      font-weight: 500;
      margin-bottom: 8px;
    }
    
    .description {
      color: #606266;
      line-height: 1.5;
    }
  }
  
  .item-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

.mr-1 {
  margin-right: 4px;
}

.message-list {
  max-height: 200px;
  overflow-y: auto;
  
  .message-item {
    display: flex;
    margin-bottom: 16px;
    
    &.patient {
      .message-content {
        background: #f5f7fa;
      }
    }
    
    &.doctor {
      flex-direction: row-reverse;
      
      .message-content {
        background: #ecf5ff;
        margin-right: 12px;
        margin-left: 0;
      }
    }
    
    .message-content {
      margin-left: 12px;
      padding: 10px 14px;
      border-radius: 8px;
      max-width: 70%;
      
      .message-text {
        line-height: 1.5;
      }
      
      .message-time {
        font-size: 11px;
        color: #909399;
        margin-top: 4px;
      }
    }
  }
}

.quick-reply {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  
  .quick-item {
    cursor: pointer;
    
    &:hover {
      background: #409eff;
      color: white;
    }
  }
}

.input-with-voice {
  position: relative;
  
  .voice-btn {
    position: absolute;
    right: 10px;
    bottom: 10px;
    z-index: 10;
    
    &.recording {
      animation: pulse 1.5s infinite;
    }
  }
}

.recording-hint {
  display: flex;
  align-items: center;
  margin-top: 8px;
  color: #f56c6c;
  font-size: 13px;
  
  .recording-dot {
    width: 8px;
    height: 8px;
    background: #f56c6c;
    border-radius: 50%;
    margin-right: 8px;
    animation: blink 1s infinite;
  }
}

.voice-unsupported {
  margin-top: 8px;
  color: #909399;
  font-size: 12px;
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(245, 108, 108, 0.7);
  }
  70% {
    box-shadow: 0 0 0 10px rgba(245, 108, 108, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(245, 108, 108, 0);
  }
}

@keyframes blink {
  0%, 50% {
    opacity: 1;
  }
  51%, 100% {
    opacity: 0.3;
  }
}

.el-pagination {
  margin-top: 20px;
}
</style>
