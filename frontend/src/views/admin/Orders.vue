<template>
  <div class="admin-orders">
    <el-card shadow="never">
      <!-- 搜索 + 状态筛选 -->
      <div class="filter-row">
        <el-input v-model="keyword" placeholder="订单号或商品标题" clearable style="width: 220px"
                  @keyup.enter="handleSearch" @clear="handleSearch" />
        <el-radio-group v-model="statusFilter" @change="handleSearch">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button :value="0">待卖家确认</el-radio-button>
          <el-radio-button :value="1">待买家收货</el-radio-button>
          <el-radio-button :value="2">已完成</el-radio-button>
          <el-radio-button :value="3">已取消</el-radio-button>
        </el-radio-group>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="orderNo" label="订单号" width="215" />
        <el-table-column label="商品" min-width="200">
          <template #default="{ row }">
            <div class="product-cell">
              <el-image :src="row.productCover" fit="cover" class="cover">
                <template #error><div class="img-placeholder">无图</div></template>
              </el-image>
              <span class="p-title">{{ row.productTitle }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="buyerNickname" label="买家" width="100" />
        <el-table-column prop="sellerNickname" label="卖家" width="100" />
        <el-table-column label="金额" width="100">
          <template #default="{ row }">¥{{ row.amount }}</template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="STATUS_TAG[row.status]" size="small">{{ STATUS_TEXT[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="下单时间" width="150">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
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
import request from '@/utils/request'

const STATUS_TEXT = { 0: '待卖家确认', 1: '待买家收货', 2: '已完成', 3: '已取消' }
const STATUS_TAG = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }

const keyword = ref('')
const statusFilter = ref('')
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const loading = ref(false)

const formatTime = t => (t ? t.replace('T', ' ').slice(0, 16) : '')

// 加载全平台订单
const loadList = async () => {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: pageSize.value }
    if (keyword.value.trim()) params.keyword = keyword.value.trim()
    if (statusFilter.value !== '') params.status = statusFilter.value

    const data = await request.get('/admin/order/list', { params })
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

const handleReset = () => {
  keyword.value = ''
  statusFilter.value = ''
  pageNum.value = 1
  loadList()
}

const handlePageChange = page => {
  pageNum.value = page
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
.product-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}
.cover {
  width: 40px;
  height: 40px;
  border-radius: 4px;
  flex-shrink: 0;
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
  font-size: 11px;
}
.p-title {
  font-size: 13px;
  color: #303133;
  line-height: 1.4;
}
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
