import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import { resolve } from 'node:path';

export default defineConfig(({ command }) => ({
  plugins: [react()],
  // Keep the frontend project as the Vite root so the user page can import
  // its shared source tree from ../src during local preview.
  // Production uses the page directory as its root so Spring Boot serves the
  // built customer portal at / instead of /user/.
  root: command === 'serve' ? resolve('.') : resolve('user'),
  build: {
    outDir: resolve('../user-portal/src/main/resources/static'),
    emptyOutDir: true,
    rollupOptions: { input: resolve('user/index.html') }
  }
}));
