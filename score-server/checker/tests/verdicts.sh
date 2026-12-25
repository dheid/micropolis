# shellcheck shell=bash
# Only the lists say whether a verdict can be used. One that they do not take does not keep its run from
# being checked again.

waiting_verdict=$verdicts/$(run_id 12).verdict.json
submit 12 3.12.0 "$value"
courier fetch
echo '{"accepted":true}' >"$waiting_verdict"
echo 1 >"$verdicts/$(run_id 12).started"
courier publish
check 'a verdict that the lists do not take goes' no "$([ -e "$waiting_verdict" ] && echo yes || echo no)"
check 'but the tries stay counted' 1 "$(count "$verdicts" '*.started')"
cycle
check 'and the run is checked again' LISTED "$(told 12)"

old_verdict=$verdicts/$(run_id 13).verdict.json
submit 13 3.11.0 "$value"
courier fetch
echo '{"accepted":1}' >"$old_verdict"
courier fetch
check 'a wrong verdict does not hide a version that is too old' OTHER_VERSION "$(jq -r .reason "$old_verdict")"

ask_removal 12
cycle
