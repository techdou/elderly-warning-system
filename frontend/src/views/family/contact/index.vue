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
                    :type="isRecording ? 'danger' : 'default'" 
                    @click="toggleVoiceInput"
                  >
                    <el-icon><Microphone /></el-icon>
                    {{ isRecording ? '停止录音' : '语音输入' }}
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
import { getContactList, getMessages, sendMessage as sendMessageApi } from '@/api/contact'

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

// 语音输入相关
const isRecording = ref(false)
let recognition = null

const initSpeechRecognition = () => {
  const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition
  if (!SpeechRecognition) {
    return null
  }
  
  const recognizer = new SpeechRecognition()
  recognizer.continuous = true
  recognizer.interimResults = true
  recognizer.lang = 'zh-CN'
  
  recognizer.onresult = (event) => {
    let transcript = ''
    for (let i = event.resultIndex; i < event.results.length; i++) {
      transcript += event.results[i][0].transcript
    }
    inputMessage.value = transcript
  }
  
  recognizer.onend = () => {
    // 只有手动停止时才设置为 false，这里不做处理
  }
  
  recognizer.onerror = (event) => {
    isRecording.value = false
    if (event.error === 'not-allowed') {
      ElMessage.error('请允许浏览器使用麦克风')
    } else if (event.error !== 'aborted') {
      ElMessage.error('语音识别出错，请重试')
    }
  }
  
  return recognizer
}

const toggleVoiceInput = () => {
  if (!recognition) {
    recognition = initSpeechRecognition()
    if (!recognition) {
      ElMessage.warning('您的浏览器不支持语音输入，请使用 Chrome 或 Edge 浏览器')
      return
    }
  }
  
  if (isRecording.value) {
    recognition.stop()
    isRecording.value = false
  } else {
    try {
      recognition.start()
      isRecording.value = true
      ElMessage.info('请开始说话...')
    } catch (e) {
      ElMessage.error('启动语音识别失败')
    }
  }
}

onUnmounted(() => {
  if (recognition) {
    recognition.stop()
  }
})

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
