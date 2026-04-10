<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>网格员管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增网格员
          </el-button>
        </div>
      </template>

      <!-- 搜索 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="姓名">
          <el-input v-model="queryParams.name" placeholder="请输入姓名" clearable />
        </el-form-item>
        <el-form-item label="网格员级别">
          <el-select v-model="queryParams.workerLevel" placeholder="全部" clearable style="width: 150px;">
            <el-option label="社区级管理员" :value="1" />
            <el-option label="小区级网格员" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属网格">
          <el-select v-model="queryParams.communityId" placeholder="请选择" clearable style="width: 200px;">
            <el-option v-for="item in communityList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 120px;">
            <el-option label="在职" :value="1" />
            <el-option label="离职" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 列表 -->
      <el-table :data="workerList" v-loading="loading" border>
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="workerLevel" label="网格员级别" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="row.workerLevel === 1 ? 'primary' : 'success'" size="small">
              {{ row.workerLevel === 1 ? '社区级管理员' : '小区级网格员' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" width="120" />
        <el-table-column prop="communityName" label="负责网格" min-width="150" />
        <el-table-column prop="elderlyCount" label="管辖老人数" width="100" />
        <el-table-column prop="entryDate" label="入职日期" width="110" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '在职' : '离职' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="primary" @click="handleViewElderly(row)">查看老人</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="getList"
        @current-change="getList"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="关联用户" prop="userId">
          <el-select v-model="form.userId" placeholder="请选择用户账号" filterable @change="handleUserChange">
            <el-option v-for="u in userList" :key="u.id" :label="`${u.username} - ${u.name}`" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.realName" disabled placeholder="选择用户后自动填充" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" disabled placeholder="选择用户后自动填充" />
        </el-form-item>
        <el-form-item label="网格员级别" prop="workerLevel">
          <el-select v-model="form.workerLevel" placeholder="请选择网格员级别" style="width: 100%;">
            <el-option label="社区级管理员" :value="1" />
            <el-option label="小区级网格员" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责网格" prop="communityId">
          <el-select v-model="form.communityId" placeholder="请选择网格" style="width: 100%;">
            <el-option v-for="item in communityList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="入职日期" prop="entryDate">
          <el-date-picker v-model="form.entryDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">在职</el-radio>
            <el-radio :value="0">离职</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看负责老人对话框 -->
    <el-dialog v-model="elderlyDialogVisible" :title="`${currentWorkerName}负责的老人`" width="700px">
      <el-table :data="elderlyList" v-loading="elderlyLoading" border max-height="400">
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="60">
          <template #default="{ row }">
            {{ row.gender === 1 ? '男' : '女' }}
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" width="120" />
        <el-table-column prop="address" label="住址" min-width="200" show-overflow-tooltip />
        <el-table-column prop="livingAlone" label="是否独居" width="80">
          <template #default="{ row }">
            <el-tag :type="row.livingAlone === 1 ? 'warning' : 'success'" size="small">
              {{ row.livingAlone === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="keyPerson" label="重点人群" width="80">
          <template #default="{ row }">
            <el-tag :type="row.keyPerson === 1 ? 'danger' : 'info'" size="small">
              {{ row.keyPerson === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="elderlyList.length === 0 && !elderlyLoading" style="text-align: center; padding: 20px; color: #909399;">
        暂无负责的老人
      </div>
      <template #footer>
        <el-button @click="elderlyDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getWorkerList, addWorker, updateWorker, deleteWorker, getWorkerElderly } from '@/api/worker'
import { getAllCommunities } from '@/api/community'
import { getUserList } from '@/api/user'

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  name: '',
  workerLevel: null,
  communityId: null,
  status: null
})

const loading = ref(false)
const total = ref(0)
const workerList = ref([])
const communityList = ref([])
const userList = ref([])

const dialogVisible = ref(false)
const dialogTitle = computed(() => form.id ? '编辑网格员' : '新增网格员')
const formRef = ref()
const form = reactive({
  id: null,
  userId: null,
  realName: '',
  phone: '',
  workerLevel: 2,
  communityId: null,
  entryDate: '',
  status: 1
})

const rules = {
  userId: [{ required: true, message: '请选择关联用户', trigger: 'change' }],
  workerLevel: [{ required: true, message: '请选择网格员级别', trigger: 'change' }],
  communityId: [{ required: true, message: '请选择负责网格', trigger: 'change' }],
  entryDate: [{ required: true, message: '请选择入职日期', trigger: 'change' }]
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getWorkerList(queryParams)
    workerList.value = res.data?.list || res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取网格员列表失败:', error)
    ElMessage.error('获取网格员列表失败')
  } finally {
    loading.value = false
  }
}

const fetchCommunityList = async () => {
  try {
    const res = await getAllCommunities()
    communityList.value = res.data || []
  } catch (error) {
    console.error('获取网格列表失败:', error)
  }
}

const fetchUserList = async () => {
  try {
    const res = await getUserList({ roleCode: 'followup', size: 100 })
    userList.value = (res.data?.records || []).map(u => ({
      id: u.id,
      username: u.username,
      name: u.realName || u.name,
      phone: u.phone
    }))
  } catch (error) {
    console.error('获取用户列表失败:', error)
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const handleReset = () => {
  queryParams.name = ''
  queryParams.workerLevel = null
  queryParams.communityId = null
  queryParams.status = null
  handleSearch()
}

const resetForm = () => {
  form.id = null
  form.userId = null
  form.realName = ''
  form.phone = ''
  form.workerLevel = 2
  form.communityId = null
  form.entryDate = ''
  form.status = 1
}

const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

const handleUserChange = (userId) => {
  const user = userList.value.find(u => u.id === userId)
  if (user) {
    form.realName = user.name
    form.phone = user.phone || ''
  }
}

const handleEdit = (row) => {
  resetForm()
  form.id = row.id
  form.userId = row.userId
  form.realName = row.realName
  form.phone = row.phone
  form.workerLevel = row.workerLevel || 2
  form.communityId = row.communityId
  form.entryDate = row.entryDate
  form.status = row.status
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    const submitData = {
      userId: form.userId,
      workerLevel: form.workerLevel,
      communityId: form.communityId,
      entryDate: form.entryDate,
      status: form.status
    }
    if (form.id) {
      await updateWorker(form.id, submitData)
    } else {
      await addWorker(submitData)
    }
    ElMessage.success(form.id ? '更新成功' : '添加成功')
    dialogVisible.value = false
    getList()
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  }
}

const elderlyDialogVisible = ref(false)
const elderlyList = ref([])
const currentWorkerName = ref('')
const elderlyLoading = ref(false)

const handleViewElderly = async (row) => {
  currentWorkerName.value = row.name || row.realName || '该网格员'
  elderlyLoading.value = true
  elderlyDialogVisible.value = true
  try {
    const res = await getWorkerElderly(row.id)
    elderlyList.value = res.data || []
  } catch (error) {
    console.error('获取负责老人列表失败:', error)
    ElMessage.error('获取失败')
    elderlyList.value = []
  } finally {
    elderlyLoading.value = false
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该网格员吗？', '提示', { type: 'warning' })
    await deleteWorker(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  getList()
  fetchCommunityList()
  fetchUserList()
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
  margin-top: 16px;
}
</style>
