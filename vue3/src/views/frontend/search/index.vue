<template>
  <div class="search-page">
    <!-- Hero 搜索区域 -->
    <div class="search-hero">
      <div class="hero-overlay"></div>
      <div class="hero-content">
        <!-- 大标题 -->
        <div class="hero-title-row">
          <h1 class="hero-page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">搜索</span>
            <span class="deco deco-right"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
          </h1>
        </div>
        <div class="hero-search-box">
          <input
            ref="heroInputRef"
            v-model="keyword"
            class="hero-input"
            placeholder="搜索"
            @keyup.enter="handleSearch"
          />
          <button class="hero-search-btn" @click="handleSearch">
            <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
          </button>
        </div>
        <div class="hero-hot-tags">
          搜索热词：
          <span v-for="tag in hotTags" :key="tag" class="hot-tag" @click="searchTag(tag)">{{ tag }}</span>
        </div>
        <div class="hero-date-filter">
          <a-date-picker
            v-model:value="startDate"
            placeholder="开始日期"
            format="YYYY-MM-DD"
            valueFormat="YYYY-MM-DD"
            :allowClear="true"
            class="hero-date-picker"
          />
          <span class="date-separator">—</span>
          <a-date-picker
            v-model:value="endDate"
            placeholder="结束日期"
            format="YYYY-MM-DD"
            valueFormat="YYYY-MM-DD"
            :allowClear="true"
            class="hero-date-picker"
          />
          <button class="date-search-btn" @click="handleSearch">筛 选</button>
        </div>
      </div>
    </div>

    <!-- 类型Tab + 结果列表 -->
    <div class="search-body" v-if="searched">
      <div class="type-tabs-wrap">
        <div class="type-tabs">
          <button
            v-for="tab in typeTabs"
            :key="tab.key"
            class="type-tab"
            :class="{ active: selectedType === tab.key }"
            @click="switchType(tab.key)"
          >
            {{ tab.label }}
            <span class="tab-count" v-if="typeCounts[tab.key] !== undefined">({{ typeCounts[tab.key] }})</span>
          </button>
        </div>
        <div class="sort-options">
          <span class="sort-label" :class="{ active: sortBy === 'time' }" @click="sortBy = 'time'; doSearch()">按时间排序 ↓</span>
        </div>
      </div>

      <div class="results-wrap">
        <a-spin :spinning="loading">
          <div v-if="results.length > 0" class="result-list">
            <div v-for="item in results" :key="item.type + '-' + item.id" class="result-item" @click="goDetail(item)">
              <div class="result-main">
                <div class="result-title-row">
                  <a class="result-title" v-html="highlightKw(item.title)"></a>
                  <span class="result-date">{{ formatDate(item.createTime) }}</span>
                </div>
                <div class="result-tag-row">
                  <a-tag :color="typeColorMap[item.type]" size="small">{{ item.typeName }}</a-tag>
                </div>
                <p class="result-summary" v-if="item.summary" v-html="highlightKw(item.summary)"></p>
              </div>
            </div>
          </div>
          <div v-else-if="!loading" class="page-empty">
            <p>未找到与"{{ keyword }}"相关的结果</p>
          </div>
        </a-spin>
        <div v-if="total > pageSize" class="page-pagination">
          <a-pagination v-model:current="currentPage" :total="total" :pageSize="pageSize" show-quick-jumper @change="onPageChange" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { globalSearch, searchCount } from '@/api/SearchApi'
import '@/styles/scroll-header.css'

const route = useRoute()
const router = useRouter()
const heroInputRef = ref(null)

const keyword = ref('')
const selectedType = ref('all')
const startDate = ref(null)
const endDate = ref(null)
const results = ref([])
const loading = ref(false)
const searched = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = 10
const sortBy = ref('time')
const typeCounts = ref({})

const hotTags = ['非遗', '传承人', '民俗文化', '二十四节气', '手工', '传承']

const typeTabs = [
  { key: 'all', label: '全部' },
  { key: 'heritage', label: '非遗作品' },
  { key: 'news', label: '资讯' },
  { key: 'academic', label: '学术' },
  { key: 'policy', label: '政策法规' },
  { key: 'encyclopedia', label: '百科' },
  { key: 'organization', label: '机构' }
]

const typeColorMap = {
  heritage: '#8B4513', news: '#1890ff', academic: '#52c41a',
  policy: '#722ed1', encyclopedia: '#fa8c16', organization: '#13c2c2'
}

