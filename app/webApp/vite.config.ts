import { readFileSync } from 'node:fs';
import { createRequire } from 'node:module';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { defineConfig } from 'vite';
import type { Plugin } from 'vite';
import react from '@vitejs/plugin-react';

/**
 * El modelo de Basic Pitch (model.json + su .bin) viene en el paquete npm. Lo servimos en `basic-pitch/` en
 * desarrollo y lo copiamos al build, para no tener que guardar una copia en el repo.
 */
function basicPitchModel(): Plugin {
  const require = createRequire(import.meta.url);
  const modelDir = join(dirname(require.resolve('@spotify/basic-pitch/package.json')), 'model');
  const files = ['model.json', 'group1-shard1of1.bin'];
  return {
    name: 'basic-pitch-model',
    configureServer(server) {
      server.middlewares.use((req, res, next) => {
        const file = files.find((f) => req.url?.endsWith(`/basic-pitch/${f}`));
        if (!file) return next();
        res.setHeader('Content-Type', file.endsWith('.json') ? 'application/json' : 'application/octet-stream');
        res.end(readFileSync(join(modelDir, file)));
      });
    },
    generateBundle() {
      for (const file of files) {
        this.emitFile({ type: 'asset', fileName: `basic-pitch/${file}`, source: readFileSync(join(modelDir, file)) });
      }
    },
  };
}

export default defineConfig({
  root: '.',
  // Ktor sirve el build en /game
  base: '/game/',
  plugins: [react(), basicPitchModel()],
  build: {
    outDir: 'dist',
    emptyOutDir: true,
    rollupOptions: {
      // Dos páginas: el juego (index.html) y Tarareo (tarareo.html → /game/tarareo.html)
      input: {
        main: fileURLToPath(new URL('./index.html', import.meta.url)),
        tarareo: fileURLToPath(new URL('./tarareo.html', import.meta.url)),
      },
    },
  },
  // En desarrollo, Vite en 5173 y las llamadas a /api van al Ktor de 8080
  server: {
    port: 5173,
    proxy: { '/api': 'http://localhost:8080' },
  },
});
