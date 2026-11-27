import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// The dev/preview server proxies /api to the backend so the browser
// never has to deal with CORS during local development.
// In Docker Compose, API_PROXY_TARGET points at the backend service.
const proxyTarget = process.env.API_PROXY_TARGET ?? 'http://localhost:8080';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': { target: proxyTarget, changeOrigin: true },
    },
  },
  preview: {
    port: 5173,
    proxy: {
      '/api': { target: proxyTarget, changeOrigin: true },
    },
  },
});
