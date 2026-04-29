<template>
  <div class="inheritor-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <router-link to="/inheritor">传承人</router-link>
          <span class="separator">&gt;</span>
          <span class="current">{{ inheritor?.name || '传承人详情' }}</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">{{ inheritor?.name || '传承人详情' }}</span>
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
    <div v-else-if="inheritor" class="page-body">
      <!-- 元信息条 -->
      <div class="meta-bar">
        <span v-if="inheritor.title" class="meta-tag title-tag"><i class="fas fa-award"></i> {{ inheritor.title }}</span>
        <span v-if="inheritor.region" class="meta-tag"><i class="fas fa-map-marker-alt"></i> {{ inheritor.region }}</span>
        <span class="meta-tag"><i class="fas fa-calendar-alt"></i> {{ formatDate(inheritor.createTime) }}</span>
      </div>

      <!-- 上部：头像(左) + 简介(右)，等高0间距 -->
      <div class="detail-top">
        <div class="avatar-col">
          <div class="avatar-box">
            <img v-if="inheritor.avatarPath" :src="inheritor.avatarPath" :alt="inheritor.name" class="main-avatar" />
            <div v-else class="no-avatar"><i class="fas fa-user"></i><p>暂无头像</p></div>
          </div>
        </div>
        <div class="info-col">
          <div class="info-card info-summary-card">
            <h3 class="card-heading">传承人简介</h3>
            <div class="info-scroll">
              <div class="info-items">
                <div v-if="inheritor.name" class="info-row">
                  <span class="info-label">姓名</span>
                  <span class="info-value">{{ inheritor.name }}</span>
                </div>
                <div v-if="inheritor.title" class="info-row">
                  <span class="info-label">称号</span>
                  <span class="info-value">{{ inheritor.title }}</span>
                </div>
                <div v-if="inheritor.region" class="info-row">
                  <span class="info-label">地区</span>
                  <span class="info-value">{{ inheritor.region }}</span>
                </div>
                <div v-if="inheritor.createTime" class="info-row">
                  <span class="info-label">收录时间</span>
                  <span class="info-value">{{ formatDate(inheritor.createTime) }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 详细介绍：全宽 -->
      <div class="desc-full">
        <h3 class="card-heading">详细介绍</h3>
        <div v-if="inheritor.bio" class="desc-body rich-content" v-html="formatDescription(inheritor.bio)"></div>
        <p v-else class="empty-hint">暂无详细介绍</p>
      </div>

      <!-- 代表作品 -->
      <div v-if="inheritor.heritageItems && inheritor.heritageItems.length > 0" class="section-wrap">
        <h2 class="section-heading">代表作品</h2>
        <table class="works-table">
          <thead>
            <tr>
              <th style="width:80px">序号</th>
              <th>作品名称</th>
              <th style="width:120px">类别</th>
              <th style="width:100px">地区</th>
              <th style="width:80px">状态</th>
              <th style="width:80px">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(item, idx) in inheritor.heritageItems" :key="item.id">
              <td class="cell-center">{{ idx + 1 }}</td>
              <td class="cell-title">{{ item.title }}</td>
              <td class="cell-center">{{ item.category || '-' }}</td>
              <td class="cell-center">{{ item.region || '-' }}</td>
              <td class="cell-center">{{ item.statusName || '-' }}</td>
              <td class="cell-center"><a class="table-link" @click="handleItemClick(item)">查看</a></td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 返回 -->
      <div class="back-row">
        <button class="filter-tag" @click="$router.push('/inheritor')"><i class="fas fa-arrow-left"></i> 返回列表</button>
      </div>
    </div>

    <!-- 未找到 -->
    <div v-else class="page-body not-found-body">
      <i class="fas fa-exclamation-triangle not-found-icon"></i>
      <p>未找到该传承人</p>
      <button class="filter-tag" @click="$router.push('/inheritor')">返回列表</button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { getInheritorById } from '@/api/InheritorApi'
import '@/styles/scroll-header.css'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const inheritor = ref(null)

function formatDate(dateStr) {
  if (!dateStr) return ''
  try { const d = new Date(dateStr); return `${d.getFullYear()}年${d.getMonth()+1}月${d.getDate()}日` } catch { return '' }
}
function formatDescription(desc) { return desc ? desc.replace(/\n/g, '<br>') : '' }

function fetchDetail() {
  const id = route.params.id
  if (!id) { message.error('传承人ID不能为空'); router.push('/inheritor'); return }
  loading.value = true
  getInheritorById(id, {
    onSuccess: (res) => { inheritor.value = res; loading.value = false },
    onError: () => { message.error('获取传承人详情失败'); loading.value = false }
  })
}
function handleItemClick(item) {
  router.push(`/heritage/${item.id}`)
}
onMounted(() => fetchDetail())
</script>

<style scoped>
.inheritor-detail-page { min-height: 100vh; }

/* 元信息条 */
.meta-bar { display: flex; align-items: center; justify-content: center; gap: 20px; flex-wrap: wrap; margin-bottom: 32px; }
.meta-tag { display: inline-flex; align-items: center; gap: 6px; font-size: 13px; color: #999; }
.meta-tag i { color: #D4282D; font-size: 12px; }
.meta-tag.title-tag { background: #8B1A1A; color: #fff; padding: 3px 14px; font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; letter-spacing: 1px; }
.meta-tag.title-tag i { color: rgba(255,255,255,0.7); }

/* 主体布局 */
.detail-top { display: flex; gap: 0; margin-bottom: 24px; height: 420px; }
.avatar-col { flex: 3; min-width: 0; height: 420px; }
.info-col { flex: 3; min-width: 0; height: 420px; display: flex; flex-direction: column; }

/* 头像区 */
.avatar-box { border: 1px solid #e8e0d4; background: #fff; overflow: hidden; position: relative; height: 100%; }
.main-avatar { width: 100%; display: block; height: 100%; object-fit: cover; background: #faf8f3; }
.no-avatar { text-align: center; color: #ccc; background: #faf8f3; height: 100%; display: flex; flex-direction: column; align-items: center; justify-content: center; }
.no-avatar i { font-size: 48px; display: block; margin-bottom: 12px; }
.no-avatar p { font-size: 14px; letter-spacing: 2px; color: #ccc; }

/* 信息卡片 */
.info-card { border: 1px solid #e8e0d4; background: #fff; padding: 24px; position: relative; }
.info-summary-card { flex: 1; display: flex; flex-direction: column; overflow: hidden; height: 420px; box-sizing: border-box; background: url('@/assets/abstract.jpg') center/cover no-repeat; border-color: #3a2a1a; }
.info-summary-card .card-heading { color: rgba(255,255,255,0.9); border-bottom-color: rgba(255,255,255,0.15); font-size: 18px; letter-spacing: 4px; }
.info-summary-card .card-heading::after { background: #c5a572; }
.info-scroll { flex: 1; overflow-y: auto; min-height: 0; margin-right: -24px; padding-right: 24px; }
.info-scroll::-webkit-scrollbar { width: 0; display: none; }
.info-scroll { scrollbar-width: none; }

/* 信息行 */
.info-items { display: flex; flex-direction: column; justify-content: center; height: 100%; }
.info-row { display: flex; align-items: baseline; padding: 16px 0; border-bottom: 1px solid rgba(255,255,255,0.08); }
.info-row:last-child { border-bottom: none; }
.info-label { flex-shrink: 0; width: 90px; font-size: 16px; color: rgba(255,255,255,0.5); letter-spacing: 3px; font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; }
.info-value { flex: 1; font-size: 18px; color: rgba(255,255,255,0.9); letter-spacing: 2px; }
/* 卡片标题 */
.card-heading { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; font-size: 16px; color: #2C2C2C; margin: 0 0 16px 0; padding-bottom: 12px; border-bottom: 1px solid #f0ebe3; letter-spacing: 3px; position: relative; }
.card-heading::after { content: ''; position: absolute; bottom: -1px; left: 0; width: 40px; height: 2px; background: #D4282D; }

/* 详细介绍全宽 */
.desc-full { border: 1px solid #e8e0d4; background: #fff; padding: 24px; margin-bottom: 48px; }
.desc-body { font-size: 14px; line-height: 2; color: #555; text-align: justify; }
.empty-hint { color: #ccc; text-align: center; padding: 20px 0; font-size: 14px; }

/* 区块标题 */
.section-wrap { margin-bottom: 48px; }
.section-heading { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; font-size: 20px; color: #2C2C2C; text-align: center; letter-spacing: 6px; margin: 0 0 28px 0; padding-bottom: 16px; position: relative; }
.section-heading::after { content: ''; position: absolute; bottom: 0; left: 50%; transform: translateX(-50%); width: 60px; height: 2px; background: #D4282D; }

/* 代表作品表格 */
.works-table { width: 100%; border-collapse: collapse; border: 1px solid #e8e0d4; }
.works-table thead tr { background: url('@/assets/table-head.png') center/cover no-repeat; }
.works-table th { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; font-size: 14px; color: #fff; letter-spacing: 2px; padding: 14px 16px; text-align: center; border: 1px solid rgba(255,255,255,0.15); }
.works-table td { font-size: 14px; color: #555; padding: 12px 16px; border: 1px solid #e8e0d4; background: #fff; }
.works-table tbody tr:hover td { background: #faf8f3; }
.cell-center { text-align: center; }
.cell-title { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; color: #2C2C2C; letter-spacing: 1px; }
.table-link { color: #D4282D; cursor: pointer; letter-spacing: 1px; }
.table-link:hover { text-decoration: underline; }

/* 返回 */
.back-row { text-align: center; padding-top: 16px; }
.back-row .filter-tag i { margin-right: 6px; }

/* 未找到 */
.not-found-body { text-align: center; padding-top: 100px; padding-bottom: 100px; }
.not-found-icon { font-size: 64px; color: #d4d4d4; display: block; margin-bottom: 16px; }
.not-found-body p { font-size: 16px; color: #999; margin-bottom: 24px; letter-spacing: 2px; }

/* 响应式 */
@media (max-width: 1024px) {
  .detail-top { flex-direction: column; height: auto; }
  .avatar-col { height: 240px; }
  .info-col { height: auto; }
  .info-summary-card { height: auto; max-height: 200px; }
}
@media (max-width: 768px) {
  .meta-bar { gap: 12px; }
  .works-table th, .works-table td { padding: 8px 10px; font-size: 12px; }
}
</style>
