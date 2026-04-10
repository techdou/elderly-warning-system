<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>{{ isManager ? '上报处理' : '我的上报' }}</span>
          <el-button v-if="!isManager" type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>新建上报
          </el-button>
        </div>
      </template>

      <!-- 搜索区域 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 150px">
            <el-option label="待处理" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已拒绝" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 列表 -->
      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="elderlyName" label="涉及老人" width="100" />
        <el-table-column prop="reportType" label="上报类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getReportTypeTag(row.reportType)">
              {{ getReportTypeText(row.reportType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="diseaseCategory" label="疾病类别" width="100">
          <template #default="{ row }">
            {{ getDiseaseCategoryText(row.diseaseCategory) }}
          </template>
        </el-table-column>
        <el-table-column prop="urgencyLevel" label="紧急程度" width="100">
          <template #default="{ row }">
            <el-tag :type="getUrgencyType(row.urgencyLevel)">
              {{ getUrgencyText(row.urgencyLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reportContent" label="上报内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="上报时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button v-if="isManager && row.status === 0" link type="warning" @click="handleProcess(row)">处理</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.current"
        v-model:page-size="queryParams.size"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="getList"
        @current-change="getList"
      />
    </el-card>

    <!-- 新建上报弹窗 -->
    <el-dialog v-model="createDialogVisible" title="新建上报" width="600px">
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="100px">
        <el-form-item label="涉及老人" prop="elderlyId">
          <el-select v-model="createForm.elderlyId" placeholder="请选择老人" filterable style="width: 100%">
            <el-option v-for="item in elderlyList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="上报类型" prop="reportType">
          <el-select v-model="createForm.reportType" placeholder="请选择类型" style="width: 100%">
            <el-option label="病情上报" value="disease" />
            <el-option label="转诊申请" value="referral" />
            <el-option label="紧急求助" value="urgent" />
          </el-select>
        </el-form-item>
        <el-form-item label="疾病类别">
          <el-select v-model="createForm.diseaseCategory" placeholder="请选择类别" style="width: 100%">
            <el-option label="精神类" value="mental" />
            <el-option label="慢性病类" value="chronic" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="紧急程度" prop="urgencyLevel">
          <el-select v-model="createForm.urgencyLevel" placeholder="请选择紧急程度" style="width: 100%">
            <el-option label="普通" :value="1" />
            <el-option label="紧急" :value="2" />
            <el-option label="特急" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="上报内容" prop="reportContent">
          <el-input v-model="createForm.reportContent" type="textarea" :rows="4" placeholder="请详细描述情况" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitCreate">提交</el-button>
      </template>
    </el-dialog>

    <!-- 处理上报弹窗 -->
    <el-dialog v-model="processDialogVisible" title="处理上报" width="500px">
      <el-form ref="processFormRef" :model="processForm" :rules="processRules" label-width="100px">
        <el-form-item label="处理结果" prop="status">
          <el-radio-group v-model="processForm.status">
            <el-radio :value="1">处理中</el-radio>
            <el-radio :value="2">已完成</el-radio>
            <el-radio :value="3">已拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处理说明" prop="handleResult">
          <el-input v-model="processForm.handleResult" type="textarea" :rows="3" placeholder="请输入处理说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitProcess">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getMyReports, getPendingReports, createReport, handleReport } from '@/api/gridReport'
import { getElderlyList } from '@/api/elderly'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const isManager = computed(() => {
  const role = userStore.roleCode
  return role === 'admin' || role === 'grid_admin'
})

const queryParams = reactive({
  current: 1,
  size: 10,
  status: null
})

const loading = ref(false)
const total = ref(0)
const tableData = ref([])
const elderlyList = ref([])

// 新建上报
const createDialogVisible = ref(false)
const createFormRef = ref()
const createForm = reactive({
  elderlyId: null,
  reportType: '',
  diseaseCategory: '',
  urgencyLevel: 1,
  reportContent: ''
})
const createRules = {
  elderlyId: [{ required: true, message: '请选择老人', trigger: 'change' }],
  reportType: [{ required: true, message: '请选择上报类型', trigger: 'change' }],
  urgencyLevel: [{ required: true, message: '请选择紧急程度', trigger: 'change' }],
  reportContent: [{ required: true, message: '请输入上报内容', trigger: 'blur' }]
}

// 处理上报
const processDialogVisible = ref(false)
const processFormRef = ref()
const currentReport = ref(null)
const processForm = reactive({
  status: 2,
  handleResult: ''
})
const processRules = {
  status: [{ required: true, message: '请选择处理结果', trigger: 'change' }],
  handleResult: [{ required: true, message: '请输入处理说明', trigger: 'blur' }]
}

const getReportTypeText = (type) => {
  const map = { disease: '病情上报', referral: '转诊申请', urgent: '紧急求助' }
  return map[type] || type
}

const getReportTypeTag = (type) => {
  const map = { disease: '', referral: 'warning', urgent: 'danger' }
  return map[type] || ''
}

const getDiseaseCategoryText = (category) => {
  const map = { mental: '精神类', chronic: '慢性病类', other: '其他' }
  return map[category] || category
}

const getUrgencyText = (level) => {
  const map = { 1: '普通', 2: '紧急', 3: '特急' }
  return map[level] || level
}

const getUrgencyType = (level) => {
  const map = { 1: 'info', 2: 'warning', 3: 'danger' }
  return map[level] || ''
}

const getStatusText = (status) => {
  const map = { 0: '待处理', 1: '处理中', 2: '已完成', 3: '已拒绝' }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = { 0: 'danger', 1: 'warning', 2: 'success', 3: 'info' }
  return map[status] || ''
}

const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    let res
    if (isManager.value) {
      res = await getPendingReports(params)
    } else {
      res = await getMyReports(params)
    }
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取列表失败:', error)
  } finally {
    loading.value = false
  }
}

const loadElderlyList = async () => {
  try {
    const res = await getElderlyList({ size: 1000 })
    elderlyList.value = res.data?.records || []
  } catch (error) {
    console.error('获取老人列表失败:', error)
  }
}

const handleSearch = () => {
  queryParams.current = 1
  getList()
}

const handleReset = () => {
  queryParams.status = null
  handleSearch()
}

const handleCreate = () => {
  Object.assign(createForm, {
    elderlyId: null,
    reportType: '',
    diseaseCategory: '',
    urgencyLevel: 1,
    reportContent: ''
  })
  createDialogVisible.value = true
  loadElderlyList()
}

const handleSubmitCreate = async () => {
  const valid = await createFormRef.value.validate().catch(() => false)
  if (!valid) return
  try {
    await createReport(createForm)
    ElMessage.success('上报成功')
    createDialogVisible.value = false
    getList()
  } catch (error) {
    console.error('上报失败:', error)
  }
}

const handleView = (row) => {
  // 查看详情，可以弹窗显示
  ElMessage.info(`上报内容：${row.reportContent}`)
}

const handleProcess = (row) => {
  currentReport.value = row
  Object.assign(processForm, { status: 2, handleResult: '' })
  processDialogVisible.value = true
}

const handleSubmitProcess = async () => {
  const valid = await processFormRef.value.validate().catch(() => false)
  if (!valid) return
  try {
    await handleReport(currentReport.value.id, processForm)
    ElMessage.success('处理成功')
    processDialogVisible.value = false
    getList()
  } catch (error) {
    console.error('处理失败:', error)
  }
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
  margin-bottom: 16px;
}

.el-pagination {
  margin-top: 20px;
}
</style>
