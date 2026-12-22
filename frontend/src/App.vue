<template>
  <el-container style="min-height: 100vh">
    <el-header class="app-header">
      <router-link to="/" class="logo">
        <img :src="logoUrl" alt="成电银杏市场" class="logo-img" />
      </router-link>

      <div class="user-area">
        <!-- 首页入口：任何页面都能一键回到商品首页 -->
        <el-button link type="primary" @click="router.push('/')">首页</el-button>

        <!-- 已登录：导航 + 头像（可换头像） + 主页入口 + 退出按钮 -->
        <template v-if="userStore.isLogin">
          <el-button link type="primary" @click="router.push('/publish')">发布商品</el-button>
          <el-button link type="primary" @click="router.push('/my-products')">我的商品</el-button>
          <el-button link type="primary" @click="router.push('/orders')">我的订单</el-button>
          <el-button link type="primary" @click="router.push('/favorites')">我的收藏</el-button>
          <el-button link type="primary" @click="router.push('/messages')">我的消息</el-button>
          <el-button v-if="userStore.isAdmin" link type="warning" @click="router.push('/admin')">管理后台</el-button>

          <!-- 头像：点击直接打开更换头像弹窗 -->
          <span class="avatar-trigger" title="点击更换头像" @click="avatarDialogVisible = true">
            <el-avatar :size="34" :src="userStore.userInfo?.avatar" class="nav-avatar">
              {{ avatarText }}
            </el-avatar>
          </span>

          <span class="nickname" @click="goMyHome">
            {{ userStore.userInfo?.nickname || userStore.userInfo?.username }}
          </span>
          <el-button link type="danger" @click="handleLogout">退出登录</el-button>
        </template>

        <!-- 未登录：显示登录 / 注册入口 -->
        <template v-else>
          <el-button link type="primary" @click="router.push('/login')">登录</el-button>
          <el-button link type="primary" @click="router.push('/register')">注册</el-button>
        </template>
      </div>
    </el-header>

    <!-- 管理后台自身有侧栏+顶栏布局，外层不再留默认内边距，避免高度溢出/顶部被遮挡 -->
    <el-main :class="{ 'admin-route-main': route.path.startsWith('/admin') }">
      <router-view />
    </el-main>

    <!-- 更换头像弹窗 -->
    <el-dialog v-model="avatarDialogVisible" title="更换头像" width="380px">
      <div class="avatar-dialog">
        <el-avatar :size="110" :src="userStore.userInfo?.avatar" class="avatar-preview">
          {{ avatarText }}
        </el-avatar>

        <el-upload
          :show-file-list="false"
          :http-request="handleAvatarUpload"
          :before-upload="beforeAvatarUpload"
          accept="image/*"
        >
          <el-button type="primary" :loading="avatarUploading">选择图片上传</el-button>
        </el-upload>

        <div class="avatar-tip">支持 jpg / jpeg / png / gif / webp，单张不超过 5MB</div>
      </div>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'
// 横版品牌 Logo（方案 D），Vite 会把 SVG 作为资源地址导入
import logoUrl from '@/assets/logo-horizontal.svg'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 头像无图时的兜底：昵称首字
const avatarText = computed(() => {
  const name = userStore.userInfo?.nickname || userStore.userInfo?.username || '我'
  return name[0]
})

// 跳转“我的主页”（卖家公开主页：信用分、在售商品、收到的评价）
const goMyHome = () => {
  const id = userStore.userInfo?.id
  if (id) router.push(`/seller/${id}`)
}

const avatarDialogVisible = ref(false)
const avatarUploading = ref(false)

// 上传前校验：类型 + 大小
const beforeAvatarUpload = file => {
  if (!file.type.startsWith('image/')) {
    ElMessage.warning('只能上传图片文件')
    return false
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('图片不能超过 5MB')
    return false
  }
  return true
}

// 自定义上传：先传图片拿到 /upload/xxx，再保存为当前用户头像
const handleAvatarUpload = async ({ file }) => {
  const formData = new FormData()
  formData.append('file', file)
  avatarUploading.value = true
  try {
    // 1. 上传图片接口返回图片路径
    const url = await request.post('/file/upload', formData)
    // 2. 保存为当前用户头像
    await request.post('/user/avatar', { avatar: url })
    // 3. 更新 Pinia + localStorage，导航栏头像立即刷新
    userStore.setAvatar(url)
    ElMessage.success('头像已更新')
    avatarDialogVisible.value = false
  } finally {
    avatarUploading.value = false
  }
}

// 退出登录：清空 Pinia 和 localStorage 里的登录状态，回首页
const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/')
}
</script>

<style>
body {
  margin: 0;
  background: linear-gradient(180deg, #f1faf5 0%, #f5f7fa 360px) fixed;
}
/* 顶部栏：吸顶 + 毛玻璃 + 柔和阴影 */
.app-header {
  position: sticky;
  top: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid rgba(20, 83, 45, 0.08);
  box-shadow: 0 4px 18px rgba(20, 83, 45, 0.06);
  height: 72px;
}
.logo {
  display: flex;
  align-items: center;
  text-decoration: none;
  transition: transform 0.25s ease, opacity 0.25s ease;
}
.logo:hover {
  transform: scale(1.03);
}
.logo-img {
  height: 64px;
  width: auto;
  display: block;
}
.user-area {
  display: flex;
  align-items: center;
  gap: 8px;
}
/* 管理后台页面：外层 main 去掉内边距并禁止外层滚动，由后台自己内部滚动 */
.admin-route-main {
  padding: 0 !important;
  overflow: hidden !important;
}
.avatar-trigger {
  display: inline-flex;
  align-items: center;
  cursor: pointer;
  outline: none;
}
/* 导航栏头像：金色描边 + 悬浮上浮 */
.nav-avatar {
  cursor: pointer;
  border: 2px solid #F5B82E;
  flex-shrink: 0;
  font-size: 14px;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}
.nav-avatar:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 10px rgba(245, 184, 46, 0.4);
}
.nickname {
  color: #606266;
  font-size: 14px;
  cursor: pointer;
  transition: color 0.2s;
}
.nickname:hover {
  color: #14532D;
}
/* 更换头像弹窗 */
.avatar-dialog {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 8px 0 4px;
}
.avatar-preview {
  border: 3px solid #F5B82E;
  box-shadow: 0 6px 18px rgba(245, 184, 46, 0.35);
  font-size: 36px;
}
.avatar-tip {
  color: #909399;
  font-size: 12px;
}
</style>
