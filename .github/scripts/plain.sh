#!/usr/bin/env bash
# The app with plain buttons and frames ("Obyčejná tlačítka a rámečky"): the switch in the settings and at
# the top of the gallery of themes, every theme's Today screen with it, the braces on, a dialog, and then
# the widget (widget.sh with PLAIN=1).
#
#   gh workflow run screenshots.yml --ref <branch> -f script=.github/scripts/plain.sh
set -u
. .github/scripts/ui.sh "$2"
loc=cs-CZ; [[ $1 == en ]] && loc=en-US
look() { $A shell am broadcast -a app.clubfootsteps.debug.SET_LOOK -p $P --es palette "$1" --es theme "${2:-LIGHT}" --ez plain "${3:-true}" > /dev/null; }
plain="Obyčejná tlačítka a rámečky"; [[ $1 == en ]] && plain="Plain buttons and frames"

$A shell cmd locale set-app-locales $P --locales $loc
$A shell am broadcast -f 32 -a app.clubfootsteps.debug.SEED_DEMO -p $P --es name Ema --ei days 21 --ei goalHours 18 --ei offAgoMinutes 35 > /dev/null
$A shell pm grant $P android.permission.POST_NOTIFICATIONS 2> /dev/null || true
$A shell appops set $P SCHEDULE_EXACT_ALARM allow 2> /dev/null || true
$A shell am start -S -W -n $P/app.clubfootsteps.MainActivity > /dev/null
sleep 3

# The switch in the settings, off, then on by a tap.
look TEDDY_BEARS LIGHT false
ui_tap "Nastavení" = 2
ui_scroll_to "$plain"
ui_shot settings-switch-off 2
ui_tap "$plain" = 3
ui_shot settings-switch-on 2

# Every theme with it.
ui_tap "Dnes" = 2
for theme in FOREST MINT OCEAN LAVENDER RASPBERRY SAGE TURQUOISE BLUEBERRY PLUM FUCHSIA GRAPHITE EMERALD \
    LITTLE_FEET HEARTS STARS NIGHT_SKY CLOUDS BALLOONS RAINBOW BUTTERFLIES FLOWERS TEDDY_BEARS \
    BUNNIES KITTENS DUCKS FISH BIRDS PAWS SUNSHINE RAINDROPS SNOWFLAKES SPARKLES CONFETTI \
    BUBBLES POLKA_DOTS LEAVES TREES MUSHROOMS CHERRIES APPLES CROWNS SAILBOATS SAILOR WAVES \
    ZIGZAG STRIPES GINGHAM TRIANGLES DIAMONDS HONEYCOMB \
    CHRISTMAS GINGERBREAD SNOWMEN EASTER PUSSY_WILLOW TULIPS PUMPKINS \
    BOHO MOUNTAINS SPACE WHALES DANDELIONS CACTI LEMONS FOXES; do
  look $theme
  ui_shot "today-${theme,,}" 4
done
look HEARTS DARK
ui_shot today-hearts-dark 3

# The braces on: "Sundat dlahy" is a pale button, over pale wallpapers too.
look TEDDY_BEARS LIGHT
ui_tap "Nasadit dlahy" = 3
ui_shot on-teddy_bears 2
look WHALES LIGHT
ui_shot on-whales 3
look MUSHROOMS DARK
ui_shot on-mushrooms-dark 3

# A dialog over the day.
look CHRISTMAS LIGHT
ui_scroll_to "Zapomněli jste přepnout?"
ui_tap "Zapomněli jste přepnout?" = 2
ui_shot forgot-christmas 3
$A shell input keyevent 4
sleep 1

# The gallery of themes, the switch at its top: off for the themes' own shapes, then on again.
ui_tap "Nastavení" = 2
ui_scroll_to "Motiv"
ui_tap "Motiv" = 3
ui_shot gallery-1 5
$A shell input swipe 540 1900 540 700 600
ui_shot gallery-2 4
$A shell input swipe 540 700 540 1900 600
$A shell input swipe 540 700 540 1900 600
sleep 2
ui_tap "$plain" = 4
ui_shot gallery-switch-off 2
ui_tap "$plain" = 4
ui_shot gallery-switch-on 2
look HEARTS DARK
ui_shot gallery-dark 5
$A shell input keyevent 4
sleep 2

# The widget with it, by widget.sh in a few themes.
PLAIN=1 THEMES="TEDDY_BEARS CHRISTMAS MUSHROOMS WHALES" bash .github/scripts/widget.sh "$1" "$2"
