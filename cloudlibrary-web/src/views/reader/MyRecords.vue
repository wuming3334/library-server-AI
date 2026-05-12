<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { myRecords, returnRecord } from '../../api/borrow'

const loading = ref(false)
const total = ref(0)
const records = ref([])
const query = reactive({
  page: 1,
  size: 10,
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
    const res = await myRecords({
      page: query.page,
      size: query.size,
      status: query.status || undefined,
    })
    if (res?.code !== 200) {
      ElMessage.error(res?.message || '加载失败')
      return
    }
    records.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function onReturn(row) {
  await ElMessageBox.confirm('确认归还这本图书吗？', '提示', { type: 'warning' })
  const res = await returnRecord(row.recordId)
  if (res?.code !== 200) {
    ElMessage.error(res?.message || '归还失败')
    return
  }
  ElMessage.success('归还成功')
  await loadData()
}

onMounted(loadData)
</script>

<template>
  <div class="page">
    <el-card>
      <template #header>我的借阅</template>
      <div class="toolbar">
        <el-select v-model="query.status" placeholder="状态筛选" clearable @change="query.page = 1; loadData()">
          <el-option label="借阅中" value="0" />
          <el-option label="已归还" value="1" />
        </el-select>
      </div>
      <el-table v-loading="loading" :data="records">
        <el-table-column prop="recordId" label="ID" width="80" />
        <el-table-column prop="bookName" label="书名" />
        <el-table-column prop="borrowTime" label="借阅时间" width="180" />
        <el-table-column prop="dueTime" label="应还时间" width="180" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.status === '2' ? 'danger' : (row.status === '1' ? 'info' : 'success')">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" link :disabled="row.status !== '0'" @click="onReturn(row)">归还</el-button>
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
.page { padding: 24px; }
.toolbar { margin-bottom: 14px; display: flex; justify-content: flex-end; }
.pager { margin-top: 14px; display: flex; justify-content: flex-end; }
</style>

