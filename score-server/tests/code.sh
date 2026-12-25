# shellcheck shell=bash
# What the code must not contain. Sourced by ../test.sh.

echo '# the code'
check 'locks each request into its folder' 'outside closed' "$(grep -o 'outside .*' "$work/log" | sort -u)"
check 'holds no private key' '' "$(grep -rl 'PRIVATE KEY' --include='*.php' --include='*.pem' --include='*.json' "$source_folder" "$app" || true)"
cd "$source_folder"
# all PHP that is on the server; the checker and the tests are not
served=(public src config.example.php)
check 'turns no data into commands and asks no other server' '' \
  "$(grep -rnE 'unserialize|eval|exec|system|passthru|popen|proc_open|assert|curl_|fsockopen' \
    --include='*.php' "${served[@]}" || true)"
check 'includes no file named by a variable' '' \
  "$(grep -rnE '^[^/*]*\b(include|require)(_once)?\b[^;]*\$' --include='*.php' "${served[@]}" || true)"
check 'takes the address of a sender from the connection alone, in one place' 'src/Sender.php' \
  "$(grep -rlE 'REMOTE_ADDR' --include='*.php' "${served[@]}" || true)"
check 'believes no header about the address' '' \
  "$(grep -rnE 'HTTP_X_FORWARDED|HTTP_FORWARDED|HTTP_X_REAL|CLIENT_IP|getallheaders' --include='*.php' "${served[@]}" || true)"
check 'gives each request 10 seconds of computing' 'time limit 10' "$(grep -o 'time limit .*' "$work/log" | sort -u)"
check 'lets PHP read no body before the script' 'enable_post_data_reading = Off' \
  "$(grep '^enable' public/.user.ini 2>&1 || true)"
check 'narrows open_basedir before anything else' '' \
  "$(for script in public/*.php; do
    first=$(grep -vE '^(<\?php|//|declare\(|use |$)' "$script" | head -n 1)
    [ "$first" = "ini_set('open_basedir', dirname(__DIR__));" ] || echo "$script"
  done)"
