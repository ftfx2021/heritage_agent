<template>
  <div class="academic-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <router-link to="/academic">学术</router-link>
          <span class="separator">&gt;</span>
          <span class="current">{{ currentCategoryName }}</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">{{ currentCategoryName }}</span>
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
      <router-view />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import '@/styles/scroll-header.css'

const route = useRoute()

const categoryTabs = [
  { code: 'forum', name: '论坛', value: 1 },
  { code: 'research', name: '调研', value: 2 },
  { code: 'interview', name: '访谈', value: 3 },
  { code: 'discipline', name: '学科建设', value: 4 },
]

const currentCategory = computed(() => {
  const path = route.path
  if (path.includes('/research')) return 'research'
  if (path.includes('/interview')) return 'interview'
  if (path.includes('/discipline')) return 'discipline'
  return 'forum'
})
const currentCategoryName = computed(() => {
  const tab = categoryTabs.find(t => t.code === currentCategory.value)
  return tab ? tab.name : '学术'
})
</script>

<style scoped>
@media (max-width: 768px) {
  .page-body { padding: 20px 20px 40px; }
}
</style>
