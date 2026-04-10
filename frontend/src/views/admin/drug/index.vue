<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>药品目录管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增药品
          </el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="药品名称/编码" clearable style="width:180px" />
        </el-form-item>
        <el-form-item label="药品分类">
          <el-select v-model="queryParams.drugCategory" placeholder="全部" clearable style="width:140px">
            <el-option v-for="c in categoryOptions" :key="c" :label="c" :value="c" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width:100px">
            <el-option label="在售" :value="1" />
            <el-option label="下架" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table :data="drugList" v-loading="loading" border stripe>
        <el-table-column prop="drugCode" label="编码" width="100" />
        <el-table-column prop="drugName" label="药品名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="drugAlias" label="别名" width="120" show-overflow-tooltip />
        <el-table-column prop="drugCategory" label="分类" width="110">
          <template #default="{ row }">
            <el-tag size="small" :type="getCategoryType(row.drugCategory)">{{ row.drugCategory }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="specification" label="规格" width="130" show-overflow-tooltip />
        <el-table-column prop="price" label="单价(元)" width="90" align="right">
          <template #default="{ row }">
            <span class="price-text">¥{{ row.price?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="stockQty" label="库存" width="80" align="center">
          <template #default="{ row }">
            <span :class="{ 'stock-warning': row.stockQty <= row.stockWarning }">{{ row.stockQty }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '在售' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="warning" @click="handleStock(row)">库存</el-button>
            <el-button link :type="row.status === 1 ? 'info' : 'success'"
              @click="handleToggleStatus(row)">
              {{ row.status === 1 ? '下架' : '上架' }}
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="680px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="药品编码" prop="drugCode">
              <el-input v-model="form.drugCode" placeholder="请输入药品编码" :disabled="!!form.id" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="药品名称" prop="drugName">
              <el-input v-model="form.drugName" placeholder="请输入药品名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="别名/通用名">
              <el-input v-model="form.drugAlias" placeholder="药品别名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="药品分类" prop="drugCategory">
              <el-select v-model="form.drugCategory" placeholder="选择分类" style="width:100%">
                <el-option v-for="c in categoryOptions" :key="c" :label="c" :value="c" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规格" prop="specification">
              <el-input v-model="form.specification" placeholder="如：5mg×28片/盒" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单位" prop="unit">
              <el-select v-model="form.unit" placeholder="选择单位" style="width:100%">
                <el-option label="片" value="片" />
                <el-option label="粒" value="粒" />
                <el-option label="支" value="支" />
                <el-option label="瓶" value="瓶" />
                <el-option label="袋" value="袋" />
                <el-option label="盒" value="盒" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单价(元)" prop="price">
              <el-input-number v-model="form.price" :min="0" :precision="2" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="库存数量" prop="stockQty">
              <el-input-number v-model="form.stockQty" :min="0" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预警数量">
              <el-input-number v-model="form.stockWarning" :min="0" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="生产厂家">
              <el-input v-model="form.manufacturer" placeholder="厂家名称" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="存储条件">
              <el-input v-model="form.storageCondition" placeholder="如：常温避光保存" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="药品说明">
              <el-input v-model="form.description" type="textarea" :rows="3" placeholder="药品说明" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确认保存</el-button>
      </template>
    </el-dialog>

    <!-- 库存调整对话框 -->
    <el-dialog v-model="stockDialogVisible" title="库存调整" width="400px">
      <div class="stock-info">
        <p>药品：<strong>{{ currentDrug?.drugName }}</strong></p>
        <p>当前库存：<strong>{{ currentDrug?.stockQty }} {{ currentDrug?.unit }}</strong></p>
      </div>
      <el-form :model="stockForm" label-width="90px" style="margin-top:16px">
        <el-form-item label="调整类型">
          <el-radio-group v-model="stockForm.type">
            <el-radio :label="1">入库（+）</el-radio>
            <el-radio :label="-1">出库（-）</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="调整数量">
          <el-input-number v-model="stockForm.qty" :min="1" />
        </el-form-item>
        <el-form-item label="调整原因">
          <el-input v-model="stockForm.reason" placeholder="请填写调整原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="stockDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleStockSubmit">确认调整</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getDrugList, createDrug, updateDrug, deleteDrug,
  updateDrugStatus, adjustDrugStock
} from '@/api/drug'

const categoryOptions = ['降压药', '降糖药', '心血管药', '精神类药', '抗生素', '止痛药', '其他']

const loading = ref(false)
const submitLoading = ref(false)
const drugList = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('新增药品')
const stockDialogVisible = ref(false)
const currentDrug = ref(null)

const queryParams = reactive({ current: 1, size: 10, keyword: '', drugCategory: null, status: null })
const form = reactive({
  id: null, drugCode: '', drugName: '', drugAlias: '', drugCategory: '',
  specification: '', unit: '片', manufacturer: '', approvalNo: '',
  price: 0, stockQty: 0, stockWarning: 50, storageCondition: '', description: ''
})
const stockForm = reactive({ type: 1, qty: 1, reason: '' })
const formRef = ref(null)

const rules = {
  drugCode: [{ required: true, message: '请输入药品编码', trigger: 'blur' }],
  drugName: [{ required: true, message: '请输入药品名称', trigger: 'blur' }],
  drugCategory: [{ required: true, message: '请选择药品分类', trigger: 'change' }],
  specification: [{ required: true, message: '请输入规格', trigger: 'blur' }],
  unit: [{ required: true, message: '请选择单位', trigger: 'change' }],
  price: [{ required: true, message: '请输入单价', trigger: 'blur' }],
  stockQty: [{ required: true, message: '请输入库存数量', trigger: 'blur' }],
}

const getCategoryType = (cat) => {
  const map = { '降压药': 'danger', '降糖药': 'warning', '心血管药': 'success', '精神类药': 'primary' }
  return map[cat] || ''
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getDrugList(queryParams)
    drugList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { queryParams.current = 1; getList() }
const handleReset = () => {
  queryParams.keyword = ''; queryParams.drugCategory = null; queryParams.status = null
  queryParams.current = 1; getList()
}

const resetForm = () => {
  Object.assign(form, {
    id: null, drugCode: '', drugName: '', drugAlias: '', drugCategory: '',
    specification: '', unit: '片', manufacturer: '', approvalNo: '',
    price: 0, stockQty: 0, stockWarning: 50, storageCondition: '', description: ''
  })
}

const handleAdd = () => {
  resetForm(); dialogTitle.value = '新增药品'; dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, { ...row })
  dialogTitle.value = '编辑药品'; dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (form.id) {
      await updateDrug(form.id, form)
      ElMessage.success('修改成功')
    } else {
      await createDrug(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    getList()
  } finally {
    submitLoading.value = false
  }
}

const handleToggleStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  const label = newStatus === 1 ? '上架' : '下架'
  await ElMessageBox.confirm(`确认${label}药品【${row.drugName}】？`, '提示', { type: 'warning' })
  await updateDrugStatus(row.id, newStatus)
  ElMessage.success(`${label}成功`)
  getList()
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除药品【${row.drugName}】？删除后无法恢复`, '警告', { type: 'error' })
  await deleteDrug(row.id)
  ElMessage.success('删除成功')
  getList()
}

const handleStock = (row) => {
  currentDrug.value = row
  Object.assign(stockForm, { type: 1, qty: 1, reason: '' })
  stockDialogVisible.value = true
}

const handleStockSubmit = async () => {
  if (!stockForm.reason) { ElMessage.warning('请填写调整原因'); return }
  await adjustDrugStock(currentDrug.value.id, stockForm.type * stockForm.qty, stockForm.reason)
  ElMessage.success('库存调整成功')
  stockDialogVisible.value = false
  getList()
}

onMounted(getList)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 16px; }
.price-text { color: #e6a23c; font-weight: 600; }
.stock-warning { color: #f56c6c; font-weight: 600; }
.el-pagination { margin-top: 16px; justify-content: flex-end; }
.stock-info p { margin: 6px 0; color: #606266; }
</style>
