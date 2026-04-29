<template>
  <div class="china-unesco-page">
    <!-- 顶部Banner -->
    <div class="hero-banner">
      <div class="hero-overlay"></div>
      <div class="hero-content">
        <div class="page-breadcrumb hero-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <router-link to="/unesco-registry">名录</router-link>
          <span class="separator">&gt;</span>
          <span class="current">中国入选联合国教科文组织非物质文化遗产名录（名册）项目</span>
        </div>
        <h1 class="hero-title">中国入选联合国教科文组织非物质文化遗产<br/>名录（名册）项目</h1>
        <!-- 介绍卡片 -->
        <div class="intro-card">
          <p>2003年10月17日，联合国教科文组织第32届大会通过了《保护非物质文化遗产公约》。中国于2004年12月加入《公约》，是最早加入的国家之一。截至目前，中国共有43个项目列入联合国教科文组织非物质文化遗产名录（名册），总数位居世界第一。其中，人类非物质文化遗产代表作名录35项，急需保护的非物质文化遗产名录7项，优秀实践名册1项。这些项目涵盖了传统音乐、传统戏剧、传统技艺、民俗等多个领域，充分展现了中华文化的博大精深和丰富多彩。</p>
          <div class="intro-link">
            <router-link to="/unesco-registry">
              <i class="fas fa-pen"></i> 查看全部名录 <i class="fas fa-chart-bar"></i>
            </router-link>
          </div>
        </div>
      </div>
    </div>

    <!-- 年份时间轴 -->
    <div class="timeline-section" v-if="yearList.length > 0">
      <button class="timeline-arrow" @click="scrollTimeline(-1)"><i class="fas fa-chevron-left"></i></button>
      <div class="timeline-track" ref="timelineRef">
        <div class="timeline-inner">
          <div v-for="y in yearList" :key="y" class="tl-item" :class="{ active: activeYear === y }" @click="scrollToYear(y)">
            <div class="tl-bar"></div>
            <span class="tl-year">{{ y }}</span>
          </div>
        </div>
      </div>
      <button class="timeline-arrow" @click="scrollTimeline(1)"><i class="fas fa-chevron-right"></i></button>
    </div>

    <!-- 入选历程 -->
    <div class="history-section">
      <div class="history-label">
        <span class="label-deco">❖</span>
        <span class="label-text">入选历程</span>
        <span class="label-deco">❖</span>
      </div>

      <div v-if="loading" class="loading-wrap"><a-spin size="large" /></div>

      <div v-for="year in yearList" :key="year" :ref="el => yearRefs[year] = el" class="year-group">
        <div class="year-number">{{ year }}</div>
        <div class="year-cards">
          <div v-for="item in (groupedItems[year] || [])" :key="item.id" class="year-card" @click="goToDetail(item.id)">
            <div class="yc-cover">
              <img v-if="item.coverUrl" :src="item.coverUrl" :alt="item.name" />
              <div v-else class="yc-placeholder"><i class="fas fa-image"></i></div>
            </div>
            <div class="yc-name">{{ item.name }}</div>
          </div>
        </div>
      </div>

      <div v-if="!loading && yearList.length === 0" class="page-empty">
        <p>暂无中国入选项目数据</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { getChinaRegistry } from '@/api/UnescoRegistryApi'
import '@/styles/scroll-header.css'

const router = useRouter()
const loading = ref(false)
const yearList = ref([])
const groupedItems = ref({})
const totalCount = ref(0)
const activeYear = ref(null)
const timelineRef = ref(null)
const yearRefs = ref({})

const fetchData = () => {
  loading.value = true
  getChinaRegistry({
    onSuccess: (res) => {
      yearList.value = res.years || []
      groupedItems.value = res.items || {}
      totalCount.value = res.total || 0
      loading.value = false
      if (yearList.value.length > 0) activeYear.value = yearList.value[0]
    },
    onError: () => { loading.value = false }
  })
}

const scrollToYear = (year) => {
  activeYear.value = year
  nextTick(() => {
    const el = yearRefs.value[year]
    if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' })
  })
}

const scrollTimeline = (dir) => {
  if (timelineRef.value) timelineRef.value.scrollBy({ left: dir * 200, behavior: 'smooth' })
}

const goToDetail = (id) => { router.push(`/unesco-registry/${id}`) }

onMounted(() => fetchData())
</script>

