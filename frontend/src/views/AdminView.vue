<template>
  <div class="shell">
    <AppSidebar role="ADMIN" :username="auth.state.username" title="管理端" />
    <div class="main">
      <div class="topbar">
        <h2>管理端</h2>
        <div v-if="message" class="message" :class="msgType">{{ message }}</div>
      </div>

      <div class="grid">
        <!-- Product Form -->
        <div class="card">
          <h3>创建商品</h3>
          <form @submit.prevent="handleCreateProduct">
            <div class="form-row">
              <div class="form-group">
                <label>名称 *</label>
                <input v-model="productForm.name" required />
                <span class="error">{{ productErrors.name }}</span>
              </div>
              <div class="form-group">
                <label>价格 *</label>
                <input v-model.number="productForm.price" type="number" step="0.01" required />
                <span class="error">{{ productErrors.price }}</span>
              </div>
              <div class="form-group">
                <label>库存 *</label>
                <input v-model.number="productForm.stock" type="number" required />
                <span class="error">{{ productErrors.stock }}</span>
              </div>
            </div>
            <div class="form-row" style="margin-top: 8px">
              <div class="form-group">
                <label>图片URL</label>
                <input v-model="productForm.imageUrl" />
              </div>
              <div class="form-group">
                <label>描述</label>
                <input v-model="productForm.description" placeholder="商品描述" />
              </div>
            </div>
            <button type="submit" class="btn btn-primary btn-block" style="margin-top: 12px" :disabled="productLoading">
              {{ productLoading ? '创建中...' : '创建商品' }}
            </button>
          </form>
        </div>

        <!-- Activity Form -->
        <div class="card">
          <h3>创建活动</h3>
          <form @submit.prevent="handleCreateActivity">
            <div class="form-row">
              <div class="form-group">
                <label>商品ID *</label>
                <input v-model.number="activityForm.productId" type="number" required />
                <span class="error">{{ activityErrors.productId }}</span>
              </div>
              <div class="form-group">
                <label>标题 *</label>
                <input v-model="activityForm.title" required />
                <span class="error">{{ activityErrors.title }}</span>
              </div>
            </div>
            <div class="form-row" style="margin-top: 8px">
              <div class="form-group">
                <label>详情</label>
                <input v-model="activityForm.description" />
              </div>
              <div class="form-group">
                <label>单人限购</label>
                <input v-model.number="activityForm.limitPerUser" type="number" />
              </div>
              <div class="form-group">
                <label>成团人数</label>
                <input v-model.number="activityForm.minGroupSize" type="number" />
              </div>
            </div>
            <div class="form-row" style="margin-top: 8px">
              <div class="form-group">
                <label>开始时间 *</label>
                <input v-model="activityForm.startAt" type="datetime-local" required />
              </div>
              <div class="form-group">
                <label>结束时间 *</label>
                <input v-model="activityForm.endAt" type="datetime-local" required />
                <span class="error">{{ activityErrors.time }}</span>
              </div>
            </div>
            <button type="submit" class="btn btn-primary btn-block" style="margin-top: 12px" :disabled="activityLoading">
              {{ activityLoading ? '创建中...' : '创建活动' }}
            </button>
          </form>
        </div>

        <!-- Commission Rule Form -->
        <div class="card">
          <h3>设置分佣比例</h3>
          <form @submit.prevent="handleSetRule">
            <div class="form-row">
              <div class="form-group">
                <label>商品ID *</label>
                <input v-model.number="ruleForm.productId" type="number" required />
                <span class="error">{{ ruleErrors.productId }}</span>
              </div>
              <div class="form-group">
                <label>佣金比例 * (0~1)</label>
                <input v-model.number="ruleForm.rate" type="number" step="0.01" required />
                <span class="error">{{ ruleErrors.rate }}</span>
              </div>
            </div>
            <button type="submit" class="btn btn-primary btn-block" style="margin-top: 12px" :disabled="ruleLoading">
              {{ ruleLoading ? '设置中...' : '设置分佣' }}
            </button>
          </form>
        </div>

        <!-- Settle Button -->
        <div class="card">
          <h3>佣金结算</h3>
          <p style="font-size: 13px; color: var(--color-text-secondary); margin-bottom: 12px">
            Quartz 每10分钟自动结算，也可手动触发。
          </p>
          <button class="btn btn-primary btn-block" @click="handleSettle" :disabled="settleLoading">
            {{ settleLoading ? '结算中...' : '手动结算佣金' }}
          </button>
        </div>

        <!-- Products Table -->
        <div class="card wide">
          <h3>商品列表</h3>
          <DataTable :columns="productColumns" :data="products.records" :loading="products.loading" sortKey="id" sortOrder="desc">
            <template #cell-imageUrl="{ value }">
              <img v-if="value" :src="value" :alt="value" style="width: 52px; height: 52px; border-radius: 50%; object-fit: cover" />
              <span v-else>-</span>
            </template>
            <template #cell-price="{ value }">{{ formatMoney(value) }}</template>
            <template #cell-status="{ value }"><StatusBadge :status="value" type="product" /></template>
            <template #cell-action="{ row }">
              <button class="btn btn-sm btn-default" @click="handleToggleStatus(row)">
                {{ row.status === 'ON_SHELF' ? '下架' : '上架' }}
              </button>
            </template>
          </DataTable>
          <Pagination v-model:page="productsPage" v-model:size="productsSize" :total="products.total" :total-pages="products.totalPages" @update:page="loadProducts" @update:size="loadProducts" />
        </div>

        <!-- Activities Table -->
        <div class="card wide">
          <h3>活动列表</h3>
          <DataTable :columns="activityColumns" :data="activities.records" :loading="activities.loading" sortKey="id" sortOrder="desc">
            <template #cell-status="{ value }"><StatusBadge :status="value" type="activity" /></template>
            <template #cell-action="{ row }">
              <button v-if="row.status === 'RUNNING'" class="btn btn-sm btn-danger" @click="confirmCloseId = row.id; closeModalVisible = true">关闭</button>
            </template>
          </DataTable>
          <Pagination v-model:page="activitiesPage" v-model:size="activitiesSize" :total="activities.total" :total-pages="activities.totalPages" @update:page="loadActivities" @update:size="loadActivities" />
        </div>

        <!-- Orders Table -->
        <div class="card wide">
          <h3>订单列表</h3>
          <div class="filter-bar">
            <select v-model="orderStatus" @change="loadOrders">
              <option value="">全部状态</option>
              <option v-for="s in ORDER_STATUSES" :key="s" :value="s">{{ statusLabel('order', s) }}</option>
            </select>
            <button class="btn btn-sm btn-default" @click="loadOrders">刷新</button>
          </div>
          <DataTable :columns="orderColumns" :data="orders.records" :loading="orders.loading">
            <template #cell-status="{ value }"><StatusBadge :status="value" type="order" /></template>
            <template #cell-totalAmount="{ value }">{{ formatMoney(value) }}</template>
            <template #cell-paidAmount="{ value }">{{ formatMoney(value) }}</template>
          </DataTable>
          <Pagination v-model:page="ordersPage" v-model:size="ordersSize" :total="orders.total" :total-pages="orders.totalPages" @update:page="loadOrders" @update:size="loadOrders" />
        </div>

        <!-- Commissions Table -->
        <div class="card wide">
          <h3>佣金记录</h3>
          <DataTable :columns="commissionColumns" :data="commissions.records" :loading="commissions.loading">
            <template #cell-status="{ value }"><StatusBadge :status="value" type="commission" /></template>
            <template #cell-amount="{ value }">{{ formatMoney(value) }}</template>
          </DataTable>
          <Pagination v-model:page="commissionsPage" v-model:size="commissionsSize" :total="commissions.total" :total-pages="commissions.totalPages" @update:page="loadCommissions" @update:size="loadCommissions" />
        </div>

        <!-- Payments Table -->
        <div class="card wide">
          <h3>支付记录</h3>
          <DataTable :columns="paymentColumns" :data="payments.records" :loading="payments.loading">
            <template #cell-status="{ value }"><StatusBadge :status="value" type="payment" /></template>
            <template #cell-amount="{ value }">{{ formatMoney(value) }}</template>
          </DataTable>
          <Pagination v-model:page="paymentsPage" v-model:size="paymentsSize" :total="payments.total" :total-pages="payments.totalPages" @update:page="loadPayments" @update:size="loadPayments" />
        </div>

        <!-- Refunds Table -->
        <div class="card wide">
          <h3>退款申请</h3>
          <DataTable :columns="refundColumns" :data="refunds.records" :loading="refunds.loading">
            <template #cell-status="{ value }"><StatusBadge :status="value" type="refund" /></template>
            <template #cell-amount="{ value }">{{ formatMoney(value) }}</template>
            <template #cell-action="{ row }">
              <button v-if="row.status === 'REQUESTED'" class="btn btn-sm btn-primary" @click="confirmRefundId = row.id; refundModalVisible = true">同意退款</button>
            </template>
          </DataTable>
          <Pagination v-model:page="refundsPage" v-model:size="refundsSize" :total="refunds.total" :total-pages="refunds.totalPages" @update:page="loadRefunds" @update:size="loadRefunds" />
        </div>
      </div>

      <ConfirmModal :visible="closeModalVisible" title="关闭活动" message="确定要关闭此活动吗？关闭后用户将无法下单。" danger @confirm="handleCloseActivity" @cancel="closeModalVisible = false" />
      <ConfirmModal :visible="refundModalVisible" title="审批退款" message="确定同意此退款申请吗？将回补库存并冲正佣金。" @confirm="handleApproveRefund" @cancel="refundModalVisible = false" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useAuth } from '../composables/useAuth.js'
