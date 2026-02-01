<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="header-wrapper">
          <span>AI模型管理</span>
          <el-tag :type="aiServiceStatus === 'online' ? 'success' : 'danger'" size="small">
            AI服务: {{ aiServiceStatus === 'online' ? '在线' : '离线' }}
          </el-tag>
        </div>
      </template>

      <!-- AI综合评估模型 -->
      <el-card shadow="hover" class="model-card unified-model">
        <div class="model-header">
          <div class="model-icon">
            <el-icon><Cpu /></el-icon>
          </div>
          <div class="model-info">
            <div class="model-name">AI综合评估模型</div>
            <div class="model-type">基于机器学习的智能健康风险评估系统</div>
          </div>
          <el-tag :type="aiServiceStatus === 'online' ? 'success' : 'info'" size="small">
            {{ aiServiceStatus === 'online' ? '运行中' : '已停止' }}
          </el-tag>
        </div>
        
        <!-- 机器学习模型信息 -->
        <div class="ml-models-section" v-if="mlModelInfo">
          <div class="section-title">
            <el-icon><DataAnalysis /></el-icon>
            <span>机器学习模型</span>
          </div>
          <div class="ml-models">
            <div class="ml-model-item" v-for="model in mlModelInfo.models" :key="model.type">
              <div class="ml-model-header">
                <span class="ml-model-name">{{ model.name }}</span>
                <el-tag size="small" type="primary">权重: {{ (model.weight * 100).toFixed(0) }}%</el-tag>
              </div>
              <div class="ml-model-desc">{{ model.description }}</div>
            </div>
          </div>
          
          <!-- 特征重要性 -->
          <div class="feature-importance" v-if="mlModelInfo.feature_importance">
            <div class="importance-title">特征重要性（决策树）</div>
            <div class="importance-bars">
              <div class="importance-item" v-for="(value, name) in mlModelInfo.feature_importance" :key="name">
                <span class="feature-label">{{ name }}</span>
                <div class="importance-bar-wrapper">
                  <div class="importance-bar" :style="{ width: (value * 100) + '%' }"></div>
                </div>
                <span class="importance-value">{{ (value * 100).toFixed(1) }}%</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="model-features">
          <div class="feature-item">
            <el-icon class="feature-icon risk"><Warning /></el-icon>
            <div class="feature-info">
              <div class="feature-name">风险评估</div>
              <div class="feature-desc">逻辑回归+决策树融合</div>
            </div>
          </div>
          <div class="feature-item">
            <el-icon class="feature-icon trend"><TrendCharts /></el-icon>
            <div class="feature-info">
              <div class="feature-name">趋势分析</div>
              <div class="feature-desc">NumPy统计分析</div>
            </div>
          </div>
          <div class="feature-item">
            <el-icon class="feature-icon report"><Document /></el-icon>
            <div class="feature-info">
              <div class="feature-name">健康报告</div>
              <div class="feature-desc">综合评估报告</div>
            </div>
          </div>
        </div>
        
        <div class="model-stats">
          <div class="stat-item">
            <div class="label">总调用次数</div>
            <div class="value">{{ modelStats.totalCount || 0 }}</div>
          </div>
          <div class="stat-item">
            <div class="label">高风险识别</div>
            <div class="value danger">{{ modelStats.highRiskCount || 0 }}</div>
          </div>
          <div class="stat-item">
            <div class="label">触发预警</div>
            <div class="value warning">{{ modelStats.alertCount || 0 }}</div>
          </div>
          <div class="stat-item">
            <div class="label">平均耗时</div>
            <div class="value">{{ modelStats.avgExecutionTime || 0 }}ms</div>
          </div>
        </div>
        
        <div class="model-actions">
          <el-button type="primary" @click="handleViewConfig()">
            <el-icon><Setting /></el-icon>
            参数配置
          </el-button>
        </div>
      </el-card>

      <!-- 模型统计摘要 -->
      <el-card style="margin-top: 20px;">
        <template #header>模型结果监控</template>
        <el-row :gutter="20">
          <el-col :span="8">
            <div class="summary-card">
              <div class="title">今日</div>
              <div class="stats">
                <div class="stat">
                  <span class="label">调用次数</span>
                  <span class="value">{{ statsSummary.today?.totalCount || 0 }}</span>
                </div>
                <div class="stat">
                  <span class="label">高风险</span>
                  <span class="value danger">{{ statsSummary.today?.highRiskCount || 0 }}</span>
                </div>
                <div class="stat">
                  <span class="label">触发预警</span>
                  <span class="value warning">{{ statsSummary.today?.alertTriggeredCount || 0 }}</span>
                </div>
              </div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="summary-card">
              <div class="title">本周</div>
              <div class="stats">
                <div class="stat">
                  <span class="label">调用次数</span>
                  <span class="value">{{ statsSummary.thisWeek?.totalCount || 0 }}</span>
                </div>
                <div class="stat">
                  <span class="label">高风险</span>
                  <span class="value danger">{{ statsSummary.thisWeek?.highRiskCount || 0 }}</span>
                </div>
                <div class="stat">
                  <span class="label">触发预警</span>
                  <span class="value warning">{{ statsSummary.thisWeek?.alertTriggeredCount || 0 }}</span>
                </div>
              </div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="summary-card">
              <div class="title">本月</div>
              <div class="stats">
                <div class="stat">
                  <span class="label">调用次数</span>
                  <span class="value">{{ statsSummary.thisMonth?.totalCount || 0 }}</span>
                </div>
                <div class="stat">
                  <span class="label">高风险</span>
                  <span class="value danger">{{ statsSummary.thisMonth?.highRiskCount || 0 }}</span>
                </div>
                <div class="stat">
                  <span class="label">触发预警</span>
                  <span class="value warning">{{ statsSummary.thisMonth?.alertTriggeredCount || 0 }}</span>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
      </el-card>

      <!-- 模型优化记录 -->
      <el-card style="margin-top: 20px;">
        <template #header>模型优化记录</template>
        <el-table :data="optimizationLogs" border v-loading="logLoading">
          <el-table-column prop="modelName" label="模型名称" width="150" />
          <el-table-column prop="operationType" label="操作类型" width="120">
            <template #default="{ row }">
              <el-tag size="small">{{ getOperationTypeName(row.operationType) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="changeReason" label="修改原因" />
          <el-table-column prop="operatorName" label="操作人" width="100" />
          <el-table-column prop="createTime" label="操作时间" width="180" />
          <el-table-column label="操作" width="80">
            <template #default="{ row }">
              <el-button link type="primary" @click="handleViewLogDetail(row)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination
          v-if="logTotal > 0"
          style="margin-top: 16px; justify-content: flex-end;"
          :current-page="logPage"
          :page-size="logPageSize"
          :total="logTotal"
          layout="total, prev, pager, next"
          @current-change="handleLogPageChange"
        />
      </el-card>
    </el-card>

    <!-- 模型参数配置对话框 -->
    <el-dialog v-model="configDialogVisible" title="模型参数配置" width="950px">
      <el-tabs v-model="activeConfigTab">
        <el-tab-pane label="血压阈值" name="blood_pressure">
          <el-table :data="bloodPressureConfigs" border size="small">
            <el-table-column prop="configKey" label="参数键" width="200" />
            <el-table-column prop="description" label="说明" />
            <el-table-column prop="configValue" label="值" width="160">
              <template #default="{ row }">
                <el-input-number v-model="row.configValue" :min="0" size="small" :controls-position="'right'" @change="handleConfigChange(row)" />
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="血糖阈值" name="blood_sugar">
          <el-table :data="bloodSugarConfigs" border size="small">
            <el-table-column prop="configKey" label="参数键" width="200" />
            <el-table-column prop="description" label="说明" />
            <el-table-column prop="configValue" label="值" width="160">
              <template #default="{ row }">
                <el-input-number v-model="row.configValue" :min="0" :step="0.1" size="small" :controls-position="'right'" @change="handleConfigChange(row)" />
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="心率阈值" name="heart_rate">
          <el-table :data="heartRateConfigs" border size="small">
            <el-table-column prop="configKey" label="参数键" width="200" />
            <el-table-column prop="description" label="说明" />
            <el-table-column prop="configValue" label="值" width="160">
              <template #default="{ row }">
                <el-input-number v-model="row.configValue" :min="0" size="small" :controls-position="'right'" @change="handleConfigChange(row)" />
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="模型参数" name="model">
          <el-table :data="modelConfigs" border size="small">
            <el-table-column prop="configKey" label="参数键" width="200" />
            <el-table-column prop="description" label="说明" />
            <el-table-column prop="configValue" label="值" width="160">
              <template #default="{ row }">
                <el-input v-model="row.configValue" size="small" @change="handleConfigChange(row)" />
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
      <template #footer>
        <el-button @click="configDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleSaveConfig" :loading="configSaving">保存修改</el-button>
      </template>
    </el-dialog>

    <!-- 优化记录详情对话框 -->
    <el-dialog v-model="logDetailVisible" title="优化记录详情" width="600px">
      <el-descriptions :column="1" border v-if="currentLog">
        <el-descriptions-item label="模型名称">{{ currentLog.modelName }}</el-descriptions-item>
        <el-descriptions-item label="操作类型">{{ getOperationTypeName(currentLog.operationType) }}</el-descriptions-item>
        <el-descriptions-item label="修改原因">{{ currentLog.changeReason || '-' }}</el-descriptions-item>
        <el-descriptions-item label="操作人">{{ currentLog.operatorName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="操作时间">{{ currentLog.createTime }}</el-descriptions-item>
        <el-descriptions-item label="修改前参数">
          <pre>{{ JSON.stringify(currentLog.beforeParams, null, 2) }}</pre>
        </el-descriptions-item>
        <el-descriptions-item label="修改后参数">
          <pre>{{ JSON.stringify(currentLog.afterParams, null, 2) }}</pre>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="logDetailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Cpu, Warning, TrendCharts, Document, Setting, DataAnalysis } from '@element-plus/icons-vue'
import { 
  getAiStatus, 
  getModelConfig, 
  getModelStatsSummary, 
  getOptimizationLogs,
  updateModelConfig,
  batchUpdateModelConfig,
  getMlModelInfo
} from '@/api/ai'

const aiServiceStatus = ref('offline')
const modelStats = ref({})
const statsSummary = ref({})
const mlModelInfo = ref(null)
const optimizationLogs = ref([])
const logLoading = ref(false)
const logPage = ref(1)
const logPageSize = ref(10)
const logTotal = ref(0)

const configDialogVisible = ref(false)
const activeConfigTab = ref('blood_pressure')
const bloodPressureConfigs = ref([])
const bloodSugarConfigs = ref([])
const heartRateConfigs = ref([])
const modelConfigs = ref([])
const configSaving = ref(false)
const changedConfigs = ref({})

const logDetailVisible = ref(false)
const currentLog = ref(null)

const getOperationTypeName = (type) => {
  const map = {
    'threshold_update': '阈值更新',
    'weight_adjust': '权重调整',
    'model_retrain': '模型重训练',
    'config_change': '配置修改'
  }
  return map[type] || type
}

// 获取 AI 服务状态
const fetchAiStatus = async () => {
  try {
    const res = await getAiStatus()
    if (res.code === 200) {
      aiServiceStatus.value = res.data?.status || 'offline'
    }
  } catch (e) {
    aiServiceStatus.value = 'offline'
  }
}

// 获取模型统计数据
const fetchModelStats = async () => {
  try {
    const res = await getModelStatsSummary()
    if (res.code === 200 && res.data) {
      statsSummary.value = res.data
      
      // 汇总所有模型的统计数据
      const today = res.data.today || {}
      modelStats.value = {
        totalCount: today.totalCount || 0,
        highRiskCount: today.highRiskCount || 0,
        alertCount: today.alertTriggeredCount || 0,
        avgExecutionTime: today.avgExecutionTime || 0
      }
    }
  } catch (e) {
    console.error('获取模型统计失败:', e)
  }
}

// 获取机器学习模型信息
const fetchMlModelInfo = async () => {
  try {
    const res = await getMlModelInfo()
    if (res.code === 200 && res.data) {
      mlModelInfo.value = res.data
    }
  } catch (e) {
    console.error('获取ML模型信息失败:', e)
  }
}

// 获取优化记录
const fetchOptimizationLogs = async () => {
  logLoading.value = true
  try {
    const res = await getOptimizationLogs({
      page: logPage.value,
      pageSize: logPageSize.value
    })
    if (res.code === 200 && res.data) {
      optimizationLogs.value = res.data.records || []
      logTotal.value = res.data.total || 0
    }
  } catch (e) {
    console.error('获取优化记录失败:', e)
  } finally {
    logLoading.value = false
  }
}

// 获取配置
const fetchConfigs = async () => {
  try {
    const res = await getModelConfig()
    if (res.code === 200 && res.data) {
      const configs = res.data
      bloodPressureConfigs.value = configs.filter(c => c.category === 'blood_pressure').map(c => ({
        ...c,
        configValue: parseFloat(c.configValue) || c.configValue
      }))
      bloodSugarConfigs.value = configs.filter(c => c.category === 'blood_sugar').map(c => ({
        ...c,
        configValue: parseFloat(c.configValue) || c.configValue
      }))
      heartRateConfigs.value = configs.filter(c => c.category === 'heart_rate').map(c => ({
        ...c,
        configValue: parseFloat(c.configValue) || c.configValue
      }))
      modelConfigs.value = configs.filter(c => c.category === 'model').map(c => ({
        ...c,
        configValue: c.configValue
      }))
    }
  } catch (e) {
    console.error('获取配置失败:', e)
  }
}

const handleViewConfig = async () => {
  changedConfigs.value = {}
  await fetchConfigs()
  configDialogVisible.value = true
}

const handleConfigChange = (row) => {
  changedConfigs.value[row.configKey] = String(row.configValue)
}

const handleSaveConfig = async () => {
  if (Object.keys(changedConfigs.value).length === 0) {
    ElMessage.warning('没有修改的配置')
    return
  }
  
  configSaving.value = true
  try {
    const res = await batchUpdateModelConfig({
      updates: changedConfigs.value,
      reason: '管理员修改配置',
      operatorId: 1,
      operatorName: '系统管理员'
    })
    if (res.code === 200) {
      ElMessage.success('配置保存成功')
      configDialogVisible.value = false
      changedConfigs.value = {}
      fetchOptimizationLogs()
    } else {
      ElMessage.error(res.msg || '保存失败')
    }
  } catch (e) {
    ElMessage.error('保存失败: ' + e.message)
  } finally {
    configSaving.value = false
  }
}

const handleViewLogDetail = (row) => {
  currentLog.value = row
  logDetailVisible.value = true
}

const handleLogPageChange = (page) => {
  logPage.value = page
  fetchOptimizationLogs()
}

onMounted(async () => {
  await fetchAiStatus()
  await Promise.all([
    fetchModelStats(),
    fetchOptimizationLogs(),
    fetchMlModelInfo()
  ])
})
</script>

<style lang="scss" scoped>
.header-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.model-card {
  margin-bottom: 20px;
  
  &.unified-model {
    .model-icon {
      background: #f0f7ff;
      border: 1px solid #d9ecff;
      color: #409eff;
    }
  }
  
  .model-header {
    display: flex;
    align-items: center;
    margin-bottom: 20px;
    
    .model-icon {
      width: 56px;
      height: 56px;
      border-radius: 14px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 28px;
      margin-right: 16px;
    }
    
    .model-info {
      flex: 1;
      
      .model-name {
        font-weight: 600;
        font-size: 18px;
        color: #303133;
      }
      
      .model-type {
        font-size: 13px;
        color: #909399;
        margin-top: 4px;
      }
    }
  }
  
  .ml-models-section {
    background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
    border-radius: 12px;
    padding: 20px;
    margin-bottom: 20px;
    
    .section-title {
      display: flex;
      align-items: center;
      gap: 8px;
      font-weight: 600;
      font-size: 15px;
      color: #303133;
      margin-bottom: 16px;
      
      .el-icon {
        color: #409eff;
      }
    }
    
    .ml-models {
      display: flex;
      gap: 16px;
      margin-bottom: 20px;
      
      .ml-model-item {
        flex: 1;
        background: #fff;
        border-radius: 8px;
        padding: 14px;
        border: 1px solid #e4e7ed;
        
        .ml-model-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 8px;
          
          .ml-model-name {
            font-weight: 500;
            font-size: 14px;
            color: #303133;
          }
        }
        
        .ml-model-desc {
          font-size: 12px;
          color: #909399;
          line-height: 1.5;
        }
      }
    }
    
    .feature-importance {
      background: #fff;
      border-radius: 8px;
      padding: 14px;
      border: 1px solid #e4e7ed;
      
      .importance-title {
        font-weight: 500;
        font-size: 13px;
        color: #606266;
        margin-bottom: 12px;
      }
      
      .importance-bars {
        display: flex;
        flex-direction: column;
        gap: 8px;
        
        .importance-item {
          display: flex;
          align-items: center;
          gap: 12px;
          
          .feature-label {
            width: 80px;
            font-size: 12px;
            color: #606266;
            text-align: right;
          }
          
          .importance-bar-wrapper {
            flex: 1;
            height: 12px;
            background: #ebeef5;
            border-radius: 6px;
            overflow: hidden;
            
            .importance-bar {
              height: 100%;
              background: linear-gradient(90deg, #409eff, #67c23a);
              border-radius: 6px;
              transition: width 0.3s ease;
            }
          }
          
          .importance-value {
            width: 50px;
            font-size: 12px;
            color: #909399;
            text-align: right;
          }
        }
      }
    }
  }
  
  .model-features {
    display: flex;
    gap: 24px;
    padding: 20px;
    background: #f8f9fc;
    border-radius: 12px;
    margin-bottom: 20px;
    
    .feature-item {
      flex: 1;
      display: flex;
      align-items: center;
      gap: 12px;
      
      .feature-icon {
        font-size: 24px;
        padding: 10px;
        border-radius: 10px;
        
        &.risk {
          background: #fef0f0;
          color: #f56c6c;
        }
        
        &.trend {
          background: #ecf5ff;
          color: #409eff;
        }
        
        &.report {
          background: #f0f9eb;
          color: #67c23a;
        }
      }
      
      .feature-info {
        .feature-name {
          font-weight: 500;
          font-size: 14px;
          color: #303133;
        }
        
        .feature-desc {
          font-size: 12px;
          color: #909399;
          margin-top: 2px;
        }
      }
    }
  }
  
  .model-stats {
    display: flex;
    justify-content: space-around;
    padding: 20px 0;
    border-top: 1px solid #ebeef5;
    border-bottom: 1px solid #ebeef5;
    
    .stat-item {
      text-align: center;
      
      .label {
        font-size: 13px;
        color: #909399;
      }
      
      .value {
        font-size: 24px;
        font-weight: 600;
        margin-top: 8px;
        color: #303133;
        
        &.danger {
          color: #f56c6c;
        }
        
        &.warning {
          color: #e6a23c;
        }
      }
    }
  }
  
  .model-actions {
    margin-top: 20px;
    display: flex;
    justify-content: center;
    
    .el-button {
      padding: 12px 32px;
      font-size: 14px;
    }
  }
}

.summary-card {
  background: #f5f7fa;
  padding: 16px;
  border-radius: 8px;
  
  .title {
    font-weight: 500;
    margin-bottom: 12px;
    color: #303133;
  }
  
  .stats {
    display: flex;
    flex-direction: column;
    gap: 8px;
    
    .stat {
      display: flex;
      justify-content: space-between;
      
      .label {
        color: #909399;
      }
      
      .value {
        font-weight: 500;
        
        &.danger {
          color: #f56c6c;
        }
        
        &.warning {
          color: #e6a23c;
        }
      }
    }
  }
}

pre {
  background: #f5f7fa;
  padding: 8px;
  border-radius: 4px;
  font-size: 12px;
  max-height: 200px;
  overflow: auto;
}
</style>
