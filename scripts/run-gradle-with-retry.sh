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

    # Preserve the failing Gradle log for CI artifact uploads and emit a concise annotation so
    # failures are diagnosable without downloading raw job logs.
    if [[ -d .ci-diagnostics || "${GITHUB_ACTIONS:-}" == "true" ]]; then
        mkdir -p .ci-diagnostics
        cp "$log_file" .ci-diagnostics/gradle-failure.txt
    fi
    if [[ "${GITHUB_ACTIONS:-}" == "true" ]]; then
        summary="$(awk '
            /^\* What went wrong:/ { cap = 1; next }
            cap && /^\* (Try|Exception is):/ { exit }
            cap && NF { lines[++n] = $0; if (n >= 5) exit }
            END {
                for (i = 1; i <= n; i++) {
                    printf "%s%s", (i > 1 ? " | " : ""), lines[i]
                }
            }
        ' "$log_file" | sed 's/^[[:space:]]*//; s/%/%25/g; s/\r//g')"
        if [[ -z "$summary" ]]; then
            summary="$(grep -v '^[[:space:]]*$' "$log_file" | tail -n 5 | tr '\n' '|' | sed 's/|$//; s/|/ | /g; s/%/%25/g; s/\r//g')"
        fi
        if [[ -n "$summary" ]]; then
            echo "::error::Gradle failed (exit ${status}): ${summary:0:600}"
        fi
    fi

    exit "$status"
done
