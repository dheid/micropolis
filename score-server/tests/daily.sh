# shellcheck shell=bash
# The daily check and the sign of life of the courier (../checker/courier.sh alive), which stores on the
# server of the container and checks the hosts of installation.sh, and the same in the image of the checker.
# Sourced by ../test.sh; apache.sh calls check_daily.

sum_of() { sha256sum <"$1"; }

# a list on the server that the checker's key signed
signed_list() { # <path> <content>
  local signature
  signature=$(printf 'micropolis-scores-list\n%s' "$2" | openssl dgst -sha256 -sign "$work/checker.key" |
    openssl base64 -A)
  jq -nc --arg content "$2" --arg signature "$signature" '{content: $content, signature: $signature}' >"$work/list"
  docker exec -i "$apache_name" sh -c "mkdir -p /var/www/html/lists/${1%/*} && cat >/var/www/html/lists/$1 &&
    chown -R www-data: /var/www/html/lists" <"$work/list"
}

# the content of the sign of life, only if the key of the checker signed it
alive() {
  docker exec "$apache_name" cat /var/www/html/lists/alive.json >"$work/alive" 2>/dev/null || return 0
  jq -j .content "$work/alive" >"$work/alive.content"
  jq -r .signature "$work/alive" | openssl base64 -d -A >"$work/alive.signature"
  openssl ec -in "$work/checker.key" -pubout -out "$work/checker.pem" 2>/dev/null
  { printf 'micropolis-scores-list\n'; cat "$work/alive.content"; } |
    openssl dgst -sha256 -verify "$work/checker.pem" -signature "$work/alive.signature" >/dev/null &&
    cat "$work/alive.content"
}
said() { alive | jq -r .check; }

# start <host of the check>: one call of the courier; prints its status, the output is in daily.log
daily() { # <host>
  local result=0
  MICROPOLIS_SCORE_SERVER=$base MICROPOLIS_SCORE_KEY=$work/checker.key \
    MICROPOLIS_SCORE_CHECK_ARGS="--ca-file $tls/ca.pem --http-at $at_http --https-at $at_https $1" \
    bash "$source_folder/checker/courier.sh" alive "$work/daily/runs" "$work/daily/verdicts" \
    "$work/daily/entries" >"$work/daily.log" 2>&1 || result=$?
  echo "$result"
}
logged() { grep -qE -- "$1" "$work/daily.log" && echo yes || echo no; }
new_day() { rm -f "$work/daily/entries/daily-check"; }

check_daily() { # <address of port 80> <address of port 443>
  local at_http=$1 at_https=$2 number
  echo '# the daily check and the sign of life'
  mkdir -p "$work/daily/runs" "$work/daily/verdicts" "$work/daily/entries"
  local board=after-10-years/none/modern/medium/all/everyone paths=()
  for number in $(seq 1 12); do
    paths+=("$board/page-$number.json")
    signed_list "${paths[-1]}" "{\"path\":\"${paths[-1]}\",\"updated\":\"2026-12-25T10:00:00Z\"}"
  done
  # ten lists by chance: these two are never more than ten
  state_of() { # <paths...>
    printf '{"entries":[],"statuses":[],"published":%s}' \
      "$(jq -nc '$ARGS.positional | map({(.): "0"}) | add // {}' --args "$@")" >"$work/daily/entries/state-1.json"
    sum_of "$work/daily/entries/state-1.json" >"$work/daily/entries/state-1.sha256"
  }
  state_of "${paths[@]:0:2}"

  check 'the courier gives the sign of life' 0 "$(daily right.test)"
  check 'it says good' good "$(said)"
  check 'and holds the time and this word alone' 'check path updated' "$(alive | jq -r 'keys | join(" ")')"
  check 'under its own name' alive.json "$(alive | jq -r .path)"
  check 'with the time of now' yes "$(alive | jq -r 'if (now - (.updated | fromdateiso8601)) < 60 then "yes" else .updated end')"

  docker exec "$apache_name" sh -c "sed -i 's/T10/T11/' '/var/www/html/lists/${paths[0]}'"
  check 'a later start of the day does not check again' '0 good' "$(daily right.test) $(said)"
  new_day
  check 'the next check finds a changed list' '0 bad' "$(daily right.test) $(said)"
  check 'and names it in the log' yes "$(logged "FINDING .*lists/${paths[0]}.*signature")"
  check 'but not in the public file' 'check path updated' "$(alive | jq -r 'keys | join(" ")')"
  check 'a bad check is made again at the next start' '0 yes' "$(daily right.test) $(logged 'daily check:')"
  docker exec "$apache_name" sh -c "sed -i 's/T11/T10/' '/var/www/html/lists/${paths[0]}'"
  check 'and is good once the fault is gone, on the same day' '0 good' "$(daily right.test) $(said)"
  state_of "${paths[1]}" status/gone.json
  new_day
  check 'a list that is gone is bad' '0 bad' "$(daily right.test) $(said)"
  check 'and named' yes "$(logged 'FINDING .*lists/status/gone.json.*404')"

  state_of "${paths[@]:1}"
  echo '2026-01-01 good' >"$work/daily/entries/daily-check"
  check 'the memory of another day does not count' '0 good' "$(daily right.test) $(said)"
  check 'ten lists are looked at' yes "$(logged '10 lists')"
  new_day
  check 'an expiring certificate is bad' '0 bad' "$(daily expiring.test) $(said)"
  check 'and the log gives the reason' yes "$(logged 'FINDING  The certificate of expiring.test ends within 14 days')"
  new_day
  check 'a server that cannot be checked is bad' '0 bad' \
    "$(at_https=127.0.0.1:1 daily right.test) $(said)"
  check 'and good at the next start that reaches it' '0 good' "$(daily right.test) $(said)"

  check_waiting_runs
  check_backup
  check_image
}

