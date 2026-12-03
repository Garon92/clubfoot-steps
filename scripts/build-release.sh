#!/usr/bin/env bash
# Sestaví podepsané APK na tomto Macu stejným klíčem, jakým podepisuje GitHub Actions
# (klíč a heslo připraví scripts/setup-release-signing.sh).
# Builds the signed release APK locally with the same key GitHub Actions uses.
#
#   scripts/build-release.sh
#
# Výsledek: app/build/outputs/apk/release/app-release.apk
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
echo "APK: $ROOT/app/build/outputs/apk/release/app-release.apk"
