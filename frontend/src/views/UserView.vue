<template>
  <div class="shell">
    <AppSidebar role="USER" :username="auth.state.username" title="用户端" />
    <div class="main">
      <div class="topbar">
        <h2>用户端</h2>
        <div v-if="message" class="message" :class="msgType">{{ message }}</div>
      </div>

      <div class="grid">
        <!-- Create Order Form -->
        <div class="card">
          <h3>创建订单</h3>
          <form @submit.prevent="handleCreateOrder">
            <div class="form-row">
              <div class="form-group">
                <label>活动ID *</label>
                <input v-model.number="orderForm.activityId" type="number" required />
                <span class="error">{{ orderErrors.activityId }}</span>
              </div>
              <div class="form-group">
                <label>团长ID *</label>
                <input v-model.number="orderForm.leaderId" type="number" required />
                <span class="error">{{ orderErrors.leaderId }}</span>
              </div>
              <div class="form-group">
                <label>数量 *</label>
                <input v-model.number="orderForm.quantity" type="number" required />
                <span class="error">{{ orderErrors.quantity }}</span>
              </div>
              <div class="form-group">
                <label>支付模式</label>
                <select v-model="orderForm.paymentType">
                  <option value="FULL">全额付款</option>
                  <option value="DEPOSIT_BALANCE">定金尾款</option>
                </select>
              </div>
            </div>
            <button type="submit" class="btn btn-primary btn-block" style="margin-top: 12px" :disabled="orderLoading">
              {{ orderLoading ? '创建中...' : '创建订单' }}
            </button>
          </form>
        </div>

        <!-- Running Activities -->
        <div class="card wide">
          <h3>进行中活动</h3>
          <DataTable :columns="activityColumns" :data="activities.records" :loading="activities.loading">
            <template #cell-status="{ value }"><StatusBadge :status="value" type="activity" /></template>
            <template #cell-endAt="{ value }">{{ formatDate(value) }}</template>
          </DataTable>
          <Pagination v-model:page="activitiesPage" v-model:size="activitiesSize" :total="activities.total" :total-pages="activities.totalPages" @update:page="loadActivities" @update:size="loadActivities" />
        </div>

        <!-- My Orders -->
        <div class="card wide">
          <h3>我的订单</h3>
          <DataTable :columns="myOrderColumns" :data="myOrders.records" :loading="myOrders.loading">
            <template #cell-status="{ value }"><StatusBadge :status="value" type="order" /></template>
            <template #cell-totalAmount="{ value }">{{ formatMoney(value) }}</template>
            <template #cell-paidAmount="{ value }">{{ formatMoney(value) }}</template>
            <template #cell-action="{ row }">
              <button v-if="row.status === 'PENDING_PAYMENT' || row.status === 'DEPOSIT_PAID'" class="btn btn-sm btn-primary" style="margin-right: 4px" @click="handlePay(row.id)">支付</button>
              <button v-if="row.status === 'PENDING_PAYMENT'" class="btn btn-sm btn-default" style="margin-right: 4px" @click="confirmCancelId = row.id; cancelModalVisible = true">取消</button>
              <button v-if="row.status === 'PAID' || row.status === 'DEPOSIT_PAID'" class="btn btn-sm btn-default" style="margin-right: 4px" @click="confirmRefundOrderId = row.id; refundModalVisible = true">退款</button>
              <button class="btn btn-sm btn-default" @click="viewPayments(row.id)">支付记录</button>
            </template>
          </DataTable>
          <Pagination v-model:page="myOrdersPage" v-model:size="myOrdersSize" :total="myOrders.total" :total-pages="myOrders.totalPages" @update:page="loadMyOrders" @update:size="loadMyOrders" />
        </div>

        <!-- Payment Records (viewed per order) -->
        <div class="card wide" v-if="showPayments">
          <h3>订单 #{{ viewingOrderId }} 支付记录</h3>
          <DataTable :columns="paymentColumns" :data="orderPayments.records" :loading="orderPayments.loading" :empty-text="'暂无支付记录'">
            <template #cell-status="{ value }"><StatusBadge :status="value" type="payment" /></template>
            <template #cell-amount="{ value }">{{ formatMoney(value) }}</template>
          </DataTable>
          <Pagination v-model:page="paymentsPage" v-model:size="paymentsSize" :total="orderPayments.total" :total-pages="orderPayments.totalPages" @update:page="loadOrderPayments" @update:size="loadOrderPayments" />
        </div>

        <!-- My Refunds -->
        <div class="card wide">
          <h3>退款记录</h3>
          <DataTable :columns="refundColumns" :data="myRefunds.records" :loading="myRefunds.loading">
            <template #cell-status="{ value }"><StatusBadge :status="value" type="refund" /></template>
            <template #cell-amount="{ value }">{{ formatMoney(value) }}</template>
          </DataTable>
          <Pagination v-model:page="refundsPage" v-model:size="refundsSize" :total="myRefunds.total" :total-pages="myRefunds.totalPages" @update:page="loadMyRefunds" @update:size="loadMyRefunds" />
        </div>
      </div>

      <ConfirmModal :visible="cancelModalVisible" title="取消订单" message="确定要取消此订单吗？" @confirm="handleCancel" @cancel="cancelModalVisible = false" />
      <ConfirmModal :visible="refundModalVisible" title="申请退款" message="确定要申请退款吗？" @confirm="handleRefund" @cancel="refundModalVisible = false" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useAuth } from '../composables/useAuth.js'
