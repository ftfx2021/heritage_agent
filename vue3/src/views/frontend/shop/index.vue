<template>
  <div class="shop-page">
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <span class="current">文创商城</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">文创商城</span>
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

    <!-- 左右布局：分类侧栏 + 内容区 -->
    <div class="shop-layout">
      <!-- 左侧分类栏 -->
      <aside class="category-sidebar">
        <button
          class="filter-tag category-btn"
          :class="{ active: selectedCategoryId === null }"
          @click="handleCategoryFilter(null)"
        >全部商品</button>
        <button
          v-for="cat in categoryList"
          :key="cat.id"
          class="filter-tag category-btn"
          :class="{ active: selectedCategoryId === cat.id }"
          @click="handleCategoryFilter(cat.id)"
        >{{ cat.name }}</button>
      </aside>

      <!-- 右侧内容区 -->
      <div class="shop-main">
        <!-- 搜索筛选行 -->
        <div class="page-filter-bar shop-filter-bar">
          <div class="filter-row">
            <a-input v-model:value="searchKeyword" placeholder="搜索商品名称..." allow-clear style="width:240px" @pressEnter="handleSearch">
              <template #prefix><i class="fas fa-search" style="color:#ccc"></i></template>
            </a-input>
            <a-select v-model:value="priceRange" placeholder="价格范围" allow-clear style="width:150px" @change="handleFilter">
              <a-select-option value="">全部价格</a-select-option>
              <a-select-option value="0-50">¥0 - ¥50</a-select-option>
              <a-select-option value="50-100">¥50 - ¥100</a-select-option>
              <a-select-option value="100-200">¥100 - ¥200</a-select-option>
              <a-select-option value="200-500">¥200 - ¥500</a-select-option>
              <a-select-option value="500+">¥500+</a-select-option>
            </a-select>
            <a-select v-model:value="sortBy" style="width:140px" @change="handleFilter">
              <a-select-option value="create_time">最新上架</a-select-option>
              <a-select-option value="price_asc">价格从低到高</a-select-option>
              <a-select-option value="price_desc">价格从高到低</a-select-option>
            </a-select>
            <a-checkbox v-model:checked="onlyInStock" @change="handleFilter">仅显示有货</a-checkbox>
          </div>
        </div>

        <!-- 商品列表 -->
        <div class="page-body shop-body">
          <div v-if="loading" class="product-grid">
            <a-skeleton v-for="n in 6" :key="n" active :paragraph="{ rows: 3 }" />
          </div>
          <div v-else-if="productList.length > 0" class="product-grid">
            <div v-for="p in productList" :key="p.id" class="product-card" @click="handleProductClick(p.id)">
              <div class="product-cover">
                <img v-if="p.coverFilePath" :src="p.coverFilePath" :alt="p.title" />
                <div v-else class="no-img"><i class="fas fa-image"></i></div>
                <span v-if="p.stock <= 0" class="stock-tag sold-out">已售罄</span>
                <span v-else-if="p.stock < 10" class="stock-tag low">仅剩{{ p.stock }}件</span>
              </div>
              <div class="product-info">
                <h3>{{ p.title }}</h3>
                <p v-if="p.subtitle" class="subtitle">{{ p.subtitle }}</p>
                <div class="product-bottom">
                  <div class="price"><span class="sym">¥</span><span class="val">{{ p.price }}</span></div>
                  <button class="btn-buy" :disabled="p.stock <= 0" @click.stop="handleBuyNow(p)">
                    {{ p.stock > 0 ? '立即购买' : '已售罄' }}
                  </button>
                </div>
              </div>
            </div>
          </div>
          <div v-else class="page-empty">
            <i class="fas fa-shopping-bag" style="font-size:48px;color:#ddd"></i>
            <p>暂无相关商品</p>
            <a-button @click="handleReset">重置筛选</a-button>
          </div>

          <div v-if="total > 0" class="page-pagination">
            <a-pagination v-model:current="currentPage" v-model:pageSize="pageSize" :total="total" :page-size-options="['12','24','48']" show-size-changer show-total @change="handlePageChange" @showSizeChange="handleSizeChange">
              <template #buildOptionText="props"><span>{{ props.value }} 条/页</span></template>
            </a-pagination>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { getProductPage } from '@/api/ShopProductApi'
import { getEnabledCategories } from '@/api/ShopCategoryApi'
import { useUserStore } from '@/store/user'
import '@/styles/scroll-header.css'

const router = useRouter()
const loading = ref(false)
const productList = ref([])
const categoryList = ref([])
const searchKeyword = ref('')
const selectedCategoryId = ref(null)
const priceRange = ref('')
const sortBy = ref('create_time')
const onlyInStock = ref(false)
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

onMounted(() => { fetchCategories(); fetchProducts() })

const fetchCategories = () => {
  getEnabledCategories({
    onSuccess: (res) => { categoryList.value = res || [] },
    onError: (e) => { message.error('获取分类失败：' + e.message) }
  })
}

