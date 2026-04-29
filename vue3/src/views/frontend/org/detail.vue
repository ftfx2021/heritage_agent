<template>
  <div class="org-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <router-link to="/org">机构</router-link>
          <span class="separator">&gt;</span>
          <span class="current">{{ orgData?.name || '机构详情' }}</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">{{ orgData?.name || '机构详情' }}</span>
            <span class="deco deco-right"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
          </h1>
          <div class="title-divider">
            <img src="@/assets/icons/line-left.svg" class="divider-ornament" alt="" />
            <span class="divider-line"></span>
            <img src="@/assets/icons/line-right.svg" class="divider-ornament" alt="" />
          </div>
          <div v-if="orgData?.categoryName" class="page-subtitle">{{ orgData.categoryName }}</div>
        </div>
      </div>
    </div>

    <!-- 内容区 -->
    <div class="page-body">
      <a-spin :spinning="loading">
        <div v-if="orgData" class="detail-card">
          <div class="detail-card-inner">
            <!-- 富文本内容 -->
            <div class="detail-content rich-content" v-html="orgData.introduction"></div>
          </div>
        </div>
        <div v-else-if="!loading" class="page-empty">
          <i class="fas fa-university" style="font-size:48px;color:#ddd"></i>
          <p>机构不存在</p>
          <a-button @click="$router.push('/org')">返回列表</a-button>
        </div>
      </a-spin>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getOrganizationById } from '@/api/OrganizationApi'
import '@/styles/scroll-header.css'

const route = useRoute()
const loading = ref(false)
const orgData = ref(null)

onMounted(() => {
  const id = route.params.id
  if (id) {
    loading.value = true
    getOrganizationById(id, {
      onSuccess: (data) => { orgData.value = data; loading.value = false },
      onError: () => { loading.value = false }
    })
  }
})
</script>

<style scoped>
.org-detail-page {
  min-height: 100vh;
}

.page-subtitle {
  text-align: center;
  margin-top: 12px;
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 14px;
  color: #8B4513;
  letter-spacing: 2px;
}

.detail-card {
  max-width: 900px;
  margin: 0 auto;
  background: #fff;
  border: 1px solid #e8e0d4;
  position: relative;
}

/* 四角装饰 */
.detail-card::before,
.detail-card::after {
  content: '';
  position: absolute;
  width: calc(100% - 16px);
  height: calc(100% - 16px);
  pointer-events: none;
}

.detail-card::before {
  top: 4px;
  left: 4px;
  border-top: 1px solid #e8e0d4;
  border-left: 1px solid #e8e0d4;
}

.detail-card::after {
  bottom: 4px;
  right: 4px;
  border-bottom: 1px solid #e8e0d4;
  border-right: 1px solid #e8e0d4;
}

.detail-card-inner {
  padding: 40px 48px;
}

/* 富文本内容 */
.detail-content {
  line-height: 2;
  font-size: 15px;
  color: #333;
}

.detail-content :deep(h2) {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 22px;
  margin: 28px 0 14px;
  color: #2C2C2C;
  letter-spacing: 2px;
}

.detail-content :deep(h3) {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 18px;
  margin: 24px 0 12px;
  color: #2C2C2C;
  letter-spacing: 1px;
}

.detail-content :deep(h4) {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 16px;
  margin: 20px 0 10px;
  color: #2C2C2C;
}

.detail-content :deep(p) {
  margin: 8px 0;
  text-indent: 2em;
  text-align: justify;
}

.detail-content :deep(ol),
.detail-content :deep(ul) {
  padding-left: 2em;
  margin: 8px 0;
}

.detail-content :deep(li) {
  margin: 4px 0;
}

.detail-content :deep(a) {
  color: #8B1A1A;
  text-decoration: none;
  border-bottom: 1px solid rgba(139, 26, 26, 0.2);
  transition: all 0.3s;
}

.detail-content :deep(a:hover) {
  color: #D4282D;
  border-bottom-color: #D4282D;
}

.detail-content :deep(strong) {
  color: #2C2C2C;
}

.detail-content :deep(em) {
  color: #999;
  font-style: normal;
  font-size: 13px;
}

@media (max-width: 768px) {
  .detail-card-inner {
    padding: 24px 20px;
  }
}
</style>
