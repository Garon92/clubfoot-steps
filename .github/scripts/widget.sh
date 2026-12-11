#!/usr/bin/env bash
# Puts the widget on the home screen (as "Add widget to home screen" in the settings does) and photographs
# it in a few themes, with the braces off (a live clock) and on, by day and at night. THEMES picks the
# themes, and PLAIN=1 draws it with plain buttons and frames (plain.sh runs it so).
#
#   gh workflow run screenshots.yml --ref <branch> -f script=.github/scripts/widget.sh
set -u
. .github/scripts/ui.sh "$2"
loc=cs-CZ; [[ $1 == en ]] && loc=en-US
look() { $A shell am broadcast -a app.clubfootsteps.debug.SET_LOOK -p $P --es palette "$1" --es theme "${2:-SYSTEM}" ${PLAIN:+--ez plain true} > /dev/null; }
home() { $A shell input keyevent 3; sleep "${1:-2}"; }

# Taps the launcher's "Add to home screen" in its dialog for a widget an app offers.
add_widget() {
  local xy
  for _ in 1 2 3 4 5; do
    xy=$($A shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1 && $A exec-out cat /sdcard/ui.xml | python3 -c '
import re, sys, xml.etree.ElementTree as ET
for node in ET.fromstring(sys.stdin.read()).iter("node"):
    text = (node.get("text") or "").lower()
    rid = node.get("resource-id") or ""
    if rid.endswith("add_button") or text in ("add to home screen", "add automatically", "přidat na plochu", "přidat automaticky", "add"):
        x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds")))
        print((x1 + x2) // 2, (y1 + y2) // 2)
        sys.exit(0)
sys.exit(1)') && { $A shell input tap $xy; sleep 2; return 0; }
    sleep 1
  done
  echo "  no Add button in the launcher's dialog"
  return 1
}

$A shell cmd locale set-app-locales $P --locales $loc
$A shell am broadcast -f 32 -a app.clubfootsteps.debug.SEED_DEMO -p $P --es name Ema --ei days 21 --ei goalHours 18 --ei offAgoMinutes 35 > /dev/null
$A shell pm grant $P android.permission.POST_NOTIFICATIONS 2> /dev/null || true
$A shell appops set $P SCHEDULE_EXACT_ALARM allow 2> /dev/null || true
$A shell am start -S -W -n $P/app.clubfootsteps.MainActivity > /dev/null
sleep 3
look FOREST

ui_tap "Nastavení" 2
ui_scroll_to "Přidat widget na plochu"
ui_tap "Přidat widget na plochu" 3
# The launcher loads the widget's picture into its dialog a little later.
for _ in $(seq 1 20); do
  $A shell rm -f /sdcard/ui.xml
  $A shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1
  $A exec-out cat /sdcard/ui.xml 2> /dev/null | grep -q 'id/widget_preview_container' && break
  sleep 1
done
ui_shot widget-pin-dialog 1
add_widget
home 8
ui_shot widget-forest-off 2

for theme in ${THEMES:-BUBBLES NIGHT_SKY GRAPHITE CHRISTMAS EASTER SPACE MUSHROOMS}; do
  look $theme
  ui_shot "widget-${theme,,}-off" 6
done

# The braces on, from the app. A ticking countdown on the widget keeps uiautomator from reading the screen,
# so the widget's own button is found while the braces are on (no countdown), then tapped by its place.
$A shell am start -n $P/app.clubfootsteps.MainActivity > /dev/null
sleep 3
ui_tap "Dnes" 2
ui_tap "Nasadit dlahy" 3
home 4
ui_shot widget-on 4
$A shell cmd uimode night yes
sleep 3
ui_shot widget-on-dark 4
look FOREST
ui_shot widget-forest-on-dark 6
$A shell cmd uimode night no
sleep 4
button=$(ui_find "Sundat") || echo "  not found: Sundat"
if [[ -n ${button:-} ]]; then
  $A shell input tap $button
  sleep 5
  ui_shot widget-forest-off-again 2
  # The same place now holds "Nasadit".
  $A shell input tap $button
  sleep 5
  ui_shot widget-forest-on-again 2
fi
$A shell dumpsys appwidget > "$OUT/appwidget.txt" 2>&1 || true
