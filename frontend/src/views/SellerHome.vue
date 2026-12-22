<template>
  <div class="seller-page" v-loading="loading">
    <el-button class="back-btn" link @click="router.back()">
      <el-icon><ArrowLeft /></el-icon> 返回
    </el-button>

    <template v-if="profile">
      <!-- 卖家资料卡 -->
      <div class="profile-card">
        <div class="avatar-wrap">
          <el-avatar :size="84" :src="profile.avatar">{{ (profile.nickname || '卖')[0] }}</el-avatar>
        </div>
        <div class="profile-info">
          <div class="profile-name">{{ profile.nickname }}</div>
          <div class="profile-meta">
            <span class="credit-pill">信用分：{{ profile.creditScore }}</span>
            <span>加入时间：{{ formatTime(profile.createTime).slice(0, 10) }}</span>
          </div>
          <div class="profile-stats">
            <div class="stat">
              <span class="stat-num">{{ profile.onSaleCount }}</span>
              <span class="stat-label">在售商品</span>
            </div>
            <div class="stat">
              <span class="stat-num">{{ profile.reviewCount }}</span>
              <span class="stat-label">收到评价</span>
            </div>
            <div class="stat">
              <span class="stat-num">{{ profile.reviewCount > 0 ? profile.avgRating : '暂无' }}</span>
              <span class="stat-label">平均评分</span>
            </div>
            <div class="stat">
              <span class="stat-num">{{ profile.reviewCount > 0 ? profile.goodRate + '%' : '暂无' }}</span>
              <span class="stat-label">好评率</span>
            </div>
          </div>
        </div>
      </div>

      <!-- TA 的在售商品 -->
      <el-card shadow="never" class="section-card">
        <template #header>
          <span class="section-title">TA 的在售商品（{{ profile.onSaleCount }}）</span>
        </template>

        <el-empty v-if="products.length === 0" description="暂时没有在售商品" />

        <div v-else class="product-grid">
          <div v-for="p in products" :key="p.id" class="mini-card" @click="router.push(`/product/${p.id}`)">
            <el-image :src="p.coverImage" fit="cover" class="mini-cover">
              <template #error>
                <div class="img-placeholder">暂无图片</div>
              </template>
            </el-image>
            <div class="mini-info">
              <div class="mini-title" :title="p.title">{{ p.title }}</div>
              <div class="mini-price">¥{{ p.price }}</div>
              <div class="mini-meta">{{ CONDITION_MAP[p.itemCondition] }} · {{ p.tradeLocation || '面议' }}</div>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 收到的评价 -->
      <el-card shadow="never" class="section-card">
        <template #header>
          <span class="section-title">收到的评价（{{ reviewTotal }}）</span>
        </template>

        <el-empty v-if="reviewTotal === 0" description="还没有收到评价" />

        <div v-else>
          <div v-for="r in reviews" :key="r.id" class="review-item">
            <el-avatar :size="36" :src="r.fromAvatar">{{ (r.fromNickname || '用')[0] }}</el-avatar>
            <div class="review-main">
              <div class="review-head">
                <span class="review-user user-link" @click="goUserHome(r.fromUserId)">{{ r.fromNickname }}</span>
                <el-rate :model-value="r.rating" disabled size="small" />
                <span class="review-time">{{ formatTime(r.createTime) }}</span>
              </div>
              <div class="review-content">{{ r.content || '买家没有填写评价内容' }}</div>
            </div>
          </div>

          <div class="pagination-wrap" v-if="reviewTotal > reviewPageSize">
            <el-pagination background layout="prev, pager, next" :total="reviewTotal"
                           :page-size="reviewPageSize" :current-page="reviewPage"
                           @current-change="handleReviewPage" />
          </div>
        </div>
      </el-card>
    </template>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()

const CONDITION_MAP = {
  1: '全新',
  2: '几乎全新',
  3: '轻微使用痕迹',
  4: '明显使用痕迹'
}

const loading = ref(true)
const profile = ref(null)
const products = ref([])

const reviews = ref([])
const reviewTotal = ref(0)
const reviewPage = ref(1)
const reviewPageSize = 5

const formatTime = t => (t ? t.replace('T', ' ').slice(0, 16) : '')

// 加载卖家资料（信用分、在售数、平均分、好评率）
const loadProfile = async () => {
  loading.value = true
  try {
    profile.value = await request.get(`/seller/${route.params.id}`)
  } finally {
    loading.value = false
  }
}

// 加载该卖家的在售商品（status 默认 1 在售）
const loadProducts = async () => {
  const data = await request.get('/product/list', {
    params: { sellerId: route.params.id, pageNum: 1, pageSize: 8 }
  })
  products.value = data.records
}

const loadReviews = async () => {
  const data = await request.get(`/review/user/${route.params.id}`, {
    params: { pageNum: reviewPage.value, pageSize: reviewPageSize }
  })
  reviews.value = data.records
  reviewTotal.value = data.total
}

