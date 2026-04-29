<template>
  <div class="dashboard">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <div class="welcome-left">
        <a-avatar :size="56" :src="avatarUrl" class="welcome-avatar">
          {{ userInfo?.name?.charAt(0) }}
        </a-avatar>
        <div class="welcome-info">
          <h2 class="welcome-title">欢迎回来，{{ userInfo?.name || userInfo?.username }}</h2>
          <p class="welcome-time">{{ currentTime }}</p>
        </div>
      </div>
      <span class="welcome-role">{{ roleLabel }}</span>
    </div>

    <!-- 数据统计 -->
    <div class="stats-grid">
      <div class="stat-card" v-for="stat in statCards" :key="stat.label">
        <div class="stat-icon-wrap" :style="{ background: stat.bg }">
          <i :class="stat.icon" :style="{ color: stat.color }"></i>
        </div>
        <div class="stat-body">
          <span class="stat-value" :style="{ color: stat.color }">{{ stat.value }}</span>
          <span class="stat-label">{{ stat.label }}</span>
          <span class="stat-sub">{{ stat.sub }}</span>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="charts-grid">
      <div class="chart-card">
        <div class="chart-title">近7天订单趋势</div>
        <div ref="orderChartRef" style="width: 100%; height: 280px;"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">近7天销售趋势</div>
        <div ref="salesChartRef" style="width: 100%; height: 280px;"></div>
      </div>
    </div>

    <div class="charts-grid">
      <div class="chart-card">
        <div class="chart-title">订单状态分布</div>
        <div ref="orderStatusChartRef" style="width: 100%; height: 280px;"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">非遗项目类别分布</div>
        <div ref="heritageCategoryChartRef" style="width: 100%; height: 280px;"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { message } from 'ant-design-vue'
import * as echarts from 'echarts'
import { getDashboardStatistics } from '@/api/dashboard'

const router = useRouter()
const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)

// 角色标签
const roleLabel = computed(() => {
  const roleMap = {
    'ADMIN': '系统管理员',
    'USER': '普通用户'
  }
  return roleMap[userInfo.value?.userType] || '未知角色'
})

const avatarUrl = computed(() => {
  return userInfo.value?.avatar;
})

// 统计卡片数据
const statCards = computed(() => [
  {
    label: '总用户数', value: statistics.value.totalUsers,
    sub: `今日新增: ${statistics.value.todayNewUsers}`,
    icon: 'fas fa-users', color: '#2b4a3a', bg: 'rgba(43,74,58,0.08)'
  },
  {
    label: '总订单数', value: statistics.value.totalOrders,
    sub: `今日订单: ${statistics.value.todayOrders}`,
    icon: 'fas fa-shopping-cart', color: '#1a6fb5', bg: 'rgba(26,111,181,0.08)'
  },
  {
    label: '总销售额', value: `¥${formatMoney(statistics.value.totalSales)}`,
    sub: `今日销售: ¥${formatMoney(statistics.value.todaySales)}`,
    icon: 'fas fa-yen-sign', color: '#D4282D', bg: 'rgba(212,40,45,0.06)'
  },
  {
    label: '非遗项目', value: statistics.value.totalHeritageItems,
    sub: `课程: ${statistics.value.totalCourses} | 活动: ${statistics.value.totalActivities}`,
    icon: 'fas fa-landmark', color: '#8B1A1A', bg: 'rgba(139,26,26,0.06)'
  },
])

// 当前时间
const currentTime = ref('')
let timeInterval = null // 保存定时器引用

const updateTime = () => {
  const now = new Date()
  const options = { 
    year: 'numeric', 
    month: 'long', 
    day: 'numeric', 
    weekday: 'long',
    hour: '2-digit',
    minute: '2-digit'
  }
  currentTime.value = now.toLocaleDateString('zh-CN', options)
}

// 统计数据
const loading = ref(false)
const statistics = ref({
  totalUsers: 0,
  todayNewUsers: 0,
  totalOrders: 0,
  todayOrders: 0,
  totalSales: 0,
  todaySales: 0,
  totalHeritageItems: 0,
  totalCourses: 0,
  totalActivities: 0,
  totalProducts: 0,
  totalInheritors: 0,
  orderStatusDistribution: {},
  heritageCategoryDistribution: {},
  last7DaysOrders: [],
  last7DaysSales: []
})

