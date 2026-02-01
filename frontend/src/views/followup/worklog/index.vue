<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>工作日志</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>写日志
          </el-button>
        </div>
      </template>

      <!-- 搜索区域 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="日志类型">
          <el-select v-model="queryParams.logType" placeholder="全部" clearable style="width: 140px">
            <el-option label="日常工作" :value="1" />
            <el-option label="随访记录" :value="2" />
            <el-option label="上门服务" :value="3" />
            <el-option label="会议培训" :value="4" />
            <el-option label="其他" :value="5" />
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

      <!-- 日志列表 -->
      <div class="log-list">
        <div v-for="log in logList" :key="log.id" class="log-item">
          <div class="log-date">
            <div class="day">{{ formatDay(log.logDate) }}</div>
            <div class="month">{{ formatMonth(log.logDate) }}</div>
          </div>
          <div class="log-content">
            <div class="log-header">
              <el-tag :type="getTypeTag(log.logType)" size="small">{{ getTypeName(log.logType) }}</el-tag>
              <span class="log-time">{{ log.createTime }}</span>
            </div>
            <div class="log-title">{{ log.title }}</div>
            <div class="log-text">{{ log.content }}</div>
            <div class="log-footer">
              <span>创建时间：{{ log.createTime || '-' }}</span>
            </div>
          </div>
          <div class="log-actions">
            <el-button link type="primary" @click="handleEdit(log)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(log)">删除</el-button>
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

    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="日志类型" prop="logType">
          <el-select v-model="form.logType" placeholder="请选择">
            <el-option label="日常工作" :value="1" />
            <el-option label="随访记录" :value="2" />
            <el-option label="上门服务" :value="3" />
            <el-option label="会议培训" :value="4" />
            <el-option label="其他" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="日志日期" prop="logDate">
          <el-date-picker v-model="form.logDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="日志标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="日志内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="问题困难">
          <el-input v-model="form.problems" type="textarea" :rows="2" placeholder="工作中遇到的问题（可选）" />
        </el-form-item>
        <el-form-item label="明日计划">
          <el-input v-model="form.nextPlan" type="textarea" :rows="2" placeholder="明天的工作计划（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { getWorkLogList, addWorkLog, updateWorkLog, deleteWorkLog } from '@/api/followup'

const queryParams = reactive({
  current: 1,
  size: 10,
  logType: null,
  startDate: '',
  endDate: ''
})

const dateRange = ref([])
const total = ref(0)
const logList = ref([])
const loading = ref(false)
const submitLoading = ref(false)

const dialogVisible = ref(false)
const dialogTitle = computed(() => form.id ? '编辑日志' : '新增日志')
const formRef = ref()
const form = reactive({
  id: null,
  logType: 1,
  logDate: '',
  title: '',
  content: '',
  problems: '',
  nextPlan: '',
  remark: ''
})

const rules = {
  logType: [{ required: true, message: '请选择日志类型', trigger: 'change' }],
  logDate: [{ required: true, message: '请选择日志日期', trigger: 'change' }],
  title: [{ required: true, message: '请输入日志标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入日志内容', trigger: 'blur' }]
}

// logType: 1-日常工作，2-随访记录，3-上门服务，4-会议培训，5-其他
const getTypeTag = (logType) => {
  const map = { 1: '', 2: 'success', 3: 'info', 4: 'warning', 5: 'danger' }
  return map[logType] || ''
}

const getTypeName = (logType) => {
  const map = { 1: '日常工作', 2: '随访记录', 3: '上门服务', 4: '会议培训', 5: '其他' }
  return map[logType] || logType
}

const formatDay = (date) => {
  if (!date) return ''
  return new Date(date).getDate()
}
const formatMonth = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getMonth() + 1}月`
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getWorkLogList(queryParams)
    logList.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取工作日志失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  if (dateRange.value && dateRange.value.length === 2) {
    queryParams.startDate = dateRange.value[0]
    queryParams.endDate = dateRange.value[1]
  }
  queryParams.current = 1
  getList()
}

const handleReset = () => {
  dateRange.value = []
  queryParams.logType = null
  queryParams.startDate = ''
  queryParams.endDate = ''
  handleSearch()
}

const resetForm = () => {
  form.id = null
  form.logType = 1
  form.logDate = new Date().toISOString().split('T')[0]
  form.title = ''
  form.content = ''
  form.problems = ''
  form.nextPlan = ''
  form.remark = ''
}

const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (form.id) {
      await updateWorkLog(form.id, form)
    } else {
      await addWorkLog(form)
    }
    ElMessage.success(form.id ? '更新成功' : '添加成功')
    dialogVisible.value = false
    getList()
  } catch (error) {
    console.error('保存工作日志失败:', error)
    ElMessage.error('保存失败')
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该日志吗？', '提示', { type: 'warning' }).then(async () => {
    try {
      await deleteWorkLog(row.id)
      ElMessage.success('删除成功')
      getList()
    } catch (error) {
      console.error('删除工作日志失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.log-list {
  margin-bottom: 20px;
}

.log-item {
  display: flex;
  padding: 16px;
  border-bottom: 1px solid #ebeef5;
  
  &:hover {
    background-color: #f5f7fa;
  }
}

.log-date {
  width: 60px;
  text-align: center;
  margin-right: 16px;
  
  .day {
    font-size: 24px;
    font-weight: bold;
    color: #409eff;
  }
  
  .month {
    font-size: 12px;
    color: #909399;
  }
}

.log-content {
  flex: 1;
  
  .log-header {
    margin-bottom: 8px;
    
    .log-time {
      margin-left: 10px;
      font-size: 12px;
      color: #909399;
    }
  }
  
  .log-title {
    font-size: 16px;
    font-weight: 500;
    margin-bottom: 8px;
  }
  
  .log-text {
    color: #606266;
    margin-bottom: 8px;
    line-height: 1.6;
  }
  
  .log-footer {
    font-size: 12px;
    color: #909399;
    
    span {
      margin-right: 16px;
      
      .el-icon {
        margin-right: 4px;
      }
    }
  }
}

.log-actions {
  display: flex;
  align-items: center;
}
</style>