const detailRouteMap = {
  heritage: (id) => '/heritage/' + id,
  news: (id) => '/news/' + id,
  academic: (id) => '/academic/detail/' + id,
  policy: (id) => '/policy/' + id,
  encyclopedia: () => '/encyclopedia/knowledge',
  organization: (id) => '/org/' + id
}

onMounted(() => {
  keyword.value = route.query.keyword || ''
  selectedType.value = route.query.type || 'all'
  startDate.value = route.query.startDate || null
  endDate.value = route.query.endDate || null
  if (keyword.value) { doSearch(); fetchCounts() }
  else { nextTick(() => heroInputRef.value?.focus()) }
})

function searchTag(tag) { keyword.value = tag; handleSearch() }

function handleSearch() {
  currentPage.value = 1
  selectedType.value = 'all'
  updateQuery()
  doSearch()
  fetchCounts()
}

function switchType(key) { selectedType.value = key; currentPage.value = 1; doSearch() }
function onPageChange(page) { currentPage.value = page; doSearch() }

function updateQuery() {
  router.replace({ query: {
    keyword: keyword.value || undefined,
    type: selectedType.value !== 'all' ? selectedType.value : undefined,
    startDate: startDate.value || undefined,
    endDate: endDate.value || undefined
  }})
}

function doSearch() {
  if (!keyword.value.trim()) return
  loading.value = true
  searched.value = true
  globalSearch({
    keyword: keyword.value.trim(),
    type: selectedType.value === 'all' ? undefined : selectedType.value,
    startDate: startDate.value || undefined,
    endDate: endDate.value || undefined,
    current: currentPage.value,
    size: pageSize
  }, {
    onSuccess: (data) => { results.value = data.records || []; total.value = Number(data.total) || 0; loading.value = false },
    onError: () => { results.value = []; total.value = 0; loading.value = false }
  })
}

function fetchCounts() {
  if (!keyword.value.trim()) return
  searchCount({
    keyword: keyword.value.trim(),
    startDate: startDate.value || undefined,
    endDate: endDate.value || undefined
  }, { onSuccess: (data) => { typeCounts.value = data || {} } })
}

function goDetail(item) {
  const fn = detailRouteMap[item.type]
  if (fn) router.push(fn(item.id))
}

function formatDate(t) {
  if (!t) return ''
  return t.replace('T', ' ').substring(0, 10)
}

function highlightKw(text) {
  if (!text || !keyword.value.trim()) return text || ''
  const kw = keyword.value.trim()
  const escaped = kw.replace(/[.*+?^${}()|[\]\\]/g, function(m) { return '\\' + m })
  const parts = text.split(new RegExp('(' + escaped + ')', 'gi'))
  return parts.map(function(part) {
    if (part.toLowerCase() === kw.toLowerCase()) return '<em class="hl">' + part + '</em>'
    return part
  }).join('')
}
</script>

