<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Reading } from '@element-plus/icons-vue'
import { getBook } from '../../api/book'
import { borrowBook } from '../../api/borrow'
import { listCategories } from '../../api/category'
import { useUserStore } from '../../store/user'
import { resolveImageUrl } from '../../utils/url'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const loading = ref(false)
const borrowLoading = ref(false)
const book = ref(null)
const categoryMap = ref({})

async function loadCategories() {
  const res = await listCategories()
  if (res?.code === 200) {
    categoryMap.value = (res.data || []).reduce((acc, c) => {
      acc[c.categoryId] = c.name
      return acc
    }, {})
  }
}

async function loadDetail() {
  loading.value = true
  try {
    const res = await getBook(route.params.id)
    if (res?.code !== 200) { ElMessage.error(res?.message || '加载失败'); return }
    book.value = res.data
  } finally {
    loading.value = false
  }
}

async function onBorrow() {
  if (!book.value) return
  const bookId = book.value.bookId ?? book.value.id
  if (!bookId) {
    ElMessage.error('图书ID缺失，无法借阅')
    return
  }
  borrowLoading.value = true
  try {
    const res = await borrowBook(bookId)
    if (res?.code !== 200) { ElMessage.error(res?.message || '借阅失败'); return }
    ElMessage.success('借阅成功！')
    await loadDetail()
  } finally {
    borrowLoading.value = false
  }
}

function canBorrow(book) {
  return Number(book?.availableStock || 0) > 0 && book?.status !== '2'
}

function statusInfo(status) {
  if (status === '0') return { label: '可借阅', type: 'success' }
  if (status === '1') return { label: '已借出', type: 'warning' }
  return { label: '已下架', type: 'info' }
}

onMounted(async () => {
  await Promise.all([loadCategories(), loadDetail()])
})
</script>

<template>
  <div class="page">
    <div class="back-bar">
      <el-button :icon="ArrowLeft" link @click="router.back()">返回图书列表</el-button>
    </div>

    <div v-loading="loading" class="detail-wrap">
      <div v-if="book" class="detail-card">
        <div class="cover-col">
          <div class="cover-frame">
            <el-image
              v-if="book.coverUrl"
              :src="resolveImageUrl(book.coverUrl)"
              fit="cover"
              class="cover-img"
            />
            <div v-else class="cover-placeholder">
              <span style="font-size: 64px">📚</span>
              <span style="color: #94a3b8; font-size: 13px; margin-top: 10px">暂无封面</span>
            </div>
          </div>

          <el-tag
            :type="statusInfo(book.status).type"
            size="large"
            effect="plain"
            class="status-tag"
          >{{ statusInfo(book.status).label }}</el-tag>

          <el-button
            v-if="store.isUser"
            type="primary"
            size="large"
            class="borrow-btn"
            :loading="borrowLoading"
            :disabled="!canBorrow(book)"
            :icon="Reading"
            @click="onBorrow"
          >立即借阅</el-button>

          <div v-if="book.isRecommend === 1" class="recommend-tag">
            ⭐ 编辑推荐
          </div>
        </div>

        <div class="info-col">
          <h1 class="book-title">{{ book.name }}</h1>
          <div class="book-author-line">{{ book.author }}</div>

          <div class="stock-summary">
            <div class="stock-card">
              <span class="stock-label">馆藏总量</span>
              <span class="stock-value">{{ book.stock ?? 0 }}</span>
            </div>
            <div class="stock-card stock-card-active">
              <span class="stock-label">当前可借</span>
              <span class="stock-value">{{ book.availableStock ?? 0 }}</span>
            </div>
            <div class="stock-card stock-card-rule">
              <span class="stock-label">借阅规则</span>
              <span class="stock-text">每人最多 3 本 / 借期 30 天</span>
            </div>
          </div>

          <el-divider style="margin: 20px 0" />

          <div class="meta-grid">
            <div class="meta-item">
              <span class="meta-label">出版社</span>
              <span class="meta-value">{{ book.publisher || '—' }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">ISBN</span>
              <span class="meta-value">{{ book.isbn || '—' }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">定价</span>
              <span class="meta-value price">¥ {{ book.price ?? '—' }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">所属分类</span>
              <span class="meta-value">{{ categoryMap[book.categoryId] || '未分类' }}</span>
            </div>
          </div>

          <el-divider style="margin: 20px 0" />

          <div class="desc-section">
            <div class="desc-title">内容简介</div>
            <p class="desc-text">{{ book.description || '暂无简介' }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page {
  padding: 24px;
  min-height: 100%;
}

.back-bar {
  margin-bottom: 16px;
}

.detail-wrap {
  min-height: 300px;
}

.detail-card {
  display: flex;
  gap: 40px;
  background: #fff;
  border-radius: 16px;
  padding: 36px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.07);
}

/* Cover column */
.cover-col {
  flex-shrink: 0;
  width: 240px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.cover-frame {
  width: 220px;
  height: 300px;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.cover-img {
  width: 100%;
  height: 100%;
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #f1f5f9, #e2e8f0);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.status-tag {
  width: 100%;
  text-align: center;
  justify-content: center;
  font-size: 14px;
  padding: 10px;
}

.borrow-btn {
  width: 100%;
  height: 46px;
  font-size: 15px;
  font-weight: 600;
  border-radius: 10px;
}

.recommend-tag {
  background: linear-gradient(135deg, #fef3c7, #fde68a);
  color: #92400e;
  font-size: 12px;
  font-weight: 600;
  padding: 6px 14px;
  border-radius: 20px;
  width: 100%;
  text-align: center;
}

/* Info column */
.info-col {
  flex: 1;
  min-width: 0;
}

.book-title {
  font-size: 28px;
  font-weight: 800;
  color: #0f172a;
  line-height: 1.3;
  margin-bottom: 10px;
}

.book-author-line {
  font-size: 16px;
  color: #64748b;
  font-weight: 500;
}

.stock-summary {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-top: 22px;
}

.stock-card {
  padding: 16px 18px;
  border-radius: 14px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.stock-card-active {
  background: linear-gradient(135deg, #eff6ff, #dbeafe);
  border-color: #bfdbfe;
}

.stock-card-rule {
  background: linear-gradient(135deg, #f8fafc, #f1f5f9);
}

.stock-label {
  font-size: 12px;
  color: #94a3b8;
}

.stock-value {
  font-size: 24px;
  font-weight: 800;
  color: #0f172a;
}

.stock-text {
  font-size: 14px;
  font-weight: 600;
  color: #334155;
}

.meta-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.meta-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  background: #f8fafc;
  border-radius: 10px;
  padding: 12px 16px;
}

.meta-label {
  font-size: 12px;
  color: #94a3b8;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.meta-value {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
}

.meta-value.price {
  color: #dc2626;
  font-size: 18px;
}

.desc-title {
  font-size: 15px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 12px;
}

.desc-text {
  font-size: 14px;
  color: #475569;
  line-height: 1.9;
  white-space: pre-line;
}

@media (max-width: 960px) {
  .detail-card {
    flex-direction: column;
  }

  .stock-summary {
    grid-template-columns: 1fr;
  }
}
</style>

