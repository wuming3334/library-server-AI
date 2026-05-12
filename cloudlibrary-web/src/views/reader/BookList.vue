<script setup>

import { onMounted, reactive, ref } from 'vue'

import { ElMessage } from 'element-plus'

import { Search, Reading, CollectionTag } from '@element-plus/icons-vue'

import { useUserStore } from '../../store/user'

import { useRouter } from 'vue-router'

import { listCategories } from '../../api/category'

import { pageBooks } from '../../api/book'

import { borrowBook } from '../../api/borrow'

import { resolveImageUrl } from '../../utils/url'



const store = useUserStore()

const router = useRouter()



const loading = ref(false)

const categories = ref([])

const total = ref(0)

const books = ref([])



const query = reactive({ page: 1, size: 12, keyword: '', categoryId: '' })



async function loadCategories() {

  const res = await listCategories()

  if (res?.code === 200) categories.value = res.data || []

}



async function loadBooks() {

  loading.value = true

  try {

    const res = await pageBooks({

      page: query.page,

      size: query.size,

      keyword: query.keyword || undefined,

      categoryId: query.categoryId || undefined,

    })

    if (res?.code !== 200) { ElMessage.error(res?.message || '加载失败'); return }

    books.value = res.data.list || []

    total.value = res.data.total || 0

  } finally {

    loading.value = false

  }

}



async function onBorrow(book) {

  const id = getBookId(book)

  if (!id) {

    ElMessage.error('图书ID缺失，无法借阅')

    return

  }

  const res = await borrowBook(id)

  if (res?.code !== 200) { ElMessage.error(res?.message || '借阅失败'); return }

  ElMessage.success('借阅成功')

  await loadBooks()

}



function canBorrow(book) {

  return Number(book.availableStock || 0) > 0 && book.status !== '2'

}



function statusInfo(status) {

  if (status === '0') return { label: '可借', type: 'success' }

  if (status === '1') return { label: '已借出', type: 'warning' }

  return { label: '下架', type: 'info' }

}



function getBookId(book) {

  return book?.bookId ?? book?.id ?? null

}



function goBookDetail(book) {

  const id = getBookId(book)

  if (!id) {

    ElMessage.error('图书ID缺失，无法查看详情')

    return

  }

  router.push(`/book/${id}`)

}



onMounted(async () => {

  await loadCategories()

  await loadBooks()

})

</script>



