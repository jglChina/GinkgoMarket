<template>
  <div class="dashboard" v-loading="loading">
    <!-- 概览卡片 -->
    <div class="stat-grid">
      <el-card shadow="never" class="stat-card">
        <div class="stat-label">用户总数</div>
        <div class="stat-value">{{ stats.userCount ?? '-' }}</div>
      </el-card>
      <el-card shadow="never" class="stat-card">
        <div class="stat-label">商品总数</div>
        <div class="stat-value">{{ stats.productCount ?? '-' }}</div>
      </el-card>
      <el-card shadow="never" class="stat-card">
        <div class="stat-label">在售商品</div>
        <div class="stat-value highlight-green">{{ stats.onSaleCount ?? '-' }}</div>
      </el-card>
      <el-card shadow="never" class="stat-card">
        <div class="stat-label">订单总数</div>
        <div class="stat-value">{{ stats.orderCount ?? '-' }}</div>
      </el-card>
      <el-card shadow="never" class="stat-card">
        <div class="stat-label">成交总额</div>
        <div class="stat-value highlight-red">¥{{ stats.completedAmount ?? 0 }}</div>
      </el-card>
    </div>

    <!-- 近 7 日趋势折线图 -->
    <el-card shadow="never" class="chart-card">
      <template #header><span class="chart-title">近 7 天新增趋势</span></template>
      <div ref="lineChartRef" class="chart chart-line"></div>
    </el-card>

    <!-- 两个饼图 -->
    <div class="pie-row">
      <el-card shadow="never" class="chart-card">
        <template #header><span class="chart-title">分类商品分布</span></template>
        <div ref="categoryChartRef" class="chart"></div>
      </el-card>
      <el-card shadow="never" class="chart-card">
        <template #header><span class="chart-title">订单状态分布</span></template>
        <div ref="orderChartRef" class="chart"></div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { nextTick, onMounted, onUnmounted, ref } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'

const loading = ref(false)
const stats = ref({})

const lineChartRef = ref(null)
const categoryChartRef = ref(null)
const orderChartRef = ref(null)

// 图表实例（普通变量即可，不需要响应式）
let lineChart = null
let categoryChart = null
let orderChart = null

// 拿到数据后渲染三张图表
const renderCharts = async () => {
  // 等 DOM 更新完再初始化
  await nextTick()

  // 1. 近 7 日趋势折线图
  lineChart = echarts.init(lineChartRef.value)
  lineChart.setOption({
    // confine: true 让提示框限制在图表区域内，不溢出卡片
    tooltip: { trigger: 'axis', confine: true },
    // 图例固定在顶部，并给 grid 预留足够的上边距，避免图例压在折线数据上
    legend: {
      top: 4,
      left: 'center',
      itemWidth: 14,
      itemHeight: 8,
      itemGap: 20,
      textStyle: { color: '#606266', fontSize: 12 },
      data: ['新增商品', '新增订单', '新增用户']
    },
    grid: { left: 40, right: 24, top: 52, bottom: 30, containLabel: true },
    xAxis: { type: 'category', boundaryGap: false, data: stats.value.dates || [] },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      { name: '新增商品', type: 'line', smooth: true, data: stats.value.productCounts || [] },
      { name: '新增订单', type: 'line', smooth: true, data: stats.value.orderCounts || [] },
      { name: '新增用户', type: 'line', smooth: true, data: stats.value.userCounts || [] }
    ]
  })

  // 2. 分类商品分布饼图
  categoryChart = echarts.init(categoryChartRef.value)
  categoryChart.setOption({
    tooltip: { trigger: 'item', confine: true, formatter: '{b}: {c} 件 ({d}%)' },
    // 分类较多，图例放底部并允许滚动，饼图中心略上移给图例留出空间
    legend: {
      bottom: 0,
      type: 'scroll',
      itemWidth: 12,
      itemHeight: 8,
      textStyle: { color: '#606266', fontSize: 12 }
    },
    series: [{
      name: '分类分布',
      type: 'pie',
      radius: '50%',
      center: ['50%', '42%'],
      data: stats.value.categoryStats || [],
      label: { formatter: '{b} {c}' }
    }]
  })

  // 3. 订单状态分布环形图
  orderChart = echarts.init(orderChartRef.value)
  orderChart.setOption({
    tooltip: { trigger: 'item', confine: true, formatter: '{b}: {c} 单 ({d}%)' },
    legend: {
      bottom: 0,
      itemWidth: 12,
      itemHeight: 8,
      textStyle: { color: '#606266', fontSize: 12 }
    },
    series: [{
      name: '订单状态',
      type: 'pie',
      radius: ['38%', '60%'],
      center: ['50%', '42%'],
      data: stats.value.orderStatusStats || [],
      label: { formatter: '{b} {c}' }
    }]
  })
}

const handleResize = () => {
  lineChart?.resize()
  categoryChart?.resize()
  orderChart?.resize()
}

const disposeCharts = () => {
  lineChart?.dispose()
  categoryChart?.dispose()
  orderChart?.dispose()
  lineChart = categoryChart = orderChart = null
}

onMounted(async () => {
  loading.value = true
  try {
    stats.value = await request.get('/admin/stats/dashboard')
    await renderCharts()
    window.addEventListener('resize', handleResize)
  } finally {
    loading.value = false
  }
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  disposeCharts()
})
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.stat-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
}
.stat-card {
  position: relative;
  overflow: hidden;
  border-radius: 14px;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}
/* 左侧品牌渐变装饰条 */
.stat-card::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  background: linear-gradient(180deg, #14532D, #F5B82E);
}
.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 26px rgba(20, 83, 45, 0.14);
}
.stat-label {
  color: #909399;
  font-size: 13px;
  margin-bottom: 8px;
  letter-spacing: 0.5px;
}
/* 数值渐变文字（墨绿 → 银杏金） */
.stat-value {
  font-size: 28px;
  font-weight: 800;
  background: linear-gradient(90deg, #14532D 0%, #B8860B 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  color: #14532D;
}
.highlight-green {
  background: linear-gradient(90deg, #16a34a 0%, #65a30d 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}
.highlight-red {
  background: linear-gradient(90deg, #f5222d 0%, #fa8c16 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}
.chart-card {
  border-radius: 14px;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}
.chart-card:hover {
  transform: translateY(-3px);
}
.chart-title {
  font-weight: 700;
  background: linear-gradient(90deg, #14532D 0%, #B8860B 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  color: #14532D;
}
.chart {
  width: 100%;
  height: 300px;
}
.chart-line {
  height: 320px;
}
.pie-row {
  display: flex;
  gap: 16px;
}
.pie-row .chart-card {
  flex: 1;
  min-width: 0;
}
</style>
