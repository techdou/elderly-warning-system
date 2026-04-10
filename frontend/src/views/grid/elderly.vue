<template>
  <div class="page-container">
    <el-card class="page-card" shadow="never">
      <template #header>
        <div class="card-header">网格老人列表</div>
      </template>

      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="姓名">
          <el-input v-model="query.name" placeholder="请输入姓名" clearable @keyup.enter="loadList" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadList">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="name" label="姓名" min-width="90" />
        <el-table-column prop="gender" label="性别" min-width="70">
          <template #default="scope">
            {{ genderText(scope.row.gender) }}
          </template>
        </el-table-column>
        <el-table-column prop="age" label="年龄" min-width="70" />
        <el-table-column prop="phone" label="联系电话" min-width="130" />
        <el-table-column prop="communityName" label="所属社区" min-width="130" />
        <el-table-column prop="address" label="住址" min-width="180" show-overflow-tooltip />
        <el-table-column prop="riskLevel" label="风险等级" min-width="100">
          <template #default="scope">
            <el-tag :type="riskType(scope.row.riskLevel)">{{ riskLabel(scope.row.riskLevel) }}</el-tag>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="query.current"
        v-model:page-size="query.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadList"
        @current-change="loadList"
        class="mt-4"
      />
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getGridElderlyList } from '@/api/elderly'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const query = reactive({
  current: 1,
  size: 10,
  name: ''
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

function genderText(gender) {
  if (gender === 1 || gender === '1' || gender === '男') return '男'
  if (gender === 2 || gender === '2' || gender === '女') return '女'
  return '未知'
}

function resetQuery() {
  query.current = 1
  query.size = 10
  query.name = ''
  loadList()
}

async function loadList() {
  loading.value = true
  try {
    const res = await getGridElderlyList({
      current: query.current,
      size: query.size,
      name: query.name
    })
    const data = res.data
    tableData.value = extractList(data)
    total.value = data && typeof data.total === 'number' ? data.total : tableData.value.length
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadList()
})
</script>

<style scoped>
.card-header {
  font-size: 16px;
  font-weight: 600;
}

.search-form {
  margin-bottom: 12px;
}

.mt-4 {
  margin-top: 16px;
}
</style>
