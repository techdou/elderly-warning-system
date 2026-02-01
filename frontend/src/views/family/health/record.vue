<template>
  <div class="health-record">
    <div class="page-card">
      <h3>健康数据填报</h3>
      
      <!-- 选择老年人 -->
      <el-form-item label="选择老年人" class="elderly-select">
        <el-select v-model="currentElderlyId" placeholder="请选择老年人" @change="handleElderlyChange">
          <el-option v-for="item in elderlyList" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
      </el-form-item>
      
      <!-- 填报表单 -->
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
        class="record-form"
      >
        <el-divider content-position="left">生命体征</el-divider>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="收缩压" prop="bloodPressureHigh">
              <el-input-number
                v-model="formData.bloodPressureHigh"
                :min="50"
                :max="250"
                :precision="0"
                style="width: 100%"
              />
              <span class="unit">mmHg</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="舒张压" prop="bloodPressureLow">
              <el-input-number
                v-model="formData.bloodPressureLow"
                :min="30"
                :max="150"
                :precision="0"
                style="width: 100%"
              />
              <span class="unit">mmHg</span>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="血糖" prop="bloodSugar">
              <el-input-number
                v-model="formData.bloodSugar"
                :min="1"
                :max="35"
                :precision="1"
                :step="0.1"
                style="width: 100%"
              />
              <span class="unit">mmol/L</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="血糖类型">
              <el-radio-group v-model="formData.bloodSugarType">
                <el-radio :value="1">空腹</el-radio>
                <el-radio :value="2">餐后</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="心率" prop="heartRate">
              <el-input-number
                v-model="formData.heartRate"
                :min="30"
                :max="200"
                :precision="0"
                style="width: 100%"
              />
              <span class="unit">次/分</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="体温">
              <el-input-number
                v-model="formData.temperature"
                :min="35"
                :max="42"
                :precision="1"
                :step="0.1"
                style="width: 100%"
              />
              <span class="unit">℃</span>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="血氧">
              <el-input-number
                v-model="formData.bloodOxygen"
                :min="80"
                :max="100"
                :precision="0"
                style="width: 100%"
              />
              <span class="unit">%</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="体重">
              <el-input-number
                v-model="formData.weight"
                :min="20"
                :max="200"
                :precision="1"
                :step="0.5"
                style="width: 100%"
              />
              <span class="unit">kg</span>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-divider content-position="left">其他信息</el-divider>
        
        <el-form-item label="测量时间">
          <el-date-picker
            v-model="formData.recordTime"
            type="datetime"
            placeholder="选择测量时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="备注">
          <el-input
            v-model="formData.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注信息，如：饭后测量、运动后测量等"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" size="large" @click="handleSubmit" :loading="loading">
            <el-icon><Check /></el-icon>
            提交记录
          </el-button>
          <el-button size="large" @click="resetForm">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 最近记录 -->
    <div class="page-card">
      <h3>最近填报记录</h3>
      <el-table :data="recentRecords" stripe>
        <el-table-column prop="recordTime" label="时间" width="180" />
        <el-table-column label="血压" width="120">
          <template #default="{ row }">
            <span :class="getBpClass(row)">
              {{ row.bloodPressureHigh }}/{{ row.bloodPressureLow }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="bloodSugar" label="血糖" width="100">
          <template #default="{ row }">
            {{ row.bloodSugar }} ({{ row.bloodSugarType === 1 ? '空腹' : '餐后' }})
          </template>
        </el-table-column>
        <el-table-column prop="heartRate" label="心率" width="80" />
        <el-table-column prop="temperature" label="体温" width="80" />
        <el-table-column prop="remark" label="备注" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { addHealthRecord, getHealthRecordList } from '@/api/health'
import { getFamilyElderlyList } from '@/api/elderly'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const formRef = ref()
const loading = ref(false)
const currentElderlyId = ref(null)

const elderlyList = ref([])
const recentRecords = ref([])

const formData = reactive({
  elderlyId: null,
  bloodPressureHigh: null,
  bloodPressureLow: null,
  bloodSugar: null,
  bloodSugarType: 1,
  heartRate: null,
  temperature: null,
  bloodOxygen: null,
  weight: null,
  recordTime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
  remark: ''
})

const formRules = {
  bloodPressureHigh: [{ required: true, message: '请输入收缩压', trigger: 'blur' }],
  bloodPressureLow: [{ required: true, message: '请输入舒张压', trigger: 'blur' }]
}

const getBpClass = (row) => {
  if (row.bloodPressureHigh >= 140 || row.bloodPressureLow >= 90) {
    return 'danger'
  } else if (row.bloodPressureHigh >= 130 || row.bloodPressureLow >= 80) {
    return 'warning'
  }
  return ''
}

const handleElderlyChange = (id) => {
  formData.elderlyId = id
  loadRecentRecords()
}

const loadElderlyList = async () => {
  try {
    const res = await getFamilyElderlyList()
    elderlyList.value = res.data || []
    if (elderlyList.value.length > 0) {
      currentElderlyId.value = elderlyList.value[0].id
      formData.elderlyId = elderlyList.value[0].id
      loadRecentRecords()
    }
  } catch (error) {
    console.error('获取老年人列表失败:', error)
  }
}

const loadRecentRecords = async () => {
  if (!currentElderlyId.value) return
  try {
    const res = await getHealthRecordList({
      current: 1,
      size: 5,
      elderlyId: currentElderlyId.value
    })
    recentRecords.value = res.data?.records || res.data?.list || []
  } catch (error) {
    console.error('获取最近记录失败:', error)
  }
}

const handleSubmit = async () => {
  if (!formData.elderlyId) {
    ElMessage.warning('请先选择老年人')
    return
  }
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    await addHealthRecord(formData)
    ElMessage.success('提交成功')
    resetForm()
    loadRecentRecords()
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error(error.message || '提交失败')
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  formData.bloodPressureHigh = null
  formData.bloodPressureLow = null
  formData.bloodSugar = null
  formData.bloodSugarType = 1
  formData.heartRate = null
  formData.temperature = null
  formData.bloodOxygen = null
  formData.weight = null
  formData.recordTime = dayjs().format('YYYY-MM-DD HH:mm:ss')
  formData.remark = ''
}

onMounted(() => {
  loadElderlyList()
})
</script>

<style lang="scss" scoped>
.health-record {
  .page-card {
    background-color: #fff;
    border-radius: 8px;
    padding: 20px;
    margin-bottom: 20px;
    
    h3 {
      margin: 0 0 20px 0;
      font-size: 16px;
      color: #303133;
    }
  }
  
  .elderly-select {
    margin-bottom: 20px;
  }
  
  .record-form {
    max-width: 800px;
    
    .unit {
      margin-left: 10px;
      color: #909399;
    }
  }
  
  .danger {
    color: #f56c6c;
    font-weight: bold;
  }
  
  .warning {
    color: #e6a23c;
  }
}
</style>
