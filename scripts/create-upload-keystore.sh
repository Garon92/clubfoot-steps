#!/usr/bin/env bash
# Vytvoří klíč pro nahrávání do Google Play (upload key) a soubor keystore.properties pro Gradle.
# Creates the Google Play upload key and keystore.properties for Gradle.
#
#   scripts/create-upload-keystore.sh [cesta/k/upload.jks]
#
# Výchozí umístění klíče je mimo projekt: ~/.android-keys/clubfoot-steps-upload.jks
# keystore.properties i *.jks jsou v .gitignore – nikdy je necommitujte.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
KEYSTORE="${1:-$HOME/.android-keys/clubfoot-steps-upload.jks}"
PROPS="$ROOT/keystore.properties"
ALIAS="upload"

if ! command -v keytool >/dev/null 2>&1; then
  echo "Nenalezen keytool – nainstalujte JDK 17 nebo novější." >&2
  exit 1
fi
if [[ -e "$KEYSTORE" ]]; then
  echo "Klíč už existuje: $KEYSTORE (nepřepisuji ho)." >&2
  exit 1
fi
if [[ -e "$PROPS" ]]; then
  echo "Soubor $PROPS už existuje (nepřepisuji ho)." >&2
  exit 1
fi

echo "Heslo chraňte a uložte si ho (např. do správce hesel). Bez něj nepůjde vydat aktualizaci."
IFS= read -r -s -p "Heslo ke klíči (alespoň 8 znaků): " PASSWORD; echo
IFS= read -r -s -p "Heslo znovu: " PASSWORD_AGAIN; echo
if [[ "$PASSWORD" != "$PASSWORD_AGAIN" ]]; then
  echo "Hesla se neshodují." >&2
  exit 1
fi
if (( ${#PASSWORD} < 8 )); then
  echo "Heslo je příliš krátké." >&2
  exit 1
fi
if printf '%s' "$PASSWORD" | LC_ALL=C grep -q '[^ -~]'; then
  echo "Heslo smí obsahovat jen znaky bez diakritiky (písmena, číslice, mezery a běžné symboly)." >&2
  exit 1
fi
read -r -p "Jméno nebo přezdívka do certifikátu (není veřejné v obchodě): " OWNER
OWNER="$(printf '%s' "$OWNER" | tr -d ',=+<>#;"\\')"
OWNER="${OWNER:-Clubfoot Steps}"

mkdir -p "$(dirname "$KEYSTORE")"
chmod 700 "$(dirname "$KEYSTORE")"

# Hesla předáváme přes proměnnou prostředí, aby nebyla vidět v seznamu procesů.
export CFS_UPLOAD_PASSWORD="$PASSWORD"
keytool -genkeypair \
  -keystore "$KEYSTORE" -storetype PKCS12 \
  -alias "$ALIAS" -keyalg RSA -keysize 4096 -validity 10000 \
  -storepass:env CFS_UPLOAD_PASSWORD -keypass:env CFS_UPLOAD_PASSWORD \
  -dname "CN=$OWNER, O=Clubfoot Steps"
unset CFS_UPLOAD_PASSWORD
chmod 600 "$KEYSTORE"

# Hodnoty pro .properties: zpětné lomítko a mezera na začátku musí být escapované.
ESCAPED="${PASSWORD//\\/\\\\}"
[[ "$ESCAPED" == " "* ]] && ESCAPED="\\$ESCAPED"

umask 077
{
  echo "# Release signing for Gradle (UTF-8). Never commit this file."
  echo "storeFile=$KEYSTORE"
  echo "storePassword=$ESCAPED"
  echo "keyAlias=$ALIAS"
  echo "keyPassword=$ESCAPED"
} > "$PROPS"

echo
echo "Hotovo."
echo "  Klíč:        $KEYSTORE"
echo "  Nastavení:   $PROPS"
echo
echo "Další kroky:"
echo "  1. Zazálohujte soubor .jks a heslo na bezpečné místo."
echo "  2. ./gradlew :app:bundleRelease"
echo "  3. Nahrajte app/build/outputs/bundle/release/app-release.aab do Play Console."