const fetchProducts = () => {
  loading.value = true
  const params = {
    page: currentPage.value, pageSize: pageSize.value,
    title: searchKeyword.value || null, categoryId: selectedCategoryId.value,
    status: 1, hasStock: onlyInStock.value ? true : null
  }
  if (priceRange.value) {
    if (priceRange.value === '500+') { params.minPrice = 500 }
    else { const [min, max] = priceRange.value.split('-'); params.minPrice = parseFloat(min); params.maxPrice = parseFloat(max) }
  }
  if (sortBy.value === 'price_asc') { params.sortField = 'price'; params.sortOrder = 'asc' }
  else if (sortBy.value === 'price_desc') { params.sortField = 'price'; params.sortOrder = 'desc' }
  else { params.sortField = 'create_time'; params.sortOrder = 'desc' }

  getProductPage(params, {
    onSuccess: (res) => { productList.value = res.records || []; total.value = res.total || 0; loading.value = false },
    onError: (e) => { message.error('获取商品失败：' + e.message); loading.value = false }
  })
}

const handleSearch = () => { currentPage.value = 1; fetchProducts() }
const handleCategoryFilter = (id) => { selectedCategoryId.value = id; currentPage.value = 1; fetchProducts() }
const handleFilter = () => { currentPage.value = 1; fetchProducts() }
const handleReset = () => { searchKeyword.value = ''; selectedCategoryId.value = null; priceRange.value = ''; sortBy.value = 'create_time'; onlyInStock.value = false; currentPage.value = 1; fetchProducts() }
const handlePageChange = (page) => { currentPage.value = page; fetchProducts(); window.scrollTo({ top: 0, behavior: 'smooth' }) }
const handleSizeChange = (_, size) => { currentPage.value = 1; pageSize.value = size; fetchProducts() }
const handleProductClick = (id) => router.push(`/shop/${id}`)

const handleBuyNow = (product) => {
  const userStore = useUserStore()
  if (!userStore.isLoggedIn) { message.warning('请先登录'); router.push('/auth/login'); return }
  if (product.stock <= 0) { message.warning('该商品已售罄'); return }
  router.push({ name: 'OrderConfirm', query: { productId: product.id, quantity: 1 } })
}
</script>

<style scoped>
.shop-page { min-height: 100vh; }

/* 左右布局 */
.shop-layout {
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
.shop-main { flex: 1; min-width: 0; }
.shop-filter-bar { padding-left: 0; padding-right: 0; }
.shop-body { padding-left: 0; padding-right: 0; }

/* 商品网格 - 右侧3列 */
.product-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.product-card {
  background: #fff;
  border: 1px solid #e8e0d4;
  overflow: hidden;
  cursor: pointer;
}
.product-card:hover { border-color: #D4282D; }

.product-cover {
  position: relative;
  height: 220px;
  overflow: hidden;
  background: #f5f5f5;
}
.product-cover img { width: 100%; height: 100%; object-fit: cover; }
.no-img { width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; color: #ddd; font-size: 48px; }

.stock-tag { position: absolute; top: 10px; right: 10px; padding: 2px 10px; font-size: 11px; color: #fff; }
.stock-tag.sold-out { background: rgba(0,0,0,0.6); }
.stock-tag.low { background: rgba(212,40,45,0.9); }

.product-info { padding: 16px; }
.product-info h3 {
  font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif;
  font-size: 15px; color: #2C2C2C; margin: 0 0 6px;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap; letter-spacing: 1px;
}
.subtitle { font-size: 12px; color: #999; margin: 0 0 12px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

.product-bottom { display: flex; align-items: center; justify-content: space-between; padding-top: 12px; border-top: 1px solid #f0ebe3; }
.price { color: #D4282D; font-weight: 600; }
.price .sym { font-size: 13px; }
.price .val { font-size: 22px; }

.btn-buy {
  padding: 8px 20px; font-size: 12px;
  font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif;
  background: #8B1A1A; color: #fff; border: 1px solid #8B1A1A;
  cursor: pointer; letter-spacing: 2px; position: relative; transition: background 0.2s;
}
.btn-buy::before, .btn-buy::after {
  content: ''; position: absolute;
  width: calc(100% - 12px); height: calc(100% - 12px); pointer-events: none;
}
.btn-buy::before { top: 3px; left: 3px; border-top: 1px solid rgba(255,255,255,0.4); border-left: 1px solid rgba(255,255,255,0.4); }
.btn-buy::after { bottom: 3px; right: 3px; border-bottom: 1px solid rgba(255,255,255,0.4); border-right: 1px solid rgba(255,255,255,0.4); }
.btn-buy:hover { background: #6e1515; }
.btn-buy:disabled { background: #ccc; border-color: #ccc; cursor: not-allowed; }
.btn-buy:disabled::before, .btn-buy:disabled::after { border-color: rgba(255,255,255,0.3); }

/* 响应式 */
@media (max-width: 1024px) {
  .shop-layout { flex-direction: column; padding: 0 20px; }
  .category-sidebar { width: 100%; flex-direction: row; flex-wrap: wrap; gap: 8px; padding-top: 0; }
  .category-btn { width: auto; height: 36px; padding: 0 20px; }
  .product-grid { grid-template-columns: repeat(3, 1fr); }
}
@media (max-width: 768px) { .product-grid { grid-template-columns: repeat(2, 1fr); gap: 16px; } }
@media (max-width: 480px) { .product-grid { grid-template-columns: 1fr; } }
</style>
