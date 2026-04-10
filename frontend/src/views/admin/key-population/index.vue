<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">重点人群管理</h2>
    </div>

    <el-tabs v-model="activeTab" type="border-card">
      <!-- 重点人群列表 -->
      <el-tab-pane label="重点人群列表" name="list">
        <div class="toolbar">
          <el-form :inline="true" :model="listQuery" class="search-form">
            <el-form-item label="姓名">
              <el-input v-model="listQuery.name" placeholder="搜索姓名" clearable style="width: 160px" @keyup.enter="handleSearch" />
            </el-form-item>
            <el-form-item label="标签">
              <el-select v-model="listQuery.tagCode" placeholder="全部标签" clearable style="width: 160px">
                <el-option-group label="基础标签">
                  <el-option label="精神障碍" value="mental_disorder" />
                  <el-option label="失能老人" value="disabled" />
                  <el-option label="独居老人" value="living_alone" />
                  <el-option label="认知障碍" value="cognitive_impairment" />
                </el-option-group>
                <el-option-group label="严重程度">
                  <el-option label="精神障碍-轻度" value="mental_mild" />
                  <el-option label="精神障碍-中度" value="mental_moderate" />
                  <el-option label="精神障碍-重度" value="mental_severe" />
                </el-option-group>
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSearch">查询</el-button>
              <el-button @click="resetSearch">重置</el-button>
            </el-form-item>
          </el-form>
        </div>

        <el-table v-loading="listLoading" :data="elderlyList" border stripe>
          <el-table-column prop="name" label="姓名" width="90" />
          <el-table-column label="性别" width="60">
            <template #default="{ row }">{{ row.gender === 1 ? '男' : '女' }}</template>
          </el-table-column>
          <el-table-column prop="age" label="年龄" width="60" />
          <el-table-column prop="phone" label="联系电话" width="130" />
          <el-table-column label="重点人群标签" min-width="220">
            <template #default="{ row }">
              <div class="tag-cell">
                <el-tag
                  v-for="tag in (row.elderlyTags || [])"
                  :key="tag.tagCode"
                  :type="tagTypeMap[tag.tagCode] || 'info'"
                  size="small"
                  class="mr-1"
                >{{ tag.tagName }}</el-tag>
                <span v-if="!row.elderlyTags || row.elderlyTags.length === 0" class="text-gray">无标签</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="综合风险" width="110">
            <template #default="{ row }">
              <el-tag :type="riskTypeMap[row.combinedRisk] || 'info'" size="small">
                {{ riskLabelMap[row.combinedRisk] || '未评估' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="地址" min-width="160" show-overflow-tooltip>
            <template #default="{ row }">{{ row.address || '-' }}</template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openTagEditor(row)">标签管理</el-button>
              <el-button link type="success" @click="viewCombinedRisk(row)">风险详情</el-button>
              <el-button link type="warning" @click="triggerDenseTask(row)">生成密集任务</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-wrap">
          <el-pagination
            v-model:current-page="listQuery.current"
            v-model:page-size="listQuery.size"
            :total="listTotal"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            @size-change="loadElderlyList"
            @current-change="loadElderlyList"
          />
        </div>
      </el-tab-pane>

      <!-- 随访政策配置 -->
      <el-tab-pane label="随访政策配置" name="policy">
        <div class="toolbar">
          <el-button type="primary" @click="openPolicyDialog()">+ 新增政策</el-button>
        </div>
        <el-table v-loading="policyLoading" :data="policyList" border stripe>
          <el-table-column prop="tagCode" label="标签编码" width="160" />
          <el-table-column prop="tagName" label="标签名称" width="120" />
          <el-table-column prop="followupIntervalDays" label="随访间隔(天)" width="120" align="center" />
          <el-table-column label="触发阈值" width="110" align="center">
            <template #default="{ row }">
              {{ row.riskThreshold ?? '-' }}
            </template>
          </el-table-column>
          <el-table-column label="预警级别" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="riskTypeMap[row.alertRiskLevel] || 'info'" size="small">
                {{ riskLabelMap[row.alertRiskLevel] || row.alertRiskLevel }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                {{ row.status === 1 ? '启用' : '停用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openPolicyDialog(row)">编辑</el-button>
              <el-button link type="danger" @click="togglePolicyStatus(row)">
                {{ row.status === 1 ? '停用' : '启用' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <!-- 标签编辑对话框 -->
    <el-dialog v-model="tagDialogVisible" :title="`管理标签 - ${currentElderly.name}`" width="560px">
      <div class="tag-editor">
        <p class="hint-text">选择适用于该老年人的重点人群标签：</p>
        <el-checkbox-group v-model="selectedTagCodes">
          <el-checkbox value="mental_disorder" label="mental_disorder">
            <el-tag type="danger" size="small">精神障碍</el-tag>
            <span class="check-desc">包括精神分裂症、双相情感障碍等</span>
          </el-checkbox>
          <el-checkbox value="disabled" label="disabled">
            <el-tag type="warning" size="small">失能老人</el-tag>
            <span class="check-desc">生活自理能力受损，需要辅助照料</span>
          </el-checkbox>
          <el-checkbox value="living_alone" label="living_alone">
            <el-tag type="info" size="small">独居老人</el-tag>
            <span class="check-desc">独自居住，缺少家属陪伴</span>
          </el-checkbox>
          <el-checkbox value="cognitive_impairment" label="cognitive_impairment">
            <el-tag type="primary" size="small">认知障碍</el-tag>
            <span class="check-desc">包括阿尔茨海默病等认知功能减退</span>
          </el-checkbox>
        </el-checkbox-group>
        <el-form-item label="备注" style="margin-top: 16px">
          <el-input v-model="tagRemark" placeholder="可选填写标签备注说明" />
        </el-form-item>
      </div>
      <template #footer>
        <el-button @click="tagDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="tagSaving" @click="saveTags">保存标签</el-button>
      </template>
    </el-dialog>

    <!-- 综合风险对话框 -->
    <el-dialog v-model="riskDialogVisible" :title="`综合风险 - ${currentElderly.name}`" width="480px">
      <div v-if="riskInfo" class="risk-info">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="慢病风险">
            <el-tag :type="riskTypeMap[riskInfo.chronicRisk] || 'info'">
              {{ riskLabelMap[riskInfo.chronicRisk] || '未评估' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="精神评估风险">
            <el-tag :type="riskTypeMap[riskInfo.mentalRisk] || 'info'">
              {{ riskLabelMap[riskInfo.mentalRisk] || '未评估' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="严重程度风险">
            <el-tag :type="riskTypeMap[riskInfo.severityRisk] || 'info'">
              {{ riskLabelMap[riskInfo.severityRisk] || '未评估' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="危险性等级风险">
            <el-tag :type="riskTypeMap[riskInfo.dangerRisk] || 'info'">
              {{ riskLabelMap[riskInfo.dangerRisk] || '未评估' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="综合风险">
            <el-tag :type="riskTypeMap[riskInfo.combinedRisk] || 'info'" size="large">
              {{ riskLabelMap[riskInfo.combinedRisk] || '未评估' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="需要高优随访">
            <el-tag :type="riskInfo.needHighPriority ? 'danger' : 'success'">
              {{ riskInfo.needHighPriority ? '是' : '否' }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <div v-else class="text-center text-gray">暂无风险评估数据</div>
      <template #footer>
        <el-button @click="riskDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 政策配置对话框 -->
    <el-dialog v-model="policyDialogVisible" :title="policyForm.id ? '编辑随访政策' : '新增随访政策'" width="440px">
      <el-form :model="policyForm" :rules="policyRules" ref="policyFormRef" label-width="110px">
        <el-form-item label="标签编码" prop="tagCode">
          <el-select v-model="policyForm.tagCode" placeholder="选择标签" style="width: 100%"
                     @change="onTagCodeChange">
            <el-option-group label="基础标签">
              <el-option label="精神障碍" value="mental_disorder" />
              <el-option label="失能老人" value="disabled" />
              <el-option label="独居老人" value="living_alone" />
              <el-option label="认知障碍" value="cognitive_impairment" />
            </el-option-group>
            <el-option-group label="严重程度标签">
              <el-option label="精神障碍-轻度" value="mental_mild" />
              <el-option label="精神障碍-中度" value="mental_moderate" />
              <el-option label="精神障碍-重度" value="mental_severe" />
            </el-option-group>
            <el-option-group label="病种标签">
              <el-option label="精神分裂症" value="disease_schizophrenia" />
              <el-option label="双相情感障碍" value="disease_bipolar" />
              <el-option label="偏执性精神病" value="disease_paranoid" />
              <el-option label="分裂情感障碍" value="disease_schizoaffective" />
              <el-option label="癫痫所致精神障碍" value="disease_epilepsy" />
              <el-option label="精神发育迟滞" value="disease_retardation" />
            </el-option-group>
          </el-select>
        </el-form-item>
        <el-form-item label="标签名称" prop="tagName">
          <el-input v-model="policyForm.tagName" placeholder="标签名称" />
        </el-form-item>
        <el-form-item label="随访间隔(天)" prop="followupIntervalDays">
          <el-input-number v-model="policyForm.followupIntervalDays" :min="1" :max="365" style="width: 100%" />
        </el-form-item>
        <el-form-item label="触发阈值" prop="riskThreshold">
          <el-input-number v-model="policyForm.riskThreshold" :min="0" :max="100" style="width: 100%" />
        </el-form-item>
        <el-form-item label="产生预警级别" prop="alertRiskLevel">
          <el-select v-model="policyForm.alertRiskLevel" style="width: 100%">
            <el-option label="低风险" value="low" />
            <el-option label="中风险" value="medium" />
            <el-option label="高风险" value="high" />
            <el-option label="紧急" value="urgent" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="policyDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="policySaving" @click="savePolicy">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getKeyPersonElderlyList,
  getElderlyTags,
  replaceElderlyTags,
  getTagPolicies,
  saveTagPolicy,
  getCombinedRisk,
  generateDenseTask
} from '@/api/keyPopulation'

// ---- 常量映射 ----
const tagTypeMap = {
  mental_disorder: 'danger',
  disabled: 'warning',
  living_alone: 'info',
  cognitive_impairment: 'primary',
  mental_mild: 'success',
  mental_moderate: 'warning',
  mental_severe: 'danger',
  disease_schizophrenia: 'danger',
  disease_bipolar: 'warning',
  disease_paranoid: 'danger',
  disease_schizoaffective: 'danger',
  disease_epilepsy: 'warning',
  disease_retardation: 'info'
}
const tagNameMap = {
  mental_disorder: '精神障碍',
  disabled: '失能老人',
  living_alone: '独居老人',
  cognitive_impairment: '认知障碍',
  mental_mild: '精神障碍-轻度',
  mental_moderate: '精神障碍-中度',
  mental_severe: '精神障碍-重度',
  disease_schizophrenia: '精神分裂症',
  disease_bipolar: '双相情感障碍',
  disease_paranoid: '偏执性精神病',
  disease_schizoaffective: '分裂情感障碍',
  disease_epilepsy: '癫痫所致精神障碍',
  disease_retardation: '精神发育迟滞'
}
const riskTypeMap = { low: 'success', medium: 'warning', high: 'danger', urgent: 'danger' }
const riskLabelMap = { low: '低风险', medium: '中风险', high: '高风险', urgent: '紧急' }

// ---- 页签 ----
const activeTab = ref('list')

// ---- 重点人群列表 ----
const listLoading = ref(false)
const elderlyList = ref([])
const listTotal = ref(0)
const listQuery = reactive({ current: 1, size: 10, name: '', tagCode: '' })

const loadElderlyList = async () => {
  listLoading.value = true
  try {
    const res = await getKeyPersonElderlyList(listQuery)
    if (res.data) {
      const records = res.data.records || []
      // 异步加载每人的标签和风险
      for (const elderly of records) {
        elderly.elderlyTags = []
        elderly.combinedRisk = null
        try {
          const tagRes = await getElderlyTags(elderly.id)
          elderly.elderlyTags = tagRes.data || []
        } catch {}
        try {
          const riskRes = await getCombinedRisk(elderly.id)
          elderly.combinedRisk = riskRes.data?.combinedRisk || null
        } catch {}
      }
      elderlyList.value = records
      listTotal.value = res.data.total || 0
    }
  } catch (error) {
    ElMessage.error('加载重点人群列表失败')
  } finally {
    listLoading.value = false
  }
}

const handleSearch = () => {
  listQuery.current = 1
  loadElderlyList()
}

const resetSearch = () => {
  listQuery.name = ''
  listQuery.tagCode = ''
  listQuery.current = 1
  loadElderlyList()
}

// ---- 标签管理 ----
const tagDialogVisible = ref(false)
const tagSaving = ref(false)
const currentElderly = ref({})
const selectedTagCodes = ref([])
const tagRemark = ref('')

const openTagEditor = async (row) => {
  currentElderly.value = row
  selectedTagCodes.value = (row.elderlyTags || []).map(t => t.tagCode)
  tagRemark.value = ''
  tagDialogVisible.value = true
}

const saveTags = async () => {
  tagSaving.value = true
  try {
    const tags = selectedTagCodes.value.map(code => ({
      tagCode: code,
      tagName: tagNameMap[code] || code,
      status: 1,
      remark: tagRemark.value
    }))
    await replaceElderlyTags(currentElderly.value.id, tags)
    ElMessage.success('标签保存成功，已自动更新随访计划')
    tagDialogVisible.value = false
    loadElderlyList()
  } catch (error) {
    ElMessage.error('保存标签失败')
  } finally {
    tagSaving.value = false
  }
}

// ---- 综合风险 ----
const riskDialogVisible = ref(false)
const riskInfo = ref(null)

const viewCombinedRisk = async (row) => {
  currentElderly.value = row
  riskInfo.value = null
  riskDialogVisible.value = true
  try {
    const res = await getCombinedRisk(row.id)
    riskInfo.value = res.data
  } catch {
    ElMessage.error('获取风险数据失败')
  }
}

// ---- 生成密集任务 ----
const triggerDenseTask = async (row) => {
  try {
    await ElMessageBox.confirm(`确认为【${row.name}】生成密集随访任务？`, '确认操作', { type: 'warning' })
    await generateDenseTask(row.id)
    ElMessage.success('密集随访任务生成成功')
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('操作失败')
  }
}

// ---- 随访政策 ----
const policyLoading = ref(false)
const policyList = ref([])
const policyDialogVisible = ref(false)
const policySaving = ref(false)
const policyFormRef = ref()
const policyForm = reactive({
  id: null,
  tagCode: '',
  tagName: '',
  followupIntervalDays: 7,
  riskThreshold: 60,
  alertRiskLevel: 'high',
  status: 1
})
const policyRules = {
  tagCode: [{ required: true, message: '请选择标签', trigger: 'change' }],
  tagName: [{ required: true, message: '请填写标签名称', trigger: 'blur' }],
  followupIntervalDays: [{ required: true, message: '请填写随访间隔', trigger: 'blur' }]
}

const loadPolicies = async () => {
  policyLoading.value = true
  try {
    const res = await getTagPolicies()
    policyList.value = res.data || []
  } catch {
    ElMessage.error('加载政策数据失败')
  } finally {
    policyLoading.value = false
  }
}

const openPolicyDialog = (row) => {
  policyFormRef.value?.resetFields()
  if (row) {
    Object.assign(policyForm, row)
  } else {
    Object.assign(policyForm, {
      id: null, tagCode: '', tagName: '',
      followupIntervalDays: 7, riskThreshold: 60, alertRiskLevel: 'high', status: 1
    })
  }
  policyDialogVisible.value = true
}

const onTagCodeChange = (code) => {
  const allTagNameMap = {
    mental_disorder: '精神障碍',
    disabled: '失能老人',
    living_alone: '独居老人',
    cognitive_impairment: '认知障碍',
    mental_mild: '精神障碍-轻度',
    mental_moderate: '精神障碍-中度',
    mental_severe: '精神障碍-重度',
    disease_schizophrenia: '精神分裂症',
    disease_bipolar: '双相情感障碍',
    disease_paranoid: '偏执性精神病',
    disease_schizoaffective: '分裂情感障碍',
    disease_epilepsy: '癫痫所致精神障碍',
    disease_retardation: '精神发育迟滞'
  }
  policyForm.tagName = allTagNameMap[code] || ''
}

const savePolicy = async () => {
  const valid = await policyFormRef.value?.validate().catch(() => false)
  if (!valid) return
  policySaving.value = true
  try {
    await saveTagPolicy(policyForm)
    ElMessage.success('保存成功')
    policyDialogVisible.value = false
    loadPolicies()
  } catch {
    ElMessage.error('保存失败')
  } finally {
    policySaving.value = false
  }
}

const togglePolicyStatus = async (row) => {
  const action = row.status === 1 ? '停用' : '启用'
  try {
    await ElMessageBox.confirm(`确认${action}该政策？`, '确认操作', { type: 'warning' })
    await saveTagPolicy({ ...row, status: row.status === 1 ? 0 : 1 })
    ElMessage.success(`${action}成功`)
    loadPolicies()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('操作失败')
  }
}

onMounted(() => {
  loadElderlyList()
  loadPolicies()
})
</script>

<style scoped>
.page-header {
  margin-bottom: 16px;
}
.page-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin: 0;
}
.toolbar {
  margin-bottom: 16px;
}
.search-form.el-form--inline .el-form-item {
  margin-bottom: 8px;
}
.tag-cell {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  align-items: center;
}
.mr-1 {
  margin-right: 4px;
}
.text-gray {
  color: var(--el-text-color-secondary);
  font-size: 12px;
}
.pagination-wrap {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
.tag-editor .el-checkbox {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  height: auto;
}
.tag-editor .el-checkbox-group {
  display: flex;
  flex-direction: column;
}
.check-desc {
  margin-left: 8px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}
.hint-text {
  color: var(--el-text-color-secondary);
  font-size: 13px;
  margin-bottom: 12px;
}
.risk-info .el-tag {
  font-size: 13px;
}
.text-center {
  text-align: center;
  padding: 24px 0;
}
</style>
