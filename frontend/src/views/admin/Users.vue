<template>
  <div class="admin-users">
    <el-card shadow="never">
      <!-- 搜索 + 状态筛选 -->
      <div class="filter-row">
        <el-input v-model="keyword" placeholder="搜索账号或昵称" clearable style="width: 220px"
                  @keyup.enter="handleSearch" @clear="handleSearch" />
        <el-radio-group v-model="statusFilter" @change="handleSearch">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button :value="1">正常</el-radio-button>
          <el-radio-button :value="0">已禁用</el-radio-button>
        </el-radio-group>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="用户" min-width="160">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="32" :src="row.avatar">{{ (row.nickname || '用')[0] }}</el-avatar>
              <span>{{ row.nickname || row.username }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="账号" width="130" />
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'" size="small">
              {{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="creditScore" label="信用分" width="90" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '已禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="150">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <!-- 禁用自己会被后端拒绝，这里直接置灰 -->
            <el-button v-if="row.status === 1" type="danger" size="small" plain
                       :disabled="row.id === myId" @click="handleChangeStatus(row, 0)">
              禁用
            </el-button>
            <el-button v-else type="success" size="small" plain @click="handleChangeStatus(row, 1)">
              启用
            </el-button>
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
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
// 当前登录管理员 id：不能禁用自己
const myId = userStore.userInfo?.id

const keyword = ref('')
const statusFilter = ref('')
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
    if (keyword.value.trim()) params.keyword = keyword.value.trim()
    if (statusFilter.value !== '') params.status = statusFilter.value

    const data = await request.get('/admin/user/list', { params })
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

const handleChangeStatus = async (row, status) => {
  const action = status === 0 ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(
      `确认${action}用户「${row.nickname || row.username}」吗？`,
      `${action}用户`,
      { type: 'warning' }
    )
  } catch (e) {
    return
  }
  // status 是查询参数（后端 @RequestParam），放在第三个参数的 params 里
  await request.post(`/admin/user/status/${row.id}`, null, { params: { status } })
  ElMessage.success(`已${action}`)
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
.user-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #303133;
  font-size: 14px;
}
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
