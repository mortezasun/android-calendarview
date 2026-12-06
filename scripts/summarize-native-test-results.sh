#!/usr/bin/env bash
# Summarizes the JUnit XML of one Kotlin/Native test task.
#
# By default the script fails when no test actually executed: no result directory, no XML files, or
# a suite whose tests are all skipped (an empty filter, an unexpectedly skipped task, a missing test
# source set), so a native runtime job cannot look green while it executed nothing. Pass
# --report-only for a local run that only needs the counts.
set -euo pipefail

report_only="false"
results_dir=""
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
            if [[ -n "$results_dir" ]]; then
                echo "Only one test results directory is supported." >&2
                exit 2
            fi
            results_dir="$argument"
            ;;
    esac
done

if [[ -z "$results_dir" ]]; then
    echo "Usage: $0 <test-results-directory> [--report-only]" >&2
    exit 2
fi

if [[ ! -d "$results_dir" ]]; then
    echo "No test results directory at '$results_dir'." >&2
    exit 1
fi

label="$(basename "$results_dir")"
module_dir="${results_dir%/build/test-results/*}"
if [[ "$module_dir" != "$results_dir" ]]; then
    label="$(basename "$module_dir"):${label}"
fi

total_tests=0
total_failures=0
total_errors=0
total_skipped=0
suite_count=0

shopt -s nullglob
xml_files=("$results_dir"/*.xml)
shopt -u nullglob

for xml in "${xml_files[@]}"; do
    suite_line="$(grep -m 1 '<testsuite ' "$xml" || true)"
    if [[ -z "$suite_line" ]]; then
        continue
    fi
    suite_count=$((suite_count + 1))
    for attribute in tests failures errors skipped; do
        value="$(printf '%s\n' "$suite_line" \
            | sed -nE "s/.*[[:space:]]${attribute}=\"([0-9]+)\".*/\1/p")"
        value="${value:-0}"
        case "$attribute" in
            tests) total_tests=$((total_tests + value)) ;;
            failures) total_failures=$((total_failures + value)) ;;
            errors) total_errors=$((total_errors + value)) ;;
            skipped) total_skipped=$((total_skipped + value)) ;;
        esac
    done
done

executed=$((total_tests - total_skipped))
echo "| Native test task | Tests | Failures | Errors | Skipped |"
echo "|------------------|-------|----------|--------|---------|"
echo "| \`${label}\` | ${total_tests} | ${total_failures} | ${total_errors} | ${total_skipped} |"
echo "Native test results from '$results_dir': ${total_tests} tests, ${executed} executed, ${total_failures} failures, ${total_errors} errors, ${total_skipped} skipped in ${suite_count} test suite(s)." >&2

if [[ "$report_only" != "true" && "$executed" -le 0 ]]; then
    echo "::error::No test executed in '$results_dir'; the native runtime claim is unverified." >&2
    exit 1
fi
