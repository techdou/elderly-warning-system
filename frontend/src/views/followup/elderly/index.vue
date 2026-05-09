<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>网格老年人</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增老年人
          </el-button>
        </div>
      </template>

      <!-- 搜索区域 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="姓名">
          <el-input v-model="queryParams.name" placeholder="请输入姓名" clearable />
        </el-form-item>
        <el-form-item label="风险等级">
          <el-select v-model="queryParams.riskLevel" placeholder="全部" clearable style="width: 140px">
            <el-option label="低风险" value="low" />
            <el-option label="中风险" value="medium" />
            <el-option label="高风险" value="high" />
          </el-select>
        </el-form-item>
        <el-form-item label="慢性病">
          <el-select v-model="queryParams.diseaseType" placeholder="全部" clearable style="width: 140px">
            <el-option label="高血压" value="hypertension" />
            <el-option label="糖尿病" value="diabetes" />
            <el-option label="冠心病" value="coronary" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 统计卡片 -->
      <el-row :gutter="16" class="stat-row">
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-value">{{ stats.total }}</div>
            <div class="stat-label">管辖老人总数</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card high">
            <div class="stat-value">{{ stats.highRisk }}</div>
            <div class="stat-label">高风险</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card medium">
            <div class="stat-value">{{ stats.mediumRisk }}</div>
            <div class="stat-label">中风险</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card low">
            <div class="stat-value">{{ stats.lowRisk }}</div>
            <div class="stat-label">低风险</div>
          </div>
        </el-col>
      </el-row>

      <!-- 列表 -->
      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="60">
          <template #default="{ row }">
            {{ row.gender === 1 ? '男' : (row.gender === 2 ? '女' : '未知') }}
          </template>
        </el-table-column>
        <el-table-column prop="age" label="年龄" width="60" />
        <el-table-column prop="phone" label="联系电话" width="120" />
        <el-table-column prop="address" label="家庭住址" min-width="180" show-overflow-tooltip />
        <el-table-column prop="diseases" label="慢性病" width="150">
          <template #default="{ row }">
            <el-tag v-for="d in row.diseases" :key="d" size="small" class="disease-tag">{{ d }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="riskLevel" label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag :type="getRiskType(row.riskLevel)">{{ getRiskLabel(row.riskLevel) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastFollowup" label="最近随访" width="110" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button link type="success" @click="handleFollowup(row)">随访</el-button>
            <el-button link type="warning" @click="handleRiskAssess(row)">评估</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.current"
        v-model:page-size="queryParams.size"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="getList"
        @current-change="getList"
      />
    </el-card>

    <!-- 新增/编辑老年人弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="人像照片">
          <el-upload
            class="avatar-uploader"
            action="#"
            :auto-upload="true"
            :show-file-list="false"
            :http-request="handleAvatarUpload"
            :before-upload="handleAvatarBeforeUpload"
            accept="image/jpeg,image/png,image/gif,image/webp"
          >
            <img v-if="formData.avatar" :src="formData.avatar" class="avatar-preview" />
            <div v-else class="avatar-placeholder">
              <el-icon :size="28"><Plus /></el-icon>
              <span>上传照片</span>
            </div>
          </el-upload>
          <el-button
            v-if="formData.avatar"
            link
            type="danger"
            style="margin-left: 12px"
            @click="handleAvatarRemove"
          >移除照片</el-button>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="formData.name" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="formData.gender">
                <el-radio :value="1">男</el-radio>
                <el-radio :value="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="身份证号" prop="idCard">
              <el-input v-model="formData.idCard" placeholder="请输入身份证号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出生日期" prop="birthDate">
              <el-date-picker
                v-model="formData.birthDate"
                type="date"
                placeholder="选择出生日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="formData.phone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="紧急联系人">
              <el-input v-model="formData.emergencyContact" placeholder="请输入紧急联系人" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="紧急联系电话">
              <el-input v-model="formData.emergencyPhone" placeholder="请输入紧急联系电话" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否独居">
              <el-radio-group v-model="formData.livingAlone">
                <el-radio :value="1">是</el-radio>
                <el-radio :value="0">否</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="家庭住址" prop="address">
          <el-input v-model="formData.address" placeholder="请输入家庭住址" />
        </el-form-item>
        <el-form-item label="慢性病类型" prop="diseaseTypes">
          <el-checkbox-group v-model="formData.diseaseTypes">
            <el-checkbox label="hypertension">高血压</el-checkbox>
            <el-checkbox label="diabetes">糖尿病</el-checkbox>
            <el-checkbox label="coronary">冠心病</el-checkbox>
            <el-checkbox label="stroke">脑卒中</el-checkbox>
            <el-checkbox label="copd">慢阻肺</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { getGridElderlyList, addElderly, updateElderly, uploadFile } from '@/api/elderly'
import { ElMessage } from 'element-plus'

const router = useRouter()

const queryParams = reactive({
  current: 1,
  size: 10,
  name: '',
  riskLevel: '',
  diseaseType: ''
})

const loading = ref(false)
const total = ref(0)
const tableData = ref([])
const stats = reactive({
  total: 0,
  highRisk: 0,
  mediumRisk: 0,
  lowRisk: 0
})

// 弹窗相关
const dialogVisible = ref(false)
const dialogTitle = ref('新增老年人')
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref()
const avatarUploading = ref(false)

const handleAvatarBeforeUpload = (file) => {
  const isImage = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'].includes(file.type)
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB！')
    return false
  }
  return true
}

const handleAvatarUpload = async (options) => {
  avatarUploading.value = true
  try {
    const res = await uploadFile(options.file)
    formData.avatar = res.data
    ElMessage.success('照片上传成功')
  } catch (error) {
    console.error('上传失败:', error)
    ElMessage.error('照片上传失败')
  } finally {
    avatarUploading.value = false
  }
}

const handleAvatarRemove = () => {
  formData.avatar = ''
}

const formData = reactive({
  id: undefined,
  name: '',
  gender: 1,
  idCard: '',
  birthDate: '',
  phone: '',
  emergencyContact: '',
  emergencyPhone: '',
  livingAlone: 0,
  address: '',
  diseaseTypes: [],
  remark: '',
  avatar: ''
})

const formRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  idCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { min: 6, max: 18, message: '身份证号长度为6-18位', trigger: 'blur' }
  ],
  birthDate: [{ required: true, message: '请选择出生日期', trigger: 'change' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }],
  address: [{ required: true, message: '请输入家庭住址', trigger: 'blur' }]
}

