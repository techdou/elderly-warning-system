<template>
  <div class="data-collect">
    <!-- 老年人信息 -->
    <div class="page-card">
      <div class="elderly-header">
        <el-avatar :size="60">{{ elderlyInfo.name?.charAt(0) }}</el-avatar>
        <div class="elderly-info">
          <h3>{{ elderlyInfo.name }}</h3>
          <p>{{ elderlyInfo.age }}岁 | {{ elderlyInfo.phone }} | {{ elderlyInfo.diseases }}</p>
        </div>
      </div>
    </div>
    
    <!-- 数据采集表单 -->
    <div class="page-card">
      <h3>健康数据采集</h3>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-divider content-position="left">生命体征</el-divider>
        
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="收缩压" prop="bloodPressureHigh">
              <el-input-number v-model="formData.bloodPressureHigh" :min="50" :max="250" style="width: 100%" />
              <span class="unit">mmHg</span>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="舒张压" prop="bloodPressureLow">
              <el-input-number v-model="formData.bloodPressureLow" :min="30" :max="150" style="width: 100%" />
              <span class="unit">mmHg</span>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="心率">
              <el-input-number v-model="formData.heartRate" :min="30" :max="200" style="width: 100%" />
              <span class="unit">次/分</span>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="血糖">
              <el-input-number v-model="formData.bloodSugar" :min="1" :max="35" :precision="1" style="width: 100%" />
              <span class="unit">mmol/L</span>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="血糖类型">
              <el-radio-group v-model="formData.bloodSugarType">
                <el-radio :value="1">空腹</el-radio>
                <el-radio :value="2">餐后</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="体温">
              <el-input-number v-model="formData.temperature" :min="35" :max="42" :precision="1" style="width: 100%" />
              <span class="unit">℃</span>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-divider content-position="left">随访评估</el-divider>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="随访方式" prop="followupMethod">
              <el-radio-group v-model="formData.followupMethod">
                <el-radio :value="1">电话</el-radio>
                <el-radio :value="2">上门</el-radio>
                <el-radio :value="3">视频</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="健康状况">
              <el-radio-group v-model="formData.healthStatus">
                <el-radio :value="1">良好</el-radio>
                <el-radio :value="2">一般</el-radio>
                <el-radio :value="3">较差</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="用药依从性">
              <el-radio-group v-model="formData.medicationCompliance">
                <el-radio :value="1">良好</el-radio>
                <el-radio :value="2">一般</el-radio>
                <el-radio :value="3">较差</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="生活方式">
              <el-radio-group v-model="formData.lifestyleStatus">
                <el-radio :value="1">良好</el-radio>
                <el-radio :value="2">一般</el-radio>
                <el-radio :value="3">较差</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="心理状态">
              <el-radio-group v-model="formData.mentalStatus">
                <el-radio :value="1">良好</el-radio>
                <el-radio :value="2">一般</el-radio>
                <el-radio :value="3">较差</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="随访内容" prop="content">
          <el-input v-model="formData.content" type="textarea" :rows="4" placeholder="请详细记录随访过程和老年人反馈" />
        </el-form-item>
        
        <el-form-item label="发现问题">
          <el-input v-model="formData.problems" type="textarea" :rows="2" placeholder="如有异常情况请说明" />
        </el-form-item>
        
        <el-form-item label="健康建议">
          <el-input v-model="formData.suggestion" type="textarea" :rows="2" placeholder="给老年人的健康指导建议" />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" size="large" @click="handleSubmit" :loading="loading">
            <el-icon><Check /></el-icon>
            提交并完成任务
          </el-button>
          <el-button size="large" @click="goBack">返回</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getFollowupTaskDetail, completeFollowupTask } from '@/api/followup'
import { addHealthRecord } from '@/api/health'
import { getElderlyDetail } from '@/api/elderly'

const router = useRouter()
const route = useRoute()
const formRef = ref()
const loading = ref(false)
const fetchLoading = ref(false)

// 路由参数可能是任务ID或老年人ID
const routeId = route.params.id
const taskId = ref(null)
const elderlyId = ref(null)

const elderlyInfo = reactive({
  name: '',
  age: 0,
  phone: '',
  diseases: ''
})