import { usePagination } from '../composables/usePagination.js'
import * as adminApi from '../api/admin.js'
import { required, positiveNumber, nonNegativeNumber, rateRange, dateRange } from '../utils/validators.js'
import { formatMoney, statusLabel } from '../utils/format.js'
import AppSidebar from '../components/AppSidebar.vue'
import DataTable from '../components/DataTable.vue'
import Pagination from '../components/Pagination.vue'
import StatusBadge from '../components/StatusBadge.vue'
import ConfirmModal from '../components/ConfirmModal.vue'

const auth = useAuth()
const message = ref('')
const msgType = ref('success')

const ORDER_STATUSES = ['PENDING_PAYMENT', 'DEPOSIT_PAID', 'PAID', 'VERIFIED', 'COMPLETED', 'CANCELLED', 'REFUND_REQUESTED', 'REFUNDED']

// Product form
const productForm = reactive({ name: 'Apple Gift Box', price: 99, stock: 100, imageUrl: '', description: '新鲜水果礼盒' })
const productErrors = reactive({ name: '', price: '', stock: '' })
const productLoading = ref(false)
const products = reactive({ records: [], total: 0, totalPages: 0, loading: false })
const productsPage = ref(1)
const productsSize = ref(20)

async function loadProducts() {
  products.loading = true
  try {
    const result = await adminApi.listProducts({ page: productsPage.value, size: productsSize.value })
    products.records = result.records; products.total = result.total; products.totalPages = result.totalPages
  } catch (e) { showError(e) } finally { products.loading = false }
}

