import process from 'node:process'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// 브라우저가 같은 출처로 API를 호출하므로 Spring 세션 쿠키를 그대로 사용합니다.
const proxy = { '/api': process.env.SPRING_API_TARGET || 'http://localhost:8080' }

export default defineConfig({
  plugins: [react()],
  cacheDir: 'node_modules/.cache/devdictionary-vite',
  server: { host: 'localhost', port: 3000, strictPort: true, proxy },
  preview: { host: 'localhost', port: 3000, strictPort: true, proxy },
})
