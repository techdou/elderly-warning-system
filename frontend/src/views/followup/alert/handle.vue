<template>
  <div class="alert-handle">
    <!-- 预警信息 -->
    <div class="page-card">
      <h3>预警信息</h3>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="老年人">{{ alertInfo.elderlyName }}</el-descriptions-item>
        <el-descriptions-item label="预警类型">{{ alertTypeMap[alertInfo.alertType] }}</el-descriptions-item>
        <el-descriptions-item label="风险等级">
          <el-tag :type="riskLevelType[alertInfo.riskLevel]">{{ riskLevelMap[alertInfo.riskLevel] }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="触发值">{{ alertInfo.triggerValue }}</el-descriptions-item>
        <el-descriptions-item label="阈值范围">{{ alertInfo.thresholdRange }}</el-descriptions-item>
        <el-descriptions-item label="预警时间">{{ alertInfo.alertTime }}</el-descriptions-item>
        <el-descriptions-item label="预警描述" :span="3">{{ alertInfo.description }}</el-descriptions-item>
      </el-descriptions>
    </div>
    
    <!-- AI评估结果 -->
    <div class="page-card" v-if="alertInfo.aiAssessment">
      <h3>
        <el-icon><Monitor /></el-icon>
        AI风险评估
      </h3>
      <el-alert type="warning" :closable="false">
        <template #title>
          <strong>风险等级：{{ alertInfo.riskLevel === 'high' ? '高风险' : '中风险' }}</strong>
        </template>
        <p>{{ alertInfo.aiAssessment }}</p>
        <p><strong>建议：</strong>{{ alertInfo.aiSuggestion }}</p>
      </el-alert>
    </div>
    
    <!-- 老年人健康档案 -->
    <div class="page-card">
      <h3>老年人健康档案</h3>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="姓名">{{ elderlyInfo.name }}</el-descriptions-item>
            <el-descriptions-item label="年龄">{{ elderlyInfo.age }}岁</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ elderlyInfo.phone }}</el-descriptions-item>
            <el-descriptions-item label="家属联系人">{{ elderlyInfo.familyContact }}</el-descriptions-item>
            <el-descriptions-item label="慢性病">{{ elderlyInfo.diseases }}</el-descriptions-item>
          </el-descriptions>
        </el-col>
        <el-col :span="12">
          <h4>最近健康数据</h4>
          <el-table :data="recentHealth" stripe size="small">
            <el-table-column prop="time" label="时间" width="100" />
            <el-table-column prop="bp" label="血压" width="100" />
            <el-table-column prop="bs" label="血糖" width="80" />
            <el-table-column prop="hr" label="心率" width="80" />
          </el-table>
        </el-col>
      </el-row>
    </div>
    
    <!-- 处置记录 -->
    <div class="page-card">
      <h3>处置记录</h3>
      <el-timeline v-if="handleRecords.length > 0">
        <el-timeline-item
          v-for="record in handleRecords"
          :key="record.id"
          :timestamp="record.handleTime"
          placement="top"
        >
          <el-card shadow="never">
            <p><strong>{{ record.handlerName }}</strong> - {{ record.handleType }}</p>
            <p>{{ record.handleContent }}</p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-else description="暂无处置记录" />
    </div>
    
    <!-- 处置操作 -->
    <div class="page-card" v-if="alertInfo.status < 2">
      <h3>处置操作</h3>
      <el-form ref="formRef" :model="handleForm" :rules="handleRules" label-width="100px">
        <el-form-item label="处置类型" prop="handleType">
          <el-radio-group v-model="handleForm.handleType">
            <el-radio value="contact">电话联系</el-radio>
            <el-radio value="visit">上门随访</el-radio>
            <el-radio value="refer">转诊医生</el-radio>
            <el-radio value="emergency">紧急处理</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处置内容" prop="handleContent">
          <el-input v-model="handleForm.handleContent" type="textarea" :rows="4" placeholder="请详细描述处置过程和结果" />
        </el-form-item>
        <el-form-item label="处置结果" prop="handleResult">
          <el-input v-model="handleForm.handleResult" placeholder="请输入处置结果" />
        </el-form-item>
        <el-form-item label="下一步行动">
          <el-input v-model="handleForm.nextAction" placeholder="如需后续跟进，请说明" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitHandle">提交处置</el-button>
          <el-button type="success" @click="closeAlert">关闭预警</el-button>
          <el-button @click="goBack">返回列表</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAlertDetail, handleAlert as handleAlertApi, closeAlert as closeAlertApi, getAlertHandleList } from '@/api/alert'