<template>

  <div class="page">

    <div class="hero-panel">

      <div>

        <div class="hero-kicker">CLOUD LIBRARY</div>

        <h1 class="hero-title">发现馆藏，按库存即时借阅</h1>

        <p class="hero-desc">

          当前列表基于后端真实馆藏与可借余量展示，支持分类筛选、快速查看详情和即时借阅。

        </p>

        <div class="admin-shortcut-row">

          <div class="admin-shortcut-card" @click="router.push('/admin/books')">

            <div class="admin-shortcut-badge">ADMIN</div>

            <div class="admin-shortcut-content">

              <div class="admin-shortcut-title">进入图书管理</div>

              <div class="admin-shortcut-desc">快速进入后台图书管理页，立即编辑、上架、调整库存。</div>

            </div>

            <el-button type="primary" size="small" class="admin-shortcut-btn">立即进入</el-button>

          </div>

        </div>

      </div>

      <div class="hero-stats">

        <div class="stat-card">

          <span class="stat-label">图书总量</span>

          <span class="stat-value">{{ total }}</span>

        </div>

        <div class="stat-card stat-card-accent">

          <span class="stat-label">浏览状态</span>

          <span class="stat-value">实时可借</span>

        </div>

      </div>

    </div>



    <div class="filter-bar">

      <el-input

        v-model="query.keyword"

        placeholder="搜索书名、作者或出版社…"

        :prefix-icon="Search"

        clearable

        style="width: 320px"

        @clear="query.page = 1; loadBooks()"

        @keyup.enter="query.page = 1; loadBooks()"

      />

      <el-select

        v-model="query.categoryId"

        placeholder="全部分类"

        clearable

        style="width: 160px"

        @change="query.page = 1; loadBooks()"

      >

        <el-option v-for="c in categories" :key="c.categoryId" :label="c.name" :value="c.categoryId" />

      </el-select>

      <el-button type="primary" :icon="Search" @click="query.page = 1; loadBooks()">搜索</el-button>

      <span class="result-hint">共 {{ total }} 本</span>

    </div>



    <div v-loading="loading" class="grid-wrap">

      <el-empty v-if="!loading && books.length === 0" description="暂无图书" style="padding: 80px 0" />

      <div v-else class="grid">

        <div v-for="b in books" :key="getBookId(b) || b.isbn || b.name" class="book-card" @click="goBookDetail(b)">

          <div class="cover">

            <el-image v-if="b.coverUrl" :src="resolveImageUrl(b.coverUrl)" fit="cover" class="cover-img" lazy />

            <div v-else class="cover-placeholder">

              <span style="font-size: 36px">📖</span>

            </div>

            <div class="recommend-badge" v-if="b.isRecommend === 1">推荐</div>

          </div>

          <div class="book-info">

            <div class="book-name" :title="b.name">{{ b.name }}</div>

            <div class="book-author">{{ b.author }}</div>

            <div class="book-publisher">{{ b.publisher }}</div>

            <div class="inventory-row">

              <span class="inventory-pill">

                <el-icon><CollectionTag /></el-icon>

                馆藏 {{ b.stock ?? 0 }}

              </span>

              <span class="inventory-pill inventory-pill-active">

                <el-icon><Reading /></el-icon>

                可借 {{ b.availableStock ?? 0 }}

              </span>

            </div>

            <div class="book-footer">

              <el-tag :type="statusInfo(b.status).type" size="small" effect="light">

                {{ statusInfo(b.status).label }}

              </el-tag>

              <el-button

                v-if="store.isUser"

                type="primary"

                size="small"

                :disabled="!canBorrow(b)"

                @click.stop="onBorrow(b)"

              >借阅</el-button>

              <el-button

                size="small"

                plain

                @click.stop="goBookDetail(b)"

              >详情</el-button>

            </div>

          </div>

        </div>

      </div>

    </div>



    <div class="pager-bar">

      <el-pagination

        background

        layout="prev, pager, next, total, jumper"

        :current-page="query.page"

        :page-size="query.size"

        :total="total"

        @current-change="(p) => { query.page = p; loadBooks() }"

      />

    </div>

  </div>

</template>



<style scoped>

.page {

  padding: 24px;

  display: flex;

  flex-direction: column;

  min-height: 100%;

}



.hero-panel {

  display: flex;

  justify-content: space-between;

  gap: 20px;

  padding: 28px 30px;

  margin-bottom: 20px;

  border-radius: 20px;

  background: linear-gradient(135deg, #0f172a, #1d4ed8 65%, #38bdf8);

  color: #fff;

  box-shadow: 0 18px 48px rgba(37, 99, 235, 0.18);

}



.hero-kicker {

  font-size: 12px;

  letter-spacing: 1.6px;

  opacity: 0.75;

  margin-bottom: 10px;

}



.hero-title {

  font-size: 30px;

  line-height: 1.2;

  margin: 0 0 10px;

}



.hero-desc {

  max-width: 620px;

  color: rgba(255, 255, 255, 0.82);

  line-height: 1.7;

}



.admin-shortcut-row {

  margin-top: 20px;

}



.admin-shortcut-card {

  display: flex;

  align-items: center;

  gap: 16px;

  max-width: 720px;

  padding: 16px 18px;

  border-radius: 18px;

  background: rgba(255, 255, 255, 0.14);

  border: 1px solid rgba(255, 255, 255, 0.16);

  cursor: pointer;

  transition: transform 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;

}



.admin-shortcut-card:hover {

  transform: translateY(-2px);

  background: rgba(255, 255, 255, 0.18);

  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.18);

}



