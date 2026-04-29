<template>
  <div class="home-fullpage" ref="containerRef">
    <!-- 第一屏：全屏轮播图（动态） -->
    <section class="fp-section section-carousel">
      <div class="carousel-wrapper">
        <div
          class="carousel-slide"
          v-for="(slide, idx) in carouselSlides"
          :key="slide.id || idx"
          :class="{ active: currentSlide === idx }"
          :style="slide.mediaType !== 'video' ? { backgroundImage: `url(${getMediaUrl(slide.mediaUrl)})` } : {}"
          @click="handleSlideClick(slide)"
        >
          <!-- 视频类型 -->
          <video
            v-if="slide.mediaType === 'video'"
            :ref="el => { if (el) videoRefs[idx] = el }"
            :src="getMediaUrl(slide.mediaUrl)"
            class="slide-video"
            muted
            loop
            playsinline
          ></video>
          <div class="slide-overlay"></div>
          <div v-if="slide.title" class="slide-content">
            <h1 class="slide-title">{{ slide.title }}</h1>
            <p class="slide-desc">{{ slide.description }}</p>
          </div>
          <!-- 可跳转标识 -->
          <div v-if="slide.linkUrl" class="slide-link-hint">
            <i class="fas fa-external-link-alt"></i>
          </div>
        </div>
        <!-- 轮播指示器 -->
        <div class="carousel-indicators">
          <span
            v-for="(_, idx) in carouselSlides"
            :key="idx"
            class="indicator-dot"
            :class="{ active: currentSlide === idx }"
            @click="goToSlide(idx)"
          >
            <svg viewBox="0 0 16 16" width="14" height="14">
              <path d="M8 1 L15 8 L8 15 L1 8 Z" :fill="currentSlide === idx ? '#D4282D' : 'rgba(255,255,255,0.5)'" />
            </svg>
          </span>
        </div>
        <!-- 向下滚动提示 -->
        <div class="scroll-hint" @click="scrollToSection(1)">
          <div class="scroll-arrow"></div>
        </div>
      </div>
    </section>

    <!-- 第二屏：非遗分类卡片 -->
    <section class="fp-section section-categories">
      <div class="categories-bg">
        <!-- 竖条纹背景 -->
        <div class="stripe-bg">
          <div
            v-for="(stripe, idx) in bgStripes"
            :key="idx"
            class="bg-stripe"
          >
            <div class="stripe-half" :style="{ background: stripe.color1 }"></div>
            <div class="stripe-half" :style="{ background: stripe.color2 }"></div>
          </div>
        </div>
      </div>
      <div class="categories-content" :class="{ 'anim-in': sectionVisible.categories }">
        <div class="categories-title-col anim-slide-left">
          <img src="@/assets/icons/bracket-icon.svg" class="cat-deco cat-deco-top" alt="" />
          <h2 class="cat-main-title">非物质文化遗产代表性项目名录</h2>
          <img src="@/assets/icons/bracket-icon.svg" class="cat-deco cat-deco-bottom" alt="" />
        </div>
        <div class="categories-grid">
          <div
            v-for="(cat, idx) in categories"
            :key="cat.name"
            class="category-card anim-card"
            :class="{ 'card-offset-down': idx < 5, 'card-offset-up': idx >= 5 }"
            :style="{ backgroundImage: `url(${cat.bg})`, '--card-delay': `${idx * 0.08}s`, '--card-dir': idx % 2 === 0 ? '-80px' : '80px' }"
            @click="goCategory(cat.name)"
          >
            <div class="card-icon">
              <img :src="cat.icon" :alt="cat.name" />
            </div>
            <span class="card-label">【 {{ cat.name }} 】</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 第三屏：传承人风采 -->
    <section class="fp-section section-inheritors">
      <!-- 左侧：墨绿底 + 大头像 -->
      <div class="inh-left" :class="{ 'anim-in': sectionVisible.inheritors }">
        <!-- 墨绿背景 + 装饰纹理 -->
        <div class="inh-left-bg"></div>
        <!-- 竖排标题 -->
        <div class="inh-title-col anim-inh-title">
          <img src="@/assets/icons/bracket-icon.svg" class="inh-deco inh-deco-top" alt="" />
          <h2 class="inh-main-title">非物质文化遗产代表性项目代表性传承人</h2>
          <img src="@/assets/icons/bracket-icon.svg" class="inh-deco inh-deco-bottom" alt="" />
        </div>
        <!-- 圆形主头像 -->
        <div class="inh-circle-wrap anim-inh-circle">
          <div class="inh-circle-outer">
            <div class="inh-circle-inner">
              <img
                v-if="inheritorList.length > 0 && inheritorList[activeInheritor]?.avatarPath"
                :src="inheritorList[activeInheritor].avatarPath"
                :alt="inheritorList[activeInheritor]?.name"
                class="inh-main-photo"
              />
              <div v-else class="inh-no-photo"><i class="fas fa-user"></i></div>
            </div>
          </div>
          <!-- 人物简介 -->
          <div v-if="inheritorList.length > 0" class="inh-bio-card">
            <h3 class="inh-bio-name">{{ inheritorList[activeInheritor]?.name }}</h3>
            <span v-if="inheritorList[activeInheritor]?.title" class="inh-bio-title">{{ inheritorList[activeInheritor].title }}</span>
            <span v-if="inheritorList[activeInheritor]?.region" class="inh-bio-region"><i class="fas fa-map-marker-alt"></i> {{ inheritorList[activeInheritor].region }}</span>
            <p v-if="inheritorList[activeInheritor]?.bio" class="inh-bio-text">{{ truncateText(inheritorList[activeInheritor].bio, 60) }}</p>
          </div>
        </div>
        <!-- 小头像选择器 -->
        <div class="inh-thumb-strip">
          <div
            v-for="(inh, idx) in inheritorList.slice(0, 6)"
            :key="inh.id"
            class="inh-thumb"
            :class="{ active: activeInheritor === idx }"
            @click="activeInheritor = idx"
          >
            <img v-if="inh.avatarPath" :src="inh.avatarPath" :alt="inh.name" />
            <span v-else class="thumb-ph">{{ inh.name?.charAt(0) }}</span>
          </div>
        </div>
      </div>

      <!-- 右侧：home3.png 背景 + 竖排人名时间线 -->
      <div class="inh-right" :class="{ 'anim-in': sectionVisible.inheritors }">
        <div class="inh-right-bg"></div>
        <!-- 时间线区域 -->
        <div class="inh-tl-area">
          <!-- 横线 -->
          <div class="inh-tl-hline"></div>
          <!-- 人物列 -->
          <div class="inh-tl-cols">
            <div
              v-for="(inh, idx) in inheritorList.slice(0, 6)"
              :key="inh.id"
              class="inh-tl-col anim-inh-col"
              :class="{ active: activeInheritor === idx }"
              :style="{ '--col-delay': `${idx * 0.12}s` }"
              @mouseenter="activeInheritor = idx"
              @click="goInheritor(inh.id)"
            >
              <div class="inh-tl-vline"></div>
              <div class="inh-tl-dot"></div>
              <div class="inh-tl-info">
                <span class="inh-tl-name">{{ inh.name }}</span>
                <span class="inh-tl-sep">·</span>
                <span class="inh-tl-desc">{{ truncateBio(inh) }}</span>
              </div>
            </div>
          </div>
        </div>
        <!-- 查看更多 -->
        <div class="inh-more-wrap">
          <button class="inh-more-btn" @click="router.push('/inheritor')">
            查看更多 <i class="fas fa-angle-right"></i>
          </button>
        </div>
      </div>
    </section>

    <!-- 页脚：友链区域 + 版权 -->
    <footer class="home-footer">
      <!-- 友链区域 -->
      <div class="footer-friendlinks">
        <div class="friendlinks-inner">
          <!-- 左侧：友情链接（动态） -->
          <div class="fl-left" ref="flLeftRef">
            <h4 class="fl-title">友情链接</h4>
            <div class="fl-list">
              <a
                v-for="link in friendlyLinks"
                :key="link.id"
                :href="link.url"
                target="_blank"
                rel="noopener"
                class="fl-item"
              >{{ link.name }}</a>
            </div>
          </div>
          <!-- 右侧：地方非物质文化遗产网（写死） -->
          <div class="fl-right" ref="flRightRef">
            <h4 class="fl-title">地方非物质文化遗产网</h4>
            <div class="fl-province-grid">
              <a v-for="p in provinceLinks" :key="p.name" :href="p.url" target="_blank" rel="noopener" class="fl-province">{{ p.name }}</a>
            </div>
          </div>
        </div>
      </div>
     
    </footer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { getInheritorPage } from '@/api/InheritorApi'
