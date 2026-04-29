<template>
  <div class="news-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <span class="current">资讯</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">资讯</span>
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

    <div class="news-content">
      <a-spin :spinning="loading">
        <!-- 第一部分：资讯推介 -->
        <div v-if="featuredList.length > 0" class="news-section">
          <h2 class="section-title">资讯推介</h2>
          <div class="featured-box">
            <div class="featured-cover">
              <img v-if="activeFeatured?.coverUrl" :src="activeFeatured.coverUrl" :alt="activeFeatured.title" />
              <div v-else class="no-cover"><i class="fas fa-newspaper"></i></div>
            </div>
            <div class="featured-list">
              <div v-for="(item, idx) in featuredList.slice(0, 5)" :key="item.id" class="featured-item" :class="{ active: activeIndex === idx }" @mouseenter="activeIndex = idx" @click="goDetail(item.id)">
                <div class="featured-item-inner">
                  <div class="featured-item-title">{{ item.title }}</div>
                  <div class="featured-item-extra">
                    <p class="featured-item-summary">{{ item.summary }}</p>
                    <span class="featured-item-date">{{ formatDate(item.createTime) }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 第二部分：新闻动态 -->
        <div class="news-section">
          <h2 class="section-title">新闻动态</h2>
          <div class="section-more"><router-link to="/news/list/1">查看更多 &gt;</router-link></div>
          <div class="news-dynamic-box">
            <div class="dynamic-col">
              <h3 class="dynamic-sub-title">要闻</h3>
              <div v-for="item in importantNews" :key="item.id" class="dynamic-item" @click="goDetail(item.id)">
                <span class="dynamic-item-title">{{ item.title }}</span>
                <span class="dynamic-item-date">{{ formatDate(item.createTime) }}</span>
              </div>
              <div v-if="importantNews.length === 0" class="empty-hint">暂无要闻</div>
            </div>
            <div class="dynamic-col">
              <h3 class="dynamic-sub-title">地方新闻</h3>
              <div v-for="item in localNews" :key="item.id" class="dynamic-item" @click="goDetail(item.id)">
                <span class="dynamic-item-title">{{ item.title }}</span>
                <span class="dynamic-item-date">{{ formatDate(item.createTime) }}</span>
              </div>
              <div v-if="localNews.length === 0" class="empty-hint">暂无地方新闻</div>
            </div>
          </div>
        </div>

        <!-- 第三部分：专题报道 -->
        <div class="news-section">
          <h2 class="section-title">专题报道</h2>
          <div class="section-more"><router-link to="/news/list/2">查看更多 &gt;</router-link></div>
          <div class="special-carousel-wrap">
            <div class="carousel-arrow-btn left" @click="prevSpecial"><i class="fas fa-chevron-left"></i></div>
            <div class="special-carousel-viewport">
              <div class="special-carousel-track" :style="{ transform: `translateX(-${specialPage * 100}%)` }">
                <div v-for="item in specialNews" :key="item.id" class="special-card" @click="goDetail(item.id)">
                  <div class="special-card-cover">
                    <img v-if="item.coverUrl" :src="item.coverUrl" :alt="item.title" />
                    <div v-else class="no-cover-sm"><i class="fas fa-image"></i></div>
                  </div>
                  <div class="special-card-body">
                    <h4 class="special-card-title">{{ item.title }}</h4>
                    <span class="special-card-date">{{ formatDate(item.createTime) }}</span>
                  </div>
                </div>
              </div>
            </div>
            <div class="carousel-arrow-btn right" @click="nextSpecial"><i class="fas fa-chevron-right"></i></div>
          </div>
        </div>

        <!-- 第四部分：通知公告 -->
        <div class="news-section">
          <h2 class="section-title">通知公告</h2>
          <div class="section-more"><router-link to="/news/list/3">查看更多 &gt;</router-link></div>
          <div class="notice-list">
            <div v-for="item in noticeNews" :key="item.id" class="notice-item" @click="goDetail(item.id)">
              <h4 class="notice-title">{{ item.title }}</h4>
              <p class="notice-summary">{{ item.summary }}</p>
              <span class="notice-date">{{ formatDate(item.createTime) }}</span>
            </div>
            <div v-if="noticeNews.length === 0" class="empty-hint">暂无通知公告</div>
          </div>
        </div>
      </a-spin>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getFeaturedNews, getLatestByCategory } from '@/api/NewsApi'
