#!/usr/bin/env bash
# Waits for the BrowserStack Test Reporting & Analytics Quality Gate of the latest matching build
# and exits 0 only when it passed.
#
# Usage: quality-gate.sh <project_name> <build_name> <profile_label>
# Needs BROWSERSTACK_USERNAME and BROWSERSTACK_ACCESS_KEY in the environment (never passed as arguments).
# Optional: QG_MAX_ATTEMPTS (default 20), QG_POLL_SECONDS (default 30), BUILD_TAGS.
set -uo pipefail

project_name="${1:?project name required}"
build_name="${2:?build name required}"
profile_label="${3:-Quality Gate profile}"
max_attempts="${QG_MAX_ATTEMPTS:-20}"
poll_seconds="${QG_POLL_SECONDS:-30}"
build_tags="${BUILD_TAGS:-}"

: "${BROWSERSTACK_USERNAME:?BROWSERSTACK_USERNAME not set}"
: "${BROWSERSTACK_ACCESS_KEY:?BROWSERSTACK_ACCESS_KEY not set}"

api="https://api-automation.browserstack.com/ext/v1"
auth="${BROWSERSTACK_USERNAME}:${BROWSERSTACK_ACCESS_KEY}"

summary() {
  [ -n "${GITHUB_STEP_SUMMARY:-}" ] && printf '%s\n' "$1" >> "$GITHUB_STEP_SUMMARY"
  return 0
}

# The build reports can take a short while to show up after the run ends, so retry the lookup.
build_uuid=""
for attempt in 1 2 3 4 5 6; do
  response=$(curl -sS --retry 3 --connect-timeout 10 -u "$auth" -G "$api/builds/latest" \
    --data-urlencode "project_name=${project_name}" \
    --data-urlencode "build_name=${build_name}" \
    --data-urlencode "user_name=${BROWSERSTACK_USERNAME}" \
    ${build_tags:+--data-urlencode "build_tags=${build_tags}"} | perl -pe 's/[^[:print:]\n]//g')
  build_uuid=$(printf '%s' "$response" | jq -r '.build_id // empty' 2>/dev/null)
  [ -n "$build_uuid" ] && break
  echo "Build not found yet (attempt ${attempt}/6); retrying in 10s..."
  sleep 10
done

if [ -z "$build_uuid" ]; then
  echo "Could not find build '${build_name}' in project '${project_name}'. Check the credentials and the project/build names." >&2
  summary "### Quality Gate: ${profile_label}"
  summary "Build \`${build_name}\` in project \`${project_name}\` was not found."
  exit 1
fi
echo "Build id: ${build_uuid}"

# Poll until the gate analysis has finished.
status="running"
result=""
for attempt in $(seq 1 "$max_attempts"); do
  result=$(curl -sS --retry 3 --connect-timeout 10 -u "$auth" "$api/quality-gates/${build_uuid}")
  status=$(printf '%s' "$result" | jq -r '.status // "unknown"' 2>/dev/null)
  echo "Quality Gate status (${attempt}/${max_attempts}): ${status}"
  [ "$status" != "running" ] && break
  sleep "$poll_seconds"
done

echo "Quality Gate result:"
printf '%s\n' "$result" | jq . 2>/dev/null || printf '%s\n' "$result"

summary "### Quality Gate: ${profile_label}"
summary "- Project: \`${project_name}\`"
summary "- Build: \`${build_name}\`"
summary "- Status: **${status}**"

if [ "$status" = "passed" ]; then
  echo "Quality Gate passed."
  exit 0
fi

echo "Quality Gate did not pass (status: ${status})." >&2
exit 1
