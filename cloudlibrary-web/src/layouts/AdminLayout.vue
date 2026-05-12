<script setup>
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { Reading, Grid, User, Document, House, Setting, SwitchButton } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const store = useUserStore()

const menuItems = [
  { path: '/admin/books', label: '图书管理', icon: Reading },
  { path: '/admin/categories', label: '分类管理', icon: Grid },
  { path: '/admin/users', label: '用户管理', icon: User },
  { path: '/admin/records', label: '借阅记录', icon: Document },
]

function logout() {
  store.logout()
  router.push('/login')
}

function isActive(path) {
  return route.path === path
}
</script>

<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <div class="sidebar-logo">
        <div class="logo-icon">📚</div>
        <div class="logo-text">云借阅管理</div>
      </div>

      <nav class="sidebar-nav">
        <div
          v-for="item in menuItems"
          :key="item.path"
          class="nav-item"
          :class="{ active: isActive(item.path) }"
          @click="router.push(item.path)"
        >
          <el-icon size="16"><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </div>
      </nav>

      <div class="sidebar-footer">
        <div class="user-card">
          <div class="avatar">{{ (store.user?.nickname || store.user?.username || 'A')[0].toUpperCase() }}</div>
          <div class="user-info">
            <div class="uname">{{ store.user?.nickname || store.user?.username }}</div>
            <div class="urole">超级管理员</div>
          </div>
        </div>
        <div class="quick-actions">
          <div class="quick-btn" @click="router.push('/home')">
            <el-icon><House /></el-icon> 前台首页
          </div>
          <div class="quick-btn" @click="router.push('/profile')">
            <el-icon><Setting /></el-icon> 个人设置
          </div>
          <div class="quick-btn danger" @click="logout">
            <el-icon><SwitchButton /></el-icon> 退出登录
          </div>
        </div>
      </div>
    </aside>

    <div class="main-wrap">
      <header class="top-bar">
        <div class="page-title">
          {{ menuItems.find(m => m.path === route.path)?.label || '管理后台' }}
        </div>
        <div class="top-right">
          <el-tag type="danger" size="small" effect="plain">管理员</el-tag>
          <span class="date-txt">{{ new Date().toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' }) }}</span>
        </div>
      </header>
      <main class="main-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<style scoped>
.admin-layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
  background: #f1f5f9;
}

/* ── Sidebar ── */
.sidebar {
  width: 230px;
  min-width: 230px;
  background: linear-gradient(180deg, #0f172a 0%, #1a2744 100%);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-shadow: 2px 0 12px rgba(0, 0, 0, 0.15);
}

.sidebar-logo {
  padding: 28px 22px 22px;
  display: flex;
  align-items: center;
  gap: 10px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.07);
}

.logo-icon { font-size: 26px; }
.logo-text {
  color: #fff;
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 0.3px;
}

.sidebar-nav {
  flex: 1;
  padding: 14px 12px;
  overflow-y: auto;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  border-radius: 10px;
  color: rgba(255, 255, 255, 0.55);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
  margin-bottom: 4px;
  user-select: none;
}

.nav-item:hover {
  background: rgba(255, 255, 255, 0.08);
  color: #fff;
}

.nav-item.active {
  background: linear-gradient(135deg, #2563eb, #3b82f6);
  color: #fff;
  box-shadow: 0 4px 14px rgba(37, 99, 235, 0.4);
}

.sidebar-footer {
  padding: 16px 12px 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.07);
}

.user-card {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 8px;
  margin-bottom: 12px;
}

.avatar {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  background: linear-gradient(135deg, #2563eb, #7c3aed);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 15px;
  flex-shrink: 0;
}

.user-info .uname {
  color: #fff;
  font-size: 13px;
  font-weight: 600;
}

.user-info .urole {
  color: rgba(255, 255, 255, 0.38);
  font-size: 11px;
  margin-top: 2px;
}

.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.quick-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.45);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
  user-select: none;
}

.quick-btn:hover {
  background: rgba(255, 255, 255, 0.08);
  color: rgba(255, 255, 255, 0.85);
}

.quick-btn.danger:hover {
  background: rgba(239, 68, 68, 0.15);
  color: #f87171;
}

/* ── Main ── */
.main-wrap {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-width: 0;
}

.top-bar {
  height: 58px;
  background: #fff;
  border-bottom: 1px solid #e2e8f0;
  padding: 0 28px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-shrink: 0;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.page-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
}

.top-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.date-txt {
  color: #94a3b8;
  font-size: 13px;
}

.main-content {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
}
</style>
