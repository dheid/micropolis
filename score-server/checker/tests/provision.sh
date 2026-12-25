# shellcheck shell=bash
# setup-cloud.sh against the fake gcloud: what it creates, that it changes nothing the second time and that
# it gives no more rights than the issue names.

project=my-test-project
export FAKE_STATE=$work/cloud
new_project() {
  rm -rf "${FAKE_STATE:?}"
  mkdir -p "$FAKE_STATE"
  echo "$project" >"$FAKE_STATE/project"
  : >"$FAKE_STATE/secret-version-1"
  : >"$FAKE_STATE/calls"
}
# a player JAR, as far as the script looks into it, and one without the program that builds the lists
package=micropolisj/presentation/playtest/verify
mkdir -p "$work/jar/$package"
: >"$work/jar/$package/BuildLists.class"
: >"$work/jar/$package/VerifyRuns.class"
(cd "$work/jar" && zip -q "$work/game.jar" "$package/BuildLists.class" && zip -q "$work/other.jar" "$package/VerifyRuns.class")
game=$work/game.jar

setup() { # <arguments...>: the output goes to setup.log, the status is printed
  local result=0
  env -i PATH="$bin" HOME="$work" FAKE_STATE="$FAKE_STATE" MICROPOLIS_CHECKER_JAR="$game" bash "$here/setup-cloud.sh" "$@" \
    >"$work/setup.log" 2>&1 </dev/null || result=$?
  echo "$result"
}
changes() {
  grep -cE '^docker| (create|enable|update|deploy|set-cleanup-policies|add-iam-policy-binding|remove-iam-policy-binding)( |$)' \
    "$FAKE_STATE/calls" || true
}
calls() { grep -E -- "$1" "$FAKE_STATE/calls" || true; }
count_calls() { grep -cE -- "$1" "$FAKE_STATE/calls" || true; }
# the roles of one member on a resource of the fake
roles() { # <resource> <account>
  jq -r --arg member "serviceAccount:$2@$project.iam.gserviceaccount.com" \
    '[.bindings[] | select(.members | index($member)) | .role | sub("roles/"; "")] | sort | join(" ")' \
    "$FAKE_STATE/iam-$1" 2>/dev/null || true
}

new_project
check 'a missing project is refused' 1 "$(setup another-project --yes)"
check 'before anything is changed' 0 "$(changes)"
check 'an invalid project id is refused' 1 "$(setup 'My Project' --yes)"
check 'without a yes nothing happens' 1 "$(setup "$project")"
check 'and nothing is changed' 0 "$(changes)"
check 'and it has said what it would do' 1 "$(grep -c 'This creates in the project' "$work/setup.log" || true)"

new_project
game=$work/none.jar
check 'without a game for the image the script ends' 1 "$(setup "$project" --yes)"
check 'before anything is changed' 0 "$(changes)"
check 'and says what is missing' 1 "$(grep -c 'no game for the image' "$work/setup.log" || true)"
game=$work/other.jar
check 'a game that cannot build the lists is refused' 1 "$(setup "$project" --yes)"
check 'before anything is changed' 0 "$(changes)"
game=$work/game.jar

new_project
# a new project gives its default account a role
jq -nc '{bindings: [{role: "roles/editor", members:
  ["serviceAccount:424242-compute@developer.gserviceaccount.com", "user:owner@example.org"]}]}' \
  >"$FAKE_STATE/iam-project"
check 'the first call creates everything' 0 "$(setup "$project" --yes)"
check 'no command is unknown to the fake' '' "$(calls '^UNKNOWN')"
check 'three buckets' 3 "$(count_calls 'storage buckets create .*--location=europe-west1')"
check 'all without public access' 3 \
  "$(count_calls 'buckets create .*--uniform-bucket-level-access .*--public-access-prevention')"