import { getActiveCarousels } from '@/api/CarouselApi'
import { getActiveFriendlyLinks } from '@/api/FriendlyLinkApi'

import bg1 from '@/assets/home-first-bg/bg1.jpg'
import bg2 from '@/assets/home-first-bg/bg2.jpg'
import bg3 from '@/assets/home-first-bg/bg3.jpeg'
import bg4 from '@/assets/home-first-bg/bg4.jpeg'
import bg5 from '@/assets/home-first-bg/bg5.jpg'

const router = useRouter()
const containerRef = ref(null)
const flLeftRef = ref(null)
const flRightRef = ref(null)
let flResizeObserver = null

// ===== 滚动入场动画 =====
const sectionVisible = reactive({
  categories: false,
  inheritors: false,
})

let observer = null

// ===== 传承人数据 =====
const inheritorList = ref([])
const activeInheritor = ref(0)

const fetchInheritors = () => {
  getInheritorPage({ current: 1, size: 6 }, {
    onSuccess: (res) => { inheritorList.value = res.records || [] },
    onError: () => {}
  })
}

const goInheritor = (id) => router.push(`/inheritor/${id}`)

const truncateBio = (inh) => {
  const text = inh.title || inh.region || ''
  return text.length > 16 ? text.slice(0, 16) + '…' : text
}

