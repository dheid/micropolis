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
});
