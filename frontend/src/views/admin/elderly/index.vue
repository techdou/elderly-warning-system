<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>老年人档案管理</span>
        </div>
      </template>

      <!-- 搜索区域 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="姓名">
          <el-input v-model="queryParams.name" placeholder="请输入姓名" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="所属网格">
          <el-select
            v-model="queryParams.communityId"
            placeholder="全部网格"
            clearable
            style="width: 200px"
          >
            <el-option v-for="item in communityList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="社区归属">
          <el-select v-model="queryParams.hasCommunity" placeholder="全部" clearable style="width: 120px">
            <el-option label="已分配" value="1" />
            <el-option label="未分配" value="0" />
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

      <!-- 列表 -->
      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="60" align="center">
          <template #default="{ row }">{{ row.gender === 1 ? '男' : '女' }}</template>
        </el-table-column>
        <el-table-column prop="age" label="年龄" width="60" align="center">
          <template #default="{ row }">{{ calculateAge(row.birthDate) }}</template>
        </el-table-column>
        <el-table-column prop="idCard" label="身份证号" width="180" />
        <el-table-column prop="phone" label="联系电话" width="120" />
        <el-table-column prop="address" label="家庭住址" min-width="180" show-overflow-tooltip />
        <el-table-column prop="communityName" label="所属社区" width="160">
          <template #default="{ row }">
            <el-tag v-if="row.communityName" type="success">{{ row.communityName }}</el-tag>
            <el-tag v-else type="danger">未分配</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '在管' : '停管' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="warning" @click="handleAssignCommunity(row)">分配社区</el-button>
            <el-popconfirm title="确认删除该老人档案？" @confirm="handleDelete(row)">
              <template #reference>
                <el-button link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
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

    <!-- 分配社区弹窗 -->
    <el-dialog v-model="assignDialogVisible" title="分配所属社区" width="500px">
      <el-form label-width="100px">
        <el-form-item label="老人姓名">
          <el-input :value="currentElderly?.name" disabled />
        </el-form-item>
        <el-form-item label="当前社区">
          <el-input :value="currentElderly?.communityName || '未分配'" disabled />
        </el-form-item>
        <el-form-item label="选择网格" required>
          <el-select
            v-model="assignForm.communityId"
            placeholder="请选择网格"
            style="width: 100%"
          >
            <el-option v-for="item in communityList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitAssign">确定</el-button>
      </template>
    </el-dialog>

    <!-- 编辑老人弹窗 -->
    <el-dialog v-model="editDialogVisible" title="编辑老人信息" width="600px">
      <el-form ref="editFormRef" :model="editForm" :rules="editRules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="editForm.name" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="editForm.gender">
                <el-radio :value="1">男</el-radio>
                <el-radio :value="0">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="editForm.phone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出生日期">
              <el-date-picker v-model="editForm.birthDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="家庭住址">
          <el-input v-model="editForm.address" placeholder="请输入家庭住址" />
        </el-form-item>
        <el-form-item label="所属网格">
          <el-select
            v-model="editForm.communityId"
            placeholder="请选择网格"
            style="width: 100%"
          >
            <el-option v-for="item in communityList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="editForm.status">
            <el-radio :value="1">在管</el-radio>
            <el-radio :value="0">停管</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitEdit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getElderlyList, updateElderly, deleteElderly } from '@/api/elderly'
import { getCommunityTree } from '@/api/community'

const queryParams = reactive({
  current: 1,
  size: 10,
  name: '',
  communityId: null,
  hasCommunity: ''
})

const loading = ref(false)
const total = ref(0)
const tableData = ref([])
const communityList = ref([])

// 分配社区弹窗
const assignDialogVisible = ref(false)
const currentElderly = ref(null)
const assignForm = reactive({ communityId: null })

// 编辑弹窗
const editDialogVisible = ref(false)
const editFormRef = ref()
const editForm = reactive({
  id: null,
  name: '',
  gender: 1,
  phone: '',
  birthDate: '',
  address: '',
  communityId: null,
  status: 1
})

const editRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
}

const calculateAge = (birthDate) => {
  if (!birthDate) return '-'
  const birth = new Date(birthDate)
  const now = new Date()
  return now.getFullYear() - birth.getFullYear()
}

const loadCommunityList = async () => {
  try {
    const res = await getCommunityTree()
    communityList.value = res.data || []
  } catch (error) {
    console.error('获取网格列表失败:', error)
  }
}

const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    // 处理是否有社区的筛选
    if (params.hasCommunity === '1') {
      params.hasCommunity = true
    } else if (params.hasCommunity === '0') {
      params.hasCommunity = false
    } else {
      delete params.hasCommunity
    }
    const res = await getElderlyList(params)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取老人列表失败:', error)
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
  queryParams.communityId = null
  queryParams.hasCommunity = ''
  handleSearch()
}

const handleAssignCommunity = (row) => {
  currentElderly.value = row
  assignForm.communityId = row.communityId
  assignDialogVisible.value = true
}

const handleSubmitAssign = async () => {
  if (!assignForm.communityId) {
    ElMessage.warning('请选择社区')
    return
  }
  try {
    await updateElderly(currentElderly.value.id, { communityId: assignForm.communityId })
    ElMessage.success('分配成功')
    assignDialogVisible.value = false
    getList()
  } catch (error) {
    console.error('分配失败:', error)
  }
}

const handleEdit = (row) => {
  Object.assign(editForm, {
    id: row.id,
    name: row.name,
    gender: row.gender,
    phone: row.phone,
    birthDate: row.birthDate,
    address: row.address,
    communityId: row.communityId,
    status: row.status
  })
  editDialogVisible.value = true
}

const handleSubmitEdit = async () => {
  const valid = await editFormRef.value.validate().catch(() => false)
  if (!valid) return
  try {
    await updateElderly(editForm.id, editForm)
    ElMessage.success('修改成功')
    editDialogVisible.value = false
    getList()
  } catch (error) {
    console.error('修改失败:', error)
  }
}

const handleDelete = async (row) => {
  try {
    await deleteElderly(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    console.error('删除失败:', error)
  }
}

onMounted(() => {
  loadCommunityList()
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

.el-pagination {
  margin-top: 20px;
}
</style>
