#!/usr/bin/env bash
# Sestaví podepsané APK na tomto Macu stejným klíčem, jakým podepisuje GitHub Actions
# (klíč a heslo připraví scripts/setup-release-signing.sh).
# Builds the signed release APK locally with the same key GitHub Actions uses.
#
#   scripts/build-release.sh
#   scripts/build-release.sh :app:bundleRelease   # i AAB pro Google Play / also the AAB for Google Play
#
# Výsledek: app/build/outputs/apk/release/app-release.apk
#           (a app/build/outputs/bundle/release/app-release.aab)
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
KEYSTORE="${CFS_RELEASE_KEYSTORE:-$HOME/.android-keys/clubfoot-steps-release.jks}"
SERVICE="clubfoot-steps-release-key"

[[ -e "$KEYSTORE" ]] || { echo "Chybí klíč $KEYSTORE – spusťte scripts/setup-release-signing.sh." >&2; exit 1; }
PASSWORD="$(security find-generic-password -s "$SERVICE" -w)" \
  || { echo "V Klíčence chybí heslo $SERVICE." >&2; exit 1; }

cd "$ROOT"
CFS_KEYSTORE_FILE="$KEYSTORE" CFS_KEY_ALIAS=release \
CFS_KEYSTORE_PASSWORD="$PASSWORD" CFS_KEY_PASSWORD="$PASSWORD" \
  ./gradlew --console=plain :app:assembleRelease "$@"
unset PASSWORD

# Stejná kontrola jako v release.yml: přes vydané verze se nainstaluje jen APK s certifikátem CERT_SHA256.
# The same check as release.yml: only an APK with the pinned certificate installs over the published ones.
APK="$ROOT/app/build/outputs/apk/release/app-release.apk"
PINNED="$(sed -n 's/^ *CERT_SHA256: *\([0-9a-f]*\).*/\1/p' "$ROOT/.github/workflows/release.yml")"
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$(sed -n 's/^sdk\.dir=//p' "$ROOT/local.properties" 2>/dev/null)}}"
APKSIGNER="$(ls -d "$SDK"/build-tools/*/apksigner 2>/dev/null | sort -V | tail -1)"
[[ -n "$PINNED" && -x "$APKSIGNER" ]] \
  || { echo "Podpis nejde ověřit: chybí CERT_SHA256 v release.yml nebo apksigner v Android SDK." >&2; exit 1; }
if ! "$APKSIGNER" verify --print-certs "$APK" | grep -q "certificate SHA-256 digest: $PINNED"; then
  rm -f "$APK"
  echo "APK nebylo podepsané klíčem vydaných verzí (CERT_SHA256 v release.yml), proto je smazané." >&2
  exit 1
fi
echo "APK: $APK (podpis ověřen)"
