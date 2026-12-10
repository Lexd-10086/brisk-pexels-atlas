import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/admin/Login.vue'
import Dashboard from '../views/admin/Dashboard.vue'
import Images from '../views/admin/Images.vue'
import Categories from '../views/admin/Categories.vue'
import Sync from '../views/admin/Sync.vue'
import Users from '../views/admin/Users.vue'
import Downloads from '../views/admin/Downloads.vue'
import AdminLayout from '../components/AdminLayout.vue'

const routes = [
  { path: '/admin/login', component: Login },
  {
    path: '/admin',
    component: AdminLayout,
    redirect: '/admin/dashboard',
    children: [
      { path: 'dashboard', component: Dashboard },
      { path: 'images', component: Images },
      { path: 'categories', component: Categories },
      { path: 'users', component: Users },
      { path: 'downloads', component: Downloads },
      { path: 'sync', component: Sync }
    ]
  },
  { path: '/', redirect: '/admin/dashboard' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('admin_token')
  if (to.path !== '/admin/login' && !token) {
    next('/admin/login')
  } else if (to.path === '/admin/login' && token) {
    next('/admin/dashboard')
  } else {
    next()
  }
})

export default router
