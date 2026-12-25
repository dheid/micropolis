#!/usr/bin/env bash
# Creates what the checker needs in a Google Cloud project (../README.md, "The checker in the cloud"). It
# can be run again at any time: it creates only what is missing and asks before the first change. It makes
# no project, no billing account and no key, and it never reads the signing key.
#
#   setup-cloud.sh <project> [--yes] [--new-image] [--key-version <n>]
#
# --yes          do not ask
# --new-image    build the image of this folder anew and give it to the jobs
# --key-version  version of the secret that the courier uses; without it the one it uses now, at first 1
#
# MICROPOLIS_SCORE_SERVER  address of the score server (https://micropolis-scores.daniel-heid.de)
# MICROPOLIS_CHECKER_JAR   player JAR whose stripped copy goes into the image (the newest in build/libs)
#
# Needs bash, gcloud (signed in as an owner of the project), docker, jq, tar and unzip.
set -euo pipefail
here=$(cd "$(dirname "$0")" && pwd)
# shellcheck source=common.sh
. "$here/common.sh"
# shellcheck source=image.sh
. "$here/image.sh"

readonly REGION=europe-west1
readonly SECRET=micropolis-score-key
readonly NETWORK=micropolis-checker
readonly REPOSITORY=micropolis-checker
readonly TIMER=micropolis-checker
readonly BUDGET=micropolis-checker
# every six hours, not at the full hour; the free tier is calculated with four starts a day
# (docs/HIGHSCORES.md): calculate it again before changing this or a limit of the jobs
readonly SCHEDULE='23 */6 * * *'
readonly KEY_FILE=/secrets/score-key
# a mounted bucket belongs to the user of the image, and no job may see an old answer about a file
readonly MOUNT_OPTIONS='uid=10001;gid=10001;metadata-cache-ttl-secs=0'
# the ids of runs begin with a hex digit, and "games/" with none of them
readonly ID_PREFIXES='["0","1","2","3","4","5","6","7","8","9","a","b","c","d","e","f"]'

usage='usage: setup-cloud.sh <project> [--yes] [--new-image] [--key-version <n>]'
[ $# -ge 1 ] || die "$usage"
project=$1
shift
yes='' new_image='' key_version=''
while [ $# -gt 0 ]; do
  case $1 in
    --yes) yes=1 ;;
    --new-image) new_image=1 ;;
    --key-version)
      key_version=${2:-}
      [[ $key_version =~ ^[1-9][0-9]*$ ]] || die "$usage"
      shift
      ;;
    *) die "$usage" ;;
  esac
  shift
