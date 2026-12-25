#!/usr/bin/env bash
# Stands for gcloud in the test of setup-cloud.sh: records its calls and plays a project from the files of
# $FAKE_STATE. A command it does not know fails and is recorded as UNKNOWN.
set -euo pipefail
state=${FAKE_STATE:?}
echo "gcloud $*" >>"$state/calls"

words=()
declare -A flag=()
for argument in "$@"; do
  case $argument in
    --*=*)
      name=${argument%%=*}
      flag[${name#--}]+=${argument#*=}
      ;;
    --*) flag[${argument#--}]=yes ;;
    *) words+=("$argument") ;;
  esac
done
command="${words[*]}"
last=${words[-1]}

have() { [ -f "$state/$1" ] || exit 1; }
policy() { cat "$state/iam-$1" 2>/dev/null || echo '{"bindings":[]}'; } # <resource>
bind() { # <resource>
  policy "$1" | jq -c --arg member "${flag[member]}" --arg role "${flag[role]}" \
    '.bindings |= (. + [{role: $role, members: [$member]}])' >"$state/iam.new"
  mv "$state/iam.new" "$state/iam-$1"
}
unbind() { # <resource>
  policy "$1" | jq -c --arg member "${flag[member]}" --arg role "${flag[role]}" \
    '.bindings |= [.[] | if .role == $role then .members -= [$member] else . end | select(.members | length > 0)]' \
    >"$state/iam.new"
  mv "$state/iam.new" "$state/iam-$1"
}
# iam <resource>: the three commands on a policy
iam() {
  case $command in
    *get-iam-policy*) policy "$1" ;;
    *add-iam-policy-binding*) bind "$1" ;;
    *remove-iam-policy-binding*) unbind "$1" ;;
  esac
}

case $command in
  'projects describe '*)
    [ "$last" = "$(cat "$state/project")" ] || exit 1
    echo 424242
    ;;
  'projects get-iam-policy '* | 'projects add-iam-policy-binding '* | 'projects remove-iam-policy-binding '*)
    iam project
    ;;
  'services list') cat "$state/apis" 2>/dev/null || true ;;
  'services enable '*)
    printf '%s\n' "${words[@]:2}" >>"$state/apis"
    ;;
  'storage rsync '*)
    cp -R "$state/objects-${words[2]#gs://}/." "${words[3]}"
    ;;
  'storage buckets describe '*)
    have "bucket-${last#gs://}"
    cat "$state/bucket-${last#gs://}"
    ;;
  'storage buckets create '*)
    jq -nc --arg location "${flag[location]^^}" '{projectNumber: "424242", location: $location,
      iamConfiguration: {uniformBucketLevelAccess: {enabled: true}, publicAccessPrevention: "enforced"}}' \
      >"$state/bucket-${last#gs://}"
    ;;
  'storage buckets update '*)
    bucket=$state/bucket-${last#gs://}
    change=.
    [ -z "${flag[versioning]:-}" ] || change+=' | .versioning.enabled = true'
    [ -z "${flag[soft-delete-duration]:-}" ] || {
      [ "${flag[soft-delete-duration]}" = 7d ] || exit 99
      change+=' | .softDeletePolicy.retentionDurationSeconds = "604800"'
    }
    if [ -n "${flag[lifecycle-file]:-}" ]; then
      change+=" | .lifecycle = $(jq -c . "${flag[lifecycle-file]}")"
    fi
    jq -c "$change" "$bucket" >"$state/bucket.new"
    mv "$state/bucket.new" "$bucket"
    ;;
  'storage buckets '*-iam-policy*)
    iam "bucket-${words[3]#gs://}"
    ;;
  'iam service-accounts describe '*) have "account-${last%%@*}" ;;
  'iam service-accounts create '*)
    # the rule of Google for the id of an account
    [[ $last =~ ^[a-z][a-z0-9-]{4,28}[a-z0-9]$ ]] || {
      echo "INVALID_ARGUMENT: The account ID \"$last\" does not have a length between 6 and 30." >&2
      exit 1
    }
    : >"$state/account-$last"
    ;;
  'secrets describe '*) have "secret-$last" ;;
  'secrets create '*) : >"$state/secret-$last" ;;
  'secrets versions describe '*)
    have "secret-version-$last"
    echo ENABLED
    ;;
  'secrets '*-iam-policy*) iam "secret-${words[2]}" ;;
  'compute networks subnets describe '*)
    have "subnet-$last"
    echo True
    ;;
  'compute networks subnets create '*) : >"$state/subnet-$last" ;;
  'compute networks describe '*) have "network-$last" ;;
  'compute networks create '*) : >"$state/network-$last" ;;
  'compute routers list') cat "$state/routers" 2>/dev/null || true ;;
  'artifacts repositories describe '*)
    have "repository-$last"
    cat "$state/repository-$last"
    ;;
  'artifacts repositories create '*) echo '{}' >"$state/repository-$last" ;;
  'artifacts repositories set-cleanup-policies '*)
    jq -c '{cleanupPolicies: (map({key: .name, value: .}) | from_entries)}' "${flag[policy]}" \
      >"$state/repository-$last"
    ;;
  'artifacts docker images describe '*)
    have image
    cat "$state/image"
    ;;
  'auth print-access-token') echo SECRET-ACCESS-TOKEN ;;
  'run jobs describe '*)
    have "job-$last"
    label=${flag[format]#"value(metadata.labels."}
    tr ',' '\n' <"$state/job-$last" | sed -n "s/^${label%)}=//p"
    ;;
  'run jobs deploy '*)
    # a mount of a secret outlives its volume, and gcloud then refuses to mount the secret there again
    if [ -f "$state/job-$last" ] && [ -n "${flag[clear-volumes]:-}" ] && [ -n "${flag[set-secrets]:-}" ] &&
      [ -z "${flag[clear-volume-mounts]:-}" ]; then
      echo 'ERROR: Cannot update mount [/secrets] because its mounted volume is of a different source type.' >&2
      exit 1
    fi
    echo "${flag[labels]}" >"$state/job-$last"
    ;;
  'run jobs '*-iam-policy*) iam "job-${words[3]}" ;;
  'scheduler jobs describe '*)
    have "timer-$last"
    cat "$state/timer-$last"
    ;;
  'scheduler jobs create http '* | 'scheduler jobs update http '*)
    echo "${flag[description]}" >"$state/timer-$last"
    ;;
  'billing projects describe '*) echo billingAccounts/000000-000000-000000 ;;
  'billing budgets list') cat "$state/budgets" 2>/dev/null || true ;;
  'billing budgets create') echo "${flag[display-name]}" >>"$state/budgets" ;;
  *)
    echo "UNKNOWN $command" >>"$state/calls"
    exit 99
    ;;
esac