check 'two jobs' 2 "$(count_calls 'run jobs deploy (courier|replay) ')"
check 'no retry and one task' 2 "$(count_calls 'jobs deploy .*--tasks=1 .*--max-retries=0')"
check 'the replay is small and short' 1 "$(count_calls 'deploy replay .*--cpu=1 .*--memory=1Gi .*--task-timeout=10m')"
check 'the courier' 1 "$(count_calls 'deploy courier .*--cpu=1 .*--memory=2Gi .*--task-timeout=15m')"
check 'the image by its digest' 2 "$(count_calls 'jobs deploy .*--image=[^ ]*@sha256:[0-9]{64} ')"
check 'the replay goes out through the network only' 1 \
  "$(count_calls 'deploy replay .*--network=micropolis-checker --subnet=micropolis-checker --vpc-egress=all-traffic')"
check 'with Private Google Access' 1 "$(count_calls 'subnets create .*--enable-private-ip-google-access')"
check 'and no NAT is made' 0 "$(count_calls 'nats|routers create')"
check 'the replay reads the runs only' 1 "$(count_calls 'deploy replay .*mount-path=/runs,[^ ]*readonly=true')"
check 'the replay has no secret and no entries' '' "$(calls 'deploy replay ' | grep -E 'secret|entries' || true)"
check 'the courier has a fixed version of the key' 1 \
  "$(count_calls 'deploy courier .*--set-secrets=/secrets/score-key=micropolis-score-key:1 ')"
check 'the timer every six hours, not at the full hour, once' 1 \
  "$(count_calls 'scheduler jobs create http .*--schedule=23 \*/6 \* \* \* .*--max-retry-attempts=0')"
check 'the budget of one euro' 1 "$(count_calls 'budgets create .*--budget-amount=1EUR')"
check 'old images are deleted but two' 2 \
  "$(jq '.cleanupPolicies["keep-two"].mostRecentVersions.keepCount' "$FAKE_STATE/repository-micropolis-checker")"
check 'the runs are deleted after 30 days' 30 \
  "$(jq '.lifecycle.rule[0].condition.age' "$FAKE_STATE/bucket-$project-runs")"
prefixes='0 1 2 3 4 5 6 7 8 9 a b c d e f'
for bucket in runs verdicts; do
  check "but only what starts as an id does, not games/ ($bucket)" "$prefixes" \
    "$(jq -r '.lifecycle.rule[0].condition.matchesPrefix | join(" ")' "$FAKE_STATE/bucket-$project-$bucket")"
done
check 'only replaced entries are deleted, after 7 days' '{"rule":[{"action":{"type":"Delete"},"condition":{"daysSinceNoncurrentTime":7}}]}' \
  "$(jq -c '.lifecycle' "$FAKE_STATE/bucket-$project-entries")"
check 'replaced entries are kept as old versions' true "$(jq -c '.versioning.enabled' "$FAKE_STATE/bucket-$project-entries")"
check 'and deleted ones can be brought back for 7 days' '"604800"' \
  "$(jq -c '.softDeletePolicy.retentionDurationSeconds' "$FAKE_STATE/bucket-$project-entries")"
check 'the other buckets keep no versions' null "$(jq -c '.versioning' "$FAKE_STATE/bucket-$project-runs")"
check 'the image is built from a stream of files' 1 "$(count_calls '^docker build .* -f checker/Dockerfile -$')"
check 'with the check of the server and the game' 2 \
  "$(grep -cxE 'check-installation\.sh|game\.jar' "$FAKE_STATE/context" || true)"

check 'the courier uses the runs' storage.objectUser "$(roles "bucket-$project-runs" courier)"
check 'the courier uses the verdicts' storage.objectUser "$(roles "bucket-$project-verdicts" courier)"
check 'the courier uses the entries' storage.objectUser "$(roles "bucket-$project-entries" courier)"
check 'the courier reads the secret' secretmanager.secretAccessor "$(roles secret-micropolis-score-key courier)"
check 'the courier starts and watches the replay' 'run.invoker run.viewer' "$(roles job-replay courier)"
check 'the courier sees its own executions' run.viewer "$(roles job-courier courier)"
check 'the replay reads the runs' storage.objectViewer "$(roles "bucket-$project-runs" replay)"
check 'the replay writes verdicts' storage.objectUser "$(roles "bucket-$project-verdicts" replay)"
check 'the replay has nothing on the entries' '' "$(roles "bucket-$project-entries" replay)"
check 'the replay has no secret' '' "$(roles secret-micropolis-score-key replay)"
check 'the replay starts no job' '' "$(roles job-replay replay)$(roles job-courier replay)"
check 'the timer starts the courier' run.invoker "$(roles job-courier scheduler)"
check 'and nothing else' '' "$(roles job-replay scheduler)$(roles "bucket-$project-runs" scheduler)"
check 'no account gets a role on the project' 0 "$(count_calls 'projects add-iam-policy-binding')"
check 'the default account loses its role' '[{"role":"roles/editor","members":["user:owner@example.org"]}]' \
  "$(jq -c .bindings "$FAKE_STATE/iam-project")"
