<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <span>家属沟通</span>
      </template>

      <el-row :gutter="20">
        <!-- 左侧：家属列表 -->
        <el-col :span="8">
          <div class="family-list">
            <el-input v-model="searchKeyword" placeholder="搜索家属姓名" prefix-icon="Search" clearable class="search-input" />
            
            <div class="list-content">
              <div
                v-for="family in filteredFamilyList"
                :key="family.id"
                :class="['family-item', { active: selectedFamily?.id === family.id }]"
                @click="selectFamily(family)"
              >
                <el-avatar :size="40">{{ family.name.charAt(0) }}</el-avatar>
                <div class="family-info">
                  <div class="name">{{ family.name }}</div>
                  <div class="elderly">关联老人：{{ family.elderlyName }}</div>
                </div>
                <el-badge v-if="family.unread > 0" :value="family.unread" class="unread-badge" />
              </div>
            </div>
          </div>
        </el-col>

        <!-- 右侧：沟通记录 -->
        <el-col :span="16">
          <div v-if="!selectedFamily" class="no-selected">
            <el-empty description="请选择一位家属开始沟通" />
          </div>

          <div v-else class="chat-container">
            <!-- 头部信息 -->
            <div class="chat-header">
              <div class="header-left">
                <el-avatar :size="36">{{ selectedFamily.name.charAt(0) }}</el-avatar>
                <div class="header-info">
                  <div class="name">{{ selectedFamily.name }}</div>
                  <div class="phone">{{ selectedFamily.phone }}</div>
                </div>
              </div>
  
            </div>

            <!-- 老人信息 -->
            <div class="elderly-info-bar">
              <span>关联老人：</span>
              <el-tag>{{ selectedFamily.elderlyName }}</el-tag>
              <span class="elderly-status">
                健康状态：
                <el-tag :type="getRiskType(selectedFamily.elderlyRisk)" size="small">
                  {{ getRiskLabel(selectedFamily.elderlyRisk) }}
                </el-tag>
              </span>
            </div>

            <!-- 消息列表 -->
            <div class="message-list" ref="messageListRef">
              <div
                v-for="msg in messageList"
                :key="msg.id"
                :class="['message-item', msg.type]"
              >
                <div class="message-content">
                  <div class="message-text">{{ msg.content }}</div>
                  <div class="message-time">{{ msg.time }}</div>
                </div>
              </div>
            </div>

            <!-- 输入区域 -->
            <div class="input-area">
              <el-input
                v-model="inputMessage"
                type="textarea"
                :rows="3"
                placeholder="输入消息..."
                @keydown.enter.exact.prevent="sendMessage"
              />
              <div class="input-actions">
                <div class="left-actions">
                  <el-button type="primary" @click="sendMessage" :disabled="!inputMessage.trim()">
                    发送消息
                  </el-button>
                  <el-button 
                    :type="isRecording ? 'danger' : (isProcessing ? 'warning' : 'default')" 
                    @click="toggleVoiceInput"
                    :disabled="isProcessing"
                  >
                    <el-icon v-if="isProcessing" class="is-loading"><Loading /></el-icon>
                    <el-icon v-else><Microphone /></el-icon>
                    {{ isProcessing ? '识别中...' : (isRecording ? '停止录音' : '语音输入') }}
                  </el-button>
                </div>
                <span class="tip">Enter 发送</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 快捷回复 -->
    <el-card class="quick-reply-card" v-if="selectedFamily">
      <template #header>快捷回复</template>
      <div class="quick-reply-list">
        <el-tag
          v-for="(reply, index) in quickReplies"
          :key="index"
          class="quick-reply-item"
          @click="useQuickReply(reply)"
        >
          {{ reply }}
        </el-tag>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, nextTick, onMounted, onUnmounted } from 'vue'

let pollingTimer = null
import { ElMessage } from 'element-plus'
import { Microphone, Loading } from '@element-plus/icons-vue'
import { getContactList, getMessages, sendMessage as sendMessageApi } from '@/api/contact'
import { recognizeSpeech } from '@/api/ai'


