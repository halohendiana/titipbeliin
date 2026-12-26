#!/usr/bin/env bash
# Dari notifikasi pesan sungguhan sampai pengingat terpasang, di emulator.
set -euo pipefail
cd "$(dirname "$0")"
APP=com.halohendiana.titipbeliin
./gradlew connectedDebugAndroidTest

adb install -r -g app/build/outputs/apk/debug/app-debug.apk
adb shell cmd notification allow_listener $APP/$APP.PendengarNotifikasi
adb shell am start -W -n $APP/.LayarUtama
sleep 5
mkdir -p layar
adb exec-out screencap -p > layar/1-izin.png
adb shell input keyevent HOME

kirim() { adb shell "cmd notification post -S messaging --conversation '$1' --message '$1:$2' $3 x"; sleep 3; }
kirim Teman "udah sampe mana" t1
kirim Ibu "sekalian beliin telur ya" t2

STATUS=$(adb shell dumpsys notification --noredact)
grep -F "sekalian beliin telur ya" <<<"$STATUS" | grep -q "android.title" || { echo "GAGAL: titipan tidak menempel"; exit 1; }
adb shell run-as $APP cat shared_prefs/titipan.xml | tee titipan.xml
grep -q "telur" titipan.xml
! grep -q "sampe mana" titipan.xml || { echo "GAGAL: pesan biasa ikut tersimpan"; exit 1; }
adb shell dumpsys alarm | grep -A3 "INGATKAN" | head -8 | grep . || { echo "GAGAL: alarm tidak terpasang"; exit 1; }
VERSI=$(adb shell getprop ro.build.version.sdk_full | tr -d '\r')
echo "Versi: ${VERSI:-lama}"
grep -E "NotificationRecord.*$APP" <<<"$STATUS" || true
if [[ -n "$VERSI" && "$VERSI" != "36.0" ]]; then
  grep -E "NotificationRecord.*$APP.*PROMOTED_ONGOING" <<<"$STATUS" >/dev/null || { echo "GAGAL: tidak naik jadi Live Update"; exit 1; }
  echo "LIVE UPDATE AKTIF"
fi

adb exec-out screencap -p > layar/2-status-bar.png
adb shell cmd statusbar expand-notifications; sleep 3
adb exec-out screencap -p > layar/3-notifikasi.png
adb shell cmd statusbar collapse
adb shell am start -W -n $APP/.LayarUtama; sleep 3
adb exec-out screencap -p > layar/4-titipan.png
echo "UJI EMULATOR LOLOS"
