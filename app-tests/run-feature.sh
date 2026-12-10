#!/usr/bin/env bash
# Runs one app feature through TestNG + Appium + the BrowserStack Java SDK (browserstack.yml style config).
# Usage: ./run-feature.sh <android|ios> <feature> [extra mvn args]
#   android features: full-flow gps otp biometric file-upload-download image-injection video-injection
#                     audio-injection network
#   ios features:     all full-flow
# Needs BROWSERSTACK_USERNAME / BROWSERSTACK_ACCESS_KEY and the uploaded app id in
# BROWSERSTACK_APP_URL (android) or BROWSERSTACK_IOS_APP_URL (ios).
set -euo pipefail
cd "$(dirname "$0")"

platform="${1:?platform required: android|ios}"
feature="${2:-full-flow}"
shift 2 || true

# The YAML configs reference these; give them safe defaults so they never stay as literal "${...}" text.
export BROWSERSTACK_LOCAL="${BROWSERSTACK_LOCAL:-false}"
export BUILD_NUMBER="${BUILD_NUMBER:-local}"

case "${platform}" in
  android)
    suite="testng-android-${feature}.xml"
    config="config/android.yml"
    [[ "${feature}" == "audio-injection" ]] && config="config/android-audio-injection.yml"
    ;;
  ios)
    [[ "${feature}" == "all" ]] && suite="testng-ios.xml" || suite="testng-ios-${feature}.xml"
    config="config/ios.yml"
    ;;
  *) echo "platform must be android or ios" >&2; exit 1 ;;
esac

[[ -f "src/test/resources/suites/${suite}" ]] || { echo "Unknown suite ${suite}" >&2; exit 1; }

exec mvn -B test -Dplatform="${platform}" -Dsuite="${suite}" -Dbstack.config="${config}" "$@"
