<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>问诊记录</span>
          <el-button type="primary" @click="handleNewConsultation">
            <el-icon><Plus /></el-icon>发起问诊
          </el-button>
        </div>
      </template>

      <!-- 筛选区域 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="选择老人">
          <el-select v-model="queryParams.elderlyId" placeholder="全部" clearable>
            <el-option v-for="item in elderlyList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="问诊状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable>
            <el-option label="待回复" value="pending" />
            <el-option label="已回复" value="replied" />
            <el-option label="已完成" value="completed" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 问诊列表 -->
      <el-table :data="consultationList" v-loading="loading" border>
        <el-table-column prop="elderlyName" label="老人姓名" width="100" />
        <el-table-column prop="subject" label="问诊主题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="doctorName" label="接诊医生" width="100" />
        <el-table-column prop="createTime" label="发起时间" width="160" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusName(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="getList"
        @current-change="getList"
      />
    </el-card>

    <!-- 发起问诊对话框 -->
    <el-dialog v-model="newDialogVisible" title="发起问诊" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="选择老人" prop="elderlyId">
          <el-select v-model="form.elderlyId" placeholder="请选择">
            <el-option v-for="item in elderlyList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="问诊主题" prop="subject">
          <el-input v-model="form.subject" placeholder="请简要描述问诊主题" />
        </el-form-item>
        <el-form-item label="症状描述" prop="description">
          <div class="input-with-voice">
            <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请详细描述症状" />
            <el-tooltip :content="isRecording ? '点击停止' : '点击开始语音输入'" placement="top">
              <el-button 
                :type="isRecording ? 'danger' : 'primary'" 
                circle 
                class="voice-btn"
                :class="{ recording: isRecording }"
                @click="toggleVoiceInput('description')"
              >
                <el-icon v-if="isRecording"><VideoPause /></el-icon>
                <el-icon v-else><Microphone /></el-icon>
              </el-button>
            </el-tooltip>
          </div>
          <div v-if="isRecording && voiceTarget === 'description'" class="recording-hint">
            <span class="recording-dot"></span>
            正在录音，请说话...
          </div>
        </el-form-item>
        <el-form-item label="相关图片">
          <el-upload
            action="#"
            list-type="picture-card"
            :auto-upload="false"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="newDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="问诊详情" width="700px">
      <div v-if="currentConsultation" class="consultation-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="老人姓名">{{ currentConsultation.elderlyName }}</el-descriptions-item>
          <el-descriptions-item label="接诊医生">{{ currentConsultation.doctorName || '系统分配中' }}</el-descriptions-item>
          <el-descriptions-item label="发起时间">{{ currentConsultation.createTime }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(currentConsultation.status)">{{ getStatusName(currentConsultation.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="问诊主题" :span="2">{{ currentConsultation.subject }}</el-descriptions-item>
          <el-descriptions-item label="症状描述" :span="2">{{ currentConsultation.description }}</el-descriptions-item>
        </el-descriptions>

        <el-divider v-if="currentConsultation.replies?.length">问诊回复</el-divider>

        <div v-for="reply in currentConsultation.replies" :key="reply.id" class="reply-item">
          <div class="reply-header">
            <span class="doctor">{{ reply.doctorName }}</span>
            <span class="time">{{ reply.time }}</span>
          </div>
          <div class="reply-content">{{ reply.content }}</div>
        </div>

        <div v-if="currentConsultation.status !== 'completed'" class="reply-form">
          <div class="input-with-voice">
            <el-input v-model="replyContent" type="textarea" :rows="3" placeholder="输入追问内容..." />
            <el-tooltip :content="isRecording ? '点击停止' : '点击开始语音输入'" placement="top">
              <el-button 
                :type="isRecording ? 'danger' : 'primary'" 
                circle 
                class="voice-btn"
                :class="{ recording: isRecording }"
                @click="toggleVoiceInput('reply')"
              >
                <el-icon v-if="isRecording"><VideoPause /></el-icon>
                <el-icon v-else><Microphone /></el-icon>
              </el-button>
            </el-tooltip>
          </div>
          <div v-if="isRecording && voiceTarget === 'reply'" class="recording-hint">
            <span class="recording-dot"></span>
            正在录音，请说话...
          </div>
          <el-button type="primary" style="margin-top: 10px;" @click="handleReply">发送</el-button>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Search, Microphone, VideoPause } from '@element-plus/icons-vue'
import { getConsultationList, createConsultation, getConsultationDetail, replyConsultation } from '@/api/consultation'
import { getFamilyElderlyList } from '@/api/elderly'

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  elderlyId: '',
  status: ''
})

const loading = ref(false)
const total = ref(0)
const consultationList = ref([])
const elderlyList = ref([])

const newDialogVisible = ref(false)
const formRef = ref()
const form = reactive({
  elderlyId: null,
  subject: '',
  description: ''
})

const rules = {
  elderlyId: [{ required: true, message: '请选择老人', trigger: 'change' }],
  subject: [{ required: true, message: '请输入问诊主题', trigger: 'blur' }],
  description: [{ required: true, message: '请描述症状', trigger: 'blur' }]
}

