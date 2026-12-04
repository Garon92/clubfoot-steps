# Google Play: nastavení a vydání nové verze

Jak je Clubfoot Steps nastavená v Play Console a jak vydat novou verzi. Názvy položek v Play Console se občas
mírně mění – když něco nesedí, hledejte podobně pojmenovanou sekci.

## 0. Pravidla účtu

- **Uzavřený test 12 testerů × 14 dní.** Osobní účty vývojáře založené po 13. 11. 2023 musí před vydáním
  do produkce mít uzavřený test, ve kterém je alespoň 12 testerů přihlášených nepřetržitě posledních 14 dní.
  Počítejte s rezervou 15–20 lidí, kdyby se někdo odhlásil. Text příspěvku pro nábor je
  v [`testers-post-cs.md`](testers-post-cs.md).
- **Název balíčku `app.clubfootsteps` už nejde změnit.**
- Kontaktní e-mail u aplikace je e-mail účtu vývojáře a v obchodě je veřejný.

## 1. Podepisování

- **Podpisový klíč aplikace vytvořil a drží Google** (Integrita aplikace → Podepisování aplikací). Verze
  z Google Play je proto podepsaná jiným klíčem než APK z GitHubu a jedna se nenainstaluje přes druhou.
- **Klíčem pro nahrávání je klíč APK z GitHubu** (`~/.android-keys/clubfoot-steps-release.jks`, otisk SHA-256
  v README). Play Console ho převzala z první nahrané verze a balíček podepsaný jiným klíčem odmítne. Kdyby se
  klíč ztratil nebo unikl, klíč pro nahrávání jde resetovat přes podporu Play Console.
- **Přechod z APK na Google Play** (týká se i testerů, kteří mají APK z GitHubu): v aplikaci Nastavení →
  *Zálohovat data*, aplikaci odinstalovat, nainstalovat ji z Google Play a v Nastavení zvolit *Obnovit ze zálohy*.
- **Ověření vývojářů Androidu.** Od roku 2027 (přesné datum Google zatím neuvedl) budou certifikované telefony
  instalovat jen aplikace zaregistrované ověřeným vývojářem, a to i mimo Google Play. Verze z Google Play se
  zaregistruje sama. APK z GitHubu je podepsané jiným klíčem, proto k balíčku `app.clubfootsteps` zaregistrujte
  v Play Console i otisk jeho certifikátu SHA-256 z README. Neregistrované APK půjde nainstalovat jen zvláštním
  postupem s 24hodinovým čekáním nebo přes adb.
  Podrobnosti: <https://developer.android.com/developer-verification/guides>

## 2. Nová verze

1. Commitněte změny. `versionCode` je počet commitů a zvýší se sám; před větší změnou zvyšte
   v `app/build.gradle.kts` hodnotu `versionName` (např. `1.0.1`).
2. Sestavte podepsaný balíček (klíč i heslo vezme skript sám z Klíčenky a ověří certifikát):

   ```bash
   scripts/build-release.sh :app:bundleRelease
   ```

   Výsledek: `app/build/outputs/bundle/release/app-release.aab`. Každý `versionCode` jde do Play Console nahrát
   jen jednou, nový balíček proto vždy sestavte z novějšího commitu.
3. Play Console → stopa testu (později **Produkce**) → **Vytvořit verzi** → nahrajte AAB a vyplňte poznámky
   k verzi: napište je do `listings/<jazyk>/changelogs/<versionCode>.txt` a vložte výstup
   `python3 store/tools/release_notes.py <versionCode>` (všechny jazyky naráz).
4. Projděte souhrn verze, uložte ji a odešlete ke kontrole. Upozornění, že App Bundle obsahuje nativní kód
   a nenahráli jste ladicí symboly (nativní kód je z knihoven AndroidX), je jen doporučení.

## 3. Aplikace a záznam v obchodu

