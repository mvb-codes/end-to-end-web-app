#!/usr/bin/env bash
# Runs one web feature through TestNG + the BrowserStack Java SDK (browserstack.yml style config).
# Usage: ./run-feature.sh <feature> [extra mvn args]
#   features: default accessibility apple-pay audio-injection camera-injection file gps iframe
#             ip-geolocation network permissions self-healing timezone visual-regression
# Credentials come from BROWSERSTACK_USERNAME / BROWSERSTACK_ACCESS_KEY (never passed on the command line).
set -euo pipefail
cd "$(dirname "$0")"

feature="${1:-default}"
shift || true

# The YAML configs reference these; give them safe defaults so they never stay as literal "${...}" text.
export BROWSERSTACK_LOCAL="${BROWSERSTACK_LOCAL:-false}"
export BUILD_NUMBER="${BUILD_NUMBER:-local}"

if [[ ! -f "config/${feature}.yml" || ! -f "src/test/resources/suites/testng-${feature}.xml" ]]; then
  echo "Unknown feature '${feature}': need config/${feature}.yml and src/test/resources/suites/testng-${feature}.xml" >&2
  exit 1
fi

# Media-injection features need the sample uploaded first; the SDK reads the resulting URL from the env.
case "${feature}" in
  audio-injection) export BROWSERSTACK_AUDIO_URL="${BROWSERSTACK_AUDIO_URL:-$(node scripts/upload-audio-media.js)}" ;;
  camera-injection) export BROWSERSTACK_CAMERA_URL="${BROWSERSTACK_CAMERA_URL:-$(node scripts/upload-camera-media.js)}" ;;
esac

exec mvn -B test -Dsuite="testng-${feature}.xml" -Dbstack.config="config/${feature}.yml" "$@"
