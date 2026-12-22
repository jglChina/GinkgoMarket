<template>
  <div class="auth-page">
    <el-card class="auth-card">
      <h2 class="title">登录</h2>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="0">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码"
                    prefix-icon="Lock" size="large" show-password @keyup.enter="handleLogin" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" style="width: 100%" :loading="loading" @click="handleLogin">
            登录
          </el-button>
        </el-form-item>
      </el-form>
      <div class="footer">
        还没有账号？<router-link to="/register">去注册</router-link>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

// 表单校验规则（和后端 LoginDTO 的约束保持一致）
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  // 1. 前端表单校验，不通过就不发请求
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    // 2. 调登录接口，响应拦截器已经返回了 data 部分（LoginVO）
    const data = await request.post('/auth/login', form)
    // 3. 保存 token + 用户信息（Pinia + localStorage）
    userStore.setLogin(data)
    ElMessage.success('登录成功')
    // 4. 有 redirect 就跳回原来想去的页面，否则回首页
    router.push(route.query.redirect || '/')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: flex-start;
  padding: 70px 16px 40px;
  min-height: 60vh;
  overflow: hidden;
}
/* 页面背景：漂浮的银杏金 / 墨绿光斑 */
.auth-page::before,
.auth-page::after {
  content: '';
  position: absolute;
  border-radius: 50%;
  filter: blur(10px);
  z-index: 0;
  pointer-events: none;
  animation: floatBlob 7s ease-in-out infinite alternate;
}
.auth-page::before {
  width: 320px;
  height: 320px;
  top: -80px;
  left: -60px;
  background: radial-gradient(circle at 30% 30%, rgba(245, 184, 46, 0.35), rgba(245, 184, 46, 0));
}
.auth-page::after {
  width: 380px;
  height: 380px;
  right: -100px;
  bottom: -120px;
  background: radial-gradient(circle at 60% 40%, rgba(20, 83, 45, 0.22), rgba(20, 83, 45, 0));
  animation-delay: -3s;
}
@keyframes floatBlob {
  from {
    transform: translate(0, 0) scale(1);
  }
  to {
    transform: translate(24px, -18px) scale(1.08);
  }
}
.auth-card {
  position: relative;
  z-index: 1;
  width: 380px;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 18px 46px rgba(20, 83, 45, 0.14) !important;
  animation: authIn 0.5s cubic-bezier(0.22, 0.8, 0.3, 1) backwards;
}
.auth-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 5px;
  background: linear-gradient(90deg, #14532D, #F5B82E, #B8860B);
}
@keyframes authIn {
  from {
    opacity: 0;
    transform: translateY(24px) scale(0.98);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}
.title {
  text-align: center;
  margin-bottom: 24px;
  font-size: 24px;
  font-weight: 800;
  background: linear-gradient(90deg, #14532D 0%, #B8860B 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  color: #14532D;
}
.footer {
  text-align: center;
  color: #909399;
  font-size: 14px;
}
.footer a {
  color: #14532D;
  font-weight: 600;
  text-decoration: none;
}
.footer a:hover {
  color: #B8860B;
  text-decoration: underline;
}
</style>
