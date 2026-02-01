<template>
  <div class="disease-manage">
    <el-row :gutter="20">
      <!-- 左侧树形结构 -->
      <el-col :span="10">
        <div class="page-card">
          <div class="card-header">
            <h3>慢性病分类</h3>
            <el-button type="primary" size="small" @click="handleAddRoot">
              <el-icon><Plus /></el-icon>
              新增
            </el-button>
          </div>
          <el-tree
            ref="treeRef"
            :data="treeData"
            :props="{ label: 'name', children: 'children' }"
            node-key="id"
            :expand-on-click-node="false"
            default-expand-all
            @node-click="handleNodeClick"
          >
            <template #default="{ node, data }">
              <div class="tree-node">
                <span>
                  <el-icon v-if="data.level === 1"><Folder /></el-icon>
                  <el-icon v-else><Document /></el-icon>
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
      <el-col :span="14">
        <div class="page-card">
          <template v-if="currentNode">
            <h3>{{ currentNode.name }}</h3>
            <el-descriptions :column="1" border>
              <el-descriptions-item label="疾病编码">{{ currentNode.code }}</el-descriptions-item>
              <el-descriptions-item label="层级">第 {{ currentNode.level }} 级</el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="currentNode.status === 1 ? 'success' : 'danger'" size="small">
                  {{ currentNode.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="描述">{{ currentNode.description || '暂无描述' }}</el-descriptions-item>
            </el-descriptions>
            
            <!-- 相关预警规则 -->
            <div class="related-rules">
              <h4>关联预警规则</h4>
              <el-table :data="relatedRules" stripe>
                <el-table-column prop="ruleName" label="规则名称" />
                <el-table-column prop="indicator" label="监测指标" width="120" />
                <el-table-column prop="riskLevel" label="风险等级" width="100">
                  <template #default="{ row }">
                    <el-tag :type="row.riskLevel === 'high' ? 'danger' : row.riskLevel === 'medium' ? 'warning' : 'success'" size="small">
                      {{ { high: '高', medium: '中', low: '低' }[row.riskLevel] }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </template>
          <el-empty v-else description="请选择左侧疾病分类查看详情" />
        </div>
      </el-col>
    </el-row>
    
    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="上级分类">
          <el-tree-select
            v-model="formData.parentId"
            :data="[{ id: 0, name: '顶级分类', children: treeData }]"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            check-strictly
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="疾病名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入疾病名称" />
        </el-form-item>
        <el-form-item label="疾病编码" prop="code">
          <el-input v-model="formData.code" placeholder="请输入疾病编码" />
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
        <el-form-item label="描述">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入描述" />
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDiseaseTree, addDisease, updateDisease, deleteDisease, getDiseaseAlertRules } from '@/api/disease'

const treeRef = ref()
const formRef = ref()
const treeData = ref([])
const currentNode = ref(null)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const loading = ref(false)

const formData = reactive({
  id: undefined,
  parentId: 0,
  name: '',
  code: '',
  level: 1,
  sortOrder: 0,
  status: 1,
  description: ''
})

const formRules = {
  name: [{ required: true, message: '请输入疾病名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入疾病编码', trigger: 'blur' }]
}

const relatedRules = ref([])

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getDiseaseTree()
    treeData.value = res.data || []
  } catch (error) {
    console.error('获取疾病分类失败:', error)
    ElMessage.error('获取疾病分类失败')
  } finally {
    loading.value = false
  }
}

const fetchRelatedRules = async (diseaseId) => {
  try {
    const res = await getDiseaseAlertRules(diseaseId)
    relatedRules.value = res.data || []
  } catch (error) {
    console.error('获取关联规则失败:', error)
    relatedRules.value = []
  }
}

const handleNodeClick = (data) => {
  currentNode.value = data
  fetchRelatedRules(data.id)
}

const resetForm = () => {
  Object.assign(formData, {
    id: undefined, parentId: 0, name: '', code: '', level: 1, sortOrder: 0, status: 1, description: ''
  })
}

const handleAddRoot = () => {
  resetForm()
  isEdit.value = false
  dialogTitle.value = '新增疾病分类'
  dialogVisible.value = true
}

const handleAdd = (parent) => {
  resetForm()
  formData.parentId = parent.id
  formData.level = parent.level + 1
  isEdit.value = false
  dialogTitle.value = '新增疾病分类'
  dialogVisible.value = true
}

const handleEdit = (data) => {
  resetForm()
  Object.assign(formData, data)
  isEdit.value = true
  dialogTitle.value = '编辑疾病分类'
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  try {
    if (isEdit.value) {
      await updateDisease(formData.id, formData)
    } else {
      await addDisease(formData)
    }
    ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  }
}

const handleDelete = async (data) => {
  if (data.children && data.children.length > 0) {
    ElMessage.warning('存在子分类，无法删除')
    return
  }
  try {
    await ElMessageBox.confirm('确定删除该分类吗？', '提示', { type: 'warning' })
    await deleteDisease(data.id)
    ElMessage.success('删除成功')
    currentNode.value = null
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.disease-manage {
  .page-card {
    background-color: #fff;
    border-radius: 8px;
    padding: 20px;
    min-height: calc(100vh - 140px);
    
    h3 { margin: 0 0 15px 0; font-size: 16px; }
    h4 { margin: 20px 0 10px; font-size: 15px; }
  }
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
    h3 { margin: 0; }
  }
  
  .tree-node {
    flex: 1;
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-right: 10px;
    
    .node-actions { display: none; }
    &:hover .node-actions { display: flex; }
  }
  
  .related-rules { margin-top: 20px; }
}
</style>