- Název **Clubfoot Steps**, aplikace, zdarma.
- Výchozí jazyk **angličtina – en-US**, překlady do všech dalších jazyků aplikace (a jejich variant, viz
  [`README.md`](README.md)). Telefon v jazyce bez překladu ukáže anglický záznam. Texty jsou v [`listings/`](listings/).
- Texty všech jazyků jdou nahrát najednou přes **Import překladů pomocí AI** na stránce záznamu. Import ale
  vynechá jazyky, které mají stejný text jako jiný jazyk (ty pak přidejte přes *Spravovat jazyky*), a v perštině
  a hindštině změnil pár znaků. Po importu proto texty porovnejte se soubory v `listings/`.
- Grafika: ikona `graphics/icon-512.png`, hlavní obrázek `graphics/feature-graphic-en.png` a `-cs.png`,
  snímky telefonu `screenshots/en/` a `screenshots/cs/`. Překlad bez vlastní grafiky přebírá anglickou.
- Kategorie **Pro rodiče**, web `https://garon92.github.io/clubfoot-steps/`.
- Na podklady vytvořené umělou inteligencí se Play ptá při každém uložení záznamu: **Neoznačovat podklady**
  (ikonu a hlavní obrázek kreslí skript z vektorové ikony aplikace, snímky jsou ze skutečné aplikace).
- Automatický překlad záznamu ani automatická ochrana nejsou zapnuté.

## 4. Obsah aplikace (Zásady → Obsah aplikace)

| Sekce | Odpověď |
|---|---|
| Zásady ochrany soukromí | `https://garon92.github.io/clubfoot-steps/privacy.html` |
| Přístup k aplikaci | Všechny funkce jsou dostupné bez zvláštního přístupu (žádné přihlášení). |
| Reklamy | Ne |
| Hodnocení obsahu | Dotazník IARC, kategorie „Všechny ostatní typy aplikací“, všude **Ne** → PEGI 3, USK 0, IARC 3+. |
| Cílová skupina a obsah | **18 a více** (aplikace je pro rodiče). |
| Zpravodajská aplikace | Ne |
| Bezpečnost dat | Shromažďuje nebo sdílí aplikace uživatelská data? **Ne** (nemá oprávnění k internetu). V obchodě se ukáže „Žádná data nejsou shromažďována ani sdílena“. |
| Zdravotní aplikace | **Medikace a správa léčby** |
| Reklamní ID | Nepoužívá |
| Vládní aplikace / finanční funkce | Ne / žádné |

## 5. Uzavřený test

- Stopa **Uzavřené testování – Alpha**, dostupná ve všech 178 zemích. První verze: 8 (1.0.0).
- **Testeři**: seznam e-mailů (účty Google, na kterých mají testeři Google Play) nebo skupina Google, do které
  se rodiče přidají sami.
- Po schválení verze pošlete testerům **odkaz pro přihlášení k testování** (karta Testeři). Každý musí odkaz
  otevřít, potvrdit „Stát se testerem“ a nainstalovat aplikaci z Google Play.
- Hlídejte, ať je přihlášeno alespoň 12 lidí po celých 14 dní. Testerům řekněte, ať aplikaci opravdu používají
  a napíšou, co jim chybí – Google se při žádosti o produkci ptá, jak test probíhal.
- Opravy během testu: nová verze podle kroku 2 do stejné stopy.

Než se sejde 12 testerů, jde použít i **interní testování** (Testování → Interní testování): až 100 lidí
podle e-mailu, bez 14denní lhůty a obvykle bez dlouhé kontroly. Do podmínky pro produkci se ale nepočítá.

## 6. Produkce

Po 14 dnech: **Přehled → Požádat o přístup do produkce** (krátký dotazník o testu). Po schválení:
**Produkce → Vytvořit verzi** → přidejte verzi z uzavřeného testu, vyberte země a odešlete ke kontrole.
První kontrola může trvat i několik dní.

## 7. Užitečné odkazy

- Nápověda k testování pro nové osobní účty: <https://support.google.com/googleplay/android-developer/answer/14151465>
- Bezpečnost dat: <https://support.google.com/googleplay/android-developer/answer/10787469>
