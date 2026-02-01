<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>上门服务</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增服务
          </el-button>
        </div>
      </template>

      <!-- 搜索区域 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="老人姓名">
          <el-input v-model="queryParams.elderlyName" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="服务类型">
          <el-select v-model="queryParams.serviceType" placeholder="全部" clearable style="width: 120px">
            <el-option label="健康检查" :value="1" />
            <el-option label="用药指导" :value="2" />
            <el-option label="康复训练" :value="3" />
            <el-option label="心理疏导" :value="4" />
            <el-option label="生活照料" :value="5" />
            <el-option label="其他" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="服务状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="待服务" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已取消" :value="3" />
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
        <el-table-column prop="elderlyName" label="老人姓名" width="100" />
        <el-table-column prop="serviceType" label="服务类型" width="100">
          <template #default="{ row }">
            {{ getServiceTypeName(row.serviceType) }}
          </template>
        </el-table-column>
        <el-table-column prop="scheduledTime" label="预约时间" width="160" />
        <el-table-column prop="address" label="服务地址" min-width="180" show-overflow-tooltip />
        <el-table-column prop="description" label="服务内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusName(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="completedTime" label="完成时间" width="160" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" link type="primary" @click="handleStart(row)">开始</el-button>
            <el-button v-if="row.status === 1" link type="success" @click="handleComplete(row)">完成</el-button>
            <el-button link type="primary" @click="handleView(row)">详情</el-button>
            <el-button v-if="row.status === 0" link type="danger" @click="handleCancel(row)">取消</el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="选择老人" prop="elderlyId">
          <el-select v-model="form.elderlyId" placeholder="请选择" filterable>
            <el-option v-for="item in elderlyList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="服务类型" prop="serviceType">
          <el-select v-model="form.serviceType" placeholder="请选择">
            <el-option label="健康检查" :value="1" />
            <el-option label="用药指导" :value="2" />
            <el-option label="康复训练" :value="3" />
            <el-option label="心理疏导" :value="4" />
            <el-option label="生活照料" :value="5" />
            <el-option label="其他" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="预约时间" prop="scheduledTime">
          <el-date-picker v-model="form.scheduledTime" type="datetime" placeholder="选择时间" value-format="YYYY-MM-DD HH:mm" />
        </el-form-item>
        <el-form-item label="服务地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入服务地址" />
        </el-form-item>
        <el-form-item label="服务内容" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入服务内容描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 完成服务对话框 -->
    <el-dialog v-model="completeDialogVisible" title="完成服务" width="500px">
      <el-form ref="completeFormRef" :model="completeForm" :rules="completeRules" label-width="100px">
        <el-form-item label="服务结果" prop="result">
          <el-input v-model="completeForm.result" type="textarea" :rows="4" placeholder="请输入服务结果" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="completeForm.remark" type="textarea" :rows="2" placeholder="其他备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="completeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCompleteSubmit">确认完成</el-button>
      </template>
    </el-dialog>

    <!-- 服务详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="服务详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="老人姓名">{{ detailData.elderlyName }}</el-descriptions-item>
        <el-descriptions-item label="服务类型">{{ getServiceTypeName(detailData.serviceType) }}</el-descriptions-item>
        <el-descriptions-item label="预约时间">{{ detailData.planTime || detailData.scheduledTime }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(detailData.status)">{{ getStatusName(detailData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="服务地址" :span="2">{{ detailData.serviceAddress || detailData.address }}</el-descriptions-item>
        <el-descriptions-item label="服务描述" :span="2">{{ detailData.description }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ detailData.startTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ detailData.endTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="服务时长">{{ detailData.duration ? detailData.duration + '分钟' : '-' }}</el-descriptions-item>
        <el-descriptions-item label="优先级">
          <el-tag :type="detailData.priority === 3 ? 'danger' : detailData.priority === 2 ? 'warning' : 'info'">
            {{ detailData.priority === 3 ? '紧急' : detailData.priority === 2 ? '重要' : '普通' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="服务内容" :span="2">{{ detailData.serviceContent || '-' }}</el-descriptions-item>
        <el-descriptions-item label="服务结果" :span="2">{{ detailData.serviceResult || '-' }}</el-descriptions-item>
        <el-descriptions-item label="老人状态评估" :span="2">{{ detailData.elderlyCondition || '-' }}</el-descriptions-item>
        <el-descriptions-item label="发现问题" :span="2">{{ detailData.problems || '-' }}</el-descriptions-item>
        <el-descriptions-item label="后续建议" :span="2">{{ detailData.suggestions || '-' }}</el-descriptions-item>
        <el-descriptions-item v-if="detailData.cancelReason" label="取消原因" :span="2">{{ detailData.cancelReason }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { getHomeServiceList, addHomeService, getHomeServiceDetail, startHomeService, completeHomeService, cancelHomeService } from '@/api/followup'
import { getGridElderlyList } from '@/api/elderly'

const queryParams = reactive({
  current: 1,
  size: 10,
  elderlyName: '',
  serviceType: null,
  status: null
})

const loading = ref(false)
const total = ref(0)
const tableData = ref([])
const elderlyList = ref([])
const submitLoading = ref(false)

const dialogVisible = ref(false)
const dialogTitle = computed(() => form.id ? '编辑服务' : '新增服务')
const formRef = ref()
const form = reactive({
  id: null,
  elderlyId: null,
  serviceType: null,
  scheduledTime: '',
  address: '',
  description: ''
})

const rules = {
  elderlyId: [{ required: true, message: '请选择老人', trigger: 'change' }],
  serviceType: [{ required: true, message: '请选择服务类型', trigger: 'change' }],
  scheduledTime: [{ required: true, message: '请选择预约时间', trigger: 'change' }],
  address: [{ required: true, message: '请输入服务地址', trigger: 'blur' }],
  description: [{ required: true, message: '请输入服务内容', trigger: 'blur' }]
}

const completeDialogVisible = ref(false)
const completeFormRef = ref()
const completeForm = reactive({
  id: null,
  result: '',
  remark: ''
})
const completeRules = {
  result: [{ required: true, message: '请输入服务结果', trigger: 'blur' }]
}

const getServiceTypeName = (type) => {
  const map = {
    1: '健康检查',
    2: '用药指导',
    3: '康复训练',
    4: '心理疏导',
    5: '生活照料',
    6: '其他'
  }
  return map[type] || type
}

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }
  return map[status] || 'info'
}

const getStatusName = (status) => {
  const map = { 0: '待服务', 1: '进行中', 2: '已完成', 3: '已取消' }
  return map[status] || status
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getHomeServiceList(queryParams)
    tableData.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取上门服务列表失败:', error)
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
  queryParams.current = 1
  getList()
}

const handleReset = () => {
  queryParams.elderlyName = ''
  queryParams.serviceType = null
  queryParams.status = null
  handleSearch()
}

const resetForm = () => {
  form.id = null
  form.elderlyId = null
  form.serviceType = null
  form.scheduledTime = ''
  form.address = ''
  form.description = ''
}

const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    await addHomeService(form)
    ElMessage.success(form.id ? '更新成功' : '添加成功')
    dialogVisible.value = false
    getList()
  } catch (error) {
    console.error('保存上门服务失败:', error)
    ElMessage.error('保存失败')
  } finally {
    submitLoading.value = false
  }
}

const handleStart = (row) => {
  ElMessageBox.confirm('确定开始执行该服务吗？', '提示', { type: 'info' }).then(async () => {
    try {
      await startHomeService(row.id)
      ElMessage.success('服务已开始')
      getList()
    } catch (error) {
      console.error('开始服务失败:', error)
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

const handleComplete = (row) => {
  completeForm.id = row.id
  completeForm.result = ''
  completeForm.remark = ''
  completeDialogVisible.value = true
}

const handleCompleteSubmit = async () => {
  await completeFormRef.value.validate()
  try {
    await completeHomeService(completeForm.id, {
      serviceResult: completeForm.result,
      remark: completeForm.remark
    })
    ElMessage.success('服务已完成')
    completeDialogVisible.value = false
    getList()
  } catch (error) {
    console.error('完成服务失败:', error)
    ElMessage.error('操作失败')
  }
}

const detailDialogVisible = ref(false)
const detailData = ref({})

const handleView = async (row) => {
  try {
    const res = await getHomeServiceDetail(row.id)
    detailData.value = res.data || row
    detailDialogVisible.value = true
  } catch (error) {
    console.error('获取服务详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

const handleCancel = (row) => {
  ElMessageBox.prompt('请输入取消原因', '取消服务', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /.+/,
    inputErrorMessage: '请输入取消原因'
  }).then(async ({ value }) => {
    try {
      await cancelHomeService(row.id, value)
      ElMessage.success('服务已取消')
      getList()
    } catch (error) {
      console.error('取消服务失败:', error)
      ElMessage.error('操作失败')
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
  margin-bottom: 16px;
}
</style>
