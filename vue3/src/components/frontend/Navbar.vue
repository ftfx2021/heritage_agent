<template>
  <header class="heritage-navbar" :class="{ 'navbar-scrolled': isScrolled, 'navbar-transparent': isHome && !isScrolled, 'navbar-home-scrolled': isHome && isScrolled, 'navbar-white': !isHome, 'navbar-hidden': isHidden }">
    <!-- 第一行：Logo + 站名 | 用户操作 + 日期 -->
    <div class="navbar-top">
      <div class="navbar-top-inner">
        <div class="navbar-brand">
          <router-link to="/home" class="brand-link">
            <img src="@/assets/logo.svg" alt="Logo" class="brand-logo" />
            <span class="brand-text">非物质文化遗产数字传承平台</span>
          </router-link>
        </div>
        <div class="navbar-actions">
          <template v-if="isLoggedIn">
            <a-dropdown>
              <a class="user-trigger" @click.prevent>
                <a-avatar :size="26" :src="userStore.avatar" class="user-avatar">
                  {{ userStore.userInfo?.username?.charAt(0) || 'U' }}
                </a-avatar>
              </a>
              <template #overlay>
                <a-menu>
                  <a-menu-item key="profile">
                    <router-link to="/profile">个人中心</router-link>
                  </a-menu-item>
                  <a-menu-item key="orders">
                    <router-link to="/orders">我的订单</router-link>
                  </a-menu-item>
                  <a-menu-divider />
                  <a-menu-item key="logout" @click="handleLogout">退出登录</a-menu-item>
                </a-menu>
              </template>
            </a-dropdown>
          </template>
          <template v-else>
            <router-link to="/auth/login" class="action-link">登录</router-link>
            <span class="action-divider">|</span>
            <router-link to="/auth/register" class="action-link">注册</router-link>
          </template>
          <!-- 全局搜索 -->
          <div class="nav-search-wrap" :class="{ 'search-expanded': searchExpanded }">
            <div v-if="searchExpanded" class="search-input-box">
              <input
                ref="searchInputRef"
                v-model="searchKeyword"
                class="search-input"
                placeholder="搜索..."
                @keyup.enter="doGlobalSearch"
                @blur="onSearchBlur"
              />
            </div>
            <span class="search-icon" @click="toggleSearch" role="button" aria-label="搜索" tabindex="0" @keyup.enter="toggleSearch">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
            </span>
          </div>
          <span class="nav-date">{{ currentDate }}</span>
          <span class="nav-lunar">{{ lunarDate }}</span>
        </div>
      </div>
    </div>
    <!-- 第二行：导航菜单居中 -->
    <div class="navbar-bottom">
      <div class="navbar-bottom-inner">
        <nav class="navbar-nav">
            <!-- 带子菜单的导航项 -->
            <div v-for="item in navItems" :key="item.key">
              <div v-if="item.children" class="nav-item-dropdown" :class="{ 'nav-active': activeKey === item.key || item.children.flat().some(c => activeKey === c.key) }">
                <router-link v-if="item.path" :to="item.path" class="nav-link">{{ item.label }}</router-link>
                <span v-else class="nav-link">{{ item.label }}</span>
                <div class="dropdown-panel">
                  <div v-for="(row, rowIdx) in item.children" :key="rowIdx" class="dropdown-inner">
                    <span v-for="(child, idx) in row" :key="child.key" class="dropdown-item-wrap">
                      <img v-if="idx === 0 && rowIdx > 0" src="@/assets/icons/and.png" class="dropdown-dot" alt="" />
                      <router-link :to="child.path" class="dropdown-link">{{ child.label }}</router-link>
                      <img v-if="idx < row.length - 1" src="@/assets/icons/and.png" class="dropdown-dot" alt="" />
                    </span>
                  </div>
                </div>
              </div>
              <!-- 普通导航项 -->
              <router-link
                v-else
                :to="item.path"
                class="nav-link"
                :class="{ 'nav-active': activeKey === item.key }"
              >{{ item.label }}</router-link>
            </div>
        </nav>
      </div>
    </div>
  </header>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { Modal } from 'ant-design-vue'
import { SolarDay } from 'tyme4ts'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const isScrolled = ref(false)
const isHidden = ref(false)
let lastScrollY = 0
const isLoggedIn = computed(() => userStore.isLoggedIn)
const isHome = computed(() => route.path === '/home' || route.path === '/')

// 全局搜索
const searchExpanded = ref(false)
const searchKeyword = ref('')
const searchInputRef = ref(null)

function toggleSearch() {
  searchExpanded.value = !searchExpanded.value
  if (searchExpanded.value) {
    nextTick(() => searchInputRef.value?.focus())
  }
}