const searchKeyword = ref('')
const familyList = ref([])
const selectedFamily = ref(null)
const messageList = ref([])
const inputMessage = ref('')
const messageListRef = ref(null)

// 语音输入相关（前端录音 + 后端离线识别）
const isRecording = ref(false)
const isProcessing = ref(false)

// 录音相关变量
let audioContext = null
let mediaStream = null
let sourceNode = null
let processorNode = null
let audioChunks = []

const toggleVoiceInput = async () => {
  if (isProcessing.value) {
    ElMessage.warning('正在识别中，请稍候...')
    return
  }

  if (isRecording.value) {
    await stopVoiceRecording()
  } else {
    await startVoiceRecording()
  }
}

const startVoiceRecording = async () => {
  // 请求麦克风权限
  try {
    mediaStream = await navigator.mediaDevices.getUserMedia({
      audio: {
        channelCount: 1,
        echoCancellation: true,
        noiseSuppression: true
      }
    })
  } catch (error) {
    console.error('获取麦克风失败:', error)
    if (error.name === 'NotAllowedError' || error.name === 'PermissionDeniedError') {
      ElMessage.error('麦克风权限被拒绝，请在浏览器地址栏左侧点击图标允许麦克风访问')
    } else if (error.name === 'NotFoundError') {
      ElMessage.error('未找到麦克风设备，请检查麦克风是否正确连接')
    } else {
      ElMessage.error('无法访问麦克风: ' + error.message)
    }
    return
  }

  try {
    audioContext = new (window.AudioContext || window.webkitAudioContext)()
    sourceNode = audioContext.createMediaStreamSource(mediaStream)
    processorNode = audioContext.createScriptProcessor(4096, 1, 1)
    audioChunks = []

    processorNode.onaudioprocess = (event) => {
      const channelData = event.inputBuffer.getChannelData(0)
      audioChunks.push(new Float32Array(channelData))
    }

    sourceNode.connect(processorNode)
    processorNode.connect(audioContext.destination)

    isRecording.value = true
    ElMessage.success('开始录音，请说话，说完后点击停止按钮')
  } catch (error) {
    console.error('初始化录音失败:', error)
    ElMessage.error('初始化录音失败')
    cleanupAudioResources()
  }
}

const stopVoiceRecording = async () => {
  isRecording.value = false
  const sampleRate = audioContext ? audioContext.sampleRate : 44100
  cleanupAudioResources()

  if (audioChunks.length === 0) {
    ElMessage.warning('未捕获到音频数据')
    return
  }

  const totalLength = audioChunks.reduce((acc, chunk) => acc + chunk.length, 0)
  if (totalLength < sampleRate * 0.3) {
    ElMessage.warning('录音时间太短，请说长一些')
    audioChunks = []
    return
  }

  // 合并音频数据
  const mergedData = new Float32Array(totalLength)
  let offset = 0
  for (const chunk of audioChunks) {
    mergedData.set(chunk, offset)
    offset += chunk.length
  }
  audioChunks = []

  // 降采样到 16kHz
  const targetSampleRate = 16000
  const downsampled = downsampleBuffer(mergedData, sampleRate, targetSampleRate)

  // 转换为 WAV
  const wavBlob = createWavBlob(downsampled, targetSampleRate)

  // 发送到后端识别
  isProcessing.value = true
  try {
    const result = await recognizeSpeech(wavBlob)
    if (result.code === 200 && result.data?.text) {
      inputMessage.value = inputMessage.value
        ? inputMessage.value + result.data.text
        : result.data.text
      ElMessage.success('语音识别完成')
    } else {
      ElMessage.warning(result.message || '未识别到语音内容')
    }
  } catch (error) {
    console.error('语音识别请求失败:', error)
    ElMessage.error('语音识别失败: ' + (error.message || '请检查 AI 服务是否正常运行'))
  } finally {
    isProcessing.value = false
  }
}

