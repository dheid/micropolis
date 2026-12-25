# shellcheck shell=bash
# check-installation.sh against the container of apache.sh, over HTTPS with a certificate authority made
# for the test: the server as it is, and copies of it with one hole each, all as named hosts of the one
# Apache. Sourced by ../test.sh; apache.sh calls both functions.

# the list the check asks for without --list
installed_list=lists/after-10-years/none/modern/medium/all/everyone/summary.json

certificate() { # <file name> <host name> <days>
  openssl req -newkey ec -pkeyopt ec_paramgen_curve:P-256 -nodes -keyout "$tls/$1.key" -subj "/CN=$2" \
    2>/dev/null |
    openssl x509 -req -CA "$tls/ca.pem" -CAkey "$tls/ca.key" -days "$3" -out "$tls/$1.pem" \
      -extfile <(printf 'subjectAltName=DNS:%s\nbasicConstraints=CA:FALSE\nextendedKeyUsage=serverAuth\n' "$2") \
      2>/dev/null
}

# site <hole> [<document root below its copy>]: a copy of the server as host <hole>.test
site() {
  local hole=$1 root=${2:-public} folder
  folder=$stage/sites/$hole
  mkdir -p "$folder/state" "$folder/public/${installed_list%/*}"
  cp -r "$source_folder/src" "$folder/"
  cp -r "$source_folder/public/." "$folder/public/"
  cp "$source_folder/config.example.php" "$app/scores-public.pem" "$folder/"
  cp "$app/scores-public-spare.pem" "$folder/"
  printf '<?php\n\nreturn [];\n' >"$folder/config.php"
  echo '{"day":[],"senders":[],"key":"k"}' >"$folder/state/limits.json"
  echo '{"content":"list"}' >"$folder/public/$installed_list"
  certificate "$hole" "$hole.test" 90
  virtual_host 80 "$hole" "Redirect permanent / https://$hole.test/" >>"$stage/sites.conf"
  virtual_host 443 "$hole" "DocumentRoot /var/www/sites/$hole/$root" "SSLEngine on" \
    "SSLCertificateFile /var/www/tls/$hole.pem" "SSLCertificateKeyFile /var/www/tls/$hole.key" >>"$stage/sites.conf"
}

virtual_host() { # <port> <hole> <lines...>
  local port=$1 hole=$2
  shift 2
  printf '<VirtualHost *:%s>\n  ServerName %s.test\n' "$port" "$hole"
  printf '  %s\n' "$@"
  printf '</VirtualHost>\n'
}

htaccess() { # <hole> <sed expression>: changes the .htaccess of one copy
  sed -i "$2" "$stage/sites/$1/public/.htaccess"
}

allow() { # <hole> <pattern>: lets Apache give out what matches, before the rules that refuse it
  htaccess "$1" "s#^RewriteEngine On#RewriteEngine On\\nRewriteRule $2 - [L]#"
}

# Writes certificates, copies and their virtual hosts into $stage.
prepare_sites() {
  tls=$stage/tls
  mkdir -p "$tls"
  openssl req -x509 -newkey ec -pkeyopt ec_paramgen_curve:P-256 -nodes -keyout "$tls/ca.key" -out "$tls/ca.pem" \
    -days 90 -subj '/CN=Test authority' -addext 'basicConstraints=critical,CA:TRUE' 2>/dev/null
  printf '<IfModule ssl_module>\n  SSLSessionCache none\n</IfModule>\n' >"$stage/sites.conf"

  site right
  site nolist
  rm -r "$stage/sites/nolist/public/lists"
  site closed
  : >"$stage/sites/closed/state/closed"

  site listing
  htaccess listing '1i Options +Indexes'
  allow listing '^lists/'
  site state
  cp -r "$stage/sites/state/state" "$stage/sites/state/public/"
  allow state '^state/'
  site sources
  cp -r "$stage/sites/sources/src" "$stage/sites/sources/public/"
  allow sources '^src/'
  site above .
  site version
  sed -i '/header_remove/d' "$stage/sites/version/src/Endpoint.php"
  site sniffing
  htaccess sniffing '/X-Content-Type-Options/d'
  site unprotected
  htaccess unprotected '/Strict-Transport-Security/d'
  site subdomains
  htaccess subdomains 's/max-age=86400/max-age=86400; includeSubDomains; preload/'
  site cookie
  htaccess cookie "\$a Header always set Set-Cookie \"visitor=1\""
  site stale
  htaccess stale '/Cache-Control/d'
  site headerless
  htaccess headerless '/X-Micropolis-Score/,+1d'
  sed -i "s/!== '1') {/=== 'never') {/" "$stage/sites/headerless/src/Form.php"
  site talkative
  sed -i "s/^ini_set('open_basedir'.*/&\\nini_set('display_errors', '1');\\ntrigger_error('broken', E_USER_WARNING);/" \
    "$stage/sites/talkative/public/run.php"
  site executing
  allow executing '^lists/'
  echo '<?php echo "executed " . (6 * 7);' >"$stage/sites/executing/public/lists/x.php"
  cp "$stage/sites/executing/public/lists/x.php" "$stage/sites/executing/public/lists/x.php.json"
  site plain
  sed -i "s#Redirect permanent / https://plain.test/#DocumentRoot /var/www/sites/plain/public#" "$stage/sites.conf"
  site expiring
  certificate expiring expiring.test 10
  site misnamed
  certificate misnamed other.test 90
  # its own port, as Apache takes the protocols of the first host of a port
  site oldtls
  {
    echo 'Listen 8443'
    virtual_host 8443 oldtls 'DocumentRoot /var/www/sites/oldtls/public' 'SSLEngine on' \
      'SSLProtocol +TLSv1.1 +TLSv1.2' 'SSLCipherSuite DEFAULT@SECLEVEL=0' \
      'SSLCertificateFile /var/www/tls/oldtls.pem' 'SSLCertificateKeyFile /var/www/tls/oldtls.key'
  } >>"$stage/sites.conf"
}

