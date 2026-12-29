import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import { resolve } from 'node:path';

export default defineConfig({
  plugins: [react()],
  root: resolve('user'),
  build: {
    outDir: resolve('../user-portal/src/main/resources/static'),
    emptyOutDir: true,
    rollupOptions: { input: resolve('user/index.html') }
  }
});
