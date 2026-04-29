<template>
  <div class="inheritor-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <span class="current">传承人</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">国家级非物质文化遗产代表性项目代表性传承人</span>
            <span class="deco deco-right"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
          </h1>
          <div class="title-divider">
            <img src="@/assets/icons/line-left.svg" class="divider-ornament" alt="" />
            <span class="divider-line"></span>
            <img src="@/assets/icons/line-right.svg" class="divider-ornament" alt="" />
          </div>
          <div class="page-intro">
            <p>非物质文化遗产是以其传承人的实践活动为主要载体的"活"的文化形态。确保非物质文化遗产的传承性，是《中华人民共和国非物质文化遗产法》所规定的非物质文化遗产保护工作重要原则之一。各级非物质文化遗产代表性传承人不仅肩负着延续传统文脉的使命，彰显着遗产实践能力的最高水平，还不断地将天才般的个性创造融入传承实践活动中，对确保非物质文化遗产的持久传承发挥着不可替代的作用。因此，保护代表性传承人是非物质文化遗产保护工作的重要内容。</p>
            <p>2007年、2008年、2009年、2012年、2018年、2025年国家文化主管部门先后命名了六批国家级非物质文化遗产代表性项目代表性传承人。在非物质文化遗产代表性传承人动态管理和退出机制下，先后有12人失去国家级代表性传承人资格。截至2025年3月，国家级非物质文化遗产代表性传承人共3998人。</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 筛选栏 -->
    <div class="page-filter-bar">
      <div class="filter-row">
        <a-input
          v-model:value="filters.name"
          placeholder="搜索传承人姓名"
          allow-clear
          style="width: 240px"
          @pressEnter="handleSearch"
        >
          <template #prefix><i class="fas fa-search" style="color:#ccc"></i></template>
        </a-input>
        <a-input
          v-model:value="filters.region"
          placeholder="地区"
          allow-clear
          style="width: 160px"
          @pressEnter="handleSearch"
        />
        <button class="filter-tag active" @click="handleSearch">搜索</button>
        <button class="filter-tag" @click="handleReset">重置</button>
      </div>
    </div>

    <!-- 内容区 -->
    <div class="page-body">
      <div v-if="loading" class="loading-wrap">
        <a-spin size="large" />
      </div>

      <div v-else-if="inheritorList.length > 0" class="inheritor-grid">
        <div
          v-for="person in inheritorList"
          :key="person.id"
          class="inheritor-card"
          @click="goToDetail(person.id)"
        >
          <div class="card-avatar">
            <img
              v-if="person.avatarPath"
              :src="person.avatarPath"
              :alt="person.name"
              class="avatar-img"
            />
            <div v-else class="avatar-placeholder">
              {{ person.name ? person.name.charAt(0) : '?' }}
            </div>
          </div>
          <div class="card-body">
            <h3 class="person-name">{{ person.name }}</h3>
            <span v-if="person.title" class="person-title">{{ person.title }}</span>
            <div v-if="person.region" class="person-region">
              <i class="fas fa-map-marker-alt"></i> {{ person.region }}
            </div>
            <p v-if="person.bio" class="person-bio">{{ getShortBio(person.bio) }}</p>
          </div>
        </div>
      </div>

      <div v-else class="page-empty">
        <p>暂无传承人信息</p>
      </div>

      <div v-if="total > 0" class="page-pagination">
        <a-pagination
          v-model:current="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :show-size-changer="false"
          :show-total="t => `共 ${t} 位传承人`"
          @change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getInheritorPage } from '@/api/InheritorApi'
import '@/styles/scroll-header.css'

const router = useRouter()
const filters = reactive({ name: '', region: '' })
const inheritorList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

const fetchInheritors = () => {
  loading.value = true
  getInheritorPage({ current: currentPage.value, size: pageSize.value, name: filters.name, region: filters.region }, {
    onSuccess: (res) => { inheritorList.value = res.records || []; total.value = res.total || 0; loading.value = false },
    onError: () => { loading.value = false }
  })
}

const handleSearch = () => { currentPage.value = 1; fetchInheritors() }
const handleReset = () => { Object.assign(filters, { name: '', region: '' }); currentPage.value = 1; fetchInheritors() }
const handlePageChange = (page) => { currentPage.value = page; fetchInheritors(); window.scrollTo({ top: 0, behavior: 'smooth' }) }
const getShortBio = (bio) => bio && bio.length > 80 ? bio.substring(0, 80) + '...' : bio || ''
const goToDetail = (id) => router.push(`/inheritor/${id}`)

onMounted(() => fetchInheritors())
</script>

<style scoped>
.inheritor-page {
  min-height: 100vh;
}

.page-intro {
  max-width: 1200px;
  margin: 20px auto 0;
  font-size: 14px;
  color: #0f0f0f;
  line-height: 2;
  text-align: justify;
}

.page-intro p {
  text-indent: 2em;
  margin: 0 0 8px;
}

.loading-wrap {
  display: flex;
  justify-content: center;
  padding: 80px 0;
}

.inheritor-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.inheritor-card {
  display: flex;
  gap: 20px;
  padding: 24px;
  background: #fff;
  border: 1px solid #e8e0d4;
  cursor: pointer;
}

.inheritor-card:hover {
  border-color: #D4282D;
}

.card-avatar {
  flex-shrink: 0;
}

.avatar-img {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #D4282D;
}

.avatar-placeholder {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: #D4282D;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36px;
  font-weight: bold;
}

.card-body {
  flex: 1;
  min-width: 0;
}

.person-name {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 18px;
  color: #2C2C2C;
  margin: 0 0 6px;
  letter-spacing: 2px;
}

.person-title {
  display: inline-block;
  font-size: 12px;
  color: #D4282D;
  border: 1px solid #D4282D;
  padding: 1px 10px;
  margin-bottom: 8px;
}

.person-region {
  font-size: 13px;
  color: #999;
  margin-bottom: 8px;
}

.person-region i {
  color: #D4282D;
  margin-right: 4px;
}

.person-bio {
  font-size: 13px;
  color: #999;
  line-height: 1.6;
  margin: 0;
  padding-top: 8px;
  border-top: 1px solid #f0ebe3;
}

@media (max-width: 1024px) {
  .inheritor-grid { grid-template-columns: repeat(2, 1fr); }
}
@media (max-width: 768px) {
  .inheritor-grid { grid-template-columns: 1fr; }
}
</style>
