import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import ReaderLayout from '../layouts/ReaderLayout.vue'
import AdminLayout from '../layouts/AdminLayout.vue'

const Profile = () => import('../views/Profile.vue')
const BookList = () => import('../views/reader/BookList.vue')
const BookDetail = () => import('../views/reader/BookDetail.vue')
const MyRecords = () => import('../views/reader/MyRecords.vue')
const AdminBooks = () => import('../views/admin/AdminBooks.vue')
const AdminCategories = () => import('../views/admin/AdminCategories.vue')
const AdminUsers = () => import('../views/admin/AdminUsers.vue')
const AdminRecords = () => import('../views/admin/AdminRecords.vue')

const routes = [
  { path: '/', redirect: '/home' },
  { path: '/login', component: Login },
  { path: '/register', component: Register },
  {
    path: '/',
    component: ReaderLayout,
    children: [
      { path: 'home', component: BookList, meta: { role: ['USER', 'ADMIN'] } },
      { path: 'book/:id', component: BookDetail, meta: { role: ['USER', 'ADMIN'] } },
      { path: 'my-borrow', component: MyRecords, meta: { role: ['USER'] } },
      { path: 'profile', component: Profile, meta: { role: ['USER', 'ADMIN'] } },
    ],
  },
  {
    path: '/admin',
    component: AdminLayout,
    meta: { role: ['ADMIN'] },
    children: [
      { path: '', redirect: '/admin/books' },
      { path: 'books', component: AdminBooks },
      { path: 'categories', component: AdminCategories },
      { path: 'users', component: AdminUsers },
      { path: 'records', component: AdminRecords },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to) => {
  const store = useUserStore()
  if (to.path === '/login' || to.path === '/register') return true
  if (!store.token) return '/login'
  const currentRole = store.normalizedRole
  for (const record of to.matched) {
    const roles = record.meta?.role
    if (Array.isArray(roles) && currentRole && !roles.includes(currentRole)) {
      return currentRole === 'ADMIN' ? '/admin/books' : '/home'
    }
  }
  return true
})

export default router
