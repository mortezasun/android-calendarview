#!/usr/bin/env bash
# Installs the documented Android SDK packages on a macOS (or Linux) runner.
#
# GitHub's macOS image ships the Android SDK and accepted licenses, but not always the compile SDK
# this multi-module build needs, because the build configures the Android modules even when only a
# native task runs. sdkmanager is resolved from PATH first (android-actions/setup-android puts a
# versioned cmdline-tools bin directory there) and then from the SDK root, including versioned
# `cmdline-tools/<version>/bin` folders, so a missing toolchain fails with a clear message. Its
# output is kept in .ci-diagnostics for triage.
set -euo pipefail

sdk_root="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"

# Prefer a sdkmanager that is already on PATH and derive the SDK root from its location
# (`<root>/cmdline-tools/<version>/bin/sdkmanager`) when no root was exported.
sdk_manager=""
if command -v sdkmanager >/dev/null 2>&1; then
    sdk_manager="$(command -v sdkmanager)"
    if [[ -z "$sdk_root" ]]; then
        sdk_root="$(cd "$(dirname "$sdk_manager")/../../.." && pwd)"
    fi
fi

if [[ -z "$sdk_root" ]]; then
    case "$(uname -s)" in
        Darwin) sdk_root="$HOME/Library/Android/sdk" ;;
        *) sdk_root="$HOME/.android/sdk" ;;
    esac
fi

if [[ ! -d "$sdk_root" ]]; then
    echo "No Android SDK at '$sdk_root'. Set ANDROID_SDK_ROOT or ANDROID_HOME." >&2
    exit 1
fi

if [[ -z "$sdk_manager" ]]; then
    for candidate in \
        "$sdk_root/cmdline-tools/latest/bin/sdkmanager" \
        "$sdk_root/cmdline-tools/bin/sdkmanager" \
        "$sdk_root"/cmdline-tools/*/bin/sdkmanager \
        "$sdk_root/tools/bin/sdkmanager"; do
        # An unmatched glob stays literal and fails the -x check, so no nullglob is needed.
        if [[ -x "$candidate" ]]; then
            sdk_manager="$candidate"
            break
        fi
    done
fi
if [[ -z "$sdk_manager" ]]; then
    echo "sdkmanager was not found on PATH or under '$sdk_root/cmdline-tools' or '$sdk_root/tools'." >&2
    exit 1
fi

mkdir -p .ci-diagnostics
log_file=".ci-diagnostics/android-sdk.txt"

# The image normally has the licenses accepted; a closed `yes` pipe would fail under pipefail, so
# the result is advisory and the package install below is the real check.
{ yes | "$sdk_manager" --licenses >/dev/null 2>&1; } || true

"$sdk_manager" 'platform-tools' 'platforms;android-37.1' 'build-tools;36.0.0' 2>&1 | tee "$log_file"
if [[ ! -d "$sdk_root/platforms/android-37.1" ]]; then
    echo "platforms;android-37.1 is missing from '$sdk_root'." >&2
    exit 1
fi

if [[ -n "${GITHUB_ENV:-}" ]]; then
    for name in ANDROID_HOME ANDROID_SDK_ROOT; do
        if [[ -z "${!name:-}" ]]; then
            printf '%s=%s\n' "$name" "$sdk_root" >> "$GITHUB_ENV"
        fi
    done
fi
