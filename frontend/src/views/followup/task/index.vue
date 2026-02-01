<template>
  <div class="task-list">
    <div class="page-card">
      <!-- 筛选 -->
      <el-form :model="queryParams" inline class="search-form">
        <el-form-item label="任务类型">
          <el-select v-model="queryParams.taskType" placeholder="全部" clearable style="width: 120px">
            <el-option label="定期随访" :value="1" />
            <el-option label="异常随访" :value="2" />
            <el-option label="用药随访" :value="3" />
            <el-option label="健康评估" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="待执行" :value="0" />
            <el-option label="执行中" :value="1" />
            <el-option label="已完成" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="计划日期">
          <el-date-picker v-model="queryParams.planDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 数据表格 -->
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="elderlyName" label="老年人" width="100" fixed="left" />
        <el-table-column prop="taskType" label="任务类型" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="taskTypeStyle[row.taskType]">{{ taskTypeMap[row.taskType] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="taskSource" label="来源" width="100">
          <template #default="{ row }">
            {{ taskSourceMap[row.taskSource] }}
          </template>
        </el-table-column>
        <el-table-column prop="planTime" label="计划时间" width="180" />
        <el-table-column prop="description" label="任务说明" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType[row.status]" size="small">{{ statusMap[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="primary" link size="small" @click="startTask(row)">开始</el-button>
            <el-button v-if="row.status === 1" type="success" link size="small" @click="goCollect(row.id)">采集</el-button>
            <el-button type="primary" link size="small" @click="viewDetail(row)">详情</el-button>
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
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getFollowupTaskList, startFollowupTask } from '@/api/followup'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryParams = reactive({
  current: 1,
  size: 10,
  taskType: undefined,
  status: undefined,
  planDate: ''
})

const taskTypeMap = { 1: '定期随访', 2: '异常随访', 3: '用药随访', 4: '健康评估' }
const taskTypeStyle = { 1: '', 2: 'danger', 3: 'warning', 4: 'success' }
const taskSourceMap = { 1: '系统自动', 2: '人工创建', 3: '预警触发' }
const statusMap = { 0: '待执行', 1: '执行中', 2: '已完成', 3: '已取消' }
const statusType = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getFollowupTaskList({
      current: queryParams.current,
      size: queryParams.size,
      taskType: queryParams.taskType,
      status: queryParams.status
    })
    tableData.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取任务列表失败:', error)
    ElMessage.error('获取任务列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.current = 1
  fetchData()
}

const resetQuery = () => {
  queryParams.taskType = undefined
  queryParams.status = undefined
  queryParams.planDate = ''
  handleSearch()
}

const startTask = async (row) => {
  try {
    await startFollowupTask(row.id)
    row.status = 1
    ElMessage.success('任务已开始')
  } catch (error) {
    console.error('开始任务失败:', error)
    ElMessage.error(error.message || '操作失败')
  }
}

const goCollect = (id) => {
  router.push(`/followup/task/collect/${id}`)
}

const viewDetail = (row) => {
  router.push(`/followup/task/detail/${row.id}`)
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.task-list {
  .page-card {
    background-color: #fff;
    border-radius: 8px;
    padding: 20px;
  }
  
  .search-form { margin-bottom: 16px; }
  
  .pagination-container {
    margin-top: 16px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
