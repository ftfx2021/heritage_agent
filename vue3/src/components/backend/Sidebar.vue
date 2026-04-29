<template>
  <div class="sidebar-container" :class="{ 'is-collapsed': isCollapsed }">
    <!-- Logo -->
    <div class="sidebar-logo">
      <router-link to="/back/dashboard" class="logo-link">
        <img src="@/assets/logo.svg" alt="Logo" class="logo-icon" />
        <span class="logo-text" v-show="!isCollapsed">非遗管理系统</span>
      </router-link>
    </div>

    <!-- 菜单 -->
    <div class="menu-wrapper">
      <div class="menu-list">
        <div v-for="item in menuItems" :key="item.key" class="menu-group">
          <!-- 有子菜单 -->
          <template v-if="item.children">
            <div
              class="menu-item menu-parent"
              :class="{ 'is-open': openKeys.includes(item.key), 'is-active-parent': item.children.some(c => selectedKey === c.key) }"
              @click="toggleSub(item.key)"
            >
              <i :class="item.icon" class="menu-icon"></i>
              <span class="menu-label" v-show="!isCollapsed">{{ item.label }}</span>
              <i class="fas fa-angle-down menu-arrow" v-show="!isCollapsed"></i>
            </div>
            <transition name="sub-expand">
              <div v-show="openKeys.includes(item.key) && !isCollapsed" class="sub-menu">
                <div
                  v-for="child in item.children"
                  :key="child.key"
                  class="menu-item sub-item"
                  :class="{ 'is-active': selectedKey === child.key }"
                  @click="handleMenuClick(child.key)"
                >
                  <i :class="child.icon" class="menu-icon"></i>
                  <span class="menu-label">{{ child.label }}</span>
                </div>
              </div>
            </transition>
          </template>
          <!-- 无子菜单 -->
          <div
            v-else
            class="menu-item"
            :class="{ 'is-active': selectedKey === item.key }"
            @click="handleMenuClick(item.key)"
          >
            <i :class="item.icon" class="menu-icon"></i>
            <span class="menu-label" v-show="!isCollapsed">{{ item.label }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部前台入口 -->

  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '@/store/app'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()

const isCollapsed = computed(() => appStore.sidebarCollapsed)

const menuItems = [
  { key: '/back/dashboard', label: '首页概览', icon: 'fas fa-th-large' },
  { key: '/back/user', label: '用户管理', icon: 'fas fa-users' },
  { key: '/back/heritage', label: '非遗作品', icon: 'fas fa-landmark' },
  { key: '/back/inheritor', label: '传承人', icon: 'fas fa-user-tie' },
  { key: '/back/activity', label: '活动管理', icon: 'fas fa-calendar-alt' },
  { key: '/back/course', label: '课程管理', icon: 'fas fa-graduation-cap' },
  {
    key: 'shop',
    label: '商城管理',
    icon: 'fas fa-store',
    children: [
      { key: '/back/shop/category', label: '商品分类', icon: 'fas fa-tags' },
      { key: '/back/shop/product', label: '商品管理', icon: 'fas fa-box' },
      { key: '/back/shop/orders', label: '订单管理', icon: 'fas fa-shopping-cart' },
      { key: '/back/shop/refund', label: '退款管理', icon: 'fas fa-undo' },
    ]
  },
  {
    key: 'org',
    label: '机构管理',
    icon: 'fas fa-building',
    children: [
      { key: '/back/org/category', label: '机构分类', icon: 'fas fa-sitemap' },
      { key: '/back/org/list', label: '机构列表', icon: 'fas fa-university' },
    ]
  },
  { key: '/back/eco-protection-area', label: '文化生态保护区', icon: 'fas fa-shield-alt' },
  { key: '/back/eco-demo-base', label: '保护示范基地', icon: 'fas fa-map-marker-alt' },
  {
    key: 'unesco',
    label: '教科文组织名录',
    icon: 'fas fa-globe',
    children: [
      { key: '/back/unesco/contracting-state', label: '缔约国管理', icon: 'fas fa-flag' },
      { key: '/back/unesco/registry-type', label: '名册目录类型', icon: 'fas fa-tags' },
      { key: '/back/unesco/registry', label: '非遗名录', icon: 'fas fa-list-alt' },
    ]
  },
  { key: '/back/academic', label: '学术管理', icon: 'fas fa-book' },
  { key: '/back/policy', label: '政策法规', icon: 'fas fa-file-alt' },
  { key: '/back/encyclopedia', label: '百科管理', icon: 'fas fa-book-open' },
  { key: '/back/news', label: '资讯管理', icon: 'fas fa-newspaper' },
  { key: '/back/knowledge', label: '知识库', icon: 'fas fa-book' },
  { key: '/back/carousel', label: '轮播图管理', icon: 'fas fa-images' },
  { key: '/back/friendly-link', label: '友情链接', icon: 'fas fa-link' },
  { key: '/back/feedback', label: '反馈管理', icon: 'fas fa-comment-dots' },
  { key: '/back/profile', label: '个人信息', icon: 'fas fa-id-card' },
]

const selectedKey = ref(route.path)
const openKeys = ref([])

const initOpenKeys = () => {
  menuItems.forEach(item => {
    if (item.children && item.children.some(c => route.path.startsWith(c.key))) {
      if (!openKeys.value.includes(item.key)) openKeys.value.push(item.key)
    }
  })
}
initOpenKeys()

watch(() => route.path, (p) => {
  selectedKey.value = p
  initOpenKeys()
})

const toggleSub = (key) => {
  const idx = openKeys.value.indexOf(key)
  if (idx >= 0) openKeys.value.splice(idx, 1)
  else openKeys.value.push(key)
}

const handleMenuClick = (path) => {
  router.push(path)
}
</script>

<style scoped>
.sidebar-container {
  width: 220px;
  height: 100vh;
  background: #faf8f5;
  display: flex;
  flex-direction: column;
  transition: width 0.3s ease;
  flex-shrink: 0;
  border-right: 1px solid #e8e0d4;
}

.sidebar-container.is-collapsed {
  width: 64px;
}

/* Logo */
.sidebar-logo {
  height: 56px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  border-bottom: 1px solid #e8e0d4;
}

.logo-link {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 16px;
  text-decoration: none;
  overflow: hidden;
  width: 100%;
}

.logo-icon {
  width: 28px;
  height: 28px;
  object-fit: contain;
  flex-shrink: 0;
}

.logo-text {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 15px;
  color: #2C2C2C;
  letter-spacing: 2px;
  white-space: nowrap;
}

/* 菜单区域 */
.menu-wrapper {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 8px 0;
}

.menu-wrapper::-webkit-scrollbar { width: 0; }

.menu-list {
  display: flex;
  flex-direction: column;
}

/* 菜单项 */
.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 20px;
  height: 42px;
  cursor: pointer;
  transition: all 0.25s ease;
  position: relative;
  color: #666;
  font-size: 13px;
  letter-spacing: 1px;
}

