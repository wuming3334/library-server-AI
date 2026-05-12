<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Edit, Delete } from '@element-plus/icons-vue'
import { createBook, deleteBook, pageBooks, updateBook, uploadBookCover } from '../../api/book'
import { listCategories } from '../../api/category'
import { resolveImageUrl } from '../../utils/url'

const loading = ref(false)
const saving = ref(false)
const total = ref(0)
const books = ref([])
const categories = ref([])
const dialogVisible = ref(false)
const editingId = ref(null)
const formRef = ref()

const query = reactive({ page: 1, size: 10, keyword: '' })

// BookSaveDTO 允许的字段（与后端一一对齐）
const SAVE_FIELDS = [
  'name', 'author', 'publisher', 'isbn',
  'categoryId', 'price', 'description', 'coverUrl',
  'status', 'stock', 'availableStock', 'isRecommend',
]

function emptyForm() {
  return {
    name: '', author: '', publisher: '', isbn: '',
    categoryId: null, price: null, description: '', coverUrl: '',
    status: '0', stock: 1, availableStock: 1, isRecommend: 0,
  }
}

const form = reactive(emptyForm())

const rules = {
  name: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  author: [{ required: true, message: '请输入作者', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  stock: [{ required: true, message: '请输入馆藏数量', trigger: 'change' }],
  availableStock: [{ required: true, message: '请输入可借数量', trigger: 'change' }],
}

const categoryMap = computed(() =>
  categories.value.reduce((acc, c) => (acc[c.categoryId] = c.name, acc), {}),
)

async function loadData() {
  loading.value = true
  try {
    const [bookRes, catRes] = await Promise.all([
      pageBooks({ ...query }),
      listCategories(),
    ])
    if (bookRes?.code === 200) {
      books.value = bookRes.data.list || []
      total.value = bookRes.data.total || 0
    }
    if (catRes?.code === 200) categories.value = catRes.data || []
  } finally {
    loading.value = false
  }
}

function onCreate() {
  editingId.value = null
  Object.assign(form, emptyForm())
  dialogVisible.value = true
}

function onEdit(row) {
  editingId.value = row.bookId
  // 仅复制 BookSaveDTO 允许字段，避免把 bookId/deleted/createdAt/updatedAt 等回传后端
  const next = emptyForm()
  for (const k of SAVE_FIELDS) if (row[k] !== undefined && row[k] !== null) next[k] = row[k]
  Object.assign(form, next)
  dialogVisible.value = true
}

async function onSave() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }
  // 构造干净 payload
  const payload = {}
  for (const k of SAVE_FIELDS) payload[k] = form[k]
  payload.price = payload.price === '' || payload.price == null ? null : Number(payload.price)
  payload.stock = Number(payload.stock || 0)
  payload.availableStock = Number(payload.availableStock || 0)
  payload.isRecommend = payload.isRecommend ? 1 : 0

  saving.value = true
  try {
    const res = editingId.value
      ? await updateBook(editingId.value, payload)
      : await createBook(payload)
    if (res?.code !== 200) {
      ElMessage.error(res?.message || '保存失败')
      console.warn('[AdminBooks] save failed:', res, 'payload:', payload)
      return
    }
    ElMessage.success(editingId.value ? '修改成功' : '新增成功')
    dialogVisible.value = false
    await loadData()
  } catch (e) {
    console.error('[AdminBooks] save error:', e)
  } finally {
    saving.value = false
  }
}

async function onDelete(row) {
  try {
    await ElMessageBox.confirm(`确认删除《${row.name}》吗？`, '删除确认', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      confirmButtonClass: 'el-button--danger',
    })
  } catch {
    return
  }
  const res = await deleteBook(row.bookId)
  if (res?.code !== 200) return ElMessage.error(res?.message || '删除失败')
  ElMessage.success('删除成功')
  await loadData()
}

async function onUploadChange(file) {
  if (!file?.raw) return
  const res = await uploadBookCover(file.raw)
  if (res?.code !== 200) return ElMessage.error(res?.message || '上传失败')
  form.coverUrl = res.data
  ElMessage.success('封面上传成功')
}

function statusInfo(status) {
  if (status === '0') return { label: '可借', type: 'success' }
  if (status === '1') return { label: '已借出', type: 'warning' }
  return { label: '下架', type: 'info' }
}

onMounted(loadData)
</script>

