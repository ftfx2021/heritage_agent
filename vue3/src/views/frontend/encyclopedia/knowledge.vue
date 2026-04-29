<template>
  <div class="knowledge-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <span>百科</span>
          <span class="separator">&gt;</span>
          <span class="current">知识窗</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">知识窗</span>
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

    <!-- 分类Tab -->
    <div class="knowledge-tabs">
      <button
        v-for="tab in tabs"
        :key="tab.subType"
        class="knowledge-tab-btn"
        :class="{ active: activeTab === tab.subType }"
        @click="switchTab(tab.subType)"
      >{{ tab.label }}</button>
    </div>

    <!-- 知识列表 -->
    <div class="knowledge-list">
      <a-spin :spinning="loading">
        <div v-if="filteredList.length > 0" class="list-wrapper">
          <div
            v-for="(item, idx) in filteredList"
            :key="item.id"
            class="knowledge-item"
            :class="{ expanded: expandedId === item.id }"
          >
            <!-- 折叠头部 -->
            <div class="item-header" @click="toggleExpand(item.id)">
              <div class="item-left">
                <span class="item-number">{{ String(idx + 1).padStart(2, '0') }}</span>
                <span class="item-title">{{ item.title }}</span>
              </div>
              <div class="item-right">
                <span class="item-keywords" v-if="item.keywords">关键词：{{ item.keywords }}</span>
                <span class="expand-icon" :class="{ rotated: expandedId === item.id }">
                  <svg width="14" height="14" viewBox="0 0 14 14" fill="none">
                    <path d="M3.5 5.25L7 8.75L10.5 5.25" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
                  </svg>
                </span>
              </div>
            </div>
            <!-- 展开内容 -->
            <transition name="expand">
              <div v-if="expandedId === item.id" class="item-content">
                <div class="content-body rich-content" v-html="formatText(item.content)"></div>
              </div>
            </transition>
          </div>
        </div>
        <a-empty v-else-if="!loading" description="暂无数据" style="padding: 80px 0;" />
      </a-spin>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getEncyclopediaByType } from '@/api/EncyclopediaApi'

const tabs = [
  { subType: 1, label: '专业知识' },
  { subType: 2, label: '工作指南' },
]

const activeTab = ref(1)
const loading = ref(false)
const knowledgeList = ref([])
const expandedId = ref(null)

const filteredList = computed(() => {
  return knowledgeList.value.filter(item => item.subType === activeTab.value)
})

const formatText = (text) => {
  if (!text) return ''
  return text.replace(/\n/g, '<br/>')
}

const fetchData = async () => {
  loading.value = true
  try {
    const data = await getEncyclopediaByType({ type: 2 })
    knowledgeList.value = data || []
    // 默认展开第一条
    if (knowledgeList.value.length > 0) {
      const firstOfTab = knowledgeList.value.find(item => item.subType === activeTab.value)
      if (firstOfTab) expandedId.value = firstOfTab.id
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const switchTab = (subType) => {
  activeTab.value = subType
  // 切换tab时默认展开第一条
  const firstOfTab = knowledgeList.value.find(item => item.subType === subType)
  expandedId.value = firstOfTab ? firstOfTab.id : null
}

const toggleExpand = (id) => {
  expandedId.value = expandedId.value === id ? null : id
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.knowledge-page {
  min-height: 100vh;
  background: #f5f0eb;
}

.page-header {
  background: #fff;
  padding: 20px 0 0;
}
.page-header-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}
.page-breadcrumb {
  font-size: 13px;
  color: #999;
  margin-bottom: 18px;
}
.page-breadcrumb a {
  color: #999;
  text-decoration: none;
}
.page-breadcrumb a:hover {
  color: #8B1A1A;
}
.page-breadcrumb .separator {
  margin: 0 6px;
  color: #ccc;
}
.page-breadcrumb .current {
  color: #333;
}
.page-title-row {
  text-align: center;
  padding-bottom: 24px;
}
.page-title {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  font-size: 28px;
  font-weight: bold;
  color: #2C2C2C;
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  letter-spacing: 6px;
  margin: 0;
}
.deco img {
  height: 24px;
}
.deco-right img {
  transform: scaleX(-1);
}
.title-divider {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-top: 10px;
}
.divider-ornament {
  height: 12px;
}
.divider-line {
  width: 120px;
  height: 1px;
  background: #d4c5b2;
}

/* Tab按钮 */
.knowledge-tabs {
  max-width: 1200px;
  margin: 30px auto 0;
  padding: 0 20px;
  display: flex;
  gap: 0;
  justify-content: center;
}
.knowledge-tab-btn {
  min-width: 180px;
  padding: 12px 40px;
  border: 1px solid #d4c5b2;
  background: #fff;
  color: #666;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.3s;
  letter-spacing: 1px;
}
.knowledge-tab-btn:first-child {
  border-radius: 4px 0 0 4px;
}
.knowledge-tab-btn:last-child {
  border-radius: 0 4px 4px 0;
  border-left: none;
}
.knowledge-tab-btn.active {
  background: #8B1A1A;
  color: #fff;
  border-color: #8B1A1A;
}
.knowledge-tab-btn:hover:not(.active) {
  background: #f9f5f0;
  color: #8B1A1A;
}

/* 知识列表 */
.knowledge-list {
  max-width: 1200px;
  margin: 30px auto 60px;
  padding: 0 20px;
}
.list-wrapper {
  display: flex;
  flex-direction: column;
  gap: 0;
}
.knowledge-item {
  background: #fff;
  border: 1px solid #e8e0d4;
  border-bottom: none;
  transition: all 0.3s;
}
.knowledge-item:last-child {
  border-bottom: 1px solid #e8e0d4;
}
.knowledge-item.expanded {
  border-color: #d4c5b2;
}

/* 折叠头部 */
.item-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 30px;
  cursor: pointer;
  transition: background 0.2s;
}
.item-header:hover {
  background: #faf8f5;
}
.item-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.item-number {
  font-size: 20px;
  font-weight: bold;
  color: #8B1A1A;
  font-family: 'Georgia', serif;
  min-width: 32px;
}
.item-title {
  font-size: 15px;
  color: #333;
  font-weight: 500;
}
.item-right {
  display: flex;
  align-items: center;
  gap: 16px;
}
.item-keywords {
  font-size: 13px;
  color: #999;
}
.expand-icon {
  color: #999;
  transition: transform 0.3s;
  display: flex;
  align-items: center;
}
.expand-icon.rotated {
  transform: rotate(180deg);
}

/* 展开内容 */
.item-content {
  padding: 0 30px 24px 78px;
  border-top: 1px solid #f0ebe4;
}
.content-body {
  font-size: 14px;
  line-height: 2;
  color: #555;
  text-align: justify;
  padding-top: 16px;
}

/* 展开动画 */
.expand-enter-active,
.expand-leave-active {
  transition: all 0.3s ease;
  overflow: hidden;
}
.expand-enter-from,
.expand-leave-to {
  opacity: 0;
  max-height: 0;
  padding-top: 0;
  padding-bottom: 0;
}
.expand-enter-to,
.expand-leave-from {
  opacity: 1;
  max-height: 2000px;
}
</style>
