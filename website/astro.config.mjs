import sitemap from '@astrojs/sitemap';
import { defineConfig } from 'astro/config';
import { SITE_ORIGIN, sitePath } from './site.config.mjs';

export default defineConfig({
  site: SITE_ORIGIN,
  base: sitePath('/'),
  trailingSlash: 'always',
  build: { format: 'directory', inlineStylesheets: 'auto' },
  devToolbar: { enabled: false },
  integrations: [sitemap()],
  // The manual shows the icons of the game, which live in the Maven modules next to the site.
  vite: { server: { fs: { allow: ['..'] } } },
});
