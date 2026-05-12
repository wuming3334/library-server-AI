<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { allRecords, forceReturnRecord } from '../../api/borrow'

const loading = ref(false)
const total = ref(0)
const records = ref([])
const query = reactive({
  page: 1,
  size: 10,
  username: '',
  status: '',
})

function statusText(status) {
  if (status === '0') return '借阅中'
  if (status === '1') return '已归还'
  return '逾期'
}

async function loadData() {
  loading.value = true
  try {
    const res = await allRecords({
      page: query.page,
      size: query.size,
      username: query.username || undefined,
      status: query.status || undefined,
    })
    if (res?.code !== 200) return ElMessage.error(res?.message || '加载失败')
    records.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function onForceReturn(row) {
  const res = await forceReturnRecord(row.recordId)
  if (res?.code !== 200) return ElMessage.error(res?.message || '操作失败')
  ElMessage.success('标记归还成功')
  await loadData()
}

onMounted(loadData)
</script>

<template>
  <div class="page">
    <el-card>
      <template #header>借阅记录管理</template>
      <div class="toolbar">
        <el-input v-model="query.username" placeholder="按用户名筛选" style="width: 220px" />
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px">
          <el-option label="借阅中" value="0" />
          <el-option label="已归还" value="1" />
        </el-select>
        <el-button type="primary" @click="query.page = 1; loadData()">查询</el-button>
      </div>
      <el-table v-loading="loading" :data="records">
        <el-table-column prop="recordId" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="bookName" label="书名" />
        <el-table-column prop="borrowTime" label="借阅时间" width="180" />
        <el-table-column prop="dueTime" label="应还时间" width="180" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === '2' ? 'danger' : (row.status === '1' ? 'info' : 'success')">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" link :disabled="row.status !== '0'" @click="onForceReturn(row)">强制归还</el-button>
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
  </div>
</template>

<style scoped>
.page { }
.toolbar { display: flex; gap: 10px; margin-bottom: 12px; }
.pager { margin-top: 12px; display: flex; justify-content: flex-end; }
</style>

