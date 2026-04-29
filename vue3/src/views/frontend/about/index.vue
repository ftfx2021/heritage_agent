<template>
  <div class="about-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <span class="current">关于我们</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">关于我们</span>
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
      <div class="about-content">
        <h2 class="about-site-name">中国非物质文化遗产网 · 中国非物质文化遗产数字博物馆</h2>

        <section class="about-section">
          <h3 class="section-title"><span class="section-num">一</span>名称</h3>
          <p>中国非物质文化遗产网 · 中国非物质文化遗产数字博物馆（www.ihchina.cn）</p>
        </section>

        <section class="about-section">
          <h3 class="section-title"><span class="section-num">二</span>定位</h3>
          <p>中国非物质文化遗产网 · 中国非物质文化遗产数字博物馆是根据《国务院关于加强文化遗产保护的通知》精神，在非物质文化遗产保护工作部际联席会议的领导下，由中华人民共和国文化和旅游部主管，中国艺术研究院（中国非物质文化遗产保护中心）主办的公益性非物质文化遗产保护专业网站。</p>
        </section>

        <section class="about-section">
          <h3 class="section-title"><span class="section-num">三</span>宗旨</h3>
          <p>中国非物质文化遗产网 · 中国非物质文化遗产数字博物馆旨在利用数字化技术和网络平台展示、传播中国和世界非物质文化遗产的专业知识，展示我国深厚丰富的非物质文化遗产资源，提供非物质文化遗产保护工作的信息交流，凝聚非物质文化遗产保护实践的观念和理论共识，充分调动和利用全社会的学术、经济、舆论资源及社会公众的参与，以促进中国非物质文化遗产保护工作的全面健康开展。</p>
          <p>同时，中国非物质文化遗产网 · 中国非物质文化遗产数字博物馆将及时地反映政府有关非物质文化遗产保护工作的政策、理念，以及学术机构和保护机构的研究成果、工作经验，为引导全国非物质遗产相关工作者、志愿者正确开展非物质文化遗产的保护与研究，提供一个有效的交流平台。</p>
        </section>
      </div>
    </div>
  </div>
</template>

<script setup>
import '@/styles/scroll-header.css'
</script>

<style scoped>
.about-page { min-height: 100vh; }
.about-content {
  max-width: 860px;
  margin: 0 auto;
}
.about-site-name {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 22px;
  color: #2C2C2C;
  text-align: center;
  margin: 0 0 40px;
  letter-spacing: 2px;
  line-height: 1.6;
}
.about-section {
  margin-bottom: 36px;
}
.section-title {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 18px;
  color: #2C2C2C;
  margin: 0 0 16px;
  display: flex;
  align-items: center;
  gap: 8px;
  letter-spacing: 2px;
}
.section-num {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  background: #8B1A1A;
  color: #fff;
  font-size: 14px;
  border-radius: 4px;
  flex-shrink: 0;
}
.about-section p {
  font-size: 15px;
  color: #444;
  line-height: 2;
  margin: 0 0 12px;
  text-indent: 2em;
}
</style>
