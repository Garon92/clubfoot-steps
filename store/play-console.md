# Vydání na Google Play krok za krokem

Postup pro první vydání aplikace Clubfoot Steps na vlastním účtu vývojáře. Názvy položek v Play Console
se občas mírně mění – když něco nesedí, hledejte podobně pojmenovanou sekci.

## 0. Než začnete

- **Uzavřený test 12 testerů × 14 dní.** Osobní účty vývojáře založené po 13. 11. 2023 musí před vydáním
  do produkce mít uzavřený test, ve kterém je alespoň 12 testerů přihlášených nepřetržitě posledních 14 dní.
  Testery shánějte hned (text příspěvku je v [`testers-post-cs.md`](testers-post-cs.md)) a počítejte s rezervou
  15–20 lidí, kdyby se někdo odhlásil.
- U nových osobních účtů Google chce ověřit přístup ke skutečnému telefonu s Androidem (aplikace Play Console).
- **Název balíčku `app.clubfootsteps` už po prvním nahrání nejde změnit.**

## 1. Klíče (jen jednou, před prvním nahráním)

Google Play používá *Podepisování aplikací ve službě Google Play*: aplikaci pro telefony podepisuje
**podpisový klíč aplikace**, který drží Google, a vy do Play Console nahráváte balíčky podepsané
**klíčem pro nahrávání**.

**Podpisový klíč aplikace = stejný klíč jako u APK na GitHubu.** APK z GitHubu podepisuje klíč
`~/.android-keys/clubfoot-steps-release.jks` (vytvořil ho `scripts/setup-release-signing.sh`). Když ho Google
dostane jako podpisový klíč aplikace, verze z Google Play se nainstaluje přes APK z GitHubu a rodičům zůstanou
data. S klíčem vygenerovaným Googlem by museli APK odinstalovat a přišli by o záznamy (pokud si je předtím
nezálohují v aplikaci). **Rozhodnutí jde udělat jen při prvním vydání**, později už ne.

Postup (názvy v Play Console se mohou mírně lišit):

1. U první verze (krok 6) v části **Podepisování aplikací** zvolte **Změnit podpisový klíč aplikace** →
   **Exportovat a nahrát klíč z úložiště klíčů Java**.
2. Stáhněte nástroj PEPK a šifrovací klíč, které stránka nabídne, a spusťte příkaz, který ukáže, s těmito údaji:
   `--keystore=$HOME/.android-keys/clubfoot-steps-release.jks --alias=release`. Na heslo se zeptá; zkopírujete
   ho z Klíčenky příkazem `security find-generic-password -s clubfoot-steps-release-key -w | pbcopy`.
3. Nahrajte vzniklý soubor ZIP.

**Klíč pro nahrávání** vytvořte zvlášť (je bezpečnější než nahrávat podpisovým klíčem):

```bash
scripts/create-upload-keystore.sh
keytool -export -rfc -keystore ~/.android-keys/clubfoot-steps-upload.jks -alias upload -file upload_certificate.pem
```

Skript se zeptá na heslo a vytvoří `~/.android-keys/clubfoot-steps-upload.jks` a v projektu soubor
`keystore.properties` (je v `.gitignore`, do gitu se nedostane). Soubor `upload_certificate.pem` nahrajte
v Play Console jako certifikát klíče pro nahrávání.

- Oba soubory `.jks` i hesla si **zálohujte** (správce hesel, šifrovaný disk). Ztracený klíč pro nahrávání jde
  přes podporu Play Console resetovat, ztracený podpisový klíč APK z GitHubu nahradit nejde.
- **Ověření vývojářů Androidu.** Od roku 2027 (přesné datum Google zatím neuvedl) budou certifikované telefony
  instalovat jen aplikace zaregistrované ověřeným vývojářem, a to i mimo Google Play. Aplikace na Google Play
  se většinou zaregistrují samy. APK z GitHubu zaregistrujte v Play Console jako aplikaci šířenou mimo Google Play:
  název balíčku `app.clubfootsteps` a otisk certifikátu SHA-256 z README. Neregistrované APK půjde nainstalovat
  jen zvláštním postupem s 24hodinovým čekáním nebo přes adb.
  Podrobnosti: <https://developer.android.com/developer-verification/guides>

## 2. Sestavení balíčku

```bash
./gradlew :app:bundleRelease
```

Výsledek: `app/build/outputs/bundle/release/app-release.aab`. `versionCode` se počítá sám (počet commitů),
takže každý novější commit má vyšší číslo. Před větší změnou zvyšte v `app/build.gradle.kts` hodnotu
`versionName` (např. `1.0.1`).

