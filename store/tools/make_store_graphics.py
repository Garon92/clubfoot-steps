#!/usr/bin/env python3
"""Builds the Google Play graphics from the app's own vector icon and raw emulator screenshots.

    python3 store/tools/make_store_graphics.py <raw-screenshots-dir>

<raw-screenshots-dir> holds cs/ and en/ folders made by capture_screens.sh.
Needs Pillow, rsvg-convert (brew install librsvg) and the Avenir Next font that ships with macOS.
"""
import re
import subprocess
import sys
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = Path(__file__).resolve().parents[2]
DRAWABLE = ROOT / "app/src/main/res/drawable"
STORE = ROOT / "store"
FONT = "/System/Library/Fonts/Avenir Next.ttc"
BOLD, DEMI, MEDIUM = 0, 2, 5
GREEN_LIGHT, GREEN_DARK, CREAM = (0x62, 0xA2, 0x7C), (0x3A, 0x75, 0x56), (0xFF, 0xF6, 0xEA)

CAPTIONS = {
    "cs": [
        ("1_today_off", "Vždy víte, jak dlouho ještě může být bez dlah"),
        ("2_today_on", "Odpočet do splnění denního cíle"),
        ("3_history", "Dny i týdny přehledně na jednom místě"),
        ("4_day", "Zapomněli jste přepnout? Snadno opravíte"),
        ("5_onboarding", "Zdarma, bez reklam a bez účtu"),
    ],
    "en": [
        ("1_today_off", "Always know how long the braces can stay off"),
        ("2_today_on", "A countdown to today’s wearing goal"),
        ("3_history", "Days and weeks at a glance"),
        ("4_day", "Forgot to switch? Easy to fix"),
        ("5_onboarding", "Free, no ads, no account"),
    ],
}
FEATURE = {
    "cs": ("Časovač dlah pro děti s PEC", "Zdarma · bez reklam · bez účtu"),
    "en": ("Brace timer for kids with clubfoot", "Free · no ads · no account"),
}


def font(size, face):
    return ImageFont.truetype(FONT, size, index=face)


def feet_svg(background: bool, view="0 0 108 108") -> str:
    """The launcher icon (app/src/main/res/drawable/ic_launcher_*.xml) as SVG."""
    xml = (DRAWABLE / "ic_launcher_foreground.xml").read_text()
    groups = []
    for g in re.finditer(r"<group(.*?)>\s*<path(.*?)/>\s*</group>", xml, re.S):
        attrs = dict(re.findall(r'android:(\w+)="([^"]*)"', g.group(1) + g.group(2)))
        groups.append(
            f'<g transform="translate({attrs["translateX"]},{attrs["translateY"]}) '
            f'rotate({attrs["rotation"]}) scale({attrs["scaleX"]},{attrs["scaleY"]})">'
            f'<path fill="#{attrs["fillColor"][-6:]}" d="{attrs["pathData"]}"/></g>'
        )
    bg = ""
    if background:
        bg = (
            '<defs><linearGradient id="g" x1="0" y1="0" x2="108" y2="108" gradientUnits="userSpaceOnUse">'
            '<stop offset="0" stop-color="#62A27C"/><stop offset="1" stop-color="#3A7556"/></linearGradient></defs>'
            '<rect width="108" height="108" fill="url(#g)"/>'
        )
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{view}">{bg}{"".join(groups)}</svg>'


def render_svg(svg: str, size: int, out: Path):
    tmp = out.with_suffix(".svg")
    tmp.write_text(svg)
    subprocess.run(["rsvg-convert", "-w", str(size), "-h", str(size), "-o", str(out), str(tmp)], check=True)
    return tmp


def gradient(w, h):
    img = Image.new("RGB", (w, h))
    px = img.load()
    for y in range(h):
        for x in range(w):
            t = (x / w + y / h) / 2
            px[x, y] = tuple(round(a + (b - a) * t) for a, b in zip(GREEN_LIGHT, GREEN_DARK))
    return img


