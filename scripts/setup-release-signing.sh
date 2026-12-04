#!/usr/bin/env bash
# Podpisový klíč aplikace pro APK na GitHubu: jednou ho vytvoří, heslo uloží do Klíčenky v macOS
# a klíč s heslem předá GitHub Actions (tajné proměnné repozitáře). Každý push do main pak vydá
# podepsané APK. Stejný klíč podepisuje i balíčky nahrávané do Google Play (klíč pro nahrávání).
# The app's signing key for the APK on GitHub: creates it once, keeps the password in the macOS
# Keychain and gives both to GitHub Actions as repository secrets. It is also Google Play's upload key.
#
#   scripts/setup-release-signing.sh
#
# Heslo je náhodné a skript ho nikde nevypisuje. Když klíč i heslo už existují, skript jen znovu
# nastaví GitHub secrets. Soubor .jks i heslo si zálohujte: bez nich nepůjde vydat další verzi,
# kterou by šlo nainstalovat přes tu stávající (a GitHub tajné proměnné zpětně nevydá).
set -euo pipefail

REPO="${CFS_REPO:-Garon92/clubfoot-steps}"
KEYSTORE="${CFS_RELEASE_KEYSTORE:-$HOME/.android-keys/clubfoot-steps-release.jks}"
ALIAS="release"
SERVICE="clubfoot-steps-release-key"

fail() { echo "$*" >&2; exit 1; }

for tool in keytool security gh openssl base64; do
  command -v "$tool" >/dev/null 2>&1 || fail "Chybí nástroj: $tool"
done
gh auth status >/dev/null 2>&1 || fail "Nejdřív se přihlaste: gh auth login"

have_key=false
[[ -e "$KEYSTORE" ]] && have_key=true
have_password=false
security find-generic-password -s "$SERVICE" >/dev/null 2>&1 && have_password=true

if $have_key && $have_password; then
  echo "Klíč i heslo už existují, jen znovu nastavím GitHub secrets."
  PASSWORD="$(security find-generic-password -s "$SERVICE" -w)"
elif ! $have_key && ! $have_password; then
  # Klíč na GitHubu je druhá kopie a podepisuje každé vydání: nový by vydal APK, které nejde
  # nainstalovat přes ta stávající. Na novém Macu proto nejdřív obnovte klíč a heslo ze zálohy.
  if [[ "${CFS_REPLACE_GITHUB_KEY:-}" != 1 ]] \
      && gh secret list -R "$REPO" --json name -q '.[].name' | grep -qx CFS_RELEASE_KEYSTORE_BASE64; then
    fail "GitHub už podpisový klíč má a nový by nešel nainstalovat přes vydané verze. Nic neměním.
Obnovte ze zálohy soubor $KEYSTORE a heslo do Klíčenky (položka $SERVICE) a spusťte skript znovu."
  fi
  # 40 náhodných písmen a číslic (PKCS12 v Javě přijímá jen ASCII hesla).
  PASSWORD="$(openssl rand -base64 60 | LC_ALL=C tr -dc 'A-Za-z0-9' | cut -c1-40)"
  (( ${#PASSWORD} == 40 )) || fail "Nepodařilo se vygenerovat heslo."

  # Nejdřív heslo do Klíčenky, aby nevznikl klíč, ke kterému heslo chybí. Heslo jde přes
  # standardní vstup interaktivního režimu, ne přes příkazovou řádku (seznam procesů).
  printf 'add-generic-password -a %s -s %s -l %s -w %s\n' "${USER:-$(id -un)}" "$SERVICE" "$SERVICE" "$PASSWORD" \
    | security -i >/dev/null 2>&1 || true
  security find-generic-password -s "$SERVICE" >/dev/null 2>&1 \
    || fail "Heslo se nepodařilo uložit do Klíčenky. Nic dalšího se nezměnilo."

  mkdir -p "$(dirname "$KEYSTORE")"
  chmod 700 "$(dirname "$KEYSTORE")"
  if ! CFS_SIGNING_PASSWORD="$PASSWORD" keytool -genkeypair -keystore "$KEYSTORE" -storetype PKCS12 \
      -alias "$ALIAS" -keyalg RSA -keysize 4096 -validity 10000 \
      -storepass:env CFS_SIGNING_PASSWORD -keypass:env CFS_SIGNING_PASSWORD \
      -dname "CN=Clubfoot Steps, O=Garon92"; then
    security delete-generic-password -s "$SERVICE" >/dev/null 2>&1 || true
    rm -f "$KEYSTORE"
    fail "Klíč se nepodařilo vytvořit. Nic se nezměnilo."
  fi
  chmod 600 "$KEYSTORE"
else
  fail "Klíč ($KEYSTORE: $have_key) a heslo v Klíčence ($SERVICE: $have_password) nejsou v páru. Nic neměním."
fi

# Ověří, že heslo ke klíči sedí, a zjistí otisk certifikátu (je veřejný, slouží k ověření APK).
FINGERPRINT="$(CFS_SIGNING_PASSWORD="$PASSWORD" keytool -list -v -keystore "$KEYSTORE" -alias "$ALIAS" \
  -storepass:env CFS_SIGNING_PASSWORD | awk '/SHA256:/ {print $2; exit}')"
[[ -n "$FINGERPRINT" ]] || fail "Heslo z Klíčenky ke klíči nesedí."

# release.yml vydá jen APK podepsané certifikátem, který má zapsaný; jiný klíč na GitHub nepouštíme.
PINNED="$(sed -n 's/^ *CERT_SHA256: *\([0-9a-f]*\).*/\1/p' "$(dirname "$0")/../.github/workflows/release.yml" 2>/dev/null || true)"
if [[ -n "$PINNED" && "$(printf '%s' "$FINGERPRINT" | tr -d ':' | tr 'A-F' 'a-f')" != "$PINNED" ]]; then
  fail "Klíč $KEYSTORE nemá certifikát zapsaný v .github/workflows/release.yml (CERT_SHA256). Nic neměním."
fi

# Tajné proměnné GitHub Actions; hodnoty jdou přes standardní vstup.
base64 -i "$KEYSTORE" | gh secret set CFS_RELEASE_KEYSTORE_BASE64 -R "$REPO" >/dev/null
printf '%s' "$PASSWORD" | gh secret set CFS_RELEASE_KEYSTORE_PASSWORD -R "$REPO" >/dev/null
unset PASSWORD

echo "Hotovo."
echo "  Klíč:               $KEYSTORE (alias $ALIAS)"
echo "  Heslo:              Klíčenka, položka $SERVICE"
echo "  GitHub secrets:     $(gh secret list -R "$REPO" --json name -q '[.[].name] | join(", ")')"
echo "  Otisk certifikátu:  SHA-256 $FINGERPRINT"
echo
echo "Zálohujte soubor .jks i heslo (např. do správce hesel). Heslo zkopírujete do schránky příkazem:"
echo "  security find-generic-password -s $SERVICE -w | pbcopy"
