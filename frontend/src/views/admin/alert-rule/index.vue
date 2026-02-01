<template>
  <div class="alert-rule-manage">
    <div class="page-card">
      <!-- 操作栏 -->
      <div class="table-toolbar">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增规则
        </el-button>
      </div>
      
      <!-- 数据表格 -->
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="ruleName" label="规则名称" width="180" />
        <el-table-column prop="indicator" label="监测指标" width="120">
          <template #default="{ row }">
            {{ indicatorMap[row.indicator] || row.indicator }}
          </template>
        </el-table-column>
        <el-table-column label="阈值范围" width="150">
          <template #default="{ row }">
            {{ formatThreshold(row) }}
          </template>
        </el-table-column>
        <el-table-column prop="riskLevel" label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag :type="riskLevelType[row.riskLevel]" size="small">
              {{ riskLevelMap[row.riskLevel] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="alertMessage" label="预警消息" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="handleStatusChange(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="规则名称" prop="ruleName">
          <el-input v-model="formData.ruleName" placeholder="请输入规则名称" />
        </el-form-item>
        <el-form-item label="监测指标" prop="indicator">
          <el-select v-model="formData.indicator" placeholder="请选择" style="width: 100%">
            <el-option label="收缩压" value="blood_pressure_high" />
            <el-option label="舒张压" value="blood_pressure_low" />
            <el-option label="血糖" value="blood_sugar" />
            <el-option label="心率" value="heart_rate" />
            <el-option label="体温" value="temperature" />
            <el-option label="血氧" value="blood_oxygen" />
          </el-select>
        </el-form-item>
        <el-form-item label="比较运算符" prop="operator">
          <el-select v-model="formData.operator" placeholder="请选择" style="width: 100%">
            <el-option label="大于" value="gt" />
            <el-option label="大于等于" value="gte" />
            <el-option label="小于" value="lt" />
            <el-option label="小于等于" value="lte" />
            <el-option label="区间" value="between" />
          </el-select>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="最小阈值">
              <el-input-number v-model="formData.thresholdMin" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最大阈值">
              <el-input-number v-model="formData.thresholdMax" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="风险等级" prop="riskLevel">
          <el-radio-group v-model="formData.riskLevel">
            <el-radio value="low">低风险</el-radio>
            <el-radio value="medium">中风险</el-radio>
            <el-radio value="high">高风险</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="预警消息" prop="alertMessage">
          <el-input v-model="formData.alertMessage" placeholder="请输入预警消息模板" />
        </el-form-item>
        <el-form-item label="处理建议">
          <el-input v-model="formData.suggestion" type="textarea" :rows="3" placeholder="请输入处理建议" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAlertRuleList, addAlertRule, updateAlertRule, deleteAlertRule } from '@/api/alert'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const formRef = ref()
const submitLoading = ref(false)

const indicatorMap = {
  blood_pressure_high: '收缩压',
  blood_pressure_low: '舒张压',
  blood_sugar: '血糖',
  heart_rate: '心率',
  temperature: '体温',
  blood_oxygen: '血氧'
}

const riskLevelMap = { low: '低风险', medium: '中风险', high: '高风险' }
const riskLevelType = { low: 'success', medium: 'warning', high: 'danger' }

const formData = reactive({
  id: undefined,
  ruleName: '',
  indicator: '',
  operator: 'gte',
  thresholdMin: null,
  thresholdMax: null,
  riskLevel: 'medium',
  alertMessage: '',
  suggestion: '',
  status: 1
})

const formRules = {
  ruleName: [{ required: true, message: '请输入规则名称', trigger: 'blur' }],
  indicator: [{ required: true, message: '请选择监测指标', trigger: 'change' }],
  operator: [{ required: true, message: '请选择运算符', trigger: 'change' }],
  riskLevel: [{ required: true, message: '请选择风险等级', trigger: 'change' }],
  alertMessage: [{ required: true, message: '请输入预警消息', trigger: 'blur' }]
}

const formatThreshold = (row) => {
  if (row.operator === 'between') {
    return `${row.thresholdMin} ~ ${row.thresholdMax}`
  } else if (row.operator === 'gt' || row.operator === 'gte') {
    return `>= ${row.thresholdMin || row.thresholdMax}`
  } else {
    return `< ${row.thresholdMax || row.thresholdMin}`
  }
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAlertRuleList()
    tableData.value = res.data?.records || res.data?.list || []
  } catch (error) {
    console.error('获取预警规则列表失败:', error)
    ElMessage.error('获取预警规则列表失败')
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  Object.assign(formData, {
    id: undefined, ruleName: '', indicator: '', operator: 'gte',
    thresholdMin: null, thresholdMax: null, riskLevel: 'medium',
    alertMessage: '', suggestion: '', status: 1
  })
}

const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogTitle.value = '新增预警规则'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  Object.assign(formData, row)
  isEdit.value = true
  dialogTitle.value = '编辑预警规则'
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateAlertRule(formData.id, formData)
      ElMessage.success('修改成功')
    } else {
      await addAlertRule(formData)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('保存预警规则失败:', error)
    ElMessage.error(isEdit.value ? '修改失败' : '新增失败')
  } finally {
    submitLoading.value = false
  }
}

const handleStatusChange = async (row) => {
  try {
    await updateAlertRule(row.id, { status: row.status })
    ElMessage.success('状态修改成功')
  } catch (error) {
    console.error('修改状态失败:', error)
    ElMessage.error('修改状态失败')
    // 回滚状态
    row.status = row.status === 1 ? 0 : 1
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定删除该规则吗？', '提示', { type: 'warning' })
  try {
    await deleteAlertRule(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    console.error('删除预警规则失败:', error)
    ElMessage.error('删除失败')
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.alert-rule-manage {
  .page-card {
    background-color: #fff;
    border-radius: 8px;
    padding: 20px;
  }
  
  .table-toolbar {
    margin-bottom: 16px;
  }
}
</style>
