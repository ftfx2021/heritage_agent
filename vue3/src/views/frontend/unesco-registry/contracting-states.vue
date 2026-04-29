<template>
  <div class="cs-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <router-link to="/unesco-registry">非遗名录（名册）</router-link>
          <span class="separator">&gt;</span>
          <span class="current">缔约国名单</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">缔约国名单</span>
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
    <div class="cs-content">
      <a-spin :spinning="loading">
        <div v-if="dataList.length > 0" class="table-wrapper">
          <table class="cs-table">
            <thead>
              <tr>
                <th style="width: 80px">序号</th>
                <th>国家或地区</th>
                <th style="width: 160px">交存日期</th>
                <th style="width: 120px">文书类型</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(item, index) in dataList" :key="item.id" class="cs-row">
                <td class="center">{{ index + 1 }}</td>
                <td>{{ item.name }}</td>
                <td class="center">{{ item.depositDate || '-' }}</td>
                <td class="center">{{ item.documentType || '-' }}</td>
              </tr>
            </tbody>
          </table>
        </div>
        <div v-if="!loading && dataList.length === 0" class="page-empty">
          <i class="fas fa-flag" style="font-size:48px;color:#ddd"></i>
          <p>暂无数据</p>
        </div>
      </a-spin>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getEnabledContractingStates } from '@/api/ContractingStateApi'
import '@/styles/scroll-header.css'

const loading = ref(false)
const dataList = ref([])

const fetchData = () => {
  loading.value = true
  getEnabledContractingStates({
    onSuccess: (data) => { dataList.value = data || []; loading.value = false },
    onError: () => { loading.value = false }
  })
}

onMounted(() => { fetchData() })
</script>

<style scoped>
.cs-page { min-height: 100vh; }
.cs-content { max-width: 1200px; margin: 0 auto; padding: 0 40px 60px; }

.table-wrapper { background: #fff; border: 1px solid #e8e0d4; overflow-x: auto; }
.cs-table { width: 100%; border-collapse: collapse; font-size: 14px; }
.cs-table thead { background: url('@/assets/table-head-blue.png') center / cover no-repeat; }
.cs-table th {
  padding: 18px 12px; text-align: center; font-size: 14px; color: #fff;
  letter-spacing: 1px; border-bottom: 2px solid #7a9ec0; white-space: nowrap;
}
.cs-table td { padding: 18px 12px; border-bottom: 1px solid #e8e0d4; color: #333; }
.cs-row { transition: all 0.25s ease; }
.cs-row:hover { background: rgba(58,90,124,0.04); }
.center { text-align: center; }

.page-empty { text-align: center; padding: 80px 0; }
.page-empty p { margin-top: 16px; color: #999; }

@media (max-width: 768px) {
  .cs-content { padding: 0 16px 40px; }
  .cs-table { font-size: 12px; }
  .cs-table th, .cs-table td { padding: 10px 6px; }
}
</style>