const resetForm = () => {
  Object.assign(formData, {
    id: undefined,
    name: '',
    gender: 1,
    idCard: '',
    birthDate: '',
    phone: '',
    emergencyContact: '',
    emergencyPhone: '',
    livingAlone: 0,
    address: '',
    diseaseTypes: [],
    remark: '',
    avatar: ''
  })
  avatarUploading.value = false
}

const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogTitle.value = '新增老年人'
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateElderly(formData.id, formData)
      ElMessage.success('修改成功')
    } else {
      await addElderly(formData)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    getList()
  } catch (error) {
    console.error('操作失败:', error)
  } finally {
    submitLoading.value = false
  }
}

const getRiskType = (level) => {
  const map = { high: 'danger', medium: 'warning', low: 'success' }
  return map[level] || 'info'
}

const getRiskLabel = (level) => {
  const map = { high: '高风险', medium: '中风险', low: '低风险' }
  return map[level] || '未评估'
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getGridElderlyList(queryParams)
    // 后端返回的是 records，不是 list
    let rawData = res.data?.records || res.data?.list || []
    
    // 处理数据:计算年龄、格式化数据等
    tableData.value = rawData.map(item => {
      // 计算年龄
      if (item.birthDate) {
        const birthDate = new Date(item.birthDate)
        const today = new Date()
        let age = today.getFullYear() - birthDate.getFullYear()
        const monthDiff = today.getMonth() - birthDate.getMonth()
        if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birthDate.getDate())) {
          age--
        }
        item.age = age
      }
      
      // 如果没有diseases字段,设置为空数组
      if (!item.diseases) {
        item.diseases = []
      }
      
      // 如果没有riskLevel,默认设置为low
      if (!item.riskLevel) {
        item.riskLevel = 'low'
      }
      
      // 格式化lastFollowup字段
      if (item.lastFollowup) {
        item.lastFollowup = item.lastFollowup.split(' ')[0] // 只保留日期部分
      }
      
      return item
    })
    
    total.value = res.data?.total || 0
    
    // 统计各风险等级数量
    if (res.data?.stats) {
      stats.total = res.data.stats.total || total.value
      stats.highRisk = res.data.stats.highRisk || 0
      stats.mediumRisk = res.data.stats.mediumRisk || 0
      stats.lowRisk = res.data.stats.lowRisk || 0
    } else {
      // 如果后端没有返回统计数据，从列表计算
      stats.total = total.value
      stats.highRisk = tableData.value.filter(item => item.riskLevel === 'high').length
      stats.mediumRisk = tableData.value.filter(item => item.riskLevel === 'medium').length
      stats.lowRisk = tableData.value.filter(item => item.riskLevel === 'low').length
    }
  } catch (error) {
    console.error('获取网格老人列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.current = 1
  getList()
}

const handleReset = () => {
  queryParams.name = ''
  queryParams.riskLevel = ''
  queryParams.diseaseType = ''
  handleSearch()
}

const handleView = (row) => {
  router.push(`/followup/elderly/${row.id}`)
}

const handleFollowup = (row) => {
  router.push(`/followup/task/collect/${row.id}`)
}

const handleRiskAssess = (row) => {
  router.push(`/followup/risk?elderlyId=${row.id}`)
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 16px;
}

.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  background: #f0f7ff;
  border: 1px solid #d9ecff;
  color: #303133;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
  
  &.high {
    background: #fef0f0;
    border-color: #fde2e2;
    .stat-value { color: #f56c6c; }
  }
  
  &.medium {
    background: #fdf6ec;
    border-color: #faecd8;
    .stat-value { color: #e6a23c; }
  }
  
  &.low {
    background: #f0f9eb;
    border-color: #e1f3d8;
    .stat-value { color: #67c23a; }
  }
  
  .stat-value {
    font-size: 32px;
    font-weight: bold;
    margin-bottom: 8px;
    color: #409eff;
  }
  
  .stat-label {
    font-size: 14px;
    color: #606266;
  }
}

.disease-tag {
  margin-right: 4px;
  margin-bottom: 4px;
}

.el-pagination {
  margin-top: 20px;
}

.avatar-uploader {
  :deep(.el-upload) {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: border-color 0.3s;

    &:hover {
      border-color: #409eff;
    }
  }
}

.avatar-preview {
  width: 100px;
  height: 100px;
  object-fit: cover;
  display: block;
}

.avatar-placeholder {
  width: 100px;
  height: 100px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #8c939d;
  font-size: 12px;

  span {
    margin-top: 4px;
  }
}
</style>
