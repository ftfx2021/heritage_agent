<template>
  <div class="news-list-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <router-link to="/news">资讯</router-link>
          <span class="separator">&gt;</span>
          <span class="current">{{ categoryName }}</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">{{ categoryName }}</span>
            <span class="deco deco-right"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
          </h1>
          <div class="title-divider">
            <img src="@/assets/icons/line-left.svg" class="divider-ornament" alt="" />
            <span class="divider-line"></span>
            <img src="@/assets/icons/line-right.svg" class="divider-ornament" alt="" />
          </div>
        </div>
      </div>
    </div>

    <div class="page-body">
      <!-- 子类筛选（仅新闻动态） -->
      <div v-if="categoryCode === 1" class="sub-filter">
        <button class="filter-tag" :class="{ active: !subCategory }" @click="subCategory = null; fetchList()">全部</button>
        <button class="filter-tag" :class="{ active: subCategory === 1 }" @click="subCategory = 1; fetchList()">要闻</button>
        <button class="filter-tag" :class="{ active: subCategory === 2 }" @click="subCategory = 2; fetchList()">地方新闻</button>
      </div>

      <a-spin :spinning="loading">
        <div class="news-grid">
          <div v-for="item in newsList" :key="item.id" class="news-card" @click="goDetail(item.id)">
            <div class="news-card-cover" v-if="item.coverUrl">
              <img :src="item.coverUrl" :alt="item.title" />
            </div>
            <div class="news-card-body">
              <span v-if="item.subCategoryDesc" class="news-badge">{{ item.subCategoryDesc }}</span>
              <h3 class="news-card-title">{{ item.title }}</h3>
              <p v-if="item.summary" class="news-card-summary">{{ item.summary }}</p>
              <div class="news-card-meta">
                <span v-if="item.source" class="meta-source">{{ item.source }}</span>
                <span class="meta-date">{{ formatDate(item.createTime) }}</span>
              </div>
            </div>
          </div>
        </div>

        <div v-if="!loading && newsList.length === 0" class="page-empty">
          <i class="fas fa-newspaper" style="font-size:48px;color:#ddd"></i>
          <p>暂无资讯数据</p>
        </div>

        <div v-if="total > pageSize" class="page-pagination">
          <a-pagination v-model:current="currentPage" :total="total" :page-size="pageSize" @change="fetchList" />
        </div>
      </a-spin>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getNewsByCategoryPage } from '@/api/NewsApi'
import '@/styles/scroll-header.css'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const newsList = ref([])
const currentPage = ref(1)
const pageSize = 12
const total = ref(0)
const subCategory = ref(null)

const categoryMap = { '1': '新闻动态', '2': '专题报道', '3': '通知公告' }
const categoryCode = computed(() => parseInt(route.params.category) || 1)
const categoryName = computed(() => categoryMap[String(categoryCode.value)] || '资讯')

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  try { const d = new Date(dateStr); return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}` } catch { return '' }
}

const goDetail = (id) => { router.push(`/news/${id}`) }

const fetchList = () => {
  loading.value = true
  getNewsByCategoryPage({
    current: currentPage.value, size: pageSize,
    category: categoryCode.value,
    subCategory: categoryCode.value === 1 ? subCategory.value : null
  }, {
    onSuccess: (data) => { newsList.value = data.records || []; total.value = data.total || 0; loading.value = false },
    onError: () => { loading.value = false }
  })
}

watch(() => route.params.category, () => { currentPage.value = 1; subCategory.value = null; fetchList() })
onMounted(() => { fetchList() })
</script>

<style scoped>
.news-list-page { min-height: 100vh; }
.sub-filter { display: flex; gap: 12px; margin-bottom: 24px; }

.news-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; }
.news-card { background: #fff; border: 1px solid #e8e0d4; cursor: pointer; transition: all 0.3s; overflow: hidden; position: relative; }
.news-card::before, .news-card::after { content: ''; position: absolute; width: calc(100% - 16px); height: calc(100% - 16px); pointer-events: none; transition: border-color 0.3s; }
.news-card::before { top: 4px; left: 4px; border-top: 1px solid #e8e0d4; border-left: 1px solid #e8e0d4; }
.news-card::after { bottom: 4px; right: 4px; border-bottom: 1px solid #e8e0d4; border-right: 1px solid #e8e0d4; }
.news-card:hover { border-color: #D4282D; box-shadow: 0 6px 24px rgba(139,26,26,0.1); transform: translateY(-2px); }
.news-card:hover::before, .news-card:hover::after { border-color: rgba(212,40,45,0.3); }

.news-card-cover { height: 160px; overflow: hidden; }
.news-card-cover img { width: 100%; height: 100%; object-fit: cover; transition: transform 0.3s; }
.news-card:hover .news-card-cover img { transform: scale(1.05); }

.news-badge { position: absolute; top: 0; left: 0; background: #D4282D; color: #fff; font-size: 12px; padding: 4px 14px; letter-spacing: 1px; z-index: 2; font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif; }
.news-card-body { padding: 16px 20px; }
.news-card-title { font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif; font-size: 15px; color: #2C2C2C; margin: 0 0 8px; letter-spacing: 1px; line-height: 1.5; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.news-card:hover .news-card-title { color: #8B1A1A; }
.news-card-summary { font-size: 12px; color: #999; line-height: 1.8; margin: 0 0 8px; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.news-card-meta { display: flex; justify-content: space-between; font-size: 12px; color: #bbb; }
.meta-source { color: #aaa; }

@media (max-width: 1024px) { .news-grid { grid-template-columns: repeat(2, 1fr); } }
@media (max-width: 768px) { .news-grid { grid-template-columns: 1fr; } }
</style>
