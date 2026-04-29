<template>
  <div class="sitemap-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <span class="current">网站地图</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">网站地图</span>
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

    <div class="page-body">
      <div class="sitemap-content">
        <div v-for="group in sitemapData" :key="group.title" class="sitemap-row">
          <div class="row-title">
            <router-link v-if="group.path" :to="group.path">{{ group.title }}</router-link>
            <span v-else>{{ group.title }}</span>
          </div>
          <div v-if="group.children && group.children.length" class="row-links">
            <router-link v-for="child in group.children" :key="child.path" :to="child.path" class="row-link">{{ child.label }}</router-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import '@/styles/scroll-header.css'

const sitemapData = [
  {
    title: '首页',
    path: '/home',
    children: []
  },
  {
    title: '名录',
    children: [
      { label: '国家级非物质文化遗产代表性项目名录', path: '/heritage' },
      { label: '国家级非物质文化遗产代表性项目代表性传承人', path: '/inheritor' },
      { label: '国家级文化生态保护区', path: '/eco-protection-area' },
      { label: '保护示范基地', path: '/eco-demo-base' },
      { label: '联合国教科文组织非物质文化遗产名录（名册）', path: '/unesco-registry' },
      { label: '中国入选联合国教科文组织非物质文化遗产名录（名册）项目', path: '/china-unesco' }
    ]
  },
  {
    title: '机构',
    path: '/org',
    children: []
  },
  {
    title: '政策',
    path: '/policy',
    children: []
  },
  {
    title: '资讯',
    path: '/news',
    children: [
      { label: '新闻动态', path: '/news/list/1' },
      { label: '专题报道', path: '/news/list/2' },
      { label: '通知公告', path: '/news/list/3' }
    ]
  },
  {
    title: '资源',
    children: [
      { label: '活动中心', path: '/activity' },
      { label: '在线课程', path: '/course' },
      { label: '文创商城', path: '/shop' }
    ]
  },
  {
    title: '学术',
    path: '/academic',
    children: [
      { label: '论坛', path: '/academic/forum' },
      { label: '调研', path: '/academic/research' },
      { label: '访谈', path: '/academic/interview' },
      { label: '学科建设', path: '/academic/discipline' }
    ]
  },
  {
    title: '百科',
    children: [
      { label: '申报指南', path: '/encyclopedia/apply-guide' },
      { label: '知识窗', path: '/encyclopedia/knowledge' }
    ]
  },
  {
    title: '其他',
    children: [
      { label: '搜索', path: '/search' },
      { label: 'AI智能助手', path: '/ai-chat' },
      { label: '关于我们', path: '/about' },
      { label: '版权与免责声明', path: '/disclaimer' }
    ]
  }
]
</script>

<style scoped>
.sitemap-page {
  min-height: 100vh;
}

.sitemap-content {
  max-width: 900px;
  margin: 0 auto;
}

.sitemap-row {
  display: flex;
  align-items: baseline;
  padding: 18px 0;
  border-bottom: 1px solid #e8e0d4;
}

.sitemap-row:first-child {
  border-top: 1px solid #e8e0d4;
}

.row-title {
  width: 100px;
  flex-shrink: 0;
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 16px;
  letter-spacing: 2px;
  color: #2C2C2C;
}

.row-title a {
  color: #2C2C2C;
  text-decoration: none;
  transition: color 0.3s;
}

.row-title a:hover {
  color: #D4282D;
}

.row-links {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 24px;
  flex: 1;
}

.row-link {
  font-size: 14px;
  color: #555;
  text-decoration: none;
  transition: color 0.3s;
  line-height: 2;
}

.row-link:hover {
  color: #D4282D;
}

@media (max-width: 768px) {
  .sitemap-row {
    flex-direction: column;
    gap: 8px;
  }
  .row-title {
    width: auto;
  }
}
</style>
