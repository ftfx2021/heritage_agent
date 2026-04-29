<template>
  <div class="heritage-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <router-link to="/heritage">非遗作品</router-link>
          <span class="separator">&gt;</span>
          <span class="current">{{ currentItem?.title || '作品详情' }}</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">{{ currentItem?.title || '作品详情' }}</span>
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
    <div v-else-if="currentItem" class="page-body">
      <!-- 元信息条 -->
      <div class="meta-bar">
        <span class="meta-tag category-tag"><i class="fas fa-tag"></i> {{ currentItem.category }}</span>
        <span v-if="currentItem.region" class="meta-tag"><i class="fas fa-map-marker-alt"></i> {{ currentItem.region }}</span>
        <span class="meta-tag"><i class="fas fa-clock"></i> {{ formatDate(currentItem.publishTime || currentItem.createTime) }}</span>
        <span v-if="currentItem.creatorName" class="meta-tag"><i class="fas fa-user"></i> {{ currentItem.creatorName }}</span>
      </div>

      <!-- 上部：媒体(左) + 摘要(右)，等高 -->
      <div class="detail-top">
        <div class="media-col">
          <div class="media-box">
            <template v-if="mainMedia">
              <img v-if="mainMedia.type === 'IMG'" :src="mainMedia.filePath" :alt="currentItem.title" class="main-img" />
              <video v-else-if="mainMedia.type === 'VIDEO'" :src="mainMedia.filePath" controls class="main-video">您的浏览器不支持视频播放</video>
              <div v-else-if="mainMedia.type === 'AUDIO'" class="audio-box">
                <i class="fas fa-music"></i>
                <audio :src="mainMedia.filePath" controls style="width:100%">您的浏览器不支持音频播放</audio>
              </div>
            </template>
            <img v-else-if="currentItem.coverImage" :src="currentItem.coverImage" :alt="currentItem.title" class="main-img" />
            <div v-else class="no-media"><i class="fas fa-image"></i><p>暂无媒体</p></div>
            <!-- 轮播箭头 -->
            <template v-if="mediaList.length > 1">
              <div class="carousel-arrow arrow-left" @click="prevMedia"><i class="fas fa-chevron-left"></i></div>
              <div class="carousel-arrow arrow-right" @click="nextMedia"><i class="fas fa-chevron-right"></i></div>
              <div class="carousel-dots">
                <span v-for="(_, i) in mediaList" :key="i" class="dot" :class="{ active: currentMediaIndex === i }" @click="currentMediaIndex = i"></span>
              </div>
            </template>
          </div>
        </div>
        <div class="summary-col">
          <div class="info-card summary-card">
            <h3 class="card-heading">作品摘要</h3>
            <div class="summary-scroll">
              <p class="summary-body">{{ currentItem.summary || '暂无摘要' }}</p>
            </div>
          </div>
        </div>
      </div>

      <!-- 详细介绍：全宽 -->
      <div class="desc-full">
        <h3 class="card-heading">详细介绍</h3>
        <div v-if="currentItem.description" class="desc-body rich-content" v-html="formatDescription(currentItem.description)"></div>
        <p v-else class="empty-hint">暂无详细介绍</p>
      </div>

      <!-- 传承人 -->
      <div v-if="currentItem.inheritorList && currentItem.inheritorList.length > 0" class="section-wrap">
        <h2 class="section-heading">相关传承人</h2>
        <div class="inheritor-grid">
          <div v-for="inh in currentItem.inheritorList" :key="inh.id" class="inheritor-card" @click="$router.push(`/inheritor/${inh.id}`)">
            <div class="inh-avatar">
              <img v-if="inh.avatarPath" :src="inh.avatarPath" :alt="inh.name" />
              <div v-else class="avatar-placeholder">{{ inh.name?.charAt(0) || '?' }}</div>
            </div>
            <div class="inh-body">
              <h4 class="inh-name">{{ inh.name }}</h4>
              <span v-if="inh.title" class="inh-title-tag">{{ inh.title }}</span>
              <div v-if="inh.region" class="inh-region"><i class="fas fa-map-marker-alt"></i> {{ inh.region }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 相关推荐 -->
      <div v-if="relatedItems.length > 0" class="section-wrap">
        <h2 class="section-heading">相关作品推荐</h2>
        <div class="related-grid">
          <HeritageItemCard v-for="item in relatedItems" :key="item.id" :item="item" @click="handleRelatedClick" />
        </div>
      </div>

      <!-- 返回 -->
      <div class="back-row">
        <button class="filter-tag" @click="$router.push('/heritage')"><i class="fas fa-arrow-left"></i> 返回列表</button>
      </div>
    </div>

    <!-- 未找到 -->
    <div v-else class="page-body not-found-body">
      <i class="fas fa-exclamation-triangle not-found-icon"></i>
      <p>未找到该作品</p>
      <button class="filter-tag" @click="$router.push('/heritage')">返回列表</button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { getHeritageItemDetail, getHeritageItemPage } from '@/api/HeritageApi'
import HeritageItemCard from '@/components/common/HeritageItemCard.vue'
import '@/styles/scroll-header.css'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const currentItem = ref(null)
const mediaList = ref([])
const currentMediaIndex = ref(0)
const relatedItems = ref([])
const mainMedia = computed(() => mediaList.value[currentMediaIndex.value] || null)

function formatDate(dateStr) {
  if (!dateStr) return ''
  try { const d = new Date(dateStr); return `${d.getFullYear()}年${d.getMonth()+1}月${d.getDate()}日` } catch { return '' }
}
function formatDescription(desc) { return desc ? desc.replace(/\n/g, '<br>') : '' }
function getMediaIcon(type) { return { VIDEO:'fas fa-play-circle', AUDIO:'fas fa-music', PDF:'fas fa-file-pdf' }[type] || 'fas fa-file' }
function prevMedia() { currentMediaIndex.value = (currentMediaIndex.value - 1 + mediaList.value.length) % mediaList.value.length }
function nextMedia() { currentMediaIndex.value = (currentMediaIndex.value + 1) % mediaList.value.length }

function fetchItemDetail() {
  const itemId = route.params.id
  if (!itemId) { message.error('作品ID不能为空'); router.push('/heritage'); return }
  loading.value = true
  getHeritageItemDetail({ itemId }, {
    onSuccess: (res) => {
      currentItem.value = res; loading.value = false
      mediaList.value = res.mediaList?.length > 0 ? res.mediaList : []; currentMediaIndex.value = 0
      fetchRelatedItems(res.category)
    },
    onError: () => { message.error('获取作品详情失败'); loading.value = false }
  })
}
function fetchRelatedItems(category) {
  if (!category) return
  getHeritageItemPage({ category, status: 2, currentPage: 1, size: 4 }, {
    onSuccess: (res) => { relatedItems.value = (res.records||[]).filter(i => i.id !== currentItem.value?.id) },
    onError: () => {}
  })
}
function handleRelatedClick(item) {
  router.push(`/heritage/${item.id}`); fetchItemDetail(); window.scrollTo({ top: 0, behavior: 'smooth' })
}
onMounted(() => fetchItemDetail())
</script>

<style scoped>
.heritage-detail-page { min-height: 100vh; }

/* 元信息条 */
.meta-bar { display: flex; align-items: center; justify-content: center; gap: 20px; flex-wrap: wrap; margin-bottom: 32px; }
.meta-tag { display: inline-flex; align-items: center; gap: 6px; font-size: 13px; color: #999; }
.meta-tag i { color: #D4282D; font-size: 12px; }
.meta-tag.category-tag { background: #8B1A1A; color: #fff; padding: 3px 14px; font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; letter-spacing: 1px; }
.meta-tag.category-tag i { color: rgba(255,255,255,0.7); }

/* 主体布局 */
.detail-top { display: flex; gap: 0; margin-bottom: 24px; height: 350px; }
.media-col { flex: 3; min-width: 0; height: 350px; }
.summary-col { flex: 3; min-width: 0; height: 350px; display: flex; flex-direction: column; }

/* 摘要卡片等高 + 滚动 */
.summary-card { flex: 1; display: flex; flex-direction: column; overflow: hidden; height: 350px; box-sizing: border-box; }
.summary-scroll { flex: 1; overflow-y: auto; min-height: 0; margin-right: -24px; padding-right: 24px; }
.summary-scroll::-webkit-scrollbar { width: 0; display: none; }
.summary-scroll { scrollbar-width: none; }

/* 详细介绍全宽 */
.desc-full { border: 1px solid #e8e0d4; background: #fff; padding: 24px; margin-bottom: 48px; }

/* 媒体区 */
.media-box { border: 1px solid #e8e0d4; background: #fff; overflow: hidden; position: relative; height: 100%; }
.main-img { width: 100%; display: block; height: 100%; object-fit: cover; background: #faf8f3; }
.main-video { width: 100%; display: block; height: 100%; object-fit: contain; background: #000; }
.audio-box { padding: 40px 32px; text-align: center; background: #2c2c2c; height: 100%; display: flex; flex-direction: column; align-items: center; justify-content: center; }
.audio-box i { font-size: 40px; color: #c5a572; display: block; margin-bottom: 16px; }
.no-media { text-align: center; color: #ccc; background: #faf8f3; height: 100%; display: flex; flex-direction: column; align-items: center; justify-content: center; }
.no-media i { font-size: 48px; display: block; margin-bottom: 12px; }
.no-media p { font-size: 14px; letter-spacing: 2px; color: #ccc; }

/* 轮播箭头 */
.carousel-arrow { position: absolute; top: 50%; transform: translateY(-50%); width: 32px; height: 32px; display: flex; align-items: center; justify-content: center; background: rgba(0,0,0,0.35); color: #fff; cursor: pointer; font-size: 14px; transition: background 0.2s; z-index: 2; }
.carousel-arrow:hover { background: rgba(0,0,0,0.6); }
.arrow-left { left: 0; }
.arrow-right { right: 0; }
.carousel-dots { position: absolute; bottom: 10px; left: 50%; transform: translateX(-50%); display: flex; gap: 6px; z-index: 2; }
.dot { width: 8px; height: 8px; background: rgba(255,255,255,0.4); cursor: pointer; transition: background 0.2s; }
.dot.active { background: #D4282D; }

/* 信息卡片 */
.info-card { border: 1px solid #e8e0d4; background: #fff; padding: 24px; position: relative; }
.summary-card { background: url('@/assets/abstract.jpg') center/cover no-repeat; border-color: #3a2a1a; }
.summary-card .card-heading { color: rgba(255,255,255,0.9); border-bottom-color: rgba(255,255,255,0.15); }
.summary-card .card-heading::after { background: #c5a572; }
.summary-card .summary-scroll { position: relative; z-index: 1; }
.summary-card .summary-body { color: rgba(255,255,255,0.8); }
.card-heading { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; font-size: 16px; color: #2C2C2C; margin: 0 0 16px 0; padding-bottom: 12px; border-bottom: 1px solid #f0ebe3; letter-spacing: 3px; position: relative; }
.card-heading::after { content: ''; position: absolute; bottom: -1px; left: 0; width: 40px; height: 2px; background: #D4282D; }
.summary-body { font-size: 14px; line-height: 2; color: #555; margin: 0; text-align: justify; }
.desc-body { font-size: 14px; line-height: 2; color: #555; text-align: justify; }
.empty-hint { color: #ccc; text-align: center; padding: 20px 0; font-size: 14px; }

/* 区块标题 */
.section-wrap { margin-bottom: 48px; }
.section-heading { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; font-size: 20px; color: #2C2C2C; text-align: center; letter-spacing: 6px; margin: 0 0 28px 0; padding-bottom: 16px; position: relative; }
.section-heading::after { content: ''; position: absolute; bottom: 0; left: 50%; transform: translateX(-50%); width: 60px; height: 2px; background: #D4282D; }

/* 传承人卡片 */
.inheritor-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; }
.inheritor-card { display: flex; gap: 16px; padding: 20px; background: #fff; border: 1px solid #e8e0d4; cursor: pointer; }
.inheritor-card:hover { border-color: #D4282D; }
.inh-avatar { flex-shrink: 0; }
.inh-avatar img { width: 72px; height: 72px; border-radius: 50%; object-fit: cover; border: 3px solid #D4282D; }
.avatar-placeholder { width: 72px; height: 72px; border-radius: 50%; background: #D4282D; color: #fff; display: flex; align-items: center; justify-content: center; font-size: 28px; font-weight: bold; }
.inh-body { flex: 1; min-width: 0; }
.inh-name { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; font-size: 16px; color: #2C2C2C; margin: 0 0 6px; letter-spacing: 2px; }
.inh-title-tag { display: inline-block; font-size: 12px; color: #D4282D; border: 1px solid #D4282D; padding: 1px 10px; margin-bottom: 6px; }
.inh-region { font-size: 13px; color: #999; }
.inh-region i { color: #D4282D; margin-right: 4px; font-size: 11px; }

/* 相关推荐 */
.related-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 24px; }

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
  .media-col { height: 240px; }
  .summary-col { height: auto; }
  .summary-card { height: auto; max-height: 200px; }
  .inheritor-grid { grid-template-columns: repeat(2, 1fr); }
  .related-grid { grid-template-columns: repeat(2, 1fr); }
}
@media (max-width: 768px) {
  .inheritor-grid { grid-template-columns: 1fr; }
  .related-grid { grid-template-columns: 1fr; }
  .meta-bar { gap: 12px; }
}
</style>
