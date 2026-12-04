# Podklady pro Google Play

| Soubor | Obsah |
|---|---|
| [`play-console.md`](play-console.md) | Nastavení v Play Console, odpovědi ve formulářích a vydání nové verze |
| [`listing-cs.md`](listing-cs.md), [`listing-en.md`](listing-en.md) | Název, krátký a úplný popis, „Co je nového“ |
| [`testers-post-cs.md`](testers-post-cs.md) | Příspěvek pro nábor testerů do uzavřeného testu |
| `graphics/icon-512.png` | Ikona aplikace 512 × 512 (`icon.svg` je zdroj) |
| `graphics/feature-graphic-{cs,en}.png` | Hlavní obrázek 1024 × 500 |
| `screenshots/{cs,en}/*.png` | Snímky obrazovky telefonu 1080 × 1920 |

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
