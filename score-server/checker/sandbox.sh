# shellcheck shell=bash
# The options of docker run of both containers of check-scores.sh, each in the array "sandbox".

# the folders are written by the user who runs the script; root is mapped to the user of the image
checker_user() {
  if [ "$(id -u)" -eq 0 ]; then echo 10001:10001; else echo "$(id -u):$(id -g)"; fi
}

# Docker installed as a snap starts no program with no-new-privileges; the variable leaves it out there.
# The image has no program that could gain rights (Dockerfile).
locked_down() { # <memory> <size of /tmp>
  sandbox=(--read-only --cap-drop ALL --user "$(checker_user)" --memory "$1" --memory-swap "$1"
    --pids-limit 256 --tmpfs "/tmp:rw,size=$2,mode=1777")
  [ "${MICROPOLIS_SCORE_WITHOUT_NNP:-}" = 1 ] || sandbox+=(--security-opt no-new-privileges)
}

# the replay: no network, the runs read-only and nothing else of the computer. Memory as of the job in the
# cloud (setup-cloud.sh); /tmp holds a copy of the game.
replay_sandbox() { # <runs> <verdicts>
  locked_down 1g 192m
  sandbox+=(--network none -v "$1:/runs:ro" -v "$2:/verdicts")
}

courier_sandbox() { # <runs> <verdicts> <entries> <key file> <network>
  # memory as of the job in the cloud; the JAR of a release is downloaded and stripped in /tmp
  locked_down 2g 1g
  sandbox+=(--network "$5" -v "$1:/runs" -v "$2:/verdicts" -v "$3:/entries"
    -v "$4:/run/score-key:ro" -e MICROPOLIS_SCORE_KEY=/run/score-key)
}
