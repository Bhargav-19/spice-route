#!/usr/bin/env bash
set -uo pipefail

max_attempts=3

for ((attempt = 1; attempt <= max_attempts; attempt++)); do
  log_file="$(mktemp)"
  mvn "$@" 2>&1 | tee "$log_file"
  status=${PIPESTATUS[0]}

  if [[ $status -eq 0 ]]; then
    rm -f "$log_file"
    exit 0
  fi

  if [[ $attempt -eq $max_attempts ]] ||
    ! grep -Eiq 'status code: 429|too many requests' "$log_file"; then
    rm -f "$log_file"
    exit "$status"
  fi

  delay=$((attempt * 20))
  echo "Maven Central returned HTTP 429; retrying in ${delay}s (attempt $((attempt + 1))/${max_attempts})."
  rm -f "$log_file"
  sleep "$delay"
done
