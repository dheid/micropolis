# shellcheck shell=bash
# public/.htaccess against Apache, which PHP's own web server does not read. Sourced by ../test.sh, which
# runs test_apache beside the other parts; it needs docker and pulls one image. With SCORE_LOAD=1 it ends
# with the load test of README.md.

apache_image=php:8.5-apache@sha256:482f5e761acf3dae9115046094165205ec33f6492de9d0f1fc714a634f2b2d5e
apache_name=score-server-test-$$

stop_apache() {
  if command -v docker >/dev/null 2>&1; then docker rm -f "$apache_name" >/dev/null 2>&1 || true; fi
}

test_apache() { # fails with the number of failed checks
  echo '# Apache'
  if ! docker info >/dev/null 2>&1; then
    echo 'SKIPPED  the checks against Apache: docker is missing or does not answer'
    if [ "${CI:-}" = true ]; then
      echo 'FAIL  CI must not skip them'
      return 1
    fi
    return 0
  fi
  failures=0
  local stage=$work/stage status base name method path time
  mkdir -p "$stage/state" "$stage/html/lists/a/x.php"
  cp -r "$source_folder/src" "$stage/"
  cp -r "$source_folder/public/." "$stage/html/"
  cp "$app/scores-public.pem" "$stage/"
  printf '<?php\n\nreturn [];\n' >"$stage/config.php"
  echo '{"content":"list"}' >"$stage/html/lists/a/summary.json"
  # put there by hand, as nothing of the server could
  for name in y.php x.php.json x.phtml .hidden.json summary.json.bak x.php/summary.json; do
    echo '<?php echo "executed " . (6 * 7);' >"$stage/html/lists/a/$name"
  done
  echo '<?php echo "executed";' >"$stage/html/config.php"
  # notes every script that PHP starts
  cat >"$stage/started.php" <<'PHP'
<?php file_put_contents("/tmp/started", $_SERVER["SCRIPT_NAME"] . "\n", FILE_APPEND);
PHP
  printf 'auto_prepend_file=/var/www/started.php\npost_max_size=8M\n' >"$stage/test.ini"

  prepare_sites

  docker create --name "$apache_name" -p 127.0.0.1::80 -p 127.0.0.1::443 -p 127.0.0.1::8443 "$apache_image" sh -c \
    'cp /var/www/test.ini /usr/local/etc/php/conf.d/ && chown -R www-data: /var/www &&
      a2enmod rewrite headers ssl >/dev/null && cp /var/www/sites.conf /etc/apache2/sites-enabled/zz-sites.conf &&
      exec apache2-foreground' >/dev/null
  # through a pipe, as docker may see other folders than this shell
  tar -C "$stage" -cf - . | docker cp - "$apache_name:/var/www"
  docker start "$apache_name" >/dev/null
  address() { docker port "$apache_name" "$1/tcp" | head -n 1; }
  base="http://$(address 80)"
  curl -s -o /dev/null --retry 30 --retry-all-errors --retry-delay 1 "$base/lists/a/summary.json"

  of() { curl -s -o "$work/apache.answer" -w '%{http_code}' --path-as-is "$@"; }
  # as the user of Apache: a file of root is closed to PHP, except with a Docker that has no umask
  started() { docker exec -u www-data "$apache_name" sh -c 'umask 077; cat /tmp/started 2>/dev/null; : >/tmp/started' | xargs; }
  refused() { # <what> <status> <curl arguments...>
    local what=$1 expected=$2
    shift 2
    check "Apache refuses $what" "$expected" "$(of "$@")"
  }

  started >/dev/null
  refused 'a POST without the header' 403 -d 'a=b' "$base/submit.php"
  refused 'a removal without the header' 403 -d 'a=b' "$base/delete.php"
  refused 'a change without a signature' 403 -d '{}' "$base/store.php"
  refused 'a backup without a signature' 403 -d 'x' "$base/backup.php"
  head -c 1500001 /dev/zero | tr '\0' a >"$work/large"
  refused 'a run that is too large' 413 -H 'X-Micropolis-Score: 1' --data-binary "@$work/large" "$base/submit.php"
  refused 'a run without length that is too large' 413 -H 'X-Micropolis-Score: 1' -H 'Transfer-Encoding: chunked' \
    --data-binary "@$work/large" "$base/submit.php"
  head -c 2049 "$work/large" >"$work/small"
  refused 'a removal that is too large' 413 -H 'X-Micropolis-Score: 1' --data-binary "@$work/small" "$base/delete.php"
  head -c 6000001 /dev/zero | tr '\0' a >"$work/large"
  refused 'a change that is too large' 413 -H 'X-Scores-Signature: AAAA' --data-binary "@$work/large" "$base/store.php"
  refused 'a backup that is too large' 413 -H 'X-Scores-Signature: AAAA' --data-binary "@$work/large" "$base/backup.php"
  for method in PUT DELETE PATCH OPTIONS PROPFIND; do
    refused "$method" 405 -X "$method" "$base/submit.php"
  done
  refused 'PUT to a list' 405 -X PUT -d x "$base/lists/a/summary.json"
  refused 'a POST to a list' 405 -X POST -H 'X-Micropolis-Score: 1' "$base/lists/a/summary.json"
  for path in state/ state/limits.json state/entries.gpg src/ src/State.php config.php scores-public.pem '' index.php \
    submit.php/x work.php.bak .user.ini nothing 'lists/../config.php' lists/ lists/a/ lists/a/y.php \
    lists/a/x.php.json lists/a/x.phtml lists/a/.hidden.json lists/a/summary.json.bak lists/a/x.php/summary.json; do
    refused "/$path" 404 "$base/$path"
    check "and shows nothing of /$path" no "$(grep -qE 'executed|\?php' "$work/apache.answer" && echo yes || echo no)"
  done
  status=$(of "$base/.htaccess")
  check 'Apache refuses /.htaccess' yes "$(case $status in 403 | 404) echo yes ;; *) echo "$status" ;; esac)"
  check 'starts no script for what it refuses' '' "$(started)"

  check 'Apache gives out a list' 200 "$(of -D "$work/headers" "$base/lists/a/summary.json")"
  check 'as it is' '{"content":"list"}' "$(cat "$work/apache.answer")"
  check 'which may be kept for 5 minutes and is not guessed at' \
    'Cache-Control: public, max-age=300 X-Content-Type-Options: nosniff' \
    "$(grep -iE '^(cache-control|x-content-type-options):' "$work/headers" | tr -d '\r' | sort | xargs)"
  check 'and its header alone' 200 "$(of -I "$base/lists/a/summary.json")"
  check 'starts no script for a list' '' "$(started)"
  check 'asks no browser to remember HTTPS when it came without' '' "$(grep -i '^strict' "$work/headers" || true)"

  check 'Apache passes a run on' 204 "$(of -H 'X-Micropolis-Score: 1' -d "$(body)" "$base/submit.php")"
  check 'and a removal' 204 "$(of -H 'X-Micropolis-Score: 1' -d "id=$id&secret=$secret" "$base/delete.php")"
  time=$(now)
  check 'and a request of the checker' 200 "$(of -H "X-Scores-Time: $time" \
    -H "X-Scores-Signature: $(signature "$work/checker.key" GET work.php "$time" /dev/null)" "$base/work.php")"
  printf '%s' '{"files":[],"remove":[],"done":{"runs":[],"removals":[]}}' >"$work/apache.change"
  time=$(now)
  check 'and its change' 204 "$(of -H "X-Scores-Time: $time" -H 'Content-Type: application/json' \
    -H "X-Scores-Signature: $(signature "$work/checker.key" POST store.php "$time" "$work/apache.change")" \
    --data-binary "@$work/apache.change" "$base/store.php")"
  time=$(now)
  check 'and its backup' 204 "$(of -H "X-Scores-Time: $time" -H 'Content-Type: application/octet-stream' \
    -H "X-Scores-Signature: $(signature "$work/checker.key" POST backup.php "$time" "$work/apache.change")" \
    --data-binary "@$work/apache.change" "$base/backup.php")"
  check 'runs these scripts' '/submit.php /delete.php /work.php /store.php /backup.php' "$(started)"

  check_sites "$(address 80)" "$(address 443)" "$(address 8443)"
  check_daily "$(address 80)" "$(address 443)"
  if [ "${SCORE_LOAD:-}" = 1 ]; then load_test "$base"; fi
  stop_apache
  return "$failures"
}

