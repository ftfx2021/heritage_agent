<template>
  <div class="academic-list">
    <a-spin :spinning="loading">
      <div class="card-list">
        <div v-for="item in dataList" :key="item.id" class="academic-card" @click="goDetail(item.id)">
          <div class="card-bg">
            <img src="@/assets/academic/card-bg1.png" alt="" />
          </div>
          <!-- 有封面 -->
          <div v-if="item.coverUrl" class="card-inner has-cover">
            <div class="card-cover">
              <img :src="item.coverUrl" :alt="item.title" />
            </div>
            <div class="card-content">
              <h3 class="card-title two-line">{{ item.title }}</h3>
              <div class="card-time">{{ formatDate(item.createTime) }}</div>
              <p class="card-summary three-line">{{ item.summary }}</p>
              <div class="card-more">
                <span class="more-btn"><i class="fas fa-bookmark"></i> 查看更多 <i class="fas fa-fire"></i></span>
              </div>
            </div>
          </div>
          <!-- 无封面 -->
          <div v-else class="card-inner no-cover">
            <div class="card-content">
              <h3 class="card-title one-line">{{ item.title }}</h3>
              <div class="card-time">{{ formatDate(item.createTime) }}</div>
              <p class="card-summary two-line">{{ item.summary }}</p>
              <div class="card-more">
                <span class="more-btn"><i class="fas fa-bookmark"></i> 查看更多 <i class="fas fa-fire"></i></span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-if="!loading && dataList.length === 0" class="page-empty">
        <i class="fas fa-book-open" style="font-size:48px;color:#ddd"></i>
        <p>暂无数据</p>
      </div>

      <div v-if="total > pageSize" class="page-pagination">
        <a-pagination v-model:current="currentPage" :total="total" :page-size="pageSize" @change="fetchList" />
      </div>
    </a-spin>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getAcademicByCategoryPage } from '@/api/AcademicApi'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const dataList = ref([])
const currentPage = ref(1)
const pageSize = 10
const total = ref(0)

const categoryMap = { forum: 1, research: 2, interview: 3, discipline: 4 }
const categoryCode = computed(() => {
  const path = route.path
  if (path.includes('/forum')) return 1
  if (path.includes('/research')) return 2
  if (path.includes('/interview')) return 3
  if (path.includes('/discipline')) return 4
  return 1
})

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  try { const d = new Date(dateStr); return `${d.getFullYear()}.${String(d.getMonth()+1).padStart(2,'0')}.${String(d.getDate()).padStart(2,'0')}` } catch { return '' }
}

const fetchList = async () => {
  loading.value = true
  try {
    const data = await getAcademicByCategoryPage({
      current: currentPage.value, size: pageSize, category: categoryCode.value
    }, { showDefaultMsg: false })
    dataList.value = data?.records || []
    total.value = Number(data?.total) || 0
  } finally { loading.value = false }
}

const goDetail = (id) => router.push(`/academic/detail/${id}`)

watch(() => route.path, () => { currentPage.value = 1; fetchList() })
onMounted(fetchList)
</script>

<style scoped>
.academic-list { padding: 20px 0; }

.card-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.academic-card {
  position: relative;
  cursor: pointer;
  overflow: hidden;
  border-radius: 0;
}

.academic-card:hover .card-title {
  color: #D4282D;
}

.academic-card:hover .card-time {
  color: #D4282D;
}

.card-bg {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  z-index: 0;
}

.card-bg img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.card-inner {
  position: relative;
  z-index: 1;
  padding: 20px 28px;
  height: 236px;
  overflow: hidden;
}

/* 有封面布局 */
.card-inner.has-cover {
  display: flex;
  gap: 24px;
  align-items: flex-start;
}

.card-cover {
  flex-shrink: 0;
  width: 280px;
  height: 180px;
  overflow: hidden;
}

.card-cover img {
  width: 100%;
  height: 100%;
  object-fit: fill;
}

.card-content {
  flex: 1;
  min-width: 0;
}

.card-title {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 18px;
  color: #2C2C2C;
  margin: 0 0 8px;
  line-height: 1.5;
}

.card-title.one-line {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-title.two-line {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-time {
  font-size: 13px;
  color: #999;
  margin-bottom: 8px;
}

.card-summary {
  font-size: 14px;
  color: #666;
  line-height: 1.7;
  margin: 0 0 12px;
}

.card-summary.two-line {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-summary.three-line {
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-more {
  position: absolute;
  bottom: 20px;
  right: 28px;
  z-index: 2;
}

.more-btn {
  font-size: 13px;
  color: #D4282D;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  transition: color 0.3s;
}

.more-btn:hover {
  color: #8B1A1A;
}

/* 无封面布局 */
.card-inner.no-cover {
  padding: 20px 32px;
}

@media (max-width: 768px) {
  .card-inner { padding: 16px; }
  .card-inner.has-cover { flex-direction: column; }
  .card-cover { width: 100%; height: 160px; }
}
</style>
