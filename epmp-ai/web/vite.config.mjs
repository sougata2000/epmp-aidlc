import { defineConfig } from 'vite';

export default defineConfig({
  esbuild: { jsx: 'automatic' },
  build: {
    manifest: true,
    outDir: 'dist/client',
    rollupOptions: { input: 'src/entry-client.tsx' },
  },
});