async function handleCreateProduct() {
  productErrors.name = required(productForm.name, '名称')
  productErrors.price = positiveNumber(productForm.price, '价格')
  productErrors.stock = nonNegativeNumber(productForm.stock, '库存')
  if (productErrors.name || productErrors.price || productErrors.stock) return
  productLoading.value = true
  try { await adminApi.createProduct({ ...productForm }); showSuccess('商品创建成功'); loadProducts() } catch (e) { showError(e) } finally { productLoading.value = false }
}

async function handleToggleStatus(product) {
  const newStatus = product.status === 'ON_SHELF' ? 'OFF_SHELF' : 'ON_SHELF'
  try { await adminApi.toggleProductStatus(product.id, newStatus); showSuccess('状态更新成功'); loadProducts() } catch (e) { showError(e) }
}

// Activity form
const activityForm = reactive({ productId: 1, title: 'Community Apple Group Buy', description: '社区团购限时活动', limitPerUser: null, minGroupSize: 10, startAt: '2026-01-01T09:00', endAt: '2099-12-31T23:59' })
const activityErrors = reactive({ productId: '', title: '', time: '' })
const activityLoading = ref(false)
const activities = reactive({ records: [], total: 0, totalPages: 0, loading: false })
const activitiesPage = ref(1)
const activitiesSize = ref(20)
const closeModalVisible = ref(false)
const confirmCloseId = ref(null)