function onSearchBlur() {
  if (!searchKeyword.value.trim()) {
    searchExpanded.value = false
  }
}

function doGlobalSearch() {
  const kw = searchKeyword.value.trim()
  if (!kw) return
  searchExpanded.value = false
  searchKeyword.value = ''
  router.push({ path: '/search', query: { keyword: kw } })
}

const navItems = [
  { key: 'home', label: '首页', path: '/home' },
  {
    key: 'heritage-group',
    label: '名录',
    children: [
      [
        { key: 'heritage', label: '国家级非物质文化遗产代表性项目名录', path: '/heritage' },
        { key: 'inheritor', label: '国家级非物质文化遗产代表性项目代表性传承人', path: '/inheritor' },
        { key: 'eco-protection-area', label: '国家级文化生态保护区', path: '/eco-protection-area' },
        { key: 'eco-demo-base', label: '保护示范基地', path: '/eco-demo-base' },
      ],
      [
        { key: 'unesco-registry', label: '联合国教科文组织非物质文化遗产名录（名册）', path: '/unesco-registry' },
        { key: 'china-unesco', label: '中国入选联合国教科文组织非物质文化遗产名录（名册）项目', path: '/china-unesco' },
      ]
    ]
  },
  { key: 'activity', label: '活动中心', path: '/activity' },
  { key: 'org', label: '机构', path: '/org' },
  {
    key: 'news-group',
    label: '资讯',
    path: '/news',
    children: [
      [
        { key: 'news-1', label: '新闻动态', path: '/news/list/1' },
        { key: 'news-2', label: '专题报道', path: '/news/list/2' },
        { key: 'news-3', label: '通知公告', path: '/news/list/3' },
      ]
    ]
  },
  {
    key: 'academic-group',
    label: '学术',
    path: '/academic',
    children: [
      [
        { key: 'academic-forum', label: '论坛', path: '/academic/forum' },
        { key: 'academic-research', label: '调研', path: '/academic/research' },
        { key: 'academic-interview', label: '访谈', path: '/academic/interview' },
        { key: 'academic-discipline', label: '学科建设', path: '/academic/discipline' },
      ]
    ]
  },
  { key: 'policy', label: '政策', path: '/policy' },
  {
    key: 'encyclopedia-group',
    label: '百科',
    children: [
      [
        { key: 'encyclopedia-apply', label: '申报指南', path: '/encyclopedia/apply-guide' },
        { key: 'encyclopedia-knowledge', label: '知识窗', path: '/encyclopedia/knowledge' },
      ]
    ]
  },
  { key: 'course', label: '在线课程', path: '/course' },
  { key: 'shop', label: '文创商城', path: '/shop' },
  { key: 'ai-chat', label: 'AI助手', path: '/ai-chat' },
]

const activeKey = ref('home')

const currentDate = computed(() => {
  const now = new Date()
  const y = now.getFullYear()
  const m = String(now.getMonth() + 1).padStart(2, '0')
  const d = String(now.getDate()).padStart(2, '0')
  const days = ['日', '一', '二', '三', '四', '五', '六']
  return `${y}-${m}-${d} 星期${days[now.getDay()]}`
})

const lunarDate = computed(() => {
  const now = new Date()
  const solar = SolarDay.fromYmd(now.getFullYear(), now.getMonth() + 1, now.getDate())
  return solar.getLunarDay().toString()
})

watch(() => route.path, (p) => {
  if (p === '/home' || p === '/') activeKey.value = 'home'
  else if (p.startsWith('/heritage')) activeKey.value = 'heritage'
  else if (p.startsWith('/inheritor')) activeKey.value = 'inheritor'
  else if (p.startsWith('/eco-protection-area')) activeKey.value = 'eco-protection-area'
  else if (p.startsWith('/eco-demo-base')) activeKey.value = 'eco-demo-base'
  else if (p.startsWith('/unesco-registry')) activeKey.value = 'unesco-registry'
  else if (p.startsWith('/china-unesco')) activeKey.value = 'china-unesco'
  else if (p.startsWith('/activity')) activeKey.value = 'activity'
  else if (p.startsWith('/org')) activeKey.value = 'org'
  else if (p.startsWith('/academic')) activeKey.value = 'academic-group'
  else if (p.startsWith('/policy')) activeKey.value = 'policy'
  else if (p.startsWith('/encyclopedia')) activeKey.value = 'encyclopedia-group'
  else if (p.startsWith('/news')) activeKey.value = 'news-group'
  else if (p.startsWith('/course')) activeKey.value = 'course'
  else if (p.startsWith('/shop')) activeKey.value = 'shop'
  else if (p.startsWith('/search')) activeKey.value = ''
  else if (p.startsWith('/ai-chat')) activeKey.value = 'ai-chat'
  else activeKey.value = ''
}, { immediate: true })

