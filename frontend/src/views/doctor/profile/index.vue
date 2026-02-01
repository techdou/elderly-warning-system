<template>
  <div class="page-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card>
          <div class="profile-header">
            <div class="name">{{ userInfo.name }}</div>
            <div class="title">{{ userInfo.title }}</div>
            <div class="department">{{ userInfo.department }}</div>
          </div>
          
          <el-descriptions :column="1" border>
            <el-descriptions-item label="用户名">{{ userInfo.username }}</el-descriptions-item>
            <el-descriptions-item label="工号">{{ userInfo.employeeId }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ userInfo.phone }}</el-descriptions-item>
            <el-descriptions-item label="执业证号">{{ userInfo.licenseNo }}</el-descriptions-item>
            <el-descriptions-item label="入职时间">{{ userInfo.joinDate }}</el-descriptions-item>
          </el-descriptions>
          
          <div class="profile-actions">
            <el-button type="primary" @click="handleEditProfile">编辑资料</el-button>
          </div>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>工作统计（本月）</template>
          <div class="stat-list">
            <div class="stat-item">
              <div class="label">接诊患者</div>
              <div class="value">{{ stats.patients }}</div>
            </div>
            <div class="stat-item">
              <div class="label">在线问诊</div>
              <div class="value">{{ stats.consultations }}</div>
            </div>
            <div class="stat-item">
              <div class="label">处理预警</div>
              <div class="value">{{ stats.alerts }}</div>
            </div>
            <div class="stat-item">
              <div class="label">开具医嘱</div>
              <div class="value">{{ stats.orders }}</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card>
          <template #header>修改密码</template>
          <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px" style="max-width: 400px;">
            <el-form-item label="当前密码" prop="oldPassword">
              <el-input v-model="passwordForm.oldPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="passwordForm.newPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleChangePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>消息通知设置</template>
          <el-form label-width="140px">
            <el-form-item label="预警消息推送">
              <el-switch v-model="notifySettings.alertPush" />
            </el-form-item>
            <el-form-item label="问诊消息通知">
              <el-switch v-model="notifySettings.consultationNotify" />
            </el-form-item>
            <el-form-item label="患者数据更新">
              <el-switch v-model="notifySettings.patientUpdate" />
            </el-form-item>
            <el-form-item label="系统公告">
              <el-switch v-model="notifySettings.systemNotice" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveNotify">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>最近活动</template>
          <el-timeline>
            <el-timeline-item v-for="log in activityLogs" :key="log.id" :timestamp="log.time" placement="top">
              {{ log.content }}
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserInfo, changePassword } from '@/api/auth'
import { getDoctorDashboardStats } from '@/api/statistics'

const loading = ref(false)

const userInfo = reactive({
  username: '',
  name: '',
  title: '',
  department: '',
  employeeId: '',
  phone: '',
  licenseNo: '',
  joinDate: ''
})

const stats = reactive({
  patients: 0,
  consultations: 0,
  alerts: 0,
  orders: 0
})

const passwordFormRef = ref()
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirm = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

const notifySettings = reactive({
  alertPush: true,
  consultationNotify: true,
  patientUpdate: false,
  systemNotice: true
})

const activityLogs = ref([
  { id: 1, time: '2026-01-24 10:30', content: '回复患者问诊 - 王小明' },
  { id: 2, time: '2026-01-24 09:45', content: '处理预警事件 - 王大爷血压异常' },
  { id: 3, time: '2026-01-24 09:00', content: '开具医嘱 - 王大爷' },
  { id: 4, time: '2026-01-23 16:00', content: '完成诊疗记录 - 李奶奶' },
  { id: 5, time: '2026-01-23 14:30', content: '处理预警事件 - 张爷爷心率异常' }
])

const handleEditProfile = () => {
  ElMessage.info('编辑资料功能开发中')
}

const handleChangePassword = async () => {
  await passwordFormRef.value.validate()
  try {
    await changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (error) {
    console.error('修改密码失败:', error)
    ElMessage.error('修改密码失败')
  }
}

const handleSaveNotify = () => {
  ElMessage.success('通知设置已保存')
}

const fetchUserInfo = async () => {
  loading.value = true
  try {
    const res = await getUserInfo()
    if (res.data) {
      Object.assign(userInfo, res.data)
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchStats = async () => {
  try {
    const res = await getDoctorDashboardStats({ period: 'month' })
    if (res.data) {
      stats.patients = res.data.patientCount || 0
      stats.consultations = res.data.consultCount || 0
      stats.alerts = res.data.alertCount || 0
      stats.orders = res.data.orderCount || 0
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

onMounted(() => {
  fetchUserInfo()
  fetchStats()
})
</script>

<style lang="scss" scoped>
.profile-header {
  text-align: center;
  padding: 20px 0;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 20px;
  
  .name {
    font-size: 20px;
    font-weight: bold;
  }
  
  .title {
    color: #409eff;
    margin-top: 4px;
  }
  
  .department {
    color: #909399;
    font-size: 13px;
    margin-top: 4px;
  }
}

.profile-actions {
  text-align: center;
  margin-top: 20px;
}

.stat-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  
  .stat-item {
    text-align: center;
    padding: 16px;
    background: #f5f7fa;
    border-radius: 8px;
    
    .label {
      font-size: 13px;
      color: #909399;
      margin-bottom: 8px;
    }
    
    .value {
      font-size: 24px;
      font-weight: bold;
      color: #409eff;
    }
  }
}
</style>
