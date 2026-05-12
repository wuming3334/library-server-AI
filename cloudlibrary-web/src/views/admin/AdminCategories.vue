<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createCategory, deleteCategory, listCategories, updateCategory } from '../../api/category'

const loading = ref(false)
const list = ref([])
const dialogVisible = ref(false)
const editingId = ref(null)
const name = ref('')

async function loadData() {
  loading.value = true
  try {
    const res = await listCategories()
    if (res?.code === 200) list.value = res.data || []
  } finally {
    loading.value = false
  }
}

function onCreate() {
  editingId.value = null
  name.value = ''
  dialogVisible.value = true
}

function onEdit(row) {
  editingId.value = row.categoryId
  name.value = row.name
  dialogVisible.value = true
}

async function onSave() {
  const payload = { name: name.value }
  const res = editingId.value ? await updateCategory(editingId.value, payload) : await createCategory(payload)
  if (res?.code !== 200) return ElMessage.error(res?.message || '保存失败')
  ElMessage.success('保存成功')
  dialogVisible.value = false
  await loadData()
}

async function onDelete(row) {
  await ElMessageBox.confirm('确认删除该分类吗？', '提示', { type: 'warning' })
  const res = await deleteCategory(row.categoryId)
  if (res?.code !== 200) return ElMessage.error(res?.message || '删除失败')
  ElMessage.success('删除成功')
  await loadData()
}

onMounted(loadData)
</script>

<template>
  <div class="page">
    <el-card>
      <template #header>分类管理</template>
      <div class="toolbar">
        <el-button type="primary" @click="onCreate">新增分类</el-button>
      </div>
      <el-table v-loading="loading" :data="list">
        <el-table-column prop="categoryId" label="ID" width="100" />
        <el-table-column prop="name" label="分类名称" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button type="primary" link @click="onEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑分类' : '新增分类'" width="420px">
      <el-input v-model="name" placeholder="请输入分类名称" />
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="onSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page { }
.toolbar { margin-bottom: 12px; display: flex; justify-content: flex-end; }
</style>

