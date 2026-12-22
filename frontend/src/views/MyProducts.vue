<template>
  <div class="my-products-page">
    <el-card shadow="never">
      <template #header>
        <div class="header-row">
          <span class="page-title">我的商品</span>
          <el-button type="primary" size="small" @click="router.push('/publish')">发布新商品</el-button>
        </div>
      </template>

      <!-- 状态筛选 -->
      <div class="filter-row">
        <el-radio-group v-model="statusFilter" @change="handleSearch">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button :value="0">待审核</el-radio-button>
          <el-radio-button :value="1">在售</el-radio-button>
          <el-radio-button :value="2">已售出</el-radio-button>
          <el-radio-button :value="3">已下架</el-radio-button>
          <el-radio-button :value="4">已驳回</el-radio-button>
        </el-radio-group>
      </div>

      <div v-loading="loading">
        <el-empty v-if="!loading && list.length === 0" description="还没有发布过商品" />

        <div v-else class="my-list">
          <div v-for="p in list" :key="p.id" class="my-item">
            <el-image :src="p.coverImage" fit="cover" class="cover" @click="goDetail(p.id)">
              <template #error>
                <div class="img-placeholder">暂无图片</div>
              </template>
            </el-image>

            <div class="item-info" @click="goDetail(p.id)">
              <div class="item-title">{{ p.title }}</div>
              <div class="item-price">¥{{ p.price }}</div>
              <div class="item-meta">
                分类：{{ p.categoryName }} · 浏览 {{ p.viewCount }} · {{ formatTime(p.createTime) }}
              </div>
            </div>

            <div class="item-right">
              <el-tag :type="STATUS_TAG[p.status]" size="small">{{ STATUS_TEXT[p.status] }}</el-tag>
              <div class="item-actions">
                <!-- 待审核或在售：可下架 -->
                <el-button v-if="p.status === 0 || p.status === 1" type="danger" size="small" plain
                           @click="handleOffline(p)">
                  下架
                </el-button>
                <!-- 已下架：可重新上架 -->
                <el-button v-if="p.status === 3" type="success" size="small" plain
                           @click="handleOnline(p)">
                  重新上架
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="pagination-wrap" v-if="total > pageSize">
        <el-pagination background layout="total, prev, pager, next" :total="total"
                       :page-size="pageSize" :current-page="pageNum"
                       @current-change="handlePageChange" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()

const STATUS_TEXT = { 0: '待审核', 1: '在售', 2: '已售出', 3: '已下架', 4: '已驳回' }
const STATUS_TAG = { 0: 'warning', 1: 'success', 2: 'info', 3: 'info', 4: 'danger' }

const statusFilter = ref('')
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(6)
const loading = ref(false)

const formatTime = t => (t ? t.replace('T', ' ').slice(0, 16) : '')

const loadList = async () => {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: pageSize.value }
    if (statusFilter.value !== '') params.status = statusFilter.value

    const data = await request.get('/product/my', { params })
    list.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadList()
}

const handlePageChange = page => {
  pageNum.value = page
  loadList()
}

const goDetail = id => router.push(`/product/${id}`)

// 下架商品：待审核/在售 → 已下架
const handleOffline = async p => {
  try {
    await ElMessageBox.confirm(
      `确认下架「${p.title}」吗？下架后买家将无法在首页看到它。`,
      '下架商品',
      { type: 'warning', confirmButtonText: '确认下架', cancelButtonText: '再想想' }
    )
  } catch (e) {
    return
  }
  await request.post(`/product/offline/${p.id}`)
  ElMessage.success('商品已下架')
  loadList()
}

// 重新上架：已下架 → 在售
const handleOnline = async p => {
  try {
    await ElMessageBox.confirm(`确认重新上架「${p.title}」吗？`, '重新上架', { type: 'success' })
  } catch (e) {
    return
  }
  await request.post(`/product/online/${p.id}`)
  ElMessage.success('商品已重新上架')
  loadList()
}

onMounted(loadList)
</script>

<style scoped>
.my-products-page {
  max-width: 1000px;
  margin: 0 auto;
  padding: 0 16px 32px;
}
.header-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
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
  margin-bottom: 16px;
}
.my-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px;
  border: 1px solid #ebeef5;
  border-radius: 10px;
  margin-bottom: 12px;
  transition: box-shadow 0.25s ease;
}
.my-item:hover {
  box-shadow: 0 6px 16px rgba(20, 83, 45, 0.10);
}
.cover {
  width: 96px;
  height: 96px;
  border-radius: 8px;
  flex-shrink: 0;
  cursor: pointer;
  background: #f5f7fa;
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
.item-info {
  flex: 1;
  min-width: 0;
  cursor: pointer;
}
.item-title {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 6px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.item-price {
  color: #f56c6c;
  font-size: 17px;
  font-weight: bold;
  margin-bottom: 4px;
}
.item-meta {
  color: #909399;
  font-size: 12px;
}
.item-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
  flex-shrink: 0;
}
.item-actions {
  display: flex;
  gap: 8px;
}
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
