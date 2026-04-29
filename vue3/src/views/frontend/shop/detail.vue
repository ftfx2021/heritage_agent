<template>
  <div class="product-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <router-link to="/shop">文创商城</router-link>
          <span class="separator">&gt;</span>
          <span class="current">{{ product?.title || '商品详情' }}</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">{{ product?.title || '商品详情' }}</span>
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

    <!-- 加载 -->
    <div v-if="loading" class="page-body"><a-skeleton :rows="10" active /></div>

    <!-- 主体 -->
    <div v-else-if="product" class="page-body">
      <!-- 元信息条 -->
      <div class="meta-bar">
        <span v-if="product.categoryName" class="meta-tag cat-tag"><i class="fas fa-tag"></i> {{ product.categoryName }}</span>
        <span class="meta-tag"><i class="fas fa-box"></i> 库存 {{ product.stock > 0 ? product.stock + ' 件' : '已售罄' }}</span>
        <span class="meta-tag"><i class="fas fa-calendar-alt"></i> {{ formatDate(product.createTime) }}</span>
      </div>

      <!-- 上部：商品图片(左) + 购买信息(右) -->
      <div class="detail-top">
        <div class="media-col">
          <div class="media-box">
            <template v-if="mainImage">
              <img :src="mainImage.filePath" :alt="product.title" class="main-img" />
            </template>
            <div v-else class="no-media"><i class="fas fa-image"></i><p>暂无图片</p></div>
            <!-- 轮播箭头 -->
            <template v-if="imageList.length > 1">
              <div class="carousel-arrow arrow-left" @click="prevImage"><i class="fas fa-chevron-left"></i></div>
              <div class="carousel-arrow arrow-right" @click="nextImage"><i class="fas fa-chevron-right"></i></div>
              <div class="carousel-dots">
                <span v-for="(_, i) in imageList" :key="i" class="dot" :class="{ active: currentImageIndex === i }" @click="currentImageIndex = i"></span>
              </div>
            </template>
          </div>
        </div>
        <div class="purchase-col">
          <div class="info-card purchase-card">
            <h3 class="card-heading">商品信息</h3>
            <div class="purchase-scroll">
              <!-- 价格 -->
              <div class="price-block">
                <span class="price-symbol">¥</span>
                <span class="price-number">{{ product.price }}</span>
              </div>
              <p v-if="product.subtitle" class="product-subtitle">{{ product.subtitle }}</p>
              <!-- 信息行 -->
              <div class="info-rows">
                <div class="info-row">
                  <span class="info-label">分类</span>
                  <span class="info-value">{{ product.categoryName || '-' }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">库存</span>
                  <span class="info-value" :class="{ 'out-of-stock': product.stock <= 0 }">{{ product.stock > 0 ? product.stock + ' 件' : '已售罄' }}</span>
                </div>
              </div>
              <!-- 数量 + 购买 -->
              <div class="buy-area">
                <div class="qty-row">
                  <span class="info-label">数量</span>
                  <a-input-number v-model:value="quantity" :min="1" :max="product.stock" :disabled="product.stock <= 0" size="small" />
                </div>
                <button class="filter-tag active buy-btn" :disabled="product.stock <= 0" @click="handleBuyNow">
                  <i class="fas fa-bolt"></i> 立即购买
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 商品详情：全宽 -->
      <div class="desc-full">
        <h3 class="card-heading">商品详情</h3>
        <div v-if="product.detail" class="desc-body detail-html rich-content" v-html="product.detail"></div>
        <p v-else class="empty-hint">暂无详细描述</p>
      </div>

      <!-- 推荐商品 -->
      <div v-if="recommendProducts.length > 0" class="section-wrap">
        <h2 class="section-heading">相关推荐</h2>
        <div class="recommend-grid">
          <div v-for="item in recommendProducts" :key="item.id" class="recommend-card" @click="handleProductClick(item.id)">
            <div class="recommend-cover">
              <img v-if="item.coverFilePath" :src="item.coverFilePath" :alt="item.title" />
              <div v-else class="no-media"><i class="fas fa-image"></i></div>
            </div>
            <div class="recommend-body">
              <h4 class="recommend-title">{{ item.title }}</h4>
              <div class="recommend-price"><span class="price-sym">¥</span>{{ item.price }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 返回 -->
      <div class="back-row">
        <button class="filter-tag" @click="$router.push('/shop')"><i class="fas fa-arrow-left"></i> 返回商城</button>
      </div>
    </div>

    <!-- 未找到 -->
    <div v-else class="page-body not-found-body">
      <i class="fas fa-exclamation-triangle not-found-icon"></i>
      <p>商品不存在或已下架</p>
      <button class="filter-tag" @click="$router.push('/shop')">返回商城</button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { getProductById, getProductRecommendations } from '@/api/ShopProductApi'
import { useUserStore } from '@/store/user'
import '@/styles/scroll-header.css'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const product = ref(null)
const quantity = ref(1)
const recommendProducts = ref([])
const imageList = ref([])
const currentImageIndex = ref(0)

const mainImage = computed(() => {
  if (imageList.value.length > 0) return imageList.value[currentImageIndex.value]
  if (product.value?.coverFilePath) return { id: product.value.coverFileId, filePath: product.value.coverFilePath, type: 'IMG' }
  return null
})

function formatDate(dateStr) {
  if (!dateStr) return ''
  try { const d = new Date(dateStr); return `${d.getFullYear()}年${d.getMonth()+1}月${d.getDate()}日` } catch { return '' }
}
function prevImage() { currentImageIndex.value = (currentImageIndex.value - 1 + imageList.value.length) % imageList.value.length }
function nextImage() { currentImageIndex.value = (currentImageIndex.value + 1) % imageList.value.length }

function fetchProductDetail() {
  loading.value = true
  getProductById(route.params.id, {
    onSuccess: (res) => {
      product.value = res; loading.value = false
      imageList.value = res.imageList?.length > 0 ? res.imageList : []; currentImageIndex.value = 0
    },
    onError: () => { message.error('获取商品详情失败'); loading.value = false }
  })
}
function fetchRecommendProducts() {
  getProductRecommendations(route.params.id, 4, {
    onSuccess: (res) => { recommendProducts.value = res || [] },
    onError: () => { recommendProducts.value = [] }
  })
}
function handleBuyNow() {
  const userStore = useUserStore()
  if (!userStore.isLoggedIn) { message.warning('请先登录'); router.push('/auth/login'); return }
  router.push({ name: 'OrderConfirm', query: { productId: product.value.id, quantity: quantity.value } })
}
function handleProductClick(id) {
  router.push(`/shop/${id}`); fetchProductDetail(); fetchRecommendProducts(); window.scrollTo({ top: 0, behavior: 'smooth' })
}
onMounted(() => { fetchProductDetail(); fetchRecommendProducts() })
</script>

<style scoped>
.product-detail-page { min-height: 100vh; }

/* 元信息条 */
.meta-bar { display: flex; align-items: center; justify-content: center; gap: 20px; flex-wrap: wrap; margin-bottom: 32px; }
.meta-tag { display: inline-flex; align-items: center; gap: 6px; font-size: 13px; color: #999; }
.meta-tag i { color: #D4282D; font-size: 12px; }
.meta-tag.cat-tag { background: #8B1A1A; color: #fff; padding: 3px 14px; font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; letter-spacing: 1px; }
.meta-tag.cat-tag i { color: rgba(255,255,255,0.7); }

/* 主体布局 */
.detail-top { display: flex; gap: 0; margin-bottom: 24px; height: 420px; }
.media-col { flex: 1; min-width: 0; height: 420px; }
.purchase-col { flex: 1; min-width: 0; height: 420px; display: flex; flex-direction: column; }

/* 媒体区 */
.media-box { border: 1px solid #e8e0d4; background: #faf8f3; overflow: hidden; position: relative; height: 100%; }
.main-img { width: 100%; display: block; height: 100%; object-fit: cover; }
.no-media { text-align: center; color: #ccc; background: #faf8f3; height: 100%; display: flex; flex-direction: column; align-items: center; justify-content: center; }
.no-media i { font-size: 48px; display: block; margin-bottom: 12px; }
.no-media p { font-size: 14px; letter-spacing: 2px; color: #ccc; }

/* 轮播箭头 */
.carousel-arrow { position: absolute; top: 50%; transform: translateY(-50%); width: 32px; height: 32px; display: flex; align-items: center; justify-content: center; background: rgba(0,0,0,0.35); color: #fff; cursor: pointer; font-size: 14px; transition: background 0.2s; z-index: 2; }
.carousel-arrow:hover { background: rgba(0,0,0,0.6); }
.arrow-left { left: 0; }
.arrow-right { right: 0; }
.carousel-dots { position: absolute; bottom: 10px; left: 50%; transform: translateX(-50%); display: flex; gap: 6px; z-index: 2; }
.dot { width: 8px; height: 8px; background: rgba(255,255,255,0.4); cursor: pointer; transition: background 0.2s; }
.dot.active { background: #D4282D; }

/* 购买信息卡片 */
.info-card { border: 1px solid #e8e0d4; background: #fff; padding: 24px; position: relative; }
.purchase-card { flex: 1; display: flex; flex-direction: column; overflow: hidden; height: 420px; box-sizing: border-box; background: url('@/assets/abstract.jpg') center/cover no-repeat; border-color: #3a2a1a; }
.purchase-card .card-heading { color: rgba(255,255,255,0.9); border-bottom-color: rgba(255,255,255,0.15); font-size: 18px; letter-spacing: 4px; }
.purchase-card .card-heading::after { background: #c5a572; }
.purchase-scroll { flex: 1; overflow-y: auto; min-height: 0; margin-right: -24px; padding-right: 24px; }
.purchase-scroll::-webkit-scrollbar { width: 0; display: none; }
.purchase-scroll { scrollbar-width: none; }

/* 价格 */
.price-block { margin-bottom: 12px; }
.price-symbol { font-size: 18px; color: #c5a572; font-weight: 700; }
.price-number { font-size: 36px; color: #c5a572; font-weight: 700; font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; }
.product-subtitle { font-size: 13px; color: rgba(255,255,255,0.6); margin: 0 0 16px; line-height: 1.6; }

/* 信息行 */
.info-rows { margin-bottom: 16px; }
.info-row { display: flex; align-items: baseline; padding: 8px 0; border-bottom: 1px solid rgba(255,255,255,0.08); }
.info-row:last-child { border-bottom: none; }
.info-label { flex-shrink: 0; width: 50px; font-size: 13px; color: rgba(255,255,255,0.5); letter-spacing: 2px; }
.info-value { flex: 1; font-size: 15px; color: rgba(255,255,255,0.9); }
.info-value.out-of-stock { color: #ff6b6b; }

/* 购买区 */
.buy-area { margin-bottom: 16px; }
.qty-row { display: flex; align-items: center; gap: 12px; margin-bottom: 12px; }
.qty-row .info-label { width: auto; }
.buy-btn { width: 100%; text-align: center; letter-spacing: 3px; font-size: 15px; padding: 10px 0; }
.buy-btn i { margin-right: 6px; }
.buy-btn[disabled] { opacity: 0.5; cursor: not-allowed; }

/* 卡片标题 */
.card-heading { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; font-size: 16px; color: #2C2C2C; margin: 0 0 16px 0; padding-bottom: 12px; border-bottom: 1px solid #f0ebe3; letter-spacing: 3px; position: relative; }
.card-heading::after { content: ''; position: absolute; bottom: -1px; left: 0; width: 40px; height: 2px; background: #D4282D; }

/* 详细介绍全宽 */
.desc-full { border: 1px solid #e8e0d4; background: #fff; padding: 24px; margin-bottom: 48px; }
.desc-body { font-size: 14px; line-height: 2; color: #555; text-align: justify; }
.empty-hint { color: #ccc; text-align: center; padding: 20px 0; font-size: 14px; }

/* HTML内容 */
.detail-html :deep(img) { max-width: 100%; height: auto; margin: 12px 0; display: block; }
.detail-html :deep(h3) { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; color: #2C2C2C; margin: 20px 0 12px; letter-spacing: 2px; }
.detail-html :deep(p) { margin-bottom: 12px; text-align: justify; }
.detail-html :deep(table) { width: 100%; border-collapse: collapse; margin: 12px 0; }
.detail-html :deep(table th), .detail-html :deep(table td) { border: 1px solid #e8e0d4; padding: 10px; text-align: left; }
.detail-html :deep(table th) { background: #faf8f3; font-weight: 600; }

/* 区块标题 */
.section-wrap { margin-bottom: 48px; }
.section-heading { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; font-size: 20px; color: #2C2C2C; text-align: center; letter-spacing: 6px; margin: 0 0 28px 0; padding-bottom: 16px; position: relative; }
.section-heading::after { content: ''; position: absolute; bottom: 0; left: 50%; transform: translateX(-50%); width: 60px; height: 2px; background: #D4282D; }

/* 推荐商品 */
.recommend-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 24px; }
.recommend-card { border: 1px solid #e8e0d4; background: #fff; overflow: hidden; cursor: pointer; }
.recommend-card:hover { border-color: #D4282D; }
.recommend-cover { aspect-ratio: 1; overflow: hidden; background: #faf8f3; }
.recommend-cover img { width: 100%; height: 100%; object-fit: cover; }
.recommend-body { padding: 14px; }
.recommend-title { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; font-size: 14px; color: #2C2C2C; margin: 0 0 8px; letter-spacing: 1px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.recommend-price { font-size: 18px; font-weight: 700; color: #D4282D; font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; }
.price-sym { font-size: 13px; }

/* 返回 */
.back-row { text-align: center; padding-top: 16px; }
.back-row .filter-tag i { margin-right: 6px; }

/* 未找到 */
.not-found-body { text-align: center; padding-top: 100px; padding-bottom: 100px; }
.not-found-icon { font-size: 64px; color: #d4d4d4; display: block; margin-bottom: 16px; }
.not-found-body p { font-size: 16px; color: #999; margin-bottom: 24px; letter-spacing: 2px; }

/* 响应式 */
@media (max-width: 1024px) {
  .detail-top { flex-direction: column; height: auto; }
  .media-col { height: 300px; }
  .purchase-col { height: auto; }
  .purchase-card { height: auto; }
  .recommend-grid { grid-template-columns: repeat(2, 1fr); }
}
@media (max-width: 768px) {
  .recommend-grid { grid-template-columns: repeat(2, 1fr); gap: 12px; }
  .meta-bar { gap: 12px; }
}
</style>
