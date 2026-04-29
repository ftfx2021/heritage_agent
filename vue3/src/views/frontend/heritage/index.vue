<template>
  <div class="heritage-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <span class="current">非遗作品</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">国家级非物质文化遗产代表性项目名录</span>
            <span class="deco deco-right"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
          </h1>
          <div class="title-divider">
            <img src="@/assets/icons/line-left.svg" class="divider-ornament" alt="" />
            <span class="divider-line"></span>
            <img src="@/assets/icons/line-right.svg" class="divider-ornament" alt="" />
          </div>
          <div class="page-intro">
            <p>建立非物质文化遗产代表性项目名录，对保护对象予以确认，以便集中有限资源，对体现中华民族优秀传统文化，具有历史、文学、艺术、科学价值的非物质文化遗产项目进行重点保护，是非物质文化遗产保护的重要基础性工作之一。
           联合国教科文组织《保护非物质文化遗产公约》（以下简称《公约》）要求"各缔约国应根据自己的国情"拟订非物质文化遗产清单。建立国家级非物质文化遗产名录，是我国履行《公约》缔约国义务的必要举措。
          《中华人民共和国非物质文化遗产法》明确规定："国家对非物质文化遗产采取认定、记录、建档等措施予以保存，对体现中华民族优秀传统文化，具有历史、文学、艺术、科学价值的非物质文化遗产采取传承、传播等措施予以保护。" </p>
           <p>国务院建立国家级非物质文化遗产代表性项目名录，将体现中华民族优秀传统文化，具有重大历史、文学、艺术、科学价值的非物质文化遗产项目列入名录予以保护。"
           国务院先后于2006年、2008年、2011年、2014年和2021公布了五批国家级项目名录（前三批名录名称为"国家级非物质文化遗产名录"，《中华人民共和国非物质文化遗产法》实施后，第四批名录名称改为"国家级非物质文化遗产代表性项目名录"），共计1557个国家级非物质文化遗产代表性项目（以下简称"国家级项目"），按照申报地区或单位进行逐一统计，共计3610个子项。
           为了对传承于不同区域或不同社区、群体持有的同一项非物质文化遗产项目进行确认和保护，从第二批国家级项目名录开始，设立了扩展项目名录。扩展项目与此前已列入国家级非物质文化遗产名录的同名项目共用一个项目编号，但项目特征、传承状况存在差异，保护单位也不同。</p>
            <p>国家级名录将非物质文化遗产分为十大门类，其中五个门类的名称在2008年有所调整，并沿用至今。十大门类分别为：民间文学，传统音乐，传统舞蹈，传统戏剧，曲艺，传统体育、游艺与杂技，传统美术，传统技艺，传统医药，民俗。每个代表性项目都有一个专属的项目编号。编号中的罗马数字代表所属门类，如传统音乐类国家级项目"侗族大歌"的项目编号为"Ⅱ-28"。</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 筛选栏 + 内容区（左右布局） -->
    <div class="heritage-layout">
      <!-- 左侧分类栏 -->
      <aside class="category-sidebar">
        <button
          v-for="cat in ['全部', ...HERITAGE_CATEGORIES]"
          :key="cat"
          class="filter-tag category-btn"
          :class="{ active: selectedCategory === cat }"
          @click="handleCategoryFilter(cat)"
        >{{ cat }}</button>
      </aside>

      <!-- 右侧内容区 -->
      <div class="heritage-main">
        <!-- 搜索筛选行 -->
        <div class="page-filter-bar heritage-filter-bar">
          <div class="filter-row">
            <a-input
              v-model:value="searchKeyword"
              placeholder="搜索作品名称..."
              allow-clear
              style="width: 240px"
              @pressEnter="handleSearch"
            >
              <template #prefix><i class="fas fa-search" style="color:#ccc"></i></template>
            </a-input>
            <a-select
              v-model:value="selectedRegion"
              placeholder="选择地区"
              allow-clear
              style="width: 140px"
              @change="handleFilter"
            >
              <a-select-option value="">全部地区</a-select-option>
              <a-select-option v-for="r in regionList" :key="r" :value="r">{{ r }}</a-select-option>
            </a-select>
            <a-select v-model:value="sortBy" style="width: 130px" @change="handleFilter">
              <a-select-option value="publish_time">最新发布</a-select-option>
              <a-select-option value="create_time">最新创建</a-select-option>
              <a-select-option value="title">标题排序</a-select-option>
            </a-select>
          </div>
        </div>

        <!-- 内容区 -->
        <div class="page-body heritage-body">
          <div v-if="loading" class="grid-container">
            <a-skeleton v-for="n in 8" :key="n" active :paragraph="{ rows: 3 }" />
          </div>
          <div v-else-if="heritageList.length > 0" class="grid-container">
            <HeritageItemCard
              v-for="item in heritageList"
              :key="item.id"
              :item="item"
              @click="handleItemClick"
            />
          </div>
          <div v-else class="page-empty">
            <i class="fas fa-search" style="font-size:48px;color:#ddd"></i>
            <p>暂无相关作品</p>
            <a-button @click="handleReset">重置筛选</a-button>
          </div>

          <div v-if="total > 0" class="page-pagination">
            <a-pagination
              v-model:current="currentPage"
              v-model:pageSize="pageSize"
              :total="total"
              :page-size-options="['12', '24', '48']"
              show-size-changer
              show-total
              @change="handleCurrentChange"
              @showSizeChange="handleSizeChange"
            >
              <template #buildOptionText="props">
                <span>{{ props.value }} 条/页</span>
              </template>
            </a-pagination>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import { getHeritageItemPage, searchHeritageItems, HERITAGE_CATEGORIES } from '@/api/HeritageApi'