// 图表引用
const orderChartRef = ref(null)
const salesChartRef = ref(null)
const orderStatusChartRef = ref(null)
const heritageCategoryChartRef = ref(null)

// ECharts实例
let orderChart = null
let salesChart = null
let orderStatusChart = null
let heritageCategoryChart = null

// 格式化金额
const formatMoney = (value) => {
  if (!value && value !== 0) return '0.00'
  return Number(value).toFixed(2)
}

// 获取统计数据
const fetchStatistics = () => {
  loading.value = true
  getDashboardStatistics({
    onSuccess: (data) => {
      statistics.value = data
      loading.value = false
      // 等待DOM更新后初始化图表
      nextTick(() => {
        initCharts()
      })
    },
    onError: (error) => {
      console.error('获取统计数据失败:', error)
      message.error('获取统计数据失败')
      loading.value = false
    }
  })
}

// 初始化所有图表
const initCharts = () => {
  initOrderChart()
  initSalesChart()
  initOrderStatusChart()
  initHeritageCategoryChart()
}

// 初始化订单趋势图
const initOrderChart = () => {
  if (!orderChartRef.value) return
  
  if (orderChart) {
    orderChart.dispose()
  }
  
  orderChart = echarts.init(orderChartRef.value)
  
  const dates = statistics.value.last7DaysOrders.map(item => item.date)
  const counts = statistics.value.last7DaysOrders.map(item => item.count)
  
  const option = {
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 20, bottom: 40 },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: { rotate: 45, color: '#999', fontSize: 11 },
      axisLine: { lineStyle: { color: '#e8e0d4' } }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      splitLine: { lineStyle: { color: '#f0ebe4' } },
      axisLabel: { color: '#999' }
    },
    series: [{
      name: '订单数',
      type: 'line',
      data: counts,
      smooth: true,
      itemStyle: { color: '#8B1A1A' },
      areaStyle: {
        color: {
          type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(139, 26, 26, 0.2)' },
            { offset: 1, color: 'rgba(139, 26, 26, 0.02)' }
          ]
        }
      }
    }]
  }
  
  orderChart.setOption(option)
}

// 初始化销售趋势图
const initSalesChart = () => {
  if (!salesChartRef.value) return
  
  if (salesChart) {
    salesChart.dispose()
  }
  
  salesChart = echarts.init(salesChartRef.value)
  
  const dates = statistics.value.last7DaysSales.map(item => item.date)
  const amounts = statistics.value.last7DaysSales.map(item => Number(item.amount || 0))
  
  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: function(params) {
        return params[0].name + '<br/>' + 
               params[0].marker + '销售额: ¥' + params[0].value.toFixed(2)
      }
    },
    grid: { left: 60, right: 20, top: 20, bottom: 40 },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: { rotate: 45, color: '#999', fontSize: 11 },
      axisLine: { lineStyle: { color: '#e8e0d4' } }
    },
    yAxis: {
      type: 'value',
      axisLabel: { formatter: '¥{value}', color: '#999' },
      axisLine: { show: false },
      splitLine: { lineStyle: { color: '#f0ebe4' } }
    },
    series: [{
      name: '销售额',
      type: 'bar',
      data: amounts,
      itemStyle: {
        color: {
          type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: '#D4282D' },
            { offset: 1, color: '#e8a0a0' }
          ]
        }
      },
      barWidth: '40%'
    }]
  }
  
  salesChart.setOption(option)
}

// 初始化订单状态分布图
const initOrderStatusChart = () => {
  if (!orderStatusChartRef.value) return
  
  if (orderStatusChart) {
    orderStatusChart.dispose()
  }
  
  orderStatusChart = echarts.init(orderStatusChartRef.value)
  
  const data = Object.entries(statistics.value.orderStatusDistribution || {})
    .map(([name, value]) => ({ name, value }))
  
  const option = {
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'vertical', left: 'left', textStyle: { color: '#666' } },
    color: ['#D4282D', '#c5a572', '#2b4a3a', '#8B1A1A', '#7BA4A8', '#a08070'],
    series: [{
      name: '订单状态',
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['60%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: { borderColor: '#fff', borderWidth: 2 },
      label: { show: false, position: 'center' },
      emphasis: { label: { show: true, fontSize: 18, fontWeight: 'bold' } },
      labelLine: { show: false },
      data: data
    }]
  }
  
  orderStatusChart.setOption(option)
}

