<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>社区医生配置</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>分配医生
          </el-button>
        </div>
      </template>

      <!-- 搜索区域 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="选择网格">
          <el-select
            v-model="queryParams.communityId"
            placeholder="全部网格"
            clearable
            style="width: 220px"
          >
            <el-option v-for="item in communityList" :key="item.id" :label="item.name" :value="item.id" />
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
        <el-table-column prop="communityName" label="所属社区" min-width="180" show-overflow-tooltip />
        <el-table-column prop="doctorName" label="医生姓名" width="120" />
        <el-table-column prop="doctorPhone" label="联系电话" width="130" />
        <el-table-column prop="specialty" label="擅长领域" width="150" />
        <el-table-column prop="isPrimary" label="主责医生" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isPrimary === 1 ? 'success' : 'info'" size="small">
              {{ row.isPrimary === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '服务中' : '已停止' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="serviceStartDate" label="服务开始日期" width="130" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleSetPrimary(row)" v-if="row.isPrimary !== 1">
              设为主责
            </el-button>
            <el-button link type="warning" @click="handleEdit(row)">编辑</el-button>
            <el-popconfirm title="确认移除该医生？" @confirm="handleDelete(row)">
              <template #reference>
                <el-button link type="danger">移除</el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="选择网格" prop="communityId">
          <el-select
            v-model="form.communityId"
            placeholder="请选择网格"
            style="width: 100%"
            :disabled="isEdit"
          >
            <el-option v-for="item in communityList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="选择医生" prop="doctorUserId">
          <el-select v-model="form.doctorUserId" placeholder="请选择医生" style="width: 100%" :disabled="isEdit">
            <el-option 
              v-for="doc in doctorList" 
              :key="doc.id" 
              :label="doc.realName" 
              :value="doc.id"
            >
              <span>{{ doc.realName }}</span>
              <span style="color: #909399; margin-left: 10px;">{{ doc.phone }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="擅长领域">
          <el-input v-model="form.specialty" placeholder="如：慢性病管理、老年病科" />
        </el-form-item>
        <el-form-item label="服务开始日期">
          <el-date-picker
            v-model="form.serviceStartDate"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="主责医生">
          <el-radio-group v-model="form.isPrimary">
            <el-radio :value="1">是</el-radio>
            <el-radio :value="0">否</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">服务中</el-radio>
            <el-radio :value="0">停止服务</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { getCommunityDoctorList, getAllDoctors, addCommunityDoctor, updateCommunityDoctor, setPrimaryDoctor, deleteCommunityDoctor } from '@/api/communityDoctor'
import { getCommunityTree } from '@/api/community'

const queryParams = reactive({
  current: 1,
  size: 10,
  communityId: null
})

const loading = ref(false)
const total = ref(0)
const tableData = ref([])
const communityList = ref([])
const doctorList = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('分配医生')
const isEdit = ref(false)
const formRef = ref()

const form = reactive({
  id: null,
  communityId: null,
  doctorUserId: null,
  specialty: '',
  serviceStartDate: '',
  isPrimary: 0,
  status: 1,
  remark: ''
})

const rules = {
  communityId: [{ required: true, message: '请选择社区', trigger: 'change' }],
  doctorUserId: [{ required: true, message: '请选择医生', trigger: 'change' }]
}

const resetForm = () => {
  Object.assign(form, {
    id: null,
    communityId: null,
    doctorUserId: null,
    specialty: '',
    serviceStartDate: '',
    isPrimary: 0,
    status: 1,
    remark: ''
  })
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getCommunityDoctorList(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取列表失败:', error)
  } finally {
    loading.value = false
  }
}

const loadCommunityList = async () => {
  try {
    const res = await getCommunityTree()
    communityList.value = res.data || []
  } catch (error) {
    console.error('获取网格列表失败:', error)
  }
}

const loadDoctors = async () => {
  try {
    const res = await getAllDoctors()
    doctorList.value = res.data || []
  } catch (error) {
    console.error('获取医生列表失败:', error)
  }
}

const handleSearch = () => {
  queryParams.current = 1
  getList()
}

const handleReset = () => {
  queryParams.communityId = null
  handleSearch()
}

const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogTitle.value = '分配医生'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  Object.assign(form, {
    id: row.id,
    communityId: row.communityId,
    doctorUserId: row.doctorUserId,
    specialty: row.specialty,
    serviceStartDate: row.serviceStartDate,
    isPrimary: row.isPrimary,
    status: row.status,
    remark: row.remark
  })
  isEdit.value = true
  dialogTitle.value = '编辑社区医生'
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    if (isEdit.value) {
      await updateCommunityDoctor(form.id, form)
      ElMessage.success('修改成功')
    } else {
      await addCommunityDoctor(form)
      ElMessage.success('分配成功')
    }
    dialogVisible.value = false
    getList()
  } catch (error) {
    console.error('操作失败:', error)
  }
}

const handleSetPrimary = async (row) => {
  try {
    await setPrimaryDoctor(row.id, true)
    ElMessage.success('已设为主责医生')
    getList()
  } catch (error) {
    console.error('设置失败:', error)
  }
}

const handleDelete = async (row) => {
  try {
    await deleteCommunityDoctor(row.id)
    ElMessage.success('移除成功')
    getList()
  } catch (error) {
    console.error('删除失败:', error)
  }
}

onMounted(() => {
  getList()
  loadCommunityList()
  loadDoctors()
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
