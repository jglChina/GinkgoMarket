<template>
  <div class="admin-layout">
    <el-container class="admin-container">
      <!-- 左侧菜单 -->
      <el-aside width="200px" class="aside">
        <div class="aside-title">管理后台</div>
        <el-menu :default-active="route.path" router
                 background-color="transparent" text-color="#d7eadf" active-text-color="#FFD166">
          <el-menu-item index="/admin/dashboard">
            <el-icon><DataAnalysis /></el-icon>
            <span>数据看板</span>
          </el-menu-item>
          <el-menu-item index="/admin/products">
            <el-icon><Goods /></el-icon>
            <span>商品审核</span>
          </el-menu-item>
          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/orders">
            <el-icon><List /></el-icon>
            <span>订单查询</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <el-container>
        <!-- 顶部面包屑栏 -->
        <el-header class="admin-header">
          <span class="crumb">{{ route.meta.title || '管理后台' }}</span>
          <el-button link type="primary" @click="router.push('/')">返回前台</el-button>
        </el-header>

        <!-- 子页面出口 -->
        <el-main class="admin-main">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
</script>

<style scoped>
/* 后台固定铺满视口剩余高度：侧栏和内容各自内部滚动，避免被顶部导航遮挡 */
.admin-container {
  height: calc(100vh - 72px);
  overflow: hidden;
}
/* 左侧菜单：墨绿渐变侧栏 */
.aside {
  background: linear-gradient(180deg, #1a6a41 0%, #14532D 55%, #0e3f22 100%);
  box-shadow: 4px 0 18px rgba(20, 83, 45, 0.15);
  overflow-y: auto;
}
.aside-title {
  height: 56px;
  line-height: 56px;
  text-align: center;
  color: #fff;
  font-weight: 700;
  letter-spacing: 2px;
  background: linear-gradient(90deg, rgba(245, 184, 46, 0.22), rgba(245, 184, 46, 0.05));
  border-bottom: 1px solid rgba(255, 255, 255, 0.12);
}
.aside :deep(.el-menu) {
  border-right: none;
  padding: 8px 0;
}
.aside :deep(.el-menu-item) {
  border-radius: 8px;
  margin: 4px 8px;
  transition: background 0.25s ease, color 0.25s ease, transform 0.2s ease;
}
.aside :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.1) !important;
  transform: translateX(3px);
}
.aside :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(245, 184, 46, 0.28), rgba(245, 184, 46, 0.04)) !important;
  box-shadow: inset 3px 0 0 #F5B82E;
  font-weight: 600;
}
/* 管理端顶部栏：位于内容区顶部，不再 sticky 到全局顶部下面（避免被顶部导航遮挡） */
.admin-header {
  position: relative;
  z-index: 10;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(20, 83, 45, 0.08);
  box-shadow: 0 2px 12px rgba(20, 83, 45, 0.06);
  height: 52px;
  padding: 0 20px;
}
.crumb {
  font-size: 16px;
  font-weight: 700;
  background: linear-gradient(90deg, #14532D 0%, #B8860B 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  color: #14532D;
}
.admin-main {
  flex: 1;
  overflow-y: auto;
  background: transparent;
  padding: 20px;
}
</style>