<style scoped>
.search-hero {
  position: relative;
  background: url('@/assets/search.png') center/cover no-repeat;
  min-height: 320px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: -87px;
  padding-top: 87px;
}
.hero-overlay { position: absolute; inset: 0; background: rgba(30, 40, 55, 0.55); }
.hero-content {
  position: relative; z-index: 1;
  display: flex; flex-direction: column; align-items: center; gap: 18px;
  padding: 40px 20px 36px; width: 100%; max-width: 680px;
}
/* hero 大标题 */
.hero-title-row { text-align: center; }
.hero-page-title {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 32px; color: #fff; margin: 0;
  display: inline-flex; align-items: center; gap: 12px; letter-spacing: 0;
}
.hero-page-title .title-text { letter-spacing: 6px; margin-right: -6px; }
.hero-page-title .deco { display: flex; align-items: center; width: 24px; height: 24px; flex-shrink: 0; filter: brightness(0) invert(1); }
.hero-page-title .deco img { width: 100%; height: 100%; object-fit: contain; }
.hero-page-title .deco-right { transform: scaleX(-1); }
.hero-search-box {
  display: flex; width: 100%; max-width: 560px;
  background: #fff; overflow: hidden; box-shadow: 0 4px 24px rgba(0,0,0,0.18);
}
.hero-input {
  flex: 1; border: none; outline: none; padding: 14px 20px;
  font-size: 16px; color: #333; background: transparent;
}
.hero-input::placeholder { color: #bbb; }
.hero-search-btn {
  width: 56px; background: #3b5998; border: none; cursor: pointer;
  display: flex; align-items: center; justify-content: center; color: #fff; transition: background 0.2s;
}
.hero-search-btn:hover { background: #2d4a86; }
.hero-hot-tags {
  font-size: 13px; color: rgba(255,255,255,0.7);
  display: flex; align-items: center; gap: 8px; flex-wrap: wrap; justify-content: center;
}
.hot-tag {
  color: rgba(255,255,255,0.85); cursor: pointer; transition: color 0.2s;
  text-decoration: underline; text-decoration-color: transparent;
}
.hot-tag:hover { color: #fff; text-decoration-color: rgba(255,255,255,0.6); }
.hero-date-filter { display: flex; align-items: center; gap: 10px; }
.hero-date-picker { width: 150px; }
.hero-date-picker :deep(.ant-picker) { border-radius: 0; background: rgba(255,255,255,0.9); }
.date-separator { color: rgba(255,255,255,0.6); font-size: 14px; }
.date-search-btn {
  padding: 6px 24px; background: #3b5998; color: #fff; border: none;
  cursor: pointer; font-size: 14px; letter-spacing: 4px; transition: background 0.2s;
}
.date-search-btn:hover { background: #2d4a86; }

/* 类型Tab栏 */
.search-body { max-width: 1200px; margin: 0 auto; padding: 0 40px; }
.type-tabs-wrap {
  display: flex; align-items: center; justify-content: space-between;
  border-bottom: 2px solid #e8e0d4; padding: 24px 0 0;
}
.type-tabs { display: flex; gap: 0; }
.type-tab {
  padding: 12px 20px; border: none; background: transparent;
  font-size: 14px; color: #666; cursor: pointer;
  transition: color 0.2s; white-space: nowrap; border-radius: 20px 20px 0 0;
}
.type-tab:hover { color: #333; }
.type-tab.active { color: #fff; background: #3b5998; }
.tab-count { font-size: 12px; margin-left: 2px; }
.sort-options { display: flex; align-items: center; gap: 16px; font-size: 13px; color: #999; flex-shrink: 0; }
.sort-label { cursor: pointer; transition: color 0.2s; }
.sort-label.active { color: #D4282D; }

/* 结果列表 */
.results-wrap { padding: 20px 0 60px; }
.result-list { display: flex; flex-direction: column; }
.result-item {
  padding: 20px 24px; border-bottom: 1px solid #f0ebe4;
  cursor: pointer; transition: background 0.2s;
}
.result-item:hover { background: #faf6f3; }
.result-main { display: flex; flex-direction: column; gap: 6px; }
.result-title-row {
  display: flex; align-items: baseline; justify-content: space-between; gap: 16px;
}
.result-title {
  font-size: 16px; color: #333; line-height: 1.6; cursor: pointer; text-decoration: none;
  flex: 1; min-width: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.result-title:hover { color: #8B1A1A; }
.result-title :deep(.hl) { color: #D4282D; font-style: normal; font-weight: 600; }
.result-date { font-size: 13px; color: #999; flex-shrink: 0; white-space: nowrap; }
.result-tag-row { display: flex; gap: 6px; }
.result-summary {
  font-size: 14px; color: #666; line-height: 1.8; margin: 0;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}
.result-summary :deep(.hl) { color: #D4282D; font-style: normal; font-weight: 600; }

/* 分页 & 空状态 */
.page-pagination { display: flex; justify-content: center; padding: 40px 0 20px; }
.page-pagination :deep(.ant-pagination-item-active) { border-color: #D4282D; background: #D4282D; }
.page-pagination :deep(.ant-pagination-item-active a) { color: #fff; }
.page-pagination :deep(.ant-pagination-item:hover) { border-color: #D4282D; }
.page-pagination :deep(.ant-pagination-item:hover a) { color: #D4282D; }
.page-empty { text-align: center; padding: 80px 20px; color: #999; font-size: 16px; }

/* 响应式 */
@media (max-width: 768px) {
  .search-hero { min-height: 260px; }
  .hero-content { padding: 30px 16px; }
  .hero-search-box { max-width: 100%; }
  .hero-date-filter { flex-wrap: wrap; justify-content: center; }
  .search-body { padding: 0 16px; }
  .type-tabs-wrap { flex-direction: column; align-items: flex-start; gap: 8px; }
  .type-tabs { flex-wrap: wrap; }
  .type-tab { padding: 8px 14px; font-size: 13px; }
  .result-title-row { flex-direction: column; gap: 4px; }
}
</style>
