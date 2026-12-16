import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
const repositoryName = process.env.GITHUB_REPOSITORY?.split('/').pop()
const productionBase = repositoryName ? `/${repositoryName}/` : '/'

export default defineConfig({
  base: process.env.VITE_BASE_PATH || (process.env.NODE_ENV === 'production' ? productionBase : '/'),
  server: {
    allowedHosts: [
      'listed-cast-rolls-snake.trycloudflare.com',
      'enable-effects-leasing-sleeve.trycloudflare.com',
    ],
    proxy: {
      '/api': { target: 'http://127.0.0.1:4000', changeOrigin: true },
      '/minio': {
        target: 'http://127.0.0.1:9000',
        changeOrigin: true,
        rewrite: path => path.replace(/^\/minio/, ''),
      },
    },
  },
  plugins: [react()],
})
