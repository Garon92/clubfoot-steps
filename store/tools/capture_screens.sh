#!/bin/zsh
# Captures raw phone screenshots for Google Play from a running emulator with the debug build installed.
#
#   store/tools/capture_screens.sh <cs|en> <out-dir>
#   python3 store/tools/make_store_graphics.py <out-dir-parent>
#
# Uses the debug-only demo data generator and SystemUI demo mode for a clean status bar.
# Tap coordinates assume a 1080 × 2400 screen (e.g. the Pixel 6/7 system images).
set -e
A=${ANDROID_HOME:-$HOME/Library/Android/sdk}/platform-tools/adb
P=app.clubfootsteps.debug
L=$1; OUT=$2; mkdir -p $OUT
loc=cs-CZ; [[ $L == en ]] && loc=en-US
shot() { sleep ${2:-1.5}; $A exec-out screencap -p > $OUT/$1.png; echo "  $1"; }
clock() { $A shell am broadcast -a com.android.systemui.demo -e command clock -e hhmm $(date +%H%M) >/dev/null; }

$A shell settings put global sysui_demo_allowed 1
$A shell am broadcast -a com.android.systemui.demo -e command enter >/dev/null
$A shell am broadcast -a com.android.systemui.demo -e command battery -e level 100 -e plugged false >/dev/null
$A shell am broadcast -a com.android.systemui.demo -e command network -e wifi show -e level 4 -e fully true >/dev/null
$A shell am broadcast -a com.android.systemui.demo -e command network -e mobile hide >/dev/null
$A shell am broadcast -a com.android.systemui.demo -e command notifications -e visible false >/dev/null
$A shell cmd uimode night no >/dev/null

# Welcome screen of a fresh install.
$A shell pm clear $P >/dev/null
$A shell cmd locale set-app-locales $P --locales $loc
$A shell am start -W -n $P/app.clubfootsteps.MainActivity >/dev/null
clock; shot 5_onboarding 3

# Three weeks of demo data, braces off for the last 35 minutes.
$A shell am broadcast -f 32 -a app.clubfootsteps.debug.SEED_DEMO -p $P --es name Ema --ei days 21 --ei goalHours 18 --ei offAgoMinutes 35 | grep -q 'Broadcast completed'
$A shell pm grant $P android.permission.POST_NOTIFICATIONS 2>/dev/null || true
$A shell appops set $P SCHEDULE_EXACT_ALARM allow 2>/dev/null || true
$A shell am start -S -W -n $P/app.clubfootsteps.MainActivity >/dev/null
clock; shot 1_today_off 3

$A shell input tap 540 2230          # History tab
clock; shot 3_history 2
$A shell input tap 540 1630          # "Yesterday" row
clock; shot 4_day 2
$A shell input keyevent BACK
sleep 1
$A shell input tap 172 2230          # Today tab
sleep 1
$A shell input tap 540 1630          # Put braces on
sleep 6                              # let the undo snackbar disappear
clock; shot 2_today_on 1

$A shell am broadcast -a com.android.systemui.demo -e command exit >/dev/null