.menu-item:hover {
  color: #2C2C2C;
  background: rgba(212, 40, 45, 0.04);
}

.menu-item.is-active {
  color: #D4282D;
  background: rgba(212, 40, 45, 0.06);
}

.menu-item.is-active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 6px;
  bottom: 6px;
  width: 3px;
  background: #D4282D;
}

.menu-item.is-active-parent {
  color: #2C2C2C;
}

.menu-icon {
  width: 16px;
  font-size: 14px;
  text-align: center;
  flex-shrink: 0;
}

.menu-label {
  white-space: nowrap;
  overflow: hidden;
}

.menu-arrow {
  margin-left: auto;
  font-size: 11px;
  transition: transform 0.25s ease;
  color: #999;
}

.menu-parent.is-open .menu-arrow {
  transform: rotate(180deg);
}

/* 子菜单 */
.sub-menu {
  overflow: hidden;
}

.sub-item {
  padding-left: 48px;
  height: 38px;
  font-size: 13px;
}

.sub-expand-enter-active,
.sub-expand-leave-active {
  transition: all 0.25s ease;
  max-height: 200px;
}

.sub-expand-enter-from,
.sub-expand-leave-to {
  max-height: 0;
  opacity: 0;
}

/* 折叠态 */
.is-collapsed .menu-item {
  justify-content: center;
  padding: 0;
}

.is-collapsed .menu-icon {
  font-size: 16px;
}

.is-collapsed .logo-link {
  justify-content: center;
  padding: 0;
}

/* 底部 */
.sidebar-footer {
  border-top: 1px solid #e8e0d4;
  padding: 4px 0;
}

.footer-link {
  color: #999;
  font-size: 12px;
}

.footer-link:hover {
  color: #8B1A1A;
  background: rgba(139, 26, 26, 0.04);
}
</style>