const router = useRouter()
const route = useRoute()
const formRef = ref()
const loading = ref(false)

const alertId = route.params.id

const alertTypeMap = {
  blood_pressure: '血压异常',
  blood_sugar: '血糖异常',
  heart_rate: '心率异常'
}
const riskLevelMap = { low: '低风险', medium: '中风险', high: '高风险' }
const riskLevelType = { low: 'success', medium: 'warning', high: 'danger' }

const alertInfo = reactive({
  id: null,
  elderlyName: '',
  alertType: '',
  riskLevel: '',
  title: '',
  triggerValue: '',
  thresholdRange: '',
  alertTime: '',
  description: '',
  status: 0,
  aiAssessment: '',
  aiSuggestion: ''
})

const elderlyInfo = reactive({
  name: '',
  age: 0,
  phone: '',
  familyContact: '',
  diseases: ''
})

const recentHealth = ref([])

const handleRecords = ref([])

const handleForm = reactive({
  handleType: 'contact',
  handleContent: '',
  handleResult: '',
  nextAction: ''
})

const handleRules = {
  handleType: [{ required: true, message: '请选择处置类型', trigger: 'change' }],
  handleContent: [{ required: true, message: '请输入处置内容', trigger: 'blur' }],
  handleResult: [{ required: true, message: '请输入处置结果', trigger: 'blur' }]
}

const submitHandle = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  try {
    await handleAlertApi(alertId, {
      handleType: handleForm.handleType,
      handleContent: handleForm.handleContent,
      handleResult: handleForm.handleResult,
      nextAction: handleForm.nextAction
    })
    ElMessage.success('处置记录已提交')
    // 重新加载处置记录
    fetchHandleRecords()
    // 清空表单
    handleForm.handleContent = ''
    handleForm.handleResult = ''
    handleForm.nextAction = ''
  } catch (error) {
    console.error('提交处置失败:', error)
    ElMessage.error('提交处置失败')
  }
}

const closeAlert = async () => {
  await ElMessageBox.confirm('确定要关闭该预警吗？', '提示', { type: 'warning' })
  try {
    await closeAlertApi(alertId, { reason: '预警已处理完成' })
    ElMessage.success('预警已关闭')
    router.push('/followup/alert')
  } catch (error) {
    console.error('关闭预警失败:', error)
    ElMessage.error('关闭预警失败')
  }
}

const goBack = () => {
  router.push('/followup/alert')
}

const fetchAlertDetail = async () => {
  loading.value = true
  try {
    const res = await getAlertDetail(alertId)
    if (res.data) {
      Object.assign(alertInfo, res.data)
      // 设置老年人信息
      if (res.data.elderly) {
        Object.assign(elderlyInfo, res.data.elderly)
      }
      // 设置最近健康数据
      if (res.data.recentHealthData) {
        recentHealth.value = res.data.recentHealthData
      }
    }
  } catch (error) {
    console.error('获取预警详情失败:', error)
    ElMessage.error('获取预警详情失败')
  } finally {
    loading.value = false
  }
}

const fetchHandleRecords = async () => {
  try {
    const res = await getAlertHandleList(alertId)
    handleRecords.value = res.data || []
  } catch (error) {
    console.error('获取处置记录失败:', error)
  }
}

onMounted(() => {
  fetchAlertDetail()
  fetchHandleRecords()
})
</script>

<style lang="scss" scoped>
.alert-handle {
  .page-card {
    background-color: #fff;
    border-radius: 8px;
    padding: 20px;
    margin-bottom: 20px;
    
    h3 {
      margin: 0 0 15px 0;
      font-size: 16px;
      display: flex;
      align-items: center;
      gap: 8px;
    }
    
    h4 {
      margin: 0 0 10px 0;
      font-size: 14px;
      color: #606266;
    }
  }
}
</style>
