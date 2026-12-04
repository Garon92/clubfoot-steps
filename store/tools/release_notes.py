#!/usr/bin/env python3
"""Prints the release notes of one version for the release form in Play Console:
<en-US>…</en-US> and the same block for every other language of the listing.

    python3 store/tools/release_notes.py 8
"""
import sys

from check_listings import ALSO_FOR, APP_LANGUAGE, LISTINGS


def main() -> int:
    if len(sys.argv) != 2:
        print(__doc__.strip(), file=sys.stderr)
        return 2
    version = sys.argv[1]
    blocks = []
    for language in APP_LANGUAGE:
        path = LISTINGS / language / "changelogs" / f"{version}.txt"
        if not path.is_file():
            print(f"Missing {path}", file=sys.stderr)
            return 1
        text = path.read_text(encoding="utf-8").strip()
        for code in (language, *ALSO_FOR.get(language, ())):
            blocks.append(f"<{code}>\n{text}\n</{code}>")
    print("\n".join(blocks))
    return 0


if __name__ == "__main__":
    sys.exit(main())
