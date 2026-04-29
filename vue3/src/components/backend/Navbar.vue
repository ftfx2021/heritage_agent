<template>
  <div class="backend-navbar">
    <div class="navbar-left">
      <div class="hamburger" @click="toggleSidebar">
        <i :class="appStore.sidebarCollapsed ? 'fas fa-indent' : 'fas fa-outdent'"></i>
      </div>
      <div class="breadcrumb-area">
        <span class="bc-home" @click="router.push('/back/dashboard')">首页</span>
        <template v-if="route.meta.title">
          <span class="bc-sep">/</span>
          <span class="bc-current">{{ route.meta.title }}</span>
        </template>
      </div>
    </div>
    <div class="navbar-right">
      <div class="nav-action" @click="toggleFullScreen" title="全屏">
        <i :class="isFullscreen ? 'fas fa-compress' : 'fas fa-expand'"></i>
      </div>
      <a-dropdown trigger="click">
        <div class="user-block">
          <a-avatar :size="28" :src="avatarUrl" class="user-av">
            {{ userInfo?.name?.charAt(0)?.toUpperCase() || userInfo?.username?.charAt(0)?.toUpperCase() || 'U' }}
          </a-avatar>
          <span class="user-name" v-if="userInfo">{{ userInfo.name || userInfo.username }}</span>
          <i class="fas fa-angle-down user-arrow"></i>
        </div>
        <template #overlay>
          <a-menu>
            <a-menu-item key="profile" @click="router.push('/back/profile')">
              <i class="fas fa-id-card" style="margin-right:8px"></i>个人信息
            </a-menu-item>
      
            <a-menu-divider />
            <a-menu-item key="logout" @click="handleLogout">
              <i class="fas fa-sign-out-alt" style="margin-right:8px;color:#D4282D"></i>
              <span style="color:#D4282D">退出登录</span>
            </a-menu-item>
          </a-menu>
        </template>
      </a-dropdown>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { useAppStore } from '@/store/app'
import { Modal } from 'ant-design-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const appStore = useAppStore()

const userInfo = computed(() => userStore.userInfo)
const avatarUrl = computed(() => userInfo.value?.avatar)
const isFullscreen = ref(false)

const toggleSidebar = () => appStore.toggleSidebar()

const toggleFullScreen = () => {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
    isFullscreen.value = true
  } else if (document.exitFullscreen) {
    document.exitFullscreen()
    isFullscreen.value = false
  }
}

const fullscreenChangeHandler = () => {
  isFullscreen.value = !!document.fullscreenElement
}
document.addEventListener('fullscreenchange', fullscreenChangeHandler)
onUnmounted(() => document.removeEventListener('fullscreenchange', fullscreenChangeHandler))

const handleLogout = () => {
  Modal.confirm({
    title: '提示',
    content: '确定要退出登录吗?',
    okText: '确定',
    cancelText: '取消',
    onOk: async () => {
      await userStore.logout()
      router.push('/login')
    }
  })
}
</script>

<style scoped>
.backend-navbar {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  background: #fff;
  border-bottom: 1px solid #e8e0d4;
  flex-shrink: 0;
}

.navbar-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.hamburger {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  cursor: pointer;
  color: #666;
  transition: color 0.25s;
}

.hamburger:hover {
  color: #D4282D;
}

.breadcrumb-area {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.bc-home {
  color: #999;
  cursor: pointer;
  transition: color 0.25s;
}

.bc-home:hover {
  color: #D4282D;
}

.bc-sep {
  color: #d9d0c4;
}

.bc-current {
  color: #2C2C2C;
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  letter-spacing: 1px;
}

.navbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.nav-action {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  cursor: pointer;
  color: #999;
  transition: color 0.25s;
}

.nav-action:hover {
  color: #D4282D;
}

.user-block {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 8px;
  cursor: pointer;
  transition: background 0.25s;
}

.user-block:hover {
  background: rgba(212, 40, 45, 0.04);
}

.user-av {
  border: 1px solid #e8e0d4;
}

.user-name {
  font-size: 13px;
  color: #2C2C2C;
  letter-spacing: 1px;
}

.user-arrow {
  font-size: 10px;
  color: #999;
}
</style>
