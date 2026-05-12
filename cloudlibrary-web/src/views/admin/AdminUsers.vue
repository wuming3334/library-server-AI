<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createUser, pageUsers, updateUserStatus } from '../../api/user'

const loading = ref(false)
const total = ref(0)
const users = ref([])
const dialogVisible = ref(false)
const createForm = reactive({ username: '', nickname: '' })
const query = reactive({ page: 1, size: 10, keyword: '' })

async function loadData() {
  loading.value = true
  try {
    const res = await pageUsers({ ...query })
    if (res?.code !== 200) return ElMessage.error(res?.message || '加载失败')
    users.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function onCreate() {
  const res = await createUser(createForm)
  if (res?.code !== 200) return ElMessage.error(res?.message || '创建失败')
  ElMessage.success('创建成功，默认密码为 123456')
  dialogVisible.value = false
  createForm.username = ''
  createForm.nickname = ''
  await loadData()
}

async function onToggleStatus(row) {
  const next = row.status === 0 ? 1 : 0
  const res = await updateUserStatus(row.userId, next)
  if (res?.code !== 200) return ElMessage.error(res?.message || '更新失败')
  ElMessage.success('状态已更新')
  await loadData()
}

onMounted(loadData)
</script>

<template>
  <div class="page">
    <el-card>
      <template #header>用户管理</template>
      <div class="toolbar">
        <el-button type="primary" @click="dialogVisible = true">新增用户</el-button>
        <el-input v-model="query.keyword" placeholder="搜索用户名" style="width: 240px">
          <template #append>
            <el-button @click="query.page = 1; loadData()">查询</el-button>
          </template>
        </el-input>
      </div>
      <el-table v-loading="loading" :data="users">
        <el-table-column prop="userId" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="role" label="角色" width="100" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'danger'">{{ row.status === 0 ? '正常' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" link :disabled="row.role === 'ADMIN'" @click="onToggleStatus(row)">
              {{ row.status === 0 ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination
          background
          layout="prev, pager, next, total"
          :current-page="query.page"
          :page-size="query.size"
          :total="total"
          @current-change="(p) => { query.page = p; loadData() }"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" title="新增普通用户" width="420px">
      <el-form label-width="90px">
        <el-form-item label="用户名"><el-input v-model="createForm.username" /></el-form-item>
        <el-form-item label="昵称"><el-input v-model="createForm.nickname" /></el-form-item>
      </el-form>
      <div class="tip">初始密码固定为 123456</div>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="onCreate">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page { }
.toolbar { display: flex; justify-content: space-between; margin-bottom: 12px; }
.pager { margin-top: 12px; display: flex; justify-content: flex-end; }
.tip { color: #e6a23c; font-size: 13px; margin-left: 8px; }
</style>