const onScroll = () => {
  const currentY = window.scrollY
  isScrolled.value = currentY > 60
  if (currentY > lastScrollY && currentY > 150) {
    isHidden.value = true
  } else {
    isHidden.value = false
  }
  lastScrollY = currentY
}

onMounted(() => window.addEventListener('scroll', onScroll))
onUnmounted(() => window.removeEventListener('scroll', onScroll))

const handleLogout = () => {
  Modal.confirm({
    title: '确认退出',
    content: '确定要退出登录吗？',
    okText: '确定',
    cancelText: '取消',
    onOk: async () => {
      await userStore.logout()
      router.push('/auth/login')
    }
  })
}
</script>

<style scoped>
.heritage-navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  background: rgba(30, 20, 18, 0.95);
  backdrop-filter: blur(12px);
  transition: background 0.4s ease, box-shadow 0.4s ease, transform 0.35s ease;
}

/* ===== 滚动隐藏 ===== */
.heritage-navbar.navbar-hidden {
  transform: translateY(-100%);
}

/* ===== 首页透明态 ===== */
.heritage-navbar.navbar-transparent {
  background: rgba(0, 0, 0, 0.3);
  backdrop-filter: blur(6px);
}

/* ===== 滚动态（非首页） ===== */
.heritage-navbar.navbar-scrolled {
  background: rgba(30, 20, 18, 0.98);
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.3);
}

/* ===== 首页滚动态：保持半透明 ===== */
.heritage-navbar.navbar-home-scrolled {
  background: rgba(0, 0, 0, 0.5);
  backdrop-filter: blur(10px);
  box-shadow: none;
}