<template>
  <div class="page">
    <el-card shadow="never" class="card">
      <div class="toolbar">
        <div class="left">
          <el-button type="primary" :icon="Plus" @click="onCreate">新增图书</el-button>
          <span class="hint">共 {{ total }} 本</span>
        </div>
        <el-input
          v-model="query.keyword"
          placeholder="搜索书名 / 作者 / 出版社"
          :prefix-icon="Search"
          clearable
          style="width: 280px"
          @keyup.enter="query.page = 1; loadData()"
          @clear="query.page = 1; loadData()"
        />
      </div>

      <el-table v-loading="loading" :data="books" stripe style="width: 100%">
        <el-table-column prop="bookId" label="ID" width="70" align="center" />
        <el-table-column label="封面" width="80" align="center">
          <template #default="{ row }">
            <el-image
              v-if="row.coverUrl"
              :src="resolveImageUrl(row.coverUrl)"
              fit="cover"
              style="width: 44px; height: 56px; border-radius: 4px"
            />
            <span v-else class="no-cover">📖</span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="书名" min-width="160" show-overflow-tooltip />
        <el-table-column prop="author" label="作者" width="120" show-overflow-tooltip />
        <el-table-column label="价格" width="90" align="right">
          <template #default="{ row }">¥ {{ row.price ?? '—' }}</template>
        </el-table-column>
        <el-table-column label="馆藏" width="80" align="center">
          <template #default="{ row }">{{ row.stock ?? 0 }}</template>
        </el-table-column>
        <el-table-column label="可借" width="80" align="center">
          <template #default="{ row }">
            <span :class="['stock-text', Number(row.availableStock || 0) > 0 ? 'stock-text-ok' : 'stock-text-empty']">
              {{ row.availableStock ?? 0 }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusInfo(row.status).type" size="small">
              {{ statusInfo(row.status).label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="推荐" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.isRecommend === 1" type="danger" size="small" effect="light">推荐</el-tag>
            <span v-else style="color: #cbd5e1">—</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link :icon="Edit" @click="onEdit(row)">编辑</el-button>
            <el-button type="danger" link :icon="Delete" @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          background
          layout="prev, pager, next, total, jumper"
          :current-page="query.page"
          :page-size="query.size"
          :total="total"
          @current-change="(p) => { query.page = p; loadData() }"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑图书' : '新增图书'"
      width="720px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="书名" prop="name">
              <el-input v-model="form.name" placeholder="请输入书名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="作者" prop="author">
              <el-input v-model="form.author" placeholder="请输入作者" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出版社">
              <el-input v-model="form.publisher" placeholder="请输入出版社" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="ISBN">
              <el-input v-model="form.isbn" placeholder="请输入 ISBN" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择" style="width: 100%">
                <el-option
                  v-for="c in categories"
                  :key="c.categoryId"
                  :label="c.name"
                  :value="c.categoryId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="价格">
              <el-input-number
                v-model="form.price"
                :min="0"
                :precision="2"
                :step="0.1"
                style="width: 100%"
                controls-position="right"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-select v-model="form.status" style="width: 100%">
                <el-option label="可借" value="0" />
                <el-option label="已借出" value="1" />
                <el-option label="下架" value="2" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="推荐">
              <el-switch v-model="form.isRecommend" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="馆藏数量" prop="stock">
              <el-input-number
                v-model="form.stock"
                :min="0"
                :step="1"
                step-strictly
                style="width: 100%"
                controls-position="right"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="可借数量" prop="availableStock">
              <el-input-number
                v-model="form.availableStock"
                :min="0"
                :max="Number(form.stock || 0)"
                :step="1"
                step-strictly
                style="width: 100%"
                controls-position="right"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="封面">
              <div class="cover-upload">
                <el-upload
                  :auto-upload="false"
                  :show-file-list="false"
                  accept="image/*"
                  :on-change="onUploadChange"
                >
                  <el-button>选择图片上传</el-button>
                </el-upload>
                <el-image
                  v-if="form.coverUrl"
                  :src="resolveImageUrl(form.coverUrl)"
                  fit="cover"
                  style="width: 60px; height: 76px; border-radius: 6px; margin-left: 14px"
                />
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="简介">
              <el-input
                v-model="form.description"
                type="textarea"
                :rows="3"
                placeholder="选填"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="onSave">
          {{ editingId ? '保存修改' : '确认新增' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page { }
.card { border-radius: 12px; }
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.toolbar .left { display: flex; align-items: center; gap: 14px; }
.hint { color: #94a3b8; font-size: 13px; }
.pager { margin-top: 16px; display: flex; justify-content: flex-end; }
.no-cover {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 44px; height: 56px;
  background: #f1f5f9;
  border-radius: 4px;
  font-size: 22px;
}
.cover-upload { display: flex; align-items: center; }
.stock-text { font-weight: 700; }
.stock-text-ok { color: #16a34a; }
.stock-text-empty { color: #dc2626; }
</style>

