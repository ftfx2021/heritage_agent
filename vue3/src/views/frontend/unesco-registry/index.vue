<template>
  <div class="unesco-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <span class="current">联合国教科文组织非物质文化遗产名录（名册）</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">联合国教科文组织非物质文化遗产名录（名册）</span>
            <span class="deco deco-right"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
          </h1>
          <div class="title-divider">
            <img src="@/assets/icons/line-left.svg" class="divider-ornament" alt="" />
            <span class="divider-line"></span>
            <img src="@/assets/icons/line-right.svg" class="divider-ornament" alt="" />
          </div>
          <div class="page-intro">
            <p>2003年10月17日，联合国教科文组织第32届大会通过了《保护非物质文化遗产公约》（以下简称《公约》）。《公约》第四章"在国际一级保护非物质文化遗产"规定由缔约国组成的"政府间保护非物质文化遗产委员会"（以下简称"委员会"）提名、编纂更新人类非物质文化遗产代表作名录、急需保护的非物质文化遗产名录，以及非物质文化遗产保护计划、项目和活动（优秀实践名册）。</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 查看缔约国名单按钮 -->
    <div class="state-link-wrap">
      <router-link to="/unesco-registry/contracting-states" class="filter-tag state-link-btn">
        <i class="fas fa-flag"></i> 查看缔约国名单 <i class="fas fa-external-link-alt"></i>
      </router-link>
    </div>

    <!-- 统计数据 -->
    <div class="stats-row">
      <div class="stat-item">
        <span class="stat-num">{{ statistics.stateCount || 0 }}</span>
        <span class="stat-label">【缔约国】</span>
      </div>
      <div class="stat-item">
        <span class="stat-num">{{ statistics.typeCount || 0 }}</span>
        <span class="stat-label">【名录名册类型】</span>
      </div>
      <div class="stat-item">
        <span class="stat-num">{{ statistics.projectCount || 0 }}</span>
        <span class="stat-label">【项目】</span>
      </div>
    </div>

    <!-- 筛选区域 -->
    <div class="page-filter-bar">
      <div class="filter-row">
        <div class="filter-item">
          <label>申报方式</label>
          <a-select v-model:value="filters.declarationMethod" placeholder="全部" allow-clear style="width: 130px" @change="handleFilter">
            <a-select-option :value="1">联合申报</a-select-option>
            <a-select-option :value="2">单独申报</a-select-option>
          </a-select>
        </div>
        <div class="filter-item">
          <label>列入年份</label>
          <a-select v-model:value="filters.inscriptionYear" placeholder="全部" allow-clear style="width: 120px" @change="handleFilter">
            <a-select-option v-for="y in yearList" :key="y" :value="y">{{ y }}</a-select-option>
          </a-select>
        </div>
        <div class="filter-item">
          <label>申报国家</label>
          <a-select v-model:value="filters.declaringCountryId" placeholder="全部" allow-clear style="width: 150px" show-search option-filter-prop="label" @change="handleFilter">
            <a-select-option v-for="s in stateList" :key="s.id" :value="s.id" :label="s.name">{{ s.name }}</a-select-option>
          </a-select>
        </div>
        <div class="filter-item">
          <label>类型</label>
          <a-select v-model:value="filters.typeId" placeholder="全部" allow-clear style="width: 200px" @change="handleFilter">
            <a-select-option v-for="t in typeList" :key="t.id" :value="t.id">{{ t.name }}</a-select-option>
          </a-select>
        </div>
        <a-input v-model:value="filters.keyword" placeholder="关键词：项目名称" allow-clear style="width: 200px" @pressEnter="handleFilter">
          <template #prefix><i class="fas fa-search" style="color:#ccc"></i></template>
        </a-input>
        <button class="filter-tag active" @click="handleFilter">搜索</button>
        <button class="filter-tag" @click="handleReset">重置</button>
      </div>
    </div>

    <!-- 年份时间轴筛选 -->
    <div class="year-timeline" v-if="yearList.length > 0">
      <button class="timeline-arrow" @click="scrollYears(-1)"><i class="fas fa-chevron-left"></i></button>
      <div class="timeline-track" ref="yearTrackRef">
        <div class="timeline-inner">
          <div v-for="y in yearList" :key="y" class="timeline-item" :class="{ active: filters.inscriptionYear === y }" @click="toggleYear(y)">
            <span class="year-label">{{ y }}</span>
            <sup class="year-count">{{ yearCountMap[y] || '' }}</sup>
          </div>
        </div>
      </div>
      <button class="timeline-arrow" @click="scrollYears(1)"><i class="fas fa-chevron-right"></i></button>
    </div>

    <!-- 名册目录类型筛选 -->
    <div class="type-tabs">
      <span class="type-tab" :class="{ active: filters.typeId === null }" @click="selectType(null)">全部</span>
      <span v-for="t in typeList" :key="t.id" class="type-tab" :class="{ active: filters.typeId === t.id }" @click="selectType(t.id)">{{ t.name }}</span>
    </div>

    <!-- 名册列表 -->
    <div class="registry-content">
      <a-spin :spinning="loading">
        <div v-if="dataList.length > 0" class="card-grid">
          <div v-for="item in dataList" :key="item.id" class="registry-card" @click="goToDetail(item.id)">
            <div class="card-cover">
              <img v-if="item.coverUrl" :src="item.coverUrl" :alt="item.name" />
              <div v-else class="cover-placeholder"><i class="fas fa-image"></i></div>
            </div>
            <div class="card-name">{{ item.name }}</div>
          </div>
        </div>
        <div v-if="!loading && dataList.length === 0" class="page-empty">
          <i class="fas fa-globe" style="font-size:48px;color:#ddd"></i>
          <p>暂无数据</p>
        </div>
      </a-spin>
      <!-- 分页 -->
      <div v-if="total > pageSize" class="pagination-wrap">
        <a-pagination v-model:current="currentPage" :total="total" :page-size="pageSize" @change="handlePageChange" show-quick-jumper />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getUnescoRegistryFrontPage, getUnescoRegistryStatistics, getInscriptionYears } from '@/api/UnescoRegistryApi'
