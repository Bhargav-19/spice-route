#!/usr/bin/env bash
set -uo pipefail

max_attempts=3
log_file="${MAVEN_LOG_FILE:-ci-logs/maven.log}"

if ! mkdir -p "$(dirname "$log_file")" || ! : > "$log_file"; then
  echo "Could not create Maven log file: $log_file" >&2
  exit 1
fi

for ((attempt = 1; attempt <= max_attempts; attempt++)); do
  attempt_log="$(mktemp)"
  mvn "$@" 2>&1 | tee "$attempt_log" | tee -a "$log_file"
  pipeline_status=("${PIPESTATUS[@]}")
  status=${pipeline_status[0]}

  if [[ ${pipeline_status[1]} -ne 0 || ${pipeline_status[2]} -ne 0 ]]; then
    echo "Could not write complete Maven logs to: $log_file" >&2
    rm -f "$attempt_log"
    exit 1
  fi

  if [[ $status -eq 0 ]]; then
    rm -f "$attempt_log"
    exit 0
  fi

  if [[ $attempt -eq $max_attempts ]] ||
    ! grep -Eiq 'status code: 429|too many requests' "$attempt_log"; then
    rm -f "$attempt_log"
    exit "$status"
  fi

  delay=$((attempt * 20))
  echo "Maven Central returned HTTP 429; retrying in ${delay}s (attempt $((attempt + 1))/${max_attempts})."
  rm -f "$attempt_log"
  sleep "$delay"
done
