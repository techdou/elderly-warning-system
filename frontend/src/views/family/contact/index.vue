<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <span>随访人员沟通</span>
      </template>

      <el-row :gutter="20">
        <!-- 左侧：随访人员信息 -->
        <el-col :span="8">
          <div class="worker-card">
            <div class="worker-header">
              <el-avatar :size="60">{{ workerInfo.name?.charAt(0) || '随' }}</el-avatar>
              <div class="worker-info">
                <div class="name">{{ workerInfo.name || '暂无随访人员' }}</div>
                <div class="title">随访人员</div>
              </div>
            </div>

            <el-divider />

            <el-descriptions :column="1" size="small">
              <el-descriptions-item label="负责网格">{{ workerInfo.gridName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="联系电话">{{ workerInfo.phone || '-' }}</el-descriptions-item>
            </el-descriptions>

            <el-divider />

            <div class="elderly-list">
              <div class="list-title">关联老人</div>
              <div v-for="elderly in elderlyList" :key="elderly.id" class="elderly-item">
                <el-avatar :size="32">{{ elderly.name.charAt(0) }}</el-avatar>
                <div class="elderly-info">
                  <span class="name">{{ elderly.name }}</span>
                  <el-tag :type="getRiskType(elderly.riskLevel)" size="small">
                    {{ getRiskLabel(elderly.riskLevel) }}
                  </el-tag>
                </div>
              </div>
            </div>
          </div>
        </el-col>

        <!-- 右侧：沟通记录 -->
        <el-col :span="16">
          <div class="chat-container">
            <!-- 消息列表 -->
            <div class="message-list" ref="messageListRef">
              <el-empty v-if="messageList.length === 0" description="暂无沟通记录" />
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
              <div class="input-with-voice">
                <el-input
                  v-model="inputMessage"
                  type="textarea"
                  :rows="3"
                  placeholder="输入消息...（按 Enter 发送）"
                  @keydown.enter.exact.prevent="sendMessage"
                />
                <el-tooltip :content="isRecording ? '点击停止' : '点击开始语音输入'" placement="top">
                  <el-button
                    :type="isRecording ? 'danger' : 'primary'"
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
                正在录音，请说话...说完后点击停止按钮
              </div>
              <div v-if="isProcessing" class="processing-hint">
                <el-icon class="is-loading"><Loading /></el-icon>
                正在识别语音，请稍候...
              </div>
              <div class="input-actions">
                <el-button type="primary" @click="sendMessage" :disabled="!inputMessage.trim()">
                  发送消息
                </el-button>
                <span class="tip">Enter 发送</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 快捷回复 -->
    <el-card class="quick-reply-card">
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
import { ref, nextTick, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Microphone, VideoPause, Loading } from '@element-plus/icons-vue'
import { getContactList, getMessages, sendMessage as sendMessageApi } from '@/api/contact'
import { recognizeSpeech } from '@/api/ai'

const contactList = ref([])
const selectedContact = ref(null)

const workerInfo = ref({
  name: '',
  phone: '',
  gridName: ''
})

const elderlyList = ref([])
const messageList = ref([])
const inputMessage = ref('')
const messageListRef = ref(null)

// ========== 语音输入功能（前端录音 + 后端离线识别）==========
const isRecording = ref(false)
const isProcessing = ref(false) // 正在后端识别中

// 录音相关变量
let audioContext = null
let mediaStream = null
let sourceNode = null
let processorNode = null
let audioChunks = [] // 存储录音的 PCM 数据

/**
 * 切换语音输入状态
 */
const toggleVoiceInput = async () => {
  if (isProcessing.value) {
    ElMessage.warning('正在识别中，请稍候...')
    return
  }

  if (isRecording.value) {
    await stopRecording()
  } else {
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
      ElMessage.error('未检测到麦克风设备，请检查麦克风是否正确连接')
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
    return
  }

  // 3. 合并所有音频块
  const totalLength = audioChunks.reduce((acc, chunk) => acc + chunk.length, 0)
  if (totalLength < sampleRate * 0.3) {
    // 录音时间不到 0.3 秒
    ElMessage.warning('录音时间太短，请说长一些')
    audioChunks = []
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
      // 将识别结果追加到输入框
      inputMessage.value = inputMessage.value ? inputMessage.value + text : text
      ElMessage.success('语音识别完成')
    } else {
      ElMessage.warning(result.message || '未识别到语音内容，请重试')
    }
  } catch (error) {
    console.error('语音识别请求失败:', error)
    ElMessage.error('语音识别失败: ' + (error.message || '请检查 AI 服务是否正常运行'))
  } finally {
    isProcessing.value = false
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

// ========== 页面业务逻辑 ==========

const quickReplies = [
  '好的，收到了，谢谢！',
  '请问老人今天身体状况如何？',
  '请帮忙关注一下老人的血压情况。',
  '什么时候方便上门随访？',
  '感谢您的关心和照顾！'
]

const getRiskType = (level) => {
  const map = { high: 'danger', medium: 'warning', low: 'success' }
  return map[level] || 'info'
}

const getRiskLabel = (level) => {
  const map = { high: '高风险', medium: '中风险', low: '低风险' }
  return map[level] || '正常'
}

const scrollToBottom = () => {
  if (messageListRef.value) {
    messageListRef.value.scrollTop = messageListRef.value.scrollHeight
  }
}

const sendMessage = async () => {
  if (!inputMessage.value.trim() || !selectedContact.value) return

  try {
    await sendMessageApi({
      contactId: selectedContact.value.id,
      elderlyId: selectedContact.value.elderlyId,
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

const loadMessages = async () => {
  if (!selectedContact.value) return

  try {
    const res = await getMessages(selectedContact.value.id, selectedContact.value.elderlyId)
    if (res.data) {
      messageList.value = res.data
    }
  } catch (error) {
    console.error('获取消息失败:', error)
  }

  nextTick(() => {
    scrollToBottom()
  })
}

onMounted(async () => {
  try {
    const res = await getContactList()
    if (res.data && res.data.length > 0) {
      contactList.value = res.data
      // 选中第一个联系人
      selectedContact.value = res.data[0]
      workerInfo.value = {
        name: res.data[0].name,
        phone: res.data[0].phone,
        gridName: res.data[0].gridName || ''
      }
      elderlyList.value = [{
        id: res.data[0].elderlyId,
        name: res.data[0].elderlyName,
        riskLevel: res.data[0].elderlyRisk
      }]
      // 加载消息
      await loadMessages()
    }
  } catch (error) {
    console.error('获取联系人列表失败:', error)
  }
})

onUnmounted(() => {
  // 清理录音资源
  cleanupAudioResources()
  audioChunks = []
})
</script>

<style lang="scss" scoped>
.worker-card {
  padding: 20px;
  border: 1px solid #ebeef5;
  border-radius: 4px;

  .worker-header {
    display: flex;
    align-items: center;

    .worker-info {
      margin-left: 16px;

      .name {
        font-size: 18px;
        font-weight: 500;
      }

      .title {
        font-size: 13px;
        color: #909399;
        margin-top: 4px;
      }
    }
  }

  .elderly-list {
    .list-title {
      font-weight: 500;
      margin-bottom: 12px;
      color: #606266;
    }

    .elderly-item {
      display: flex;
      align-items: center;
      padding: 8px 0;

      .elderly-info {
        margin-left: 12px;
        display: flex;
        align-items: center;
        gap: 8px;

        .name {
          font-size: 14px;
        }
      }
    }
  }
}

.chat-container {
  height: 500px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  display: flex;
  flex-direction: column;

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

      .tip {
        font-size: 12px;
        color: #909399;
      }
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
