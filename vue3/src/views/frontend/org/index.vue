<template>
  <div class="org-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <span class="current">机构</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">机构</span>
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

    <!-- 内容区 -->
    <div class="org-content">
      <a-spin :spinning="loading">
        <div v-for="group in groupedData" :key="group.id" class="org-section">
          <!-- 一级分类标题 -->
          <div class="section-title-wrap">
            <span class="section-title-line"></span>
            <h2 class="section-title">{{ group.name }}</h2>
            <span class="section-title-line"></span>
          </div>

          <!-- 机构卡片网格 -->
          <div class="org-grid">
            <div
              v-for="item in group.organizations"
              :key="item.id"
              class="org-card"
              @click="goDetail(item.id)"
            >
              <!-- 左上角二级分类标签 -->
              <span class="org-badge">{{ item.categoryName }}</span>
              <div class="org-card-body">
                <div class="org-icon-wrap">
                  <i class="fas fa-university"></i>
                </div>
                <h3 class="org-name">{{ item.name }}</h3>
                <p class="org-intro" v-if="item.introduction">{{ stripHtml(item.introduction) }}</p>
              </div>
            </div>
          </div>
        </div>

        <div v-if="!loading && groupedData.length === 0" class="page-empty">
          <i class="fas fa-university" style="font-size:48px;color:#ddd"></i>
          <p>暂无机构数据</p>
        </div>
      </a-spin>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getEnabledOrganizations } from '@/api/OrganizationApi'
import { getOrgCategoryTree } from '@/api/OrgCategoryApi'
import '@/styles/scroll-header.css'

const router = useRouter()
const loading = ref(false)
const groupedData = ref([])

const stripHtml = (html) => {
  if (!html) return ''
  const text = html.replace(/<[^>]+>/g, '').replace(/&nbsp;/g, ' ')
  return text.length > 80 ? text.substring(0, 80) + '...' : text
}

const fetchData = () => {
  loading.value = true
  // 同时获取分类树和机构列表
  let tree = []
  let orgs = []
  let done = 0

  const tryBuild = () => {
    done++
    if (done < 2) return
    // 构建按一级分类分组的数据
    // 收集每个一级分类下所有二级分类的ID
    const result = tree.map(topCat => {
      const childIds = (topCat.children || []).map(c => c.id)
      const matched = orgs.filter(o => childIds.includes(o.categoryId))
      return {
        id: topCat.id,
        name: topCat.name,
        organizations: matched
      }
    }).filter(g => g.organizations.length > 0)

    groupedData.value = result
    loading.value = false
  }

  getOrgCategoryTree({
    onSuccess: (data) => { tree = data || []; tryBuild() },
    onError: () => { tryBuild() }
  })

  getEnabledOrganizations({
    onSuccess: (data) => { orgs = data || []; tryBuild() },
    onError: () => { tryBuild() }
  })
}

const goDetail = (id) => { router.push(`/org/${id}`) }

onMounted(() => { fetchData() })
</script>

<style scoped>
.org-page {
  min-height: 100vh;
}

.org-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 40px 60px;
}

/* 一级分类区域 */
.org-section {
  margin-bottom: 48px;
}

.section-title-wrap {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 28px;
}

.section-title {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 22px;
  color: #2C2C2C;
  letter-spacing: 4px;
  margin: 0;
  white-space: nowrap;
  flex-shrink: 0;
}

.section-title-line {
  flex: 1;
  height: 1px;
  background: linear-gradient(to right, transparent, #d3c8bc, transparent);
}

/* 卡片网格 */
.org-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

/* 机构卡片 */
.org-card {
  background: #fff;
  border: 1px solid #e8e0d4;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

/* 四角装饰 */
.org-card::before,
.org-card::after {
  content: '';
  position: absolute;
  width: calc(100% - 16px);
  height: calc(100% - 16px);
  pointer-events: none;
  transition: border-color 0.3s;
}

.org-card::before {
  top: 4px;
  left: 4px;
  border-top: 1px solid #e8e0d4;
  border-left: 1px solid #e8e0d4;
}

.org-card::after {
  bottom: 4px;
  right: 4px;
  border-bottom: 1px solid #e8e0d4;
  border-right: 1px solid #e8e0d4;
}

.org-card:hover {
  border-color: #D4282D;
  box-shadow: 0 6px 24px rgba(139, 26, 26, 0.1);
  transform: translateY(-2px);
}

.org-card:hover::before,
.org-card:hover::after {
  border-color: rgba(212, 40, 45, 0.3);
}

/* 左上角二级分类标签 */
.org-badge {
  position: absolute;
  top: 0;
  left: 0;
  background: #D4282D;
  color: #fff;
  font-size: 12px;
  padding: 4px 14px;
  letter-spacing: 1px;
  z-index: 2;
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
}

.org-card-body {
  padding: 36px 24px 24px;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  min-height: 180px;
}

.org-icon-wrap {
  width: 52px;
  height: 52px;
  background: linear-gradient(135deg, #faf6f3, #f0ebe4);
  border: 1px solid #e8e0d4;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #8B1A1A;
  font-size: 20px;
  margin-bottom: 14px;
}

.org-name {
  margin: 0 0 10px;
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 15px;
  color: #2C2C2C;
  letter-spacing: 1px;
  line-height: 1.5;
}

.org-card:hover .org-name {
  color: #8B1A1A;
}

.org-intro {
  margin: 0;
  font-size: 12px;
  color: #999;
  line-height: 1.8;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

@media (max-width: 1024px) {
  .org-content { padding: 0 20px 40px; }
  .org-grid { grid-template-columns: repeat(2, 1fr); }
}

@media (max-width: 768px) {
  .org-grid { grid-template-columns: 1fr; }
  .section-title { font-size: 18px; letter-spacing: 2px; }
}
</style>
