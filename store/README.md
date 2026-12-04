# Podklady pro Google Play

| Soubor | Obsah |
|---|---|
| [`play-console.md`](play-console.md) | Nastavení v Play Console, odpovědi ve formulářích a vydání nové verze |
| [`listings/`](listings/) | Texty záznamu v obchodě pro každý jazyk (viz níže) |
| [`testers-post-cs.md`](testers-post-cs.md) | Příspěvek pro nábor testerů do uzavřeného testu |
| `graphics/icon-512.png` | Ikona aplikace 512 × 512 (`icon.svg` je zdroj) |
| `graphics/feature-graphic-{cs,en}.png` | Hlavní obrázek 1024 × 500 |
| `screenshots/{cs,en}/*.png` | Snímky obrazovky telefonu 1080 × 1920 |

## Texty záznamu

Složka `listings/<kód jazyka v Play Console>/` má pro každý jazyk aplikace `title.txt`, `short_description.txt`,
`full_description.txt` a poznámky k verzím `changelogs/<versionCode>.txt` (stejné rozložení jako u fastlane).
Původní texty jsou `en-US` (výchozí jazyk záznamu) a `cs-CZ`, ostatní jazyky jsou strojové překlady jako
v aplikaci. Některé jazyky Play Console dostávají stejný text: `es-ES` i `es-419` a `es-US`, `fr-FR` i `fr-CA`,
`pt-BR` i `pt-PT`, `zh-TW` i `zh-HK`, `ms` i `ms-MY`.

Po změně textů spusťte kontrolu (délky, název, odkaz na GitHub a přesné názvy tlačítek z aplikace):

```bash
python3 store/tools/check_listings.py
python3 store/tools/release_notes.py 8   # poznámky k verzi 8 pro formulář vydání v Play Console
```

## Nové snímky obrazovky

Na emulátoru s nainstalovanou ladicí verzí (`./gradlew :app:installDebug`):

```bash
store/tools/capture_screens.sh cs /tmp/cfs-raw/cs
store/tools/capture_screens.sh en /tmp/cfs-raw/en
python3 store/tools/make_store_graphics.py /tmp/cfs-raw
```

Druhý skript vykreslí ikonu a hlavní obrázek z vektorové ikony aplikace a orámuje snímky s popisky
(texty popisků jsou na začátku skriptu). Potřebuje Pillow, `rsvg-convert` (`brew install librsvg`)
a písmo Avenir Next z macOS.