const truncateText = (text, max) => {
  if (!text) return ''
  return text.length > max ? text.slice(0, max) + '…' : text
}

// ===== 轮播数据（动态从API获取，静态作为兜底） =====
const currentSlide = ref(0)
let slideTimer = null
const videoRefs = reactive({})

// 静态兜底数据
const fallbackSlides = [
  { title: '', description: '', mediaType: 'image', mediaUrl: bg1, linkUrl: '/heritage' },
  { title: '', description: '', mediaType: 'image', mediaUrl: bg2, linkUrl: '/inheritor' },
  { title: '匠心独运\n技艺千年', description: '每一件非遗作品都是时间的馈赠', mediaType: 'image', mediaUrl: bg3, linkUrl: '' },
  { title: '中轴之脊\n文脉绵延', description: '一条中轴线 · 半部中国史', mediaType: 'image', mediaUrl: bg4, linkUrl: '' },
  { title: '铁树银花\n火舞流光', description: '千年打铁花 · 绽放非遗之美', mediaType: 'image', mediaUrl: bg5, linkUrl: '' }
]

const carouselSlides = ref(fallbackSlides)

const getMediaUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http') || url.startsWith('data:') || url.startsWith('blob:')) return url
  // 本地 import 的资源直接返回
  if (url.startsWith('/src/') || url.includes('assets')) return url
  return url.startsWith('/') ? url : '/' + url
}

const fetchCarousels = () => {
  getActiveCarousels({
    onSuccess: (data) => {
      if (data && data.length > 0) {
        carouselSlides.value = data
      }
    },
    onError: () => { /* 使用兜底数据 */ }
  })
}

const handleSlideClick = (slide) => {
  if (slide.linkUrl) {
    if (slide.linkUrl.startsWith('http')) {
      window.open(slide.linkUrl, '_blank')
    } else {
      router.push(slide.linkUrl)
    }
  }
}

// 视频播放控制
watch(currentSlide, (newIdx, oldIdx) => {
  // 暂停旧视频
  if (videoRefs[oldIdx]) videoRefs[oldIdx].pause()
  // 播放新视频
  if (videoRefs[newIdx]) {
    videoRefs[newIdx].currentTime = 0
    videoRefs[newIdx].play().catch(() => {})
  }
})

const startAutoSlide = () => {
  slideTimer = setInterval(() => {
    currentSlide.value = (currentSlide.value + 1) % carouselSlides.value.length
  }, 5000)
}

const goToSlide = (idx) => {
  currentSlide.value = idx
  clearInterval(slideTimer)
  startAutoSlide()
}

// ===== 分类数据 =====
const categories = [
  { name: '民间文学', bg: new URL('@/assets/home-card/card1.png', import.meta.url).href, icon: new URL('@/assets/category-icon/文学.png', import.meta.url).href },
  { name: '传统音乐', bg: new URL('@/assets/home-card/card2.png', import.meta.url).href, icon: new URL('@/assets/category-icon/音乐.png', import.meta.url).href },
  { name: '传统舞蹈', bg: new URL('@/assets/home-card/card3.png', import.meta.url).href, icon: new URL('@/assets/category-icon/舞蹈.png', import.meta.url).href },
  { name: '传统戏剧', bg: new URL('@/assets/home-card/card4.png', import.meta.url).href, icon: new URL('@/assets/category-icon/戏剧.png', import.meta.url).href },
  { name: '曲艺', bg: new URL('@/assets/home-card/card5.png', import.meta.url).href, icon: new URL('@/assets/category-icon/曲艺.png', import.meta.url).href },
  { name: '传统体育、游艺与杂技', bg: new URL('@/assets/home-card/card6.png', import.meta.url).href, icon: new URL('@/assets/category-icon/杂技.png', import.meta.url).href },
  { name: '传统美术', bg: new URL('@/assets/home-card/card7.png', import.meta.url).href, icon: new URL('@/assets/category-icon/美术.png', import.meta.url).href },
  { name: '传统技艺', bg: new URL('@/assets/home-card/card8.png', import.meta.url).href, icon: new URL('@/assets/category-icon/传统技艺.png', import.meta.url).href },
  { name: '传统医药', bg: new URL('@/assets/home-card/card9.png', import.meta.url).href, icon: new URL('@/assets/category-icon/医药.png', import.meta.url).href },
  { name: '民俗', bg: new URL('@/assets/home-card/card10.png', import.meta.url).href, icon: new URL('@/assets/category-icon/民俗.png', import.meta.url).href },
]

