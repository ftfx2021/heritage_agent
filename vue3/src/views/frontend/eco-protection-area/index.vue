<template>
  <div class="eco-area-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <span class="current">国家级文化生态保护区</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">国家级文化生态保护区</span>
            <span class="deco deco-right"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
          </h1>
          <div class="title-divider">
            <img src="@/assets/icons/line-left.svg" class="divider-ornament" alt="" />
            <span class="divider-line"></span>
            <img src="@/assets/icons/line-right.svg" class="divider-ornament" alt="" />
          </div>
          <div class="page-intro">
            <p>国家级文化生态保护区，是指以保护非物质文化遗产为核心，对历史文化积淀丰厚、存续状态良好，具有重要价值和鲜明特色的文化形态进行整体性保护，并经文化和旅游部同意设立的特定区域。2011年6月1日起实施的《中华人民共和国非物质文化遗产法》规定，"对非物质文化遗产代表性项目集中、特色鲜明、形式和内涵保持完整的特定区域，当地文化主管部门可以制定专项保护规划，报经本级人民政府批准后，实行区域性整体保护"。</p>
            <p>国家级文化生态保护区建设要以习近平新时代中国特色社会主义思想为指导，充分尊重人民群众的主体地位，贯彻新发展理念，弘扬社会主义核心价值观，推动中华优秀传统文化创造性转化、创新性发展。设立国家级文化生态保护区，以非物质文化遗产为核心加强文化生态保护，对于推动非物质文化遗产的整体性保护和传承发展，维护文化生态系统的平衡和完整；对于提高文化自觉，建设中华民族共有精神家园，增进民族团结，增强民族自信心和凝聚力；对于促进经济社会全面协调和可持续发展，具有重要的意义。</p>
            <p>设立国家级文化生态保护区，是我国非物质文化遗产保护进程中保护理念和方式的重要探索与实践，也是中国在非物质文化遗产保护领域的一大创举。国家级文化生态保护区的建设目标是"遗产丰富、氛围浓厚、特色鲜明、民众受益"。按照相关工作程序，国家级文化生态保护区总体规划实施三年后，由省级人民政府文化主管部门向文化和旅游部提出验收申请，文化和旅游部根据申请组织开展国家级文化生态保护实验区建设成果验收。验收合格的，正式公布为国家级文化生态保护区并授牌。</p>
            <p>2007年，文化部（现文化和旅游部）设立了我国首个国家级文化生态保护实验区——闽南文化生态保护实验区。2019年12月，为加强非物质文化遗产区域性整体保护，进一步推进国家级文化生态保护区建设，文化和旅游部将闽南文化生态保护实验区等7个保护实验区正式公布为国家级文化生态保护区。2023年1月，文化和旅游部将通过验收的黔东南民族文化生态保护实验区等5个保护实验区正式公布为国家级文化生态保护区。2023年7月，文化和旅游部将通过验收的客家文化（赣南）生态保护实验区等5个保护实验区正式公布为国家级文化生态保护区。截至2023年8月，我国共设立国家级文化生态保护区16个，国家级文化生态保护实验区7个，涉及省份17个。</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 内容区 -->
    <div class="eco-area-content">
      <a-spin :spinning="loading">
        <div v-if="dataList.length > 0" class="table-wrapper">
          <table class="eco-table">
            <thead>
              <tr>
                <th style="width: 60px">序号</th>
                <th>名称</th>
                <th style="width: 120px">地区</th>
                <th style="width: 140px">实验区批复时间</th>
                <th style="width: 150px">总体规划批复时间</th>
                <th style="width: 140px">保护区批复时间</th>
                <th style="width: 100px">县级单位数</th>
                <th style="width: 110px">国家级项目数</th>
              </tr>
            </thead>
            <tbody>
              <tr
                v-for="(item, index) in dataList"
                :key="item.id"
                class="eco-row"
                @click="goDetail(item.id)"
              >
                <td class="center">{{ index + 1 }}</td>
                <td class="name-cell">{{ item.name }}</td>
                <td class="center">{{ item.region || '-' }}</td>
                <td class="center">{{ item.experimentApprovalTime || '-' }}</td>
                <td class="center">{{ item.planApprovalTime || '-' }}</td>
                <td class="center">{{ item.areaApprovalTime || '-' }}</td>
                <td class="center">{{ item.countyUnitCount ?? '-' }}</td>
                <td class="center">{{ item.nationalProjectCount ?? '-' }}</td>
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
import { useRouter } from 'vue-router'
import { getEnabledEcoProtectionAreas } from '@/api/EcoProtectionAreaApi'
import '@/styles/scroll-header.css'

const router = useRouter()
const loading = ref(false)
const dataList = ref([])

const fetchData = () => {
  loading.value = true
  getEnabledEcoProtectionAreas({
    onSuccess: (data) => { dataList.value = data || []; loading.value = false },
    onError: () => { loading.value = false }
  })
}

const goDetail = (id) => { router.push(`/eco-protection-area/${id}`) }

onMounted(() => { fetchData() })
</script>

<style scoped>
.eco-area-page {
  min-height: 100vh;
}

.eco-area-content {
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

.eco-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}

.eco-table thead {
  background: url('@/assets/table-head.png') center / cover no-repeat;
}

.eco-table th {
  padding: 18px 12px;
  text-align: center;
  font-size: 14px;
  color: #fff;
  letter-spacing: 1px;
  border-bottom: 2px solid #d3c8bc;
  white-space: nowrap;
}

.eco-table td {
  padding: 18px 12px;
  border-bottom: 1px solid #e8e0d4;
  color: #333;
}

.eco-row {
  cursor: pointer;
  transition: all 0.25s ease;
}

.eco-row:hover {
  background: rgba(212, 40, 45, 0.04);
}

.eco-row:hover .name-cell {
  color: #8B1A1A;
}

.center {
  text-align: center;
}

.name-cell {
  font-weight: 500;
  transition: color 0.25s;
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
  .eco-area-content { padding: 0 16px 40px; }
  .eco-table { font-size: 12px; }
  .eco-table th, .eco-table td { padding: 8px 6px; }
}
</style>