.admin-shortcut-badge {

  flex-shrink: 0;

  width: 58px;

  height: 58px;

  border-radius: 16px;

  background: linear-gradient(135deg, #f97316, #ef4444);

  display: flex;

  align-items: center;

  justify-content: center;

  font-size: 12px;

  font-weight: 800;

  letter-spacing: 1px;

}



.admin-shortcut-content {

  flex: 1;

  min-width: 0;

}



.admin-shortcut-title {

  font-size: 17px;

  font-weight: 800;

  color: #fff;

  margin-bottom: 4px;

}



.admin-shortcut-desc {

  color: rgba(255, 255, 255, 0.76);

  font-size: 13px;

  line-height: 1.6;

}



.admin-shortcut-btn {

  flex-shrink: 0;

}



.hero-stats {

  display: flex;

  gap: 14px;

  align-items: stretch;

}



.stat-card {

  min-width: 140px;

  padding: 18px 20px;

  border-radius: 16px;

  background: rgba(255, 255, 255, 0.12);

  backdrop-filter: blur(8px);

  display: flex;

  flex-direction: column;

  justify-content: space-between;

}



.stat-card-accent {

  background: rgba(15, 23, 42, 0.28);

}



.stat-label {

  font-size: 12px;

  color: rgba(255, 255, 255, 0.7);

}



.stat-value {

  margin-top: 16px;

  font-size: 24px;

  font-weight: 800;

}



.filter-bar {

  display: flex;

  align-items: center;

  gap: 12px;

  background: #fff;

  border-radius: 12px;

  padding: 16px 20px;

  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);

  margin-bottom: 20px;

  flex-wrap: wrap;

}



.result-hint {

  color: #94a3b8;

  font-size: 13px;

  margin-left: auto;

}



.grid-wrap {

  flex: 1;

}



.grid {

  display: grid;

  grid-template-columns: repeat(auto-fill, minmax(195px, 1fr));

  gap: 18px;

}



.book-card {

  background: #fff;

  border-radius: 14px;

  overflow: hidden;

  cursor: pointer;

  transition: all 0.22s;

  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

  border: 1px solid #f1f5f9;

}



.book-card:hover {

  transform: translateY(-4px);

  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);

  border-color: #bfdbfe;

}



.cover {

  position: relative;

  height: 180px;

  overflow: hidden;

  background: #f8fafc;

}



.cover-img {

  width: 100%;

  height: 100%;

  display: block;

}



.cover-placeholder {

  width: 100%;

  height: 100%;

  display: flex;

  align-items: center;

  justify-content: center;

  background: linear-gradient(135deg, #f1f5f9, #e2e8f0);

  color: #94a3b8;

}



.recommend-badge {

  position: absolute;

  top: 10px;

  right: 10px;

  background: linear-gradient(135deg, #f59e0b, #ef4444);

  color: #fff;

  font-size: 11px;

  font-weight: 600;

  padding: 3px 8px;

  border-radius: 10px;

}



.book-info {

  padding: 12px 14px 14px;

}



.book-name {

  font-size: 14px;

  font-weight: 700;

  color: #1e293b;

  overflow: hidden;

  text-overflow: ellipsis;

  white-space: nowrap;

  margin-bottom: 4px;

}



.book-author {

  font-size: 12px;

  color: #475569;

  overflow: hidden;

  text-overflow: ellipsis;

  white-space: nowrap;

}



.book-publisher {

  font-size: 11px;

  color: #94a3b8;

  overflow: hidden;

  text-overflow: ellipsis;

  white-space: nowrap;

  margin-top: 2px;

  margin-bottom: 10px;

}



.inventory-row {

  display: flex;

  gap: 8px;

  flex-wrap: wrap;

  margin-bottom: 12px;

}



.inventory-pill {

  display: inline-flex;

  align-items: center;

  gap: 4px;

  padding: 5px 8px;

  border-radius: 999px;

  background: #f8fafc;

  color: #475569;

  font-size: 11px;

  border: 1px solid #e2e8f0;

}



.inventory-pill-active {

  background: #eff6ff;

  color: #2563eb;

  border-color: #bfdbfe;

}



.book-footer {

  display: flex;

  align-items: center;

  gap: 6px;

  flex-wrap: wrap;

}



.pager-bar {

  display: flex;

  justify-content: center;

  padding: 20px 0 4px;

}



@media (max-width: 960px) {

  .hero-panel {

    flex-direction: column;

  }



  .hero-stats {

    width: 100%;

  }



  .admin-shortcut-card {

    flex-direction: column;

    align-items: flex-start;

  }

}

</style>



