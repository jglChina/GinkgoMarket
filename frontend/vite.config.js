import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      // 用 @ 代表 src 目录，import 时写 '@/utils/request' 更清晰
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    port: 5173,
    proxy: {
      // 把 /api 开头的请求转发给后端 8080 端口
      // 浏览器看到的还是 5173 同源请求 → 不会触发跨域问题
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      // 商品图片也走代理，模板里直接写 src="/upload/xxx.png" 就能显示
      '/upload': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