// 背景竖条纹 - 参考非遗网配色，相邻列色系交替明显
const stripePalette = [
  ['#5c3d2e', '#6b4a3a'],  // 深棕
  ['#2d4a3e', '#3a5c4e'],  // 墨绿
  ['#8c6b5a', '#9a7d6c'],  // 浅褐
  ['#7a2e2e', '#8b3a3a'],  // 暗红
  ['#4a5a3a', '#5c6b4a'],  // 橄榄
  ['#a08070', '#b09080'],  // 驼色
  ['#3a4a5c', '#4a5a6c'],  // 灰蓝
  ['#6b3a3a', '#7a4a4a'],  // 赭红
  ['#3a5a4a', '#4a6b5a'],  // 青绿
  ['#8a7060', '#9a8070'],  // 土黄
  ['#4a3a5a', '#5a4a6a'],  // 暗紫
  ['#5a6a5a', '#6a7a6a'],  // 苔绿
  ['#7a5a4a', '#8a6a5a'],  // 赤褐
  ['#3a4a4a', '#4a5a5a'],  // 青灰
  ['#9a5a4a', '#a86a5a'],  // 砖红
  ['#4a5a4a', '#5a6b5a'],  // 暗绿
  ['#6a5a6a', '#7a6a7a'],  // 灰紫
  ['#5a4a3a', '#6a5a4a'],  // 深驼
]
const bgStripes = stripePalette.map(([c1, c2]) => ({
  color1: c1,
  color2: c2,
}))

onMounted(() => {
  startAutoSlide()
  fetchInheritors()
  fetchCarousels()
  fetchFriendlyLinks()

  // IntersectionObserver 监听各屏进入/离开视口（每次都重新播放动画）
  observer = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.target.classList.contains('section-categories')) {
          sectionVisible.categories = entry.isIntersecting
        } else if (entry.target.classList.contains('section-inheritors')) {
          sectionVisible.inheritors = entry.isIntersecting
        }
      })
    },
    { threshold: 0.15 }
  )

  const cats = containerRef.value?.querySelector('.section-categories')
  const inhs = containerRef.value?.querySelector('.section-inheritors')
  if (cats) observer.observe(cats)
  if (inhs) observer.observe(inhs)

  // 监听右侧友链区域高度，同步给左侧
  if (flRightRef.value && flLeftRef.value) {
    flResizeObserver = new ResizeObserver(() => {
      const h = flRightRef.value?.offsetHeight
      if (h && flLeftRef.value) {
        flLeftRef.value.style.maxHeight = h + 'px'
      }
    })
    flResizeObserver.observe(flRightRef.value)
  }
})

onUnmounted(() => {
  clearInterval(slideTimer)
  if (observer) observer.disconnect()
  if (flResizeObserver) flResizeObserver.disconnect()
})

// ===== 导航 =====
const scrollToSection = (idx) => {
  const sections = containerRef.value?.querySelectorAll('.fp-section')
  if (sections?.[idx]) {
    sections[idx].scrollIntoView({ behavior: 'smooth' })
  }
}

const goCategory = (name) => router.push({ path: '/heritage', query: { category: name } })

// ===== 友情链接 =====
const friendlyLinks = ref([])

const fetchFriendlyLinks = () => {
  getActiveFriendlyLinks({
    onSuccess: (data) => { friendlyLinks.value = data || [] },
    onError: () => {}
  })
}

// 地方非物质文化遗产网（写死）
const provinceLinks = [
  { name: '北京', url: 'http://whlyj.beijing.gov.cn/' },
  { name: '天津', url: 'http://www.ichtianjin.com/' },
  { name: '河北', url: 'https://hebculture.cn' },
  { name: '山西', url: 'http://wlt.shanxi.gov.cn/' },
  { name: '内蒙古', url: 'http://www.nmgfeiyi.cn/' },
  { name: '辽宁', url: 'http://whly.ln.gov.cn/' },
  { name: '吉林', url: 'http://whhlyt.jl.gov.cn/' },
  { name: '黑龙江', url: 'http://wlt.hlj.gov.cn/' },
  { name: '上海', url: 'http://www.ichshanghai.cn/' },
  { name: '江苏', url: 'https://www.jsfybh.cn/' },
  { name: '浙江', url: 'https://www.zjich.cn/' },
  { name: '安徽', url: 'http://www.anhuify.net' },
  { name: '福建', url: 'https://www.fjysg.net/' },
  { name: '江西', url: 'http://dct.jiangxi.gov.cn/' },
  { name: '山东', url: 'http://www.sdfeiyi.org/' },
  { name: '河南', url: 'https://hct.henan.gov.cn/' },
  { name: '湖北', url: 'http://wlt.hubei.gov.cn/hbsfwzwhycw/' },
  { name: '湖南', url: 'http://whhlyt.hunan.gov.cn/' },
  { name: '广东', url: 'http://www.gdsqyg.com/agdfyzg/index' },
  { name: '广西', url: 'http://www.gxfybhw.cn/' },
  { name: '海南', url: 'http://lwt.hainan.gov.cn/' },
  { name: '重庆', url: 'http://whlyw.cq.gov.cn/' },
  { name: '四川', url: 'https://ichsc.tsichuan.com/#/home' },
  { name: '贵州', url: 'http://www.gzfwz.org.cn/' },
  { name: '云南', url: 'http://www.ynich.cn/' },
  { name: '西藏', url: 'http://www.chinatibetnews.com/fy/' },
  { name: '陕西', url: 'http://whhlyt.shaanxi.gov.cn/' },
  { name: '甘肃', url: 'http://wlt.gansu.gov.cn/' },
  { name: '青海', url: 'http://whlyt.qinghai.gov.cn/' },
  { name: '宁夏', url: 'http://whhlyt.nx.gov.cn/' },
  { name: '新疆', url: 'http://wlt.xinjiang.gov.cn/' },
]
</script>

