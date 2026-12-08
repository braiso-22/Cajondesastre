import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  root: '.',
  // Ktor sirve el build en /game
  base: '/game/',
  plugins: [react()],
  build: {
    outDir: 'dist',
    emptyOutDir: true,
  },
  // En desarrollo, Vite en 5173 y las llamadas a /api van al Ktor de 8080
  server: {
    port: 5173,
    proxy: { '/api': 'http://localhost:8080' },
  },
});
