<template>
  <div class="interview-list">
    <a-spin :spinning="loading">
      <div class="interview-grid">
        <div v-for="item in dataList" :key="item.id" class="interview-card" @click="goDetail(item.id)">
          <div class="interview-card-inner">
            <div class="interview-cover">
              <img v-if="item.coverUrl" :src="item.coverUrl" :alt="item.title" />
              <div v-else class="no-cover-placeholder"><i class="fas fa-user"></i></div>
            </div>
            <div class="interview-info">
              <h3 class="interview-title">{{ item.title }}</h3>
              <p class="interview-summary">{{ item.summary }}</p>
              <div class="interview-time">{{ formatDate(item.createTime) }}</div>
            </div>
          </div>
        </div>
      </div>

      <div v-if="!loading && dataList.length === 0" class="page-empty">
        <i class="fas fa-microphone" style="font-size:48px;color:#ddd"></i>
        <p>暂无访谈数据</p>
      </div>

      <div v-if="total > pageSize" class="page-pagination">
        <a-pagination v-model:current="currentPage" :total="total" :page-size="pageSize" @change="fetchList" />
      </div>
    </a-spin>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getAcademicByCategoryPage } from '@/api/AcademicApi'

const router = useRouter()
const loading = ref(false)
const dataList = ref([])
const currentPage = ref(1)
const pageSize = 9
const total = ref(0)

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  try { const d = new Date(dateStr); return `${d.getFullYear()}.${String(d.getMonth()+1).padStart(2,'0')}.${String(d.getDate()).padStart(2,'0')}` } catch { return '' }
}

const fetchList = async () => {
  loading.value = true
  try {
    const data = await getAcademicByCategoryPage({
      current: currentPage.value, size: pageSize, category: 3
    }, { showDefaultMsg: false })
    dataList.value = data?.records || []
    total.value = Number(data?.total) || 0
  } finally { loading.value = false }
}

const goDetail = (id) => router.push(`/academic/detail/${id}`)

onMounted(fetchList)
</script>

<style scoped>
.interview-list { padding: 20px 0; }

.interview-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.interview-card {
  cursor: pointer;
  background: #fff;
  border: 1px solid #e8e0d4;
  overflow: hidden;
}

.interview-card:hover .interview-title {
  color: #D4282D;
}

.interview-card:hover .interview-time {
  color: #D4282D;
}

.interview-card-inner {
  display: flex;
  gap: 0;
}

.interview-cover {
  flex-shrink: 0;
  width: 180px;
  height: 240px;
  overflow: hidden;
  background: #f5f0eb;
}

.interview-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.no-cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #ccc;
  font-size: 36px;
  background: #f5f0eb;
}

.interview-info {
  flex: 1;
  padding: 16px;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.interview-title {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 15px;
  color: #2C2C2C;
  margin: 0 0 8px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.interview-summary {
  font-size: 13px;
  color: #666;
  line-height: 1.6;
  margin: 0 0 auto;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.interview-time {
  font-size: 12px;
  color: #999;
  margin-top: 10px;
}

@media (max-width: 1024px) {
  .interview-grid { grid-template-columns: repeat(2, 1fr); }
}

@media (max-width: 640px) {
  .interview-grid { grid-template-columns: 1fr; }
}
</style>