<style scoped>
.china-unesco-page { min-height: 100vh; background: #f5f3ef; }

/* Banner */
.hero-banner {
  position: relative; min-height: 520px; overflow: hidden;
  background: url('@/assets/cardbg3.png') center/cover no-repeat;
  display: flex; align-items: center; justify-content: center;
}
.hero-overlay {
  position: absolute; inset: 0;
  background: linear-gradient(180deg, rgba(0,0,0,0.3) 0%, rgba(0,0,0,0.15) 100%);
}
.hero-content {
  position: relative; z-index: 1; max-width: 900px; width: 100%;
  padding: 40px 40px 48px; text-align: center;
}
.hero-breadcrumb {
  text-align: left; margin-bottom: 24px;
}
.hero-breadcrumb a, .hero-breadcrumb .separator { color: rgba(255,255,255,0.6); }
.hero-breadcrumb .current { color: rgba(255,255,255,0.9); }
.hero-title {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 28px; color: #fff; letter-spacing: 6px; line-height: 1.6;
  margin: 0 0 32px;
}
.intro-card {
  background: rgba(180, 160, 140, 0.55); backdrop-filter: blur(6px);
  padding: 28px 32px; text-align: justify;
}
.intro-card p {
  font-size: 13px; line-height: 2; color: rgba(255,255,255,0.85);
  text-indent: 2em; margin: 0 0 16px;
}
.intro-link { text-align: center; }
.intro-link a {
  font-size: 13px; color: rgba(255,255,255,0.7); text-decoration: none;
  transition: color 0.3s;
}
.intro-link a:hover { color: #fff; }

/* 时间轴 */
.timeline-section {
  display: flex; align-items: flex-end; gap: 8px;
  max-width: 1200px; margin: 0 auto; padding: 40px 40px 0;
}
.timeline-arrow {
  width: 32px; height: 32px; border: 1px solid #d9d9d9; border-radius: 50%;
  background: #fff; cursor: pointer; display: flex; align-items: center; justify-content: center;
  color: #666; flex-shrink: 0; transition: all 0.3s; margin-bottom: 4px;
}
.timeline-arrow:hover { border-color: #D4282D; color: #D4282D; }
.timeline-track { flex: 1; overflow-x: auto; scrollbar-width: none; }
.timeline-track::-webkit-scrollbar { display: none; }
.timeline-inner {
  display: flex; align-items: flex-end; gap: 0;
  border-bottom: 3px solid #c9c0b4; position: relative;
}
.tl-item {
  display: flex; flex-direction: column; align-items: center;
  padding: 0 20px; cursor: pointer; position: relative; flex-shrink: 0;
}
.tl-bar {
  width: 2px; height: 30px; background: #c9c0b4; transition: all 0.3s;
}
.tl-item.active .tl-bar { height: 45px; background: #D4282D; }
.tl-year {
  font-size: 13px; color: #999; padding: 6px 0; white-space: nowrap;
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  transition: color 0.3s;
}
.tl-item.active .tl-year { color: #D4282D; font-weight: 700; }

/* 入选历程 */
.history-section {
  max-width: 1200px; margin: 0 auto; padding: 40px 40px 60px;
}
.history-label {
  display: flex; align-items: center; gap: 12px; margin-bottom: 40px;
}
.label-deco {
  font-size: 16px; color: #c9c0b4;
}
.label-text {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 20px; color: #2C2C2C; letter-spacing: 4px;
  writing-mode: vertical-rl; text-orientation: mixed;
}
.loading-wrap { text-align: center; padding: 60px 0; }

/* 年份分组 */
.year-group {
  display: flex; gap: 24px; margin-bottom: 48px; align-items: flex-start;
}
.year-number {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 64px; font-weight: 700; color: #D4282D; opacity: 0.7;
  line-height: 1; flex-shrink: 0; width: 140px; text-align: right;
  padding-top: 16px;
}
.year-cards {
  flex: 1; display: flex; flex-wrap: wrap; gap: 20px;
}
.year-card {
  width: 200px; cursor: pointer; transition: all 0.3s; overflow: hidden;
  background: #fff;
}
.year-card:hover { transform: translateY(-3px); box-shadow: 0 4px 16px rgba(0,0,0,0.12); }
.yc-cover { width: 200px; height: 150px; overflow: hidden; background: #f0ebe3; }
.yc-cover img { width: 100%; height: 100%; object-fit: cover; }
.yc-placeholder {
  width: 100%; height: 100%; display: flex; align-items: center; justify-content: center;
  color: #ccc; font-size: 32px;
}
.yc-name {
  padding: 10px 12px; font-size: 13px; color: #333; text-align: center;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
}

.page-empty { text-align: center; padding: 60px 0; color: #999; }

@media (max-width: 1024px) {
  .year-group { flex-direction: column; gap: 12px; }
  .year-number { width: auto; text-align: left; font-size: 48px; }
}
@media (max-width: 768px) {
  .hero-banner { min-height: 400px; }
  .hero-title { font-size: 22px; letter-spacing: 3px; }
  .hero-content { padding: 24px 20px; }
  .timeline-section, .history-section { padding-left: 16px; padding-right: 16px; }
  .year-card { width: 160px; }
  .yc-cover { width: 160px; height: 120px; }
}
</style>
