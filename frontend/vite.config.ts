import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
    plugins: [vue()],
    server: {
        port: 5173,
        proxy: {
            '/otlp': {
                target: 'http://otel-collector:4318',
                changeOrigin: false,
                secure: false,
                rewrite: (path) => path.replace(/^\/otlp/, '')
            }
        }
    }
})
