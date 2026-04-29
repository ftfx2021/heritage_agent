<template>
  <div class="activity-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <span class="current">活动中心</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">活动中心</span>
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

    <!-- 筛选栏 -->
    <div class="page-filter-bar">
      <div class="filter-row">
        <a-input
          v-model:value="searchForm.title"
          placeholder="搜索活动标题"
          allow-clear
          style="width: 240px"
          @press-enter="handleSearch"
        >
          <template #prefix><i class="fas fa-search" style="color:#ccc"></i></template>
        </a-input>
        <a-select v-model:value="searchForm.type" placeholder="活动类型" allow-clear style="width: 130px">
          <a-select-option value="展演">展演</a-select-option>
          <a-select-option value="展览">展览</a-select-option>
          <a-select-option value="培训">培训</a-select-option>
          <a-select-option value="比赛">比赛</a-select-option>
        </a-select>
        <a-select v-model:value="searchForm.status" placeholder="活动状态" allow-clear style="width: 130px">
          <a-select-option :value="1">报名中</a-select-option>
          <a-select-option :value="2">进行中</a-select-option>
          <a-select-option :value="3">已结束</a-select-option>
        </a-select>
        <button class="filter-tag active" @click="handleSearch">搜索</button>
      </div>
    </div>

    <!-- 内容区 -->
    <div class="page-body">
      <a-spin :spinning="loading">
        <div v-if="activityList.length > 0" class="activity-grid">
          <div
            v-for="act in activityList"
            :key="act.id"
            class="activity-card"
            @click="goToDetail(act.id)"
          >
            <div class="card-cover">
              <img :src="getActivityCover(act)" :alt="act.title" />
              <a-tag class="status-badge" :color="getStatusColor(act.status)">{{ act.statusName }}</a-tag>
            </div>
            <div class="card-body">
              <h3 class="act-title">{{ act.title }}</h3>
              <div class="act-meta">
                <span><i class="fas fa-tag"></i> {{ act.type }}</span>
                <span><i class="fas fa-map-marker-alt"></i> {{ act.location || '待定' }}</span>
                <span><i class="fas fa-calendar"></i> {{ formatDate(act.startTime) }}</span>
              </div>
              <div class="act-action">
                <button v-if="act.status === 1" class="btn-signup" @click.stop="handleSignup(act)">立即报名</button>
                <button v-else class="btn-detail">查看详情</button>
              </div>
            </div>
          </div>
        </div>
        <div v-else-if="!loading" class="page-empty"><p>暂无活动</p></div>
      </a-spin>

      <div v-if="pagination.total > 0" class="page-pagination">
        <a-pagination
          v-model:current="pagination.current"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :show-size-changer="true"
          :show-total="t => `共 ${t} 条`"
          @change="handlePageChange"
        />
      </div>
    </div>

    <!-- 报名弹窗 -->
    <a-modal v-model:open="isSignupModalVisible" title="活动报名" @ok="handleSignupOk" @cancel="isSignupModalVisible = false">
      <div class="signup-info">
        <h3>{{ selectedActivity?.title }}</h3>
        <p><strong>活动时间：</strong>{{ formatDateTime(selectedActivity?.startTime) }} 至 {{ formatDateTime(selectedActivity?.endTime) }}</p>
        <p><strong>活动地点：</strong>{{ selectedActivity?.location }}</p>
        <p><strong>活动类型：</strong>{{ selectedActivity?.type }}</p>
        <a-alert message="温馨提示" description="提交报名后，我们会尽快审核您的申请。" type="info" show-icon style="margin-top:16px" />
      </div>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import dayjs from 'dayjs'
import { getActivityPage, signupActivity } from '@/api/ActivityApi'
import { useUserStore } from '@/store/user'
import '@/styles/scroll-header.css'

const router = useRouter()
const userStore = useUserStore()

const searchForm = reactive({ title: '', type: undefined, status: 1 })
const activityList = ref([])
const loading = ref(false)
const pagination = reactive({ current: 1, pageSize: 12, total: 0 })
const isSignupModalVisible = ref(false)
const selectedActivity = ref(null)

