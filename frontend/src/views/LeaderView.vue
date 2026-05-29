<template>
  <div class="shell">
    <AppSidebar role="LEADER" :username="auth.state.username" title="团长端" />
    <div class="main">
      <div class="topbar">
        <h2>团长端</h2>
        <div v-if="message" class="message" :class="msgType">{{ message }}</div>
      </div>

      <div class="grid">
        <!-- Verify Order Form -->
        <div class="card">
          <h3>核销订单</h3>
          <form @submit.prevent="handleVerify">
            <div class="form-row">
              <div class="form-group">
                <label>订单ID *</label>
                <input v-model.number="verifyForm.orderId" type="number" required />
                <span class="error">{{ verifyErrors.orderId }}</span>
              </div>
              <div class="form-group">
                <label>核销码 *</label>
                <input v-model="verifyForm.verifyCode" required />
                <span class="error">{{ verifyErrors.verifyCode }}</span>
              </div>
            </div>
            <button type="submit" class="btn btn-primary btn-block" style="margin-top: 12px" :disabled="verifyLoading">
              {{ verifyLoading ? '核销中...' : '核销订单' }}
            </button>
          </form>
        </div>

        <!-- Order Filter -->
        <div class="card">
          <h3>订单筛选</h3>
          <div class="filter-bar">
            <select v-model="orderStatus" @change="loadOrders">
              <option value="">全部状态</option>
              <option v-for="s in ORDER_STATUSES" :key="s" :value="s">{{ statusLabel('order', s) }}</option>
            </select>
            <button class="btn btn-default" @click="loadOrders">刷新订单</button>
          </div>
        </div>

        <!-- Orders Table -->
        <div class="card wide">
          <h3>推广订单</h3>
          <DataTable :columns="orderColumns" :data="orders.records" :loading="orders.loading">
            <template #cell-status="{ value }"><StatusBadge :status="value" type="order" /></template>
            <template #cell-totalAmount="{ value }">{{ formatMoney(value) }}</template>
          </DataTable>
          <Pagination v-model:page="ordersPage" v-model:size="ordersSize" :total="orders.total" :total-pages="orders.totalPages" @update:page="loadOrders" @update:size="loadOrders" />
        </div>

        <!-- Commissions Table -->
        <div class="card wide">
          <h3>我的佣金</h3>
          <DataTable :columns="commissionColumns" :data="commissions.records" :loading="commissions.loading">
            <template #cell-status="{ value }"><StatusBadge :status="value" type="commission" /></template>
            <template #cell-amount="{ value }">{{ formatMoney(value) }}</template>
          </DataTable>
          <Pagination v-model:page="commissionsPage" v-model:size="commissionsSize" :total="commissions.total" :total-pages="commissions.totalPages" @update:page="loadCommissions" @update:size="loadCommissions" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useAuth } from '../composables/useAuth.js'
import * as leaderApi from '../api/leader.js'
import { required, positiveNumber } from '../utils/validators.js'
import { formatMoney, statusLabel } from '../utils/format.js'
import AppSidebar from '../components/AppSidebar.vue'
import DataTable from '../components/DataTable.vue'
import Pagination from '../components/Pagination.vue'
import StatusBadge from '../components/StatusBadge.vue'

const auth = useAuth()
const leaderId = Number(auth.state.userId)
const message = ref('')
const msgType = ref('success')

const ORDER_STATUSES = ['PENDING_PAYMENT', 'DEPOSIT_PAID', 'PAID', 'VERIFIED', 'COMPLETED', 'CANCELLED', 'REFUND_REQUESTED', 'REFUNDED']

// Verify form
const verifyForm = reactive({ orderId: null, verifyCode: '' })
const verifyErrors = reactive({ orderId: '', verifyCode: '' })
const verifyLoading = ref(false)

async function handleVerify() {
  verifyErrors.orderId = positiveNumber(verifyForm.orderId, '订单ID')
  verifyErrors.verifyCode = required(verifyForm.verifyCode, '核销码')
  if (verifyErrors.orderId || verifyErrors.verifyCode) return
  verifyLoading.value = true
  try { await leaderApi.verifyOrder(verifyForm.orderId, verifyForm.verifyCode); showSuccess('核销成功'); loadOrders(); loadCommissions() } catch (e) { showError(e) } finally { verifyLoading.value = false }
}

// Orders
const orders = reactive({ records: [], total: 0, totalPages: 0, loading: false })
const ordersPage = ref(1)
const ordersSize = ref(20)
const orderStatus = ref('')

async function loadOrders() {
  orders.loading = true
  const params = { page: ordersPage.value, size: ordersSize.value }
  if (orderStatus.value) params.status = orderStatus.value
  try { const result = await leaderApi.listLeaderOrders(leaderId, params); orders.records = result.records; orders.total = result.total; orders.totalPages = result.totalPages } catch (e) { showError(e) } finally { orders.loading = false }
}

// Commissions
const commissions = reactive({ records: [], total: 0, totalPages: 0, loading: false })
const commissionsPage = ref(1)
const commissionsSize = ref(20)

async function loadCommissions() {
  commissions.loading = true
  try { const result = await leaderApi.listLeaderCommissions(leaderId, { page: commissionsPage.value, size: commissionsSize.value }); commissions.records = result.records; commissions.total = result.total; commissions.totalPages = result.totalPages } catch (e) { showError(e) } finally { commissions.loading = false }
}

// Columns
const orderColumns = [
  { key: 'id', label: 'ID' }, { key: 'userId', label: '用户ID' }, { key: 'activityId', label: '活动ID' },
  { key: 'quantity', label: '数量' }, { key: 'totalAmount', label: '总金额' }, { key: 'status', label: '状态' },
  { key: 'verifyCode', label: '核销码' }
]

const commissionColumns = [
  { key: 'id', label: 'ID' }, { key: 'orderId', label: '订单ID' }, { key: 'amount', label: '金额' },
  { key: 'status', label: '状态' }, { key: 'settledAt', label: '结算时间' }
]

function showSuccess(msg) { msgType.value = 'success'; message.value = msg; setTimeout(() => message.value = '', 3000) }
function showError(e) { msgType.value = 'error'; message.value = e.message; setTimeout(() => message.value = '', 5000) }

onMounted(async () => {
  await Promise.all([loadOrders(), loadCommissions()])
})
</script>
