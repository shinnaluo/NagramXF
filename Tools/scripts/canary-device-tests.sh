#!/usr/bin/env bash
set -euo pipefail

# Only use the disposable hosted runner, never a developer's attached device.
[[ "${GITHUB_ACTIONS:-}" == true && "${RUNNER_ENVIRONMENT:-}" == github-hosted ]]
out="$RUNNER_TEMP/nagram-device-tests"
mkdir -p "$out"
trap 'echo "Failed at line $LINENO" >>"$out/build.txt"' ERR
echo "$GITHUB_SHA" >"$out/build.txt"
export ANDROID_AVD_HOME="$out/avd"
mkdir -p "$ANDROID_AVD_HOME"
export PATH="$ANDROID_HOME/emulator:$ANDROID_HOME/platform-tools:$ANDROID_HOME/cmdline-tools/latest/bin:$PATH"
shopt -s nullglob
apk=(TMessagesProj/build/outputs/apk/normal/staging/*-normal-x86_64.apk)
tests=(TMessagesProj/build/outputs/apk/androidTest/normal/staging/*.apk)
printf '%s\n' "${apk[@]}" "${tests[@]}" >>"$out/build.txt"
[[ ${#apk[@]} == 1 && ${#tests[@]} == 1 ]]
sha256sum "${apk[0]}" | tee -a "$out/build.txt"
./gradlew --stop
image='system-images;android-34;google_apis;x86_64'
sdkmanager 'emulator' "$image"
avdmanager create avd -n NagramXF_Test34 -k "$image" -d pixel_5 <<<no
serial=emulator-5556
adb start-server
if adb devices | grep -q '^emulator-'; then exit 1; fi
accel=auto
if [[ ! -r /dev/kvm || ! -w /dev/kvm ]]; then accel=off; fi
echo "Emulator acceleration: $accel" >>"$out/build.txt"
emulator -avd NagramXF_Test34 -port 5556 -no-window -no-audio -no-snapshot -no-boot-anim \
    -gpu swiftshader_indirect -camera-back none -cores 2 -memory 2048 -accel "$accel" >"$out/boot.log" 2>&1 &
pid=$!
trap 'kill "$pid" 2>/dev/null || true' EXIT
for ((i=0; i<180; i++)); do
    if ! kill -0 "$pid" 2>/dev/null; then tail -60 "$out/boot.log"; exit 1; fi
    if [[ $(adb -s "$serial" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true) == 1 ]]; then break; fi
    sleep 4
done
[[ $i -lt 180 ]] || { tail -60 "$out/boot.log"; exit 1; }
[[ $(adb -s "$serial" emu avd name | tr -d '\r' | sed -n '1p') == NagramXF_Test34 ]]
adb -s "$serial" shell getprop ro.build.fingerprint | tee -a "$out/build.txt"
adb -s "$serial" install "${apk[0]}"
adb -s "$serial" install -t "${tests[0]}"
runner=$(adb -s "$serial" shell pm list instrumentation | tr -d '\r' | sed -n 's/^instrumentation:\([^ ]*\/androidx.test.runner.AndroidJUnitRunner\) (target=fork.risin42.nagramx)$/\1/p')
[[ -n "$runner" ]]
adb -s "$serial" shell am instrument -w -r -e freshAvd true "$runner" | tee "$out/results.txt"
expected=$(grep -c '^    @Test$' TMessagesProj/src/androidTest/java/org/telegram/ui/CanaryRegressionTest.java)
grep -Fq "OK ($expected tests)" "$out/results.txt"
