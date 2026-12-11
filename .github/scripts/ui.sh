# Helpers for the scripts that .github/workflows/screenshots.yml runs. They find things on screen by their
# text or content description in the UI tree, so scripts don't depend on tap coordinates.
#
#   . .github/scripts/ui.sh <output folder>
#   ui_tap "Nastavení"; ui_scroll_to "Barvy"; ui_shot settings
A=${ANDROID_HOME:-$HOME/Library/Android/sdk}/platform-tools/adb
P=app.clubfootsteps.debug
OUT=${1:-screenshots}
mkdir -p "$OUT"

# Prints "x y", the centre of the first node whose text or content description is $1.
# With a second argument "~", any node whose text contains $1 (ignoring case) matches.
ui_find() {
  # A dump that fails (the screen never settles) must not leave the last one behind to be read instead.
  $A shell rm -f /sdcard/ui.xml
  $A shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1 || return 1
  $A exec-out cat /sdcard/ui.xml 2> /dev/null | python3 -c '
import re, sys, xml.etree.ElementTree as ET
want, loose = sys.argv[1], sys.argv[2] == "~"
try:
    root = ET.fromstring(sys.stdin.read())
except ET.ParseError:
    sys.exit(1)
for node in root.iter("node"):
    labels = [node.get("text") or "", node.get("content-desc") or ""]
    if any(want.lower() in l.lower() if loose else want == l for l in labels):
        x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds")))
        print((x1 + x2) // 2, (y1 + y2) // 2)
        sys.exit(0)
sys.exit(1)' "$1" "${2:-=}"
}

# Taps what ui_find finds, then waits $3 seconds (default 1).
ui_tap() {
  local xy
  xy=$(ui_find "$1" "${2:-=}") || { echo "  not found: $1"; return 1; }
  $A shell input tap $xy
  sleep "${3:-1}"
}

# Scrolls down until $1 is on screen.
ui_scroll_to() {
  for _ in 1 2 3 4 5 6 7 8; do
    ui_find "$1" > /dev/null && return 0
    $A shell input swipe 540 1700 540 900 400
    sleep 1
  done
  echo "  not found after scrolling: $1"
  return 1
}

# Saves a screenshot as $1.png after waiting $2 seconds (default 1).
ui_shot() {
  sleep "${2:-1}"
  $A exec-out screencap -p > "$OUT/$1.png"
  echo "  $1"
}
