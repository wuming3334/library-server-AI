<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { login } from '../api/auth'
import { useUserStore } from '../store/user'
import router from '../router'

const loading = ref(false)
const formRef = ref()
const form = reactive({ username: '', password: '' })

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 32, message: '用户名长度 3-32', trigger: 'blur' },
  ],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

async function onSubmit() {
  await formRef.value?.validate()
  loading.value = true
  try {
    const res = await login(form)
    if (res?.code !== 200) {
      ElMessage.error(res?.message || '登录失败')
      return
    }
    const store = useUserStore()
    store.setAuth(res.data.token, res.data.user)
    router.push(store.isAdmin ? '/admin/books' : '/home')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="page">
    <div class="left-panel">
      <div class="brand">
        <div class="brand-icon">📚</div>
        <h1 class="brand-name">云借阅</h1>
        <p class="brand-desc">智能图书馆管理系统<br>让阅读触手可及</p>
      </div>
      <div class="decor">
        <div class="circle c1"></div>
        <div class="circle c2"></div>
        <div class="circle c3"></div>
      </div>
      <div class="stats">
        <div class="stat-item">
          <div class="stat-num">10K+</div>
          <div class="stat-label">藏书总量</div>
        </div>
        <div class="stat-divider"></div>
        <div class="stat-item">
          <div class="stat-num">500+</div>
          <div class="stat-label">注册读者</div>
        </div>
        <div class="stat-divider"></div>
        <div class="stat-item">
          <div class="stat-num">99%</div>
          <div class="stat-label">服务满意度</div>
        </div>
      </div>
    </div>

    <div class="right-panel">
      <div class="form-box">
        <div class="form-header">
          <h2>欢迎回来</h2>
          <p>登录您的账号以继续</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large">
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              :prefix-icon="User"
              autocomplete="username"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
              autocomplete="current-password"
              @keyup.enter="onSubmit"
            />
          </el-form-item>
          <el-button
            type="primary"
            :loading="loading"
            class="submit-btn"
            @click="onSubmit"
          >登 录</el-button>
        </el-form>

        <div class="form-footer">
          <span>还没有账号？</span>
          <el-link type="primary" @click="router.push('/register')">立即注册</el-link>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

/* ── Left panel ── */
.left-panel {
  width: 46%;
  background: linear-gradient(145deg, #0f172a 0%, #1e3a5f 50%, #1d4ed8 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  padding: 48px;
}

.brand {
  text-align: center;
  z-index: 1;
}

.brand-icon { font-size: 64px; margin-bottom: 16px; }

.brand-name {
  font-size: 42px;
  font-weight: 800;
  color: #fff;
  margin: 0 0 16px;
  letter-spacing: -0.5px;
}

.brand-desc {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.65);
  line-height: 1.7;
  margin: 0;
}

.decor {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.circle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.08;
  background: #fff;
}

.c1 { width: 360px; height: 360px; top: -120px; right: -100px; }
.c2 { width: 240px; height: 240px; bottom: -60px; left: -80px; }
.c3 { width: 160px; height: 160px; bottom: 120px; right: -40px; }

.stats {
  display: flex;
  align-items: center;
  gap: 0;
  margin-top: 60px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 20px 32px;
  z-index: 1;
}

.stat-item { text-align: center; padding: 0 24px; }
.stat-num { font-size: 22px; font-weight: 700; color: #fff; }
.stat-label { font-size: 12px; color: rgba(255, 255, 255, 0.5); margin-top: 4px; }
.stat-divider { width: 1px; height: 40px; background: rgba(255, 255, 255, 0.15); }

/* ── Right panel ── */
.right-panel {
  flex: 1;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px;
}

.form-box { width: 100%; max-width: 380px; }

.form-header {
  margin-bottom: 36px;
}

.form-header h2 {
  font-size: 28px;
  font-weight: 700;
  color: #0f172a;
  margin-bottom: 8px;
}

.form-header p {
  color: #94a3b8;
  font-size: 14px;
}

.submit-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 2px;
  border-radius: 10px;
  background: linear-gradient(135deg, #2563eb, #1d4ed8);
  border: none;
  margin-top: 8px;
}

.submit-btn:hover {
  background: linear-gradient(135deg, #3b82f6, #2563eb);
}

.form-footer {
  text-align: center;
  margin-top: 28px;
  color: #94a3b8;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}
</style>

