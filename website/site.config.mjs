// The one place that names the address and the repository of the site.
// The address is the maintainer's decision (issue #4). Note: section 4 of the Micropolis Public Name
// License does not allow the name in domain names; see website/DESIGN.md.
export const SITE_URL = 'https://micropolis.daniel-heid.de';
export const SITE_ORIGIN = new URL(SITE_URL).origin;
const BASE_PATH = new URL(SITE_URL).pathname.replace(/\/+$/, '');

/** The absolute path of a page or file of the site (starting with a slash), including the base of the address. */
export function sitePath(path) {
  return `${BASE_PATH}${path}`;
}

export const REPOSITORY = 'dheid/micropolis';
export const REPOSITORY_URL = `https://github.com/${REPOSITORY}`;
/** The trailer on YouTube. The pages only link to it, because an embedded player would contact YouTube (privacy page). */
export const TRAILER_ID = 'RXcokwQtdDw';
export const TRAILER_URL = `https://youtu.be/${TRAILER_ID}`;
export const OPERATOR_URL = 'https://www.daniel-heid.de';
