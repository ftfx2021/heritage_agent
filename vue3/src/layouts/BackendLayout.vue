<template>
  <div class="backend-layout">
    <Sidebar />
    <div class="main-content">
      <Navbar @logout="handleLogout" />
      <div class="content-container">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </div>
  </div>
</template>

<script setup>
import '@/styles/backend-theme.css'
import { useUserStore } from '@/store/user'
import { useRouter } from 'vue-router'
import Sidebar from '@/components/backend/Sidebar.vue'
import Navbar from '@/components/backend/Navbar.vue'

const userStore = useUserStore()
const router = useRouter()

const handleLogout = () => {
  userStore.clearUserInfo()
  router.push('/login')
}
</script>

<style scoped>
.backend-layout {
  display: flex;
  height: 100vh;
  min-height: 100vh;
  background: #f5f2ed;
  overflow: hidden;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-width: 0;
}

.content-container {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}

.content-container::-webkit-scrollbar {
  width: 6px;
}

.content-container::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.12);
}

.content-container::-webkit-scrollbar-track {
  background: transparent;
}

/* 页面切换动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
