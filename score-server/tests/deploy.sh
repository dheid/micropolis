# shellcheck shell=bash
# deploy.sh against an FTP server with TLS in a container, which stands for the web space. Sourced by
# ../test.sh; test_deploy runs beside the other parts and needs docker and the ZIP of package.sh.

ftp_image=stilliard/pure-ftpd:trixie-1.0.50@sha256:7de4f91505b614581c704d0870c971eaabced9084685676849d9466dff17c77d
ftp_name=score-server-ftp-$$

stop_ftp() {
  if command -v docker >/dev/null 2>&1; then docker rm -f "$ftp_name" >/dev/null 2>&1 || true; fi
}

test_deploy() { # <ZIP>: fails with the number of failed checks
  echo '# the upload'
  if ! docker info >/dev/null 2>&1; then
    echo 'SKIPPED  the checks of the upload: docker is missing or does not answer'
    if [ "${CI:-}" = true ]; then
      echo 'FAIL  CI must not skip them'
      return 1
    fi
    return 0
  fi
  failures=0
  local zip=$1 folder=$work/deploy password='p"a\ss word' ip expected
  mkdir "$folder"

  # /srv/site is the web space: the server beside another site. The server was installed by hand.
  docker run -d --name "$ftp_name" --entrypoint sh "$ftp_image" -c \
    'until [ -e /ready ]; do sleep 0.1; done
     exec pure-ftpd -l unix -E -H -j -A -Y 3 -c 20 -C 20' >/dev/null
  ip=$(docker inspect -f '{{range .NetworkSettings.Networks}}{{.IPAddress}}{{end}}' "$ftp_name")
  openssl req -x509 -newkey ec -pkeyopt ec_paramgen_curve:prime256v1 -nodes -days 2 -subj "/CN=$ip" \
    -addext "subjectAltName=IP:$ip" -keyout "$folder/key.pem" -out "$folder/ca.pem" 2>/dev/null
  cat "$folder/ca.pem" "$folder/key.pem" | docker exec -i "$ftp_name" sh -c 'cat >/etc/ssl/private/pure-ftpd.pem'
  docker exec -i -e "PASSWORD=$password" "$ftp_name" sh -s <<'SH' >/dev/null 2>&1
umask 022
mkdir -p /srv/site/httpdocs /srv/site/score/public/lists/a /srv/site/score/src /srv/site/score/state
cd /srv/site/score
echo old >public/submit.php
echo old >src/State.php
echo old >src/Forgotten.php
echo waiting >state/limits.json
echo mine >config.php
echo list >public/lists/a/summary.json
# accounts of the system: those of Pure-FTPd itself take seconds for each sign-in
for user in score site; do
  home=/srv/site/score
  [ $user = score ] || home=/srv/site
  useradd --non-unique --uid 2000 --no-user-group --home-dir $home --shell /bin/sh $user
  printf '%s:%s\n' $user "$PASSWORD" | chpasswd
done
chown -R score /srv/site
touch /ready
SH
  for _ in {1..100}; do
    (exec 3<>"/dev/tcp/$ip/21") 2>/dev/null && break
    sleep 0.1
  done

  on_site() { docker exec "$ftp_name" sh -c "cd /srv/site/score && $1"; }
  files_of_site() { on_site 'find . -type f | sort | xargs sha256sum'; }
  # the call as in the workflow; the options before the ZIP are variables that differ
  deploy() { # [<variable=value>...] <ZIP>: prints the status, what the script says is in $folder/out
    local status=0
    env CURL_CA_BUNDLE="$folder/ca.pem" MICROPOLIS_DEPLOY_HOST="$ip" MICROPOLIS_DEPLOY_USER=score \
      MICROPOLIS_DEPLOY_PASSWORD="$password" "${@:1:$#-1}" bash "$source_folder/deploy.sh" "${@: -1}" \
      >"$folder/out" 2>&1 || status=$?
    echo "$status"
  }

  files_of_site >"$folder/before"
  refused() { # <what> <words of the reason> <arguments of deploy...>
    local what=$1 reason=$2 status
    shift 2
    status=$(deploy "$@")
    check "refuses $what" '1 with the reason, unchanged' "$status $(grep -qF "$reason" "$folder/out" && echo with || echo without) \
the reason, $(files_of_site | cmp -s - "$folder/before" && echo unchanged || echo changed)"
  }
  check 'deploy.sh needs to know where to' 2 "$(deploy MICROPOLIS_DEPLOY_HOST= "$zip")"
  check 'and refuses a host that is an address' 2 "$(deploy MICROPOLIS_DEPLOY_HOST=ftp://a/b "$zip")"
  refused 'a wrong password' 'curl: 67' MICROPOLIS_DEPLOY_PASSWORD=wrong "$zip"
  refused 'a certificate that it cannot check' 'curl: 60' CURL_CA_BUNDLE=/etc/ssl/certs/ca-certificates.crt "$zip"
  refused 'an account for another folder' 'does not open the folder' MICROPOLIS_DEPLOY_USER=site "$zip"
  on_site 'mkdir other-site'
  refused 'an account whose folder holds more than the server' 'not of the score server' "$zip"
  on_site 'rmdir other-site'
  check 'and names nothing of what it saw' 0 "$(grep -c other-site "$folder/out")"
  git init -q "$folder/strange"
  unzip -q "$zip" -d "$folder/strange"
  mkdir "$folder/strange/state"
  echo '{}' >"$folder/strange/state/limits.json"
  (cd "$folder/strange" && git add -A && git archive --format=zip "$(git write-tree)" >../strange.zip)
  refused 'a ZIP with a file that is not of the server' 'state/limits.json' "$folder/strange.zip"

  check 'deploy.sh replaces a server installed by hand' 0 "$(deploy "$zip")"
  check 'and says neither account nor password' 0 "$(grep -cF -e "$password" -e "$ip" "$folder/out")"
  mkdir "$folder/unpacked"
  unzip -q "$zip" -d "$folder/unpacked"
  expected=$(cd "$folder/unpacked" && find . -type f -printf '%P\n' | LC_ALL=C sort | xargs sha256sum)
  check 'every file of the ZIP is there' "$expected" "$(on_site "sha256sum $(cut -c 67- <<<"$expected" | xargs)")"
  check 'the runs, the limits and the lists stay' 'waiting mine list' \
    "$(on_site 'cat state/limits.json config.php public/lists/a/summary.json' | xargs)"
  check 'a file it does not know stays' old "$(on_site 'cat src/Forgotten.php')"
  check 'nothing is left of the upload' no "$(on_site '[ -e incoming ] && echo yes || echo no')"
  check 'and it notes the files' "$(cut -c 67- <<<"$expected" | xargs)" \
    "$(on_site "grep -v '^#' deployed | cut -c 67-" | xargs)"

  # an earlier version had one more file; the note on the server is not trusted
  on_site "cp src/Lock.php src/Old.php && printf '%064d  src/Old.php\n%064d  state/limits.json\n%064d  src/../config.php\n' \
    0 0 0 >>deployed && chown score src/Old.php"
  check 'the next upload succeeds too' 0 "$(deploy "$zip")"
  check 'and removes what the server no longer has' no "$(on_site '[ -e src/Old.php ] && echo yes || echo no')"
  check 'but nothing outside its files' 'waiting mine' "$(on_site 'cat state/limits.json config.php' | xargs)"
  stop_ftp
  return "$failures"
}