## 3. Vytvoření aplikace

Play Console → **Vytvořit aplikaci**:

- Název: `Clubfoot Steps`
- Výchozí jazyk: čeština – cs-CZ
- Aplikace / hra: **Aplikace**
- Zdarma / placená: **Zdarma** (později nejde změnit na placenou)
- Potvrďte zásady pro vývojáře a exportní předpisy USA.

## 4. Obsah aplikace (Zásady → Obsah aplikace)

| Sekce | Odpověď |
|---|---|
| Zásady ochrany soukromí | `https://garon92.github.io/clubfoot-steps/privacy.html` |
| Přístup k aplikaci | Všechny funkce jsou dostupné bez zvláštního přístupu (žádné přihlášení). |
| Reklamy | Ne, aplikace neobsahuje reklamy. |
| Hodnocení obsahu | Dotazník IARC: kategorie „Všechny ostatní typy aplikací“. Násilí, sexualita, vulgarismy, drogy, hazard, komunikace mezi uživateli, sdílení polohy, nákupy → všude **Ne**. Výsledek bude PEGI 3 / Everyone. |
| Cílová skupina a obsah | Věk **18 a více** (aplikace je pro rodiče). Na otázku, zda aplikace může lákat děti, odpovězte **Ne**. |
| Zpravodajská aplikace | Ne |
| Bezpečnost dat | „Shromažďuje nebo sdílí aplikace některé z požadovaných typů uživatelských dat?“ → **Ne**. Aplikace nemá oprávnění k internetu, data nikdy neopustí telefon její zásluhou. V náhledu pak bude „Žádná data nejsou shromažďována ani sdílena“. |
| Zdravotní aplikace | Formulář je povinný. Zvolte kategorii, která nejlépe odpovídá sledování léčby (např. správa léčby či onemocnění), a uveďte, že aplikace není zdravotnický prostředek. |
| Reklamní ID | Aplikace reklamní ID nepoužívá. |
| Vládní aplikace / finanční funkce | Ne / žádné |

## 5. Hlavní záznam v obchodu

- Texty: [`listing-cs.md`](listing-cs.md), anglický překlad [`listing-en.md`](listing-en.md)
  (Spravovat překlady → angličtina – en-US).
- Grafika: ikona `graphics/icon-512.png`, hlavní obrázek `graphics/feature-graphic-cs.png` (pro angličtinu `-en`),
  snímky obrazovky telefonu `screenshots/cs/` a `screenshots/en/`.
- Kategorie: **Rodičovství** (alternativně Medicína). Kontaktní e-mail je povinný a veřejný.

## 6. Uzavřený test

1. **Testování → Uzavřené testování** → vytvořte stopu (např. „Rodiče“).
2. **Testeři**: seznam e-mailů (účty Google, na kterých mají testeři Google Play) nebo skupina Google.
3. **Vytvořit verzi** → nahrajte `app-release.aab`, vyplňte „Co je nového“ a odešlete ke kontrole.
4. Po schválení pošlete testerům **odkaz pro přihlášení k testování**. Každý musí odkaz otevřít, potvrdit
   „Stát se testerem“ a nainstalovat aplikaci z Google Play.
5. Hlídejte, ať je přihlášeno alespoň 12 lidí po celých 14 dní. Testerům řekněte, ať aplikaci opravdu používají
   a napíšou, co jim chybí – Google se při žádosti ptá, jak test probíhal.

Opravy během testu: commitněte opravu, sestavte nový AAB (`versionCode` se zvýší sám) a nahrajte ho do stejné stopy.

Než se sejde 12 testerů, můžete použít **interní testování** (Testování → Interní testování): až 100 lidí
podle e-mailu, bez 14denní lhůty a obvykle bez dlouhé kontroly. Do podmínky pro produkci se ale nepočítá.

## 7. Produkce

Po 14 dnech: **Přehled → Požádat o přístup do produkce** (krátký dotazník o testu). Po schválení:
**Produkce → Vytvořit verzi** → přidejte verzi z uzavřeného testu, vyberte země (Česko, Slovensko nebo
všechny) a odešlete ke kontrole. První kontrola může trvat i několik dní.

## 8. Užitečné odkazy

- Nápověda k testování pro nové osobní účty: <https://support.google.com/googleplay/android-developer/answer/14151465>
- Bezpečnost dat: <https://support.google.com/googleplay/android-developer/answer/10787469>
