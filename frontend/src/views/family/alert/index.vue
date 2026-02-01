<template>
  <div class="alert-list">
    <div class="page-card">
      <h3>预警消息</h3>
      
      <!-- 老年人筛选 -->
      <div class="filter-bar">
        <el-select v-model="currentElderlyId" placeholder="选择老年人" style="width: 200px" @change="loadData">
          <el-option label="全部" :value="0" />
          <el-option v-for="item in elderlyList" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
        <el-radio-group v-model="filterStatus" @change="loadData">
          <el-radio-button :value="''">全部</el-radio-button>
          <el-radio-button :value="0">未读</el-radio-button>
          <el-radio-button :value="1">已读</el-radio-button>
        </el-radio-group>
      </div>
      
      <!-- 消息列表 -->
      <div class="alert-messages" v-if="alertList.length > 0">
        <div
          v-for="alert in alertList"
          :key="alert.id"
          class="alert-item"
          :class="[alert.riskLevel, { unread: !alert.read }]"
          @click="viewAlert(alert)"
        >
          <div class="alert-icon">
            <el-icon v-if="alert.riskLevel === 'high'"><WarningFilled /></el-icon>
            <el-icon v-else-if="alert.riskLevel === 'medium'"><Warning /></el-icon>
            <el-icon v-else><InfoFilled /></el-icon>
          </div>
          <div class="alert-content">
            <div class="alert-header">
              <span class="alert-title">{{ alert.title }}</span>
              <span class="alert-time">{{ alert.alertTime }}</span>
            </div>
            <div class="alert-desc">{{ alert.description }}</div>
            <div class="alert-meta">
              <el-tag :type="riskLevelType[alert.riskLevel]" size="small">
                {{ riskLevelMap[alert.riskLevel] }}
              </el-tag>
              <span class="elderly-name">{{ alert.elderlyName }}</span>
              <el-tag v-if="alert.status === 2" type="success" size="small">已处理</el-tag>
              <el-tag v-else-if="alert.status === 1" type="warning" size="small">处理中</el-tag>
            </div>
          </div>
          <el-badge v-if="!alert.read" is-dot class="unread-dot" />
        </div>
      </div>
      
      <el-empty v-else description="暂无预警消息" />
    </div>
    
    <!-- 预警详情弹窗 -->
    <el-dialog v-model="detailVisible" title="预警详情" width="600px">
      <template v-if="currentAlert">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="老年人">{{ currentAlert.elderlyName }}</el-descriptions-item>
          <el-descriptions-item label="预警类型">{{ alertTypeMap[currentAlert.alertType] }}</el-descriptions-item>
          <el-descriptions-item label="风险等级">
            <el-tag :type="riskLevelType[currentAlert.riskLevel]">{{ riskLevelMap[currentAlert.riskLevel] }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="预警时间">{{ currentAlert.alertTime }}</el-descriptions-item>
          <el-descriptions-item label="触发值" :span="2">{{ currentAlert.triggerValue }}</el-descriptions-item>
          <el-descriptions-item label="预警描述" :span="2">{{ currentAlert.description }}</el-descriptions-item>
        </el-descriptions>
        
        <div class="suggestion-section" v-if="currentAlert.aiSuggestion">
          <h4>处理建议</h4>
          <el-alert :title="currentAlert.aiSuggestion" type="info" :closable="false" />
        </div>
        
        <div class="handle-section" v-if="currentAlert.handleResult">
          <h4>处置结果</h4>
          <p>{{ currentAlert.handleResult }}</p>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAlertList, confirmAlert } from '@/api/alert'
import { getFamilyElderlyList } from '@/api/elderly'

const currentElderlyId = ref(0)
const filterStatus = ref('')
const detailVisible = ref(false)
const currentAlert = ref(null)
const loading = ref(false)

const elderlyList = ref([])

const alertList = ref([])

