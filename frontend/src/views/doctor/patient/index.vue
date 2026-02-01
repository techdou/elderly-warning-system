<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <span>患者列表</span>
      </template>

      <!-- 搜索区域 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="姓名">
          <el-input v-model="queryParams.name" placeholder="请输入姓名" clearable />
        </el-form-item>
        <el-form-item label="风险等级">
          <el-select v-model="queryParams.riskLevel" placeholder="全部" clearable style="width: 140px">
            <el-option label="高风险" value="high" />
            <el-option label="中风险" value="medium" />
            <el-option label="低风险" value="low" />
          </el-select>
        </el-form-item>
        <el-form-item label="慢性病">
          <el-select v-model="queryParams.diseaseType" placeholder="全部" clearable style="width: 140px">
            <el-option label="高血压" value="hypertension" />
            <el-option label="糖尿病" value="diabetes" />
            <el-option label="冠心病" value="coronary" />
          </el-select>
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

      <!-- 列表 -->
      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="60">
          <template #default="{ row }">{{ row.gender === 1 ? '男' : '女' }}</template>
        </el-table-column>
        <el-table-column prop="age" label="年龄" width="60" />
        <el-table-column prop="phone" label="联系电话" width="120" />
        <el-table-column prop="diseases" label="慢性病" width="150">
          <template #default="{ row }">
            <el-tag v-for="d in row.diseases" :key="d" size="small" class="mr-1">{{ d }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="riskLevel" label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag :type="getRiskType(row.riskLevel)">{{ getRiskLabel(row.riskLevel) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastVisit" label="最近就诊" width="110" />
        <el-table-column prop="community" label="所属社区" min-width="120" show-overflow-tooltip />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">详情</el-button>
            <el-button link type="success" @click="handleOrder(row)">开医嘱</el-button>
          </template>
        </el-table-column>
      </el-table>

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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getElderlyList } from '@/api/elderly'
import { ElMessage } from 'element-plus'

const router = useRouter()

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  name: '',
  riskLevel: '',
  diseaseType: ''
})

const loading = ref(false)
const total = ref(0)
const tableData = ref([])

const getRiskType = (level) => {
  const map = { high: 'danger', medium: 'warning', low: 'success' }
  return map[level] || 'info'
}

const getRiskLabel = (level) => {
  const map = { high: '高风险', medium: '中风险', low: '低风险' }
  return map[level] || '未评估'
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getElderlyList({
      current: queryParams.pageNum,
      size: queryParams.pageSize,
      name: queryParams.name || undefined,
      status: 1
    })
    const list = res.data?.records || res.data?.list || []
    // 转换数据格式
    tableData.value = list.map(item => ({
      id: item.id,
      name: item.name,
      gender: item.gender,
      age: calculateAge(item.birthDate),
      phone: item.phone,
      diseases: [], // 需要单独查询慢性病
      riskLevel: item.keyPerson ? 'high' : 'low',
      lastVisit: '-',
      community: item.communityName || '-'
    }))
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取患者列表失败:', error)
    ElMessage.error('获取患者列表失败')
  } finally {
    loading.value = false
  }
}

const calculateAge = (birthDate) => {
  if (!birthDate) return '-'
  const birth = new Date(birthDate)
  const now = new Date()
  return now.getFullYear() - birth.getFullYear()
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const handleReset = () => {
  queryParams.name = ''
  queryParams.riskLevel = ''
  queryParams.diseaseType = ''
  handleSearch()
}

const handleView = (row) => {
  router.push(`/doctor/patient/${row.id}`)
}

const handleOrder = (row) => {
  router.push(`/doctor/order?patientId=${row.id}`)
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.search-form {
  margin-bottom: 16px;
}

.mr-1 {
  margin-right: 4px;
}

.el-pagination {
  margin-top: 20px;
}
</style>
