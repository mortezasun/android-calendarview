#!/usr/bin/env bash
set -euo pipefail

# Runs ./gradlew with one automatic retry when a transient repository rate-limit (HTTP 429)
# or plugin download error occurs on a cold CI cache. Real compilation, test, or lint failures
# fail immediately without retrying.
max_attempts=2
attempt=1
log_file="$(mktemp)"
trap 'rm -f "$log_file"' EXIT

while true; do
    set +e
    bash ./gradlew "$@" 2>&1 | tee "$log_file"
    status=${PIPESTATUS[0]}
    set -e

    if [[ "$status" -eq 0 ]]; then
        exit 0
    fi

    if [[ "$attempt" -lt "$max_attempts" ]] && grep -qE "status code 429|HTTP 429|Too Many Requests|UnknownPluginException" "$log_file"; then
        echo "::warning::Gradle failed due to transient repository rate-limiting (attempt $attempt/$max_attempts); retrying in 20s..."
        sleep 20
        attempt=$((attempt + 1))
        continue
    fi

    exit "$status"
done
