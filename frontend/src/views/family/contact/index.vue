<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <span>随访人员沟通</span>
      </template>

      <el-row :gutter="20">
        <!-- 左侧：联系人列表 -->
        <el-col :span="8">
          <div class="contact-list">
            <el-input v-model="searchKeyword" placeholder="搜索随访人员" prefix-icon="Search" clearable class="search-input" />

            <div class="list-content">
              <div v-if="filteredContactList.length === 0" class="empty-tip">
                <el-empty description="暂无随访人员联系人" :image-size="60" />
              </div>
              <div
                v-for="contact in filteredContactList"
                :key="contact.id"
                :class="['contact-item', { active: selectedContact?.id === contact.id }]"
                @click="selectContact(contact)"
              >
                <el-avatar :size="40">{{ contact.name?.charAt(0) || '随' }}</el-avatar>
                <div class="contact-info">
                  <div class="name">{{ contact.name }}</div>
                  <div class="elderly">关联老人：{{ contact.elderlyName }}</div>
                </div>
                <el-badge v-if="contact.unread > 0" :value="contact.unread" class="unread-badge" />
              </div>
            </div>
          </div>
        </el-col>

        <!-- 右侧：聊天窗口 -->
        <el-col :span="16">
          <div v-if="!selectedContact" class="no-selected">
            <el-empty description="请选择一位随访人员开始沟通" />
          </div>

          <div v-else class="chat-container">
            <!-- 头部信息 -->
            <div class="chat-header">
              <div class="header-left">
                <el-avatar :size="36">{{ selectedContact.name?.charAt(0) || '随' }}</el-avatar>
                <div class="header-info">
                  <div class="name">{{ selectedContact.name }}</div>
                  <div class="phone">{{ selectedContact.phone || '' }}</div>
                </div>
              </div>
            </div>

            <!-- 老人信息 -->
            <div class="elderly-info-bar">
              <span>关联老人：</span>
              <el-tag>{{ selectedContact.elderlyName }}</el-tag>
              <span class="elderly-status" v-if="selectedContact.elderlyRisk">
                健康状态：
                <el-tag :type="getRiskType(selectedContact.elderlyRisk)" size="small">
                  {{ getRiskLabel(selectedContact.elderlyRisk) }}
                </el-tag>
              </span>
            </div>

            <!-- 消息列表 -->
            <div class="message-list" ref="messageListRef">
              <el-empty v-if="messageList.length === 0" description="暂无沟通记录，发送第一条消息吧" />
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
                <div class="left-actions">
                  <el-button type="primary" @click="sendMessage" :disabled="!inputMessage.trim()">
                    发送消息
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
    <el-card class="quick-reply-card" v-if="selectedContact">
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
import { ElMessage } from 'element-plus'
import { Microphone, VideoPause, Loading } from '@element-plus/icons-vue'
import { getContactList, getMessages, sendMessage as sendMessageApi } from '@/api/contact'
import { recognizeSpeech } from '@/api/ai'

const searchKeyword = ref('')
const contactList = ref([])
const selectedContact = ref(null)
const messageList = ref([])
const inputMessage = ref('')
const messageListRef = ref(null)
let pollingTimer = null

// ========== 语音输入 ==========
const isRecording = ref(false)
const isProcessing = ref(false)
let audioContext = null
let mediaStream = null
let sourceNode = null
let processorNode = null
let audioChunks = []

const toggleVoiceInput = async () => {
  if (isProcessing.value) { ElMessage.warning('正在识别中，请稍候...'); return }
  if (isRecording.value) { await stopRecording() } else { await startRecording() }
}

const startRecording = async () => {
  try {
    mediaStream = await navigator.mediaDevices.getUserMedia({
      audio: { channelCount: 1, echoCancellation: true, noiseSuppression: true }
    })
  } catch (error) {
    if (error.name === 'NotAllowedError') ElMessage.error('麦克风权限被拒绝')
    else if (error.name === 'NotFoundError') ElMessage.error('未检测到麦克风设备')
    else ElMessage.error('无法访问麦克风: ' + error.message)
    return
  }
  try {
    audioContext = new (window.AudioContext || window.webkitAudioContext)()
    sourceNode = audioContext.createMediaStreamSource(mediaStream)
    processorNode = audioContext.createScriptProcessor(4096, 1, 1)
    audioChunks = []
    processorNode.onaudioprocess = (e) => audioChunks.push(new Float32Array(e.inputBuffer.getChannelData(0)))
    sourceNode.connect(processorNode)
    processorNode.connect(audioContext.destination)
    isRecording.value = true
    ElMessage.success('开始录音，说完后点击停止')
  } catch (error) {
    ElMessage.error('初始化录音失败')
    cleanupAudioResources()
  }
}