const downsampleBuffer = (buffer, fromRate, toRate) => {
  if (fromRate === toRate) return buffer
  if (fromRate < toRate) return buffer
  const ratio = fromRate / toRate
  const newLength = Math.round(buffer.length / ratio)
  const result = new Float32Array(newLength)
  for (let i = 0; i < newLength; i++) {
    const srcPos = i * ratio
    const srcIndex = Math.floor(srcPos)
    const fraction = srcPos - srcIndex
    result[i] = srcIndex + 1 < buffer.length
      ? buffer[srcIndex] * (1 - fraction) + buffer[srcIndex + 1] * fraction
      : buffer[srcIndex] || 0
  }
  return result
}

const createWavBlob = (samples, sampleRate) => {
  const bitsPerSample = 16
  const dataSize = samples.length * 2
  const buffer = new ArrayBuffer(44 + dataSize)
  const view = new DataView(buffer)

  const writeStr = (offset, str) => {
    for (let i = 0; i < str.length; i++) view.setUint8(offset + i, str.charCodeAt(i))
  }

  writeStr(0, 'RIFF')
  view.setUint32(4, 36 + dataSize, true)
  writeStr(8, 'WAVE')
  writeStr(12, 'fmt ')
  view.setUint32(16, 16, true)
  view.setUint16(20, 1, true)
  view.setUint16(22, 1, true)
  view.setUint32(24, sampleRate, true)
  view.setUint32(28, sampleRate * 2, true)
  view.setUint16(32, 2, true)
  view.setUint16(34, bitsPerSample, true)
  writeStr(36, 'data')
  view.setUint32(40, dataSize, true)

  let writeOffset = 44
  for (let i = 0; i < samples.length; i++) {
    const s = Math.max(-1, Math.min(1, samples[i]))
    view.setInt16(writeOffset, s < 0 ? s * 0x8000 : s * 0x7FFF, true)
    writeOffset += 2
  }

  return new Blob([buffer], { type: 'audio/wav' })
}

const cleanupAudioResources = () => {
  if (processorNode) { try { processorNode.disconnect() } catch (e) { /* */ } processorNode = null }
  if (sourceNode) { try { sourceNode.disconnect() } catch (e) { /* */ } sourceNode = null }
  if (mediaStream) { mediaStream.getTracks().forEach(t => t.stop()); mediaStream = null }
  if (audioContext && audioContext.state !== 'closed') { try { audioContext.close() } catch (e) { /* */ } audioContext = null }
}

onUnmounted(() => {
  if (pollingTimer) { clearInterval(pollingTimer); pollingTimer = null }
  cleanupAudioResources()
  audioChunks = []
})

const quickReplies = [
  '您好，老人今天健康状况良好。',
  '已收到，我会尽快安排上门服务。',
  '提醒您，老人该按时服药了。',
  '今天的随访已完成，一切正常。',
  '有任何问题随时联系我。'
]

const filteredFamilyList = computed(() => {
  if (!searchKeyword.value) return familyList.value
  return familyList.value.filter(f => 
    f.name.includes(searchKeyword.value) || 
    f.elderlyName.includes(searchKeyword.value)
  )
})

const getRiskType = (level) => {
  const map = { high: 'danger', medium: 'warning', low: 'success' }
  return map[level] || 'info'
}

const getRiskLabel = (level) => {
  const map = { high: '高风险', medium: '中风险', low: '低风险' }
  return map[level] || '正常'
}

const selectFamily = (family) => {
  selectedFamily.value = family
  loadMessages(family)
}

const loadMessages = async (family) => {
  try {
    const res = await getMessages(family.id, family.elderlyId)
    if (res.data) {
      messageList.value = res.data
      // 后端已标记已读，清除本地未读数
      family.unread = 0
    }
  } catch (error) {
    console.error('获取消息失败:', error)
  }
  
  nextTick(() => {
    scrollToBottom()
  })
}

const scrollToBottom = () => {
  if (messageListRef.value) {
    messageListRef.value.scrollTop = messageListRef.value.scrollHeight
  }
}

