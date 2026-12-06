import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// 使用相对 base，仓库 Pages 的 /<repo>/ 子路径与本地 dev 都能直接工作
export default defineConfig({
  base: './',
  plugins: [react()],
  server: {
    host: true,
    port: 5173,
  },
})
