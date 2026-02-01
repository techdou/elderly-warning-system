<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <span>随访记录</span>
      </template>

      <!-- 筛选区域 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="选择老人">
          <el-select v-model="queryParams.elderlyId" placeholder="全部" clearable>
            <el-option v-for="item in elderlyList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="随访类型">
          <el-select v-model="queryParams.type" placeholder="全部" clearable>
            <el-option label="定期随访" value="regular" />
            <el-option label="健康指导" value="guidance" />
            <el-option label="预警随访" value="alert" />
            <el-option label="上门服务" value="service" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 随访记录列表 -->
      <div class="followup-list">
        <div v-for="record in followupList" :key="record.id" class="followup-item">
          <div class="item-header">
            <div class="left">
              <el-tag :type="getTypeTag(record.type)" size="small">{{ getTypeName(record.type) }}</el-tag>
              <span class="elderly-name">{{ record.elderlyName }}</span>
            </div>
            <div class="right">
              <span class="time">{{ record.time }}</span>
            </div>
          </div>
          
          <div class="item-content">
            <p class="content-text">{{ record.content }}</p>
            
            <div v-if="record.healthData" class="health-data">
              <span v-if="record.healthData.bloodPressure">
                <el-icon><TrendCharts /></el-icon>血压：{{ record.healthData.bloodPressure }}
              </span>
              <span v-if="record.healthData.bloodSugar">
                <el-icon><Odometer /></el-icon>血糖：{{ record.healthData.bloodSugar }} mmol/L
              </span>
              <span v-if="record.healthData.heartRate">
                <el-icon><Monitor /></el-icon>心率：{{ record.healthData.heartRate }} 次/分
              </span>
            </div>
          </div>
          
          <div class="item-footer">
            <span class="worker">随访人员：{{ record.workerName }}</span>
            <el-button link type="primary" @click="handleViewDetail(record)">查看详情</el-button>
          </div>
        </div>
      </div>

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

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="随访详情" width="600px">
      <el-descriptions :column="2" border v-if="currentRecord">
        <el-descriptions-item label="老人姓名">{{ currentRecord.elderlyName }}</el-descriptions-item>
        <el-descriptions-item label="随访类型">{{ getTypeName(currentRecord.type) }}</el-descriptions-item>
        <el-descriptions-item label="随访时间">{{ currentRecord.time }}</el-descriptions-item>
        <el-descriptions-item label="随访人员">{{ currentRecord.workerName }}</el-descriptions-item>
        <el-descriptions-item label="随访内容" :span="2">{{ currentRecord.content }}</el-descriptions-item>
        <el-descriptions-item label="健康建议" :span="2">{{ currentRecord.suggestion || '无' }}</el-descriptions-item>
      </el-descriptions>
      
      <div v-if="currentRecord?.healthData" style="margin-top: 20px;">
        <h4>健康数据</h4>
        <el-descriptions :column="3" border>
          <el-descriptions-item label="血压">{{ currentRecord.healthData.bloodPressure || '-' }}</el-descriptions-item>
          <el-descriptions-item label="血糖">{{ currentRecord.healthData.bloodSugar ? currentRecord.healthData.bloodSugar + ' mmol/L' : '-' }}</el-descriptions-item>
          <el-descriptions-item label="心率">{{ currentRecord.healthData.heartRate ? currentRecord.healthData.heartRate + ' 次/分' : '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
      
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh, TrendCharts, Odometer, Monitor } from '@element-plus/icons-vue'
import { getFollowupRecordList } from '@/api/followup'
import { getFamilyElderlyList } from '@/api/elderly'

const queryParams = reactive({
  current: 1,
  size: 10,
  elderlyId: '',
  type: '',
  startDate: '',
  endDate: ''
})

const dateRange = ref([])
const total = ref(0)
const followupList = ref([])
const elderlyList = ref([])
const detailDialogVisible = ref(false)
const currentRecord = ref(null)
const loading = ref(false)

const getTypeTag = (type) => {
  const map = { regular: '', guidance: 'success', alert: 'warning', service: 'info' }
  return map[type] || ''
}

const getTypeName = (type) => {
  const map = { regular: '定期随访', guidance: '健康指导', alert: '预警随访', service: '上门服务' }
  return map[type] || type
}

const getList = async () => {
  loading.value = true
  try {
    // 处理日期范围
    if (dateRange.value && dateRange.value.length === 2) {
      queryParams.startDate = dateRange.value[0]
      queryParams.endDate = dateRange.value[1]
    }
    
    const res = await getFollowupRecordList(queryParams)
    followupList.value = (res.data?.records || res.data?.list || []).map(item => ({
      id: item.id,
      elderlyName: item.elderlyName,
      type: item.followupType || 'regular',
      time: item.followupTime,
      content: item.content,
      workerName: item.workerName,
      suggestion: item.suggestion,
      healthData: item.healthData
    }))
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取随访记录失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchElderlyList = async () => {
  try {
    const res = await getFamilyElderlyList()
    elderlyList.value = res.data || []
  } catch (error) {
    console.error('获取老人列表失败:', error)
  }
}

const handleSearch = () => {
  queryParams.current = 1
  getList()
}

const handleReset = () => {
  queryParams.elderlyId = ''
  queryParams.type = ''
  dateRange.value = []
  handleSearch()
}

const handleViewDetail = (record) => {
  currentRecord.value = record
  detailDialogVisible.value = true
}

onMounted(() => {
  getList()
  fetchElderlyList()
})
</script>

<style lang="scss" scoped>
.search-form {
  margin-bottom: 16px;
}

.followup-list {
  margin-bottom: 20px;
}

.followup-item {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
  
  &:hover {
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  }
  
  .item-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
    
    .elderly-name {
      margin-left: 8px;
      font-weight: 500;
    }
    
    .time {
      color: #909399;
      font-size: 13px;
    }
  }
  
  .item-content {
    .content-text {
      color: #606266;
      line-height: 1.6;
      margin-bottom: 12px;
    }
    
    .health-data {
      display: flex;
      gap: 20px;
      font-size: 13px;
      color: #909399;
      
      span {
        display: flex;
        align-items: center;
        
        .el-icon {
          margin-right: 4px;
        }
      }
    }
  }
  
  .item-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 12px;
    padding-top: 12px;
    border-top: 1px solid #ebeef5;
    
    .worker {
      font-size: 13px;
      color: #909399;
    }
  }
}
</style>
