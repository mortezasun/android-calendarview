#!/usr/bin/env bash
# Verifies that JitPack built the requested version and published every module.
#
# JitPack's artifact CDN returns transient 404s for cold modules while it rebuilds a cache entry,
# so polling the POMs is not a reliable release check. The build status API and the published
# build log are stable: they report whether the tag built and which module POMs were uploaded.
#
# Usage: bash scripts/check-jitpack-release.sh [version]
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERSION="${1:-$(sed -nE 's/^[[:space:]]*version = "([^"]+)"$/\1/p' "$ROOT/build.gradle.kts" | head -n 1)}"

if [[ -z "$VERSION" ]]; then
    echo "Could not determine the release version from build.gradle.kts." >&2
    exit 1
fi

STATUS_GROUP="com.github.mortezasun"
STATUS_REPO="android-calendarview"
PROJECT="com/github/mortezasun/android-calendarview"
MODULES=(
    library
    calendar-gregorian
    calendar-hijri
    calendar-solarHijri
    calendar-solarHijri-native
    calendar-chinese-native
    calendar-chinese-compose
    calendar-bom
)

# Glance first ships in 3.2.0; do not require it when rechecking 3.1.x.
if [[ "$VERSION" =~ ^([0-9]+)\.([0-9]+)\.([0-9]+)$ ]] &&
    (( 10#${BASH_REMATCH[1]} > 3 || (10#${BASH_REMATCH[1]} == 3 && 10#${BASH_REMATCH[2]} >= 2) )); then
    MODULES+=(calendar-glance)
fi

status_url="https://jitpack.io/api/builds/$STATUS_GROUP/$STATUS_REPO"
status="$(curl -fsS --max-time 30 "$status_url" | python3 -c '
import json
import sys

version = sys.argv[1]
try:
    payload = json.load(sys.stdin)
    print(payload["com.github.mortezasun"]["android-calendarview"].get(version, ""))
except (KeyError, TypeError, ValueError):
    print("")
' "$VERSION")"

if [[ -z "$status" ]]; then
    echo "::error::JitPack has no build entry for $VERSION."
    exit 1
fi
if [[ "$status" != "ok" ]]; then
    echo "::error::JitPack reports status '$status' for $VERSION (expected 'ok')."
    exit 1
fi
echo "JitPack build status for $VERSION: ok"

log_file="$(mktemp)"
trap 'rm -f "$log_file"' EXIT
curl -fsS --max-time 60 "https://jitpack.io/$PROJECT/$VERSION/build.log" -o "$log_file"

for module in "${MODULES[@]}"; do
    pom_path="$PROJECT/$module/$VERSION/$module-$VERSION.pom"
    if ! grep -Fq "$pom_path" "$log_file"; then
        echo "::error::JitPack did not publish $module $VERSION (missing $pom_path)."
        exit 1
    fi
    echo "OK $module $VERSION"
done

echo "JitPack published all ${#MODULES[@]} modules for $VERSION."
