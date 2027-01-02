import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import { resolve } from 'node:path';

export default defineConfig({
  plugins: [react()],
  root: resolve('admin'),
  build: {
    outDir: resolve('../admin-portal/src/main/resources/static'),
    emptyOutDir: true,
    rollupOptions: { input: resolve('admin/index.html') }
  }
});
