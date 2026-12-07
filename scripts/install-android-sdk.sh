#!/usr/bin/env bash
# Installs the documented Android SDK packages on a macOS (or Linux) runner.
#
# GitHub's macOS image ships the Android SDK and accepted licenses, but not always the compile SDK
# this multi-module build needs, because the build configures the Android modules even when only a
# native task runs. sdkmanager is resolved from the SDK root instead of PATH so a missing toolchain
# fails with a clear message, and its output is kept in .ci-diagnostics for triage.
set -euo pipefail

sdk_root="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/Library/Android/sdk}}"
if [[ ! -d "$sdk_root" ]]; then
    echo "No Android SDK at '$sdk_root'. Set ANDROID_SDK_ROOT or ANDROID_HOME." >&2
    exit 1
fi

sdk_manager=""
for candidate in \
    "$sdk_root/cmdline-tools/latest/bin/sdkmanager" \
    "$sdk_root/cmdline-tools/bin/sdkmanager" \
    "$sdk_root/tools/bin/sdkmanager"; do
    if [[ -x "$candidate" ]]; then
        sdk_manager="$candidate"
        break
    fi
done
if [[ -z "$sdk_manager" ]]; then
    echo "sdkmanager was not found under '$sdk_root/cmdline-tools' or '$sdk_root/tools'." >&2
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
