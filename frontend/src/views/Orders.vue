<template>
  <div class="orders-page">
    <el-card shadow="never">
      <template #header>
        <span class="page-title">我的订单</span>
      </template>

      <!-- 角色切换 + 状态筛选 -->
      <div class="filter-row">
        <el-radio-group v-model="role" @change="handleFilterChange">
          <el-radio-button value="buy">我买到的</el-radio-button>
          <el-radio-button value="sell">我卖出的</el-radio-button>
        </el-radio-group>

        <el-radio-group v-model="statusFilter" @change="handleFilterChange" style="margin-left: 24px">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button :value="0">待卖家确认</el-radio-button>
          <el-radio-button :value="1">待买家收货</el-radio-button>
          <el-radio-button :value="2">已完成</el-radio-button>
          <el-radio-button :value="3">已取消</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 订单列表 -->
      <div v-loading="loading">
        <el-empty v-if="!loading && orders.length === 0" description="暂无订单" />

        <div v-for="o in orders" :key="o.id" class="order-card">
          <div class="order-head">
            <span class="order-no">订单号：{{ o.orderNo }}</span>
            <span class="order-time">{{ formatTime(o.createTime) }}</span>
            <el-tag :type="STATUS_TAG[o.status]" size="small">{{ STATUS_TEXT[o.status] }}</el-tag>
          </div>

          <div class="order-body">
            <el-image :src="o.productCover" fit="cover" class="order-cover" @click="goProduct(o.productId)">
              <template #error>
                <div class="img-placeholder">暂无图片</div>
              </template>
            </el-image>

            <div class="order-info">
              <div class="product-title" @click="goProduct(o.productId)">{{ o.productTitle }}</div>
              <div class="order-meta" v-if="role === 'buy'">
                卖家：<span class="user-link" @click.stop="goUserHome(o.sellerId)">{{ o.sellerNickname }}</span>
              </div>
              <div class="order-meta" v-else>
                买家：<span class="user-link" @click.stop="goUserHome(o.buyerId)">{{ o.buyerNickname }}</span>
              </div>
              <div class="order-meta" v-if="o.remark">留言：{{ o.remark }}</div>
            </div>

            <div class="order-right">
              <div class="amount">¥{{ o.amount }}</div>
              <div class="action-btns">
                <!-- 待卖家确认：买卖双方都可取消 -->
                <el-button v-if="o.status === 0" size="small" @click="handleCancel(o)">取消订单</el-button>
                <!-- 我卖出的：待卖家确认 → 确认订单 -->
                <el-button v-if="role === 'sell' && o.status === 0" type="primary" size="small"
                           @click="handleConfirm(o)">
                  确认订单
                </el-button>
                <!-- 我买到的：待买家收货 → 确认收货 -->
                <el-button v-if="role === 'buy' && o.status === 1" type="primary" size="small"
                           @click="handleReceive(o)">
                  确认收货
                </el-button>
                <!-- 我买到的：已完成 → 未评价显示“评价”，已评价显示“已评价”（点击可查看） -->
                <template v-if="role === 'buy' && o.status === 2">
                  <el-tag v-if="o.reviewed" type="success" size="small" class="reviewed-tag"
                          @click="openReview(o)">
                    已评价
                  </el-tag>
                  <el-button v-else type="warning" size="small" @click="openReview(o)">评价</el-button>
                </template>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination-wrap" v-if="total > pageSize">
        <el-pagination background layout="total, prev, pager, next" :total="total"
                       :page-size="pageSize" :current-page="pageNum"
                       @current-change="handlePageChange" />
      </div>
    </el-card>

    <!-- 评价弹窗 -->
    <el-dialog v-model="reviewVisible" title="订单评价" width="460px">
      <!-- 已经评价过：只读展示 -->
      <template v-if="existingReview">
        <div class="review-readonly">
          <el-rate :model-value="existingReview.rating" disabled />
          <p class="review-text">{{ existingReview.content || '未填写评价内容' }}</p>
          <p class="review-time">{{ formatTime(existingReview.createTime) }}</p>
        </div>
      </template>

      <!-- 未评价：填写表单 -->
      <template v-else>
        <el-form :model="reviewForm" label-width="70px">
          <el-form-item label="评分">
            <el-rate v-model="reviewForm.rating" />
          </el-form-item>
          <el-form-item label="评价">
            <el-input v-model="reviewForm.content" type="textarea" :rows="3" maxlength="500"
                      show-word-limit placeholder="说说这次交易的感受吧（选填）" />
          </el-form-item>
        </el-form>
      </template>

      <template #footer>
        <el-button @click="reviewVisible = false">{{ existingReview ? '关闭' : '取消' }}</el-button>
        <el-button v-if="!existingReview" type="primary" :loading="reviewSubmitting" @click="submitReview">
          提交评价
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()

