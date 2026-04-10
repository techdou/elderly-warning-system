<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header"><span>费用支付</span></div>
      </template>

      <!-- 状态筛选标签 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange" class="status-tabs">
        <el-tab-pane label="待支付" name="0" />
        <el-tab-pane label="已支付" name="1" />
        <el-tab-pane label="全部" name="" />
      </el-tabs>

      <!-- 订单列表 -->
      <div v-loading="loading" class="order-list">
        <el-empty v-if="!list.length && !loading" description="暂无订单记录" />
        <div v-for="order in list" :key="order.id" class="order-card">
          <div class="order-header">
            <div class="order-no">
              <el-icon><Document /></el-icon>
              <span>{{ order.orderNo }}</span>
            </div>
            <el-tag :type="getStatusTag(order.status)" size="small">{{ getStatusName(order.status) }}</el-tag>
          </div>
          <div class="order-body">
            <div class="order-info">
              <span class="info-item">
                <label>服务类型：</label>
                <el-tag :type="getTypeTag(order.orderType)" size="small">{{ getTypeName(order.orderType) }}</el-tag>
              </span>
              <span class="info-item">
                <label>患者：</label>{{ order.elderlyName }}
              </span>
              <span class="info-item">
                <label>描述：</label>{{ order.description || '—' }}
              </span>
              <span class="info-item">
                <label>创建时间：</label>{{ order.createTime }}
              </span>
            </div>
            <div class="order-amount">
              <div class="amount-value">¥{{ order.totalAmount?.toFixed(2) }}</div>
              <div class="amount-label">应付金额</div>
            </div>
          </div>
          <div class="order-footer">
            <el-button size="small" @click="handleView(order)">查看详情</el-button>
            <el-button v-if="order.status === 0" type="primary" size="small" @click="handlePay(order)">
              立即支付
            </el-button>
            <el-button v-if="order.status === 0" size="small" type="danger" plain @click="handleCancel(order)">
              取消订单
            </el-button>
          </div>
        </div>
      </div>

      <el-pagination
        v-model:current-page="queryParams.current"
        v-model:page-size="queryParams.size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="getList"
      />
    </el-card>

    <!-- 支付对话框 -->
    <el-dialog v-model="payDialogVisible" title="选择支付方式" width="420px" destroy-on-close>
      <div class="pay-info">
        <div class="pay-amount">
          应付金额：<span class="amount-big">¥{{ payOrder?.totalAmount?.toFixed(2) }}</span>
        </div>
        <div class="pay-desc">{{ payOrder?.description }}</div>
      </div>
      <div class="pay-methods">
        <div v-for="m in payMethods" :key="m.value"
          :class="['pay-method-item', { active: selectedMethod === m.value }]"
          @click="selectedMethod = m.value">
          <span class="method-icon">{{ m.icon }}</span>
          <span>{{ m.label }}</span>
          <el-icon v-if="selectedMethod === m.value" class="check-icon"><CircleCheck /></el-icon>
        </div>
      </div>
      <template #footer>
        <el-button @click="payDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="payLoading" @click="handlePaySubmit">确认支付</el-button>
      </template>
    </el-dialog>

    <!-- 订单详情 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="560px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号" :span="2">{{ detail?.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="服务类型">
          <el-tag :type="getTypeTag(detail?.orderType)" size="small">{{ getTypeName(detail?.orderType) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusTag(detail?.status)" size="small">{{ getStatusName(detail?.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="患者">{{ detail?.elderlyName }}</el-descriptions-item>
        <el-descriptions-item label="订单金额">
          <span class="amount-text">¥{{ detail?.totalAmount?.toFixed(2) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="实付金额">
          <span class="paid-text">¥{{ detail?.paidAmount?.toFixed(2) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="退款金额">
          <span v-if="detail?.refundAmount > 0" class="refund-text">¥{{ detail?.refundAmount?.toFixed(2) }}</span>
          <span v-else>—</span>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail?.createTime }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ detail?.payTime || '待支付' }}</el-descriptions-item>
        <el-descriptions-item label="订单描述" :span="2">{{ detail?.description || '—' }}</el-descriptions-item>
      </el-descriptions>

      <!-- 支付流水 -->
      <template v-if="records.length">
        <div style="margin:16px 0 8px;font-weight:600">支付流水</div>
        <el-table :data="records" border size="small">
          <el-table-column prop="createTime" label="时间" width="155" />
          <el-table-column prop="paymentType" label="类型" width="65">
            <template #default="{ row }">
              <el-tag :type="row.paymentType === 1 ? 'success' : 'warning'" size="small">
                {{ row.paymentType === 1 ? '支付' : '退款' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="paymentMethod" label="方式" width="85">
            <template #default="{ row }">{{ getMethodName(row.paymentMethod) }}</template>
          </el-table-column>
          <el-table-column prop="amount" label="金额" align="right">
            <template #default="{ row }">
              <span :class="row.paymentType === 1 ? 'paid-text' : 'refund-text'">
                ¥{{ row.amount?.toFixed(2) }}
              </span>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, CircleCheck } from '@element-plus/icons-vue'
import { getPaymentList, getPaymentDetail, getPaymentRecords, payOrder as apiPayOrder, cancelPaymentOrder } from '@/api/payment'

const loading = ref(false)
const payLoading = ref(false)
const list = ref([])
const total = ref(0)
const activeTab = ref('0')
const payDialogVisible = ref(false)
const detailVisible = ref(false)
const detail = ref(null)
const records = ref([])
const currentPayOrder = ref(null)
const selectedMethod = ref(1)

const payMethods = [
  { value: 1, label: '微信支付', icon: '💚' },
  { value: 2, label: '支付宝', icon: '💙' },
  { value: 3, label: '现金支付', icon: '💵' },
  { value: 4, label: '医保支付', icon: '🏥' },
]

const queryParams = reactive({ current: 1, size: 10, status: 0 })

// 用于模板中显示的当前待支付订单
const payOrder = currentPayOrder

const getTypeName = (t) => ['', '问诊费', '处方药品费', '上门服务费', '随访服务费'][t] ?? '—'
const getTypeTag = (t) => ['', 'primary', 'warning', 'success', ''][t] ?? ''
const getStatusName = (s) => ['待支付', '已支付', '已退款', '已取消', '部分退款'][s] ?? '—'
const getStatusTag = (s) => ['warning', 'success', 'info', 'danger', ''][s] ?? ''
const getMethodName = (m) => ['', '微信', '支付宝', '现金', '医保', '其他'][m] ?? '—'

const getList = async () => {
  loading.value = true
  try {
    const res = await getPaymentList(queryParams)
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

const handleTabChange = (tab) => {
  queryParams.status = tab === '' ? null : Number(tab)
  queryParams.current = 1
  getList()
}

const handleView = async (order) => {
  const res = await getPaymentDetail(order.id)
  detail.value = res.data
  const recRes = await getPaymentRecords(order.id)
  records.value = recRes.data || []
  detailVisible.value = true
}

const handlePay = (order) => {
  currentPayOrder.value = order
  selectedMethod.value = 1
  payDialogVisible.value = true
}

const handlePaySubmit = async () => {
  payLoading.value = true
  try {
    await apiPayOrder(currentPayOrder.value.id, selectedMethod.value, '')
    ElMessage.success('支付成功！')
    payDialogVisible.value = false
    getList()
  } finally { payLoading.value = false }
}

const handleCancel = async (order) => {
  await ElMessageBox.confirm('确认取消该订单？', '取消订单', { type: 'warning' })
  await cancelPaymentOrder(order.id, '用户主动取消')
  ElMessage.success('订单已取消')
  getList()
}

onMounted(getList)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.status-tabs { margin-bottom: 8px; }
.order-list { min-height: 200px; }
.order-card {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 12px;
  background: #fff;
  transition: box-shadow 0.2s;
}
.order-card:hover { box-shadow: 0 2px 12px rgba(0,0,0,0.1); }
.order-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.order-no { display: flex; align-items: center; gap: 6px; color: #606266; font-size: 13px; }
.order-body { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 12px; }
.order-info { display: flex; flex-direction: column; gap: 6px; flex: 1; }
.info-item { font-size: 13px; color: #606266; }
.info-item label { color: #909399; }
.order-amount { text-align: right; min-width: 100px; }
.amount-value { font-size: 24px; font-weight: 700; color: #e6a23c; }
.amount-label { font-size: 12px; color: #909399; margin-top: 2px; }
.order-footer { display: flex; gap: 8px; justify-content: flex-end; border-top: 1px solid #f0f0f0; padding-top: 12px; }
.el-pagination { margin-top: 16px; justify-content: flex-end; }
.pay-info { text-align: center; padding: 16px 0; }
.pay-amount { font-size: 16px; color: #606266; }
.amount-big { font-size: 32px; font-weight: 700; color: #e6a23c; }
.pay-desc { color: #909399; font-size: 13px; margin-top: 4px; }
.pay-methods { display: flex; flex-direction: column; gap: 10px; padding: 16px 0; }
.pay-method-item {
  display: flex; align-items: center; gap: 12px;
  padding: 14px 16px; border: 2px solid #ebeef5;
  border-radius: 8px; cursor: pointer; transition: all 0.2s;
  position: relative;
}
.pay-method-item.active { border-color: #409eff; background: #ecf5ff; }
.pay-method-item:hover { border-color: #409eff; }
.method-icon { font-size: 20px; }
.check-icon { position: absolute; right: 16px; color: #409eff; font-size: 18px; }
.amount-text { color: #e6a23c; font-weight: 600; }
.paid-text { color: #67c23a; font-weight: 600; }
.refund-text { color: #f56c6c; font-weight: 600; }
</style>
