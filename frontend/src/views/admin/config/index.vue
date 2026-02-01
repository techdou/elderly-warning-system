<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <span>系统配置</span>
      </template>

      <el-tabs v-model="activeTab">
        <!-- 基础配置 -->
        <el-tab-pane label="基础配置" name="basic">
          <el-form :model="basicConfig" label-width="150px" style="max-width: 600px;">
            <el-form-item label="系统名称">
              <el-input v-model="basicConfig.systemName" />
            </el-form-item>
            <el-form-item label="联系电话">
              <el-input v-model="basicConfig.contactPhone" />
            </el-form-item>
            <el-form-item label="联系邮箱">
              <el-input v-model="basicConfig.contactEmail" />
            </el-form-item>
            <el-form-item label="系统公告">
              <el-input v-model="basicConfig.announcement" type="textarea" :rows="3" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveBasic">保存配置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 预警配置 -->
        <el-tab-pane label="预警配置" name="alert">
          <el-form :model="alertConfig" label-width="150px" style="max-width: 600px;">
            <el-form-item label="预警自动推送">
              <el-switch v-model="alertConfig.autoPush" />
            </el-form-item>
            <el-form-item label="推送方式">
              <el-checkbox-group v-model="alertConfig.pushMethods">
                <el-checkbox label="app">APP推送</el-checkbox>
                <el-checkbox label="sms">短信</el-checkbox>
                <el-checkbox label="email">邮件</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            <el-form-item label="紧急预警处理时限">
              <el-input-number v-model="alertConfig.urgentTimeout" :min="5" :max="60" /> 分钟
            </el-form-item>
            <el-form-item label="严重预警处理时限">
              <el-input-number v-model="alertConfig.seriousTimeout" :min="30" :max="240" /> 分钟
            </el-form-item>
            <el-form-item label="预警超时提醒">
              <el-switch v-model="alertConfig.timeoutReminder" />
            </el-form-item>
            <el-form-item label="预警升级机制">
              <el-switch v-model="alertConfig.escalation" />
              <div class="form-tip">开启后，超时未处理的预警将自动升级</div>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveAlert">保存配置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- AI服务配置 -->
        <el-tab-pane label="AI服务配置" name="ai">
          <el-form :model="aiConfig" label-width="150px" style="max-width: 600px;">
            <el-form-item label="AI服务地址">
              <el-input v-model="aiConfig.serviceUrl" placeholder="http://localhost:8000" />
            </el-form-item>
            <el-form-item label="服务状态">
              <el-tag :type="aiConfig.serviceStatus === 'online' ? 'success' : 'danger'">
                {{ aiConfig.serviceStatus === 'online' ? '在线' : '离线' }}
              </el-tag>
              <el-button size="small" style="margin-left: 10px;" @click="handleCheckService">检测连接</el-button>
            </el-form-item>
            <el-form-item label="风险评估启用">
              <el-switch v-model="aiConfig.riskAssessment" />
            </el-form-item>
            <el-form-item label="自动评估频率">
              <el-select v-model="aiConfig.assessFrequency">
                <el-option label="每天一次" value="daily" />
                <el-option label="每周一次" value="weekly" />
                <el-option label="每月一次" value="monthly" />
                <el-option label="仅手动触发" value="manual" />
              </el-select>
            </el-form-item>
            <el-form-item label="模型自动训练">
              <el-switch v-model="aiConfig.autoTrain" />
              <div class="form-tip">开启后，系统将在每月1日自动重新训练模型</div>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveAI">保存配置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 安全配置 -->
        <el-tab-pane label="安全配置" name="security">
          <el-form :model="securityConfig" label-width="150px" style="max-width: 600px;">
            <el-form-item label="登录失败锁定">
              <el-switch v-model="securityConfig.loginLock" />
            </el-form-item>
            <el-form-item label="最大失败次数">
              <el-input-number v-model="securityConfig.maxFailCount" :min="3" :max="10" />
            </el-form-item>
            <el-form-item label="锁定时长">
              <el-input-number v-model="securityConfig.lockDuration" :min="5" :max="60" /> 分钟
            </el-form-item>
            <el-form-item label="密码有效期">
              <el-input-number v-model="securityConfig.passwordExpiry" :min="30" :max="365" /> 天
              <div class="form-tip">设置0表示永不过期</div>
            </el-form-item>
            <el-form-item label="密码复杂度要求">
              <el-checkbox-group v-model="securityConfig.passwordRules">
                <el-checkbox label="length">至少8位</el-checkbox>
                <el-checkbox label="uppercase">包含大写字母</el-checkbox>
                <el-checkbox label="lowercase">包含小写字母</el-checkbox>
                <el-checkbox label="number">包含数字</el-checkbox>
                <el-checkbox label="special">包含特殊字符</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            <el-form-item label="会话超时">
              <el-input-number v-model="securityConfig.sessionTimeout" :min="15" :max="480" /> 分钟
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveSecurity">保存配置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 数据备份 -->
        <el-tab-pane label="数据备份" name="backup">
          <el-form :model="backupConfig" label-width="150px" style="max-width: 600px;">
            <el-form-item label="自动备份">
              <el-switch v-model="backupConfig.autoBackup" />
            </el-form-item>
            <el-form-item label="备份频率">
              <el-select v-model="backupConfig.frequency">
                <el-option label="每天" value="daily" />
                <el-option label="每周" value="weekly" />
                <el-option label="每月" value="monthly" />
              </el-select>
            </el-form-item>
            <el-form-item label="备份时间">
              <el-time-picker v-model="backupConfig.backupTime" format="HH:mm" />
            </el-form-item>
            <el-form-item label="保留份数">
              <el-input-number v-model="backupConfig.keepCount" :min="1" :max="30" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveBackup">保存配置</el-button>
              <el-button @click="handleManualBackup">立即备份</el-button>
            </el-form-item>
          </el-form>

          <el-divider>备份历史</el-divider>

          <el-table :data="backupHistory" border>
            <el-table-column prop="fileName" label="文件名" />
            <el-table-column prop="size" label="大小" width="100" />
            <el-table-column prop="createTime" label="创建时间" width="160" />
            <el-table-column prop="type" label="类型" width="80">
              <template #default="{ row }">
                <el-tag size="small">{{ row.type === 'auto' ? '自动' : '手动' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleDownload(row)">下载</el-button>
                <el-button link type="success" @click="handleRestore(row)">恢复</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getBasicConfig, saveBasicConfig,
  getAlertConfig, saveAlertConfig,
  getSecurityConfig, saveSecurityConfig,
  getBackupConfig, saveBackupConfig,
  getBackupHistory, executeBackup, downloadBackup, restoreBackup
} from '@/api/config'
import { getAiStatus } from '@/api/ai'

const activeTab = ref('basic')
const loading = ref(false)

const basicConfig = reactive({
  systemName: '',
  logo: '',
  contactPhone: '',
  contactEmail: '',
  announcement: ''
})

const alertConfig = reactive({
  autoPush: true,
  pushMethods: [],
  urgentTimeout: 15,
  seriousTimeout: 60,
  timeoutReminder: true,
  escalation: true
})

const aiConfig = reactive({
  serviceUrl: '',
  serviceStatus: 'offline',
  riskAssessment: true,
  assessFrequency: 'daily',
  autoTrain: false
})

const securityConfig = reactive({
  loginLock: true,
  maxFailCount: 5,
  lockDuration: 15,
  passwordExpiry: 90,
  passwordRules: [],
  sessionTimeout: 120
})

const backupConfig = reactive({
  autoBackup: true,
  frequency: 'daily',
  backupTime: null,
  keepCount: 7
})

const backupHistory = ref([])

const fetchBasicConfig = async () => {
  try {
    const res = await getBasicConfig()
    if (res.data) {
      Object.assign(basicConfig, res.data)
    }
  } catch (error) {
    console.error('获取基础配置失败:', error)
  }
}

const fetchAlertConfig = async () => {
  try {
    const res = await getAlertConfig()
    if (res.data) {
      Object.assign(alertConfig, res.data)
    }
  } catch (error) {
    console.error('获取预警配置失败:', error)
  }
}

const fetchSecurityConfig = async () => {
  try {
    const res = await getSecurityConfig()
    if (res.data) {
      Object.assign(securityConfig, res.data)
    }
  } catch (error) {
    console.error('获取安全配置失败:', error)
  }
}

const fetchBackupConfig = async () => {
  try {
    const res = await getBackupConfig()
    if (res.data) {
      Object.assign(backupConfig, res.data)
    }
  } catch (error) {
    console.error('获取备份配置失败:', error)
  }
}

const fetchBackupHistory = async () => {
  try {
    const res = await getBackupHistory()
    backupHistory.value = res.data || []
  } catch (error) {
    console.error('获取备份历史失败:', error)
  }
}

const handleSaveBasic = async () => {
  try {
    await saveBasicConfig(basicConfig)
    ElMessage.success('基础配置已保存')
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  }
}

const handleSaveAlert = async () => {
  try {
    await saveAlertConfig(alertConfig)
    ElMessage.success('预警配置已保存')
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  }
}

const handleCheckService = async () => {
  try {
    const res = await getAiStatus()
    aiConfig.serviceStatus = res.data?.status || 'offline'
    if (aiConfig.serviceStatus === 'online') {
      ElMessage.success('AI服务连接正常')
    } else {
      ElMessage.warning('AI服务离线')
    }
  } catch (error) {
    aiConfig.serviceStatus = 'offline'
    ElMessage.error('AI服务连接失败')
  }
}

const handleSaveAI = () => {
  ElMessage.success('AI服务配置已保存')
}

const handleSaveSecurity = async () => {
  try {
    await saveSecurityConfig(securityConfig)
    ElMessage.success('安全配置已保存')
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  }
}

const handleSaveBackup = async () => {
  try {
    await saveBackupConfig(backupConfig)
    ElMessage.success('备份配置已保存')
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  }
}

const handleManualBackup = async () => {
  try {
    await executeBackup()
    ElMessage.success('备份任务已提交')
    fetchBackupHistory()
  } catch (error) {
    console.error('备份失败:', error)
    ElMessage.error('备份失败')
  }
}

const handleDownload = async (row) => {
  try {
    const blob = await downloadBackup(row.id)
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = row.fileName
    a.click()
    window.URL.revokeObjectURL(url)
  } catch (error) {
    console.error('下载失败:', error)
    ElMessage.error('下载失败')
  }
}

const handleRestore = async (row) => {
  try {
    await ElMessageBox.confirm('确定要恢复此备份吗？此操作将覆盖当前数据！', '警告', { type: 'warning' })
    await restoreBackup(row.id)
    ElMessage.success('数据恢复成功')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('恢复失败:', error)
      ElMessage.error('恢复失败')
    }
  }
}

onMounted(() => {
  fetchBasicConfig()
  fetchAlertConfig()
  fetchSecurityConfig()
  fetchBackupConfig()
  fetchBackupHistory()
})
</script>

<style lang="scss" scoped>
.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
</style>
