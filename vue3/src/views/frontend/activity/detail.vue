<template>
  <div class="activity-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <router-link to="/activity">活动</router-link>
          <span class="separator">&gt;</span>
          <span class="current">{{ activity?.title || '活动详情' }}</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">{{ activity?.title || '活动详情' }}</span>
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

    <!-- 加载 -->
    <div v-if="loading" class="page-body"><a-skeleton :rows="10" active /></div>

    <!-- 主体 -->
    <div v-else-if="activity" class="page-body">
      <!-- 元信息条 -->
      <div class="meta-bar">
        <span v-if="activity.type" class="meta-tag type-tag"><i class="fas fa-tag"></i> {{ activity.type }}</span>
        <span class="meta-tag status-tag" :class="'status-' + activity.status"><i class="fas fa-circle"></i> {{ activity.statusName }}</span>
        <span v-if="activity.location" class="meta-tag"><i class="fas fa-map-marker-alt"></i> {{ activity.location }}</span>
        <span class="meta-tag"><i class="fas fa-users"></i> {{ activity.signupCount || 0 }} 人报名</span>
      </div>

      <!-- 上部：封面(左) + 信息(右)，等高0间距 -->
      <div class="detail-top">
        <div class="cover-col">
          <div class="cover-box">
            <img v-if="activity.coverFilePath" :src="getCoverUrl(activity.coverFilePath)" :alt="activity.title" class="main-cover" />
            <div v-else class="no-cover"><i class="fas fa-image"></i><p>暂无封面</p></div>
          </div>
        </div>
        <div class="info-col">
          <div class="info-card info-summary-card">
            <h3 class="card-heading">活动信息</h3>
            <div class="info-scroll">
              <div class="info-items">
                <div class="info-row">
                  <span class="info-label">活动类型</span>
                  <span class="info-value">{{ activity.type || '-' }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">开始时间</span>
                  <span class="info-value">{{ formatDateTime(activity.startTime) }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">结束时间</span>
                  <span class="info-value">{{ formatDateTime(activity.endTime) }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">活动地点</span>
                  <span class="info-value">{{ activity.location || '待定' }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">报名人数</span>
                  <span class="info-value">{{ activity.signupCount || 0 }} 人</span>
                </div>
                <div class="info-row">
                  <span class="info-label">活动状态</span>
                  <span class="info-value">{{ activity.statusName || '-' }}</span>
                </div>
              </div>
              <!-- 报名按钮 -->
              <div class="signup-action">
                <button v-if="activity.status === 1" class="filter-tag active" @click="handleSignup"><i class="fas fa-edit"></i> 立即报名</button>
                <button v-else-if="activity.status === 2" class="filter-tag" disabled><i class="fas fa-clock"></i> 活动进行中</button>
                <button v-else-if="activity.status === 3" class="filter-tag" disabled><i class="fas fa-times-circle"></i> 活动已结束</button>
                <button v-else class="filter-tag" disabled><i class="fas fa-hourglass-half"></i> 筹备中</button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 活动详情：全宽 -->
      <div class="desc-full">
        <h3 class="card-heading">活动详情</h3>
        <div v-if="activity.description" class="desc-body rich-content" v-html="formatDescription(activity.description)"></div>
        <p v-else class="empty-hint">暂无详细描述</p>
      </div>

      <!-- 报名须知 -->
      <div class="desc-full">
        <h3 class="card-heading">报名须知</h3>
        <ul class="notice-list">
          <li>请确保个人信息准确无误</li>
          <li>报名后请等待审核通知</li>
          <li>活动当天请准时签到</li>
          <li>如有疑问请联系工作人员</li>
        </ul>
      </div>

      <!-- 返回 -->
      <div class="back-row">
        <button class="filter-tag" @click="$router.push('/activity')"><i class="fas fa-arrow-left"></i> 返回列表</button>
      </div>
    </div>

    <!-- 未找到 -->
    <div v-else class="page-body not-found-body">
      <i class="fas fa-exclamation-triangle not-found-icon"></i>
      <p>未找到该活动</p>
      <button class="filter-tag" @click="$router.push('/activity')">返回列表</button>
    </div>

    <!-- 报名弹窗 -->
    <a-modal v-model:open="isSignupModalVisible" title="活动报名" @ok="handleSignupOk" @cancel="isSignupModalVisible = false">
      <div class="signup-form">
        <h3>{{ activity?.title }}</h3>
        <p><strong>活动时间：</strong>{{ formatDateTime(activity?.startTime) }} 至 {{ formatDateTime(activity?.endTime) }}</p>
        <p><strong>活动地点：</strong>{{ activity?.location }}</p>
        <a-alert message="温馨提示" description="提交报名后，我们会尽快审核您的申请，请保持手机畅通。" type="info" show-icon style="margin-top: 16px" />
      </div>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import dayjs from 'dayjs'
import { getActivityDetail, signupActivity } from '@/api/ActivityApi'
import { useUserStore } from '@/store/user'
import '@/styles/scroll-header.css'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const activity = ref(null)
const loading = ref(false)
const isSignupModalVisible = ref(false)

function formatDateTime(dateStr) {
  return dateStr ? dayjs(dateStr).format('YYYY-MM-DD HH:mm') : '-'
}
function formatDescription(desc) { return desc ? desc.replace(/\n/g, '<br>') : '' }
function getCoverUrl(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return path.startsWith('/') ? path : '/' + path
}

function loadDetail() {
  loading.value = true
  getActivityDetail({ activityId: route.params.id }, {
    onSuccess: (data) => { activity.value = data; loading.value = false },
    onError: () => { loading.value = false; message.error('加载失败'); router.back() }
  })
}
function handleSignup() {
  if (!userStore.isLoggedIn) { message.warning('请先登录'); router.push('/login'); return }
  isSignupModalVisible.value = true
}
function handleSignupOk() {
  if (!userStore.userId) { message.error('用户信息异常'); return }
  const activityId = activity.value.id
  if (!activityId) { message.error('活动ID不能为空'); return }
  signupActivity({ activityId, userId: userStore.userId }, {
    onSuccess: () => { message.success('报名成功，请等待审核'); isSignupModalVisible.value = false; loadDetail() },
    successMsg: false
  })
}
onMounted(() => loadDetail())
</script>

<style scoped>
.activity-detail-page { min-height: 100vh; }

/* 元信息条 */
.meta-bar { display: flex; align-items: center; justify-content: center; gap: 20px; flex-wrap: wrap; margin-bottom: 32px; }
.meta-tag { display: inline-flex; align-items: center; gap: 6px; font-size: 13px; color: #999; }
.meta-tag i { color: #D4282D; font-size: 12px; }
.meta-tag.type-tag { background: #8B1A1A; color: #fff; padding: 3px 14px; font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; letter-spacing: 1px; }
.meta-tag.type-tag i { color: rgba(255,255,255,0.7); }
.meta-tag.status-tag.status-1 i { color: #1890ff; }
.meta-tag.status-tag.status-2 i { color: #52c41a; }
.meta-tag.status-tag.status-3 i { color: #999; }

/* 主体布局 */
.detail-top { display: flex; gap: 0; margin-bottom: 24px; height: 350px; }
.cover-col { flex: 3; min-width: 0; height: 350px; }
.info-col { flex: 3; min-width: 0; height: 350px; display: flex; flex-direction: column; }

/* 封面区 */
.cover-box { border: 1px solid #e8e0d4; background: #fff; overflow: hidden; position: relative; height: 100%; }
.main-cover { width: 100%; display: block; height: 100%; object-fit: cover; background: #faf8f3; }
.no-cover { text-align: center; color: #ccc; background: #faf8f3; height: 100%; display: flex; flex-direction: column; align-items: center; justify-content: center; }
.no-cover i { font-size: 48px; display: block; margin-bottom: 12px; }
.no-cover p { font-size: 14px; letter-spacing: 2px; color: #ccc; }

/* 信息卡片 */
.info-card { border: 1px solid #e8e0d4; background: #fff; padding: 24px; position: relative; }
.info-summary-card { flex: 1; display: flex; flex-direction: column; overflow: hidden; height: 350px; box-sizing: border-box; background: url('@/assets/abstract.jpg') center/cover no-repeat; border-color: #3a2a1a; }
.info-summary-card .card-heading { color: rgba(255,255,255,0.9); border-bottom-color: rgba(255,255,255,0.15); font-size: 18px; letter-spacing: 4px; }
.info-summary-card .card-heading::after { background: #c5a572; }
.info-scroll { flex: 1; overflow-y: auto; min-height: 0; margin-right: -24px; padding-right: 24px; }
.info-scroll::-webkit-scrollbar { width: 0; display: none; }
.info-scroll { scrollbar-width: none; }

/* 信息行 */
.info-items { display: flex; flex-direction: column; justify-content: center; }
.info-row { display: flex; align-items: baseline; padding: 12px 0; border-bottom: 1px solid rgba(255,255,255,0.08); }
.info-row:last-child { border-bottom: none; }
.info-label { flex-shrink: 0; width: 80px; font-size: 14px; color: rgba(255,255,255,0.5); letter-spacing: 2px; font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; }
.info-value { flex: 1; font-size: 16px; color: rgba(255,255,255,0.9); letter-spacing: 1px; }

/* 报名按钮 */
.signup-action { padding-top: 16px; text-align: center; }
.signup-action .filter-tag { letter-spacing: 2px; }
.signup-action .filter-tag i { margin-right: 6px; }
.signup-action .filter-tag[disabled] { opacity: 0.5; cursor: not-allowed; }

/* 卡片标题 */
.card-heading { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; font-size: 16px; color: #2C2C2C; margin: 0 0 16px 0; padding-bottom: 12px; border-bottom: 1px solid #f0ebe3; letter-spacing: 3px; position: relative; }
.card-heading::after { content: ''; position: absolute; bottom: -1px; left: 0; width: 40px; height: 2px; background: #D4282D; }

/* 详细介绍全宽 */
.desc-full { border: 1px solid #e8e0d4; background: #fff; padding: 24px; margin-bottom: 24px; }
.desc-body { font-size: 14px; line-height: 2; color: #555; text-align: justify; }
.empty-hint { color: #ccc; text-align: center; padding: 20px 0; font-size: 14px; }

/* 报名须知 */
.notice-list { padding-left: 20px; margin: 0; }
.notice-list li { font-size: 14px; color: #555; line-height: 2.2; }

/* 返回 */
.back-row { text-align: center; padding-top: 16px; }
.back-row .filter-tag i { margin-right: 6px; }

/* 未找到 */
.not-found-body { text-align: center; padding-top: 100px; padding-bottom: 100px; }
.not-found-icon { font-size: 64px; color: #d4d4d4; display: block; margin-bottom: 16px; }
.not-found-body p { font-size: 16px; color: #999; margin-bottom: 24px; letter-spacing: 2px; }

/* 报名弹窗 */
.signup-form h3 { font-size: 18px; font-weight: 500; margin-bottom: 16px; }
.signup-form p { margin-bottom: 8px; line-height: 1.8; }

/* 响应式 */
@media (max-width: 1024px) {
  .detail-top { flex-direction: column; height: auto; }
  .cover-col { height: 240px; }
  .info-col { height: auto; }
  .info-summary-card { height: auto; max-height: 300px; }
}
@media (max-width: 768px) {
  .meta-bar { gap: 12px; }
}
</style>
