<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <span>风险预警</span>
      </template>

      <!-- 统计卡片 -->
      <el-row :gutter="16" class="stat-row">
        <el-col :span="6">
          <div class="stat-card red">
            <div class="stat-icon">
              <el-icon><WarningFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.urgent }}</div>
              <div class="stat-label">紧急预警</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card orange">
            <div class="stat-icon">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.warning }}</div>
              <div class="stat-label">严重预警</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card blue">
            <div class="stat-icon">
              <el-icon><Bell /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.normal }}</div>
              <div class="stat-label">一般预警</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card green">
            <div class="stat-icon">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.handled }}</div>
              <div class="stat-label">今日已处理</div>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 筛选 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="患者姓名">
          <el-input v-model="queryParams.patientName" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="预警级别">
          <el-select v-model="queryParams.level" placeholder="全部" clearable>
            <el-option label="紧急" value="urgent" />
            <el-option label="严重" value="serious" />
            <el-option label="一般" value="normal" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable>
            <el-option label="待处理" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已处理" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 列表 -->
      <el-table :data="alertList" v-loading="loading" border>
        <el-table-column prop="patientName" label="患者姓名" width="100" />
        <el-table-column prop="alertType" label="预警类型" width="100" />
        <el-table-column prop="level" label="级别" width="80">
          <template #default="{ row }">
            <el-tag :type="getLevelType(row.level)">{{ getLevelName(row.level) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="预警内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="alertTime" label="预警时间" width="160" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusName(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" link type="primary" @click="handleProcess(row)">处理</el-button>
            <el-button link type="primary" @click="handleView(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Warning, WarningFilled, Bell, CircleCheck } from '@element-plus/icons-vue'
import { getAlertList, getAlertStatistics } from '@/api/alert'

const router = useRouter()

const queryParams = reactive({
  current: 1,
  size: 10,
  patientName: '',
  riskLevel: '',
  status: null
})

const loading = ref(false)
const total = ref(0)
const alertList = ref([])
const stats = reactive({
  urgent: 0,
  warning: 0,
  normal: 0,
  handled: 0
})

const getLevelType = (level) => {
  const map = { urgent: 'danger', high: 'danger', serious: 'warning', medium: 'warning', normal: 'info', low: 'info' }
  return map[level] || 'info'
}

const getLevelName = (level) => {
  const map = { urgent: '紧急', high: '高风险', serious: '严重', medium: '中风险', normal: '一般', low: '低风险' }
  return map[level] || level
}

const getStatusType = (status) => {
  const map = { pending: 'danger', 0: 'danger', processing: 'warning', 1: 'warning', handled: 'success', 2: 'success' }
  return map[status] || 'info'
}

const getStatusName = (status) => {
  const map = { pending: '待处理', 0: '待处理', processing: '处理中', 1: '处理中', handled: '已处理', 2: '已处理' }
  return map[status] || status
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getAlertList({
      current: queryParams.current,
      size: queryParams.size,
      elderlyName: queryParams.patientName,
      riskLevel: queryParams.riskLevel,
      status: queryParams.status
    })
    alertList.value = (res.data?.records || res.data?.list || []).map(item => ({
      ...item,
      patientName: item.elderlyName,
      level: item.riskLevel,
      content: item.title || item.description
    }))
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取预警列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchStats = async () => {
  try {
    const res = await getAlertStatistics()
    if (res.data) {
      stats.urgent = res.data.high || 0
      stats.warning = res.data.medium || 0
      stats.normal = res.data.low || 0
      stats.handled = res.data.handled || 0
    }
  } catch (error) {
    console.error('获取预警统计失败:', error)
  }
}

const handleSearch = () => {
  queryParams.current = 1
  getList()
}

const handleReset = () => {
  queryParams.patientName = ''
  queryParams.riskLevel = ''
  queryParams.status = null
  handleSearch()
}

const handleProcess = (row) => {
  router.push(`/doctor/alert/handle/${row.id}`)
}

const handleView = (row) => {
  router.push(`/doctor/alert/handle/${row.id}`)
}

onMounted(() => {
  getList()
  fetchStats()
})
</script>

<style lang="scss" scoped>
.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
  
  &.red { 
    background: #fef0f0; 
    border-color: #fde2e2;
    .stat-icon { color: #f56c6c; }
  }
  &.orange { 
    background: #fdf6ec; 
    border-color: #faecd8;
    .stat-icon { color: #e6a23c; }
  }
  &.blue { 
    background: #f0f7ff; 
    border-color: #d9ecff;
    .stat-icon { color: #409eff; }
  }
  &.green { 
    background: #f0f9eb; 
    border-color: #e1f3d8;
    .stat-icon { color: #67c23a; }
  }
  
  .stat-icon {
    font-size: 48px;
    margin-right: 20px;
  }
  
  .stat-info {
    .stat-value {
      font-size: 32px;
      font-weight: bold;
      color: #303133;
    }
    
    .stat-label {
      font-size: 14px;
      color: #606266;
      margin-top: 5px;
    }
  }
}

.search-form {
  margin-bottom: 16px;
}
</style>