// 初始化非遗项目类别分布图
const initHeritageCategoryChart = () => {
  if (!heritageCategoryChartRef.value) return
  
  if (heritageCategoryChart) {
    heritageCategoryChart.dispose()
  }
  
  heritageCategoryChart = echarts.init(heritageCategoryChartRef.value)
  
  const data = Object.entries(statistics.value.heritageCategoryDistribution || {})
    .map(([name, value]) => ({ name, value }))
    .sort((a, b) => b.value - a.value)
  
  const option = {
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { type: 'scroll', orient: 'vertical', right: 10, top: 20, bottom: 20, textStyle: { color: '#666' } },
    color: ['#8B1A1A', '#D4282D', '#c5a572', '#2b4a3a', '#7BA4A8', '#a08070', '#5c3d2e', '#4a5a3a', '#6b3a3a', '#3a5a4a'],
    series: [{
      name: '非遗类别',
      type: 'pie',
      radius: '60%',
      center: ['40%', '50%'],
      data: data,
      itemStyle: { borderColor: '#fff', borderWidth: 1 },
      emphasis: {
        itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.3)' }
      }
    }]
  }
  
  heritageCategoryChart.setOption(option)
}

// 窗口大小改变时重新调整图表大小
const handleResize = () => {
  orderChart?.resize()
  salesChart?.resize()
  orderStatusChart?.resize()
  heritageCategoryChart?.resize()
}

onMounted(() => {
  updateTime()
  // 每分钟更新一次时间
  timeInterval = setInterval(updateTime, 60000)
  
  // 获取统计数据
  fetchStatistics()
  
  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  // 清除定时器
  if (timeInterval) {
    clearInterval(timeInterval)
    timeInterval = null
  }
  
  // 销毁图表实例
  orderChart?.dispose()
  salesChart?.dispose()
  orderStatusChart?.dispose()
  heritageCategoryChart?.dispose()
  
  // 移除窗口监听
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.dashboard {
  min-height: 100%;
}

/* 欢迎区域 */
.welcome-section {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border: 1px solid #e8e0d4;
  padding: 20px 24px;
  margin-bottom: 20px;
}

.welcome-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.welcome-avatar {
  border: 2px solid #e8e0d4;
}

.welcome-title {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 20px;
  color: #2C2C2C;
  margin: 0 0 4px;
  letter-spacing: 2px;
}

.welcome-time {
  font-size: 13px;
  color: #999;
  margin: 0;
}

.welcome-role {
  font-size: 12px;
  color: #8B1A1A;
  border: 1px solid rgba(139, 26, 26, 0.3);
  padding: 2px 12px;
  letter-spacing: 2px;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border: 1px solid #e8e0d4;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  transition: border-color 0.25s;
}

.stat-card:hover {
  border-color: #D4282D;
}

.stat-icon-wrap {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  font-size: 20px;
}

.stat-body {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.stat-value {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 24px;
  line-height: 1.2;
  letter-spacing: 1px;
}

.stat-label {
  font-size: 13px;
  color: #666;
  margin-top: 2px;
}

.stat-sub {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

/* 图表卡片 */
.charts-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.chart-card {
  background: #fff;
  border: 1px solid #e8e0d4;
  padding: 20px;
}

.chart-title {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 15px;
  color: #2C2C2C;
  letter-spacing: 2px;
  margin-bottom: 12px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0ebe4;
}

/* 响应式 */
@media (max-width: 1024px) {
  .stats-grid { grid-template-columns: repeat(2, 1fr); }
  .charts-grid { grid-template-columns: 1fr; }
}

@media (max-width: 768px) {
  .stats-grid { grid-template-columns: 1fr; }
  .welcome-section { flex-direction: column; align-items: flex-start; gap: 12px; }
}
</style>
 