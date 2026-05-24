const session = {
  token: localStorage.getItem("gb_token") || "",
  role: localStorage.getItem("gb_role") || "",
  userId: localStorage.getItem("gb_userId") || "",
  username: localStorage.getItem("gb_username") || ""
};

function byId(id) {
  return document.getElementById(id);
}

function setMessage(text, error = false) {
  const box = byId("message");
  if (!box) {
    return;
  }
  box.textContent = text || "";
  box.className = error ? "message error" : "message";
}

function requireRole(role) {
  if (!session.token || session.role !== role) {
    window.location.href = "/login.html";
  }
}

function logout() {
  localStorage.removeItem("gb_token");
  localStorage.removeItem("gb_role");
  localStorage.removeItem("gb_userId");
  localStorage.removeItem("gb_username");
  window.location.href = "/login.html";
}

async function api(path, options = {}) {
  const headers = Object.assign({ "Content-Type": "application/json" }, options.headers || {});
  if (session.token) {
    headers.Authorization = `Bearer ${session.token}`;
  }
  const response = await fetch(path, Object.assign({}, options, { headers }));
  const payload = await response.json();
  if (payload.code !== 0) {
    if (payload.code === 401 || payload.code === 403) {
      localStorage.clear();
      window.location.href = "/login.html";
    }
    throw new Error(payload.message || "Request failed");
  }
  return payload.data;
}

async function withLoading(button, action) {
  if (!button) {
    return action();
  }
  button.disabled = true;
  button.classList.add("loading");
  try {
    return await action();
  } finally {
    button.disabled = false;
    button.classList.remove("loading");
  }
}

function bindLogout() {
  const button = byId("logout");
  if (button) {
    button.addEventListener("click", logout);
  }
  const user = byId("current-user");
  if (user) {
    user.textContent = `${session.username} (${session.role})`;
  }
}

function money(value) {
  return Number(value || 0).toFixed(2);
}

function status(value) {
  return `<span class="status">${value || ""}</span>`;
}

function emptyRow(colspan, text) {
  return `<tr><td colspan="${colspan}" class="muted">${text}</td></tr>`;
}

function readForm(form) {
  return Object.fromEntries(new FormData(form).entries());
}

async function login(event) {
  event.preventDefault();
  const data = readForm(event.target);
  try {
    const result = await api("/api/auth/login", {
      method: "POST",
      body: JSON.stringify(data)
    });
    localStorage.setItem("gb_token", result.token);
    localStorage.setItem("gb_role", result.role);
    localStorage.setItem("gb_userId", result.userId);
    localStorage.setItem("gb_username", result.username);
    const pages = {
      ADMIN: "/admin.html",
      USER: "/user.html",
      LEADER: "/leader.html"
    };
    window.location.href = pages[result.role] || "/login.html";
  } catch (error) {
    setMessage(error.message, true);
  }
}

async function loadAdmin() {
  requireRole("ADMIN");
  bindLogout();
  await Promise.all([loadProducts(), loadActivities(), loadCommissions(), loadPayments()]);
  await Promise.all([loadAdminOrders(), loadAdminRefunds()]);
}

async function loadProducts() {
  const products = await api("/api/admin/products");
  byId("products-body").innerHTML = products.length
    ? products.map(item => `<tr><td>${item.id}</td><td>${item.imageUrl ? `<img class="thumb" src="${item.imageUrl}" alt="${item.name}">` : ""}</td><td>${item.name}<br><span class="muted">${item.description || ""}</span></td><td>${money(item.price)}</td><td>${item.stock}</td><td>${status(item.status)}</td><td><button class="secondary" onclick="toggleProductStatus(${item.id}, '${item.status}')">${item.status === "ON_SHELF" ? "下架" : "上架"}</button></td></tr>`).join("")
    : emptyRow(7, "暂无商品");
}

