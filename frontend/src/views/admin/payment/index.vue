<template>
  <div class="page-container">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6" v-for="item in statsCards" :key="item.label">
        <el-card shadow="hover" class="stat-card" :style="{ borderColor: item.color }">
          <div class="stat-body">
            <div class="stat-value" :style="{ color: item.color }">{{ item.value }}</div>
            <div class="stat-label">{{ item.label }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="page-card">
      <template #header>
        <div class="card-header"><span>支付订单管理</span></div>
      </template>

      <!-- 搜索 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="订单类型">
          <el-select v-model="queryParams.orderType" placeholder="全部" clearable style="width:130px">
            <el-option label="问诊费" :value="1" />
            <el-option label="处方药品费" :value="2" />
            <el-option label="上门服务费" :value="3" />
            <el-option label="随访服务费" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="支付状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width:120px">
            <el-option label="待支付" :value="0" />
            <el-option label="已支付" :value="1" />
            <el-option label="已退款" :value="2" />
            <el-option label="已取消" :value="3" />
            <el-option label="部分退款" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="orderNo" label="订单编号" width="220" />
        <el-table-column prop="elderlyName" label="患者" width="90" />
        <el-table-column prop="payerName" label="付款人" width="90" />
        <el-table-column prop="orderType" label="类型" width="110">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.orderType)" size="small">{{ getTypeName(row.orderType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="150" show-overflow-tooltip />
        <el-table-column prop="totalAmount" label="金额(元)" width="100" align="right">
          <template #default="{ row }">
            <span class="amount-text">¥{{ row.totalAmount?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="paidAmount" label="已付(元)" width="100" align="right">
          <template #default="{ row }">
            <span class="paid-text">¥{{ row.paidAmount?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="refundAmount" label="退款(元)" width="100" align="right">
          <template #default="{ row }">
            <span v-if="row.refundAmount > 0" class="refund-text">-¥{{ row.refundAmount?.toFixed(2) }}</span>
            <span v-else>—</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="95">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)" size="small">{{ getStatusName(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">详情</el-button>
            <el-button v-if="row.status === 1" link type="warning" @click="handleRefund(row)">退款</el-button>
            <el-button v-if="row.status === 0" link type="danger" @click="handleCancelOrder(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.current"
        v-model:page-size="queryParams.size"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="getList"
        @current-change="getList"
      />
    </el-card>

    <!-- 订单详情 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="680px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号" :span="2">{{ detail?.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="患者">{{ detail?.elderlyName }}</el-descriptions-item>
        <el-descriptions-item label="付款人">{{ detail?.payerName }}</el-descriptions-item>
        <el-descriptions-item label="订单类型">
          <el-tag :type="getTypeTag(detail?.orderType)" size="small">{{ getTypeName(detail?.orderType) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusTag(detail?.status)" size="small">{{ getStatusName(detail?.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">{{ detail?.description }}</el-descriptions-item>
        <el-descriptions-item label="订单金额">
          <span class="amount-text">¥{{ detail?.totalAmount?.toFixed(2) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="实付金额">
          <span class="paid-text">¥{{ detail?.paidAmount?.toFixed(2) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="退款金额">
          <span v-if="detail?.refundAmount > 0" class="refund-text">-¥{{ detail?.refundAmount?.toFixed(2) }}</span>
          <span v-else>—</span>
        </el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ detail?.payTime || '—' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail?.createTime }}</el-descriptions-item>
        <el-descriptions-item label="过期时间">{{ detail?.expireTime }}</el-descriptions-item>
      </el-descriptions>

      <!-- 流水记录 -->
      <div style="margin-top:16px;font-weight:600;margin-bottom:8px">支付流水</div>
      <el-table :data="records" border size="small">
        <el-table-column prop="createTime" label="时间" width="160" />
        <el-table-column prop="paymentType" label="类型" width="70">
          <template #default="{ row }">
            <el-tag :type="row.paymentType === 1 ? 'success' : 'warning'" size="small">
              {{ row.paymentType === 1 ? '支付' : '退款' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="paymentMethod" label="方式" width="90">
          <template #default="{ row }">{{ getMethodName(row.paymentMethod) }}</template>
        </el-table-column>
        <el-table-column prop="amount" label="金额(元)" width="100" align="right">
          <template #default="{ row }">
            <span :class="row.paymentType === 1 ? 'paid-text' : 'refund-text'">
              {{ row.paymentType === 1 ? '+' : '-' }}¥{{ row.amount?.toFixed(2) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="transNo" label="流水号" min-width="160" show-overflow-tooltip />
        <el-table-column prop="remark" label="备注" min-width="100" show-overflow-tooltip />
      </el-table>
    </el-dialog>

    <!-- 退款对话框 -->
    <el-dialog v-model="refundVisible" title="申请退款" width="420px">
      <el-form :model="refundForm" label-width="90px">
        <el-form-item label="订单金额">
          <span class="amount-text">¥{{ currentOrder?.paidAmount?.toFixed(2) }}</span>
        </el-form-item>
        <el-form-item label="退款金额">
          <el-input-number v-model="refundForm.amount" :min="0.01"
            :max="currentOrder?.paidAmount - currentOrder?.refundAmount" :precision="2" style="width:100%" />
        </el-form-item>
        <el-form-item label="退款原因">
          <el-input v-model="refundForm.reason" type="textarea" :rows="2" placeholder="请填写退款原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="refundVisible = false">取消</el-button>
        <el-button type="warning" @click="handleRefundSubmit">确认退款</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPaymentList, getPaymentDetail, getPaymentRecords, refundOrder, cancelPaymentOrder } from '@/api/payment'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const detailVisible = ref(false)
const refundVisible = ref(false)
const detail = ref(null)
const records = ref([])
const currentOrder = ref(null)

const statsCards = ref([
  { label: '待支付订单', value: '—', color: '#e6a23c' },
  { label: '今日收入(元)', value: '—', color: '#67c23a' },
  { label: '本月收入(元)', value: '—', color: '#409eff' },
  { label: '退款总额(元)', value: '—', color: '#f56c6c' },
])

const queryParams = reactive({ current: 1, size: 10, orderType: null, status: null, elderlyId: null, payerId: null })
const refundForm = reactive({ amount: 0, reason: '' })

const getTypeName = (t) => ['', '问诊费', '处方药品费', '上门服务费', '随访服务费'][t] ?? '—'
const getTypeTag = (t) => ['', 'primary', 'warning', 'success', ''][t] ?? ''
const getStatusName = (s) => ['待支付', '已支付', '已退款', '已取消', '部分退款'][s] ?? '—'
const getStatusTag = (s) => ['warning', 'success', 'info', 'danger', ''][s] ?? ''
const getMethodName = (m) => ['', '微信支付', '支付宝', '现金', '医保', '其他'][m] ?? '—'

const getList = async () => {
  loading.value = true
  try {
    const res = await getPaymentList(queryParams)
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

const handleSearch = () => { queryParams.current = 1; getList() }
const handleReset = () => {
  queryParams.orderType = null; queryParams.status = null
  queryParams.current = 1; getList()
}

const handleView = async (row) => {
  const res = await getPaymentDetail(row.id)
  detail.value = res.data
  const recRes = await getPaymentRecords(row.id)
  records.value = recRes.data || []
  detailVisible.value = true
}

const handleRefund = (row) => {
  currentOrder.value = row
  refundForm.amount = +(row.paidAmount - row.refundAmount).toFixed(2)
  refundForm.reason = ''
  refundVisible.value = true
}

const handleRefundSubmit = async () => {
  if (!refundForm.reason) { ElMessage.warning('请填写退款原因'); return }
  await refundOrder(currentOrder.value.id, refundForm.amount, refundForm.reason)
  ElMessage.success('退款成功')
  refundVisible.value = false
  getList()
}

const handleCancelOrder = async (row) => {
  const { value: reason } = await ElMessageBox.prompt('请输入取消原因', '取消订单', {
    inputPlaceholder: '取消原因（必填）', inputValidator: v => !!v || '请填写原因'
  })
  await cancelPaymentOrder(row.id, reason)
  ElMessage.success('订单已取消')
  getList()
}

onMounted(getList)
</script>

<style scoped>
.stats-row { margin-bottom: 16px; }
.stat-card { border-top: 3px solid transparent; cursor: default; }
.stat-body { display: flex; flex-direction: column; align-items: center; padding: 8px 0; }
.stat-value { font-size: 28px; font-weight: 700; line-height: 1.2; }
.stat-label { font-size: 13px; color: #909399; margin-top: 4px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 16px; }
.amount-text { color: #e6a23c; font-weight: 600; }
.paid-text { color: #67c23a; font-weight: 600; }
.refund-text { color: #f56c6c; font-weight: 600; }
.el-pagination { margin-top: 16px; justify-content: flex-end; }
</style>
