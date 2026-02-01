<template>
  <div class="profile-page">
    <el-row :gutter="20">
      <!-- 用户信息卡片 -->
      <el-col :span="8">
        <div class="page-card user-card">
          <div class="user-info">
            <h3>{{ userInfo.realName }}</h3>
            <p>@{{ userInfo.username }}</p>
            <el-tag>{{ roleMap[userInfo.role] }}</el-tag>
          </div>
          <el-divider />
          <div class="user-stats">
            <div class="stat-item">
              <div class="stat-value">{{ userStats.elderlyCount }}</div>
              <div class="stat-label">绑定老年人</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ userStats.recordCount }}</div>
              <div class="stat-label">健康记录</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ userStats.alertCount }}</div>
              <div class="stat-label">预警消息</div>
            </div>
          </div>
        </div>
      </el-col>
      
      <!-- 信息编辑 -->
      <el-col :span="16">
        <div class="page-card">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="基本信息" name="info">
              <el-form :model="infoForm" label-width="100px" class="info-form">
                <el-form-item label="用户名">
                  <el-input v-model="infoForm.username" disabled />
                </el-form-item>
                <el-form-item label="真实姓名">
                  <el-input v-model="infoForm.realName" />
                </el-form-item>
                <el-form-item label="手机号">
                  <el-input v-model="infoForm.phone" />
                </el-form-item>
                <el-form-item label="邮箱">
                  <el-input v-model="infoForm.email" />
                </el-form-item>
                <el-form-item label="性别">
                  <el-radio-group v-model="infoForm.gender">
                    <el-radio :value="1">男</el-radio>
                    <el-radio :value="2">女</el-radio>
                  </el-radio-group>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="saveInfo">保存修改</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
            
            <el-tab-pane label="修改密码" name="password">
              <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px" class="info-form">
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
            </el-tab-pane>
            
            <el-tab-pane label="消息通知" name="notification">
              <div class="notification-settings">
                <div class="setting-item">
                  <span class="setting-label">预警消息推送</span>
                  <el-switch v-model="notificationSettings.alertPush" />
                </div>
                <div class="setting-item">
                  <span class="setting-label">随访提醒</span>
                  <el-switch v-model="notificationSettings.followupRemind" />
                </div>
                <div class="setting-item">
                  <span class="setting-label">健康知识推送</span>
                  <el-switch v-model="notificationSettings.knowledgePush" />
                </div>
                <div class="setting-item">
                  <span class="setting-label">系统通知</span>
                  <el-switch v-model="notificationSettings.systemNotify" />
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'
import { getUserInfo, updateUserProfile, changePassword } from '@/api/auth'
import { getFamilyDashboardStats } from '@/api/statistics'

const userStore = useUserStore()
const activeTab = ref('info')
const passwordFormRef = ref()
const loading = ref(false)

const roleMap = {
  family: '家属',
  followup: '随访人员',
  doctor: '医生',
  admin: '管理员'
}

const userInfo = reactive({
  username: '',
  realName: '',
  role: 'family',
  avatar: ''
})

const userStats = reactive({
  elderlyCount: 0,
  recordCount: 0,
  alertCount: 0
})

const infoForm = reactive({
  username: '',
  realName: '',
  phone: '',
  email: '',
  gender: 1
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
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
    { min: 6, max: 20, message: '密码长度在6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const notificationSettings = reactive({
  alertPush: true,
  followupRemind: true,
  knowledgePush: false,
  systemNotify: true
})

const saveInfo = async () => {
  try {
    await updateUserProfile(infoForm)
    ElMessage.success('信息保存成功')
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  }
}

const handleChangePassword = async () => {
  const valid = await passwordFormRef.value.validate().catch(() => false)
  if (!valid) return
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

const fetchUserInfo = async () => {
  loading.value = true
  try {
    const res = await getUserInfo()
    if (res.data) {
      Object.assign(userInfo, res.data)
      Object.assign(infoForm, res.data)
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchUserStats = async () => {
  try {
    const res = await getFamilyDashboardStats()
    if (res.data) {
      userStats.elderlyCount = res.data.elderlyCount || 0
      userStats.recordCount = res.data.recordCount || 0
      userStats.alertCount = res.data.alertCount || 0
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

onMounted(() => {
  fetchUserInfo()
  fetchUserStats()
})
</script>

<style lang="scss" scoped>
.profile-page {
  .page-card {
    background-color: #fff;
    border-radius: 8px;
    padding: 20px;
  }
  
  .user-card {
    text-align: center;
    
    .user-info {
      h3 { margin: 0 0 5px 0; }
      p { margin: 0 0 10px 0; color: #909399; }
    }
    
    .user-stats {
      display: flex;
      justify-content: space-around;
      
      .stat-item {
        text-align: center;
        
        .stat-value {
          font-size: 24px;
          font-weight: bold;
          color: #409EFF;
        }
        
        .stat-label {
          font-size: 12px;
          color: #909399;
          margin-top: 5px;
        }
      }
    }
  }
  
  .info-form {
    max-width: 500px;
    padding: 20px 0;
  }
  
  .notification-settings {
    padding: 20px 0;
    
    .setting-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 15px 0;
      border-bottom: 1px solid #ebeef5;
      
      .setting-label {
        font-size: 14px;
        color: #303133;
      }
    }
  }
}
</style>
