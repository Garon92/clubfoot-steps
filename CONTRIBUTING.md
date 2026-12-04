# Jak přispět / Contributing

Díky, že chcete pomoct! / Thank you for helping!

## Chyby a nápady / Bugs and ideas

Založte [issue](https://github.com/Garon92/clubfoot-steps/issues) a napište, co se stalo, co jste čekali,
model telefonu a verzi Androidu. Snímek obrazovky hodně pomůže. Prosím nevkládejte jména dětí ani jiné osobní údaje.

Open an [issue](https://github.com/Garon92/clubfoot-steps/issues) with what happened, what you expected,
your phone model and Android version. Please don't post children's names or other personal data.

## Překlady / Translations

Aplikace je přeložená do 37 jazyků. Čeština a angličtina jsou původní, ostatní jazyky jsou strojové
překlady. Pokud některým z nich mluvíte, oprava je moc vítaná: upravte `app/src/main/res/values-<kód>/strings.xml`
a pošlete pull request, nebo opravu popište v issue. Výchozí texty jsou v `values/strings.xml` (angličtina).
Popis aplikace v Google Play je ve složce `store/listings/<kód jazyka>/` (např. `de-DE`) a opravit jde stejně.

Nový jazyk:

1. Zkopírujte `values/strings.xml` do `values-<kód jazyka>/strings.xml` (např. `values-ta` pro tamilštinu).
2. Přeložte texty mezi značkami, názvy (`name="…"`) a zástupné symboly (`%1$s`, `%1$d`) nechte beze změny.
3. U `<plurals>` doplňte tvary, které váš jazyk potřebuje (`one`, `few`, `many`, `other`).
4. Krátké popisky mají v komentáři doporučenou délku – na malých telefonech se jinak nevejdou.
5. Pošlete pull request, nebo soubor přiložte k issue.

Seznam jazyků v nastavení systému se vytvoří automaticky z existujících složek `values-*`.

The app is translated into 37 languages. Czech and English are the originals, the others are machine
translations: if you speak one of them, please fix what reads wrong in `values-<code>/strings.xml` and send a
pull request (or describe the fix in an issue). The Google Play description is in
`store/listings/<language code>/` (e.g. `de-DE`) and can be fixed the same way. For a new language, copy `values/strings.xml` to
`values-<language>/strings.xml`, translate the texts, keep the `name`
attributes and placeholders (`%1$s`, `%1$d`) unchanged, fill in the plural forms your language needs,
and send a pull request (or attach the file to an issue). The system language list is generated from the
`values-*` folders.

## Kód / Code

- Kotlin + Jetpack Compose, žádné další knihovny kromě AndroidX. Aplikace nesmí získat oprávnění k internetu
  ani obsahovat analytiku či reklamy.
- Výpočty patří do `domain/` a mají mít unit testy (`./gradlew :app:testDebugUnitTest`).
- Před pull requestem spusťte `./gradlew :app:testDebugUnitTest :app:lintRelease`.

- Kotlin and Jetpack Compose, no libraries beyond AndroidX. The app must never get the internet permission,
  analytics or ads.
- Logic belongs in `domain/` with unit tests. Run `./gradlew :app:testDebugUnitTest :app:lintRelease` before a pull request.