import '@/styles/scroll-header.css'

const router = useRouter()
const loading = ref(false)
const activeIndex = ref(0)
const specialPage = ref(0)

const featuredList = ref([])
const importantNews = ref([])
const localNews = ref([])
const specialNews = ref([])
const noticeNews = ref([])

const activeFeatured = computed(() => featuredList.value[activeIndex.value] || null)
const specialTotalPages = computed(() => Math.max(1, Math.ceil(specialNews.value.length / 3)))

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  try { const d = new Date(dateStr); return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}` } catch { return '' }
}

const goDetail = (id) => { router.push(`/news/${id}`) }

const prevSpecial = () => { specialPage.value = (specialPage.value - 1 + specialTotalPages.value) % specialTotalPages.value }
const nextSpecial = () => { specialPage.value = (specialPage.value + 1) % specialTotalPages.value }

const fetchData = () => {
  loading.value = true
  let done = 0
  const check = () => { done++; if (done >= 5) loading.value = false }

  getFeaturedNews(5, { onSuccess: (data) => { featuredList.value = data || []; check() }, onError: check })
  getLatestByCategory({ category: 1, subCategory: 1, limit: 6 }, { onSuccess: (data) => { importantNews.value = data || []; check() }, onError: check })
  getLatestByCategory({ category: 1, subCategory: 2, limit: 6 }, { onSuccess: (data) => { localNews.value = data || []; check() }, onError: check })
  getLatestByCategory({ category: 2, limit: 9 }, { onSuccess: (data) => { specialNews.value = data || []; check() }, onError: check })
  getLatestByCategory({ category: 3, limit: 3 }, { onSuccess: (data) => { noticeNews.value = data || []; check() }, onError: check })
}

onMounted(() => { fetchData() })
</script>

<style scoped>
.news-page { min-height: 100vh; }
.news-content { max-width: 1200px; margin: 0 auto; padding: 0 40px 60px; }

/* 区块 */
.news-section { margin-bottom: 48px; }
.section-title { font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif; font-size: 22px; color: #2C2C2C; letter-spacing: 4px; margin: 0 0 20px; }
.section-more { text-align: right; margin-bottom: 16px; }
.section-more a { font-size: 13px; color: #8B1A1A; text-decoration: none; letter-spacing: 1px; }
.section-more a:hover { color: #D4282D; }
.empty-hint { text-align: center; color: #ccc; padding: 24px 0; font-size: 14px; }

/* 第一部分：资讯推介 */
/* 总高 = 1条active(108) + 4条normal(48) + 间距0 = 300px */
.featured-box { display: flex; gap: 0; height: 300px; border: 1px solid #e8e0d4; background: #fff; }
.featured-cover { flex: 1; min-width: 0; height: 100%; overflow: hidden; }
.featured-cover img { width: 100%; height: 100%; object-fit: cover; transition: opacity 0.3s; }
.no-cover { width: 100%; height: 100%; background: #faf8f3; display: flex; align-items: center; justify-content: center; color: #ddd; font-size: 48px; }
.featured-list { flex: 1; min-width: 0; display: flex; flex-direction: column; overflow: hidden; background: url('@/assets/abstract.jpg') center/cover no-repeat; }
.featured-item { height: 48px; padding: 0 24px; cursor: pointer; border-left: 3px solid transparent; display: flex; align-items: center; transition: height 0.3s ease, background 0.3s, border-color 0.3s; overflow: hidden; flex-shrink: 0; }
.featured-item.active { height: 108px; background: rgba(255,255,255,0.08); border-left-color: #c5a572; align-items: flex-start; padding-top: 12px; }
.featured-item-inner { min-width: 0; width: 100%; }
.featured-item-title { font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif; font-size: 14px; color: rgba(255,255,255,0.85); letter-spacing: 1px; line-height: 1.5; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.featured-item.active .featured-item-title { color: #fff; }
.featured-item-extra { max-height: 0; overflow: hidden; opacity: 0; transition: max-height 0.25s ease, opacity 0.25s ease; }
.featured-item.active .featured-item-extra { max-height: 60px; opacity: 1; margin-top: 4px; }
.featured-item-summary { font-size: 12px; color: rgba(255,255,255,0.6); line-height: 1.6; margin: 0 0 2px; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.featured-item-date { font-size: 12px; color: rgba(255,255,255,0.4); }

/* 第二部分：新闻动态 */
.news-dynamic-box { display: flex; gap: 24px; align-items: stretch; }
.dynamic-col { flex: 1; min-width: 0; background: url('@/assets/cardbg2.png') center/cover no-repeat; border: 1px solid #d3c8bc; padding: 20px 24px; }
.dynamic-sub-title { font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif; font-size: 16px; color: #fff; letter-spacing: 2px; margin: 0 0 16px; padding-bottom: 10px; border-bottom: 1px solid rgba(255,255,255,0.2); position: relative; }
.dynamic-sub-title::after { content: ''; position: absolute; bottom: -1px; left: 0; width: 40px; height: 2px; background: #D4282D; }
.dynamic-item { display: flex; justify-content: space-between; align-items: baseline; padding: 10px 0; border-bottom: 1px dashed rgba(255,255,255,0.15); cursor: pointer; transition: color 0.2s; }
.dynamic-item:hover .dynamic-item-title { color: #D4282D; }
.dynamic-item-title { flex: 1; font-size: 14px; color: #fff; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; margin-right: 12px; }
.dynamic-item-date { font-size: 12px; color: #fff; flex-shrink: 0; }

/* 第三部分：专题报道轮播 */
.special-carousel-wrap { display: flex; align-items: center; gap: 12px; }
.carousel-arrow-btn { width: 36px; height: 36px; border: 1px solid #e8e0d4; background: #fff; display: flex; align-items: center; justify-content: center; cursor: pointer; color: #8B1A1A; font-size: 14px; transition: all 0.2s; flex-shrink: 0; }
.carousel-arrow-btn:hover { background: #8B1A1A; color: #fff; border-color: #8B1A1A; }
.special-carousel-viewport { flex: 1; overflow: hidden; }
.special-carousel-track { display: flex; transition: transform 0.5s ease; }
.special-card { min-width: calc(100% / 3); max-width: calc(100% / 3); padding: 0 8px; box-sizing: border-box; cursor: pointer; }
.special-card-cover { height: 160px; overflow: hidden; border: 1px solid #e8e0d4; border-bottom: none; }
.special-card-cover img { width: 100%; height: 100%; object-fit: cover; transition: transform 0.3s; }
.special-card:hover .special-card-cover img { transform: scale(1.05); }
.no-cover-sm { width: 100%; height: 100%; background: #faf8f3; display: flex; align-items: center; justify-content: center; color: #ddd; font-size: 32px; }
.special-card-body { border: 1px solid #e8e0d4; border-top: none; padding: 12px 16px; background: #fff; }
.special-card-title { font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif; font-size: 14px; color: #2C2C2C; margin: 0 0 6px; line-height: 1.5; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.special-card:hover .special-card-title { color: #8B1A1A; }
.special-card-date { font-size: 12px; color: #bbb; }

/* 第四部分：通知公告 */
.notice-list { display: flex; flex-direction: column; gap: 16px; }
.notice-item { background: #fff; border: 1px solid #e8e0d4; padding: 20px 24px; cursor: pointer; transition: all 0.3s; }
.notice-item:hover { border-color: #D4282D; box-shadow: 0 4px 12px rgba(139,26,26,0.08); }
.notice-title { font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif; font-size: 16px; color: #2C2C2C; margin: 0 0 8px; letter-spacing: 1px; }
.notice-item:hover .notice-title { color: #8B1A1A; }
.notice-summary { font-size: 13px; color: #888; line-height: 1.8; margin: 0 0 6px; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.notice-date { font-size: 12px; color: #bbb; }

@media (max-width: 1024px) {
  .news-content { padding: 0 20px 40px; }
  .featured-box { flex-direction: column; height: auto; }
  .featured-cover { height: 200px; }
  .featured-item { height: auto; padding: 10px 24px; }
  .featured-item.active { height: auto; }
  .news-dynamic-box { flex-direction: column; }
}
@media (max-width: 768px) {
  .special-card { min-width: 100%; max-width: 100%; }
}
</style>
