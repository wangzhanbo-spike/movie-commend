import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', name: 'Home', component: () => import('../views/Home.vue') },
  { path: '/search', name: 'Search', component: () => import('../views/Search.vue') },
  { path: '/movie/:id', name: 'MovieDetail', component: () => import('../views/MovieDetail.vue') },
  { path: '/profile', name: 'Profile', component: () => import('../views/Profile.vue'), meta: { requiresAuth: true } },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, from, next) => {
  if (to.meta.requiresAuth && !localStorage.getItem('token')) {
    // 需要登录但未登录，触发登录弹窗（通过全局事件）
    window.dispatchEvent(new CustomEvent('show-login'))
    next(false)
  } else {
    next()
  }
})

export default router
