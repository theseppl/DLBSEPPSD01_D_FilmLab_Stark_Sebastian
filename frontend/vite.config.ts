import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    // Im Entwicklungsmodus gehen Anfragen an /api an das Backend auf Port 8080.
    // So braucht der Browser keine zweite Adresse und es gibt keine CORS-Probleme.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
  test: {
    // jsdom simuliert einen Browser, damit Komponenten im Test angezeigt werden können.
    environment: 'jsdom',
    // Diese Datei läuft vor den Tests und richtet die Hilfsfunktionen ein.
    setupFiles: './src/test/setup.ts',
  },
})