<style scoped>
/* 方正清刻本悦宋 字体已在 global.css 中全局引入 */

.home-fullpage {
  width: 100%;
  background: #1a1210;
}

.home-fullpage .fp-section {
  width: 100%;
}

/* ========== 第一屏：全屏轮播 ========== */
.section-carousel {
  height: 100vh;
  position: relative;
  overflow: hidden;
}

.carousel-wrapper {
  width: 100%;
  height: 100%;
  position: relative;
}

.carousel-slide {
  position: absolute;
  inset: 0;
  background-size: cover;
  background-position: center;
  opacity: 0;
  transition: opacity 1.2s ease;
}

.carousel-slide.active {
  opacity: 1;
}

.slide-video {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.carousel-slide[style*="cursor"] {
  cursor: pointer;
}

.slide-link-hint {
  position: absolute;
  bottom: 100px;
  right: 40px;
  z-index: 3;
  color: rgba(255, 255, 255, 0.6);
  font-size: 18px;
  transition: color 0.3s;
}

.carousel-slide:hover .slide-link-hint {
  color: rgba(255, 255, 255, 0.9);
}

.slide-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    180deg,
    rgba(0, 0, 0, 0.3) 0%,
    rgba(0, 0, 0, 0.1) 40%,
    rgba(0, 0, 0, 0.4) 100%
  );
}

.slide-content {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  z-index: 2;
  width: 80%;
  max-width: 900px;
}

.slide-title {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: clamp(32px, 5vw, 56px);
  color: #fff;
  line-height: 1.4;
  letter-spacing: 6px;
  text-shadow: 0 4px 20px rgba(0, 0, 0, 0.5);
  white-space: pre-line;
  margin-bottom: 24px;
}

.slide-desc {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: clamp(14px, 2vw, 20px);
  color: rgba(255, 255, 255, 0.85);
  letter-spacing: 3px;
}

/* 轮播指示器 */
.carousel-indicators {
  position: absolute;
  bottom: 80px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 16px;
  z-index: 5;
}

.indicator-dot {
  cursor: pointer;
  transition: transform 0.3s;
  display: flex;
  align-items: center;
}

.indicator-dot:hover {
  transform: scale(1.3);
}

/* 向下滚动提示 */
.scroll-hint {
  position: absolute;
  bottom: 30px;
  left: 50%;
  transform: translateX(-50%);
  cursor: pointer;
  z-index: 5;
}

.scroll-arrow {
  width: 24px;
  height: 24px;
  border-right: 2px solid rgba(255, 255, 255, 0.6);
  border-bottom: 2px solid rgba(255, 255, 255, 0.6);
  transform: rotate(45deg);
  animation: scrollBounce 2s infinite;
}

@keyframes scrollBounce {
  0%, 100% { transform: rotate(45deg) translateY(0); opacity: 0.6; }
  50% { transform: rotate(45deg) translateY(8px); opacity: 1; }
}

/* ========== 第二屏：分类卡片 ========== */
.section-categories {
  height: 100vh;
  height: 100dvh;
  position: relative;
  display: flex;
  align-items: center;
  overflow: hidden;
}

.categories-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.stripe-bg {
  display: flex;
  width: 100%;
  height: 100%;
}

.bg-stripe {
  height: 100%;
  flex: 1;
  display: flex;
  flex-direction: column;
  position: relative;
}

/* 奇数列：上2/3 下1/3 */
.bg-stripe:nth-child(odd) .stripe-half:first-child {
  flex: 2;
}
.bg-stripe:nth-child(odd) .stripe-half:last-child {
  flex: 1;
}

/* 偶数列：上1/3 下2/3 */
.bg-stripe:nth-child(even) .stripe-half:first-child {
  flex: 1;
}
.bg-stripe:nth-child(even) .stripe-half:last-child {
  flex: 2;
}

/* 布纹纹理叠加 */
.bg-stripe::after {
  content: '';
  position: absolute;
  inset: 0;
  background-image:
    repeating-linear-gradient(
      0deg,
      rgba(255,255,255,0.03) 0px,
      rgba(0,0,0,0.03) 1px,
      transparent 1px,
      transparent 3px
    ),
    repeating-linear-gradient(
      90deg,
      rgba(255,255,255,0.02) 0px,
      rgba(0,0,0,0.02) 1px,
      transparent 1px,
      transparent 4px
    );
  pointer-events: none;
}

.stripe-half {
  flex: 1;
}

