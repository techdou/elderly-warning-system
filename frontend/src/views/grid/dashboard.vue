<template>
  <div class="page-container">
    <el-card class="page-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>网格工作台</span>
          <el-button type="primary" plain @click="loadDashboard">刷新数据</el-button>
        </div>
      </template>

      <el-row :gutter="16" class="stat-row">
        <el-col :xs="24" :sm="12" :md="6">
          <div class="stat-card blue">
            <div class="stat-value">{{ stats.totalElderly }}</div>
            <div class="stat-label">管辖老人</div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <div class="stat-card red">
            <div class="stat-value">{{ stats.highRisk }}</div>
            <div class="stat-label">高风险老人</div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <div class="stat-card green">
            <div class="stat-value">{{ stats.myReports }}</div>
            <div class="stat-label">我的上报</div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <div class="stat-card amber">
            <div class="stat-value">{{ stats.pendingReports }}</div>
            <div class="stat-label">待处理上报</div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="16">
        <el-col :xs="24" :lg="14">
          <el-card shadow="never" class="inner-card">
            <template #header>
              <div class="inner-header">最新老人档案</div>
            </template>
            <el-table :data="recentElderly" v-loading="loading" stripe>
              <el-table-column prop="name" label="姓名" min-width="100" />
              <el-table-column prop="phone" label="联系电话" min-width="130" />
              <el-table-column prop="communityName" label="社区" min-width="120" />
              <el-table-column prop="riskLevel" label="风险等级" min-width="100">
                <template #default="scope">
                  <el-tag :type="riskType(scope.row.riskLevel)">{{ riskLabel(scope.row.riskLevel) }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
        <el-col :xs="24" :lg="10">
          <el-card shadow="never" class="inner-card">
            <template #header>
              <div class="inner-header">风险分布</div>
            </template>
            <div class="risk-panel" v-loading="loading">
              <div class="risk-row">
                <span>高风险</span>
                <el-tag type="danger">{{ stats.highRisk }}</el-tag>
              </div>
              <div class="risk-row">
                <span>中风险</span>
                <el-tag type="warning">{{ stats.mediumRisk }}</el-tag>
              </div>
              <div class="risk-row">
                <span>低风险</span>
                <el-tag type="success">{{ stats.lowRisk }}</el-tag>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getGridElderlyList } from '@/api/elderly'
import { getMyReports, getPendingReports } from '@/api/gridReport'

const loading = ref(false)
const recentElderly = ref([])
const stats = reactive({
  totalElderly: 0,
  highRisk: 0,
  mediumRisk: 0,
  lowRisk: 0,
  myReports: 0,
  pendingReports: 0
})

function extractList(payload) {
  if (!payload) return []
  if (Array.isArray(payload)) return payload
  if (Array.isArray(payload.records)) return payload.records
  if (Array.isArray(payload.list)) return payload.list
  return []
}

function riskLabel(level) {
  if (level === 'high') return '高风险'
  if (level === 'medium') return '中风险'
  return '低风险'
}

function riskType(level) {
  if (level === 'high') return 'danger'
  if (level === 'medium') return 'warning'
  return 'success'
}

async function loadDashboard() {
  loading.value = true
  try {
    const [elderlyRes, myRes, pendingRes] = await Promise.allSettled([
      getGridElderlyList({ current: 1, size: 100 }),
      getMyReports({ current: 1, size: 1 }),
      getPendingReports({ current: 1, size: 1 })
    ])

    const elderlyData = elderlyRes.status === 'fulfilled' ? elderlyRes.value.data : null
    const elderlyList = extractList(elderlyData)
    recentElderly.value = elderlyList.slice(0, 6)

    stats.totalElderly = elderlyData && typeof elderlyData.total === 'number'
      ? elderlyData.total
      : elderlyList.length
    stats.highRisk = elderlyList.filter((item) => item.riskLevel === 'high').length
    stats.mediumRisk = elderlyList.filter((item) => item.riskLevel === 'medium').length
    stats.lowRisk = Math.max(stats.totalElderly - stats.highRisk - stats.mediumRisk, 0)

    const myData = myRes.status === 'fulfilled' ? myRes.value.data : null
    const pendingData = pendingRes.status === 'fulfilled' ? pendingRes.value.data : null
    stats.myReports = myData && typeof myData.total === 'number' ? myData.total : extractList(myData).length
    stats.pendingReports = pendingData && typeof pendingData.total === 'number' ? pendingData.total : extractList(pendingData).length
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadDashboard()
})
</script>

<style scoped>
.page-container {
  padding: 0;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 16px;
  font-weight: 600;
}

.stat-row {
  margin-bottom: 16px;
}

.stat-card {
  border-radius: 12px;
  padding: 16px;
  color: #fff;
  margin-bottom: 12px;
}

.stat-card.blue { background: linear-gradient(135deg, #2f80ed, #56ccf2); }
.stat-card.red { background: linear-gradient(135deg, #d7263d, #f46036); }
.stat-card.green { background: linear-gradient(135deg, #11998e, #38ef7d); }
.stat-card.amber { background: linear-gradient(135deg, #ff8a00, #e52e71); }

.stat-value {
  font-size: 28px;
  line-height: 1;
  font-weight: 700;
}

.stat-label {
  margin-top: 8px;
  font-size: 13px;
  opacity: 0.95;
}

.inner-card {
  margin-bottom: 16px;
}

.inner-header {
  font-weight: 600;
}

.risk-panel {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.risk-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  border-radius: 8px;
  background: #f7f9fc;
}
</style>

