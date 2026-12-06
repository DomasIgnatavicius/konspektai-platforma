import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Kūrimo režime (npm run dev) API ir WebSocket užklausos nukreipiamos į conspect-sharing-be (8080).
// Gamybinis rinkinys sukompiliuojamas į dist/ ir diegiamas atskirai nuo serverinės dalies
// (statinis serveris, kuris /api ir /ws nukreipia į conspect-sharing-be).
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
      '/ws': { target: 'ws://localhost:8080', ws: true },
    },
  },
  build: {
    outDir: 'dist',
    emptyOutDir: true,
    chunkSizeWarningLimit: 1500,
  },
});