.categories-content {
  position: relative;
  z-index: 2;
  width: 100%;
  max-width: 1300px;
  margin: 0 auto;
  padding: 40px 40px;
  display: flex;
  gap: 80px;
  align-items: center;
}

.categories-title-col {
  flex-shrink: 0;
  writing-mode: vertical-rl;
  text-orientation: mixed;
  display: flex;
  align-items: center;
  gap: 12px;
}

.cat-deco {
  width: 32px;
  height: 32px;
  filter: brightness(0) invert(1);
  opacity: 0.85;
}

.cat-deco-top {
  transform: rotate(90deg);
}

.cat-deco-bottom {
  transform: rotate(-90deg);
}

.cat-main-title {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 36px;
  color: #fff;
  letter-spacing: 8px;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.5);
}

.categories-grid {
  flex: 1;
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  grid-template-rows: repeat(2, auto);
  gap: 0;
  align-items: start;
  max-width: 900px;
}

.category-card {
  aspect-ratio: 2/3.5;
  border-radius: 4px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.4s ease;
  position: relative;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  margin: 0;
}

/* 交错排列 - 随机错落，有的紧贴有的有间距 */
.category-card:nth-child(1) { margin-top: 50px; margin-right: 6px; }
.category-card:nth-child(2) { margin-top: 150px; }
.category-card:nth-child(3) { margin-top: 20px; margin-left: 4px; }
.category-card:nth-child(4) { margin-top: 130px; margin-right: 8px; }
.category-card:nth-child(5) { margin-top: 40px; }
.category-card:nth-child(6) { margin-top: -40px; }
.category-card:nth-child(7) { margin-top: 30px; margin-left: 6px; }
.category-card:nth-child(8) { margin-top: -50px; }
.category-card:nth-child(9) { margin-top: 50px; margin-right: 4px; }
.category-card:nth-child(10) { margin-top: -30px; }

.category-card:hover {
  transform: translateY(-8px) scale(1.03);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.5);
}

.card-icon {
  width: 120px;
  height: 120px;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.card-icon img {
  width: 100%;
  height: 100%;
  object-fit: contain;
  filter: brightness(0) invert(1);
  opacity: 0.85;
}

.card-label {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 16px;
  color: rgba(255, 255, 255, 0.9);
  letter-spacing: 2px;
  text-align: center;
  padding: 0 8px;
}

/* ========== 第三屏：传承人风采 ========== */
.section-inheritors {
  height: 100vh;
  height: 100dvh;
  position: relative;
  display: flex;
  overflow: hidden;
}

/* ---- 左侧：墨绿底 ---- */
.inh-left {
  width: 45%;
  position: relative;
  overflow: hidden;
}

.inh-left-bg {
  position: absolute;
  inset: 0;
  background: #2b4a3a;
  z-index: 0;
}

/* 圆形主头像 */
.inh-circle-wrap {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  z-index: 3;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.inh-circle-outer {
  width: 340px;
  height: 340px;
  border-radius: 50%;
  border: 3px solid rgba(197, 165, 114, 0.35);
  padding: 8px;
  position: relative;
}

/* 外圈装饰 */
.inh-circle-outer::before {
  content: '';
  position: absolute;
  inset: -14px;
  border-radius: 50%;
  border: 1px solid rgba(197, 165, 114, 0.15);
  pointer-events: none;
}

.inh-circle-outer::after {
  content: '';
  position: absolute;
  inset: -28px;
  border-radius: 50%;
  border: 1px dashed rgba(197, 165, 114, 0.08);
  pointer-events: none;
}

.inh-circle-inner {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  overflow: hidden;
  box-shadow: 0 8px 40px rgba(0, 0, 0, 0.5);
}

.inh-main-photo {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: opacity 0.5s;
}

.inh-no-photo {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.3);
  color: rgba(255, 255, 255, 0.25);
  font-size: 72px;
}

/* 人物简介卡片 */
.inh-bio-card {
  margin-top: 24px;
  text-align: center;
  max-width: 320px;
}

.inh-bio-name {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 22px;
  color: #fff;
  letter-spacing: 4px;
  margin: 0 0 8px;
}

.inh-bio-title {
  display: inline-block;
  font-size: 12px;
  color: #c5a572;
  border: 1px solid rgba(197, 165, 114, 0.4);
  padding: 2px 12px;
  letter-spacing: 2px;
  margin-bottom: 8px;
}

.inh-bio-region {
  display: block;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
  margin-bottom: 10px;
  letter-spacing: 1px;
}

.inh-bio-region i {
  margin-right: 4px;
  font-size: 11px;
}

.inh-bio-text {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.55);
  line-height: 1.8;
  margin: 0;
  letter-spacing: 1px;
}