# 2,000 junk requests with 50 at a time, against the container only; meanwhile the time of a list
load_test() { # <address of the container>
  local base=$1 from millis slowest=0 count=0 one junk=()
  echo '# load'
  many() { # <name> <at once> <curl arguments...>: prints each status into the file of this name
    local name=$1 at_once=$2
    shift 2
    curl -s --parallel --parallel-max "$at_once" -o /dev/null -w '%{http_code}\n' "$@" >"$work/load.$name" 2>/dev/null
  }
  # a new container starts with 5 processes and needs seconds to start the others; a web server that
  # is in use has them, so a first burst that starts no script makes them
  from=$(now)
  many warm 50 "$base/nothing?[1-2000]"
  echo "first burst into the new server: $(($(now) - from)) ms"
  rm -f "${work:?}"/load.*
  from=$(now)
  many bare 20 -d 'a=b' "$base/submit.php?[1-700]" &
  junk+=("$!")
  many fields 20 -H 'X-Micropolis-Score: 1' -d 'protocol=1&moves=junk' "$base/submit.php?[1-900]" &
  junk+=("$!")
  many checker 10 "$base/work.php?[1-400]" &
  junk+=("$!")
  while [ "$count" -eq 0 ] || kill -0 "${junk[@]}" 2>/dev/null; do
    one=$(curl -s -o /dev/null -w '%{time_total}' "$base/lists/a/summary.json")
    one=$(awk -v s="$one" 'BEGIN { printf "%d", s * 1000 }')
    [ "$one" -le "$slowest" ] || slowest=$one
    count=$((count + 1))
  done
  wait "${junk[@]}" || true
  millis=$(($(now) - from))
  echo "junk: $(cat "$work"/load.* | sort | uniq -c | xargs) (count status) in $millis ms"
  echo "a list meanwhile: asked $count times, slowest $slowest ms"
  check 'answers all junk' 2000 "$(cat "$work"/load.* | wc -l | tr -d ' ')"
  check 'answers a list within a second meanwhile' yes "$([ "$slowest" -lt 1000 ] && echo yes || echo no)"
}