const loadData = () => {
  loading.value = true
  getActivityPage({ current: pagination.current, size: pagination.pageSize, ...searchForm }, {
    onSuccess: (data) => { activityList.value = data.records || []; pagination.total = data.total || 0; loading.value = false },
    onError: () => { loading.value = false }
  })
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handlePageChange = () => { loadData(); window.scrollTo({ top: 0, behavior: 'smooth' }) }
const goToDetail = (id) => router.push(`/activity/${id}`)

const handleSignup = (act) => {
  if (!userStore.isLoggedIn) { message.warning('请先登录'); router.push('/auth/login'); return }
  selectedActivity.value = act; isSignupModalVisible.value = true
}

const handleSignupOk = () => {
  if (!userStore.userId) { message.error('用户信息异常'); return }
  signupActivity({ activityId: selectedActivity.value.id, userId: userStore.userId }, {
    onSuccess: () => { message.success('报名成功，请等待审核'); isSignupModalVisible.value = false; selectedActivity.value = null },
    successMsg: false
  })
}

const getStatusColor = (s) => ({ 1: 'blue', 2: 'green', 3: 'gray' }[s] || 'default')
const getActivityCover = (a) => {
  if (a.coverFilePath) { const p = a.coverFilePath; return p.startsWith('http') ? p : (p.startsWith('/') ? p : '/' + p) }
  return 'https://via.placeholder.com/400x300?text=' + encodeURIComponent(a.title)
}
const formatDate = (d) => d ? dayjs(d).format('YYYY-MM-DD') : '-'
const formatDateTime = (d) => d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '-'

onMounted(() => loadData())
</script>

<style scoped>
.activity-page {
  min-height: 100vh;
}

.activity-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.activity-card {
  background: #fff;
  border: 1px solid #e8e0d4;
  overflow: hidden;
  cursor: pointer;
}

.activity-card:hover {
  border-color: #D4282D;
}
.card-cover {
  position: relative;
  height: 180px;
  overflow: hidden;
}

.card-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.status-badge {
  position: absolute;
  top: 10px;
  right: 10px;
}

.card-body {
  padding: 16px;
}

.act-title {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 15px;
  color: #2C2C2C;
  margin: 0 0 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  letter-spacing: 1px;
}

.act-meta {
  margin-bottom: 14px;
}

.act-meta span {
  display: block;
  font-size: 13px;
  color: #999;
  margin-bottom: 4px;
}

.act-meta i {
  width: 16px;
  margin-right: 6px;
  color: #ccc;
}

.act-action {
  text-align: center;
}

.btn-signup, .btn-detail {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  padding: 10px 28px;
  border: 1px solid #8B1A1A;
  background: #8B1A1A;
  color: #fff;
  cursor: pointer;
  font-size: 13px;
  letter-spacing: 2px;
  position: relative;
  transition: background 0.2s;
}

.btn-signup::before,
.btn-signup::after,
.btn-detail::before,
.btn-detail::after {
  content: '';
  position: absolute;
  width: calc(100% - 16px);
  height: calc(100% - 16px);
  pointer-events: none;
}

.btn-signup::before,
.btn-detail::before {
  top: 4px;
  left: 4px;
  border-top: 1px solid rgba(255, 255, 255, 0.4);
  border-left: 1px solid rgba(255, 255, 255, 0.4);
}

.btn-signup::after,
.btn-detail::after {
  bottom: 4px;
  right: 4px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.4);
  border-right: 1px solid rgba(255, 255, 255, 0.4);
}

.btn-detail {
  background: #fff;
  color: #333;
  border-color: #c9c0b4;
}

.btn-detail::before {
  border-top-color: #c9c0b4;
  border-left-color: #c9c0b4;
}

.btn-detail::after {
  border-bottom-color: #c9c0b4;
  border-right-color: #c9c0b4;
}

.btn-signup:hover { background: #6e1515; }
.btn-detail:hover { background: #faf6f3; color: #8B4513; }

.signup-info h3 {
  font-size: 18px;
  margin-bottom: 16px;
  color: #2C2C2C;
}

.signup-info p {
  margin-bottom: 8px;
  line-height: 1.8;
}

@media (max-width: 1024px) {
  .activity-grid { grid-template-columns: repeat(3, 1fr); }
}
@media (max-width: 768px) {
  .activity-grid { grid-template-columns: repeat(2, 1fr); gap: 16px; }
}
@media (max-width: 480px) {
  .activity-grid { grid-template-columns: 1fr; }
}
</style>