async function loadActivities() {
  activities.loading = true
  try {
    const result = await adminApi.listActivities({ page: activitiesPage.value, size: activitiesSize.value })
    activities.records = result.records; activities.total = result.total; activities.totalPages = result.totalPages
  } catch (e) { showError(e) } finally { activities.loading = false }
}

async function handleCreateActivity() {
  activityErrors.productId = positiveNumber(activityForm.productId, '商品ID')
  activityErrors.title = required(activityForm.title, '标题')
  activityErrors.time = dateRange(activityForm.startAt, activityForm.endAt)
  if (activityErrors.productId || activityErrors.title || activityErrors.time) return
  activityLoading.value = true
  try {
    await adminApi.createActivity({
      productId: activityForm.productId, title: activityForm.title,
      description: activityForm.description,
      limitPerUser: activityForm.limitPerUser || null,
      minGroupSize: activityForm.minGroupSize,
      startAt: activityForm.startAt + ':00', endAt: activityForm.endAt + ':00'
    })
    showSuccess('活动创建成功'); loadActivities()
  } catch (e) { showError(e) } finally { activityLoading.value = false }
}

async function handleCloseActivity() {
  try { await adminApi.closeActivity(confirmCloseId.value); showSuccess('活动已关闭'); loadActivities() } catch (e) { showError(e) }
  closeModalVisible.value = false
}

// Commission rule
const ruleForm = reactive({ productId: 1, rate: 0.08 })
const ruleErrors = reactive({ productId: '', rate: '' })
const ruleLoading = ref(false)

async function handleSetRule() {
  ruleErrors.productId = positiveNumber(ruleForm.productId, '商品ID')
  ruleErrors.rate = rateRange(ruleForm.rate)
  if (ruleErrors.productId || ruleErrors.rate) return
  ruleLoading.value = true
  try { await adminApi.setCommissionRule(ruleForm.productId, ruleForm.rate); showSuccess('分佣比例设置成功') } catch (e) { showError(e) } finally { ruleLoading.value = false }
}

// Settle
const settleLoading = ref(false)
async function handleSettle() {
  settleLoading.value = true
  try { const result = await adminApi.settleCommissions(); showSuccess(`已结算 ${result.length} 条佣金`); loadCommissions() } catch (e) { showError(e) } finally { settleLoading.value = false }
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
  try { const result = await adminApi.listOrders(params); orders.records = result.records; orders.total = result.total; orders.totalPages = result.totalPages } catch (e) { showError(e) } finally { orders.loading = false }
}

// Commissions
const commissions = reactive({ records: [], total: 0, totalPages: 0, loading: false })
const commissionsPage = ref(1)
const commissionsSize = ref(20)

async function loadCommissions() {
  commissions.loading = true
  try { const result = await adminApi.listCommissions({ page: commissionsPage.value, size: commissionsSize.value }); commissions.records = result.records; commissions.total = result.total; commissions.totalPages = result.totalPages } catch (e) { showError(e) } finally { commissions.loading = false }
}

