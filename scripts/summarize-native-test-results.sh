#!/usr/bin/env bash
# Summarizes the JUnit XML of one or more Kotlin/Native test task result directories.
#
# By default the script fails when any directory did not run a test: no XML files, or a suite whose
# tests are all skipped (an empty filter, an unexpectedly skipped task, a missing test source set),
# so a native runtime job cannot look green while it executed nothing. The macOS root task writes
# one directory per module, which is why the script accepts several directories and prints one row
# per module plus a total row. Pass --report-only for a local run that only needs the counts.
set -euo pipefail

report_only="false"
results_dirs=()
dir_count=0
for argument in "$@"; do
    case "$argument" in
        --report-only)
            report_only="true"
            ;;
        -*)
            echo "Unknown option: $argument" >&2
            exit 2
            ;;
        *)
            results_dirs+=("$argument")
            dir_count=$((dir_count + 1))
            ;;
    esac
done

if [[ "$dir_count" -eq 0 ]]; then
    echo "Usage: $0 <test-results-directory> [<test-results-directory> ...] [--report-only]" >&2
    exit 2
fi

read_counts() {
    local directory="$1"
    local tests=0 failures=0 errors=0 skipped=0 suites=0
    local xml value attribute suite_line
    for xml in "$directory"/*.xml; do
        # `nullglob` would need an array, and older macOS Bash mishandles an empty array under
        # `set -u`; the existence check keeps the loop portable.
        [[ -e "$xml" ]] || continue
        suite_line="$(grep -m 1 '<testsuite ' "$xml" || true)"
        if [[ -z "$suite_line" ]]; then
            continue
        fi
        suites=$((suites + 1))
        for attribute in tests failures errors skipped; do
            value="$(printf '%s\n' "$suite_line" \
                | sed -nE "s/.*[[:space:]]${attribute}=\"([0-9]+)\".*/\1/p")"
            value="${value:-0}"
            case "$attribute" in
                tests) tests=$((tests + value)) ;;
                failures) failures=$((failures + value)) ;;
                errors) errors=$((errors + value)) ;;
                skipped) skipped=$((skipped + value)) ;;
            esac
        done
    done
    printf '%s %s %s %s %s\n' "$tests" "$failures" "$errors" "$skipped" "$suites"
}

directory_label() {
    local directory="$1"
    local label module_dir
    label="$(basename "$directory")"
    module_dir="${directory%/build/test-results/*}"
    if [[ "$module_dir" != "$directory" ]]; then
        label="$(basename "$module_dir"):${label}"
    fi
    printf '%s\n' "$label"
}

total_tests=0
total_failures=0
total_errors=0
total_skipped=0
total_suites=0

echo "| Native test task | Tests | Failures | Errors | Skipped |"
echo "|------------------|-------|----------|--------|---------|"

for directory in "${results_dirs[@]}"; do
    if [[ ! -d "$directory" ]]; then
        echo "No test results directory at '$directory'." >&2
        exit 1
    fi
    read -r tests failures errors skipped suites <<< "$(read_counts "$directory")"
    total_tests=$((total_tests + tests))
    total_failures=$((total_failures + failures))
    total_errors=$((total_errors + errors))
    total_skipped=$((total_skipped + skipped))
    total_suites=$((total_suites + suites))
    echo "| \`$(directory_label "$directory")\` | ${tests} | ${failures} | ${errors} | ${skipped} |"
    if [[ "$report_only" != "true" && $((tests - skipped)) -le 0 ]]; then
        echo "::error::No test executed in '$directory'; the native runtime claim is unverified." >&2
        exit 1
    fi
done

if [[ "$dir_count" -gt 1 ]]; then
    echo "| **Total** | **${total_tests}** | **${total_failures}** | **${total_errors}** | **${total_skipped}** |"
fi

executed=$((total_tests - total_skipped))
echo "Native test results from ${dir_count} directory/directories: ${total_tests} tests, ${executed} executed, ${total_failures} failures, ${total_errors} errors, ${total_skipped} skipped in ${total_suites} test suite(s)." >&2

if [[ "$report_only" != "true" && "$executed" -le 0 ]]; then
    echo "::error::No test executed in the supplied result directories; the native runtime claim is unverified." >&2
    exit 1
fi