const sendMessage = async () => {
  if (!inputMessage.value.trim()) return
  
  try {
    await sendMessageApi({
      contactId: selectedFamily.value.id,
      elderlyId: selectedFamily.value.elderlyId,
      content: inputMessage.value
    })
    
    messageList.value.push({
      id: Date.now(),
      type: 'sent',
      content: inputMessage.value,
      time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
    })
    
    inputMessage.value = ''
    
    nextTick(() => {
      scrollToBottom()
    })
  } catch (error) {
    console.error('发送失败:', error)
    ElMessage.error('发送失败')
  }
}

const useQuickReply = (reply) => {
  inputMessage.value = reply
}

onMounted(async () => {
  try {
    const res = await getContactList()
    if (res.data) {
      familyList.value = res.data
    }
  } catch (error) {
    console.error('获取联系人列表失败:', error)
  }
  // 每 3 秒轮询新消息
  pollingTimer = setInterval(() => {
    if (selectedFamily.value) loadMessages(selectedFamily.value)
  }, 3000)
})
</script>

<style lang="scss" scoped>
.family-list {
  height: 600px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  
  .search-input {
    padding: 12px;
    border-bottom: 1px solid #ebeef5;
  }
  
  .list-content {
    height: calc(100% - 60px);
    overflow-y: auto;
  }
  
  .family-item {
    display: flex;
    align-items: center;
    padding: 12px;
    cursor: pointer;
    border-bottom: 1px solid #f5f5f5;
    
    &:hover {
      background-color: #f5f7fa;
    }
    
    &.active {
      background-color: #ecf5ff;
    }
    
    .family-info {
      flex: 1;
      margin-left: 12px;
      
      .name {
        font-weight: 500;
      }
      
      .elderly {
        font-size: 12px;
        color: #909399;
        margin-top: 4px;
      }
    }
  }
}

.no-selected {
  height: 600px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #ebeef5;
  border-radius: 4px;
}

.chat-container {
  height: 600px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  display: flex;
  flex-direction: column;
  
  .chat-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;
    border-bottom: 1px solid #ebeef5;
    
    .header-left {
      display: flex;
      align-items: center;
      
      .header-info {
        margin-left: 12px;
        
        .name {
          font-weight: 500;
        }
        
        .phone {
          font-size: 12px;
          color: #909399;
        }
      }
    }
  }
  
  .elderly-info-bar {
    padding: 8px 16px;
    background: #f5f7fa;
    font-size: 13px;
    
    .elderly-status {
      margin-left: 16px;
    }
  }
  
  .message-list {
    flex: 1;
    padding: 16px;
    overflow-y: auto;
    background: #f9f9f9;
    
    .message-item {
      margin-bottom: 16px;
      display: flex;
      
      &.sent {
        justify-content: flex-end;
        
        .message-content {
          background: #409eff;
          color: white;
          
          .message-time {
            color: rgba(255, 255, 255, 0.8);
          }
        }
      }
      
      &.received {
        justify-content: flex-start;
        
        .message-content {
          background: white;
        }
      }
      
      .message-content {
        max-width: 70%;
        padding: 10px 14px;
        border-radius: 8px;
        box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
        
        .message-text {
          line-height: 1.5;
        }
        
        .message-time {
          font-size: 11px;
          color: #909399;
          text-align: right;
          margin-top: 4px;
        }
      }
    }
  }
  
  .input-area {
    padding: 12px;
    border-top: 1px solid #ebeef5;
    background: white;
    
    .input-actions {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-top: 8px;
      
      .left-actions {
        display: flex;
        gap: 8px;
      }
      
      .tip {
        font-size: 12px;
        color: #909399;
      }
    }
  }
}

.quick-reply-card {
  margin-top: 20px;
  
  .quick-reply-list {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    
    .quick-reply-item {
      cursor: pointer;
      
      &:hover {
        background-color: #409eff;
        color: white;
      }
    }
  }
}
</style>