import * as userApi from '../api/user.js'
import { required, positiveNumber } from '../utils/validators.js'
import { formatMoney, formatDate } from '../utils/format.js'
import AppSidebar from '../components/AppSidebar.vue'
import DataTable from '../components/DataTable.vue'
import Pagination from '../components/Pagination.vue'
import StatusBadge from '../components/StatusBadge.vue'
import ConfirmModal from '../components/ConfirmModal.vue'

const auth = useAuth()
const userId = Number(auth.state.userId)
const message = ref('')
const msgType = ref('success')

// Order form
const orderForm = reactive({ activityId: 1, leaderId: 10, quantity: 1, paymentType: 'FULL' })
const orderErrors = reactive({ activityId: '', leaderId: '', quantity: '' })
const orderLoading = ref(false)

async function handleCreateOrder() {
  orderErrors.activityId = positiveNumber(orderForm.activityId, '活动ID')
  orderErrors.leaderId = positiveNumber(orderForm.leaderId, '团长ID')
  orderErrors.quantity = positiveNumber(orderForm.quantity, '数量')
  if (orderErrors.activityId || orderErrors.leaderId || orderErrors.quantity) return
  orderLoading.value = true
  try { await userApi.createOrder({ activityId: orderForm.activityId, leaderId: orderForm.leaderId, quantity: orderForm.quantity, paymentType: orderForm.paymentType }); showSuccess('订单创建成功'); loadMyOrders() } catch (e) { showError(e) } finally { orderLoading.value = false }
}

// Activities
const activities = reactive({ records: [], total: 0, totalPages: 0, loading: false })
const activitiesPage = ref(1)
const activitiesSize = ref(20)

async function loadActivities() {
  activities.loading = true
  try { const result = await userApi.listRunningActivities({ page: activitiesPage.value, size: activitiesSize.value }); activities.records = result.records; activities.total = result.total; activities.totalPages = result.totalPages } catch (e) { showError(e) } finally { activities.loading = false }
}

// My Orders
const myOrders = reactive({ records: [], total: 0, totalPages: 0, loading: false })
const myOrdersPage = ref(1)
const myOrdersSize = ref(20)

async function loadMyOrders() {
  myOrders.loading = true
  try { const result = await userApi.listMyOrders(userId, { page: myOrdersPage.value, size: myOrdersSize.value }); myOrders.records = result.records; myOrders.total = result.total; myOrders.totalPages = result.totalPages } catch (e) { showError(e) } finally { myOrders.loading = false }
}