async function loadActivities() {
  const activities = await api("/api/admin/activities");
  byId("activities-body").innerHTML = activities.length
    ? activities.map(item => `<tr><td>${item.id}</td><td>${item.title}<br><span class="muted">${item.description || ""}</span></td><td>${item.productId}</td><td>${item.limitPerUser || ""}</td><td>${item.minGroupSize || ""}</td><td>${item.startAt || ""}</td><td>${item.endAt || ""}</td><td>${status(item.status)}</td><td><button class="secondary" onclick="closeActivity(${item.id})">关闭</button></td></tr>`).join("")
    : emptyRow(9, "暂无活动");
}

async function loadCommissions() {
  const records = await api("/api/admin/commissions");
  byId("commissions-body").innerHTML = records.length
    ? records.map(item => `<tr><td>${item.id}</td><td>${item.orderId}</td><td>${item.leaderId}</td><td>${money(item.amount)}</td><td>${status(item.status)}</td><td>${item.settledAt || ""}</td></tr>`).join("")
    : emptyRow(6, "暂无佣金");
}

async function loadPayments() {
  const records = await api("/api/admin/payments");
  byId("payments-body").innerHTML = records.length
    ? records.map(item => `<tr><td>${item.id}</td><td>${item.orderId}</td><td>${item.userId}</td><td>${money(item.amount)}</td><td>${item.paymentType}</td><td>${item.channel}</td><td>${status(item.status)}</td><td>${item.paidAt || ""}</td></tr>`).join("")
    : emptyRow(8, "暂无支付记录");
}

async function loadAdminOrders() {
  const filter = byId("admin-order-status-filter");
  const suffix = filter && filter.value ? `?status=${filter.value}` : "";
  const records = await api(`/api/admin/orders${suffix}`);
  byId("admin-orders-body").innerHTML = records.length
    ? records.map(item => `<tr><td>${item.id}</td><td>${item.userId}</td><td>${item.leaderId}</td><td>${item.activityId}</td><td>${item.quantity}</td><td>${money(item.totalAmount)}</td><td>${money(item.paidAmount)}</td><td>${status(item.status)}</td></tr>`).join("")
    : emptyRow(8, "暂无订单");
}

async function loadAdminRefunds() {
  const records = await api("/api/admin/refunds");
  byId("admin-refunds-body").innerHTML = records.length
    ? records.map(item => `<tr><td>${item.id}</td><td>${item.orderId}</td><td>${item.userId}</td><td>${money(item.amount)}</td><td>${status(item.status)}</td><td>${item.reason || ""}</td><td>${item.requestedAt || ""}</td><td>${item.approvedAt || ""}</td><td><button ${item.status === "REQUESTED" ? "" : "disabled"} onclick="approveRefund(${item.id})">同意退款</button></td></tr>`).join("")
    : emptyRow(9, "暂无退款申请");
}

async function submitProduct(event) {
  event.preventDefault();
  const data = readForm(event.target);
  data.price = Number(data.price);
  data.stock = Number(data.stock);
  await withLoading(event.submitter, async () => {
    await api("/api/admin/products", { method: "POST", body: JSON.stringify(data) });
    event.target.reset();
    setMessage("商品已创建");
    await loadProducts();
  });
}

async function submitActivity(event) {
  event.preventDefault();
  const data = readForm(event.target);
  data.productId = Number(data.productId);
  data.limitPerUser = data.limitPerUser ? Number(data.limitPerUser) : null;
  data.minGroupSize = data.minGroupSize ? Number(data.minGroupSize) : null;
  await withLoading(event.submitter, async () => {
    await api("/api/admin/activities", { method: "POST", body: JSON.stringify(data) });
    event.target.reset();
    setMessage("活动已创建");
    await loadActivities();
  });
}

async function submitRule(event) {
  event.preventDefault();
  const data = readForm(event.target);
  await api(`/api/admin/commission-rules/${Number(data.productId)}`, {
    method: "PUT",
    body: JSON.stringify({ rate: Number(data.rate) })
  });
  event.target.reset();
  setMessage("分佣规则已保存");
}

