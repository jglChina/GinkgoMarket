<template>
  <div class="favorites-page">
    <el-card shadow="never">
      <template #header>
        <span class="page-title">我的收藏</span>
      </template>

      <div v-loading="loading">
        <el-empty v-if="!loading && favorites.length === 0" description="还没有收藏任何商品" />

        <div v-for="f in favorites" :key="f.id" class="fav-card">
          <el-image :src="f.coverImage" fit="cover" class="fav-cover" @click="goDetail(f.productId)">
            <template #error>
              <div class="img-placeholder">暂无图片</div>
            </template>
          </el-image>

          <div class="fav-info" @click="goDetail(f.productId)">
            <div class="fav-title">{{ f.title || '商品已被删除' }}</div>
            <div class="fav-price">¥{{ f.price }}</div>
            <div class="fav-time">收藏时间：{{ formatTime(f.favoriteTime) }}</div>
          </div>

          <div class="fav-right">
            <el-tag :type="statusTag(f.status)" size="small">{{ statusText(f.status) }}</el-tag>
            <el-button size="small" type="danger" plain @click="handleRemove(f)">取消收藏</el-button>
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

const favorites = ref([])
const pageNum = ref(1)
const pageSize = ref(8)
const total = ref(0)
const loading = ref(false)

const formatTime = t => (t ? t.replace('T', ' ').slice(0, 16) : '')

const statusText = status => {
  const map = { 0: '待审核', 1: '在售', 2: '已售出', 3: '已下架', 4: '审核驳回' }
  return map[status] || '未知'
}

const statusTag = status => {
  const map = { 1: 'success', 2: 'info', 3: 'warning' }
  return map[status] || 'info'
}

const loadList = async () => {
  loading.value = true
  try {
    const data = await request.get('/favorite/list', {
      params: { pageNum: pageNum.value, pageSize: pageSize.value }
    })
    favorites.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const handlePageChange = page => {
  pageNum.value = page
  loadList()
}

const goDetail = id => router.push(`/product/${id}`)

// 取消收藏（注意传的是商品 id）
const handleRemove = async f => {
  try {
    await ElMessageBox.confirm('确定取消收藏该商品吗？', '取消收藏', { type: 'warning' })
  } catch (e) {
    return
  }
  await request.delete(`/favorite/remove/${f.productId}`)
  ElMessage.success('已取消收藏')

  // 当前页删空了且不是第一页，回到上一页
  if (favorites.value.length === 1 && pageNum.value > 1) {
    pageNum.value--
  }
  loadList()
}

onMounted(loadList)
</script>

<style scoped>
.favorites-page {
  max-width: 900px;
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
.fav-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  margin-bottom: 12px;
}
.fav-cover {
  width: 96px;
  height: 96px;
  border-radius: 6px;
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
.fav-info {
  flex: 1;
  min-width: 0;
  cursor: pointer;
}
.fav-title {
  font-size: 15px;
  color: #303133;
  font-weight: 500;
  margin-bottom: 6px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.fav-price {
  color: #f56c6c;
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 4px;
}
.fav-time {
  color: #909399;
  font-size: 12px;
}
.fav-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
  flex-shrink: 0;
}
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
