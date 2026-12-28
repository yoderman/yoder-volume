#!/usr/bin/env bash
# Signs a built APK as the system, with Android's public "platform" test key, which the Atoto A5L
# is built with. The key is downloaded from Android's own source each time and is not kept here.
# Usage: ci/sign.sh unsigned.apk signed.apk
set -euo pipefail
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
base=https://android.googlesource.com/platform/build/+/refs/heads/pie-release/target/product/security
for file in platform.pk8 platform.x509.pem; do
  curl -sSf --retry 3 "$base/$file?format=TEXT" | base64 -d > "$work/$file"
done
tools=$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)
"$tools/zipalign" -f 4 "$1" "$work/aligned.apk"
"$tools/apksigner" sign --v2-signing-enabled true --key "$work/platform.pk8" \
  --cert "$work/platform.x509.pem" --out "$2" "$work/aligned.apk"
# The unit's own certificate. Anything else would not install.
"$tools/apksigner" verify --print-certs "$2" |
  grep -q c8a2e9bccf597c2fb6dc66bee293fc13f2fc47ec77bc6b2b0d52c11f51192ab8
