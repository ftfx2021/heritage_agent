<template>
  <div class="course-page">
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <span class="current">在线课程</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">在线课程</span>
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
    <div class="page-filter-bar">
      <div class="filter-row">
        <a-input v-model:value="searchForm.title" placeholder="搜索课程标题" allow-clear style="width:240px" @press-enter="handleSearch">
          <template #prefix><i class="fas fa-search" style="color:#ccc"></i></template>
        </a-input>
        <a-select v-model:value="searchForm.level" placeholder="难度等级" allow-clear style="width:140px">
          <a-select-option v-for="opt in COURSE_LEVEL_OPTIONS" :key="opt.value" :value="opt.value">{{ opt.label }}</a-select-option>
        </a-select>
        <button class="filter-tag active" @click="handleSearch">搜索</button>
      </div>
    </div>
    <div class="page-body">
      <a-spin :spinning="loading">
        <div v-if="courseList.length > 0" class="course-grid">
          <div v-for="course in courseList" :key="course.id" class="course-card" @click="goToDetail(course.id)">
            <div class="card-top">
              <h3 class="course-title">{{ course.title }}</h3>
              <a-tag :color="getCourseLevelColor(course.level)">{{ getCourseLevelName(course.level) }}</a-tag>
            </div>
            <div class="card-meta">
              <span><i class="fas fa-book"></i> {{ course.chapterCount || 0 }} 章节</span>
              <span><i class="fas fa-signal"></i> {{ getCourseLevelName(course.level) }}</span>
            </div>
            <div class="card-action"><button class="btn-learn">开始学习</button></div>
          </div>
        </div>
        <div v-else-if="!loading" class="page-empty"><p>暂无课程</p></div>
      </a-spin>
      <div v-if="pagination.total > 0" class="page-pagination">
        <a-pagination v-model:current="pagination.current" v-model:page-size="pagination.pageSize" :total="pagination.total" :show-size-changer="true" :show-total="t => `共 ${t} 条`" @change="handlePageChange" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCoursePage } from '@/api/CourseApi'
import { COURSE_LEVEL_OPTIONS, getCourseLevelName, getCourseLevelColor } from '@/config/courseLevel'
import '@/styles/scroll-header.css'

const router = useRouter()
const searchForm = reactive({ title: '', level: undefined, status: 1 })
const courseList = ref([])
const loading = ref(false)
const pagination = reactive({ current: 1, pageSize: 12, total: 0 })

const loadData = () => {
  loading.value = true
  getCoursePage({ current: pagination.current, size: pagination.pageSize, ...searchForm }, {
    onSuccess: (data) => { courseList.value = data.records || []; pagination.total = data.total || 0; loading.value = false },
    onError: () => { loading.value = false }
  })
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handlePageChange = () => { loadData(); window.scrollTo({ top: 0, behavior: 'smooth' }) }
const goToDetail = (id) => router.push(`/course/${id}`)

onMounted(() => loadData())
</script>

<style scoped>
.course-page { min-height: 100vh; }

.course-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.course-card {
  background: #fff;
  border: 1px solid #e8e0d4;
  padding: 24px;
  cursor: pointer;
  display: flex;
  flex-direction: column;
}

.course-card:hover {
  border-color: #D4282D;
}

.card-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0ebe3;
}

.course-title {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 16px;
  color: #2C2C2C;
  flex: 1;
  line-height: 1.5;
  letter-spacing: 1px;
  margin: 0;
}

.card-meta { flex: 1; margin-bottom: 16px; }
.card-meta span { display: inline-flex; align-items: center; font-size: 13px; color: #999; margin-right: 16px; }
.card-meta i { margin-right: 6px; color: #D4282D; }

.card-action { margin-top: auto; }

.btn-learn {
  width: 100%;
  padding: 10px 0;
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 14px;
  letter-spacing: 3px;
  background: #8B1A1A;
  color: #fff;
  border: 1px solid #8B1A1A;
  cursor: pointer;
  position: relative;
  transition: background 0.2s;
}

.btn-learn::before,
.btn-learn::after {
  content: '';
  position: absolute;
  width: calc(100% - 16px);
  height: calc(100% - 16px);
  pointer-events: none;
}

.btn-learn::before {
  top: 4px;
  left: 4px;
  border-top: 1px solid rgba(255, 255, 255, 0.4);
  border-left: 1px solid rgba(255, 255, 255, 0.4);
}

.btn-learn::after {
  bottom: 4px;
  right: 4px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.4);
  border-right: 1px solid rgba(255, 255, 255, 0.4);
}

.btn-learn:hover {
  background: #6e1515;
}

@media (max-width: 1024px) { .course-grid { grid-template-columns: repeat(3, 1fr); } }
@media (max-width: 768px) { .course-grid { grid-template-columns: repeat(2, 1fr); gap: 16px; } }
@media (max-width: 480px) { .course-grid { grid-template-columns: 1fr; } }
</style>