# run_check <name> <hole> [<options of the check>...]: keeps its output and exit status under <name>
run_check() {
  local name=$1 hole=$2 status=0
  shift 2
  bash "$source_folder/check-installation.sh" --ca-file "$tls/ca.pem" --http-at "$at_http" --https-at "$at_https" \
    "$@" "https://$hole.test" >"$work/check.$name" 2>&1 || status=$?
  echo "$status" >"$work/check.$name.status"
}

exits() { # <name> <status>
  [ "$2" = "$(cat "$work/check.$1.status")" ] || cat "$work/check.$1"
  check "the check of $1 exits with $2" "$2" "$(cat "$work/check.$1.status")"
}

# shown <name> <pattern>: whether the output has such a line; prints it all if not
shown() {
  if grep -qE "$2" "$work/check.$1"; then
    echo yes
  else
    cat "$work/check.$1" >&2
    echo no
  fi
}

names() { # <name> <what the finding says>
  check "the check of $1 names the hole: $2" yes "$(shown "$1" "^FINDING  .*($2)")"
}

says() { # <name> <pattern> [<text of the check>]
  check "the check of $1 ${3:-says: $2}" yes "$(shown "$1" "$2")"
}

# a program of the same name before the real one, which behaves differently
shim() { # <folder> <program> <lines of the script>
  mkdir -p "$work/$1"
  printf '#!/usr/bin/env bash\n%s\n' "$3" >"$work/$1/$2"
  chmod +x "$work/$1/$2"
}

check_sites() { # <address of port 80> <address of port 443> <address of port 8443>
  local at_http=$1 at_https=$2 at_old=$3 hole
  echo '# the check of an installation'
  local holes=(right nolist closed listing state sources above version sniffing unprotected subdomains cookie
    stale headerless talkative executing plain expiring misnamed)
  # as many at once as there are: each host has a state of its own
  for hole in "${holes[@]}"; do run_check "$hole" "$hole" & done
  run_check oldtls oldtls --https-at "$at_old" &
  run_check unreachable right --https-at 127.0.0.1:1 &
  run_check otherlist right --list status/nobody.json &
  # shellcheck disable=SC2016 # the lines of the shim expand when it runs
  shim cannot openssl 'case " $* " in *" -tls1"*) echo "no protocols available"; exit 1 ;; esac
exec '"$(command -v openssl)"' "$@"'
  PATH=$work/cannot:$PATH run_check notls oldtls --https-at "$at_old" &
  # shellcheck disable=SC2016
  shim late date 'if [ "$*" = +%s ]; then echo $(($('"$(command -v date)"' +%s) + 900)); else exec '"$(command -v date)"' "$@"; fi'
  PATH=$work/late:$PATH run_check clock right &
  wait

  exits right 0
  says right '^All right: ' 'sums up'
  check 'the check of a right server has no finding and skips nothing' '' "$(grep -E '^(FINDING|skipped)' "$work/check.right")"
  exits nolist 0
  says nolist '^skipped  .*no list' 'says that there is no list to look at'
  exits closed 0
  says closed '^skipped  submit.php answers 503, the server is closed' 'says that the server is closed'
  exits otherlist 0
  says otherlist '^skipped  .*lists/status/nobody.json'

  local expected=(
    'listing:lists the files of /lists/'
    'state:state/limits.json is answered'
    'sources:src/State.php is answered'
    'above:does not lead to the folder public'
    'version:version of PHP'
    'sniffing:nosniff'
    'unprotected:no Strict-Transport-Security'
    'subdomains:includeSubDomains'
    'cookie:sets a cookie'
    'stale:Cache-Control'
    'headerless:submit.php .*without its header'
    'talkative:text of an error'
    'executing:lists/x.php is answered'
    'plain:does not redirect'
    'expiring:certificate .*14 days'
    'misnamed:certificate .*not accepted'
    'oldtls:TLS 1.1'
    'clock:clock'
  )
  local one
  for one in "${expected[@]}"; do
    exits "${one%%:*}" 1
    names "${one%%:*}" "${one#*:}"
  done
  check 'the check reports all holes, not only the first' yes \
    "$([ "$(grep -c '^FINDING' "$work/check.above")" -ge 5 ] && echo yes || echo no)"
  check 'a client that cannot offer old TLS is no pass' yes \
    "$(grep -q '^skipped  .*TLS 1.1' "$work/check.notls" && echo yes || echo no)"
  exits unreachable 2
  says unreachable 'cannot be reached'

  local status
  for one in '' '--nonsense right.test' 'http://right.test' 'right.test other.test' '--list ../x right.test'; do
    status=0
    # shellcheck disable=SC2086 # the words are the arguments
    bash "$source_folder/check-installation.sh" $one >/dev/null 2>&1 || status=$?
    check "the check refuses the call '$one'" 2 "$status"
  done

  # one run of the check, on its own: it stores nothing and counts little
  docker exec "$apache_name" sh -c 'cd /var/www/sites/right && rm -r state && mkdir state && chown www-data: state'
  run_check again right
  exits again 0
  check 'the check stores no run and no request' 'limits.json limits.lock' \
    "$(docker exec "$apache_name" sh -c 'find /var/www/sites/right/state -type f -printf "%f\n"' | sort | xargs)"
  # an entry of a sender: since when, submissions, other requests, the checker
  check 'the check counts two other requests and no submission' '[[0,2,0]]' \
    "$(docker exec "$apache_name" cat /var/www/sites/right/state/limits.json | jq -c '[.senders[] | .[1:]]')"
}
