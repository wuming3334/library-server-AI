<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { register } from '../api/auth'
import router from '../router'

const loading = ref(false)
const formRef = ref()
const form = reactive({ username: '', password: '', confirmPassword: '' })

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 32, message: '用户名长度 3-32', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 64, message: '密码长度 6-64', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (_, value, callback) => {
        if (value !== form.password) callback(new Error('两次密码不一致'))
        else callback()
      },
      trigger: 'blur',
    },
  ],
}

async function onSubmit() {
  await formRef.value?.validate()
  loading.value = true
  try {
    const res = await register({ username: form.username, password: form.password })
    if (res?.code !== 200) {
      ElMessage.error(res?.message || '注册失败')
      return
    }
    ElMessage.success('注册成功，请登录')
    router.push('/login')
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
        <p class="brand-desc">加入我们，开启您的<br>数字阅读之旅</p>
      </div>
      <div class="decor">
        <div class="circle c1"></div>
        <div class="circle c2"></div>
        <div class="circle c3"></div>
      </div>
      <div class="features">
        <div class="feat-item">
          <span class="feat-icon">🔍</span>
          <span>海量图书随心搜索</span>
        </div>
        <div class="feat-item">
          <span class="feat-icon">📖</span>
          <span>便捷在线借阅管理</span>
        </div>
        <div class="feat-item">
          <span class="feat-icon">🔔</span>
          <span>到期提醒智能服务</span>
        </div>
      </div>
    </div>

    <div class="right-panel">
      <div class="form-box">
        <div class="form-header">
          <h2>创建账号</h2>
          <p>填写以下信息完成注册</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large">
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名（3-32位）"
              :prefix-icon="User"
              autocomplete="username"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请设置密码（6位以上）"
              :prefix-icon="Lock"
              show-password
              autocomplete="new-password"
            />
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="请再次输入密码"
              :prefix-icon="Lock"
              show-password
              autocomplete="new-password"
              @keyup.enter="onSubmit"
            />
          </el-form-item>
          <el-button
            type="primary"
            :loading="loading"
            class="submit-btn"
            @click="onSubmit"
          >注 册</el-button>
        </el-form>

        <div class="form-footer">
          <span>已有账号？</span>
          <el-link type="primary" @click="router.push('/login')">立即登录</el-link>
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

.left-panel {
  width: 46%;
  background: linear-gradient(145deg, #0f172a 0%, #164e63 50%, #0891b2 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  padding: 48px;
}

.brand { text-align: center; z-index: 1; }
.brand-icon { font-size: 64px; margin-bottom: 16px; }
.brand-name { font-size: 42px; font-weight: 800; color: #fff; margin: 0 0 16px; letter-spacing: -0.5px; }
.brand-desc { font-size: 16px; color: rgba(255, 255, 255, 0.65); line-height: 1.7; margin: 0; }

.decor { position: absolute; inset: 0; pointer-events: none; }
.circle { position: absolute; border-radius: 50%; opacity: 0.08; background: #fff; }
.c1 { width: 360px; height: 360px; top: -120px; right: -100px; }
.c2 { width: 240px; height: 240px; bottom: -60px; left: -80px; }
.c3 { width: 160px; height: 160px; bottom: 120px; right: -40px; }

.features {
  display: flex;
  flex-direction: column;
  gap: 14px;
  margin-top: 52px;
  z-index: 1;
}

.feat-item {
  display: flex;
  align-items: center;
  gap: 12px;
  color: rgba(255, 255, 255, 0.75);
  font-size: 15px;
  background: rgba(255, 255, 255, 0.07);
  border-radius: 12px;
  padding: 12px 20px;
}

.feat-icon { font-size: 20px; }

.right-panel {
  flex: 1;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px;
}

.form-box { width: 100%; max-width: 380px; }

.form-header { margin-bottom: 32px; }
.form-header h2 { font-size: 28px; font-weight: 700; color: #0f172a; margin-bottom: 8px; }
.form-header p { color: #94a3b8; font-size: 14px; }

.submit-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 2px;
  border-radius: 10px;
  background: linear-gradient(135deg, #0891b2, #0369a1);
  border: none;
  margin-top: 8px;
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

