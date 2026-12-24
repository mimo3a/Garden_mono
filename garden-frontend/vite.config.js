import { defineConfig } from 'vitest/config'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8083',
        changeOrigin: true,
      }
    }
  },
  test: {
    // Not UTC on purpose: timestamps must not depend on the computer's time zone.
    env: { TZ: 'Europe/Vienna' },
  },
})
