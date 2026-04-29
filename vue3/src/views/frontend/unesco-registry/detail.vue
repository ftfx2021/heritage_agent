<template>
  <div class="unesco-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <router-link to="/unesco-registry">联合国教科文组织非遗名录</router-link>
          <span class="separator">&gt;</span>
          <span class="current">{{ detail?.name || '详情' }}</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">{{ detail?.name || '详情' }}</span>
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

    <!-- 加载 -->
    <div v-if="loading" class="page-body"><a-skeleton :rows="10" active /></div>

    <!-- 主体 -->
    <div v-else-if="detail" class="page-body">
      <!-- 英雄区：封面(左) + 信息面板(右) -->
      <div class="detail-top">
        <div class="media-col">
          <div class="media-box">
            <img v-if="detail.coverUrl" :src="detail.coverUrl" :alt="detail.name" />
            <div v-else class="no-media"><i class="fas fa-image"></i></div>
          </div>
        </div>
        <div class="info-col">
          <div class="info-card">
            <div class="info-row">
              <div class="info-cell">
                <span class="info-label">申报方式</span>
                <span class="info-value">{{ detail.declarationMethodDesc || '-' }}</span>
              </div>
              <div class="info-divider"></div>
              <div class="info-cell">
                <span class="info-label">申报组别</span>
                <span class="info-value">{{ detail.declarationMethodDesc || '-' }}</span>
              </div>
              <div class="info-divider"></div>
              <div class="info-cell">
                <span class="info-label">列入年份</span>
                <span class="info-value">{{ detail.inscriptionYear || '-' }}</span>
              </div>
              <div class="info-divider"></div>
              <div class="info-cell">
                <span class="info-label">申报国家</span>
                <span class="info-value">{{ detail.declaringCountryName || '-' }}</span>
              </div>
              <div class="info-divider"></div>
              <div class="info-cell">
                <span class="info-label">类型</span>
                <span class="info-value">{{ detail.typeName || '-' }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 01 项目简介 -->
      <div class="section-block">
        <div class="section-number">01</div>
        <h2 class="section-title">项目简介</h2>
        <div class="section-body">
          <div v-if="detail.introduction" class="intro-content rich-content" v-html="detail.introduction"></div>
          <p v-else class="empty-hint">暂无项目简介</p>
        </div>
      </div>

      <!-- 02 同一年份入选项目 -->
      <div v-if="sameYearItems.length > 0" class="section-block">
        <div class="section-number">02</div>
        <h2 class="section-title">同一年份入选项目</h2>
        <div class="more-link">
          <router-link :to="`/unesco-registry?year=${detail.inscriptionYear}`">
            <i class="fas fa-pen"></i> 更多 <i class="fas fa-chart-bar"></i>
          </router-link>
        </div>
        <div class="related-grid">
          <div v-for="item in sameYearItems" :key="item.id" class="related-card" @click="goToDetail(item.id)">
            <div class="related-cover">
              <img v-if="item.coverUrl" :src="item.coverUrl" :alt="item.name" />
              <div v-else class="cover-placeholder-sm"><i class="fas fa-image"></i></div>
            </div>
            <div class="related-name">{{ item.name }}</div>
          </div>
        </div>
      </div>

      <!-- 返回 -->
      <div class="back-row">
        <button class="filter-tag" @click="$router.push('/unesco-registry')"><i class="fas fa-arrow-left"></i> 返回列表</button>
      </div>
    </div>

    <!-- 未找到 -->
    <div v-else class="page-body not-found-body">
      <i class="fas fa-exclamation-triangle not-found-icon"></i>
      <p>未找到该项目</p>
      <button class="filter-tag" @click="$router.push('/unesco-registry')">返回列表</button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { getUnescoRegistryDetail, getSameYearItems } from '@/api/UnescoRegistryApi'
import '@/styles/scroll-header.css'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const detail = ref(null)
const sameYearItems = ref([])

const fetchDetail = () => {
  const id = route.params.id
  if (!id) { message.error('ID不能为空'); router.push('/unesco-registry'); return }
  loading.value = true
  getUnescoRegistryDetail(id, {
    onSuccess: (res) => {
      detail.value = res
      loading.value = false
      if (res?.inscriptionYear) fetchSameYear(res.id, res.inscriptionYear)
    },
    onError: () => { message.error('获取详情失败'); loading.value = false }
  })
}

const fetchSameYear = (id, year) => {
  getSameYearItems(id, year, {
    onSuccess: (res) => { sameYearItems.value = res || [] },
    onError: () => {}
  })
}

const goToDetail = (id) => {
  router.push(`/unesco-registry/${id}`)
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

watch(() => route.params.id, (newId) => { if (newId) fetchDetail() })
onMounted(() => fetchDetail())
</script>

<style scoped>
.unesco-detail-page { min-height: 100vh; }

/* 上部：封面(左) + 信息面板(右)，等高 */
.detail-top { display: flex; gap: 0; margin-bottom: 48px; height: 380px; }
.media-col { flex: 1; min-width: 0; height: 380px; }
.info-col { flex: 1; min-width: 0; height: 380px; display: flex; flex-direction: column; }

/* 封面区 */
.media-box {
  border: 1px solid #4a6a8a; background: #2c3e50; overflow: hidden;
  position: relative; height: 100%;
}
.media-box img {
  width: 100%; height: 100%; object-fit: cover;
}
.no-media {
  width: 100%; height: 100%; display: flex; align-items: center; justify-content: center;
  background: #3a5a7c; color: rgba(255,255,255,0.3); font-size: 64px;
}

/* 信息面板 */
.info-card {
  flex: 1; display: flex; align-items: center; justify-content: center;
  height: 380px; box-sizing: border-box;
  background: url('@/assets/cardbg3.png') center/cover no-repeat;
  border: 1px solid #4a6a8a; border-left: none;
}
.info-row {
  display: flex; align-items: stretch; justify-content: center;
  height: 100%; width: 100%;
}
.info-cell {
  flex: 1; display: flex; flex-direction: column; align-items: center;
  justify-content: center; padding: 24px 8px; gap: 16px;
}
.info-divider {
  width: 1px; background: rgba(255,255,255,0.15); align-self: stretch;
  margin: 40px 0;
}
.info-label {
  font-size: 12px; color: rgba(255,255,255,0.5); letter-spacing: 2px;
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  white-space: nowrap;
}
.info-value {
  font-size: 15px; color: #fff; letter-spacing: 2px; text-align: center;
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  writing-mode: vertical-rl; text-orientation: mixed;
  flex: 1; display: flex; align-items: center; justify-content: center;
}

/* 区块 */
.section-block {
  margin-bottom: 48px; position: relative;
}
.section-number {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 42px; font-weight: 700; color: #3a5a7c; opacity: 0.25;
  line-height: 1; margin-bottom: -8px;
}
.section-title {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 22px; color: #2C2C2C; letter-spacing: 4px; margin: 0 0 24px;
  padding-left: 60px; margin-top: -28px;
}
.section-body {
  border: 1px solid #e8e0d4; background: #fff; padding: 32px;
}
.intro-content {
  font-size: 14px; line-height: 2.2; color: #555; text-align: justify;
  text-indent: 2em;
}
.intro-content :deep(p) { text-indent: 2em; margin: 0 0 8px; }
.empty-hint { color: #ccc; text-align: center; padding: 20px 0; font-size: 14px; }

/* 更多链接 */
.more-link {
  position: absolute; top: 12px; right: 0;
}
.more-link a {
  font-size: 13px; color: #999; text-decoration: none; transition: color 0.3s;
}
.more-link a:hover { color: #3a5a7c; }

/* 同年份项目 */
.related-grid {
  display: grid; grid-template-columns: repeat(3, 1fr); gap: 24px;
}
.related-card {
  cursor: pointer; transition: all 0.3s; overflow: hidden;
}
.related-card:hover { transform: translateY(-2px); }
.related-cover {
  width: 100%; height: 200px; overflow: hidden; background: #f0ebe3;
}
.related-cover img { width: 100%; height: 100%; object-fit: cover; }
.cover-placeholder-sm {
  width: 100%; height: 100%; display: flex; align-items: center; justify-content: center;
  color: #ccc; font-size: 36px;
}
.related-name {
  padding: 12px 14px; font-size: 14px; text-align: center;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
  background: rgba(58,90,124,0.85); color: #fff;
}

/* 返回 */
.back-row { text-align: center; padding-top: 16px; }
.back-row .filter-tag i { margin-right: 6px; }

/* 未找到 */
.not-found-body { text-align: center; padding-top: 100px; padding-bottom: 100px; }
.not-found-icon { font-size: 64px; color: #d4d4d4; display: block; margin-bottom: 16px; }
.not-found-body p { font-size: 16px; color: #999; margin-bottom: 24px; letter-spacing: 2px; }

/* 响应式 */
@media (max-width: 1024px) {
  .detail-top { flex-direction: column; height: auto; }
  .media-col { height: 260px; }
  .info-col { height: auto; }
  .info-card { height: 260px; border-left: 1px solid #4a6a8a; border-top: none; }
  .related-grid { grid-template-columns: repeat(2, 1fr); }
}
@media (max-width: 768px) {
  .related-grid { grid-template-columns: 1fr; }
  .info-row { flex-wrap: wrap; }
  .info-cell { flex: 0 0 33%; }
  .info-divider { display: none; }
  .info-value { writing-mode: horizontal-tb; }
}
</style>
