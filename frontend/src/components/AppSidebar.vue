<template>
  <aside class="sidebar">
    <div class="sidebar-title">{{ title }}</div>
    <div class="sidebar-user">{{ username }} ({{ roleLabel }})</div>
    <nav class="sidebar-nav">
      <router-link
        v-for="link in links"
        :key="link.to"
        :to="link.to"
        active-class="active"
        :exact="link.exact"
      >{{ link.label }}</router-link>
    </nav>
    <button class="sidebar-logout" @click="handleLogout">退出登录</button>
  </aside>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuth } from '../composables/useAuth.js'

const props = defineProps({
  role: { type: String, required: true },
  username: { type: String, default: '' }
})

const router = useRouter()
const { logout } = useAuth()

const ROLE_LABELS = { ADMIN: '管理员', USER: '用户', LEADER: '团长' }
const roleLabel = computed(() => ROLE_LABELS[props.role] || props.role)

const LINK_CONFIGS = {
  ADMIN: [
    { to: '/admin', label: '管理端', exact: true },
    { to: '/user', label: '用户端' },
    { to: '/leader', label: '团长端' }
  ],
  USER: [
    { to: '/user', label: '下单支付', exact: true },
    { to: '/admin', label: '管理端' },
    { to: '/leader', label: '团长端' }
  ],
  LEADER: [
    { to: '/leader', label: '推广订单', exact: true },
    { to: '/admin', label: '管理端' },
    { to: '/user', label: '用户端' }
  ]
}

const links = computed(() => LINK_CONFIGS[props.role] || [])

function handleLogout() {
  logout()
  router.push('/login')
}
</script>