import { getEnabledContractingStates } from '@/api/ContractingStateApi'
import { getEnabledRegistryTypes } from '@/api/RegistryTypeApi'
import '@/styles/scroll-header.css'

const router = useRouter()

const loading = ref(false)
const dataList = ref([])
const statistics = ref({})
const yearList = ref([])
const stateList = ref([])
const typeList = ref([])
const yearCountMap = ref({})
const currentPage = ref(1)
const pageSize = 9
const total = ref(0)
const yearTrackRef = ref(null)

const filters = reactive({
  declarationMethod: null,
  inscriptionYear: null,
  declaringCountryId: null,
  typeId: null,
  keyword: ''
})

onMounted(() => {
  loadStatistics()
  loadYears()
  loadStates()
  loadTypes()
  fetchList()
})

const loadStatistics = () => {
  getUnescoRegistryStatistics({ onSuccess: (data) => { statistics.value = data || {} } })
}
const loadYears = () => {
  getInscriptionYears({ onSuccess: (data) => { yearList.value = data || [] } })
}
const loadStates = () => {
  getEnabledContractingStates({ onSuccess: (data) => { stateList.value = data || [] } })
}
const loadTypes = () => {
  getEnabledRegistryTypes({ onSuccess: (data) => { typeList.value = data || [] } })
}

const fetchList = () => {
  loading.value = true
  getUnescoRegistryFrontPage({
    current: currentPage.value, size: pageSize,
    declarationMethod: filters.declarationMethod,
    inscriptionYear: filters.inscriptionYear,
    declaringCountryId: filters.declaringCountryId,
    typeId: filters.typeId,
    keyword: filters.keyword || null
  }, {
    onSuccess: (res) => { dataList.value = res.records || []; total.value = res.total || 0; loading.value = false },
    onError: () => { loading.value = false }
  })
}

const handleFilter = () => { currentPage.value = 1; fetchList() }
const handleReset = () => {
  Object.assign(filters, { declarationMethod: null, inscriptionYear: null, declaringCountryId: null, typeId: null, keyword: '' })
  currentPage.value = 1
  fetchList()
}
const handlePageChange = (page) => { currentPage.value = page; fetchList() }
const toggleYear = (y) => {
  filters.inscriptionYear = filters.inscriptionYear === y ? null : y
  handleFilter()
}
const selectType = (id) => { filters.typeId = id; handleFilter() }
const scrollYears = (dir) => {
  if (yearTrackRef.value) yearTrackRef.value.scrollBy({ left: dir * 200, behavior: 'smooth' })
}
const goToDetail = (id) => { router.push(`/unesco-registry/${id}`) }
</script>

<style scoped>
.unesco-page { min-height: 100vh; }

