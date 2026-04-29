<template>
  <a-layout class="frontend-layout">
    <Navbar />
    <a-layout-content class="main-content" :class="{ 'no-top-margin': isHome }">
      <div class="content-wrapper">
        <router-view />
      </div>
    </a-layout-content>
    <a-layout-footer class="footer">
       <!-- 底部版权 -->
      <div class="footer-bottom">
        <div class="footer-bottom-inner">
          <div class="footer-brand">
            <h3>非遗传承数字平台</h3>
            <p>传承千年文化，守护匠心技艺</p>
          </div>
        </div>
      </div>
      <div class="footer-content">
        <div class="footer-links">
          <router-link v-for="link in siteConfig.footerLinks" :key="link.url" :to="link.url" class="footer-link">{{ link.text }}</router-link>
        </div>
        <p>{{ siteConfig.copyright.text }}</p>
      </div>
    </a-layout-footer>
  </a-layout>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import Navbar from '@/components/frontend/Navbar.vue'
import siteConfig from '@/config/site'

const route = useRoute()
const isHome = computed(() => route.path === '/home' || route.path === '/')
</script>

<style scoped>
.frontend-layout {
  min-height: 100vh;
  background: url('@/assets/front_bg.png') repeat;
}

.main-content {
  margin-top: 87px;
  min-height: calc(100vh - 87px - 120px);
}

.main-content.no-top-margin {
  margin-top: 0;
}

.content-wrapper {
  width: 100%;
  margin: 0 auto;
  padding: 0;
}

.footer {
  background-color: #1e1412;
  color: rgba(255, 255, 255, 0.65);
  text-align: center;
  padding: 24px 50px;
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
}

.footer-content p {

}
/* 底部版权 */
.footer-bottom {
  background: #1e1412;

}

.footer-bottom-inner {
  max-width: 1300px;
  margin: 0 auto;
  text-align: center;
}

.footer-brand h3 {
  font-size: 20px;
  color: rgba(255, 255, 255, 0.85);
  letter-spacing: 4px;
  margin-bottom: 8px;
}

.footer-brand p {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.4);
  letter-spacing: 2px;
  margin-bottom: 24px;
}



.footer-copy p {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.25);
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  padding-top: 20px;
}
.footer-links {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.footer-link {
  color: rgba(255, 255, 255, 0.65);
  text-decoration: none;
  font-size: 13px;
  transition: color 0.3s;
}

.footer-link:hover {
  color: #fff;
}

@media (max-width: 768px) {
  .content-wrapper {
    padding: 0;
  }
  .footer {
    padding: 24px 16px;
  }
}
</style>
