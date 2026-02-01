<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>诊疗记录</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增记录
          </el-button>
        </div>
      </template>

      <!-- 搜索 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="诊疗类型">
          <el-select v-model="queryParams.recordType" placeholder="全部" clearable style="width: 140px">
            <el-option label="初诊" :value="1" />
            <el-option label="复诊" :value="2" />
            <el-option label="会诊" :value="3" />
            <el-option label="远程诊疗" :value="4" />
            <el-option label="上门诊疗" :value="5" />
          </el-select>
        </el-form-item>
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
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 列表 -->
      <el-table :data="recordList" v-loading="loading" border>
        <el-table-column prop="elderlyName" label="患者" width="100" />
        <el-table-column prop="visitTime" label="就诊时间" width="160" />
        <el-table-column prop="recordType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.recordType)" size="small">{{ getTypeName(row.recordType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="chiefComplaint" label="主诉" min-width="150" show-overflow-tooltip />
        <el-table-column prop="diagnosis" label="诊断" min-width="150" show-overflow-tooltip />
        <el-table-column prop="prescription" label="处方" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">详情</el-button>
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="选择患者" prop="patientId">
              <el-select v-model="form.patientId" placeholder="请选择" filterable>
                <el-option v-for="p in patientList" :key="p.id" :label="p.name" :value="p.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="诊疗类型" prop="type">
              <el-select v-model="form.type" placeholder="请选择">
                <el-option label="初诊" :value="1" />
                <el-option label="复诊" :value="2" />
                <el-option label="会诊" :value="3" />
                <el-option label="远程诊疗" :value="4" />
                <el-option label="上门诊疗" :value="5" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="就诊时间" prop="visitTime">
          <el-date-picker v-model="form.visitTime" type="datetime" placeholder="选择时间" value-format="YYYY-MM-DD HH:mm" />
        </el-form-item>
        <el-form-item label="主诉" prop="chiefComplaint">
          <el-input v-model="form.chiefComplaint" type="textarea" :rows="2" placeholder="患者主诉症状" />
        </el-form-item>
        <el-form-item label="现病史">
          <el-input v-model="form.presentIllness" type="textarea" :rows="2" placeholder="现病史描述" />
        </el-form-item>
        <el-form-item label="体格检查">
          <el-input v-model="form.physicalExam" type="textarea" :rows="2" placeholder="体格检查结果" />
        </el-form-item>
        <el-form-item label="诊断" prop="diagnosis">
          <el-input v-model="form.diagnosis" placeholder="诊断结果" />
        </el-form-item>
        <el-form-item label="处方">
          <el-input v-model="form.prescription" type="textarea" :rows="2" placeholder="药物处方" />
        </el-form-item>
        <el-form-item label="医嘱">
          <el-input v-model="form.advice" type="textarea" :rows="2" placeholder="医嘱建议" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="诊疗记录详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="患者姓名">{{ detailData.elderlyName }}</el-descriptions-item>
        <el-descriptions-item label="诊疗类型">
          <el-tag :type="getTypeTag(detailData.recordType)" size="small">{{ getTypeName(detailData.recordType) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="就诊时间">{{ detailData.visitTime }}</el-descriptions-item>
        <el-descriptions-item label="接诊医生">{{ detailData.doctorName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="主诉" :span="2">{{ detailData.chiefComplaint || '-' }}</el-descriptions-item>
        <el-descriptions-item label="现病史" :span="2">{{ detailData.presentIllness || '-' }}</el-descriptions-item>
        <el-descriptions-item label="体格检查" :span="2">{{ detailData.physicalExam || '-' }}</el-descriptions-item>
        <el-descriptions-item label="诊断结果" :span="2">{{ detailData.diagnosis || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处方" :span="2">{{ detailData.prescription || '-' }}</el-descriptions-item>
        <el-descriptions-item label="医嘱建议" :span="2">{{ detailData.doctorAdvice || '-' }}</el-descriptions-item>
        <el-descriptions-item label="随访建议" :span="2">{{ detailData.followupAdvice || '-' }}</el-descriptions-item>
        <el-descriptions-item label="下次复诊时间">{{ detailData.nextVisitTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleEditFromDetail">编辑</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getMedicalRecordList, createMedicalRecord, updateMedicalRecord } from '@/api/record'
import { getElderlyList } from '@/api/elderly'

const queryParams = reactive({
  current: 1,
  size: 10,
  recordType: null,
  startDate: '',
  endDate: ''
})

const dateRange = ref([])
const loading = ref(false)
const total = ref(0)
const recordList = ref([])
const patientList = ref([])
const submitLoading = ref(false)

const dialogVisible = ref(false)
const dialogTitle = computed(() => form.id ? '编辑诊疗记录' : '新增诊疗记录')
const detailVisible = ref(false)
const detailData = ref({})
const formRef = ref()
const form = reactive({
  id: null,
  patientId: null,
  type: null,
  visitTime: '',
  chiefComplaint: '',
  presentIllness: '',
  physicalExam: '',
  diagnosis: '',
  prescription: '',
  advice: ''
})

const rules = {
  patientId: [{ required: true, message: '请选择患者', trigger: 'change' }],
  type: [{ required: true, message: '请选择诊疗类型', trigger: 'change' }],
  visitTime: [{ required: true, message: '请选择就诊时间', trigger: 'change' }],
  chiefComplaint: [{ required: true, message: '请输入主诉', trigger: 'blur' }],
  diagnosis: [{ required: true, message: '请输入诊断', trigger: 'blur' }]
}

const getTypeTag = (recordType) => {
  const map = { 1: 'primary', 2: 'success', 3: 'warning', 4: 'info', 5: 'danger' }
  return map[recordType] || ''
}

const getTypeName = (recordType) => {
  const map = { 1: '初诊', 2: '复诊', 3: '会诊', 4: '远程诊疗', 5: '上门诊疗' }
  return map[recordType] || recordType
}

const getList = async () => {
  loading.value = true
  try {
    // 处理日期范围
    if (dateRange.value && dateRange.value.length === 2) {
      queryParams.startDate = dateRange.value[0]
      queryParams.endDate = dateRange.value[1]
    }
    
    const res = await getMedicalRecordList(queryParams)
    recordList.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取诊疗记录失败:', error)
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
  queryParams.recordType = null
  dateRange.value = []
  handleSearch()
}

const resetForm = () => {
  form.id = null
  form.patientId = null
  form.type = null
  form.visitTime = ''
  form.chiefComplaint = ''
  form.presentIllness = ''
  form.physicalExam = ''
  form.diagnosis = ''
  form.prescription = ''
  form.advice = ''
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

const handleView = (row) => {
  detailData.value = { ...row }
  detailVisible.value = true
}

const handleEditFromDetail = () => {
  detailVisible.value = false
  handleEdit(detailData.value)
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (form.id) {
      await updateMedicalRecord(form.id, form)
      ElMessage.success('更新成功')
    } else {
      await createMedicalRecord(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    getList()
  } catch (error) {
    console.error('保存诊疗记录失败:', error)
    ElMessage.error('保存失败')
  } finally {
    submitLoading.value = false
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

.el-table {
  margin-bottom: 16px;
}
</style>
