<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>处方管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>开具处方
          </el-button>
        </div>
      </template>

      <!-- 搜索 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width:120px">
            <el-option label="待取药" :value="0" />
            <el-option label="已取药" :value="1" />
            <el-option label="已作废" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 列表 -->
      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="prescriptionNo" label="处方编号" width="190" />
        <el-table-column prop="elderlyName" label="患者" width="90" />
        <el-table-column prop="doctorName" label="开方医生" width="100" />
        <el-table-column prop="diagnosis" label="诊断" min-width="160" show-overflow-tooltip />
        <el-table-column prop="totalAmount" label="金额(元)" width="100" align="right">
          <template #default="{ row }">
            <span class="amount-text">¥{{ row.totalAmount?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="validDays" label="有效天数" width="90" align="center">
          <template #default="{ row }">{{ row.validDays }}天</template>
        </el-table-column>
        <el-table-column prop="issueTime" label="开具时间" width="160" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusName(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">详情</el-button>
            <el-button v-if="row.status === 0" link type="success" @click="handlePickup(row)">确认取药</el-button>
            <el-button v-if="row.status === 0" link type="danger" @click="handleCancel(row)">作废</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.current"
        v-model:page-size="queryParams.size"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="getList"
        @current-change="getList"
      />
    </el-card>

    <!-- 开具处方对话框 -->
    <el-dialog v-model="dialogVisible" title="开具处方" width="820px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="患者" prop="elderlyId">
              <el-select v-model="form.elderlyId" placeholder="请选择患者" filterable style="width:100%">
                <el-option v-for="p in patientList" :key="p.id" :label="p.name" :value="p.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="有效天数" prop="validDays">
              <el-input-number v-model="form.validDays" :min="1" :max="30" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="诊断说明" prop="diagnosis">
              <el-input v-model="form.diagnosis" type="textarea" :rows="2" placeholder="请填写诊断/主诉" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 药品明细 -->
        <div class="items-header">
          <span>药品明细</span>
          <el-button size="small" type="primary" @click="addItem">添加药品</el-button>
        </div>
        <el-table :data="form.items" border size="small" class="items-table">
          <el-table-column label="药品" min-width="160">
            <template #default="{ row, $index }">
              <el-select v-model="row.drugId" placeholder="选择药品" filterable @change="onDrugChange($index)"
                style="width:100%">
                <el-option v-for="d in drugOptions" :key="d.id" :label="d.drugName + ' ' + d.specification"
                  :value="d.id" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="剂量" width="100">
            <template #default="{ row }">
              <el-input v-model="row.dosage" placeholder="如：1片" />
            </template>
          </el-table-column>
          <el-table-column label="频次" width="120">
            <template #default="{ row }">
              <el-input v-model="row.frequency" placeholder="如：每日3次" />
            </template>
          </el-table-column>
          <el-table-column label="用法" width="120">
            <template #default="{ row }">
              <el-input v-model="row.usageMethod" placeholder="如：饭后口服" />
            </template>
          </el-table-column>
          <el-table-column label="数量" width="90">
            <template #default="{ row }">
              <el-input-number v-model="row.quantity" :min="1" style="width:80px" />
            </template>
          </el-table-column>
          <el-table-column label="单价" width="90">
            <template #default="{ row }">
              <span class="amount-text">¥{{ row.unitPrice?.toFixed(2) || '0.00' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="小计" width="90">
            <template #default="{ row }">
              <span class="amount-text">¥{{ ((row.unitPrice || 0) * (row.quantity || 1)).toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="" width="60">
            <template #default="{ $index }">
              <el-button link type="danger" @click="removeItem($index)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="total-line">
          处方总金额：<strong class="amount-text">¥{{ calcTotal }}</strong>
        </div>
        <el-form-item label="备注" style="margin-top:12px">
          <el-input v-model="form.remark" placeholder="其他说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">开具处方</el-button>
      </template>
    </el-dialog>

    <!-- 处方详情对话框 -->
    <el-dialog v-model="detailVisible" title="处方详情" width="680px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="处方编号">{{ detail?.prescriptionNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(detail?.status)" size="small">{{ getStatusName(detail?.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="患者">{{ detail?.elderlyName }}</el-descriptions-item>
        <el-descriptions-item label="开方医生">{{ detail?.doctorName }}</el-descriptions-item>
        <el-descriptions-item label="诊断">{{ detail?.diagnosis }}</el-descriptions-item>
        <el-descriptions-item label="有效天数">{{ detail?.validDays }}天</el-descriptions-item>
        <el-descriptions-item label="开具时间">{{ detail?.issueTime }}</el-descriptions-item>
        <el-descriptions-item label="取药时间">{{ detail?.pickupTime || '—' }}</el-descriptions-item>
        <el-descriptions-item label="处方金额" :span="2">
          <strong class="amount-text">¥{{ detail?.totalAmount?.toFixed(2) }}</strong>
        </el-descriptions-item>
      </el-descriptions>
      <div class="items-header" style="margin-top:16px">药品明细</div>
      <el-table :data="detail?.items" border size="small">
        <el-table-column prop="drugName" label="药品名称" min-width="120" />
        <el-table-column prop="specification" label="规格" width="130" />
        <el-table-column prop="dosage" label="剂量" width="80" />
        <el-table-column prop="frequency" label="频次" width="100" />
        <el-table-column prop="usageMethod" label="用法" width="110" />
        <el-table-column prop="quantity" label="数量" width="65" align="center" />
        <el-table-column prop="unitPrice" label="单价" width="80" align="right">
          <template #default="{ row }">¥{{ row.unitPrice?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="subtotal" label="小计" width="80" align="right">
          <template #default="{ row }">
            <span class="amount-text">¥{{ row.subtotal?.toFixed(2) }}</span>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getPrescriptionList, createPrescription, confirmPickup, cancelPrescription, getPrescriptionDetail, getAvailableDrugs } from '@/api/drug'
import { getElderlyList } from '@/api/elderly'

const loading = ref(false)
const submitLoading = ref(false)
const list = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const detail = ref(null)
const patientList = ref([])
const drugOptions = ref([])
const formRef = ref(null)

const queryParams = reactive({ current: 1, size: 10, status: null })
const form = reactive({
  elderlyId: null, diagnosis: '', validDays: 3, remark: '',
  items: []
})
const rules = {
  elderlyId: [{ required: true, message: '请选择患者', trigger: 'change' }],
  diagnosis: [{ required: true, message: '请填写诊断说明', trigger: 'blur' }],
}

const calcTotal = computed(() =>
  form.items.reduce((sum, i) => sum + (i.unitPrice || 0) * (i.quantity || 1), 0).toFixed(2)
)

const getStatusName = (s) => ['待取药', '已取药', '已作废'][s] ?? '—'
const getStatusType = (s) => ['warning', 'success', 'info'][s] ?? ''

const getList = async () => {
  loading.value = true
  try {
    const res = await getPrescriptionList(queryParams)
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

const handleSearch = () => { queryParams.current = 1; getList() }
const handleReset = () => { queryParams.status = null; queryParams.current = 1; getList() }

const handleAdd = async () => {
  if (!patientList.value.length) {
    const r = await getElderlyList({ current: 1, size: 100 })
    patientList.value = r.data?.records || []
  }
  if (!drugOptions.value.length) {
    const r = await getAvailableDrugs()
    drugOptions.value = r.data || []
  }
  Object.assign(form, { elderlyId: null, diagnosis: '', validDays: 3, remark: '', items: [] })
  dialogVisible.value = true
}

const addItem = () => {
  form.items.push({ drugId: null, drugName: '', specification: '', dosage: '', frequency: '', usageMethod: '饭后口服', quantity: 1, unitPrice: 0, unit: '片' })
}

const removeItem = (idx) => form.items.splice(idx, 1)

const onDrugChange = (idx) => {
  const drugId = form.items[idx].drugId
  const drug = drugOptions.value.find(d => d.id === drugId)
  if (drug) {
    form.items[idx].drugName = drug.drugName
    form.items[idx].specification = drug.specification
    form.items[idx].unitPrice = drug.price
    form.items[idx].unit = drug.unit
  }
}

const handleSubmit = async () => {
  await formRef.value.validate()
  if (!form.items.length) { ElMessage.warning('请至少添加一种药品'); return }
  for (const it of form.items) {
    if (!it.drugId) { ElMessage.warning('请选择药品'); return }
    if (!it.dosage) { ElMessage.warning('请填写剂量'); return }
    if (!it.frequency) { ElMessage.warning('请填写频次'); return }
  }
  submitLoading.value = true
  try {
    await createPrescription({ ...form })
    ElMessage.success('处方开具成功')
    dialogVisible.value = false
    getList()
  } finally { submitLoading.value = false }
}

const handleView = async (row) => {
  const res = await getPrescriptionDetail(row.id)
  detail.value = res.data
  detailVisible.value = true
}

const handlePickup = async (row) => {
  await ElMessageBox.confirm(`确认患者【${row.elderlyName}】已取药？`, '取药确认', { type: 'success' })
  await confirmPickup(row.id)
  ElMessage.success('取药确认成功')
  getList()
}

const handleCancel = async (row) => {
  const { value: reason } = await ElMessageBox.prompt('请输入作废原因', '作废处方', {
    inputPlaceholder: '作废原因（必填）', inputValidator: v => !!v || '请填写原因'
  })
  await cancelPrescription(row.id, reason)
  ElMessage.success('处方已作废')
  getList()
}

onMounted(getList)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 16px; }
.amount-text { color: #e6a23c; font-weight: 600; }
.items-header { display: flex; justify-content: space-between; align-items: center; padding: 8px 0; font-weight: 600; color: #303133; }
.items-table { margin-bottom: 8px; }
.total-line { text-align: right; padding: 8px 0; font-size: 14px; color: #606266; }
.el-pagination { margin-top: 16px; justify-content: flex-end; }
</style>
