<template>
  <div class="course-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <router-link to="/course">课程</router-link>
          <span class="separator">&gt;</span>
          <span class="current">{{ course?.title || '课程详情' }}</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">{{ course?.title || '课程详情' }}</span>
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
    <div v-else-if="course" class="page-body">
      <!-- 元信息条 -->
      <div class="meta-bar">
        <span v-if="course.level" class="meta-tag level-tag"><i class="fas fa-signal"></i> {{ getCourseLevelName(course.level) }}</span>
        <span class="meta-tag"><i class="fas fa-circle" :style="{ color: course.status === 1 ? '#52c41a' : '#999' }"></i> {{ course.statusName }}</span>
        <span class="meta-tag"><i class="fas fa-book"></i> {{ chapters.length }} 章节</span>
        <span class="meta-tag"><i class="fas fa-calendar-alt"></i> {{ formatDate(course.createTime) }}</span>
      </div>

      <!-- 上部：课程简介(左) + 课程信息(右)，等高0间距 -->
      <div class="detail-top">
        <div class="desc-col">
          <div class="info-card desc-card">
            <h3 class="card-heading">课程简介</h3>
            <div class="desc-scroll">
              <p class="desc-body">{{ course.description || '暂无课程简介' }}</p>
            </div>
          </div>
        </div>
        <div class="info-col">
          <div class="info-card info-summary-card">
            <h3 class="card-heading">课程信息</h3>
            <div class="info-scroll">
              <div class="info-items">
                <div class="info-row">
                  <span class="info-label">难度等级</span>
                  <span class="info-value">{{ getCourseLevelName(course.level) }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">课程状态</span>
                  <span class="info-value">{{ course.statusName || '-' }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">章节数量</span>
                  <span class="info-value">{{ chapters.length }} 章</span>
                </div>
                <div class="info-row">
                  <span class="info-label">创建时间</span>
                  <span class="info-value">{{ formatDate(course.createTime) }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 课程目录 -->
      <div class="section-wrap">
        <h2 class="section-heading">课程目录</h2>
        <div v-if="chapters.length > 0" class="chapter-list">
          <div v-for="(chapter, index) in chapters" :key="chapter.id" class="chapter-item" @click="playChapter(chapter)">
            <div class="chapter-number">{{ index + 1 }}</div>
            <div class="chapter-info">
              <h4 class="chapter-title">{{ chapter.title }}</h4>
              <p v-if="chapter.content" class="chapter-desc">{{ chapter.content.substring(0, 80) }}{{ chapter.content.length > 80 ? '...' : '' }}</p>
            </div>
            <div class="chapter-action">
              <i v-if="chapter.videoFiles && chapter.videoFiles.length > 0" class="fas fa-play-circle"></i>
              <i v-else class="fas fa-file-alt"></i>
            </div>
          </div>
        </div>
        <div v-else class="empty-hint" style="text-align:center;padding:40px 0;">暂无章节</div>
      </div>

      <!-- 学习须知 -->
      <div class="desc-full">
        <h3 class="card-heading">学习须知</h3>
        <ul class="notice-list">
          <li>课程章节按顺序学习效果更佳</li>
          <li>建议准备好笔记本记录重点</li>
          <li>遇到问题可在线咨询老师</li>
          <li>完成所有章节可获得证书</li>
        </ul>
      </div>

      <!-- 返回 -->
      <div class="back-row">
        <button class="filter-tag" @click="$router.push('/course')"><i class="fas fa-arrow-left"></i> 返回列表</button>
      </div>
    </div>

    <!-- 未找到 -->
    <div v-else class="page-body not-found-body">
      <i class="fas fa-exclamation-triangle not-found-icon"></i>
      <p>未找到该课程</p>
      <button class="filter-tag" @click="$router.push('/course')">返回列表</button>
    </div>

    <!-- 章节详情弹窗 -->
    <a-modal v-model:open="isChapterModalVisible" :title="currentChapter?.title" width="800px" :footer="null">
      <div class="chapter-detail">
        <div v-if="currentChapter?.videoFiles && currentChapter.videoFiles.length > 0" class="chapter-video">
          <video v-for="video in currentChapter.videoFiles" :key="video.id" :src="getVideoUrl(video.filePath)" controls preload="metadata" class="video-player">
            <p>您的浏览器不支持视频播放</p>
          </video>
        </div>
        <div v-else class="no-video-tip"><i class="fas fa-file-alt"></i><p>本章节暂无视频内容</p></div>
        <div class="chapter-content-detail">
          <h3 class="card-heading">章节内容</h3>
          <div class="content-text">{{ currentChapter?.content || '暂无文字内容' }}</div>
        </div>
      </div>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { getCourseDetail, getCourseChapters } from '@/api/CourseApi'
import { getCourseLevelName } from '@/config/courseLevel'
import '@/styles/scroll-header.css'

const route = useRoute()
const router = useRouter()
const course = ref(null)
const chapters = ref([])
const loading = ref(false)
const isChapterModalVisible = ref(false)
const currentChapter = ref(null)

function formatDate(dateStr) {
  if (!dateStr) return ''
  try { const d = new Date(dateStr); return `${d.getFullYear()}年${d.getMonth()+1}月${d.getDate()}日` } catch { return '' }
}
function getVideoUrl(filePath) {
  if (!filePath) return ''
  if (filePath.startsWith('http')) return filePath
  return filePath.startsWith('/') ? filePath : '/' + filePath
}

function loadDetail() {
  loading.value = true
  getCourseDetail({ courseId: route.params.id }, {
    onSuccess: (data) => {
      course.value = data
      if (data.chapters && data.chapters.length > 0) { chapters.value = data.chapters }
      else { loadChapters() }
      loading.value = false
    },
    onError: () => { loading.value = false; message.error('加载失败'); router.back() }
  })
}
function loadChapters() {
  getCourseChapters({ courseId: route.params.id }, {
    onSuccess: (data) => { chapters.value = data || [] }
  })
}
function playChapter(chapter) { currentChapter.value = chapter; isChapterModalVisible.value = true }
onMounted(() => loadDetail())
</script>

<style scoped>
.course-detail-page { min-height: 100vh; }

/* 元信息条 */
.meta-bar { display: flex; align-items: center; justify-content: center; gap: 20px; flex-wrap: wrap; margin-bottom: 32px; }
.meta-tag { display: inline-flex; align-items: center; gap: 6px; font-size: 13px; color: #999; }
.meta-tag i { color: #D4282D; font-size: 12px; }
.meta-tag.level-tag { background: #8B1A1A; color: #fff; padding: 3px 14px; font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; letter-spacing: 1px; }
.meta-tag.level-tag i { color: rgba(255,255,255,0.7); }

/* 主体布局 */
.detail-top { display: flex; gap: 0; margin-bottom: 24px; height: 350px; }
.desc-col { flex: 3; min-width: 0; height: 350px; display: flex; flex-direction: column; }
.info-col { flex: 3; min-width: 0; height: 350px; display: flex; flex-direction: column; }

/* 课程简介卡片(左) */
.desc-card { flex: 1; display: flex; flex-direction: column; overflow: hidden; height: 350px; box-sizing: border-box; }
.desc-scroll { flex: 1; overflow-y: auto; min-height: 0; margin-right: -24px; padding-right: 24px; }
.desc-scroll::-webkit-scrollbar { width: 0; display: none; }
.desc-scroll { scrollbar-width: none; }
.desc-card .desc-body { font-size: 14px; line-height: 2; color: #555; text-align: justify; margin: 0; }

/* 信息卡片 */
.info-card { border: 1px solid #e8e0d4; background: #fff; padding: 24px; position: relative; }
.info-summary-card { flex: 1; display: flex; flex-direction: column; overflow: hidden; height: 350px; box-sizing: border-box; background: url('@/assets/abstract.jpg') center/cover no-repeat; border-color: #3a2a1a; }
.info-summary-card .card-heading { color: rgba(255,255,255,0.9); border-bottom-color: rgba(255,255,255,0.15); font-size: 18px; letter-spacing: 4px; }
.info-summary-card .card-heading::after { background: #c5a572; }
.info-scroll { flex: 1; overflow-y: auto; min-height: 0; margin-right: -24px; padding-right: 24px; }
.info-scroll::-webkit-scrollbar { width: 0; display: none; }
.info-scroll { scrollbar-width: none; }

/* 信息行 */
.info-items { display: flex; flex-direction: column; justify-content: center; }
.info-row { display: flex; align-items: baseline; padding: 14px 0; border-bottom: 1px solid rgba(255,255,255,0.08); }
.info-row:last-child { border-bottom: none; }
.info-label { flex-shrink: 0; width: 80px; font-size: 14px; color: rgba(255,255,255,0.5); letter-spacing: 2px; font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; }
.info-value { flex: 1; font-size: 16px; color: rgba(255,255,255,0.9); letter-spacing: 1px; }

/* 卡片标题 */
.card-heading { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; font-size: 16px; color: #2C2C2C; margin: 0 0 16px 0; padding-bottom: 12px; border-bottom: 1px solid #f0ebe3; letter-spacing: 3px; position: relative; }
.card-heading::after { content: ''; position: absolute; bottom: -1px; left: 0; width: 40px; height: 2px; background: #D4282D; }

/* 详细介绍全宽 */
.desc-full { border: 1px solid #e8e0d4; background: #fff; padding: 24px; margin-bottom: 24px; }
.desc-body { font-size: 14px; line-height: 2; color: #555; text-align: justify; }
.empty-hint { color: #ccc; font-size: 14px; }

/* 报名须知 */
.notice-list { padding-left: 20px; margin: 0; }
.notice-list li { font-size: 14px; color: #555; line-height: 2.2; }

/* 区块标题 */
.section-wrap { margin-bottom: 24px; }
.section-heading { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; font-size: 20px; color: #2C2C2C; text-align: center; letter-spacing: 6px; margin: 0 0 28px 0; padding-bottom: 16px; position: relative; }
.section-heading::after { content: ''; position: absolute; bottom: 0; left: 50%; transform: translateX(-50%); width: 60px; height: 2px; background: #D4282D; }

/* 章节列表 */
.chapter-list { display: flex; flex-direction: column; gap: 0; }
.chapter-item { display: flex; align-items: center; padding: 18px 20px; border: 1px solid #e8e0d4; border-bottom: none; background: #fff; cursor: pointer; }
.chapter-item:last-child { border-bottom: 1px solid #e8e0d4; }
.chapter-item:hover { background: #faf8f3; }
.chapter-number { width: 36px; height: 36px; background: #8B1A1A; color: #fff; display: flex; align-items: center; justify-content: center; font-weight: 700; margin-right: 18px; font-size: 15px; font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; flex-shrink: 0; }
.chapter-info { flex: 1; min-width: 0; }
.chapter-title { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; font-size: 15px; color: #2C2C2C; margin: 0 0 4px; letter-spacing: 1px; }
.chapter-desc { font-size: 13px; color: #999; margin: 0; line-height: 1.6; }
.chapter-action { font-size: 20px; color: #D4282D; flex-shrink: 0; margin-left: 16px; }

/* 返回 */
.back-row { text-align: center; padding-top: 16px; }
.back-row .filter-tag i { margin-right: 6px; }

/* 未找到 */
.not-found-body { text-align: center; padding-top: 100px; padding-bottom: 100px; }
.not-found-icon { font-size: 64px; color: #d4d4d4; display: block; margin-bottom: 16px; }
.not-found-body p { font-size: 16px; color: #999; margin-bottom: 24px; letter-spacing: 2px; }

/* 章节弹窗 */
.chapter-detail .chapter-video { margin-bottom: 24px; }
.video-player { width: 100%; max-height: 400px; background: #000; display: block; }
.no-video-tip { background: #faf8f3; padding: 60px 20px; text-align: center; margin-bottom: 24px; border: 1px solid #e8e0d4; }
.no-video-tip i { font-size: 48px; color: #ccc; margin-bottom: 16px; display: block; }
.no-video-tip p { font-size: 14px; color: #999; margin: 0; }
.chapter-content-detail { border: 1px solid #e8e0d4; padding: 20px; background: #fff; }
.content-text { font-size: 14px; line-height: 2; color: #555; white-space: pre-wrap; }

/* 响应式 */
@media (max-width: 1024px) {
  .detail-top { flex-direction: column; height: auto; }
  .desc-col { height: auto; }
  .desc-card { height: auto; max-height: 200px; }
  .info-col { height: auto; }
  .info-summary-card { height: auto; max-height: 300px; }
}
@media (max-width: 768px) {
  .meta-bar { gap: 12px; }
}
</style>
