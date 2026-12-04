#!/usr/bin/env python3
"""Checks the Google Play listing texts in store/listings/<Play language code>/.

Limits: title 30, short description 80, full description 4000, release notes 500 characters.
The title stays "Clubfoot Steps" in every language. Each full description must quote the app's own
button labels in that language, so the listing says what the parent then sees in the app.

    python3 store/tools/check_listings.py            # every language
    python3 store/tools/check_listings.py de-DE fr-FR  # only these
"""
import pathlib
import re
import sys
import xml.etree.ElementTree as ET

ROOT = pathlib.Path(__file__).resolve().parents[2]
LISTINGS = ROOT / "store" / "listings"
RES = ROOT / "app" / "src" / "main" / "res"

# Play Console language code -> the app's resource folder with the same language.
APP_LANGUAGE = {
    "en-US": "values", "cs-CZ": "values-cs",
    "ar": "values-ar", "bg": "values-bg", "bn-BD": "values-bn", "da-DK": "values-da",
    "de-DE": "values-de", "el-GR": "values-el", "es-ES": "values-es", "fa": "values-fa",
    "fi-FI": "values-fi", "fr-FR": "values-fr", "hi-IN": "values-hi", "hr": "values-hr",
    "hu-HU": "values-hu", "id": "values-in", "it-IT": "values-it", "iw-IL": "values-iw",
    "ja-JP": "values-ja", "ko-KR": "values-ko", "ms": "values-ms", "nl-NL": "values-nl",
    "no-NO": "values-nb", "pl-PL": "values-pl", "pt-BR": "values-pt", "ro": "values-ro",
    "ru-RU": "values-ru", "sk": "values-sk", "sv-SE": "values-sv", "sw": "values-sw",
    "th": "values-th", "tr-TR": "values-tr", "uk": "values-uk", "ur": "values-ur",
    "vi": "values-vi", "zh-CN": "values-zh-rCN", "zh-TW": "values-zh-rTW",
}
# Further Play Console languages that show the same text as one of the languages above.
ALSO_FOR = {"es-ES": ("es-419", "es-US"), "fr-FR": ("fr-CA",), "pt-BR": ("pt-PT",), "zh-TW": ("zh-HK",), "ms": ("ms-MY",)}
LIMITS = {"title.txt": 30, "short_description.txt": 80, "full_description.txt": 4000}
NOTES_LIMIT = 500
TITLE = "Clubfoot Steps"
URL = "github.com/Garon92/clubfoot-steps"
LABELS = ("action_put_on", "action_take_off", "action_forgot", "notif_action_put_on")


def android_text(raw: str) -> str:
    """The text Android shows for a string resource value (escapes resolved, outer quotes dropped)."""
    raw = raw.strip()
    if len(raw) >= 2 and raw[0] == raw[-1] == '"':
        raw = raw[1:-1]
    raw = re.sub(r"\\u([0-9a-fA-F]{4})", lambda m: chr(int(m.group(1), 16)), raw)
    return re.sub(r"\\(.)", lambda m: {"n": "\n", "t": "\t"}.get(m.group(1), m.group(1)), raw)


def app_strings(folder: str) -> dict:
    path = RES / folder / "strings.xml"
    root = ET.parse(path).getroot()
    return {e.get("name"): android_text("".join(e.itertext())) for e in root.findall("string")}


def check(code: str) -> list:
    errors = []
    folder = APP_LANGUAGE.get(code)
    if folder is None:
        return [f"{code}: not a language of the app (see APP_LANGUAGE)"]
    base = LISTINGS / code
    if not base.is_dir():
        return [f"{code}: missing {base.relative_to(ROOT)}"]
    texts = {}
    for name, limit in LIMITS.items():
        path = base / name
        if not path.is_file():
            errors.append(f"{code}: missing {name}")
            continue
        text = path.read_text(encoding="utf-8").rstrip("\n")
        texts[name] = text
        if not text.strip():
            errors.append(f"{code}: {name} is empty")
        if len(text) > limit:
            errors.append(f"{code}: {name} has {len(text)} characters, the limit is {limit}")
    if texts.get("title.txt", TITLE) != TITLE:
        errors.append(f"{code}: the title must stay {TITLE!r}")
    if "short_description.txt" in texts and "\n" in texts["short_description.txt"]:
        errors.append(f"{code}: short_description.txt must be one line")
    notes = sorted((base / "changelogs").glob("*.txt"))
    if not notes:
        errors.append(f"{code}: no release notes in changelogs/")
    for path in notes:
        length = len(path.read_text(encoding="utf-8").rstrip("\n"))
        if length > NOTES_LIMIT:
            errors.append(f"{code}: changelogs/{path.name} has {length} characters, the limit is {NOTES_LIMIT}")
    full = texts.get("full_description.txt", "")
    if full and URL not in full:
        errors.append(f"{code}: the full description must contain {URL}")
    strings = app_strings(folder)
    for key in LABELS:
        label = strings.get(key)
        if full and label and label not in full:
            errors.append(f"{code}: the full description does not quote the app's {key} label {label!r}")
    return errors


def main() -> int:
    codes = sys.argv[1:] or list(APP_LANGUAGE)
    unknown = sorted(p.name for p in LISTINGS.iterdir() if p.is_dir() and p.name not in APP_LANGUAGE)
    errors = [f"{name}: folder for a language the app does not have" for name in unknown]
    mapped = set(APP_LANGUAGE.values())
    errors += [f"{path.parent.name}: app language without a Play language code in APP_LANGUAGE"
               for path in sorted(RES.glob("values*/strings.xml")) if path.parent.name not in mapped]
    for code in codes:
        errors += check(code)
    for error in errors:
        print(error)
    print(f"{len(codes)} languages checked, {len(errors)} problems")
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())