async function toggleProductStatus(productId, currentStatus) {
  const next = currentStatus === "ON_SHELF" ? "OFF_SHELF" : "ON_SHELF";
  await api(`/api/admin/products/${productId}/status`, {
    method: "PUT",
    body: JSON.stringify({ status: next })
  });
  setMessage("商品状态已更新");
  await loadProducts();
}

async function closeActivity(activityId) {
  await api(`/api/admin/activities/${activityId}/close`, { method: "POST" });
  setMessage("活动已关闭");
  await loadActivities();
}

async function settleCommissions() {
  const records = await api("/api/admin/commissions/settle", { method: "POST" });
  setMessage(`已结算 ${records.length} 条佣金`);
  await Promise.all([loadCommissions(), loadPayments()]);
}

async function approveRefund(refundId) {
  await api(`/api/admin/refunds/${refundId}/approve`, { method: "POST" });
  setMessage("退款已审批");
  await Promise.all([loadAdminRefunds(), loadAdminOrders()]);
}

async function loadUser() {
  requireRole("USER");
  bindLogout();
  await Promise.all([loadUserActivities(), loadUserOrders(), loadUserRefunds()]);
}

async function loadUserActivities() {
  const activities = await api("/api/user/activities");
  byId("activities-body").innerHTML = activities.length
    ? activities.map(item => `<tr><td>${item.id}</td><td>${item.title}</td><td>${item.productId}</td><td>${item.endAt || ""}</td><td>${status(item.status)}</td></tr>`).join("")
    : emptyRow(5, "暂无可下单活动");
}

async function loadUserOrders() {
  const orders = await api(`/api/user/${session.userId}/orders`);
  byId("orders-body").innerHTML = orders.length
    ? orders.map(item => {
      const canPay = item.status === "PENDING_PAYMENT" || item.status === "DEPOSIT_PAID";
      const canCancel = item.status === "PENDING_PAYMENT";
      const canRefund = item.status === "PAID" || item.status === "DEPOSIT_PAID";
      return `<tr><td>${item.id}</td><td>${item.activityId}</td><td>${item.leaderId}</td><td>${item.quantity}</td><td>${item.paymentType}</td><td>${money(item.totalAmount)}</td><td>${money(item.paidAmount)}</td><td>${status(item.status)}</td><td>${item.verifyCode}</td><td><button ${canPay ? "" : "disabled"} onclick="payOrder(${item.id})">支付</button> <button ${canCancel ? "" : "disabled"} class="secondary" onclick="cancelOrder(${item.id})">取消</button> <button ${canRefund ? "" : "disabled"} class="secondary" onclick="requestRefund(${item.id})">退款</button> <button class="secondary" onclick="loadOrderPayments(${item.id})">支付记录</button></td></tr>`;
    }).join("")
    : emptyRow(10, "暂无订单");
}

async function submitOrder(event) {
  event.preventDefault();
  const data = readForm(event.target);
  data.activityId = Number(data.activityId);
  data.leaderId = Number(data.leaderId);
  data.quantity = Number(data.quantity);
  await api("/api/user/orders", { method: "POST", body: JSON.stringify(data) });
  event.target.reset();
  setMessage("订单已创建");
  await loadUserOrders();
}

async function payOrder(orderId) {
  await api(`/api/user/orders/${orderId}/pay`, { method: "POST" });
  setMessage("支付成功");
  await loadUserOrders();
}

async function cancelOrder(orderId) {
  await api(`/api/user/orders/${orderId}/cancel`, { method: "POST" });
  setMessage("订单已取消");
  await loadUserOrders();
}

async function requestRefund(orderId) {
  await api(`/api/user/orders/${orderId}/refund`, {
    method: "POST",
    body: JSON.stringify({ reason: "用户页面申请退款" })
  });
  setMessage("退款申请已提交");
  await Promise.all([loadUserOrders(), loadUserRefunds()]);
}

