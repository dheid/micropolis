import sitemap from '@astrojs/sitemap';
import { defineConfig } from 'astro/config';
import { SITE_ORIGIN, sitePath } from './site.config.mjs';

export default defineConfig({
  site: SITE_ORIGIN,
  base: sitePath('/'),
  trailingSlash: 'always',
  build: { format: 'directory', inlineStylesheets: 'auto' },
  devToolbar: { enabled: false },
  // Astro 7 defaults to JSX whitespace rules ('jsx'), which drop the line break between text and a link
  // on the next line and glue the words together; true compresses without losing a visible space.
  compressHTML: true,
  integrations: [sitemap()],
  // The manual shows the icons of the game, which live in the Gradle modules next to the site.
  vite: { server: { fs: { allow: ['..'] } } },
});