/* 小头像选择条 */
.inh-thumb-strip {
  position: absolute;
  bottom: 20px;
  right: 16px;
  z-index: 4;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.inh-thumb {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  overflow: hidden;
  border: 2px solid rgba(255, 255, 255, 0.15);
  cursor: pointer;
  transition: all 0.3s;
  flex-shrink: 0;
}

.inh-thumb.active {
  border-color: #c5a572;
  transform: scale(1.2);
  box-shadow: 0 0 12px rgba(197, 165, 114, 0.5);
}

.inh-thumb:hover { border-color: rgba(255, 255, 255, 0.5); }

.inh-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.thumb-ph {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(139, 26, 26, 0.5);
  color: #fff;
  font-size: 14px;
  font-weight: bold;
}

/* 横排标题（左侧顶部） */
.inh-title-col {
  position: absolute;
  top: 32px;
  left: 24px;
  right: 24px;
  z-index: 4;
  display: flex;
  align-items: flex-start;
  gap: 12px;
  justify-content: center;
}

.inh-deco {
  width: 24px;
  height: 24px;
  filter: brightness(0) invert(1);
  opacity: 0.85;
  flex-shrink: 0;
  margin-top: 4px;
}

.inh-deco-top { transform: none; }
.inh-deco-bottom { transform: scaleX(-1); }

.inh-main-title {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 22px;
  color: #fff;
  letter-spacing: 6px;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.5);
  margin: 0;
  text-align: center;
}

/* ---- 右侧：home3.png 背景 ---- */
.inh-right {
  width: 55%;
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: center;
  overflow: hidden;
}

.inh-right-bg {
  position: absolute;
  inset: 0;
  background: url('@/assets/home3.png') center/cover no-repeat;
  z-index: 0;
}

/* 时间线区域 */
.inh-tl-area {
  position: relative;
  z-index: 2;
  padding: 0 60px;
  display: flex;
  flex-direction: column;
  align-items: stretch;
}

/* 横线 */
.inh-tl-hline {
  width: 100%;
  height: 1px;
  background: rgba(0, 0, 0, 0.12);
  position: relative;
}

/* 人物列容器 */
.inh-tl-cols {
  display: flex;
  justify-content: space-around;
  margin-top: -1px;
}

/* 每个人物列 */
.inh-tl-col {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  padding: 0 12px;
}

/* 竖线（从横线往下） */
.inh-tl-vline {
  width: 1px;
  height: 60px;
  background: rgba(0, 0, 0, 0.1);
}

.inh-tl-col.active .inh-tl-vline {
  background: #D4282D;
  height: 80px;
}

/* 节点圆点 */
.inh-tl-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.12);
  margin: 6px 0;
  flex-shrink: 0;
}

.inh-tl-col.active .inh-tl-dot {
  background: #D4282D;
  width: 12px;
  height: 12px;
  box-shadow: 0 0 10px rgba(212, 40, 45, 0.4);
}

/* 竖排文字信息 */
.inh-tl-info {
  writing-mode: vertical-rl;
  text-orientation: mixed;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding-top: 4px;
}

.inh-tl-name {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 18px;
  color: #2C2C2C;
  letter-spacing: 6px;
  white-space: nowrap;
}

.inh-tl-col.active .inh-tl-name {
  color: #D4282D;
  font-size: 22px;
  letter-spacing: 8px;
}

.inh-tl-col:hover .inh-tl-name {
  color: #D4282D;
}

.inh-tl-sep {
  color: #c5a572;
  font-size: 14px;
}

.inh-tl-desc {
  font-size: 12px;
  color: #999;
  letter-spacing: 3px;
  white-space: nowrap;
}

.inh-tl-col.active .inh-tl-desc {
  color: #666;
}

/* 查看更多 */
.inh-more-wrap {
  position: relative;
  z-index: 2;
  text-align: center;
  margin-top: 40px;
}

.inh-more-btn {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 14px;
  color: #8B1A1A;
  background: transparent;
  border: 1px solid #8B1A1A;
  padding: 10px 36px;
  cursor: pointer;
  letter-spacing: 3px;
  transition: all 0.3s;
  position: relative;
}

.inh-more-btn::before,
.inh-more-btn::after {
  content: '';
  position: absolute;
  width: calc(100% - 14px);
  height: calc(100% - 14px);
  pointer-events: none;
}

.inh-more-btn::before {
  top: 4px; left: 4px;
  border-top: 1px solid rgba(139, 26, 26, 0.3);
  border-left: 1px solid rgba(139, 26, 26, 0.3);
}

.inh-more-btn::after {
  bottom: 4px; right: 4px;
  border-bottom: 1px solid rgba(139, 26, 26, 0.3);
  border-right: 1px solid rgba(139, 26, 26, 0.3);
}

.inh-more-btn:hover {
  background: #8B1A1A;
  color: #fff;
}

.inh-more-btn:hover::before,
.inh-more-btn:hover::after {
  border-color: rgba(255, 255, 255, 0.4);
}

.inh-more-btn i {
  margin-left: 6px;
  font-size: 12px;
}

/* ========== 页脚 ========== */
.home-footer {
  background: #f5f3f0;
}

/* 友链区域 */
.footer-friendlinks {
  border-top: 1px solid #e0dcd6;
}

