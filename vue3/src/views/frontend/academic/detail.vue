<template>
  <div class="academic-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <router-link to="/academic">学术</router-link>
          <span class="separator">&gt;</span>
          <span class="current">{{ academicData?.title || '详情' }}</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">{{ academicData?.title || '详情' }}</span>
            <span class="deco deco-right"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
          </h1>
          <div class="title-divider">
            <img src="@/assets/icons/line-left.svg" class="divider-ornament" alt="" />
            <span class="divider-line"></span>
            <img src="@/assets/icons/line-right.svg" class="divider-ornament" alt="" />
          </div>
          <div v-if="academicData" class="page-subtitle">
            <span>{{ academicData.categoryDesc }}</span>
            <span class="meta-sep">·</span>
            <span>{{ formatDate(academicData.createTime) }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 内容区 -->
    <div class="page-body">
      <a-spin :spinning="loading">
        <div v-if="academicData" class="detail-card">
          <div class="detail-card-inner">
            <div class="detail-meta" v-if="academicData.source || academicData.author">
              <span v-if="academicData.source">来源：{{ academicData.source }}</span>
              <span v-if="academicData.author" style="margin-left: 24px">作者：{{ academicData.author }}</span>
            </div>
            <div v-if="academicData.summary" class="detail-summary">{{ academicData.summary }}</div>
            <div class="detail-content rich-content" v-html="academicData.content"></div>
          </div>
        </div>
        <div v-else-if="!loading" class="page-empty">
          <i class="fas fa-book-open" style="font-size:48px;color:#ddd"></i>
          <p>内容不存在</p>
          <a-button @click="$router.push('/academic')">返回列表</a-button>
        </div>
      </a-spin>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getAcademicById } from '@/api/AcademicApi'
import '@/styles/scroll-header.css'

const route = useRoute()
const loading = ref(false)
const academicData = ref(null)

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  try { const d = new Date(dateStr); return `${d.getFullYear()}年${d.getMonth()+1}月${d.getDate()}日` } catch { return '' }
}

onMounted(async () => {
  const id = route.params.id
  if (id) {
    loading.value = true
    try {
      academicData.value = await getAcademicById(id, { showDefaultMsg: false })
    } finally { loading.value = false }
  }
})
</script>

<style scoped>
.page-subtitle {
  text-align: center;
  margin-top: 12px;
  font-size: 14px;
  color: #999;
}

.page-subtitle .meta-sep {
  margin: 0 8px;
}

.detail-card {
  background: #fff;
  border: 1px solid #e8e0d4;
  padding: 40px;
}

.detail-card-inner {
  max-width: 800px;
  margin: 0 auto;
}

.detail-cover {
  margin-bottom: 24px;
  text-align: center;
}

.detail-cover img {
  max-width: 100%;
  max-height: 400px;
  object-fit: contain;
}

.detail-meta {
  font-size: 14px;
  color: #999;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0ebe5;
}

.detail-summary {
  font-size: 15px;
  color: #666;
  line-height: 1.8;
  margin-bottom: 24px;
  padding: 16px;
  background: #faf8f5;
  border-left: 3px solid #D4282D;
}

.detail-content {
  font-size: 15px;
  color: #333;
  line-height: 1.9;
}

.detail-content :deep(img) {
  max-width: 100%;
  height: auto;
}

@media (max-width: 768px) {
  .detail-card { padding: 20px; }
}
</style>
