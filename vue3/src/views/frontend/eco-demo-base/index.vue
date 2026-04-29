<template>
  <div class="demo-base-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <span class="current">保护示范基地</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">保护示范基地</span>
            <span class="deco deco-right"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
          </h1>
          <div class="title-divider">
            <img src="@/assets/icons/line-left.svg" class="divider-ornament" alt="" />
            <span class="divider-line"></span>
            <img src="@/assets/icons/line-right.svg" class="divider-ornament" alt="" />
          </div>
          <div class="page-intro">
            <p>生产性保护是非物质文化遗产保护的重要方式，是指在具有生产性质的实践过程中，以保持非物质文化遗产的真实性、整体性和传承性为核心，以有效传承非物质文化遗产技艺为前提，借助生产、流通、销售等手段，将非物质文化遗产及其资源转化为文化产品的保护方式。目前，主要应用于传统美术和传统技艺类非物质文化遗产保护领域，有利于增加项目实践频次、壮大传承队伍、激发创新创造活力；有利于促进传统工艺和现代技术有机结合，增强企业核心竞争力；有利于推动创造性转化、创新性发展，实现高质量传承发展。</p>
            <p>文化和旅游部先后于2011年10月和2014年5月公布了两批国家级非物质文化遗产生产性保护示范基地（以下简称"基地"），第一批基地涉及41个企业或单位，第二批基地涉及59个企业或单位，两批基地合计100个。2024年，文化和旅游部发布文件认定99家企业和单位为"2023—2025年国家级非物质文化遗产生产性保护示范基地"。</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 内容区 -->
    <div class="demo-base-content">
      <a-spin :spinning="loading">
        <div v-if="dataList.length > 0" class="table-wrapper">
          <table class="demo-table">
            <thead>
              <tr>
                <th style="width: 60px">序号</th>
                <th style="width: 160px">省（自治区、直辖市）</th>
                <th>基地名称</th>
                <th style="width: 180px">项目类别</th>
                <th style="width: 240px">国家级名录项目名称</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(item, index) in dataList" :key="item.id" class="demo-row">
                <td class="center">{{ index + 1 }}</td>
                <td class="center">{{ item.province || '-' }}</td>
                <td>{{ item.baseName }}</td>
                <td class="center">{{ item.projectCategory || '-' }}</td>
                <td class="center">
                  <router-link
                    v-if="item.heritageItemId"
                    :to="`/heritage/${item.heritageItemId}`"
                    class="heritage-link"
                  >{{ item.heritageItemName || '-' }}</router-link>
                  <span v-else>-</span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <div v-if="!loading && dataList.length === 0" class="page-empty">
          <i class="fas fa-shield-alt" style="font-size:48px;color:#ddd"></i>
          <p>暂无数据</p>
        </div>
      </a-spin>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getEnabledEcoDemoBases } from '@/api/EcoDemoBaseApi'
import '@/styles/scroll-header.css'

const loading = ref(false)
const dataList = ref([])

const fetchData = () => {
  loading.value = true
  getEnabledEcoDemoBases({
    onSuccess: (data) => { dataList.value = data || []; loading.value = false },
    onError: () => { loading.value = false }
  })
}

onMounted(() => { fetchData() })
</script>

<style scoped>
.demo-base-page {
  min-height: 100vh;
}

.demo-base-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 40px 60px;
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

.table-wrapper {
  background: #fff;
  border: 1px solid #e8e0d4;
  overflow-x: auto;
}

.demo-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}

.demo-table thead {
  background: url('@/assets/table-head-green.png') center / cover no-repeat;
}

.demo-table th {
  padding: 18px 12px;
  text-align: center;
  font-size: 14px;
  color: #fff;
  letter-spacing: 1px;
  border-bottom: 2px solid #a8c8a0;
  white-space: nowrap;
}

.demo-table td {
  padding: 18px 12px;
  border-bottom: 1px solid #e8e0d4;
  color: #333;
}

.demo-row {
  transition: all 0.25s ease;
}

.demo-row:hover {
  background: rgba(76, 175, 80, 0.04);
}

.center {
  text-align: center;
}

.heritage-link {
  color: #8B1A1A;
  text-decoration: none;
  border-bottom: 1px solid transparent;
  transition: all 0.25s;
}

.heritage-link:hover {
  color: #D4282D;
  border-bottom-color: #D4282D;
}

.page-empty {
  text-align: center;
  padding: 80px 0;
}

.page-empty p {
  margin-top: 16px;
  color: #999;
}

@media (max-width: 768px) {
  .demo-base-content { padding: 0 16px 40px; }
  .demo-table { font-size: 12px; }
  .demo-table th, .demo-table td { padding: 10px 6px; }
}
</style>