const stopRecording = async () => {
  isRecording.value = false
  const sampleRate = audioContext ? audioContext.sampleRate : 44100
  cleanupAudioResources()
  if (audioChunks.length === 0) { ElMessage.warning('未捕获到音频数据'); return }
  const totalLength = audioChunks.reduce((a, c) => a + c.length, 0)
  if (totalLength < sampleRate * 0.3) { ElMessage.warning('录音太短'); audioChunks = []; return }
  const merged = new Float32Array(totalLength)
  let off = 0; for (const c of audioChunks) { merged.set(c, off); off += c.length }
  audioChunks = []
  const ds = downsampleBuffer(merged, sampleRate, 16000)
  const wav = createWavBlob(ds, 16000)
  isProcessing.value = true
  try {
    const result = await recognizeSpeech(wav)
    if (result.code === 200 && result.data?.text) {
      inputMessage.value = inputMessage.value ? inputMessage.value + result.data.text : result.data.text
      ElMessage.success('语音识别完成')
    } else { ElMessage.warning(result.message || '未识别到内容') }
  } catch (e) { ElMessage.error('语音识别失败: ' + (e.message || '')) }
  finally { isProcessing.value = false }
}

const downsampleBuffer = (buf, from, to) => {
  if (from <= to) return buf
  const ratio = from / to, len = Math.round(buf.length / ratio), r = new Float32Array(len)
  for (let i = 0; i < len; i++) { const s = i * ratio, si = Math.floor(s), f = s - si; r[i] = si + 1 < buf.length ? buf[si] * (1 - f) + buf[si + 1] * f : buf[si] || 0 }
  return r
}

const createWavBlob = (samples, sr) => {
  const bps = 16, ds = samples.length * 2, buf = new ArrayBuffer(44 + ds), v = new DataView(buf)
  const ws = (o, s) => { for (let i = 0; i < s.length; i++) v.setUint8(o + i, s.charCodeAt(i)) }
  ws(0, 'RIFF'); v.setUint32(4, 36 + ds, true); ws(8, 'WAVE'); ws(12, 'fmt ')
  v.setUint32(16, 16, true); v.setUint16(20, 1, true); v.setUint16(22, 1, true)
  v.setUint32(24, sr, true); v.setUint32(28, sr * 2, true); v.setUint16(32, 2, true); v.setUint16(34, bps, true)
  ws(36, 'data'); v.setUint32(40, ds, true)
  let wo = 44; for (let i = 0; i < samples.length; i++) { const s = Math.max(-1, Math.min(1, samples[i])); v.setInt16(wo, s < 0 ? s * 0x8000 : s * 0x7FFF, true); wo += 2 }
  return new Blob([buf], { type: 'audio/wav' })
}

const cleanupAudioResources = () => {
  if (processorNode) { try { processorNode.disconnect() } catch (e) {} processorNode = null }
  if (sourceNode) { try { sourceNode.disconnect() } catch (e) {} sourceNode = null }
  if (mediaStream) { mediaStream.getTracks().forEach(t => t.stop()); mediaStream = null }
  if (audioContext && audioContext.state !== 'closed') { try { audioContext.close() } catch (e) {} audioContext = null }
}

// ========== 业务逻辑 ==========

const quickReplies = [
  '好的，收到了，谢谢！',
  '请问老人今天身体状况如何？',
  '请帮忙关注一下老人的血压情况。',
  '什么时候方便上门随访？',
  '感谢您的关心和照顾！'
]

const filteredContactList = computed(() => {
  if (!searchKeyword.value) return contactList.value
  return contactList.value.filter(c =>
    (c.name || '').includes(searchKeyword.value) ||
    (c.elderlyName || '').includes(searchKeyword.value)
  )
})

const getRiskType = (level) => ({ high: 'danger', medium: 'warning', low: 'success' }[level] || 'info')
const getRiskLabel = (level) => ({ high: '高风险', medium: '中风险', low: '低风险' }[level] || '正常')

const selectContact = (contact) => {
  selectedContact.value = contact
  loadMessages()
}

