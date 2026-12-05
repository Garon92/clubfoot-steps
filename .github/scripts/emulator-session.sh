#!/usr/bin/env bash
# Runs inside reactivecircus/android-emulator-runner, see .github/workflows/screenshots.yml.
# Installs the debug APK and runs $SCRIPT with the locale ($LOCALE) and the output folder. Afterwards,
# also when the script fails, it saves the last screen, its UI tree (bounds for adb taps) and logcat.
set -u
OUT=screenshots
mkdir -p "$OUT"

adb logcat -c || true
adb install -r app/build/outputs/apk/debug/app-debug.apk || exit 1

status=0
bash "$SCRIPT" "$LOCALE" "$OUT" || status=$?

adb exec-out screencap -p > "$OUT/last-screen.png" || true
adb shell uiautomator dump /sdcard/ui.xml > /dev/null && adb pull /sdcard/ui.xml "$OUT/last-screen-ui.xml" > /dev/null || true
adb logcat -d > "$OUT/logcat.txt" || true
if grep -q "FATAL EXCEPTION" "$OUT/logcat.txt"; then
  echo "::error::The app crashed, see logcat.txt in the screenshots artifact"
  status=1
fi
exit $status
