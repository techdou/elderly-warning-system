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
              <div class="header-right">
                <el-button size="small" @click="handleCall">
                  <el-icon><Phone /></el-icon>拨打电话
                </el-button>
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
                @keyup.enter.ctrl="sendMessage"
              />
              <div class="input-actions">
                <el-button type="primary" @click="sendMessage" :disabled="!inputMessage.trim()">
                  发送消息
                </el-button>
                <span class="tip">Ctrl+Enter 发送</span>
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
import { ref, computed, nextTick, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Phone } from '@element-plus/icons-vue'

const searchKeyword = ref('')
const familyList = ref([])
const selectedFamily = ref(null)
const messageList = ref([])
const inputMessage = ref('')
const messageListRef = ref(null)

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
  loadMessages(family.id)
}

const loadMessages = (familyId) => {
  // 模拟消息记录
  messageList.value = [
    { id: 1, type: 'received', content: '您好，请问我父亲今天的血压情况怎么样？', time: '10:30' },
    { id: 2, type: 'sent', content: '您好，今天上午测量血压为138/85mmHg，在正常范围内。', time: '10:35' },
    { id: 3, type: 'received', content: '好的，谢谢您！那他的血糖呢？', time: '10:36' },
    { id: 4, type: 'sent', content: '空腹血糖6.8mmol/L，也是正常的。请放心，老人家身体状况良好。', time: '10:38' },
    { id: 5, type: 'received', content: '太好了，辛苦您了！', time: '10:40' },
    { id: 6, type: 'sent', content: '不客气，这是我们应该做的。有任何问题随时联系我。', time: '10:42' }
  ]
  
  nextTick(() => {
    scrollToBottom()
  })
}

const scrollToBottom = () => {
  if (messageListRef.value) {
    messageListRef.value.scrollTop = messageListRef.value.scrollHeight
  }
}

const sendMessage = () => {
  if (!inputMessage.value.trim()) return
  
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
}

const useQuickReply = (reply) => {
  inputMessage.value = reply
}

const handleCall = () => {
  ElMessage.info(`正在拨打电话：${selectedFamily.value.phone}`)
}

onMounted(() => {
  // 模拟家属列表数据
  familyList.value = [
    { id: 1, name: '王小明', phone: '13900139001', elderlyName: '王大爷', elderlyRisk: 'high', unread: 2 },
    { id: 2, name: '李小红', phone: '13900139002', elderlyName: '李奶奶', elderlyRisk: 'medium', unread: 0 },
    { id: 3, name: '张小华', phone: '13900139003', elderlyName: '张爷爷', elderlyRisk: 'high', unread: 1 },
    { id: 4, name: '刘小芳', phone: '13900139004', elderlyName: '刘奶奶', elderlyRisk: 'low', unread: 0 },
    { id: 5, name: '陈小伟', phone: '13900139005', elderlyName: '陈大爷', elderlyRisk: 'medium', unread: 0 }
  ]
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