async function loadOrderPayments(orderId) {
  const records = await api(`/api/user/orders/${orderId}/payments`);
  byId("order-payments-body").innerHTML = records.length
    ? records.map(item => `<tr><td>${item.id}</td><td>${item.orderId}</td><td>${money(item.amount)}</td><td>${item.paymentType}</td><td>${item.channel}</td><td>${status(item.status)}</td><td>${item.paidAt || ""}</td></tr>`).join("")
    : emptyRow(7, "暂无支付记录");
}

async function loadUserRefunds() {
  const records = await api(`/api/user/${session.userId}/refunds`);
  byId("refunds-body").innerHTML = records.length
    ? records.map(item => `<tr><td>${item.id}</td><td>${item.orderId}</td><td>${money(item.amount)}</td><td>${status(item.status)}</td><td>${item.reason || ""}</td><td>${item.requestedAt || ""}</td><td>${item.approvedAt || ""}</td></tr>`).join("")
    : emptyRow(7, "暂无退款记录");
}

async function loadLeader() {
  requireRole("LEADER");
  bindLogout();
  await Promise.all([loadLeaderOrders(), loadLeaderCommissions()]);
}

async function loadLeaderOrders() {
  const filter = byId("leader-status-filter");
  const suffix = filter && filter.value ? `?status=${filter.value}` : "";
  const orders = await api(`/api/leader/${session.userId}/orders${suffix}`);
  byId("orders-body").innerHTML = orders.length
    ? orders.map(item => `<tr><td>${item.id}</td><td>${item.userId}</td><td>${item.activityId}</td><td>${item.quantity}</td><td>${money(item.totalAmount)}</td><td>${status(item.status)}</td><td>${item.verifyCode}</td></tr>`).join("")
    : emptyRow(7, "暂无推广订单");
}

async function loadLeaderCommissions() {
  const records = await api(`/api/leader/${session.userId}/commissions`);
  byId("commissions-body").innerHTML = records.length
    ? records.map(item => `<tr><td>${item.id}</td><td>${item.orderId}</td><td>${money(item.amount)}</td><td>${status(item.status)}</td><td>${item.settledAt || ""}</td></tr>`).join("")
    : emptyRow(5, "暂无佣金");
}

async function verifyOrder(event) {
  event.preventDefault();
  const data = readForm(event.target);
  await api(`/api/leader/orders/${Number(data.orderId)}/verify`, {
    method: "POST",
    body: JSON.stringify({ verifyCode: data.verifyCode })
  });
  event.target.reset();
  setMessage("订单已核销");
  await Promise.all([loadLeaderOrders(), loadLeaderCommissions()]);
}

window.addEventListener("DOMContentLoaded", () => {
  const page = document.body.dataset.page;
  const handlers = {
    login: () => byId("login-form").addEventListener("submit", login),
    admin: () => {
      loadAdmin().catch(error => setMessage(error.message, true));
      byId("product-form").addEventListener("submit", event => submitProduct(event).catch(error => setMessage(error.message, true)));
      byId("activity-form").addEventListener("submit", event => submitActivity(event).catch(error => setMessage(error.message, true)));
      byId("rule-form").addEventListener("submit", event => submitRule(event).catch(error => setMessage(error.message, true)));
      byId("settle").addEventListener("click", () => settleCommissions().catch(error => setMessage(error.message, true)));
    },
    user: () => {
      loadUser().catch(error => setMessage(error.message, true));
      byId("order-form").addEventListener("submit", event => submitOrder(event).catch(error => setMessage(error.message, true)));
    },
    leader: () => {
      loadLeader().catch(error => setMessage(error.message, true));
      byId("verify-form").addEventListener("submit", event => verifyOrder(event).catch(error => setMessage(error.message, true)));
    }
  };
  if (handlers[page]) {
    handlers[page]();
  }
});
