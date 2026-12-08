#!/usr/bin/env bash
set -euo pipefail

# Runs ./gradlew with automatic retries when a transient repository rate-limit (HTTP 429)
# or plugin download error occurs on a cold CI cache. Real compilation, test, or lint failures
# fail immediately without retrying. Callers under heavier repository pressure can raise
# GRADLE_RETRY_ATTEMPTS and GRADLE_RETRY_DELAY_SECONDS; the defaults keep the historic behavior.
max_attempts="${GRADLE_RETRY_ATTEMPTS:-2}"
retry_delay="${GRADLE_RETRY_DELAY_SECONDS:-20}"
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
        echo "::warning::Gradle failed due to transient repository rate-limiting (attempt $attempt/$max_attempts); retrying in ${retry_delay}s..."
        sleep "$retry_delay"
        attempt=$((attempt + 1))
        continue
    fi

    exit "$status"
done
