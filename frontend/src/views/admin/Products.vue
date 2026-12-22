<template>
  <div class="admin-products">
    <el-card shadow="never">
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

      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="封面" width="90">
          <template #default="{ row }">
            <el-image :src="row.coverImage" fit="cover" class="cover">
              <template #error><div class="img-placeholder">无图</div></template>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column label="商品" min-width="200">
          <template #default="{ row }">
            <div class="p-title">{{ row.title }}</div>
            <div class="p-desc">{{ row.description }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="sellerNickname" label="卖家" width="100" />
        <el-table-column label="售价" width="100">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column label="成色" width="120">
          <template #default="{ row }">{{ CONDITION_MAP[row.itemCondition] }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="STATUS_TAG[row.status]" size="small">{{ STATUS_TEXT[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发布时间" width="150">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button type="success" size="small" @click="handleApprove(row)">通过</el-button>
              <el-button type="danger" size="small" @click="handleReject(row)">驳回</el-button>
            </template>
            <span v-else class="no-action">-</span>
          </template>
        </el-table-column>
      </el-table>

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
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const CONDITION_MAP = { 1: '全新', 2: '几乎全新', 3: '轻微使用痕迹', 4: '明显使用痕迹' }
const STATUS_TEXT = { 0: '待审核', 1: '在售', 2: '已售出', 3: '已下架', 4: '已驳回' }
const STATUS_TAG = { 0: 'warning', 1: 'success', 2: 'info', 3: 'info', 4: 'danger' }

// 默认只看待审核，方便管理员直接处理
const statusFilter = ref(0)
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const loading = ref(false)

const formatTime = t => (t ? t.replace('T', ' ').slice(0, 16) : '')

const loadList = async () => {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: pageSize.value }
    if (statusFilter.value !== '') params.status = statusFilter.value

    const data = await request.get('/admin/product/list', { params })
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

// 审核通过：0 → 1
const handleApprove = async row => {
  try {
    await ElMessageBox.confirm(`确认通过「${row.title}」的审核？通过后将在首页展示。`, '审核通过', { type: 'success' })
  } catch (e) {
    return
  }
  await request.post(`/admin/product/approve/${row.id}`)
  ElMessage.success('审核通过')
  loadList()
}

// 审核驳回：0 → 4
const handleReject = async row => {
  try {
    await ElMessageBox.confirm(`确认驳回「${row.title}」？驳回后该商品不会在首页展示。`, '审核驳回', { type: 'warning' })
  } catch (e) {
    return
  }
  await request.post(`/admin/product/reject/${row.id}`)
  ElMessage.success('已驳回')
  loadList()
}

onMounted(loadList)
</script>

<style scoped>
.filter-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.cover {
  width: 56px;
  height: 56px;
  border-radius: 4px;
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
.p-title {
  font-size: 14px;
  color: #303133;
  margin-bottom: 4px;
}
.p-desc {
  font-size: 12px;
  color: #909399;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 260px;
}
.no-action {
  color: #c0c4cc;
}
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