/* ===== 非首页白色态 ===== */
.heritage-navbar.navbar-white {
  background: #fff;
  box-shadow: 0 1px 8px rgba(0, 0, 0, 0.08);
}
.heritage-navbar.navbar-white .brand-text { color: #2C2C2C; }
.heritage-navbar.navbar-white .nav-link { color: rgba(44, 44, 44, 0.75); }
.heritage-navbar.navbar-white .nav-link:hover { color: #2C2C2C; }
.heritage-navbar.navbar-white .nav-link.nav-active { color: #D4282D; }
.heritage-navbar.navbar-white .nav-date { color: rgba(44, 44, 44, 0.45); }
.heritage-navbar.navbar-white .nav-lunar { color: #8B1A1A; }
.heritage-navbar.navbar-white .action-link { color: rgba(44, 44, 44, 0.65); }
.heritage-navbar.navbar-white .action-link:hover { color: #2C2C2C; }
.heritage-navbar.navbar-white .action-divider { color: rgba(44, 44, 44, 0.25); }
.heritage-navbar.navbar-white .user-avatar { border-color: rgba(44, 44, 44, 0.2); }
.heritage-navbar.navbar-white .navbar-bottom { border-top-color: #e8e0d4; }
.heritage-navbar.navbar-white.navbar-scrolled {
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

/* ===== 第一行：品牌 + 操作 ===== */
.navbar-top {
  border-bottom: none;
}

.navbar-top-inner {
  max-width: 1400px;
  margin: 0 auto;
  height: 42px;
  padding: 0 32px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.navbar-brand { flex-shrink: 0; }

.brand-link {
  display: flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
}

.brand-logo {
  width: 32px;
  height: 32px;
  object-fit: contain;
}

.brand-text {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 20px;
  color: rgba(255, 255, 255, 0.9);
  letter-spacing: 2px;
  white-space: nowrap;
}

.navbar-actions {
  display: flex;
  align-items: center;
  gap: 18px;
  flex-shrink: 0;
}

.nav-date {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  letter-spacing: 1px;
  white-space: nowrap;
}

.nav-lunar {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.65);
  letter-spacing: 1px;
  white-space: nowrap;
}

.action-link {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.7);
  text-decoration: none;
  transition: color 0.3s;
}
.action-link:hover { color: #fff; }

.action-divider {
  color: rgba(255, 255, 255, 0.3);
  font-size: 12px;
}

.user-trigger {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.user-avatar {
  border: 2px solid rgba(255, 255, 255, 0.3);
}

/* ===== 全局搜索 ===== */
.nav-search-wrap {
  display: flex;
  align-items: center;
  gap: 6px;
  position: relative;
}
.search-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: rgba(255, 255, 255, 0.7);
  transition: color 0.3s;
  padding: 4px;
}
.search-icon:hover { color: #fff; }
.heritage-navbar.navbar-white .search-icon { color: rgba(44, 44, 44, 0.55); }
.heritage-navbar.navbar-white .search-icon:hover { color: #2C2C2C; }
.search-input-box {
  overflow: hidden;
  animation: searchSlideIn 0.25s ease forwards;
}
@keyframes searchSlideIn {
  from { width: 0; opacity: 0; }
  to { width: 160px; opacity: 1; }
}
.search-input {
  width: 160px;
  height: 28px;
  border: 1px solid rgba(255,255,255,0.3);
  border-radius: 14px;
  background: rgba(255,255,255,0.1);
  color: #fff;
  padding: 0 12px;
  font-size: 13px;
  outline: none;
  transition: border-color 0.3s;
}
.search-input::placeholder { color: rgba(255,255,255,0.45); }
.search-input:focus { border-color: rgba(255,255,255,0.6); }
.heritage-navbar.navbar-white .search-input {
  border-color: #d9d9d9;
  background: #f5f5f5;
  color: #2C2C2C;
}
.heritage-navbar.navbar-white .search-input::placeholder { color: #aaa; }
.heritage-navbar.navbar-white .search-input:focus { border-color: #D4282D; }

/* ===== 第二行：导航菜单 ===== */
.navbar-bottom {
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.navbar-bottom-inner {
  max-width: 1400px;
  margin: 0 auto;
  height: 44px;
  padding: 0 32px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.navbar-nav {
  display: flex;
  align-items: center;
  gap: 0;
}

.nav-link {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 18px;
  color: rgba(255, 255, 255, 0.75);
  padding: 10px 32px;
  text-decoration: none;
  letter-spacing: 3px;
  transition: all 0.3s ease;
  position: relative;
  white-space: nowrap;
}

.nav-link:hover { color: #fff; }

.nav-link.nav-active {
  color: #fff;
}

.nav-link.nav-active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 32px;
  right: 32px;
  height: 2px;
  background: #D4282D;
}

/* ===== 下拉菜单 ===== */
.nav-item-dropdown {
  position: static;
  cursor: pointer;
}

.nav-item-dropdown > .nav-link {
  display: inline-block;
  cursor: pointer;
}

.nav-item-dropdown.nav-active > .nav-link {
  color: #fff;
}

.nav-item-dropdown.nav-active > .nav-link::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 32px;
  right: 32px;
  height: 2px;
  background: #D4282D;
}

.dropdown-panel {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  width: 100vw;
  background: rgba(30, 20, 18, 0.95);
  backdrop-filter: blur(12px);
  padding: 20px 0;
  opacity: 0;
  visibility: hidden;
  transition: opacity 0.25s ease, visibility 0.25s ease;
  z-index: 100;
}

/* 首页透明态 */
.heritage-navbar.navbar-transparent .dropdown-panel {
  background: rgba(0, 0, 0, 0.3);
  backdrop-filter: blur(6px);
}

/* 首页滚动态 */
.heritage-navbar.navbar-home-scrolled .dropdown-panel {
  background: rgba(0, 0, 0, 0.5);
  backdrop-filter: blur(10px);
}

/* 非首页白色态 */
.heritage-navbar.navbar-white .dropdown-panel {
  background: #fff;
}

.heritage-navbar.navbar-white.navbar-scrolled .dropdown-panel {
  background: #fff;
}

.nav-item-dropdown:hover .dropdown-panel {
  opacity: 1;
  visibility: visible;
}

.dropdown-inner {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 18px;
  padding: 0 32px;
  flex-wrap: wrap;
  row-gap: 12px;
}

.dropdown-item-wrap {
  display: inline-flex;
  align-items: center;
  gap: 18px;
}

.dropdown-link {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 18px;
  color: rgba(255, 255, 255, 0.75);
  text-decoration: none;
  letter-spacing: 2px;
  white-space: nowrap;
  transition: color 0.3s;
}

.dropdown-link:hover {
  color: #fff;
}

.dropdown-dot {
  width: 12px;
  height: 12px;
  object-fit: contain;
  opacity: 0.6;
}

/* 白色导航栏下拉样式 */
.heritage-navbar.navbar-white .nav-item-dropdown.nav-active > .nav-link {
  color: #D4282D;
}

.heritage-navbar.navbar-white .dropdown-link {
  color: rgba(44, 44, 44, 0.75);
}

.heritage-navbar.navbar-white .dropdown-link:hover {
  color: #D4282D;
}

.heritage-navbar.navbar-white .dropdown-dot {
  opacity: 0.5;
}

/* ===== 响应式 ===== */
@media (max-width: 1024px) {
  .nav-link {
    padding: 10px 18px;
    font-size: 18px;
    letter-spacing: 2px;
  }
  .nav-date { display: none; }
  .nav-lunar { display: none; }
}

@media (max-width: 768px) {
  .navbar-nav { display: none; }
  .navbar-bottom { display: none; }
  .brand-text { font-size: 18px; }
}
</style>
