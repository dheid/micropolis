// The one place that names the address and the repository of the site.
// The address is the maintainer's decision (issue #4). Note: section 4 of the Micropolis Public Name
// License does not allow the name in domain names; see website/DESIGN.md.
// The environment variable SITE_URL (workflow input of website.yml) shows the site at another address, for example
// https://dheid.github.io/micropolis/ before the custom domain works; a path in it becomes the base of all links.
export const SITE_URL = process.env.SITE_URL || 'https://micropolis.daniel-heid.de';
export const SITE_ORIGIN = new URL(SITE_URL).origin;
const BASE_PATH = new URL(SITE_URL).pathname.replace(/\/+$/, '');

/** The absolute path of a page or file of the site (starting with a slash), including the base of the address. */
export function sitePath(path) {
  return `${BASE_PATH}${path}`;
}

export const REPOSITORY = 'dheid/micropolis';
export const REPOSITORY_URL = `https://github.com/${REPOSITORY}`;
export const OPERATOR_URL = 'https://www.daniel-heid.de';