// Payments
const payments = reactive({ records: [], total: 0, totalPages: 0, loading: false })
const paymentsPage = ref(1)
const paymentsSize = ref(20)

async function loadPayments() {
  payments.loading = true
  try { const result = await adminApi.listPayments({ page: paymentsPage.value, size: paymentsSize.value }); payments.records = result.records; payments.total = result.total; payments.totalPages = result.totalPages } catch (e) { showError(e) } finally { payments.loading = false }
}

// Refunds
const refunds = reactive({ records: [], total: 0, totalPages: 0, loading: false })
const refundsPage = ref(1)
const refundsSize = ref(20)
const refundModalVisible = ref(false)
const confirmRefundId = ref(null)

async function loadRefunds() {
  refunds.loading = true
  try { const result = await adminApi.listRefunds({ page: refundsPage.value, size: refundsSize.value }); refunds.records = result.records; refunds.total = result.total; refunds.totalPages = result.totalPages } catch (e) { showError(e) } finally { refunds.loading = false }
}

async function handleApproveRefund() {
  try { await adminApi.approveRefund(confirmRefundId.value); showSuccess('退款已审批'); loadRefunds(); loadOrders() } catch (e) { showError(e) }
  refundModalVisible.value = false
}

// Columns
const productColumns = [
  { key: 'id', label: 'ID' }, { key: 'imageUrl', label: '图片' }, { key: 'name', label: '名称' },
  { key: 'description', label: '描述' }, { key: 'price', label: '价格' }, { key: 'stock', label: '库存' },
  { key: 'status', label: '状态' }, { key: 'action', label: '操作' }
]

const activityColumns = [
  { key: 'id', label: 'ID' }, { key: 'title', label: '标题' }, { key: 'description', label: '详情' },
  { key: 'productId', label: '商品ID' }, { key: 'limitPerUser', label: '限购' }, { key: 'minGroupSize', label: '成团人数' },
  { key: 'startAt', label: '开始' }, { key: 'endAt', label: '结束' }, { key: 'status', label: '状态' }, { key: 'action', label: '操作' }
]

const orderColumns = [
  { key: 'id', label: 'ID' }, { key: 'userId', label: '用户ID' }, { key: 'leaderId', label: '团长ID' },
  { key: 'activityId', label: '活动ID' }, { key: 'quantity', label: '数量' }, { key: 'totalAmount', label: '总金额' },
  { key: 'paidAmount', label: '已付' }, { key: 'status', label: '状态' }
]

const commissionColumns = [
  { key: 'id', label: 'ID' }, { key: 'orderId', label: '订单ID' }, { key: 'leaderId', label: '团长ID' },
  { key: 'amount', label: '金额' }, { key: 'status', label: '状态' }, { key: 'settledAt', label: '结算时间' }
]

const paymentColumns = [
  { key: 'id', label: 'ID' }, { key: 'orderId', label: '订单ID' }, { key: 'userId', label: '用户ID' },
  { key: 'amount', label: '金额' }, { key: 'paymentType', label: '支付模式' }, { key: 'channel', label: '渠道' },
  { key: 'status', label: '状态' }, { key: 'paidAt', label: '支付时间' }
]

const refundColumns = [
  { key: 'id', label: 'ID' }, { key: 'orderId', label: '订单ID' }, { key: 'userId', label: '用户ID' },
  { key: 'amount', label: '金额' }, { key: 'status', label: '状态' }, { key: 'reason', label: '原因' },
  { key: 'requestedAt', label: '申请时间' }, { key: 'approvedAt', label: '审批时间' }, { key: 'action', label: '操作' }
]

function showSuccess(msg) { msgType.value = 'success'; message.value = msg; setTimeout(() => message.value = '', 3000) }
function showError(e) { msgType.value = 'error'; message.value = e.message; setTimeout(() => message.value = '', 5000) }

onMounted(async () => {
  await Promise.all([loadProducts(), loadActivities(), loadCommissions(), loadPayments()])
  await Promise.all([loadOrders(), loadRefunds()])
})
</script>
