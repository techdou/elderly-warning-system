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
          <el-select v-model="queryParams.type" placeholder="全部" clearable>
            <el-option label="日常工作" value="daily" />
            <el-option label="随访记录" value="followup" />
            <el-option label="预警处置" value="alert" />
            <el-option label="上门服务" value="service" />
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
              <el-tag :type="getTypeTag(log.type)" size="small">{{ getTypeName(log.type) }}</el-tag>
              <span class="log-time">{{ log.logTime }}</span>
            </div>
            <div class="log-title">{{ log.title }}</div>
            <div class="log-text">{{ log.content }}</div>
            <div class="log-footer">
              <span v-if="log.elderlyName">
                <el-icon><User /></el-icon>{{ log.elderlyName }}
              </span>
              <span>
                <el-icon><Location /></el-icon>{{ log.location || '未记录' }}
              </span>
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
        <el-form-item label="日志类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择">
            <el-option label="日常工作" value="daily" />
            <el-option label="随访记录" value="followup" />
            <el-option label="预警处置" value="alert" />
            <el-option label="上门服务" value="service" />
          </el-select>
        </el-form-item>
        <el-form-item label="日志日期" prop="logDate">
          <el-date-picker v-model="form.logDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="日志标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="关联老人">
          <el-select v-model="form.elderlyId" placeholder="请选择（可选）" clearable filterable>
            <el-option v-for="item in elderlyList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="位置">
          <el-input v-model="form.location" placeholder="请输入位置" />
        </el-form-item>
        <el-form-item label="日志内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="5" placeholder="请输入内容" />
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
import { Plus, Search, Refresh, User, Location } from '@element-plus/icons-vue'
import { getWorkLogList, addWorkLog, updateWorkLog, deleteWorkLog } from '@/api/followup'
import { getGridElderlyList } from '@/api/elderly'

const queryParams = reactive({
  current: 1,
  size: 10,
  type: '',
  startDate: '',
  endDate: ''
})

const dateRange = ref([])
const total = ref(0)
const logList = ref([])
const elderlyList = ref([])
const loading = ref(false)
const submitLoading = ref(false)

const dialogVisible = ref(false)
const dialogTitle = computed(() => form.id ? '编辑日志' : '新增日志')
const formRef = ref()
const form = reactive({
  id: null,
  type: 'daily',
  logDate: '',
  title: '',
  elderlyId: null,
  location: '',
  content: ''
})

const rules = {
  type: [{ required: true, message: '请选择日志类型', trigger: 'change' }],
  logDate: [{ required: true, message: '请选择日志日期', trigger: 'change' }],
  title: [{ required: true, message: '请输入日志标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入日志内容', trigger: 'blur' }]
}

const getTypeTag = (type) => {
  const map = { daily: '', followup: 'success', alert: 'warning', service: 'info' }
  return map[type] || ''
}

const getTypeName = (type) => {
  const map = { daily: '日常工作', followup: '随访记录', alert: '预警处置', service: '上门服务' }
  return map[type] || type
}

const formatDay = (date) => new Date(date).getDate()
const formatMonth = (date) => {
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

const fetchElderlyList = async () => {
  try {
    const res = await getGridElderlyList({ size: 100 })
    elderlyList.value = res.data?.records || res.data?.list || []
  } catch (error) {
    console.error('获取老人列表失败:', error)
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
  queryParams.type = ''
  queryParams.startDate = ''
  queryParams.endDate = ''
  handleSearch()
}

const resetForm = () => {
  form.id = null
  form.type = 'daily'
  form.logDate = new Date().toISOString().split('T')[0]
  form.title = ''
  form.elderlyId = null
  form.location = ''
  form.content = ''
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
  fetchElderlyList()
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
