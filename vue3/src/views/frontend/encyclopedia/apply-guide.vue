<template>
  <div class="apply-guide-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <span>百科</span>
          <span class="separator">&gt;</span>
          <span class="current">申报指南</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">申报指南</span>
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

    <!-- 四个Tab按钮 -->
    <div class="guide-tabs">
      <button
        v-for="tab in tabs"
        :key="tab.subType"
        class="guide-tab-btn"
        :class="{ active: activeTab === tab.subType }"
        @click="switchTab(tab.subType)"
      >{{ tab.label }}</button>
    </div>

    <!-- 内容卡片区域 -->
    <div class="guide-content" v-if="currentGuide">
      <div class="guide-card">
        <!-- 左侧索引 -->
        <div class="card-left">
          <div
            v-for="(section, idx) in sections"
            :key="section.key"
            class="index-item"
            :class="{ active: activeSection === section.key }"
            @click="scrollToSection(section.key)"
          >
            <div class="index-number">{{ String(idx + 1).padStart(2, '0') }}</div>
            <div class="index-label">{{ section.label }}</div>
          </div>
        </div>
        <!-- 右侧内容 -->
        <div class="card-right" ref="contentRef" @scroll="handleScroll">
          <div ref="procedureRef" class="content-section" data-key="procedure">
            <div class="section-content rich-content" v-html="formatText(currentGuide.procedureText)"></div>
          </div>
          <div ref="materialRef" class="content-section" data-key="material">
            <div class="section-content rich-content" v-html="formatText(currentGuide.materialText)"></div>
          </div>
          <div ref="requirementRef" class="content-section" data-key="requirement">
            <div class="section-content rich-content" v-html="formatText(currentGuide.requirementText)"></div>
          </div>
        </div>
      </div>
    </div>
    <div v-else class="guide-empty">
      <a-spin v-if="loading" />
      <a-empty v-else description="暂无数据" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { getEncyclopediaByType } from '@/api/EncyclopediaApi'

const tabs = [
  { subType: 1, label: '联合国教科文项目' },
  { subType: 2, label: '国家级非遗代表性项目' },
  { subType: 3, label: '国家级非遗代表性传承人' },
  { subType: 4, label: '国家级文化生态保护区' },
]

const sections = [
  { key: 'procedure', label: '相关程序' },
  { key: 'material', label: '所需材料' },
  { key: 'requirement', label: '工作要求' },
]

const activeTab = ref(1)
const activeSection = ref('procedure')
const loading = ref(false)
const guideList = ref([])
const contentRef = ref(null)
const procedureRef = ref(null)
const materialRef = ref(null)
const requirementRef = ref(null)

const currentGuide = computed(() => {
  return guideList.value.find(g => g.subType === activeTab.value) || null
})

const formatText = (text) => {
  if (!text) return ''
  return text.replace(/\n/g, '<br/>')
}

const fetchData = async () => {
  loading.value = true
  try {
    const data = await getEncyclopediaByType({ type: 1 })
    guideList.value = data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const switchTab = (subType) => {
  activeTab.value = subType
  activeSection.value = 'procedure'
  nextTick(() => {
    if (contentRef.value) contentRef.value.scrollTop = 0
  })
}

const scrollToSection = (key) => {
  activeSection.value = key
  const refMap = { procedure: procedureRef, material: materialRef, requirement: requirementRef }
  const el = refMap[key]?.value
  if (el && contentRef.value) {
    contentRef.value.scrollTo({
      top: el.offsetTop - contentRef.value.offsetTop,
      behavior: 'smooth'
    })
  }
}

const handleScroll = () => {
  if (!contentRef.value) return
  const container = contentRef.value
  const scrollTop = container.scrollTop
  const refs = [
    { key: 'procedure', el: procedureRef.value },
    { key: 'material', el: materialRef.value },
    { key: 'requirement', el: requirementRef.value },
  ]
  for (let i = refs.length - 1; i >= 0; i--) {
    if (refs[i].el && refs[i].el.offsetTop - container.offsetTop <= scrollTop + 10) {
      activeSection.value = refs[i].key
      break
    }
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.apply-guide-page {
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
.guide-tabs {
  max-width: 1200px;
  margin: 30px auto 0;
  padding: 0 20px;
  display: flex;
  gap: 0;
  justify-content: center;
}
.guide-tab-btn {
  flex: 1;
  max-width: 280px;
  padding: 14px 20px;
  border: 1px solid #d4c5b2;
  background: #fff;
  color: #666;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.3s;
  letter-spacing: 1px;
}
.guide-tab-btn:first-child {
  border-radius: 4px 0 0 4px;
}
.guide-tab-btn:last-child {
  border-radius: 0 4px 4px 0;
}
.guide-tab-btn + .guide-tab-btn {
  border-left: none;
}
.guide-tab-btn.active {
  background: #8B1A1A;
  color: #fff;
  border-color: #8B1A1A;
}
.guide-tab-btn:hover:not(.active) {
  background: #f9f5f0;
  color: #8B1A1A;
}

/* 内容卡片 */
.guide-content {
  max-width: 1200px;
  margin: 30px auto 60px;
  padding: 0 20px;
}
.guide-card {
  display: flex;
  min-height: 500px;
  border-radius: 6px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}

/* 左侧索引 */
.card-left {
  width: 180px;
  flex-shrink: 0;
  background: url('@/assets/baike-apply/card-left.png') repeat-y center / cover;
  display: flex;
  flex-direction: column;
  padding: 30px 0;
  gap: 10px;
}
.index-item {
  padding: 20px 24px;
  cursor: pointer;
  transition: all 0.3s;
  text-align: center;
}
.index-item:hover {
  background: rgba(255,255,255,0.1);
}
.index-item.active {
  background: rgba(255,255,255,0.15);
}
.index-number {
  font-size: 28px;
  font-weight: bold;
  color: rgba(255,255,255,0.9);
  font-family: 'Georgia', serif;
  line-height: 1;
  margin-bottom: 8px;
}
.index-label {
  font-size: 14px;
  color: rgba(255,255,255,0.85);
  letter-spacing: 2px;
}

/* 右侧内容 */
.card-right {
  flex: 1;
  background: url('@/assets/baike-apply/card-right.png') repeat center / cover;
  padding: 40px 50px;
  max-height: 600px;
  overflow-y: auto;
  scroll-behavior: smooth;
}
.card-right::-webkit-scrollbar {
  width: 6px;
}
.card-right::-webkit-scrollbar-thumb {
  background: rgba(139, 26, 26, 0.3);
  border-radius: 3px;
}
.card-right::-webkit-scrollbar-track {
  background: transparent;
}
.content-section {
  margin-bottom: 40px;
}
.content-section:last-child {
  margin-bottom: 0;
}
.section-content {
  font-size: 14px;
  line-height: 2;
  color: rgba(255, 255, 255, 0.92);
  text-align: justify;
}

/* 空状态 */
.guide-empty {
  max-width: 1200px;
  margin: 60px auto;
  text-align: center;
  padding: 80px 0;
}
</style>
