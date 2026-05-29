import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/LoginView.vue'),
    meta: { guest: true }
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('../views/AdminView.vue'),
    meta: { role: 'ADMIN' }
  },
  {
    path: '/user',
    name: 'User',
    component: () => import('../views/UserView.vue'),
    meta: { role: 'USER' }
  },
  {
    path: '/leader',
    name: 'Leader',
    component: () => import('../views/LeaderView.vue'),
    meta: { role: 'LEADER' }
  },
  {
    path: '/',
    redirect: () => {
      const role = localStorage.getItem('gb_role')
      if (role === 'ADMIN') return '/admin'
      if (role === 'USER') return '/user'
      if (role === 'LEADER') return '/leader'
      return '/login'
    }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/login'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const token = localStorage.getItem('gb_token')
  const role = localStorage.getItem('gb_role')

  if (to.meta.guest && token) {
    if (role === 'ADMIN') return '/admin'
    if (role === 'USER') return '/user'
    if (role === 'LEADER') return '/leader'
    return '/login'
  }

  if (to.meta.role && !token) {
    return '/login'
  }

  if (to.meta.role && role !== to.meta.role) {
    return '/login'
  }
})

export default router