const loadMessages = async () => {
  if (!selectedContact.value) return
  try {
    const res = await getMessages(selectedContact.value.id, selectedContact.value.elderlyId)
    if (res.data) {
      messageList.value = res.data
      selectedContact.value.unread = 0
    }
  } catch (e) { console.error('获取消息失败:', e) }
  nextTick(scrollToBottom)
}

const scrollToBottom = () => {
  if (messageListRef.value) messageListRef.value.scrollTop = messageListRef.value.scrollHeight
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
      id: Date.now(), type: 'sent',
      content: inputMessage.value,
      time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
    })
    inputMessage.value = ''
    nextTick(scrollToBottom)
  } catch (e) { console.error('发送失败:', e); ElMessage.error('发送失败') }
}

const useQuickReply = (reply) => { inputMessage.value = reply }

// 轮询：每 3 秒刷新消息
const startPolling = () => {
  stopPolling()
  pollingTimer = setInterval(() => {
    if (selectedContact.value) loadMessages()
  }, 3000)
}
const stopPolling = () => { if (pollingTimer) { clearInterval(pollingTimer); pollingTimer = null } }

onMounted(async () => {
  try {
    const res = await getContactList()
    if (res.data) {
      contactList.value = res.data
      if (contactList.value.length > 0) {
        selectedContact.value = contactList.value[0]
        await loadMessages()
      }
    }
  } catch (e) { console.error('获取联系人列表失败:', e) }
  startPolling()
})

onUnmounted(() => {
  stopPolling()
  cleanupAudioResources()
  audioChunks = []
})
</script>

<style lang="scss" scoped>
.contact-list {
  height: 600px;
  border: 1px solid #ebeef5;
  border-radius: 4px;

  .search-input { padding: 12px; border-bottom: 1px solid #ebeef5; }

  .list-content {
    height: calc(100% - 60px);
    overflow-y: auto;

    .empty-tip { padding: 40px 0; }
  }

  .contact-item {
    display: flex;
    align-items: center;
    padding: 12px;
    cursor: pointer;
    border-bottom: 1px solid #f5f5f5;

    &:hover { background-color: #f5f7fa; }
    &.active { background-color: #ecf5ff; }

    .contact-info {
      flex: 1;
      margin-left: 12px;

      .name { font-weight: 500; }
      .elderly { font-size: 12px; color: #909399; margin-top: 4px; }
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
      .header-info { margin-left: 12px; .name { font-weight: 500; } .phone { font-size: 12px; color: #909399; } }
    }
  }

  .elderly-info-bar {
    padding: 8px 16px;
    background: #f5f7fa;
    font-size: 13px;
    .elderly-status { margin-left: 16px; }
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
        .message-content { background: #409eff; color: white; .message-time { color: rgba(255,255,255,0.8); } }
      }
      &.received {
        justify-content: flex-start;
        .message-content { background: white; }
      }

      .message-content {
        max-width: 70%;
        padding: 10px 14px;
        border-radius: 8px;
        box-shadow: 0 1px 2px rgba(0,0,0,0.1);

        .message-text { line-height: 1.5; }
        .message-time { font-size: 11px; color: #909399; text-align: right; margin-top: 4px; }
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
      .tip { font-size: 12px; color: #909399; }
    }
  }
}

.input-with-voice {
  position: relative;
  .voice-btn { position: absolute; right: 10px; bottom: 10px; z-index: 10; &.recording { animation: pulse 1.5s infinite; } }
}

.recording-hint { display: flex; align-items: center; margin-top: 8px; color: #f56c6c; font-size: 13px;
  .recording-dot { width: 8px; height: 8px; background: #f56c6c; border-radius: 50%; margin-right: 8px; animation: blink 1s infinite; }
}
.processing-hint { display: flex; align-items: center; margin-top: 8px; color: #409eff; font-size: 13px; gap: 6px; }

@keyframes pulse { 0% { box-shadow: 0 0 0 0 rgba(245,108,108,0.7); } 70% { box-shadow: 0 0 0 10px rgba(245,108,108,0); } 100% { box-shadow: 0 0 0 0 rgba(245,108,108,0); } }
@keyframes blink { 0%,50% { opacity: 1; } 51%,100% { opacity: 0.3; } }

.quick-reply-card {
  margin-top: 20px;
  .quick-reply-list { display: flex; flex-wrap: wrap; gap: 8px;
    .quick-reply-item { cursor: pointer; &:hover { background-color: #409eff; color: white; } }
  }
}
</style>