def wrap(draw, text, fnt, width):
    """One line if it fits, else two lines of similar length (no lone last word)."""
    if draw.textlength(text, font=fnt) <= width:
        return [text]
    words = text.split()
    best = None
    for i in range(1, len(words)):
        a, b = " ".join(words[:i]), " ".join(words[i:])
        longest = max(draw.textlength(a, font=fnt), draw.textlength(b, font=fnt))
        if longest <= width and (best is None or longest < best[0]):
            best = (longest, [a, b])
    if best:
        return best[1]
    lines, line = [], ""
    for word in words:
        test = f"{line} {word}".strip()
        if draw.textlength(test, font=fnt) <= width:
            line = test
        else:
            lines.append(line)
            line = word
    return lines + [line]


def icon():
    out = STORE / "graphics/icon-512.png"
    # Launchers show the inner 72 of 108 units; Play applies its own rounded mask, so leave a bit more room.
    svg = render_svg(feet_svg(True, "12 12 84 84"), 512, out)
    svg.rename(STORE / "graphics/icon.svg")
    print("icon", out)


def feature(lang):
    w, h = 1024, 500
    img = gradient(w, h)
    feet = STORE / "graphics/.feet.png"
    render_svg(feet_svg(False, "18 18 72 72"), 330, feet).unlink()
    mark = Image.open(feet).convert("RGBA")
    feet.unlink()
    circle = Image.new("RGBA", (380, 380), (0, 0, 0, 0))
    ImageDraw.Draw(circle).ellipse((0, 0, 379, 379), fill=(255, 255, 255, 34))
    img.paste(circle, (70, 60), circle)
    img.paste(mark, (95, 85), mark)
    d = ImageDraw.Draw(img)
    title, tag = FEATURE[lang]
    x = 500
    d.text((x, 150), "Clubfoot Steps", font=font(64, BOLD), fill=CREAM)
    y = 245
    for line in wrap(d, title, font(34, DEMI), w - x - 40):
        d.text((x, y), line, font=font(34, DEMI), fill=CREAM)
        y += 46
    d.text((x, y + 18), tag, font=font(26, MEDIUM), fill=(0xD8, 0xEB, 0xDF))
    out = STORE / f"graphics/feature-graphic-{lang}.png"
    img.save(out, optimize=True)
    print("feature", out)


def screenshots(raw: Path, lang):
    w, h = 1080, 1920
    outdir = STORE / f"screenshots/{lang}"
    outdir.mkdir(parents=True, exist_ok=True)
    base = gradient(w, h)
    for i, (name, caption) in enumerate(CAPTIONS[lang], 1):
        img = base.copy()
        d = ImageDraw.Draw(img)
        f = font(66, DEMI)
        lines = wrap(d, caption, f, 930)
        y = 200 - len(lines) * 42
        for line in lines:
            d.text(((w - d.textlength(line, font=f)) / 2, y), line, font=f, fill=CREAM)
            y += 86
        shot = Image.open(raw / lang / f"{name}.png").convert("RGB")
        sh = 1440
        sw = round(shot.width * sh / shot.height)
        shot = shot.resize((sw, sh), Image.LANCZOS)
        x0, y0, r = (w - sw) // 2, 410, 44
        shadow = Image.new("RGBA", img.size, (0, 0, 0, 0))
        ImageDraw.Draw(shadow).rounded_rectangle((x0, y0 + 14, x0 + sw, y0 + sh + 14), r, fill=(0, 0, 0, 90))
        shadow = shadow.filter(ImageFilter.GaussianBlur(22))
        img = Image.alpha_composite(img.convert("RGBA"), shadow)
        mask = Image.new("L", (sw, sh), 0)
        ImageDraw.Draw(mask).rounded_rectangle((0, 0, sw - 1, sh - 1), r, fill=255)
        img.paste(shot, (x0, y0), mask)
        ImageDraw.Draw(img).rounded_rectangle((x0, y0, x0 + sw - 1, y0 + sh - 1), r, outline=(255, 255, 255, 120), width=3)
        out = outdir / f"{i:02d}-{name.split('_', 1)[1].replace('_', '-')}.png"
        img.convert("RGB").save(out, optimize=True)
        print("screenshot", out)


if __name__ == "__main__":
    icon()
    for lang in ("cs", "en"):
        feature(lang)
    if len(sys.argv) > 1:
        for lang in ("cs", "en"):
            screenshots(Path(sys.argv[1]), lang)