# on a day whose check of the server was good already
check_waiting_runs() {
  local id=00000000-0000-4000-8000-000000000001
  local run=$work/daily/runs/$id verdict=$work/daily/verdicts/$id.verdict.json
  waiting_run() { # <hours since the courier fetched it>
    echo '{"game":"3.12.0"}' >"$run.submission.json"
    echo $(($(date +%s) - $1 * 3600)) >"$run.fetched"
  }
  waiting_run 49
  check 'a run that has waited too long is bad' '0 bad' "$(daily right.test) $(said)"
  check 'and the log says how many and how long' yes \
    "$(logged 'FINDING  1 runs wait, the oldest for 2 days: the replay fails or cannot keep up')"
  waiting_run 47
  check 'a fresh one is good' '0 good' "$(daily right.test) $(said)"
  waiting_run 49
  echo '{"accepted":true}' >"$verdict"
  check 'a verdict does not hide an old run that is still not in the lists' '0 bad' "$(daily right.test) $(said)"
  rm "${verdict:?}" "${run:?}.submission.json" "${run:?}.fetched"
}

# the backup of the entries, for a GPG key of the test alone
backup_home() { GNUPGHOME=$work/gnupg "$@"; }
kept_backup() { docker exec "$apache_name" cat /var/www/state/entries.gpg 2>/dev/null; }
# the names in the backup that the server has, or nothing
backed_up() {
  rm -rf "${work:?}/unpacked"
  mkdir "$work/unpacked"
  kept_backup | backup_home gpg --batch --quiet --decrypt 2>>"$work/gpg.log" | tar -C "$work/unpacked" -xf - 2>/dev/null
  (cd "$work/unpacked" && find . -type f | sort | xargs)
}

