# shellcheck shell=bash
# A good run comes into its list, the others get their reason, a removal removes.

submit 1 3.12.0 "$value"
submit 2 3.12.0 $((value + 1))
submit 3 99.0.0 "$value"
submit 4 3.12.0 "$value" AAAAAAAA
submit 5 3.13.0 "$value"
submit 6 3.11.0 "$value"
for number in 7 8 9 10 11; do submit "$number" "98.$number.0" "$value"; done

# a verdict that the sandbox turned into a link must not be written through
echo untouched >"$work/target"
ln -s "$work/target" "$verdicts/$(run_id 3).verdict.json"

check 'fetch' 0 "$(status courier fetch)"
check 'one list of the releases for all versions' 1 "$(grep -c 'info/refs' "$work/releases.log")"
check 'no download for invented versions' 0 "$(grep -cE 'download/v(9[89]|3\.11)' "$work/releases.log")"
check 'the game is kept' 1 "$(count "$runs/games" micropolis-3.12.0.jar)"
check 'the game is kept without media' 0 "$(unzip -Z1 "$runs/games/micropolis-3.12.0.jar" 2>/dev/null |
  grep -cE '\.(mp3|wav|png|so|dll|dylib)$')"
check 'a link in the verdicts is not followed' untouched "$(cat "$work/target")"
fetched=$runs/$(run_id 1).fetched
check 'the courier notes when it fetched a run' yes \
  "$([ $(($(date +%s) - $(cat "$fetched" 2>/dev/null || echo 0))) -lt 60 ] && echo yes || echo no)"
echo 1 >"$fetched"
courier fetch
check 'and keeps the time of the first fetch' 1 "$(cat "$fetched")"
check 'replay' 0 "$(status replay)"
check 'no start without entries unless asked' 1 "$(status courier publish)"
check 'nothing is stored without entries' 0 "$(count "$lists" '*')"
export MICROPOLIS_SCORE_FIRST_START=1
check 'the very first publish' 0 "$(status courier publish)"
unset MICROPOLIS_SCORE_FIRST_START

check 'a good run is listed' "[1,\"$(run_id 1)\",$value]" \
  "$(content "$list/page-1.json" '.entries[] | [.rank, .id, .value]')"
check 'a good run is told so' LISTED "$(told 1)"
check 'a changed value' VALUE_DIFFERS "$(told 2)"
check 'an unknown version' OTHER_VERSION "$(told 3)"
check 'a damaged record' DAMAGED "$(told 4)"
check 'a release without a JAR' OTHER_VERSION "$(told 5)"
check 'a version older than the checker takes' OTHER_VERSION "$(told 6)"
check 'the server holds no run any more' 0 "$(waiting)"
check 'the runs are deleted' 0 "$(count "$runs" '*')"
check 'the verdicts are deleted' 0 "$(count "$verdicts" '*')"
check 'no key in the log' 0 "$(grep -cF "$(sed -n 2p "$work/checker.key")" "$work/courier.log")"
check 'no name or moves in the log' 0 "$(grep -cE "12-63-4821|${moves:0:40}" "$work/courier.log")"

ask_removal 1
check 'the cycle of a removal' 0 "$(status cycle)"
check 'a removed run leaves its list' gone "$([ -e "$list/page-1.json" ] && content "$list/page-1.json" .entries || echo gone)"
check 'and its status says so' REMOVED "$(told 1)"
check 'the request is finished' 0 "$(waiting)"
check 'no file of the request is left' 0 "$(count "$runs" '*')"
