<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>医嘱管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增医嘱
          </el-button>
        </div>
      </template>

      <!-- 搜索 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="医嘱类型">
          <el-select v-model="queryParams.orderType" placeholder="全部" clearable style="width: 120px">
            <el-option label="长期医嘱" :value="1" />
            <el-option label="临时医嘱" :value="2" />
            <el-option label="出院医嘱" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="已开立" :value="0" />
            <el-option label="执行中" :value="1" />
            <el-option label="已停止" :value="2" />
            <el-option label="已完成" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 列表 -->
      <el-table :data="orderList" v-loading="loading" border>
        <el-table-column prop="elderlyName" label="患者" width="100" />
        <el-table-column prop="orderType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.orderType)" size="small">{{ getTypeName(row.orderType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="医嘱内容" min-width="250" show-overflow-tooltip />
        <el-table-column prop="createTime" label="开具时间" width="160" />
        <el-table-column prop="startTime" label="开始日期" width="160" />
        <el-table-column prop="endTime" label="结束日期" width="160" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusName(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">详情</el-button>
            <el-button v-if="row.status === 1" link type="warning" @click="handleStop(row)">停止</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="getList"
        @current-change="getList"
      />
    </el-card>

    <!-- 新增医嘱对话框 -->
    <el-dialog v-model="dialogVisible" title="新增医嘱" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="选择患者" prop="elderlyId">
          <el-select v-model="form.elderlyId" placeholder="请选择患者" filterable>
            <el-option v-for="p in patientList" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="医嘱类型" prop="orderType">
          <el-radio-group v-model="form.orderType">
            <el-radio :label="1">长期医嘱</el-radio>
            <el-radio :label="2">临时医嘱</el-radio>
            <el-radio :label="3">出院医嘱</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="医嘱内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="请输入医嘱内容" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择时间" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择时间（可选）" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" placeholder="其他说明" />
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
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getOrderList, createOrder, updateOrderStatus } from '@/api/order'
import { getElderlyList } from '@/api/elderly'

const route = useRoute()

const queryParams = reactive({
  current: 1,
  size: 10,
  orderType: null,
  status: null
})

const loading = ref(false)
const total = ref(0)
const orderList = ref([])
const patientList = ref([])
const submitLoading = ref(false)

const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({
  elderlyId: null,
  orderType: 1,  // 1-长期医嘱，2-临时医嘱，3-出院医嘱
  content: '',
  startTime: '',
  endTime: '',
  remark: ''
})

const rules = {
  elderlyId: [{ required: true, message: '请选择患者', trigger: 'change' }],
  orderType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入医嘱内容', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }]
}

// orderType: 1-长期医嘱，2-临时医嘱，3-出院医嘱
const getTypeTag = (orderType) => {
  const map = { 1: 'primary', 2: 'success', 3: 'info' }
  return map[orderType] || ''
}

const getTypeName = (orderType) => {
  const map = { 1: '长期医嘱', 2: '临时医嘱', 3: '出院医嘱' }
  return map[orderType] || orderType
}

// status: 0-已开立，1-执行中，2-已停止，3-已完成
const getStatusType = (status) => {
  const map = { 0: '', 1: 'success', 2: 'warning', 3: 'info' }
  return map[status] || 'info'
}

const getStatusName = (status) => {
  const map = { 0: '已开立', 1: '执行中', 2: '已停止', 3: '已完成' }
  return map[status] || status
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getOrderList(queryParams)
    orderList.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取医嘱列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchPatientList = async () => {
  try {
    const res = await getElderlyList({ size: 100 })
    patientList.value = res.data?.records || res.data?.list || []
  } catch (error) {
    console.error('获取患者列表失败:', error)
  }
}

const handleSearch = () => {
  queryParams.current = 1
  getList()
}

const handleReset = () => {
  queryParams.orderType = null
  queryParams.status = null
  handleSearch()
}

const handleAdd = () => {
  form.elderlyId = route.query.patientId ? parseInt(route.query.patientId) : (route.query.elderlyId ? parseInt(route.query.elderlyId) : null)
  form.orderType = 1
  form.content = ''
  form.startTime = new Date().toISOString().replace('T', ' ').substring(0, 19)
  form.endTime = ''
  form.remark = ''
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    await createOrder(form)
    ElMessage.success('医嘱已保存')
    dialogVisible.value = false
    getList()
  } catch (error) {
    console.error('保存医嘱失败:', error)
    ElMessage.error('保存失败')
  } finally {
    submitLoading.value = false
  }
}

const handleView = (row) => {
  ElMessage.info('查看详情功能开发中')
}

const handleStop = async (row) => {
  await ElMessageBox.confirm('确定停止该医嘱吗？', '提示', { type: 'warning' })
  try {
    await updateOrderStatus(row.id, 2)  // 2-已停止
    ElMessage.success('医嘱已停止')
    getList()
  } catch (error) {
    console.error('停止医嘱失败:', error)
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  getList()
  fetchPatientList()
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
