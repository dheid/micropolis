# shellcheck shell=bash
# What the code must not contain. Sourced by ../test.sh.

echo '# the code'
check 'locks each request into its folder' 'outside closed' "$(grep -o 'outside .*' "$work/log" | sort -u)"
check 'holds no private key' '' "$(grep -rl 'PRIVATE KEY' --include='*.php' --include='*.pem' --include='*.json' "$source_folder" "$app" || true)"
cd "$source_folder"
check 'turns no data into commands and asks no other server' '' \
  "$(grep -rnE 'unserialize|eval|exec|system|passthru|popen|proc_open|assert|curl_|fsockopen' \
    --include='*.php' . || true)"
check 'includes no file named by a variable' '' \
  "$(grep -rnE '^[^/*]*\b(include|require)(_once)?\b[^;]*\$' --include='*.php' . || true)"
check 'reads no address of a sender' '' \
  "$(grep -rnE 'REMOTE_ADDR|FORWARDED|CLIENT_IP' --include='*.php' . || true)"
check 'narrows open_basedir before anything else' '' \
  "$(for script in public/*.php; do
    first=$(grep -vE '^(<\?php|//|declare\(|use |$)' "$script" | head -n 1)
    [ "$first" = "ini_set('open_basedir', dirname(__DIR__));" ] || echo "$script"
  done)"
