<template>
  <div class="home">
    <!-- 搜索与筛选区 -->
    <el-card shadow="never" class="filter-card">
      <!-- 关键词搜索 -->
      <div class="search-row">
        <el-input
          v-model="query.keyword"
          placeholder="搜索商品标题，如 iPad、教材"
          clearable
          style="width: 360px"
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        />
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <!-- 分类筛选 -->
      <div class="filter-row">
        <span class="label">分类：</span>
        <el-radio-group v-model="query.categoryId" @change="handleSearch">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button v-for="c in categories" :key="c.id" :value="c.id">
            {{ c.name }}
          </el-radio-button>
        </el-radio-group>
      </div>

      <!-- 价格区间 + 排序 -->
      <div class="filter-row">
        <span class="label">价格：</span>
        <el-input-number v-model="query.minPrice" :min="0" :controls="false"
                         placeholder="最低价" style="width: 120px" @change="handleSearch" />
        <span class="sep">—</span>
        <el-input-number v-model="query.maxPrice" :min="0" :controls="false"
                         placeholder="最高价" style="width: 120px" @change="handleSearch" />
        <span class="label" style="margin-left: 24px">排序：</span>
        <el-radio-group v-model="query.sort" @change="handleSearch">
          <el-radio-button value="latest">最新发布</el-radio-button>
          <el-radio-button value="priceAsc">价格从低到高</el-radio-button>
          <el-radio-button value="priceDesc">价格从高到低</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 状态筛选：在售中 / 已售出（已售出商品保留详情与评价可查看） -->
      <div class="filter-row">
        <span class="label">状态：</span>
        <el-radio-group v-model="query.status" @change="handleSearch">
          <el-radio-button :value="1">在售中</el-radio-button>
          <el-radio-button :value="2">已售出</el-radio-button>
        </el-radio-group>
      </div>
    </el-card>

    <!-- 商品列表 -->
    <div v-loading="loading" class="product-wrap">
      <el-empty v-if="!loading && products.length === 0" description="暂无符合条件的商品" />

      <div v-else class="product-grid">
        <div v-for="(p, index) in products" :key="p.id" class="product-card"
             :style="{ animationDelay: `${(index % 8) * 40}ms` }" @click="goDetail(p.id)">
          <!-- 封面区：悬停时图片轻微放大 + 底部渐变遮罩浮现 -->
          <div class="cover-wrap">
            <el-image :src="p.coverImage" fit="cover" class="cover" lazy>
              <template #error>
                <div class="img-placeholder">暂无图片</div>
              </template>
            </el-image>
            <span v-if="p.status === 2" class="sold-badge">已售出</span>
            <div class="cover-mask">
              <span>查看详情 →</span>
            </div>
          </div>

          <div class="info">
            <div class="title" :title="p.title">
              <span class="field-label">商品名称：</span><span class="title-text">{{ p.title }}</span>
            </div>
            <div class="price-row">
              <span class="field-label">售价：</span>
              <span class="price">¥{{ p.price }}</span>
              <span v-if="p.originalPrice" class="original">原价 ¥{{ p.originalPrice }}</span>
            </div>
            <div class="meta-row">
              <span class="field-label">成色：</span>
              <el-tag size="small" type="info">{{ CONDITION_MAP[p.itemCondition] || '未知成色' }}</el-tag>
            </div>
            <div class="meta-row">
              <span class="field-label">卖家：</span>
              <span class="meta-text user-link" @click.stop="goSeller(p.sellerId)">{{ p.sellerNickname }}</span>
            </div>
            <div class="meta-row">
              <span class="field-label">分类：</span>
              <span class="meta-text">{{ p.categoryName }}</span>
            </div>
            <div class="meta-row">
              <span class="field-label">交易地点：</span>
              <span class="meta-text">{{ p.tradeLocation || '面议' }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination
        background
        layout="total, prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page="pageNum"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

const router = useRouter()

// 成色文案映射（对应后端 product.item_condition）
const CONDITION_MAP = {
  1: '全新',
  2: '几乎全新',
  3: '轻微使用痕迹',
  4: '明显使用痕迹'
}

const query = reactive({
  keyword: '',
  categoryId: '',
  minPrice: null,
  maxPrice: null,
  sort: 'latest',
  // 状态：1-在售中（默认） 2-已售出
  status: 1
})

const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)

const products = ref([])
const categories = ref([])
const loading = ref(false)