const alertTypeMap = {
  blood_pressure: '血压异常',
  blood_sugar: '血糖异常',
  heart_rate: '心率异常'
}
const riskLevelMap = { low: '低风险', medium: '中风险', high: '高风险' }
const riskLevelType = { low: 'success', medium: 'warning', high: 'danger' }

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: 1,
      size: 50
    }
    if (currentElderlyId.value > 0) {
      params.elderlyId = currentElderlyId.value
    }
    if (filterStatus.value !== '') {
      params.status = filterStatus.value
    }
    const res = await getAlertList(params)
    alertList.value = (res.data?.records || res.data?.list || []).map(item => ({
      ...item,
      read: item.status > 0,
      alertTime: formatAlertTime(item.alertTime)
    }))
  } catch (error) {
    console.error('获取预警列表失败:', error)
  } finally {
    loading.value = false
  }
}

const loadElderlyList = async () => {
  try {
    const res = await getFamilyElderlyList()
    elderlyList.value = res.data || []
  } catch (error) {
    console.error('获取老人列表失败:', error)
  }
}

const formatAlertTime = (time) => {
  if (!time) return ''
  const now = new Date()
  const alertDate = new Date(time)
  const diffMs = now - alertDate
  const diffHours = Math.floor(diffMs / (1000 * 60 * 60))
  const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24))
  
  if (diffHours < 1) return '刚刚'
  if (diffHours < 24) return `${diffHours}小时前`
  if (diffDays < 7) return `${diffDays}天前`
  return time.split(' ')[0]
}

const viewAlert = async (alert) => {
  currentAlert.value = alert
  if (!alert.read) {
    try {
      await confirmAlert(alert.id)
      alert.read = true
    } catch (error) {
      console.error('确认预警失败:', error)
    }
  }
  detailVisible.value = true
}

onMounted(() => {
  loadElderlyList()
  loadData()
})
</script>

<style lang="scss" scoped>
.alert-list {
  .page-card {
    background-color: #fff;
    border-radius: 8px;
    padding: 20px;
    
    h3 { margin: 0 0 20px 0; font-size: 16px; }
  }
  
  .filter-bar {
    display: flex;
    align-items: center;
    gap: 20px;
    margin-bottom: 20px;
    
    .el-select {
      flex-shrink: 0;
    }
    
    .el-radio-group {
      display: flex;
      flex-shrink: 0;
    }
  }
  
  .alert-messages {
    .alert-item {
      display: flex;
      align-items: flex-start;
      padding: 15px;
      border-left: 4px solid;
      background-color: #f5f7fa;
      margin-bottom: 12px;
      border-radius: 0 8px 8px 0;
      cursor: pointer;
      position: relative;
      transition: all 0.3s;
      
      &:hover {
        background-color: #ecf5ff;
      }
      
      &.high { border-color: #f56c6c; }
      &.medium { border-color: #e6a23c; }
      &.low { border-color: #67c23a; }
      
      &.unread {
        background-color: #fff;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
      }
      
      .alert-icon {
        font-size: 24px;
        margin-right: 15px;
        margin-top: 2px;
        
        .high & { color: #f56c6c; }
        .medium & { color: #e6a23c; }
        .low & { color: #67c23a; }
      }
      
      .alert-content {
        flex: 1;
        
        .alert-header {
          display: flex;
          justify-content: space-between;
          margin-bottom: 8px;
          
          .alert-title {
            font-weight: 600;
            font-size: 15px;
          }
          
          .alert-time {
            font-size: 12px;
            color: #909399;
          }
        }
        
        .alert-desc {
          font-size: 14px;
          color: #606266;
          margin-bottom: 10px;
        }
        
        .alert-meta {
          display: flex;
          align-items: center;
          gap: 10px;
          
          .elderly-name {
            font-size: 13px;
            color: #909399;
          }
        }
      }
      
      .unread-dot {
        position: absolute;
        right: 15px;
        top: 15px;
      }
    }
  }
  
  .suggestion-section, .handle-section {
    margin-top: 20px;
    
    h4 {
      margin: 0 0 10px 0;
      font-size: 14px;
      color: #303133;
    }
  }
}
</style>
