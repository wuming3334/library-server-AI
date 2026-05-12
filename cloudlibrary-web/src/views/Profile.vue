<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { changePassword, getInfo } from '../api/auth'
import { updateMe } from '../api/user'
import { useUserStore } from '../store/user'

const store = useUserStore()

const profileLoading = ref(false)
const passwordLoading = ref(false)

const profileFormRef = ref()
const passwordFormRef = ref()

const profileForm = reactive({
  nickname: store.user?.nickname || '',
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmNewPassword: '',
})

const profileRules = {
  nickname: [{ max: 32, message: '昵称最多 32 字', trigger: 'blur' }],
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 64, message: '密码长度 6-64', trigger: 'blur' },
  ],
  confirmNewPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (_, value, callback) => {
        if (value !== passwordForm.newPassword) callback(new Error('两次密码不一致'))
        else callback()
      },
      trigger: 'blur',
    },
  ],
}

async function refreshInfo() {
  const res = await getInfo()
  if (res?.code === 200) {
    store.setAuth(store.token, res.data)
    profileForm.nickname = res.data?.nickname || ''
  }
}

onMounted(refreshInfo)

async function saveProfile() {
  await profileFormRef.value?.validate()
  profileLoading.value = true
  try {
    const res = await updateMe(profileForm)
    if (res?.code !== 200) {
      ElMessage.error(res?.message || '保存失败')
      return
    }
    store.setAuth(store.token, res.data)
    ElMessage.success('保存成功')
  } finally {
    profileLoading.value = false
  }
}

async function savePassword() {
  await passwordFormRef.value?.validate()
  passwordLoading.value = true
  try {
    const res = await changePassword({ oldPassword: passwordForm.oldPassword, newPassword: passwordForm.newPassword })
    if (res?.code !== 200) {
      ElMessage.error(res?.message || '修改失败')
      return
    }
    ElMessage.success('密码修改成功')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmNewPassword = ''
    await refreshInfo()
  } finally {
    passwordLoading.value = false
  }
}
</script>

<template>
  <div class="page">
    <el-card class="card">
      <template #header>个人资料</template>

      <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-position="top">
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-button type="primary" :loading="profileLoading" @click="saveProfile">保存昵称</el-button>
      </el-form>

      <el-divider />

      <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-position="top">
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmNewPassword">
          <el-input v-model="passwordForm.confirmNewPassword" type="password" show-password />
        </el-form-item>
        <el-button type="primary" :loading="passwordLoading" @click="savePassword">修改密码</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.page {
  padding: 32px 24px;
}
.card {
  max-width: 640px;
  margin: 0 auto;
}
</style>

