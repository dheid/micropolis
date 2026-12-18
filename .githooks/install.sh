#!/usr/bin/env bash
# Installs the Git hooks of .githooks into the hooks folder that all worktrees of this clone share. Each
# installed hook only calls the script of the checkout it runs in, so every branch uses its own version and
# a branch without the script pushes unchecked. Leaves core.hooksPath alone, so local hooks keep working.
set -euo pipefail

hooks="$(git rev-parse --git-common-dir)/hooks"
mkdir -p "$hooks"
for script in "$(dirname "$0")"/*; do
  name=$(basename "$script")
  [[ "$name" == install.sh ]] && continue
  if [[ -e "$hooks/$name" ]] && ! grep -q 'installed by .githooks/install.sh' "$hooks/$name"; then
    echo "Skipped $name: $hooks/$name exists and was not installed by this script." >&2
    continue
  fi
  cat > "$hooks/$name" <<HOOK
#!/bin/sh
# installed by .githooks/install.sh
script="\$(git rev-parse --show-toplevel)/.githooks/$name"
[ -x "\$script" ] || exit 0
exec "\$script" "\$@"
HOOK
  chmod +x "$hooks/$name"
  echo "Installed $name."
done
