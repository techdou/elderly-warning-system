<template>
  <div class="alert-list">
    <div class="page-card">
      <!-- 筛选条件 -->
      <el-form :model="queryParams" inline class="search-form">
        <el-form-item label="风险等级">
          <el-select v-model="queryParams.riskLevel" placeholder="全部" clearable style="width: 120px">
            <el-option label="高风险" value="high" />
            <el-option label="中风险" value="medium" />
            <el-option label="低风险" value="low" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="待处理" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已完成" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 统计卡片 -->
      <el-row :gutter="20" class="stat-row">
        <el-col :span="6">
          <div class="mini-stat high">
            <span class="value">{{ statistics.high }}</span>
            <span class="label">高风险</span>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="mini-stat medium">
            <span class="value">{{ statistics.medium }}</span>
            <span class="label">中风险</span>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="mini-stat low">
            <span class="value">{{ statistics.low }}</span>
            <span class="label">低风险</span>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="mini-stat total">
            <span class="value">{{ statistics.total }}</span>
            <span class="label">待处理总数</span>
          </div>
        </el-col>
      </el-row>
      
      <!-- 数据表格 -->
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="elderlyName" label="老年人" width="100" fixed="left" />
        <el-table-column prop="alertType" label="预警类型" width="120">
          <template #default="{ row }">
            {{ alertTypeMap[row.alertType] || row.alertType }}
          </template>
        </el-table-column>
        <el-table-column prop="riskLevel" label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag :type="riskLevelType[row.riskLevel]" size="small">
              {{ riskLevelMap[row.riskLevel] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="预警标题" />
        <el-table-column prop="triggerValue" label="触发值" width="120" />
        <el-table-column prop="alertTime" label="预警时间" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType[row.status]" size="small">
              {{ statusMap[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="goHandle(row.id)">
              {{ row.status === 0 ? '处置' : '查看' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.current"
          v-model:page-size="queryParams.size"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="fetchData"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getAlertList, getAlertStatistics } from '@/api/alert'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryParams = reactive({
  current: 1,
  size: 10,
  riskLevel: '',
  status: undefined
})

const statistics = reactive({
  high: 0,
  medium: 0,
  low: 0,
  total: 0
})

const alertTypeMap = {
  blood_pressure: '血压异常',
  blood_sugar: '血糖异常',
  heart_rate: '心率异常'
}

const riskLevelMap = { low: '低风险', medium: '中风险', high: '高风险' }
const riskLevelType = { low: 'success', medium: 'warning', high: 'danger' }
const statusMap = { 0: '待处理', 1: '处理中', 2: '已完成', 3: '已关闭' }
const statusType = { 0: 'danger', 1: 'warning', 2: 'success', 3: 'info' }

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAlertList(queryParams)
    tableData.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取预警列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchStatistics = async () => {
  try {
    const res = await getAlertStatistics()
    if (res.data) {
      statistics.high = res.data.high || 0
      statistics.medium = res.data.medium || 0
      statistics.low = res.data.low || 0
      statistics.total = res.data.total || 0
    }
  } catch (error) {
    console.error('获取预警统计失败:', error)
  }
}

const handleSearch = () => {
  queryParams.current = 1
  fetchData()
}

const resetQuery = () => {
  queryParams.riskLevel = ''
  queryParams.status = undefined
  handleSearch()
}

const goHandle = (id) => {
  const base = route.path.startsWith('/grid') ? '/grid' : '/followup'
  router.push(`${base}/alert/handle/${id}`)
}

onMounted(() => {
  fetchData()
  fetchStatistics()
})
</script>

<style lang="scss" scoped>
.alert-list {
  .page-card {
    background-color: #fff;
    border-radius: 8px;
    padding: 20px;
  }
  
  .search-form { margin-bottom: 20px; }
  
  .stat-row {
    margin-bottom: 20px;
    
    .mini-stat {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 10px;
      padding: 15px;
      border-radius: 8px;
      color: #fff;
      
      &.high { background-color: #f56c6c; }
      &.medium { background-color: #e6a23c; }
      &.low { background-color: #67c23a; }
      &.total { background-color: #409eff; }
      
      .value { font-size: 28px; font-weight: bold; }
      .label { font-size: 14px; opacity: 0.9; }
    }
  }
  
  .pagination-container {
    margin-top: 16px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
