<template>
  <div class="community-manage">
    <el-row :gutter="20">
      <!-- 左侧树形结构 -->
      <el-col :span="8">
        <div class="page-card tree-card">
          <div class="card-header">
            <h3>社区网格</h3>
            <el-button type="primary" size="small" @click="handleAddRoot">
              <el-icon><Plus /></el-icon>
              新增
            </el-button>
          </div>
          <el-input
            v-model="filterText"
            placeholder="输入关键字过滤"
            clearable
            class="filter-input"
          />
          <el-tree
            ref="treeRef"
            :data="treeData"
            :props="{ label: 'name', children: 'children' }"
            :filter-node-method="filterNode"
            node-key="id"
            highlight-current
            :expand-on-click-node="false"
            @node-click="handleNodeClick"
          >
            <template #default="{ node, data }">
              <div class="tree-node">
                <span class="node-label">
                  <el-icon v-if="data.level === 1"><Location /></el-icon>
                  <el-icon v-else-if="data.level <= 3"><OfficeBuilding /></el-icon>
                  <el-icon v-else><Grid /></el-icon>
                  {{ node.label }}
                </span>
                <span class="node-actions">
                  <el-button type="primary" link size="small" @click.stop="handleAdd(data)">
                    <el-icon><Plus /></el-icon>
                  </el-button>
                  <el-button type="primary" link size="small" @click.stop="handleEdit(data)">
                    <el-icon><Edit /></el-icon>
                  </el-button>
                  <el-button type="danger" link size="small" @click.stop="handleDelete(data)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </span>
              </div>
            </template>
          </el-tree>
        </div>
      </el-col>
      
      <!-- 右侧详情 -->
      <el-col :span="16">
        <div class="page-card detail-card">
          <template v-if="currentNode">
            <h3>{{ currentNode.name }} 详情</h3>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="名称">{{ currentNode.name }}</el-descriptions-item>
              <el-descriptions-item label="编码">{{ currentNode.code }}</el-descriptions-item>
              <el-descriptions-item label="层级">
                <el-tag size="small">{{ getLevelName(currentNode.level) }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="currentNode.status === 1 ? 'success' : 'danger'" size="small">
                  {{ currentNode.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="负责人">{{ currentNode.leaderName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="联系电话">{{ currentNode.leaderPhone || '-' }}</el-descriptions-item>
              <el-descriptions-item label="详细地址" :span="2">{{ currentNode.address || '-' }}</el-descriptions-item>
              <el-descriptions-item label="备注" :span="2">{{ currentNode.remark || '-' }}</el-descriptions-item>
            </el-descriptions>
            
            <!-- 下属网格员/老年人统计 -->
            <div class="statistics" v-if="currentNode.level >= 4">
              <h4>管辖统计</h4>
              <el-row :gutter="20">
                <el-col :span="8">
                  <div class="stat-item">
                    <div class="stat-value">{{ statistics.workerCount }}</div>
                    <div class="stat-label">网格员</div>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="stat-item">
                    <div class="stat-value">{{ statistics.elderlyCount }}</div>
                    <div class="stat-label">老年人</div>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="stat-item">
                    <div class="stat-value">{{ statistics.alertCount }}</div>
                    <div class="stat-label">待处理预警</div>
                  </div>
                </el-col>
              </el-row>
            </div>
          </template>
          <el-empty v-else description="请选择左侧社区节点查看详情" />
        </div>
      </el-col>
    </el-row>
    
    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="550px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="上级节点">
          <el-tree-select
            v-model="formData.parentId"
            :data="treeSelectData"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="请选择上级节点"
            check-strictly
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入名称" />
        </el-form-item>
        <el-form-item label="编码" prop="code">
          <el-input v-model="formData.code" placeholder="请输入编码" />
        </el-form-item>
        <el-form-item label="层级" prop="level">
          <el-select v-model="formData.level" placeholder="请选择层级" style="width: 100%">
            <el-option label="省/市" :value="1" />
            <el-option label="区/县" :value="2" />
            <el-option label="街道" :value="3" />
            <el-option label="社区" :value="4" />
            <el-option label="网格" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="formData.leaderName" placeholder="请输入负责人姓名" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="formData.leaderPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="formData.address" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="formData.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" placeholder="请输入备注" />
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
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { getCommunityTree, addCommunity, updateCommunity, deleteCommunity } from '@/api/community'
import { ElMessage, ElMessageBox } from 'element-plus'

const treeRef = ref()
const formRef = ref()
const filterText = ref('')
const treeData = ref([])
const currentNode = ref(null)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const submitLoading = ref(false)

const statistics = reactive({
  workerCount: 3,
  elderlyCount: 86,
  alertCount: 5
})

const formData = reactive({
  id: undefined,
  parentId: 0,
  name: '',
  code: '',
  level: 4,
  leaderName: '',
  leaderPhone: '',
  address: '',
  sortOrder: 0,
  status: 1,
  remark: ''
})

const formRules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入编码', trigger: 'blur' }],
  level: [{ required: true, message: '请选择层级', trigger: 'change' }]
}

const treeSelectData = computed(() => {
  return [{ id: 0, name: '顶级节点', children: treeData.value }]
})

const levelNames = {
  1: '省/市',
  2: '区/县',
  3: '街道',
  4: '社区',
  5: '网格'
}

const getLevelName = (level) => levelNames[level] || '未知'

watch(filterText, (val) => {
  treeRef.value?.filter(val)
})

const filterNode = (value, data) => {
  if (!value) return true
  return data.name.includes(value)
}

const fetchTreeData = async () => {
  try {
    const res = await getCommunityTree()
    treeData.value = res.data
  } catch (error) {
    // 使用模拟数据
    treeData.value = [
      {
        id: 1, name: '北京市', code: 'BJ', level: 1, status: 1,
        children: [
          {
            id: 2, name: '海淀区', code: 'BJ-HD', level: 2, status: 1,
            children: [
              {
                id: 3, name: '中关村街道', code: 'BJ-HD-ZGC', level: 3, status: 1,
                children: [
                  {
                    id: 4, name: '科学院社区', code: 'BJ-HD-ZGC-KXY', level: 4, status: 1,
                    leaderName: '张主任', leaderPhone: '13800138000',
                    children: [
                      { id: 5, name: '科学院网格1', code: 'BJ-HD-ZGC-KXY-01', level: 5, status: 1 },
                      { id: 6, name: '科学院网格2', code: 'BJ-HD-ZGC-KXY-02', level: 5, status: 1 }
                    ]
                  }
                ]
              }
            ]
          }
        ]
      }
    ]
  }
}

const handleNodeClick = (data) => {
  currentNode.value = data
}

const resetForm = () => {
  Object.assign(formData, {
    id: undefined,
    parentId: 0,
    name: '',
    code: '',
    level: 4,
    leaderName: '',
    leaderPhone: '',
    address: '',
    sortOrder: 0,
    status: 1,
    remark: ''
  })
}

const handleAddRoot = () => {
  resetForm()
  formData.parentId = 0
  formData.level = 1
  isEdit.value = false
  dialogTitle.value = '新增社区'
  dialogVisible.value = true
}

const handleAdd = (parent) => {
  resetForm()
  formData.parentId = parent.id
  formData.level = parent.level + 1
  isEdit.value = false
  dialogTitle.value = '新增社区'
  dialogVisible.value = true
}

const handleEdit = (data) => {
  resetForm()
  Object.assign(formData, data)
  isEdit.value = true
  dialogTitle.value = '编辑社区'
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateCommunity(formData.id, formData)
      ElMessage.success('修改成功')
    } else {
      await addCommunity(formData)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchTreeData()
  } catch (error) {
    console.error('操作失败:', error)
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = async (data) => {
  if (data.children && data.children.length > 0) {
    ElMessage.warning('存在子节点，无法删除')
    return
  }
  try {
    await ElMessageBox.confirm('确定要删除该社区吗？', '提示', { type: 'warning' })
    await deleteCommunity(data.id)
    ElMessage.success('删除成功')
    currentNode.value = null
    fetchTreeData()
  } catch {
    // 用户取消
  }
}

onMounted(() => {
  fetchTreeData()
})
</script>

<style lang="scss" scoped>
.community-manage {
  .page-card {
    background-color: #fff;
    border-radius: 8px;
    padding: 20px;
    height: calc(100vh - 140px);
    overflow-y: auto;
    
    h3 {
      margin: 0 0 15px 0;
      font-size: 16px;
      color: #303133;
    }
  }
  
  .tree-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 15px;
      
      h3 { margin: 0; }
    }
    
    .filter-input {
      margin-bottom: 15px;
    }
    
    .tree-node {
      flex: 1;
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding-right: 10px;
      
      .node-label {
        display: flex;
        align-items: center;
        gap: 5px;
      }
      
      .node-actions {
        display: none;
      }
      
      &:hover .node-actions {
        display: flex;
      }
    }
  }
  
  .detail-card {
    h4 {
      margin: 20px 0 15px;
      font-size: 15px;
      color: #303133;
    }
    
    .statistics {
      margin-top: 20px;
      
      .stat-item {
        text-align: center;
        padding: 20px;
        background-color: #f5f7fa;
        border-radius: 8px;
        
        .stat-value {
          font-size: 28px;
          font-weight: bold;
          color: #409EFF;
        }
        
        .stat-label {
          font-size: 14px;
          color: #909399;
          margin-top: 5px;
        }
      }
    }
  }
}
</style>