const detailDialogVisible = ref(false)
const currentConsultation = ref(null)
const replyContent = ref('')

// ========== 语音输入功能 ==========
const isRecording = ref(false)
const voiceTarget = ref('') // 'description' 或 'reply'
let recognition = null

const initSpeechRecognition = () => {
  const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition
  if (!SpeechRecognition) {
    return
  }
  
  recognition = new SpeechRecognition()
  recognition.continuous = true
  recognition.interimResults = true
  recognition.lang = 'zh-CN'
  
  recognition.onresult = (event) => {
    let finalTranscript = ''
    
    for (let i = event.resultIndex; i < event.results.length; i++) {
      const transcript = event.results[i][0].transcript
      if (event.results[i].isFinal) {
        finalTranscript += transcript
      }
    }
    
    if (finalTranscript) {
      if (voiceTarget.value === 'description') {
        form.description += finalTranscript
      } else if (voiceTarget.value === 'reply') {
        replyContent.value += finalTranscript
      }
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
      try {
        recognition.start()
      } catch (e) {
        isRecording.value = false
      }
    }
  }
}

const toggleVoiceInput = (target) => {
  const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition
  if (!SpeechRecognition) {
    ElMessage.warning('您的浏览器不支持语音输入功能')
    return
  }
  
  if (isRecording.value) {
    stopRecording()
  } else {
    voiceTarget.value = target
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
  voiceTarget.value = ''
  ElMessage.info('语音输入已停止')
}

const getStatusType = (status) => {
  const map = { pending: 'warning', replied: 'success', completed: 'info' }
  return map[status] || 'info'
}

const getStatusName = (status) => {
  const map = { pending: '待回复', replied: '已回复', completed: '已完成' }
  return map[status] || status
}

const getList = async () => {
  loading.value = true
  try {
    // 转换状态值：前端字符串 -> 后端数字
    const statusMap = { pending: 0, replied: 1, completed: 2 }
    const params = {
      current: queryParams.pageNum,
      size: queryParams.pageSize
    }
    if (queryParams.elderlyId) {
      params.elderlyId = queryParams.elderlyId
    }
    if (queryParams.status) {
      params.status = statusMap[queryParams.status] ?? queryParams.status
    }
    
    const res = await getConsultationList(params)
    // 转换后端数据格式
    consultationList.value = (res.data?.records || res.data?.list || []).map(item => ({
      ...item,
      subject: item.chiefComplaint || item.subject,
      description: item.symptoms || item.description,
      // 转换状态：后端数字 -> 前端字符串
      status: item.status === 0 ? 'pending' : item.status === 1 ? 'replied' : item.status === 2 ? 'completed' : item.status
    }))
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取问诊列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchElderlyList = async () => {
  try {
    const res = await getFamilyElderlyList()
    elderlyList.value = res.data?.records || res.data?.list || res.data || []
  } catch (error) {
    console.error('获取老人列表失败:', error)
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const handleNewConsultation = () => {
  form.elderlyId = null
  form.subject = ''
  form.description = ''
  newDialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    await createConsultation({
      elderlyId: form.elderlyId,
      chiefComplaint: form.subject,
      symptoms: form.description
    })
    ElMessage.success('问诊已提交，等待医生回复')
    newDialogVisible.value = false
    getList()
  } catch (error) {
    console.error('提交问诊失败:', error)
    ElMessage.error('提交失败，请重试')
  }
}

const handleView = (row) => {
  currentConsultation.value = row
  replyContent.value = ''
  detailDialogVisible.value = true
}

const handleReply = async () => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入内容')
    return
  }
  try {
    await replyConsultation(currentConsultation.value.id, {
      content: replyContent.value,
      senderType: 1 // 家属
    })
    ElMessage.success('已发送')
    replyContent.value = ''
    // 刷新详情
    const res = await getConsultationDetail(currentConsultation.value.id)
    if (res.data) {
      currentConsultation.value = {
        ...res.data,
        subject: res.data.chiefComplaint || res.data.subject,
        description: res.data.symptoms || res.data.description,
        status: res.data.status === 0 ? 'pending' : res.data.status === 1 ? 'replied' : 'completed'
      }
    }
  } catch (error) {
    console.error('发送失败:', error)
    ElMessage.error('发送失败')
  }
}

onMounted(() => {
  getList()
  fetchElderlyList()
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
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 16px;
}

.consultation-detail {
  .reply-item {
    background: #f5f7fa;
    padding: 16px;
    border-radius: 8px;
    margin-bottom: 12px;
    
    .reply-header {
      display: flex;
      justify-content: space-between;
      margin-bottom: 8px;
      
      .doctor {
        font-weight: 500;
        color: #409eff;
      }
      
      .time {
        font-size: 12px;
        color: #909399;
      }
    }
    
    .reply-content {
      color: #606266;
      line-height: 1.6;
    }
  }
  
  .reply-form {
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid #ebeef5;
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
</style>
