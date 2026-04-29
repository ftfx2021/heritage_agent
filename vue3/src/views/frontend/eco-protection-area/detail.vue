<template>
  <div class="eco-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <router-link to="/eco-protection-area">国家级文化生态保护区</router-link>
          <span class="separator">&gt;</span>
          <span class="current">{{ detailData?.name || '详情' }}</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">{{ detailData?.name || '详情' }}</span>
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

    <!-- 内容区 -->
    <div class="page-body">
      <a-spin :spinning="loading">
        <div v-if="detailData" class="detail-card">
          <div class="detail-card-inner">
            <!-- 基本信息 -->
            <div class="info-grid">
              <div class="info-item">
                <span class="info-label">地区</span>
                <span class="info-value">{{ detailData.region || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">实验区批复时间</span>
                <span class="info-value">{{ detailData.experimentApprovalTime || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">总体规划批复时间</span>
                <span class="info-value">{{ detailData.planApprovalTime || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">保护区批复时间</span>
                <span class="info-value">{{ detailData.areaApprovalTime || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">县级单位数</span>
                <span class="info-value">{{ detailData.countyUnitCount ?? '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">国家级项目数</span>
                <span class="info-value">{{ detailData.nationalProjectCount ?? '-' }}</span>
              </div>
            </div>

            <!-- 介绍 -->
            <div v-if="detailData.introduction" class="detail-section">
              <h3 class="section-title">介绍</h3>
              <div class="detail-content rich-content" v-html="detailData.introduction"></div>
            </div>
          </div>
        </div>
        <div v-else-if="!loading" class="page-empty">
          <i class="fas fa-shield-alt" style="font-size:48px;color:#ddd"></i>
          <p>保护区不存在</p>
          <a-button @click="$router.push('/eco-protection-area')">返回列表</a-button>
        </div>
      </a-spin>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getEcoProtectionAreaById } from '@/api/EcoProtectionAreaApi'
import '@/styles/scroll-header.css'

const route = useRoute()
const loading = ref(false)
const detailData = ref(null)

onMounted(() => {
  const id = route.params.id
  if (id) {
    loading.value = true
    getEcoProtectionAreaById(id, {
      onSuccess: (data) => { detailData.value = data; loading.value = false },
      onError: () => { loading.value = false }
    })
  }
})
</script>

<style scoped>
.eco-detail-page {
  min-height: 100vh;
}

.detail-card {
  max-width: 900px;
  margin: 0 auto;
  background: #fff;
  border: 1px solid #e8e0d4;
  position: relative;
}

.detail-card::before,
.detail-card::after {
  content: '';
  position: absolute;
  width: calc(100% - 16px);
  height: calc(100% - 16px);
  pointer-events: none;
}

.detail-card::before {
  top: 4px; left: 4px;
  border-top: 1px solid #e8e0d4;
  border-left: 1px solid #e8e0d4;
}

.detail-card::after {
  bottom: 4px; right: 4px;
  border-bottom: 1px solid #e8e0d4;
  border-right: 1px solid #e8e0d4;
}

.detail-card-inner {
  padding: 40px 48px;
}

/* 信息网格 */
.info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 32px;
  padding-bottom: 28px;
  border-bottom: 1px solid #e8e0d4;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.info-label {
  font-size: 12px;
  color: #999;
  letter-spacing: 1px;
}

.info-value {
  font-size: 15px;
  color: #2C2C2C;
  font-weight: 500;
}

/* 介绍区域 */
.detail-section {
  margin-top: 8px;
}

.section-title {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 18px;
  color: #2C2C2C;
  letter-spacing: 2px;
  margin: 0 0 16px;
  padding-bottom: 10px;
  border-bottom: 1px solid #e8e0d4;
}

.detail-content {
  line-height: 2;
  font-size: 15px;
  color: #333;
}

.detail-content :deep(p) {
  margin: 8px 0;
  text-indent: 2em;
  text-align: justify;
}

.detail-content :deep(h2),
.detail-content :deep(h3) {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  color: #2C2C2C;
}

.page-empty {
  text-align: center;
  padding: 80px 0;
}

.page-empty p {
  margin: 16px 0;
  color: #999;
}

@media (max-width: 768px) {
  .detail-card-inner { padding: 24px 20px; }
  .info-grid { grid-template-columns: repeat(2, 1fr); }
}
</style>