.state-link-wrap { text-align: center; margin: 30px 0 20px; }
.state-link-btn {
  display: inline-flex !important; align-items: center; gap: 8px;
  text-decoration: none; font-size: 14px;
}
.state-link-btn:hover {
  background: #3a5a7c !important; border-color: #3a5a7c !important;
  color: #fff !important;
}
.state-link-btn::before { border-color: #3a5a7c !important; }
.state-link-btn::after { border-color: #3a5a7c !important; }
.state-link-btn:hover::before,
.state-link-btn:hover::after { border-color: rgba(255,255,255,0.4) !important; }

.stats-row {
  display: flex; justify-content: center; gap: 80px;
  padding: 30px 0; max-width: 900px; margin: 0 auto;
}
.stat-item { text-align: center; }
.stat-num { display: block; font-size: 48px; font-weight: 700; color: #3a5a7c; letter-spacing: 2px; }
.stat-label { font-size: 14px; color: #666; }

/* 筛选栏标签颜色 - 覆盖为UNESCO蓝 */
.page-filter-bar .filter-item { display: flex; align-items: center; gap: 6px; }
.page-filter-bar .filter-item label { font-size: 13px; color: #666; white-space: nowrap; font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif; letter-spacing: 1px; }
.page-filter-bar :deep(.filter-tag.active) {
  background: #3a5a7c;
  border-color: #3a5a7c;
}
.page-filter-bar :deep(.filter-tag:hover) {
  color: #3a5a7c;
  border-color: #3a5a7c;
}
.page-filter-bar :deep(.ant-input-affix-wrapper:focus),
.page-filter-bar :deep(.ant-input-affix-wrapper-focused) {
  border-color: #3a5a7c !important;
  box-shadow: 0 0 0 2px rgba(58, 90, 124, 0.1) !important;
}
.page-filter-bar :deep(.ant-select-focused .ant-select-selector) {
  border-color: #3a5a7c !important;
  box-shadow: 0 0 0 2px rgba(58, 90, 124, 0.1) !important;
}

.year-timeline {
  display: flex; align-items: center; gap: 8px;
  max-width: 1200px; margin: 24px auto; padding: 0 40px;
}
.timeline-arrow {
  width: 32px; height: 32px; border: 1px solid #d9d9d9; border-radius: 50%;
  background: #fff; cursor: pointer; display: flex; align-items: center; justify-content: center;
  color: #666; flex-shrink: 0; transition: all 0.3s;
}
.timeline-arrow:hover { border-color: #3a5a7c; color: #3a5a7c; }
.timeline-track { flex: 1; overflow-x: auto; scrollbar-width: none; }
.timeline-track::-webkit-scrollbar { display: none; }
.timeline-inner {
  display: flex; align-items: flex-end; gap: 0;
  border-bottom: 2px solid #d9d9d9; padding-bottom: 0; position: relative;
}
.timeline-item {
  padding: 8px 16px; cursor: pointer; white-space: nowrap;
  position: relative; transition: all 0.3s; flex-shrink: 0;
}
.timeline-item::after {
  content: ''; position: absolute; bottom: -2px; left: 50%; transform: translateX(-50%);
  width: 8px; height: 8px; border-radius: 50%; background: #d9d9d9; transition: all 0.3s;
}
.timeline-item.active::after { background: #3a5a7c; width: 10px; height: 10px; }
.timeline-item.active { color: #3a5a7c; }
.year-label { font-size: 14px; font-weight: 500; }
.year-count { font-size: 11px; color: #999; margin-left: 2px; }

.type-tabs {
  display: flex; justify-content: center; gap: 40px; flex-wrap: wrap;
  max-width: 1200px; margin: 24px auto; padding: 0 40px;
}
.type-tab {
  font-size: 14px; color: #666; cursor: pointer; padding: 6px 0;
  border-bottom: 2px solid transparent; transition: all 0.3s;
}
.type-tab:hover { color: #3a5a7c; }
.type-tab.active { color: #D4282D; border-bottom-color: #D4282D; }

.registry-content { max-width: 1200px; margin: 0 auto; padding: 0 40px 60px; }
.card-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 24px; }
.registry-card {
  background: #fff; border: 1px solid #e8e0d4; overflow: hidden;
  cursor: pointer; transition: all 0.3s;
}
.registry-card:hover { box-shadow: 0 4px 16px rgba(0,0,0,0.1); transform: translateY(-2px); }
.card-cover { width: 100%; height: 220px; overflow: hidden; background: #f0ebe3; }
.card-cover img { width: 100%; height: 100%; object-fit: cover; }
.cover-placeholder {
  width: 100%; height: 100%; display: flex; align-items: center; justify-content: center;
  color: #ccc; font-size: 48px;
}
.card-name {
  padding: 14px 16px; font-size: 14px; color: #333; text-align: center;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
  background: rgba(58,90,124,0.85); color: #fff;
}

.pagination-wrap { text-align: center; margin-top: 32px; }

.page-empty { text-align: center; padding: 80px 0; }
.page-empty p { margin-top: 16px; color: #999; }

.page-intro {
  max-width: 1200px; margin: 20px auto 0;
  font-size: 14px; color: #0f0f0f; line-height: 2; text-align: justify;
}
.page-intro p { text-indent: 2em; margin: 0 0 8px; }

@media (max-width: 768px) {
  .stats-row { gap: 30px; flex-wrap: wrap; }
  .stat-num { font-size: 32px; }
  .year-timeline, .type-tabs, .registry-content { padding: 0 16px; }
  .card-grid { grid-template-columns: repeat(2, 1fr); gap: 12px; }
  .card-cover { height: 160px; }
}
</style>