done
[[ $project =~ ^[a-z][a-z0-9-]{4,28}[a-z0-9]$ ]] || die "not the id of a project: $project"
server=${MICROPOLIS_SCORE_SERVER:-https://micropolis-scores.daniel-heid.de}
[[ $server =~ ^https://[a-z0-9.-]+(/[A-Za-z0-9._/-]*)?$ ]] || die 'MICROPOLIS_SCORE_SERVER must be an https address'

tmp=$(mktemp -d)
push_config=
trap 'rm -rf "${tmp:?}" ${push_config:+"$push_config"}' EXIT

# every call names the project, whatever gcloud is set to
gc() { gcloud "$@" "--project=$project" --quiet; }

agreed=$yes
# asks once, before the first change
agree() {
  local answer=
  [ -z "$agreed" ] || return 0
  cat >&2 <<PLAN
This creates in the project $project, region $REGION, whatever of it is missing:
  - the APIs of Cloud Run, Scheduler, Secret Manager, Artifact Registry, Storage, Compute, IAM and budgets
  - the buckets $project-runs, -verdicts and -entries, without public access; runs and verdicts are
    deleted after 30 days, except games/
  - versions of the entries: replaced ones are kept for 7 days, deleted ones can be brought back for 7 more
  - the service accounts courier, replay and scheduler, with rights on single resources only
  - takes away every role on the project of these accounts and of the default account of Compute Engine
  - the secret $SECRET (without a key: you add it yourself)
  - the network $NETWORK without a way to the internet
  - the repository $REPOSITORY for the image, which is built here and pushed; only two images are kept
  - the jobs courier and replay, and a timer that starts the courier every six hours
  - a budget of 1 euro with notices
Go on? Answer yes:
PLAN
  read -r answer || true
  [ "$answer" = yes ] || die 'nothing more was changed'
  agreed=1
}
change() { # <arguments of gcloud...>
  agree
  gc "$@" >&2
}
exists() { gc "$@" >/dev/null 2>&1; } # <describe command...>

number=$(gc projects describe "$project" '--format=value(projectNumber)' 2>/dev/null) && [ -n "$number" ] ||
  die "there is no project $project, or you cannot see it; create it and its billing account yourself"

# the game for a new image is looked at before anything is changed
registry=$REGION-docker.pkg.dev
image=$registry/$project/$REPOSITORY/checker
digest=$(gc artifacts docker images describe "$image:latest" '--format=value(image_summary.digest)' \
  2>/dev/null) || digest=
jar=
if [ -z "$digest" ] || [ -n "$new_image" ]; then
  jar=$(checker_jar "$here/..")
fi

enabled=$(gc services list --enabled '--format=value(config.name)')
missing=()
for api in run cloudscheduler secretmanager artifactregistry storage compute iam cloudbilling billingbudgets; do
  grep -qxF "$api.googleapis.com" <<<"$enabled" || missing+=("$api.googleapis.com")
done
[ ${#missing[@]} -eq 0 ] || change services enable "${missing[@]}"

# Buckets. The entries keep replaced versions for 7 days, and deleted ones can be brought back for 7 more
# (soft delete), so a removed entry has left all of them after 14 days.
runs=$project-runs verdicts=$project-verdicts entries=$project-entries
jq -nc --argjson prefixes "$ID_PREFIXES" \
  '{rule: [{action: {type: "Delete"}, condition: {age: 30, matchesPrefix: $prefixes}}]}' >"$tmp/lifecycle.json"
jq -nc '{rule: [{action: {type: "Delete"}, condition: {daysSinceNoncurrentTime: 7}}]}' >"$tmp/versions.json"
for bucket in "$runs" "$verdicts" "$entries"; do
  if ! gc storage buckets describe "gs://$bucket" --raw --format=json >"$tmp/bucket" 2>/dev/null; then
    change storage buckets create "gs://$bucket" "--location=$REGION" --uniform-bucket-level-access \
      --public-access-prevention
    gc storage buckets describe "gs://$bucket" --raw --format=json >"$tmp/bucket"
  fi
  # names of buckets are shared by all of Google: never touch one of another project
  [ "$(jq -r .projectNumber "$tmp/bucket")" = "$number" ] || die "gs://$bucket belongs to another project"
  [ "$(jq -r '.location | ascii_downcase' "$tmp/bucket")" = "$REGION" ] || die "gs://$bucket is not in $REGION"
  jq -e '.iamConfiguration | .uniformBucketLevelAccess.enabled and .publicAccessPrevention == "enforced"' \
    "$tmp/bucket" >/dev/null ||
    change storage buckets update "gs://$bucket" --uniform-bucket-level-access --public-access-prevention
  if [ "$bucket" != "$entries" ] &&
    ! jq -e --slurpfile wanted "$tmp/lifecycle.json" '.lifecycle == $wanted[0]' "$tmp/bucket" >/dev/null; then
    change storage buckets update "gs://$bucket" "--lifecycle-file=$tmp/lifecycle.json"
  fi
  if [ "$bucket" = "$entries" ] &&
    ! jq -e --slurpfile wanted "$tmp/versions.json" '.versioning.enabled == true and .lifecycle == $wanted[0] and
      .softDeletePolicy.retentionDurationSeconds == "604800"' "$tmp/bucket" >/dev/null; then
    change storage buckets update "gs://$bucket" --versioning --soft-delete-duration=7d \
      "--lifecycle-file=$tmp/versions.json"
  fi
done

email() { echo "$1@$project.iam.gserviceaccount.com"; } # <account>
for account in courier replay scheduler; do
  exists iam service-accounts describe "$(email "$account")" ||
    change iam service-accounts create "$account" "--display-name=Micropolis score $account"
done

# no account of the checker, and not the default account, has a role on the whole project
gc projects get-iam-policy "$project" --format=json >"$tmp/policy"
for member in "$(email courier)" "$(email replay)" "$(email scheduler)" "$number-compute@developer.gserviceaccount.com"; do
  for role in $(jq -r --arg member "serviceAccount:$member" \
    '.bindings[]? | select(.members | index($member)) | .role' "$tmp/policy"); do
    change projects remove-iam-policy-binding "$project" "--member=serviceAccount:$member" "--role=$role"
  done
done

# binds exactly these roles of an account on one resource, and takes away any other
# <words of the command before get-iam-policy...> -- <resource> <account> [<role>...]
grant() {
  local command=() resource member role held try
  while [ "$1" != -- ]; do
    command+=("$1")
    shift
  done
  resource=$2 member=serviceAccount:$(email "$3")
  shift 3
  local options=()
  [ "${command[0]}" != run ] || options=("--region=$REGION")
  gc "${command[@]}" get-iam-policy "$resource" "${options[@]}" --format=json >"$tmp/policy"
  held=$(jq -r --arg member "$member" '.bindings[]? | select(.members | index($member)) | .role' "$tmp/policy")
  for role in $held; do
    [[ " $* " == *" ${role#roles/} "* ]] ||
      change "${command[@]}" remove-iam-policy-binding "$resource" "--member=$member" "--role=$role" \
        "${options[@]}"
  done
  for role in "$@"; do
    ! grep -qxF "roles/$role" <<<"$held" || continue
    agree
    # a new account is not known everywhere at once
    for try in 1 2 3 4 5 6; do
      ! gc "${command[@]}" add-iam-policy-binding "$resource" "--member=$member" "--role=roles/$role" \
        "${options[@]}" >/dev/null 2>"$tmp/error" || break
      [ "$try" -lt 6 ] || die "cannot grant roles/$role on $resource: $(cat "$tmp/error")"
      sleep 10
    done
  done
}

grant storage buckets -- "gs://$runs" courier storage.objectUser
grant storage buckets -- "gs://$verdicts" courier storage.objectUser
grant storage buckets -- "gs://$entries" courier storage.objectUser
grant storage buckets -- "gs://$runs" replay storage.objectViewer
# it replaces and removes its own marks, which objectCreator cannot
grant storage buckets -- "gs://$verdicts" replay storage.objectUser
grant storage buckets -- "gs://$entries" replay
for bucket in "$runs" "$verdicts" "$entries"; do
  grant storage buckets -- "gs://$bucket" scheduler
done

exists secrets describe "$SECRET" ||
  change secrets create "$SECRET" --replication-policy=user-managed "--locations=$REGION"
grant secrets -- "$SECRET" courier secretmanager.secretAccessor
grant secrets -- "$SECRET" replay
grant secrets -- "$SECRET" scheduler

# the network of the replay: Private Google Access reaches the buckets, and without a NAT nothing else
# of the internet is reachable
exists compute networks describe "$NETWORK" ||
  change compute networks create "$NETWORK" --subnet-mode=custom
routers=$(gc compute routers list "--filter=network~/$NETWORK\$" '--format=value(name)')
[ -z "$routers" ] || die "the network $NETWORK has a router ($routers), which may lead to the internet; remove it"
if private=$(gc compute networks subnets describe "$NETWORK" "--region=$REGION" \
  '--format=value(privateIpGoogleAccess)' 2>/dev/null); then
  [ "$private" = True ] ||
    change compute networks subnets update "$NETWORK" "--region=$REGION" --enable-private-ip-google-access
else
  change compute networks subnets create "$NETWORK" "--network=$NETWORK" "--region=$REGION" \
    --range=10.0.0.0/26 --enable-private-ip-google-access
fi

exists artifacts repositories describe "$REPOSITORY" "--location=$REGION" ||
  change artifacts repositories create "$REPOSITORY" "--location=$REGION" --repository-format=docker
gc artifacts repositories describe "$REPOSITORY" "--location=$REGION" --format=json >"$tmp/repository"
if ! jq -e '.cleanupPolicyDryRun != true and .cleanupPolicies["keep-two"].mostRecentVersions.keepCount == 2
  and .cleanupPolicies["delete-rest"] != null' "$tmp/repository" >/dev/null; then
  jq -nc '[{name: "keep-two", action: {type: "Keep"}, mostRecentVersions: {keepCount: 2}},
    {name: "delete-rest", action: {type: "Delete"}, condition: {tagState: "any"}}]' >"$tmp/cleanup.json"
  change artifacts repositories set-cleanup-policies "$REPOSITORY" "--location=$REGION" \
    "--policy=$tmp/cleanup.json" --no-dry-run
fi

# The image is built here and pushed, so that no other service builds it and needs rights.
if [ -z "$digest" ] || [ -n "$new_image" ]; then
  agree
  # one manifest an image, so that "the last two" are two images
  BUILDX_NO_DEFAULT_ATTESTATIONS=1 build_image "$here/.." "$jar" --platform linux/amd64 -t "$image:latest" >&2
  # its own folder for the sign-in, removed at the end; in the home folder, where a snap of Docker sees it
  push_config=$(mktemp -d "$HOME/micropolis-push.XXXXXX")
  gc auth print-access-token |
    docker --config "$push_config" login -u oauth2accesstoken --password-stdin "https://$registry" >&2
  docker --config "$push_config" push "$image:latest" >&2
  digest=$(gc artifacts docker images describe "$image:latest" '--format=value(image_summary.digest)')
fi
[[ $digest =~ ^sha256:[0-9a-f]{64}$ ]] || die "no digest of the image: $digest"

# A job is deployed again only when something of it changes: a label holds the sum of its options.
label() { # <job> <name>: of the job as it is now, or nothing
  gc run jobs describe "$1" "--region=$REGION" "--format=value(metadata.labels.$2)" 2>/dev/null || true
}
deploy() { # <job> <more labels or nothing> <options...>
  local job=$1 labels=$2 sum
  shift 2
  sum=$(printf '%s\n' "$@" | sha256sum | cut -c 1-40)
  [ "$(label "$job" setup)" = "$sum" ] ||
    change run jobs deploy "$job" "--region=$REGION" "--labels=setup=$sum${labels:+,$labels}" "$@"
}
volume() { # <mount path> <bucket> [readonly=true]
  echo "--add-volume=mount-path=$1,type=cloud-storage,bucket=$2,${3:+$3,}mount-options=$MOUNT_OPTIONS"
}
common=("--image=$image@$digest" --tasks=1 --max-retries=0 --cpu=1 --clear-volumes
  --clear-volume-mounts)

# the replay stops by itself after 540 seconds, before the limit
deploy replay '' "${common[@]}" "--service-account=$(email replay)" --memory=1Gi --task-timeout=10m \
  --args=replay,/runs,/verdicts "$(volume /runs "$runs" readonly=true)" "$(volume /verdicts "$verdicts")" \
  "--network=$NETWORK" "--subnet=$NETWORK" --vpc-egress=all-traffic
grant run jobs -- replay courier run.invoker run.viewer
grant run jobs -- replay replay
grant run jobs -- replay scheduler

key=
[ -n "$key_version" ] || key_version=$(label courier key)
key_version=${key_version:-1}
if exists secrets versions describe "$key_version" "--secret=$SECRET"; then
  key=1
  deploy courier "key=$key_version" "${common[@]}" "--service-account=$(email courier)" --memory=2Gi --task-timeout=15m \
    --args=cloud,/runs,/verdicts,/entries "$(volume /runs "$runs")" "$(volume /verdicts "$verdicts")" \
    "$(volume /entries "$entries")" \
    "--set-env-vars=MICROPOLIS_SCORE_SERVER=$server,MICROPOLIS_SCORE_KEY=$KEY_FILE,MICROPOLIS_REPLAY_JOB=replay" \
    "--set-secrets=$KEY_FILE=$SECRET:$key_version"
  # it asks whether another execution of itself runs
  grant run jobs -- courier courier run.viewer
  grant run jobs -- courier scheduler run.invoker
  grant run jobs -- courier replay

  timer=("--location=$REGION" "--schedule=$SCHEDULE" --time-zone=Etc/UTC
    "--uri=https://run.googleapis.com/v2/projects/$project/locations/$REGION/jobs/courier:run"
    --http-method=POST "--oauth-service-account-email=$(email scheduler)" --max-retry-attempts=0)
  sum=setup-$(printf '%s\n' "${timer[@]}" | sha256sum | cut -c 1-40)
  if described=$(gc scheduler jobs describe "$TIMER" "--location=$REGION" '--format=value(description)' \
    2>/dev/null); then
    [ "$described" = "$sum" ] || change scheduler jobs update http "$TIMER" "${timer[@]}" "--description=$sum"
  else
    change scheduler jobs create http "$TIMER" "${timer[@]}" "--description=$sum"
  fi
fi

# The budget only sends notices. Without rights on the billing account it is left to be done by hand.
budget=
account=$(gc billing projects describe "$project" '--format=value(billingAccountName)' 2>/dev/null) || account=
if [ -n "$account" ] && budgets=$(gc billing budgets list "--billing-account=${account#billingAccounts/}" \
  '--format=value(displayName)' 2>/dev/null); then
  if grep -qxF "$BUDGET" <<<"$budgets"; then
    budget=1
  else
    agree
    ! gc billing budgets create "--billing-account=${account#billingAccounts/}" "--display-name=$BUDGET" \
      --budget-amount=1EUR "--filter-projects=projects/$project" --threshold-rule=percent=0.5 \
      --threshold-rule=percent=0.9 --threshold-rule=percent=1.0 >&2 || budget=1
  fi
fi

say
say 'Left to be done by hand (../README.md, "The checker in the cloud"):'
if [ -z "$key" ]; then
  say "- Add the signing key (PKCS #8), then run this script again for the courier and the timer:"
  say "    gcloud secrets versions add $SECRET --data-file=<file of the key> --project=$project"
fi
[ -n "$budget" ] || say '- Create a budget of 1 euro a month with notices for the project (Billing, Budgets & alerts)'
say '- Create a spend cap of 1 euro a month for Cloud Run (Billing, Budgets & alerts); gcloud cannot'
say '- Turn on sign-in with a second factor for your Google account'
if [ -n "$key" ]; then
  say '- Only for the very first publish: once a run waits on the server, start the courier by hand:'
  say "    gcloud run jobs execute courier --region=$REGION --project=$project --wait \\"
  say '      --update-env-vars=MICROPOLIS_SCORE_FIRST_START=1'
fi
