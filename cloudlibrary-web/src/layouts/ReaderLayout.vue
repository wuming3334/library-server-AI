<script setup>
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { House, Reading, Setting, SwitchButton, Management } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const store = useUserStore()

function logout() {
  store.logout()
  router.push('/login')
}
</script>

<template>
  <div class="reader-layout">
    <header class="navbar">
      <div class="nav-left" @click="router.push('/home')">
        <span class="logo-icon">📚</span>
        <span class="logo-text">云借阅</span>
      </div>

      <div class="nav-center" v-if="store.isUser">
        <div
          class="nav-link"
          :class="{ active: route.path === '/home' }"
          @click="router.push('/home')"
        >
          <el-icon><House /></el-icon> 图书馆
        </div>
        <div
          class="nav-link"
          :class="{ active: route.path === '/my-borrow' }"
          @click="router.push('/my-borrow')"
        >
          <el-icon><Reading /></el-icon> 我的借阅
        </div>
      </div>

      <div class="nav-right">
        <el-button
          type="primary"
          size="small"
          @click="router.push('/admin/books')"
        >管理后台</el-button>

        <div class="user-pill" @click="router.push('/profile')">
          <div class="avatar">{{ (store.user?.nickname || store.user?.username || 'U')[0].toUpperCase() }}</div>
          <div class="uinfo">
            <span class="uname">{{ store.user?.nickname || store.user?.username }}</span>
            <span class="urole">{{ store.isAdmin ? '管理员' : '读者' }}</span>
          </div>
          <el-icon class="setting-icon"><Setting /></el-icon>
        </div>

        <el-button size="small" plain @click="logout">
          <el-icon><SwitchButton /></el-icon> 退出
        </el-button>
      </div>
    </header>

    <main class="content">
      <router-view />
    </main>
  </div>
</template>

<style scoped>
.reader-layout {
  display: flex;
  flex-direction: column;
  height: 100vh;
  overflow: hidden;
  background: #f8fafc;
}

.navbar {
  height: 62px;
  background: #fff;
  border-bottom: 1px solid #e2e8f0;
  padding: 0 32px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-shrink: 0;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
  z-index: 100;
}

.nav-left {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  user-select: none;
}

.logo-icon { font-size: 24px; }
.logo-text {
  font-size: 20px;
  font-weight: 800;
  background: linear-gradient(135deg, #1e40af, #2563eb);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: -0.3px;
}

.nav-center {
  display: flex;
  align-items: center;
  gap: 4px;
}

.nav-link {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 8px;
  color: #64748b;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
  user-select: none;
}

.nav-link:hover {
  background: #f1f5f9;
  color: #2563eb;
}

.nav-link.active {
  background: #eff6ff;
  color: #2563eb;
  font-weight: 600;
}

.nav-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-pill {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 12px 6px 6px;
  border-radius: 24px;
  border: 1px solid #e2e8f0;
  cursor: pointer;
  transition: all 0.2s;
  user-select: none;
}

.user-pill:hover {
  border-color: #2563eb;
  background: #eff6ff;
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #2563eb, #7c3aed);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 13px;
  flex-shrink: 0;
}

.uinfo {
  display: flex;
  flex-direction: column;
  line-height: 1.2;
}

.uname {
  font-size: 13px;
  font-weight: 600;
  color: #1e293b;
}

.urole {
  font-size: 11px;
  color: #94a3b8;
}

.setting-icon {
  color: #94a3b8;
  font-size: 14px;
}

.content {
  flex: 1;
  overflow-y: auto;
}
</style>
