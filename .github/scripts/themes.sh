#!/usr/bin/env bash
# Shows the app's first screen, then the app in the themes, one for each of the themes' fonts (they come
# from Google Play services, so only a real phone or an emulator shows them), the history, the settings and
# the gallery of themes, by day and at night.
#
#   gh workflow run screenshots.yml --ref <branch> -f script=.github/scripts/themes.sh
set -u
. .github/scripts/ui.sh "$2"
loc=cs-CZ; [[ $1 == en ]] && loc=en-US
look() { $A shell am broadcast -a app.clubfootsteps.debug.SET_LOOK -p $P --es palette "$1" --es theme "${2:-LIGHT}" > /dev/null; }

$A shell cmd locale set-app-locales $P --locales $loc
$A shell am start -W -n $P/app.clubfootsteps.MainActivity > /dev/null
ui_shot onboarding 5

$A shell am broadcast -f 32 -a app.clubfootsteps.debug.SEED_DEMO -p $P --es name Ema --ei days 21 --ei goalHours 18 --ei offAgoMinutes 35 > /dev/null
$A shell pm grant $P android.permission.POST_NOTIFICATIONS 2> /dev/null || true
$A shell appops set $P SCHEDULE_EXACT_ALARM allow 2> /dev/null || true
$A shell am start -S -W -n $P/app.clubfootsteps.MainActivity > /dev/null
sleep 3

for theme in FOREST MINT OCEAN LAVENDER HEARTS HONEYCOMB GRAPHITE STARS NIGHT_SKY TEDDY_BEARS BUTTERFLIES SUNSHINE LEAVES CHERRIES CROWNS ZIGZAG; do
  look $theme
  ui_shot "today-${theme,,}" 5
done
look HEARTS DARK
ui_shot today-hearts-dark 3

look TEDDY_BEARS LIGHT
ui_tap "Historie"
ui_shot history-teddy_bears 3
ui_tap "Nastavení"
ui_shot settings-teddy_bears 3
ui_scroll_to "Motiv"
ui_tap "Motiv" 3
ui_shot gallery-1 5
for i in 2 3 4 5 6 7 8; do
  $A shell input swipe 540 1900 540 700 600
  ui_shot "gallery-$i" 4
done
look HEARTS DARK
ui_shot gallery-dark 5