check 'no key of an account is made' '' "$(calls 'service-accounts keys')"
check 'the key is never touched' '' "$(calls 'versions (add|access)|--data-file')"
check 'the token of the registry is in no command line' '' "$(calls SECRET-ACCESS-TOKEN)"
check 'but reaches docker' SECRET-ACCESS-TOKEN "$(cat "$FAKE_STATE/docker-password")"
check 'every call of gcloud names this project' '' \
  "$(grep '^gcloud' "$FAKE_STATE/calls" | grep -v -- "--project=$project\( \|\$\)" || true)"

: >"$FAKE_STATE/calls"
check 'the second call succeeds without a yes' 0 "$(setup "$project")"
check 'and changes nothing' 0 "$(changes)"

: >"$FAKE_STATE/calls"
check 'a new image succeeds' 0 "$(setup "$project" --new-image --yes)"
check 'and both jobs get it' 2 "$(count_calls 'jobs deploy .*@sha256:0*2 ')"

jq -c '.bindings += [{role: "roles/storage.objectViewer",
  members: ["serviceAccount:replay@my-test-project.iam.gserviceaccount.com"]}]' \
  "$FAKE_STATE/iam-bucket-$project-entries" >"$work/drift"
cp "$work/drift" "$FAKE_STATE/iam-bucket-$project-entries"
check 'a right too many is taken away' 0 "$(setup "$project" --yes)"
check 'from the replay on the entries' '' "$(roles "bucket-$project-entries" replay)"

jq -c 'del(.versioning)' "$FAKE_STATE/bucket-$project-entries" >"$work/drift"
cp "$work/drift" "$FAKE_STATE/bucket-$project-entries"
: >"$FAKE_STATE/calls"
check 'lost versions of the entries are turned on again' 1 \
  "$(setup "$project" --yes >/dev/null; count_calls "buckets update gs://$project-entries .*--versioning")"

new_project
: >"$FAKE_STATE/secret-version-2"
setup "$project" --yes >/dev/null
setup "$project" --key-version 2 --yes >/dev/null
: >"$FAKE_STATE/calls"
check 'a newer key stays without the option' '0 0' "$(setup "$project" --new-image --yes) $(count_calls \
  'jobs deploy courier .*micropolis-score-key:1 ')"
check 'as it was chosen' 1 "$(count_calls 'jobs deploy courier .*micropolis-score-key:2 ')"

new_project
rm "$FAKE_STATE/secret-version-1"
check 'without a key the rest is set up' 0 "$(setup "$project" --yes)"
check 'but no courier' 0 "$(count_calls 'jobs deploy courier|scheduler jobs create')"
check 'and it says how to add the key' 1 "$(grep -c 'gcloud secrets versions add' "$work/setup.log" || true)"
: >"$FAKE_STATE/secret-version-1"
: >"$FAKE_STATE/calls"
check 'with the key the courier and the timer follow' 2 \
  "$(setup "$project" --yes >/dev/null; count_calls 'jobs deploy courier|scheduler jobs create')"

new_project
echo some-router >"$FAKE_STATE/routers"
check 'a router, which could lead to the internet, is refused' 1 "$(setup "$project" --yes)"
new_project
jq -nc '{projectNumber: "1", location: "EUROPE-WEST1"}' >"$FAKE_STATE/bucket-$project-runs"
check 'a bucket of another project is refused' 1 "$(setup "$project" --yes)"
