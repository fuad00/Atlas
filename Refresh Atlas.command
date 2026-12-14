#!/bin/bash
set -eu
export PATH="/opt/homebrew/bin:/usr/local/bin:$HOME/Library/Android/sdk/platform-tools:$PATH"
if ! command -v adb >/dev/null; then
  echo "Install adb from Android SDK Platform Tools."
  exit 1
fi
if ! adb get-state | grep -qx device; then
  echo "Connect one phone and authorize USB debugging."
  exit 1
fi
adb shell am start -W -n app.atlas.settings/.MainActivity >/dev/null
adb shell '(for n in system secure global; do echo "@@atlas/$n"; settings list "$n"; done; echo @@atlas/device_config; device_config list; echo @@atlas/getprop; getprop; echo @@atlas/end) | content write --uri content://app.atlas.settings.snapshot/load'
echo "Check the snapshot time under Access in Atlas."