const formData = reactive({
  bloodPressureHigh: null,
  bloodPressureLow: null,
  heartRate: null,
  bloodSugar: null,
  bloodSugarType: 1,
  temperature: null,
  followupMethod: 2,
  healthStatus: 1,
  medicationCompliance: 1,
  lifestyleStatus: 1,
  mentalStatus: 1,
  content: '',
  problems: '',
  suggestion: ''
})

const formRules = {
  bloodPressureHigh: [{ required: true, message: '请输入收缩压', trigger: 'blur' }],
  bloodPressureLow: [{ required: true, message: '请输入舒张压', trigger: 'blur' }],
  content: [{ required: true, message: '请输入随访内容', trigger: 'blur' }]
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  if (!elderlyId.value) {
    ElMessage.error('未找到老年人信息，无法提交')
    return
  }
  
  loading.value = true
  try {
    // 1. 提交健康数据
    await addHealthRecord({
      elderlyId: elderlyId.value,
      bloodPressureHigh: formData.bloodPressureHigh,
      bloodPressureLow: formData.bloodPressureLow,
      heartRate: formData.heartRate,
      bloodSugar: formData.bloodSugar,
      bloodSugarType: formData.bloodSugarType,
      temperature: formData.temperature,
      dataSource: 2  // 随访人员采集
    })
    
    // 2. 如果有任务ID，完成随访任务
    if (taskId.value) {
      await completeFollowupTask(taskId.value, {
        followupMethod: formData.followupMethod,
        healthStatus: formData.healthStatus,
        medicationCompliance: formData.medicationCompliance,
        lifestyleStatus: formData.lifestyleStatus,
        mentalStatus: formData.mentalStatus,
        content: formData.content,
        problems: formData.problems,
        suggestion: formData.suggestion
      })
      ElMessage.success('数据采集完成，任务已结束')
    } else {
      // 没有任务ID，只是直接采集数据
      ElMessage.success('健康数据采集完成')
    }
    router.push('/followup/task')
  } catch (error) {
    console.error('提交数据失败:', error)
    ElMessage.error('提交失败，请重试')
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.push('/followup/task')
}

const fetchTaskDetail = async () => {
  fetchLoading.value = true
  try {
    // 先尝试作为任务ID获取任务详情
    const res = await getFollowupTaskDetail(routeId)
    if (res.data && res.data.elderlyId) {
      // 成功获取任务，从任务中提取老年人ID
      taskId.value = routeId
      elderlyId.value = res.data.elderlyId
    } else {
      // 任务详情为空或没有老年人ID，可能路由参数就是老年人ID
      elderlyId.value = parseInt(routeId)
    }
  } catch (error) {
    // 获取任务失败，假设路由参数是老年人ID
    console.log('未找到任务，尝试作为老年人ID处理')
    elderlyId.value = parseInt(routeId)
  }
  
  // 获取老人信息
  if (elderlyId.value) {
    try {
      const elderlyRes = await getElderlyDetail(elderlyId.value)
      if (elderlyRes.data) {
        elderlyInfo.name = elderlyRes.data.name
        elderlyInfo.age = elderlyRes.data.age || calculateAge(elderlyRes.data.birthDate)
        elderlyInfo.phone = elderlyRes.data.phone
        elderlyInfo.diseases = (elderlyRes.data.diseases || []).join('、')
      }
    } catch (e) {
      console.error('获取老人信息失败:', e)
    }
  }
  
  fetchLoading.value = false
}

const calculateAge = (birthDate) => {
  if (!birthDate) return 0
  const today = new Date()
  const birth = new Date(birthDate)
  let age = today.getFullYear() - birth.getFullYear()
  const m = today.getMonth() - birth.getMonth()
  if (m < 0 || (m === 0 && today.getDate() < birth.getDate())) {
    age--
  }
  return age
}

onMounted(() => {
  fetchTaskDetail()
})
</script>

<style lang="scss" scoped>
.data-collect {
  .page-card {
    background-color: #fff;
    border-radius: 8px;
    padding: 20px;
    margin-bottom: 20px;
    
    h3 { margin: 0 0 20px 0; font-size: 16px; }
  }
  
  .elderly-header {
    display: flex;
    align-items: center;
    gap: 15px;
    
    .elderly-info {
      h3 { margin: 0 0 5px 0; }
      p { margin: 0; color: #909399; font-size: 14px; }
    }
  }
  
  .unit {
    margin-left: 8px;
    color: #909399;
  }
}
</style>