const loadProducts = async () => {
  loading.value = true
  try {
    // 只把有值的条件放进参数里
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      sort: query.sort,
      status: query.status
    }
    if (query.keyword.trim()) params.keyword = query.keyword.trim()
    if (query.categoryId) params.categoryId = query.categoryId
    if (query.minPrice != null) params.minPrice = query.minPrice
    if (query.maxPrice != null) params.maxPrice = query.maxPrice

    // 响应拦截器已取出 data：{ total, pageNum, pageSize, records }
    const data = await request.get('/product/list', { params })
    products.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

// 条件变化：回到第 1 页重新查
const handleSearch = () => {
  pageNum.value = 1
  loadProducts()
}

const handleReset = () => {
  query.keyword = ''
  query.categoryId = ''
  query.minPrice = null
  query.maxPrice = null
  query.sort = 'latest'
  query.status = 1
  pageNum.value = 1
  loadProducts()
}

const handlePageChange = page => {
  pageNum.value = page
  loadProducts()
}

const goDetail = id => {
  router.push(`/product/${id}`)
}

// 点击卖家名字跳转卖家主页
const goSeller = id => {
  if (id) router.push(`/seller/${id}`)
}

const loadCategories = async () => {
  categories.value = await request.get('/category/list')
}

onMounted(() => {
  loadCategories()
  loadProducts()
})
</script>

<style scoped>
.home {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 16px 32px;
}
.filter-card {
  margin-bottom: 20px;
}
.search-row {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 16px;
}
.filter-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 12px;
}
.filter-row:last-child {
  margin-bottom: 0;
}
.label {
  color: #606266;
  font-size: 14px;
  white-space: nowrap;
}
.sep {
  color: #909399;
}
.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
}
.product-card {
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  border: 1px solid rgba(20, 83, 45, 0.08);
  box-shadow: 0 4px 14px rgba(20, 83, 45, 0.08);
  /* 入场动画：只做淡入上移，结束后不占用 transform，不影响悬浮效果 */
  animation: cardIn 0.45s ease backwards;
}
.product-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 16px 32px rgba(20, 83, 45, 0.18);
}
@keyframes cardIn {
  from {
    opacity: 0;
    transform: translateY(14px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
/* 封面容器：更大尺寸 + 图片放大过渡 */
.cover-wrap {
  position: relative;
  height: 220px;
  overflow: hidden;
  flex-shrink: 0;
}
/* 已售出角标 */
.sold-badge {
  position: absolute;
  top: 10px;
  left: 10px;
  z-index: 2;
  padding: 2px 10px;
  font-size: 12px;
  color: #fff;
  background: rgba(48, 49, 51, 0.78);
  border-radius: 999px;
  pointer-events: none;
}
.cover {
  width: 100%;
  height: 100%;
  display: block;
  transition: transform 0.45s ease;
}
.product-card:hover .cover {
  transform: scale(1.08);
}
/* 悬停遮罩：底部渐变 + "查看详情"文字上浮 */
.cover-mask {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: flex-end;
  justify-content: flex-end;
  padding: 12px 14px;
  background: linear-gradient(to top, rgba(20, 83, 45, 0.6), rgba(20, 83, 45, 0) 55%);
  color: #fff;
  font-size: 13px;
  letter-spacing: 1px;
  opacity: 0;
  transition: opacity 0.3s ease;
  pointer-events: none;
}
.cover-mask span {
  transform: translateY(6px);
  transition: transform 0.3s ease;
}
.product-card:hover .cover-mask {
  opacity: 1;
}
.product-card:hover .cover-mask span {
  transform: translateY(0);
}
.img-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #c0c4cc;
  font-size: 13px;
}
.info {
  flex: 1;
  padding: 14px 16px 16px;
}
.title {
  font-size: 15px;
  color: #303133;
  line-height: 1.5;
  margin-bottom: 8px;
  /* 商品名称最多一行，超出用省略号 */
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
/* 商品名称渐变色（墨绿 → 银杏金） */
.title-text {
  font-weight: 600;
  background: linear-gradient(90deg, #14532D 0%, #B8860B 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  color: #14532D;
}
/* 字段名（商品名称/售价/成色/卖家等）统一浅灰色 */
.field-label {
  color: #909399;
  font-weight: normal;
}
.price-row {
  display: flex;
  align-items: baseline;
  gap: 6px;
  margin-bottom: 8px;
  font-size: 13px;
}
/* 售价渐变色（红 → 橙） */
.price {
  font-size: 22px;
  font-weight: 800;
  background: linear-gradient(90deg, #f5222d 0%, #fa8c16 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  color: #f5222d;
}
.original {
  color: #c0c4cc;
  font-size: 12px;
  text-decoration: line-through;
}
.meta-row {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #606266;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.meta-text {
  color: #606266;
}
/* 可点击的用户名链接 */
.user-link {
  color: #14532D;
  cursor: pointer;
  transition: color 0.2s;
}
.user-link:hover {
  color: #B8860B;
  text-decoration: underline;
}
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
</style>