.friendlinks-inner {
  max-width: 1300px;
  margin: 0 auto;
  padding: 40px 40px 32px;
  display: flex;
  gap: 60px;
  align-items: flex-start;
}

.fl-left {
  flex-shrink: 0;
  width: 280px;
  max-height: var(--fl-right-height, none);
  overflow-y: auto;
  padding-right: 12px;
  scrollbar-width: none;
}

.fl-left::-webkit-scrollbar {
  display: none;
}

.fl-right {
  flex: 1;
}

.fl-title {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 16px;
  color: #2C2C2C;
  letter-spacing: 2px;
  margin: 0 0 16px;
  padding-bottom: 10px;
  border-bottom: 1px solid #d6d0c8;
}

.fl-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.fl-item {
  font-size: 13px;
  color: #666;
  text-decoration: none;
  transition: color 0.3s;
  letter-spacing: 1px;
  line-height: 1.8;
}

.fl-item:hover {
  color: #D4282D;
}

.fl-province-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 8px 16px;
}

.fl-province {
  font-size: 13px;
  color: #666;
  text-decoration: none;
  transition: color 0.3s;
  letter-spacing: 1px;
  padding: 4px 0;
}

.fl-province:hover {
  color: #D4282D;
}



/* ========== 入场动画 ========== */

/* --- 第二屏动画 --- */

/* 标题从左滑入 */
.anim-slide-left {
  opacity: 0;
  transform: translateX(-60px);
  transition: opacity 0.8s ease, transform 0.8s ease;
}
.anim-in .anim-slide-left {
  opacity: 1;
  transform: translateX(0);
}

/* 卡片从上/下交替飞入 */
.anim-card {
  opacity: 0;
  transform: translateY(var(--card-dir, 80px));
  transition: opacity 0.7s ease var(--card-delay, 0s), transform 0.7s ease var(--card-delay, 0s);
}
.anim-in .anim-card {
  opacity: 1;
  transform: translateY(0);
}

/* 保留卡片原有的 nth-child margin 偏移 */
.anim-in .category-card:nth-child(1) { margin-top: 50px; }
.anim-in .category-card:nth-child(2) { margin-top: 150px; }
.anim-in .category-card:nth-child(3) { margin-top: 20px; }
.anim-in .category-card:nth-child(4) { margin-top: 130px; }
.anim-in .category-card:nth-child(5) { margin-top: 40px; }
.anim-in .category-card:nth-child(6) { margin-top: -40px; }
.anim-in .category-card:nth-child(7) { margin-top: 30px; }
.anim-in .category-card:nth-child(8) { margin-top: -50px; }
.anim-in .category-card:nth-child(9) { margin-top: 50px; }
.anim-in .category-card:nth-child(10) { margin-top: -30px; }

/* --- 第三屏动画 --- */

/* 左侧标题淡入下移 */
.anim-inh-title {
  opacity: 0;
  transform: translateY(-30px);
  transition: opacity 0.7s ease 0.1s, transform 0.7s ease 0.1s;
}
.anim-in .anim-inh-title {
  opacity: 1;
  transform: translateY(0);
}

/* 圆形头像 + 简介缩放淡入 */
.anim-inh-circle {
  opacity: 0;
  transform: translate(-50%, -50%) scale(0.7);
  transition: opacity 0.8s ease 0.3s, transform 0.8s ease 0.3s;
}
.anim-in .anim-inh-circle {
  opacity: 1;
  transform: translate(-50%, -50%) scale(1);
}

/* 右侧时间线列从下方依次升起 */
.anim-inh-col {
  opacity: 0;
  transform: translateY(50px);
  transition: opacity 0.6s ease var(--col-delay, 0s), transform 0.6s ease var(--col-delay, 0s);
}
.anim-in .anim-inh-col {
  opacity: 1;
  transform: translateY(0);
}

/* ========== 响应式 ========== */
@media (max-width: 1024px) {
  .categories-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  .section-inheritors { flex-direction: column; height: auto; min-height: 100vh; }
  .inh-left { width: 100%; height: 50vh; }
  .inh-right { width: 100%; min-height: 50vh; }
  .inh-center-label { left: 50%; top: auto; bottom: 0; transform: translateX(-50%); writing-mode: horizontal-tb; flex-direction: row; padding: 10px 24px; }
  .inh-circle-outer { width: 240px; height: 240px; }
  .inh-tl-area { padding: 0 30px; }
}

@media (max-width: 768px) {
  .categories-content {
    flex-direction: column;
    gap: 30px;
  }
  .categories-title-col {
    writing-mode: horizontal-tb;
  }
  .categories-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .slide-title {
    letter-spacing: 3px;
  }
  .cat-main-title {
    font-size: 22px;
    letter-spacing: 4px;
  }
  .friendlinks-inner {
    flex-direction: column;
    gap: 30px;
    padding: 24px 20px;
  }
  .fl-left {
    width: 100%;
  }
  .fl-province-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}
</style>
