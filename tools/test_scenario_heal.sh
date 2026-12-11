#!/usr/bin/env bash
# test_scenario_heal.sh - hermetic self-test of the emulator scenario's native-crash detection (DT1, run #921): a crash after a logcat clear is still reported, numbered on (fake adb on PATH, < 1 s).
set -u
SC="${1:-$(cd "$(dirname "$0")/.." && pwd)/tools/emulator_scenario.sh}"
D=$(mktemp -d); export FAKELOG=$D/log; : > $FAKELOG
cat > $D/adb <<'A'
#!/usr/bin/env bash
case "$*" in
  "logcat -c"|"logcat -b crash -c") : > "$FAKELOG";;
  "logcat -b events -c") ;;
  "logcat -d -b all") cat "$FAKELOG";;
  *) ;;
esac
A
chmod +x $D/adb; export PATH=$D:$PATH
PKG=com.tj.launcher; OUT=$D/out; mkdir -p $OUT
eval "$(sed -n '/^adb(){$/,/^  timeout 60 "\$(command -v adb)" "\$@"; }$/p' "$SC")"
eval "$(grep -m1 '^CRASHSEEN=0; CRASHTOTAL=0' "$SC")"
eval "$(sed -n '/^heal(){ local n;/,/^  fi; }/p' "$SC")"
P=0; F=0; ok(){ if eval "$2"; then P=$((P+1)); else F=$((F+1)); echo "FAIL $1"; fi; }
echo "x Fatal signal 11 (com.tj.launcher)" >> $FAKELOG; heal >/dev/null
ok "first crash reported" '[ $CRASHTOTAL = 1 ] && [ -f $OUT/native-crash-1.txt ]'
adb logcat -c; ok "clear resets the buffer count" '[ $CRASHSEEN = 0 ] && [ $CRASHTOTAL = 1 ]'
echo "y Fatal signal 11 (com.tj.launcher)" >> $FAKELOG; heal > $D/r; R=$(cat $D/r); ok "a crash after a clear IS reported, as #2" '[ $CRASHTOTAL = 2 ] && printf "%s" "$R" | grep -q "NATIVE CRASH #2" && [ -f $OUT/native-crash-2.txt ]'
echo "z Fatal signal 11 (com.tj.launcher)" >> $FAKELOG; adb logcat -c > $D/r; R=$(cat $D/r); ok "a crash just before a clear is reported by the clear" '[ $CRASHTOTAL = 3 ] && printf "%s" "$R" | grep -q "NATIVE CRASH #3"'
adb logcat -b events -c; ok "events-only clear does not reset" '[ $CRASHSEEN = 0 ]'
heal >/dev/null; ok "no new crash, no report" '[ $CRASHTOTAL = 3 ]'
echo "test_scenario_heal: $P passed, $F failed"; rm -rf $D; [ $F = 0 ]
