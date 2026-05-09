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
            正在录音，请说话...说完后点击停止按钮
          </div>
          <div v-if="isProcessing && voiceTarget === 'description'" class="processing-hint">
            <el-icon class="is-loading"><Loading /></el-icon>
            正在识别语音，请稍候...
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
            正在录音，请说话...说完后点击停止按钮
          </div>
          <div v-if="isProcessing && voiceTarget === 'reply'" class="processing-hint">
            <el-icon class="is-loading"><Loading /></el-icon>
            正在识别语音，请稍候...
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
import { Plus, Search, Microphone, VideoPause, Loading } from '@element-plus/icons-vue'
import { getConsultationList, createConsultation, getConsultationDetail, replyConsultation } from '@/api/consultation'
import { recognizeSpeech } from '@/api/ai'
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

// ========== 语音输入功能（前端录音 + 后端离线识别）==========
const isRecording = ref(false)
const isProcessing = ref(false) // 正在后端识别中
const voiceTarget = ref('') // 'description' 或 'reply'

// 录音相关变量
let audioContext = null
let mediaStream = null
let sourceNode = null
let processorNode = null
let audioChunks = [] // 存储录音的 PCM 数据

/**
 * 切换语音输入状态
 */
const toggleVoiceInput = async (target) => {
  if (isProcessing.value) {
    ElMessage.warning('正在识别中，请稍候...')
    return
  }

  if (isRecording.value) {
    await stopRecording()
  } else {
    voiceTarget.value = target
    await startRecording()
  }
}

/**
 * 开始录音 - 使用 AudioContext 采集原始 PCM 数据
 */
const startRecording = async () => {
  // 1. 请求麦克风权限并获取音频流
  try {
    mediaStream = await navigator.mediaDevices.getUserMedia({
      audio: {
        channelCount: 1,       // 单声道
        sampleRate: 16000,     // 16kHz（浏览器可能忽略此设置）
        echoCancellation: true,
        noiseSuppression: true
      }
    })
  } catch (error) {
    console.error('获取麦克风失败:', error)
    if (error.name === 'NotAllowedError' || error.name === 'PermissionDeniedError') {
      ElMessage.error('麦克风权限被拒绝，请在浏览器地址栏左侧点击图标允许麦克风访问')
    } else if (error.name === 'NotFoundError') {
      ElMessage.error('未检到麦克风设备，请检查麦克风是否正确连接')
    } else {
      ElMessage.error('无法访问麦克风: ' + error.message)
    }
    return
  }

  // 2. 创建 AudioContext 用于采集原始 PCM 数据
  try {
    audioContext = new (window.AudioContext || window.webkitAudioContext)()
    sourceNode = audioContext.createMediaStreamSource(mediaStream)

    // ScriptProcessorNode 采集音频数据（bufferSize=4096, 1输入通道, 1输出通道）
    processorNode = audioContext.createScriptProcessor(4096, 1, 1)
    audioChunks = []

    processorNode.onaudioprocess = (event) => {
      const channelData = event.inputBuffer.getChannelData(0)
      // 复制一份数据（因为 buffer 会被重用）
      audioChunks.push(new Float32Array(channelData))
    }

    sourceNode.connect(processorNode)
    processorNode.connect(audioContext.destination)

    isRecording.value = true
    ElMessage.success('开始录音，请对着麦克风说话，说完后点击停止按钮')
  } catch (error) {
    console.error('初始化录音失败:', error)
    ElMessage.error('初始化录音失败')
    cleanupAudioResources()
  }
}

/**
 * 停止录音并发送到后端识别
 */
const stopRecording = async () => {
  isRecording.value = false

  // 1. 停止录音并释放资源
  const sampleRate = audioContext ? audioContext.sampleRate : 44100
  cleanupAudioResources()

  // 2. 检查是否有录音数据
  if (audioChunks.length === 0) {
    ElMessage.warning('未捕获到音频数据，请确保麦克风正常工作')
    voiceTarget.value = ''
    return
  }

  // 3. 合并所有音频块
  const totalLength = audioChunks.reduce((acc, chunk) => acc + chunk.length, 0)
  if (totalLength < sampleRate * 0.3) {
    // 录音时间不到 0.3 秒
    ElMessage.warning('录音时间太短，请说长一些')
    audioChunks = []
    voiceTarget.value = ''
    return
  }

  const mergedData = new Float32Array(totalLength)
  let offset = 0
  for (const chunk of audioChunks) {
    mergedData.set(chunk, offset)
    offset += chunk.length
  }
  audioChunks = [] // 释放内存

  // 4. 降采样到 16kHz（Vosk 后端需要）
  const targetSampleRate = 16000
  const downsampledData = downsampleBuffer(mergedData, sampleRate, targetSampleRate)

  // 5. 转换为 16bit PCM 并创建 WAV 文件
  const wavBlob = createWavBlob(downsampledData, targetSampleRate)

  // 6. 发送到后端进行识别
  isProcessing.value = true
  try {
    const result = await recognizeSpeech(wavBlob)

    if (result.code === 200 && result.data?.text) {
      const text = result.data.text
      // 将识别结果追加到对应输入框
      if (voiceTarget.value === 'description') {
        form.description = form.description ? form.description + text : text
      } else if (voiceTarget.value === 'reply') {
        replyContent.value = replyContent.value ? replyContent.value + text : text
      }
      ElMessage.success('语音识别完成')
    } else {
      ElMessage.warning(result.message || '未识别到语音内容，请重试')
    }
  } catch (error) {
    console.error('语音识别请求失败:', error)
    ElMessage.error('语音识别失败: ' + (error.message || '请检查 AI 服务是否正常运行'))
  } finally {
    isProcessing.value = false
    voiceTarget.value = ''
  }
}