const handleReviewPage = page => {
  reviewPage.value = page
  loadReviews()
}

// 点击评价人名字跳转其主页
const goUserHome = id => {
  if (id) router.push(`/seller/${id}`)
}

const init = () => {
  reviewPage.value = 1
  loadProfile()
  loadProducts()
  loadReviews()
}

onMounted(init)

// 从一个卖家主页跳到另一个卖家主页时重新加载
watch(() => route.params.id, () => {
  if (route.name === 'SellerHome') init()
})
</script>

<style scoped>
.seller-page {
  max-width: 1100px;
  margin: 0 auto;
  padding: 0 16px 32px;
}
.back-btn {
  margin-bottom: 14px;
  padding: 6px 14px;
  border-radius: 999px;
  background: #fff;
  box-shadow: 0 2px 8px rgba(20, 83, 45, 0.08);
  color: #14532D;
  font-weight: 500;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}
.back-btn:hover {
  transform: translateX(-3px);
  box-shadow: 0 4px 12px rgba(20, 83, 45, 0.14);
}
/* 卖家资料卡 */
.profile-card {
  display: flex;
  gap: 24px;
  align-items: center;
  padding: 26px 28px;
  margin-bottom: 22px;
  background: linear-gradient(135deg, #ffffff 0%, #f3fbf6 55%, #fffbeb 100%);
  border: 1px solid rgba(20, 83, 45, 0.08);
  border-radius: 18px;
  box-shadow: 0 8px 26px rgba(20, 83, 45, 0.09);
  animation: sellerIn 0.45s ease backwards;
}
@keyframes sellerIn {
  from {
    opacity: 0;
    transform: translateY(16px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.avatar-wrap :deep(.el-avatar) {
  border: 3px solid #F5B82E;
  box-shadow: 0 6px 16px rgba(245, 184, 46, 0.35);
  font-size: 30px;
}
.profile-info {
  flex: 1;
  min-width: 0;
}
.profile-name {
  font-size: 26px;
  font-weight: 700;
  background: linear-gradient(90deg, #14532D 0%, #B8860B 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  color: #14532D;
  margin-bottom: 8px;
}
.profile-meta {
  display: flex;
  align-items: center;
  gap: 14px;
  font-size: 13px;
  color: #909399;
  margin-bottom: 14px;
}
.credit-pill {
  padding: 2px 12px;
  font-size: 12px;
  color: #fff;
  background: linear-gradient(90deg, #14532D, #B8860B);
  border-radius: 999px;
}
.profile-stats {
  display: flex;
  gap: 36px;
  flex-wrap: wrap;
}
.stat {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.stat-num {
  font-size: 20px;
  font-weight: 700;
  color: #303133;
}
.stat-label {
  font-size: 12px;
  color: #909399;
}
/* 区块卡片 */
.section-card {
  border: none;
  border-radius: 18px;
  box-shadow: 0 8px 26px rgba(20, 83, 45, 0.07);
  margin-bottom: 22px;
}
.section-card :deep(.el-card__body) {
  padding: 20px 24px;
}
.section-title {
  font-weight: 700;
  font-size: 16px;
  background: linear-gradient(90deg, #14532D 0%, #B8860B 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  color: #14532D;
}
/* 在售商品卡片 */
.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
}
.mini-card {
  background: #fff;
  border: 1px solid rgba(20, 83, 45, 0.08);
  border-radius: 14px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}
.mini-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 22px rgba(20, 83, 45, 0.14);
}
.mini-cover {
  width: 100%;
  height: 150px;
  display: block;
}
.img-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #c0c4cc;
  font-size: 12px;
}
.mini-info {
  padding: 10px 12px 12px;
}
.mini-title {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-bottom: 6px;
}
.mini-price {
  font-size: 18px;
  font-weight: 800;
  background: linear-gradient(90deg, #f5222d 0%, #fa8c16 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  color: #f5222d;
  margin-bottom: 4px;
}
.mini-meta {
  font-size: 12px;
  color: #909399;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
/* 评价列表 */
.review-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  margin-bottom: 10px;
  border-radius: 12px;
  background: #fafcfb;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}
.review-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(20, 83, 45, 0.08);
}
.review-item:last-child {
  margin-bottom: 0;
}
.review-main {
  flex: 1;
}
.review-head {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}
.review-user {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}
/* 可点击的用户名链接 */
.user-link {
  cursor: pointer;
  transition: color 0.2s;
}
.user-link:hover {
  color: #B8860B;
  text-decoration: underline;
}
.review-time {
  color: #c0c4cc;
  font-size: 12px;
  margin-left: auto;
}
.review-content {
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
}
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
@media (max-width: 700px) {
  .profile-card {
    flex-direction: column;
    text-align: center;
  }
  .profile-meta,
  .profile-stats {
    justify-content: center;
  }
}
</style>
