#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${ANDROID_HOME:?Set ANDROID_HOME}"
: "${ANDROID_KEYSTORE:?Set the absolute path to the original keystore}"
: "${ANDROID_STORE_PASSWORD:?Use a secure password source}"
: "${ANDROID_KEY_ALIAS:?Choose the existing alias}"
: "${ANDROID_KEY_PASSWORD:?Use a secure password source}"
./gradlew --no-daemon --no-configuration-cache "$@" testDebugUnitTest lintRelease assembleRelease bundleRelease
node tools/package.mjs