/**
 * 降采样音频数据
 */
const downsampleBuffer = (buffer, fromSampleRate, toSampleRate) => {
  if (fromSampleRate === toSampleRate) {
    return buffer
  }
  if (fromSampleRate < toSampleRate) {
    console.warn('目标采样率高于源采样率，不进行降采样')
    return buffer
  }

  const ratio = fromSampleRate / toSampleRate
  const newLength = Math.round(buffer.length / ratio)
  const result = new Float32Array(newLength)

  // 使用线性插值进行高质量降采样
  for (let i = 0; i < newLength; i++) {
    const srcPos = i * ratio
    const srcIndex = Math.floor(srcPos)
    const fraction = srcPos - srcIndex

    if (srcIndex + 1 < buffer.length) {
      result[i] = buffer[srcIndex] * (1 - fraction) + buffer[srcIndex + 1] * fraction
    } else {
      result[i] = buffer[srcIndex] || 0
    }
  }

  return result
}

/**
 * 将 Float32 PCM 数据创建为 WAV Blob
 */
const createWavBlob = (samples, sampleRate) => {
  const numChannels = 1
  const bitsPerSample = 16
  const byteRate = sampleRate * numChannels * bitsPerSample / 8
  const blockAlign = numChannels * bitsPerSample / 8
  const dataSize = samples.length * (bitsPerSample / 8)
  const bufferSize = 44 + dataSize

  const buffer = new ArrayBuffer(bufferSize)
  const view = new DataView(buffer)

  // WAV 文件头
  writeString(view, 0, 'RIFF')
  view.setUint32(4, bufferSize - 8, true)
  writeString(view, 8, 'WAVE')

  // fmt 子块
  writeString(view, 12, 'fmt ')
  view.setUint32(16, 16, true)               // fmt 块大小
  view.setUint16(20, 1, true)                // PCM 格式
  view.setUint16(22, numChannels, true)      // 通道数
  view.setUint32(24, sampleRate, true)       // 采样率
  view.setUint32(28, byteRate, true)         // 字节率
  view.setUint16(32, blockAlign, true)       // 块对齐
  view.setUint16(34, bitsPerSample, true)    // 位深

  // data 子块
  writeString(view, 36, 'data')
  view.setUint32(40, dataSize, true)

  // 写入 PCM 数据 (Float32 → Int16)
  let writeOffset = 44
  for (let i = 0; i < samples.length; i++) {
    // 限幅到 [-1, 1]，然后转换为 16bit 整数
    const s = Math.max(-1, Math.min(1, samples[i]))
    const val = s < 0 ? s * 0x8000 : s * 0x7FFF
    view.setInt16(writeOffset, val, true)
    writeOffset += 2
  }

  return new Blob([buffer], { type: 'audio/wav' })
}

const writeString = (view, offset, str) => {
  for (let i = 0; i < str.length; i++) {
    view.setUint8(offset + i, str.charCodeAt(i))
  }
}

/**
 * 清理音频相关资源
 */
const cleanupAudioResources = () => {
  if (processorNode) {
    try {
      processorNode.disconnect()
    } catch (e) { /* ignore */ }
    processorNode = null
  }
  if (sourceNode) {
    try {
      sourceNode.disconnect()
    } catch (e) { /* ignore */ }
    sourceNode = null
  }
  if (mediaStream) {
    mediaStream.getTracks().forEach(track => track.stop())
    mediaStream = null
  }
  if (audioContext && audioContext.state !== 'closed') {
    try {
      audioContext.close()
    } catch (e) { /* ignore */ }
    audioContext = null
  }
}

const getStatusType = (status) => {
  const map = { pending: 'warning', replied: 'success', completed: 'info' }
  return map[status] || 'info'
}

const getStatusName = (status) => {
  const map = { pending: '待回复', replied: '已回复', completed: '已完成' }
  return map[status] || status
}

const getStatusFromCode = (code) => {
  const map = { 0: 'pending', 1: 'replied', 2: 'completed', 3: 'cancelled' }
  return map[code] || 'pending'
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

let consultationPollingTimer = null

onMounted(() => {
  getList()
  fetchElderlyList()
  // 每 3 秒轮询当前问诊的新回复
  consultationPollingTimer = setInterval(async () => {
    if (currentConsultation.value && currentConsultation.value.id) {
      try {
        const res = await getConsultationDetail(currentConsultation.value.id)
        if (res.data) {
          currentConsultation.value = {
            ...currentConsultation.value,
            replies: res.data.replies || res.data.messages || [],
            status: getStatusFromCode(res.data.status)
          }
        }
      } catch (e) { /* ignore polling errors */ }
    }
  }, 3000)
})

onUnmounted(() => {
  if (consultationPollingTimer) { clearInterval(consultationPollingTimer); consultationPollingTimer = null }
  cleanupAudioResources()
  audioChunks = []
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

.processing-hint {
  display: flex;
  align-items: center;
  margin-top: 8px;
  color: #409eff;
  font-size: 13px;
  gap: 6px;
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