import HeritageItemCard from '@/components/common/HeritageItemCard.vue'
import '@/styles/scroll-header.css'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const searchKeyword = ref('')
const selectedCategory = ref('全部')
const selectedRegion = ref('')
const sortBy = ref('publish_time')
const currentPage = ref(1)
const pageSize = ref(12)
const heritageList = ref([])
const total = ref(0)

const regionList = ref([
  '北京','上海','广东','江苏','浙江','山东','河南','湖北','湖南','四川',
  '陕西','山西','河北','辽宁','吉林','黑龙江','安徽','江西','福建','广西',
  '海南','重庆','贵州','云南','西藏','甘肃','青海','宁夏','新疆','内蒙古'
])

const searchParams = computed(() => ({
  currentPage: currentPage.value,
  size: pageSize.value,
  title: searchKeyword.value,
  category: selectedCategory.value === '全部' ? '' : selectedCategory.value,
  region: selectedRegion.value,
  status: 2,
  orderBy: sortBy.value,
  orderDirection: 'desc'
}))

function fetchHeritageList() {
  loading.value = true
  getHeritageItemPage(searchParams.value, {
    onSuccess: (res) => {
      heritageList.value = res.records || []
      total.value = res.total || 0
      loading.value = false
    },
    onError: () => {
      message.error('获取作品列表失败')
      loading.value = false
    }
  })
}

function handleSearch() {
  if (searchKeyword.value.trim()) {
    loading.value = true
    searchHeritageItems({ keyword: searchKeyword.value.trim(), limit: pageSize.value * currentPage.value }, {
      onSuccess: (res) => {
        heritageList.value = res || []
        total.value = res.length || 0
        loading.value = false
      },
      onError: () => { message.error('搜索失败'); loading.value = false }
    })
  } else {
    currentPage.value = 1
    fetchHeritageList()
  }
}

function handleCategoryFilter(cat) { selectedCategory.value = cat; currentPage.value = 1; fetchHeritageList() }
function handleFilter() { currentPage.value = 1; fetchHeritageList() }
function handleReset() { searchKeyword.value = ''; selectedCategory.value = '全部'; selectedRegion.value = ''; sortBy.value = 'publish_time'; currentPage.value = 1; fetchHeritageList() }
function handleSizeChange() { currentPage.value = 1; fetchHeritageList() }
function handleCurrentChange() { fetchHeritageList() }
function handleItemClick(item) { router.push(`/heritage/${item.id}`) }

onMounted(() => {
  // 从URL query参数读取分类（首页点击分类卡片跳转过来）
  const queryCat = route.query.category
  if (queryCat && HERITAGE_CATEGORIES.includes(queryCat)) {
    selectedCategory.value = queryCat
  }
  fetchHeritageList()
})
</script>

<style scoped>
.heritage-page {
  min-height: 100vh;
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

/* 左右布局 */.heritage-layout {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 40px;
  display: flex;
  gap: 32px;
}

/* 左侧分类栏 */
.category-sidebar {
  width: 200px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding-top: 20px;
}

.category-btn {
  width: 200px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  box-sizing: border-box;
}

/* 右侧内容区 */
.heritage-main {
  flex: 1;
  min-width: 0;
}

.heritage-filter-bar {
  padding-left: 0;
  padding-right: 0;
}

.heritage-body {
  padding-left: 0;
  padding-right: 0;
}

.grid-container {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

@media (max-width: 1024px) {
  .heritage-layout {
    flex-direction: column;
    padding: 0 20px;
  }
  .category-sidebar {
    width: 100%;
    flex-direction: row;
    flex-wrap: wrap;
    gap: 8px;
    padding-top: 0;
  }
  .category-btn {
    width: auto;
    height: 36px;
    padding: 0 20px;
  }
  .grid-container { grid-template-columns: repeat(3, 1fr); }
}
@media (max-width: 768px) {
  .grid-container { grid-template-columns: repeat(2, 1fr); gap: 16px; }
}
@media (max-width: 480px) {
  .grid-container { grid-template-columns: 1fr; }
}
</style>
