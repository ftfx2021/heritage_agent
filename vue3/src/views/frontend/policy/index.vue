<template>
  <div class="policy-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <span class="current">政策法规</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">政策法规</span>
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

    <!-- 大类筛选标签 -->
    <div class="page-filter-bar">
      <div class="filter-row major-row">
        <button
          class="filter-tag"
          :class="{ active: selectedMajor === null }"
          @click="selectMajor(null)"
        >全部</button>
        <button
          v-for="item in majorCategoryOptions"
          :key="item.value"
          class="filter-tag"
          :class="{ active: selectedMajor === item.value }"
          @click="selectMajor(item.value)"
        >{{ item.label }}</button>
      </div>

      <!-- 级别 + 年份 + 小类 + 关键词 + 搜索 -->
      <div class="filter-row detail-row">
        <div class="level-filters">
          <button
            class="filter-tag level-tag"
            :class="{ active: selectedLevel === null }"
            @click="selectLevel(null)"
          >全部</button>
          <button
            v-for="item in levelOptions"
            :key="item.value"
            class="filter-tag level-tag"
            :class="{ active: selectedLevel === item.value }"
            @click="selectLevel(item.value)"
          >{{ item.label }}</button>
        </div>
        <div class="right-filters">
          <a-select
            v-model:value="selectedYear"
            placeholder="年份"
            allow-clear
            style="width: 110px"
            @change="handleSearch"
          >
            <a-select-option v-for="y in yearOptions" :key="y" :value="y">{{ y }}</a-select-option>
          </a-select>
          <a-select
            v-model:value="selectedSubCategory"
            placeholder="类型"
            allow-clear
            style="width: 110px"
            @change="handleSearch"
          >
            <a-select-option v-for="item in subCategoryOptions" :key="item.value" :value="item.value">{{ item.label }}</a-select-option>
          </a-select>
          <a-input
            v-model:value="keyword"
            placeholder="关键词搜索"
            allow-clear
            style="width: 180px"
            @pressEnter="handleSearch"
          />
          <button class="filter-tag search-btn" @click="handleSearch">
            <i class="fas fa-search"></i> 搜索
          </button>
        </div>
      </div>
    </div>

    <!-- 政策列表 -->
    <div class="page-body">
      <a-spin :spinning="loading">
        <div v-if="policyList.length > 0" class="policy-list">
          <div
            v-for="item in policyList"
            :key="item.id"
            class="policy-item"
            @click="goDetail(item.id)"
          >
            <div class="policy-item-left">
              <span class="policy-dot"></span>
              <span class="policy-name">{{ item.title }}</span>
            </div>
            <span class="policy-year">{{ item.publishYear }}</span>
          </div>
        </div>
        <div v-else-if="!loading" class="page-empty">
          <i class="fas fa-file-alt" style="font-size:48px;color:#ddd"></i>
          <p>暂无政策数据</p>
        </div>
      </a-spin>

      <!-- 分页 -->
      <div v-if="total > 0" class="page-pagination">
        <a-pagination
          v-model:current="currentPage"
          :total="total"
          :page-size="pageSize"
          show-quick-jumper
          @change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getEnabledPolicyPage, getPolicyYears } from '@/api/PolicyApi'
import '@/styles/scroll-header.css'

const router = useRouter()
const loading = ref(false)
const policyList = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = 15

// 筛选状态
const selectedMajor = ref(null)
const selectedLevel = ref(null)
const selectedYear = ref(null)
const selectedSubCategory = ref(null)
const keyword = ref('')
const yearOptions = ref([])

const majorCategoryOptions = [
  { value: 1, label: '国内法规文件' },
  { value: 2, label: '联合国教科文组织文件' },
  { value: 3, label: '重要论述' }
]
const levelOptions = [
  { value: 1, label: '国级' },
  { value: 2, label: '部级' },
  { value: 3, label: '地方' },
  { value: 4, label: '其他' }
]
const subCategoryOptions = [
  { value: 1, label: '法律' },
  { value: 2, label: '法规' },
  { value: 3, label: '规章' },
  { value: 4, label: '文件' },
  { value: 5, label: '讲话' }
]

const selectMajor = (val) => {
  selectedMajor.value = val
  currentPage.value = 1
  fetchList()
}

const selectLevel = (val) => {
  selectedLevel.value = val
  currentPage.value = 1
  fetchList()
}

const handleSearch = () => {
  currentPage.value = 1
  fetchList()
}

const handlePageChange = (page) => {
  currentPage.value = page
  fetchList()
}

const fetchList = () => {
  loading.value = true
  getEnabledPolicyPage({
    current: currentPage.value,
    size: pageSize,
    majorCategory: selectedMajor.value,
    level: selectedLevel.value,
    subCategory: selectedSubCategory.value,
    publishYear: selectedYear.value,
    keyword: keyword.value || null
  }, {
    onSuccess: (data) => {
      policyList.value = data.records || []
      total.value = data.total || 0
      loading.value = false
    },
    onError: () => { loading.value = false }
  })
}

const fetchYears = () => {
  getPolicyYears({
    onSuccess: (data) => { yearOptions.value = data || [] }
  })
}

const goDetail = (id) => { router.push(`/policy/${id}`) }

onMounted(() => {
  fetchYears()
  fetchList()
})
</script>

<style scoped>
.policy-page {
  min-height: 100vh;
}

/* 大类筛选行居中 */
.major-row {
  justify-content: center;
}

/* 详细筛选行 */
.detail-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.level-filters {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

.level-tag {
  padding: 8px 20px;
  font-size: 12px;
}

.right-filters {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.search-btn {
  padding: 8px 24px;
  background: #8B1A1A;
  border-color: #8B1A1A;
  color: #fff;
}

.search-btn::before,
.search-btn::after {
  border-color: rgba(255, 255, 255, 0.4);
}

.search-btn:hover {
  background: #a52020;
  border-color: #a52020;
}

/* 政策列表 */
.policy-list {
  display: flex;
  flex-direction: column;
}

.policy-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid #f0ebe4;
  cursor: pointer;
  transition: all 0.2s ease;
}

.policy-item:hover {
  background: #faf6f3;
}

.policy-item:hover .policy-name {
  color: #8B1A1A;
}

.policy-item-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.policy-dot {
  width: 6px;
  height: 6px;
  background: #D4282D;
  border-radius: 50%;
  flex-shrink: 0;
}

.policy-name {
  font-size: 14px;
  color: #333;
  line-height: 1.6;
  transition: color 0.2s;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.policy-year {
  font-size: 13px;
  color: #999;
  flex-shrink: 0;
  margin-left: 20px;
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  letter-spacing: 1px;
}

@media (max-width: 768px) {
  .detail-row {
    flex-direction: column;
    align-items: flex-start;
  }
  .right-filters {
    width: 100%;
  }
  .level-filters {
    flex-wrap: wrap;
  }
}
</style>