check_backup() {
  local entries=$work/daily/entries removed before
  removed='removed-2026-01-01-00000000-0000-4000-8000-000000000001'
  echo '# the backup of the entries'
  mkdir -m 700 "$work/gnupg"
  backup_home gpg --batch --quiet --passphrase '' --quick-generate-key backup@example.org default default 1d \
    >"$work/gpg.log" 2>&1
  # that of apache.sh
  docker exec "$apache_name" rm -f /var/www/state/entries.gpg
  new_day
  check 'without a key there is no backup, which is good' '0 good' "$(daily right.test) $(said)"
  check 'and the log says so' yes "$(logged 'no backup-key.asc')"
  check 'nothing is kept then' '' "$(kept_backup)"

  backup_home gpg --batch --armor --export backup@example.org >"$entries/backup-key.asc"
  : >"$entries/$removed"
  check 'a later start of the day makes no backup' '0 good ' "$(daily right.test) $(said) $(kept_backup)"
  new_day
  check 'the first one makes it' '0 good' "$(daily right.test) $(said)"
  check 'with the newest state, the removals and the key' \
    "./backup-key.asc ./$removed ./state-1.json ./state-1.sha256" "$(backed_up)"
  check 'as they are' yes "$(cmp -s "$entries/state-1.json" "$work/unpacked/state-1.json" && echo yes || echo no)"
  check 'and nothing of it in plain text' 0 "$(kept_backup | grep -ac published || true)"

  cp "$entries/state-1.json" "$entries/state-2.json"
  sum_of "$entries/state-2.json" >"$entries/state-2.sha256"
  echo half >"$entries/state-3.json"
  rm "${entries:?}/${removed:?}"
  new_day
  daily right.test >/dev/null
  check 'the next day replaces it with the newest complete state' \
    './backup-key.asc ./state-2.json ./state-2.sha256' "$(backed_up)"

  before=$(kept_backup | sha256sum)
  mv "$entries/backup-key.asc" "$work/backup-key.asc"
  echo 'no key' >"$entries/backup-key.asc"
  new_day
  check 'a key that is none is bad' '0 bad' "$(daily right.test) $(said)"
  check 'and named in the log' yes "$(logged 'FINDING .*backup')"
  check 'the backup before stays' "$before" "$(kept_backup | sha256sum)"
  mv "$work/backup-key.asc" "$entries/backup-key.asc"
  docker exec "$apache_name" mv /var/www/html/backup.php /var/www/backup.away
  check 'a server that does not take it is bad' '0 bad' "$(daily right.test) $(said)"
  check 'and its answer is in the log' yes "$(logged 'FINDING .*backup.php answered 404')"
  docker exec "$apache_name" mv /var/www/backup.away /var/www/html/backup.php
  check 'it is made at the next start that can' '0 good' "$(daily right.test) $(said)"
  # what is left is for the courier of the image
  docker exec "$apache_name" rm /var/www/state/entries.gpg
  new_day
}

# the same script in the image of the checker, which has busybox for sed and grep
check_image() {
  echo '# the check in the image of the checker'
  local image=micropolis-score-checker-daily-test hole status
  # the check needs no game: one that only names the program that the image wants
  local package=micropolisj/presentation/playtest/verify
  mkdir -p "$work/jar/$package" && : >"$work/jar/$package/BuildLists.class"
  (cd "$work/jar" && zip -q "$work/game.jar" "$package/BuildLists.class")
  if ! (
    # shellcheck source=score-server/checker/common.sh
    . "$source_folder/checker/common.sh"
    # shellcheck source=score-server/checker/image.sh
    . "$source_folder/checker/image.sh"
    jar=$(MICROPOLIS_CHECKER_JAR=$work/game.jar checker_jar "$source_folder")
    build_image "$source_folder" "$jar" -q -t "$image"
  ) >"$work/image.log" 2>&1; then
    cat "$work/image.log"
    check 'the image builds' yes no
    return
  fi
  in_image() { # <command>: a shell in the image, in the network of the server, with the files on stdin
    tar -C "$work" -cf - checker.key stage/tls/ca.pem daily |
      docker run --rm -i --network "container:$apache_name" --entrypoint bash "$image" \
        -c "cd /tmp && tar -xf - && $1"
  }
  for hole in right expiring cookie stale version headerless; do
    in_image "bash /opt/checker/check-installation.sh --ca-file stage/tls/ca.pem --http-at 127.0.0.1:80 \
      --https-at 127.0.0.1:443 https://$hole.test; echo \"status \$?\"" >"$work/image.$hole" 2>&1 &
  done
  wait
  for hole in right expiring cookie stale version headerless; do
    status=$(cat "$work/check.$hole.status")
    check "the image finds in $hole what this computer finds" \
      "$(grep '^FINDING' "$work/check.$hole" | sed 's/ends within 14 days.*//') status $status" \
      "$(grep '^FINDING' "$work/image.$hole" | sed 's/ends within 14 days.*//') $(tail -n 1 "$work/image.$hole")"
  done
  check 'and passes a right server with every check' "$(tail -n 1 "$work/check.right")" \
    "$(grep '^All right' "$work/image.right")"
  check 'the courier of the image checks and gives the sign of life' good "$(in_image \
    'MICROPOLIS_SCORE_SERVER=http://127.0.0.1 MICROPOLIS_SCORE_KEY=/tmp/checker.key \
     MICROPOLIS_SCORE_CHECK_ARGS="--ca-file stage/tls/ca.pem --http-at 127.0.0.1:80 --https-at 127.0.0.1:443 right.test" \
     /opt/checker/entrypoint.sh courier alive daily/runs daily/verdicts daily/entries' >"$work/image.alive" 2>&1
    said)"
  check 'and makes the backup' './backup-key.asc ./state-2.json ./state-2.sha256' "$(backed_up)"
  backup_home gpgconf --kill all
}