// Order payments
const showPayments = ref(false)
const viewingOrderId = ref(null)
const orderPayments = reactive({ records: [], total: 0, totalPages: 0, loading: false })
const paymentsPage = ref(1)
const paymentsSize = ref(20)

async function viewPayments(orderId) {
  viewingOrderId.value = orderId
  showPayments.value = true
  paymentsPage.value = 1
  await loadOrderPayments()
}

async function loadOrderPayments() {
  if (!viewingOrderId.value) return
  orderPayments.loading = true
  try { const result = await userApi.listOrderPayments(viewingOrderId.value, { page: paymentsPage.value, size: paymentsSize.value }); orderPayments.records = result.records; orderPayments.total = result.total; orderPayments.totalPages = result.totalPages } catch (e) { showError(e) } finally { orderPayments.loading = false }
}

// Refunds
const myRefunds = reactive({ records: [], total: 0, totalPages: 0, loading: false })
const refundsPage = ref(1)
const refundsSize = ref(20)

async function loadMyRefunds() {
  myRefunds.loading = true
  try { const result = await userApi.listMyRefunds(userId, { page: refundsPage.value, size: refundsSize.value }); myRefunds.records = result.records; myRefunds.total = result.total; myRefunds.totalPages = result.totalPages } catch (e) { showError(e) } finally { myRefunds.loading = false }
}

// Actions
const cancelModalVisible = ref(false)
const confirmCancelId = ref(null)

async function handlePay(orderId) {
  try { await userApi.payOrder(orderId); showSuccess('支付成功'); loadMyOrders() } catch (e) { showError(e) }
}

async function handleCancel() {
  try { await userApi.cancelOrder(confirmCancelId.value); showSuccess('订单已取消'); loadMyOrders() } catch (e) { showError(e) }
  cancelModalVisible.value = false
}

const refundModalVisible = ref(false)
const confirmRefundOrderId = ref(null)

async function handleRefund() {
  try { await userApi.requestRefund(confirmRefundOrderId.value, '用户申请退款'); showSuccess('退款申请已提交'); loadMyOrders(); loadMyRefunds() } catch (e) { showError(e) }
  refundModalVisible.value = false
}

// Columns
const activityColumns = [
  { key: 'id', label: 'ID' }, { key: 'title', label: '标题' }, { key: 'productId', label: '商品ID' },
  { key: 'endAt', label: '结束时间' }, { key: 'status', label: '状态' }
]

const myOrderColumns = [
  { key: 'id', label: 'ID' }, { key: 'activityId', label: '活动ID' }, { key: 'leaderId', label: '团长ID' },
  { key: 'quantity', label: '数量' }, { key: 'paymentType', label: '支付模式' }, { key: 'totalAmount', label: '总金额' },
  { key: 'paidAmount', label: '已付' }, { key: 'status', label: '状态' }, { key: 'verifyCode', label: '核销码' },
  { key: 'action', label: '操作' }
]

const paymentColumns = [
  { key: 'id', label: 'ID' }, { key: 'orderId', label: '订单ID' }, { key: 'userId', label: '用户ID' },
  { key: 'amount', label: '金额' }, { key: 'paymentType', label: '支付模式' }, { key: 'channel', label: '渠道' },
  { key: 'status', label: '状态' }, { key: 'paidAt', label: '支付时间' }
]

const refundColumns = [
  { key: 'id', label: 'ID' }, { key: 'orderId', label: '订单ID' }, { key: 'amount', label: '金额' },
  { key: 'status', label: '状态' }, { key: 'reason', label: '原因' }, { key: 'requestedAt', label: '申请时间' },
  { key: 'approvedAt', label: '审批时间' }
]

function showSuccess(msg) { msgType.value = 'success'; message.value = msg; setTimeout(() => message.value = '', 3000) }
function showError(e) { msgType.value = 'error'; message.value = e.message; setTimeout(() => message.value = '', 5000) }

onMounted(async () => {
  await Promise.all([loadActivities(), loadMyOrders(), loadMyRefunds()])
})
</script>
