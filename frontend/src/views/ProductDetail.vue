<template>
  <div class="detail-page" v-loading="loading">
    <el-button class="back-btn" link @click="router.back()">
      <el-icon><ArrowLeft /></el-icon> 返回
    </el-button>

    <template v-if="product">
      <!-- 上半部分：图片 + 商品信息 -->
      <el-card shadow="never" class="main-card">
        <div class="main-content">
          <!-- 左：图片轮播 -->
          <div class="gallery">
            <el-carousel v-if="images.length" height="420px" indicator-position="outside">
              <el-carousel-item v-for="(img, idx) in images" :key="idx">
                <img :src="img" class="carousel-img" />
              </el-carousel-item>
            </el-carousel>
            <div v-else class="img-placeholder">暂无图片</div>
          </div>

          <!-- 右：商品信息 -->
          <div class="info">
            <div class="title-row">
              <span class="detail-label">商品名称：</span>
              <h2 class="title">{{ product.title }}</h2>
              <el-tag v-if="product.status === 2" type="info">已售出</el-tag>
              <el-tag v-else-if="product.status !== 1" type="warning">不可购买</el-tag>
            </div>

            <div class="price-row">
              <span class="price">¥{{ product.price }}</span>
              <span v-if="product.originalPrice" class="original">原价 ¥{{ product.originalPrice }}</span>
            </div>

            <!-- 商品属性小卡片 -->
            <div class="info-grid">
              <div class="info-item">
                <span class="info-label">成色</span>
                <span class="info-value">{{ CONDITION_MAP[product.itemCondition] }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">分类</span>
                <span class="info-value">{{ product.categoryName }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">交易地点</span>
                <span class="info-value">{{ product.tradeLocation || '面议' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">浏览量</span>
                <span class="info-value">{{ product.viewCount }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">发布时间</span>
                <span class="info-value">{{ formatTime(product.createTime) }}</span>
              </div>
            </div>

            <p class="description">
              <span class="detail-label">商品描述：</span>{{ product.description || '卖家很懒，没有填写描述' }}
            </p>

            <!-- 卖家信息 -->
            <div class="seller-box">
              <el-avatar :size="40" :src="product.sellerAvatar">
                {{ (product.sellerNickname || '卖')[0] }}
              </el-avatar>
              <div class="seller-info">
                <div class="seller-name">
                  <span class="detail-label">卖家：</span>
                  <span class="user-link" @click="goSellerHome">{{ product.sellerNickname }}</span>
                </div>
                <div class="seller-credit">信用分：{{ product.sellerCreditScore }}</div>
              </div>
            </div>

            <!-- 操作按钮 -->
            <div class="actions">
              <el-button :type="favorite ? 'warning' : 'default'" @click="toggleFavorite">
                <el-icon><Star /></el-icon>
                {{ favorite ? '已收藏' : '收藏' }}
              </el-button>
              <el-button v-if="product.status === 1 && !isSelf" @click="openContact">联系卖家</el-button>
              <el-button type="primary" size="large" class="buy-btn" :loading="buyLoading"
                         :disabled="product.status !== 1 || isSelf"
                         @click="handleBuy">
                立即购买
              </el-button>
              <!-- 卖家自己的商品：可直接下架 / 重新上架 -->
              <el-button v-if="isSelf && (product.status === 0 || product.status === 1)"
                         type="danger" plain @click="handleOffline">
                下架商品
              </el-button>
              <el-button v-if="isSelf && product.status === 3"
                         type="success" plain @click="handleOnline">
                重新上架
              </el-button>
              <span v-if="isSelf" class="self-tip">这是你发布的商品</span>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 下半部分：卖家收到的评价（在售商品也能看到卖家口碑） -->
      <el-card shadow="never" class="review-card">
        <template #header>
          <span class="section-title">卖家收到的评价（{{ reviewTotal }}）</span>
        </template>

        <el-empty v-if="reviewTotal === 0" description="该卖家还没有收到评价" />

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

    <!-- 联系卖家弹窗 -->
    <el-dialog v-model="contactVisible" title="联系卖家" width="420px">
      <el-input v-model="messageContent" type="textarea" :rows="3" maxlength="500" show-word-limit
                placeholder="想问问卖家什么？" />
      <template #footer>
        <el-button @click="contactVisible = false">取消</el-button>
        <el-button type="primary" @click="sendMessage">发送</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const CONDITION_MAP = {
  1: '全新',
  2: '几乎全新',
  3: '轻微使用痕迹',
  4: '明显使用痕迹'
}

const loading = ref(true)
const product = ref(null)
const favorite = ref(false)
const buyLoading = ref(false)

const reviews = ref([])
const reviewTotal = ref(0)
const reviewPage = ref(1)
const reviewPageSize = 5

const contactVisible = ref(false)
const messageContent = ref('')

// 当前商品 id（路由参数是字符串）
const productId = computed(() => route.params.id)
// 是否是当前登录用户自己发布的商品
const isSelf = computed(() => userStore.userInfo?.id === product.value?.sellerId)
// 轮播图片：有多图用多图，没有就用封面兜底
const images = computed(() => {
  if (!product.value) return []
  return product.value.images?.length
    ? product.value.images
    : (product.value.coverImage ? [product.value.coverImage] : [])
})

// 后端返回的时间形如 2026-12-19T10:30:00，转成 2026-12-19 10:30
const formatTime = t => (t ? t.replace('T', ' ').slice(0, 16) : '')

const loadDetail = async () => {
  loading.value = true
  try {
    product.value = await request.get(`/product/detail/${productId.value}`)
  } finally {
    loading.value = false
  }
}

// 加载“卖家收到的评价”：评价升级为卖家维度，商品已售出/在售都能看到卖家口碑
const loadReviews = async () => {
  if (!product.value) return
  const data = await request.get(`/review/user/${product.value.sellerId}`, {
    params: { pageNum: reviewPage.value, pageSize: reviewPageSize }
  })
  reviews.value = data.records
  reviewTotal.value = data.total
}

// 跳转任意用户主页（点击用户名/评价人名字时调用）
const goUserHome = id => {
  if (id) router.push(`/seller/${id}`)
}

const goSellerHome = () => {
  goUserHome(product.value?.sellerId)
}

// 加载收藏状态（未登录不用查）
const loadFavorite = async () => {
  if (!userStore.isLogin) {
    favorite.value = false
    return
  }
  try {
    favorite.value = await request.get(`/favorite/check/${productId.value}`)
  } catch (e) {
    favorite.value = false
  }
}

// 未登录：提示并跳到登录页，登录后能回到当前详情页
const toLogin = () => {
  ElMessage.warning('请先登录')
  router.push({ path: '/login', query: { redirect: route.fullPath } })
}

const toggleFavorite = async () => {
  if (!userStore.isLogin) return toLogin()
  if (favorite.value) {
    await request.delete(`/favorite/remove/${productId.value}`)
    favorite.value = false
    ElMessage.success('已取消收藏')
  } else {
    await request.post(`/favorite/add/${productId.value}`)
    favorite.value = true
    ElMessage.success('收藏成功')
  }
}

// 立即购买：确认后调用下单接口
const handleBuy = async () => {
  if (!userStore.isLogin) return toLogin()
  if (isSelf.value) {
    ElMessage.warning('不能购买自己发布的商品')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确认以 ¥${product.value.price} 购买「${product.value.title}」吗？`,
      '确认下单',
      { type: 'warning', confirmButtonText: '确认下单', cancelButtonText: '再想想' }
    )
  } catch (e) {
    return // 用户点了取消
  }

  buyLoading.value = true
  try {
    const order = await request.post('/order/create', { productId: Number(productId.value) })
    ElMessage.success(`下单成功，订单号：${order.orderNo}`)
    // 商品已变成已售出，重新加载详情刷新页面状态
    await loadDetail()
  } finally {
    buyLoading.value = false
  }
}

const handleOffline = async () => {
  try {
    await ElMessageBox.confirm('确认下架该商品吗？下架后买家将无法在首页看到它。', '下架商品', {
      type: 'warning',
      confirmButtonText: '确认下架',
      cancelButtonText: '再想想'
    })
  } catch (e) {
    return
  }
  await request.post(`/product/offline/${product.value.id}`)
  ElMessage.success('商品已下架')
  await loadDetail()
}

const handleOnline = async () => {
  try {
    await ElMessageBox.confirm('确认重新上架该商品吗？', '重新上架', { type: 'success' })
  } catch (e) {
    return
  }
  await request.post(`/product/online/${product.value.id}`)
  ElMessage.success('商品已重新上架')
  await loadDetail()
}

const openContact = () => {
  if (!userStore.isLogin) return toLogin()
  if (isSelf.value) {
    ElMessage.warning('不能给自己发消息')
    return
  }
  contactVisible.value = true
}

const sendMessage = async () => {
  if (!messageContent.value.trim()) {
    ElMessage.warning('请输入消息内容')
    return
  }
  await request.post('/message/send', {
    toUserId: product.value.sellerId,
    productId: product.value.id,
    content: messageContent.value.trim()
  })
  ElMessage.success('消息已发送，可在消息列表查看')
  contactVisible.value = false
  messageContent.value = ''
}

const handleReviewPage = page => {
  reviewPage.value = page
  loadReviews()
}

// 页面初始化：先取商品详情拿到 sellerId，再查卖家评价
const init = async () => {
  reviewPage.value = 1
  await loadDetail()
  loadReviews()
  loadFavorite()
}

onMounted(init)

// 从一个商品详情跳到另一个商品详情时重新加载
watch(() => route.params.id, () => {
  if (route.name === 'ProductDetail') init()
})
</script>

<style scoped>
.detail-page {
  max-width: 1200px;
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
/* 主卡片 */
.main-card {
  margin-bottom: 22px;
  border: none;
  border-radius: 18px;
  box-shadow: 0 8px 26px rgba(20, 83, 45, 0.09);
  animation: detailIn 0.45s ease backwards;
}
.main-card :deep(.el-card__body) {
  padding: 24px;
}
@keyframes detailIn {
  from {
    opacity: 0;
    transform: translateY(16px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.main-content {
  display: flex;
  gap: 32px;
  flex-wrap: wrap;
}
/* 左侧图册 */
.gallery {
  width: 480px;
  max-width: 100%;
  border-radius: 16px;
  overflow: hidden;
  background: #f5f7fa;
  box-shadow: 0 6px 20px rgba(20, 83, 45, 0.12);
  flex-shrink: 0;
}
.carousel-img {
  width: 100%;
  height: 420px;
  object-fit: cover;
  display: block;
  transition: transform 0.5s ease;
}
.carousel-img:hover {
  transform: scale(1.04);
}
.img-placeholder {
  height: 420px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #c0c4cc;
  font-size: 14px;
}
/* 右侧信息 */
.info {
  flex: 1;
  min-width: 320px;
}
.title-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 14px;
  flex-wrap: wrap;
}
/* 字段名（商品名称/卖家/商品描述）统一浅灰色 */
.detail-label {
  color: #909399;
  font-size: 14px;
  font-weight: normal;
}
/* 商品名称渐变色（墨绿 → 银杏金） */
.title {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  background: linear-gradient(90deg, #14532D 0%, #B8860B 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  color: #14532D;
}
.price-row {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 18px;
}
/* 售价渐变色（红 → 橙） */
.price {
  font-size: 36px;
  font-weight: 800;
  background: linear-gradient(90deg, #f5222d 0%, #fa8c16 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  color: #f5222d;
}
.original {
  color: #c0c4cc;
  font-size: 14px;
  text-decoration: line-through;
}
/* 商品属性小卡片网格 */
.info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  margin-bottom: 16px;
}
.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 10px 12px;
  background: #f8faf9;
  border: 1px solid rgba(20, 83, 45, 0.06);
  border-radius: 10px;
  min-width: 0;
}
.info-label {
  color: #909399;
  font-size: 12px;
}
.info-value {
  color: #303133;
  font-size: 14px;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
/* 商品描述块 */
.description {
  color: #606266;
  font-size: 14px;
  line-height: 1.8;
  margin: 0 0 16px;
  padding: 12px 14px;
  background: #fafcfb;
  border-left: 4px solid #F5B82E;
  border-radius: 10px;
  white-space: pre-wrap;
}
/* 卖家信息 */
.seller-box {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  background: linear-gradient(135deg, #f0fdf4 0%, #fffbeb 100%);
  border: 1px solid rgba(20, 83, 45, 0.08);
  border-radius: 14px;
  margin-bottom: 18px;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}
.seller-box:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(20, 83, 45, 0.10);
}
.seller-box :deep(.el-avatar) {
  border: 2px solid #F5B82E;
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
.seller-name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}
/* 信用分做成渐变胶囊 */
.seller-credit {
  display: inline-block;
  margin-top: 4px;
  padding: 2px 10px;
  font-size: 12px;
  color: #fff;
  background: linear-gradient(90deg, #14532D, #B8860B);
  border-radius: 999px;
}
/* 操作按钮 */
.actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}
.actions :deep(.el-button) {
  border-radius: 10px;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}
.actions :deep(.el-button:hover) {
  transform: translateY(-2px);
}
/* 立即购买按钮：金橙渐变 */
.actions .buy-btn {
  background: linear-gradient(135deg, #F5B82E 0%, #e67e22 100%) !important;
  border: none !important;
  font-weight: 600;
  padding-left: 26px;
  padding-right: 26px;
  box-shadow: 0 6px 16px rgba(230, 126, 34, 0.35);
}
.actions .buy-btn:hover {
  box-shadow: 0 10px 22px rgba(230, 126, 34, 0.45);
}
.actions .buy-btn.is-disabled {
  background: #c0c4cc !important;
  box-shadow: none;
}
.self-tip {
  color: #909399;
  font-size: 12px;
}
/* 评价区 */
.review-card {
  border: none;
  border-radius: 18px;
  box-shadow: 0 8px 26px rgba(20, 83, 45, 0.07);
  animation: detailIn 0.45s ease 0.08s backwards;
}
.review-card :deep(.el-card__body) {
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
@media (max-width: 860px) {
  .gallery {
    width: 100%;
  }
  .info-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
