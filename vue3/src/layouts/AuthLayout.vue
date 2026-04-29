<template>
  <div class="auth-layout">
    <div class="auth-container">
      <!-- 左侧装饰面板 -->
      <div class="auth-deco">
        <div class="deco-overlay">
          <div class="deco-content">
            <h1 class="deco-title">{{ shortName }}</h1>
       
            <p class="deco-desc">{{ siteDescription }}</p>
          </div>
        </div>
      </div>
      <!-- 右侧表单面板 -->
      <div class="auth-panel">
        <div class="panel-inner">
          <router-view />
        </div>
        <div class="auth-footer">
          <p class="copyright">{{ siteConfig.copyright.text }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import siteConfig from '@/config/site'
const shortName = siteConfig.shortName
const siteDescription = siteConfig.description
</script>

<style scoped>
.auth-layout {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: url('@/assets/bg.jpeg') center/cover no-repeat fixed;
  padding: 20px;
  position: relative;
}
.auth-layout::before {
  content: '';
  position: absolute; inset: 0;

}

.auth-container {
  display: flex;
  width: 860px;
  max-width: 100%;
  min-height: 520px;
  border: 1px solid #e8e0d4;
  overflow: hidden;
  position: relative;
  z-index: 1;
}

/* 左侧装饰 */
.auth-deco {
  flex: 1;
  background: url('@/assets/abstract.jpg') center/cover no-repeat;
  position: relative;
  min-height: 520px;
}
.deco-overlay {
  position: absolute; inset: 0;
  background: rgba(0,0,0,0.35);
  display: flex; align-items: center; justify-content: center;
}
.deco-content { text-align: center; padding: 40px 30px; }
.deco-title {
  font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif;
  font-size: 32px; color: #fff; letter-spacing: 8px; margin: 0 0 20px;
}
.deco-divider {
  display: flex; align-items: center; justify-content: center; gap: 12px; margin-bottom: 20px;
}
.divider-ornament { height: 12px; opacity: 0.6; }
.divider-line { width: 40px; height: 1px; background: rgba(255,255,255,0.3); }
.deco-desc {
  font-size: 14px; color: rgba(255,255,255,0.7); letter-spacing: 3px; margin: 0;
  font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif;
}

/* 右侧面板 */
.auth-panel {
  flex: 1;
  background: #fff;
  display: flex; flex-direction: column;
}
.panel-inner {
  flex: 1; display: flex; align-items: center; justify-content: center;
  padding: 40px 48px;
}
.auth-footer {
  text-align: center; padding: 16px; border-top: 1px solid #f0ebe3;
}
.copyright { margin: 0; font-size: 12px; color: #ccc; letter-spacing: 1px; }

/* 响应式 */
@media (max-width: 768px) {
  .auth-container { flex-direction: column; width: 100%; }
  .auth-deco { min-height: 180px; }
  .deco-title { font-size: 24px; letter-spacing: 4px; }
  .panel-inner { padding: 30px 24px; }
}
</style>
