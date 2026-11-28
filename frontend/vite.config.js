import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    // Fail loudly instead of silently sliding to 5174 -- the API's CORS rule
    // names this exact port.
    strictPort: true,
  },
})