const STATUS_TEXT = { 0: '待卖家确认', 1: '待买家收货', 2: '已完成', 3: '已取消' }
const STATUS_TAG = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }

const role = ref('buy')
const statusFilter = ref('')
const loading = ref(false)
const orders = ref([])
const pageNum = ref(1)
const pageSize = ref(5)
const total = ref(0)

const reviewVisible = ref(false)
const reviewingOrder = ref(null)
const existingReview = ref(null)
const reviewSubmitting = ref(false)
const reviewForm = reactive({ rating: 5, content: '' })

const formatTime = t => (t ? t.replace('T', ' ').slice(0, 16) : '')

const loadOrders = async () => {
  loading.value = true
  try {
    const params = {
      role: role.value,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    // statusFilter 为 '' 表示全部；0 是有效状态，不能当 false 跳过
    if (statusFilter.value !== '') params.status = statusFilter.value

    const data = await request.get('/order/list', { params })
    orders.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

// 切换角色/状态后回到第 1 页
const handleFilterChange = () => {
  pageNum.value = 1
  loadOrders()
}

const handlePageChange = page => {
  pageNum.value = page
  loadOrders()
}

const goProduct = id => router.push(`/product/${id}`)

// 点击买家/卖家名字跳转其主页
const goUserHome = id => {
  if (id) router.push(`/seller/${id}`)
}

// 卖家确认订单：0 → 1
const handleConfirm = async order => {
  try {
    await ElMessageBox.confirm(`确认接受订单「${order.productTitle}」吗？`, '确认订单', { type: 'warning' })
  } catch (e) {
    return
  }
  await request.post(`/order/confirm/${order.id}`)
  ElMessage.success('已确认订单')
  loadOrders()
}

// 买家确认收货：1 → 2
const handleReceive = async order => {
  try {
    await ElMessageBox.confirm('确认已经收到商品并且检查无误吗？', '确认收货', { type: 'warning' })
  } catch (e) {
    return
  }
  await request.post(`/order/receive/${order.id}`)
  ElMessage.success('交易完成')
  loadOrders()
}

// 取消订单：0 → 3（买卖双方都可以）
const handleCancel = async order => {
  try {
    await ElMessageBox.confirm('取消后商品会重新上架，确认取消该订单吗？', '取消订单', { type: 'warning' })
  } catch (e) {
    return
  }
  await request.post(`/order/cancel/${order.id}`)
  ElMessage.success('订单已取消')
  loadOrders()
}

// 打开评价弹窗：先查是否已评价
const openReview = async order => {
  reviewingOrder.value = order
  reviewForm.rating = 5
  reviewForm.content = ''
  existingReview.value = null
  reviewVisible.value = true

  try {
    // 后端没有评价时 data 为 null
    existingReview.value = await request.get(`/review/order/${order.id}`)
  } catch (e) {
    existingReview.value = null
  }
}

const submitReview = async () => {
  reviewSubmitting.value = true
  try {
    await request.post('/review/create', {
      orderId: reviewingOrder.value.id,
      rating: reviewForm.rating,
      content: reviewForm.content
    })
    ElMessage.success('评价成功')
    reviewVisible.value = false
    loadOrders()
  } finally {
    reviewSubmitting.value = false
  }
}

onMounted(loadOrders)
</script>

<style scoped>
.orders-page {
  max-width: 1100px;
  margin: 0 auto;
  padding: 0 16px 32px;
}
.page-title {
  font-weight: 700;
  font-size: 17px;
  background: linear-gradient(90deg, #14532D 0%, #B8860B 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  color: #14532D;
}
.filter-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 16px;
}
.order-card {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  margin-bottom: 14px;
  overflow: hidden;
}
.order-head {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 10px 14px;
  background: #fafafa;
  border-bottom: 1px solid #ebeef5;
  font-size: 13px;
  color: #606266;
}
.order-no {
  font-family: monospace;
}
.order-time {
  color: #909399;
}
.order-body {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px;
}
.order-cover {
  width: 90px;
  height: 90px;
  border-radius: 6px;
  flex-shrink: 0;
  cursor: pointer;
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
.order-info {
  flex: 1;
  min-width: 0;
}
.product-title {
  font-size: 15px;
  color: #303133;
  font-weight: 500;
  margin-bottom: 6px;
  cursor: pointer;
}
.product-title:hover {
  color: #409eff;
}
/* 已评价标签：可点击查看评价 */
.reviewed-tag {
  cursor: pointer;
}
.order-meta {
  font-size: 13px;
  color: #909399;
  margin-bottom: 4px;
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
.order-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
}
.amount {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}
.action-btns {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
  justify-content: flex-end;
}
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
.review-readonly {
  text-align: center;
  padding: 10px 0;
}
.review-text {
  color: #606266;
  margin: 12px 0 6px;
}
.review-time {
  color: #c0c4cc;
  font-size: 12px;
}
</style>
