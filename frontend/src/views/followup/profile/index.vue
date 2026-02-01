<template>
  <div class="page-container">
    <el-row :gutter="20">
      <!-- 左侧：基本信息 -->
      <el-col :span="8">
        <el-card>
          <div class="profile-header">
            <div class="name">{{ userInfo.name }}</div>
            <div class="role">随访人员</div>
          </div>
          
          <el-descriptions :column="1" border>
            <el-descriptions-item label="用户名">{{ userInfo.username }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ userInfo.phone }}</el-descriptions-item>
            <el-descriptions-item label="负责网格">{{ userInfo.gridName }}</el-descriptions-item>
            <el-descriptions-item label="管辖老人">{{ userInfo.elderlyCount }}人</el-descriptions-item>
            <el-descriptions-item label="入职时间">{{ userInfo.joinDate }}</el-descriptions-item>
          </el-descriptions>
          
          <div class="profile-actions">
            <el-button type="primary" @click="handleEditProfile">编辑资料</el-button>
            <el-button type="danger" @click="handleLogout">退出登录</el-button>
          </div>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>工作统计</template>
          <div class="stat-list">
            <div class="stat-item">
              <div class="label">本月随访</div>
              <div class="value">{{ stats.monthFollowup }}</div>
            </div>
            <div class="stat-item">
              <div class="label">处理预警</div>
              <div class="value">{{ stats.monthAlert }}</div>
            </div>
            <div class="stat-item">
              <div class="label">上门服务</div>
              <div class="value">{{ stats.monthService }}</div>
            </div>
            <div class="stat-item">
              <div class="label">累计随访</div>
              <div class="value">{{ stats.totalFollowup }}</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：设置 -->
      <el-col :span="16">
        <el-card>
          <template #header>账号安全</template>
          
          <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px">
            <el-form-item label="当前密码" prop="oldPassword">
              <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入当前密码" style="width: 300px;" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" style="width: 300px;" />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请确认新密码" style="width: 300px;" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleChangePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>消息通知</template>
          
          <el-form label-width="140px">
            <el-form-item label="预警消息推送">
              <el-switch v-model="notifySettings.alertPush" />
            </el-form-item>
            <el-form-item label="随访任务提醒">
              <el-switch v-model="notifySettings.taskReminder" />
            </el-form-item>
            <el-form-item label="家属消息通知">
              <el-switch v-model="notifySettings.familyMessage" />
            </el-form-item>
            <el-form-item label="系统公告通知">
              <el-switch v-model="notifySettings.systemNotice" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveNotify">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>操作记录</template>
          
          <el-timeline>
            <el-timeline-item
              v-for="log in operationLogs"
              :key="log.id"
              :timestamp="log.time"
              placement="top"
            >
              {{ log.content }}
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>

    <!-- 编辑资料对话框 -->
    <el-dialog v-model="editDialogVisible" title="编辑资料" width="500px">
      <el-form :model="editForm" :rules="editRules" ref="editFormRef" label-width="80px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="editForm.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="editForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveProfile">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserInfo, updateUserProfile, changePassword } from '@/api/auth'
import { getWorkStatistics } from '@/api/followup'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const loading = ref(false)

const userInfo = reactive({
  username: '',
  name: '',
  phone: '',
  gridName: '',
  elderlyCount: 0,
  joinDate: ''
})

const stats = reactive({
  monthFollowup: 0,
  monthAlert: 0,
  monthService: 0,
  totalFollowup: 0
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
  taskReminder: true,
  familyMessage: true,
  systemNotice: false
})

const operationLogs = ref([
  { id: 1, time: '2026-01-24 10:30', content: '完成随访任务 - 王大爷' },
  { id: 2, time: '2026-01-24 09:15', content: '处理预警事件 - 李奶奶血糖异常' },
  { id: 3, time: '2026-01-23 16:00', content: '上门服务 - 张爷爷健康检查' },
  { id: 4, time: '2026-01-23 14:30', content: '修改个人信息' },
  { id: 5, time: '2026-01-22 11:00', content: '完成随访任务 - 刘奶奶' }
])

const editDialogVisible = ref(false)
const editFormRef = ref()
const editForm = reactive({
  name: '',
  phone: ''
})

const editRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

const handleEditProfile = () => {
  editForm.name = userInfo.name
  editForm.phone = userInfo.phone
  editDialogVisible.value = true
}

const handleSaveProfile = async () => {
  await editFormRef.value.validate()
  try {
    await updateUserProfile({ name: editForm.name, phone: editForm.phone })
    userInfo.name = editForm.name
    userInfo.phone = editForm.phone
    ElMessage.success('资料已更新')
    editDialogVisible.value = false
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  }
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

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
    await userStore.logoutAction()
  } catch {
    // 用户取消
  }
}

const fetchUserInfo = async () => {
  loading.value = true
  try {
    const res = await getUserInfo()
    if (res.data && res.data.userInfo) {
      const info = res.data.userInfo
      userInfo.username = info.username || ''
      userInfo.name = info.realName || info.name || ''
      userInfo.phone = info.phone || ''
      userInfo.gridName = info.gridName || ''
      userInfo.elderlyCount = info.elderlyCount || 0
      userInfo.joinDate = info.joinDate || ''
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchStats = async () => {
  try {
    const res = await getWorkStatistics()
    if (res.data) {
      stats.monthFollowup = res.data.monthFollowup || 0
      stats.monthAlert = res.data.monthAlert || 0
      stats.monthService = res.data.monthService || 0
      stats.totalFollowup = res.data.totalFollowup || 0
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
  
  .role {
    color: #909399;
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
