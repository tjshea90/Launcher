# tools/so_section.sh — SO1 (Tj, 2026-12-23): section `so`, how fast every way back ends in Solitaire. SOURCED by tools/emulator_scenario.sh (uses its adb, info, home, rebindwait, ensurehome, setmode, lockpad, pad, beat, $OUT, $PKG).
# Tj (verbatim): "Do a deep study on ways to improve the speed of returning to the custom launcher solitaire so it returns as fast as possible without breaking anything or slowing anything else down or compromising any feature."
# Research only, ZERO checks. Run it ALONE with emulator.yml input device=go. My own stand-in (testnotifier flavour soli, label "Solitaire") says when each step of its start happened (tag SOLI); the debug launcher writes the
# start of each return and what each research switch did (tag RA, Exp.java). tools/so_parse.py turns the saved logs into one line per return and medians per variant.
# SO_PLAN (the workflow's input plan): c1, c1s, c2, c2s, c3, c3s (SO3: blank cards that stay; count, not time) | k1 (SO2: the real Kestrel's way, LinkMeter, mail) | n1 | n2 | n2s | n3 | n5 | n5s | n7 | n8 | n9 | mem | cost | boost | u1, u2 (n5 to n9, u1, u2 with the token unified), see the end. way: tile | qs (the real tile) | icon | home2 | pin | gap. scenario: idle (no app opened) | apps (3 apps opened) | user (+ an ordinary app, the one that is left) | note (+ a clearable
# notification) | hold (+ an app that starts a foreground service when it is left) | link (+ an app that is always kept, with its permanent notification). keepout: off | own (our own host task) | helper (the helper app).
beat "before SO"
SO_N="${SO_N:-8}"
SOSP="com.tj.testnotifier.soli"
soprop(){ adb shell getprop "$1" 2>/dev/null | tr -d '\r'; }
# ---------------------------------------------------------------- the device: Android Go like the tablet (low_ram decides how many Recents cards Android keeps)
[ "${GBDEVICE:-}" = go ] && lowram_on
info "SO device: low_ram=$(soprop ro.config.low_ram) MemTotal=$(adb shell cat /proc/meminfo | tr -d '\r' | awk '/MemTotal/{print int($2/1024)}')MB cpus=$(adb shell cat /proc/cpuinfo | grep -c '^processor'); recents: $(adb shell dumpsys activity recents 2>/dev/null | tr -d '\r' | grep -iE 'mMaxNumVisible|mMinNumVisible|mHasVisible|mFreeze' | tr -s ' ' | tr '\n' ' ')"
# ---------------------------------------------------------------- slow the emulator's CPUs down to about the tablet's speed (host side: a cgroup quota on every vCPU thread). sothrottle <percent|off>
SOCG=/sys/fs/cgroup/soqemu
sothrottle(){ local q="$1" pid t n=0
  pid="$(pgrep -f 'qemu-system' | head -1)"; [ -n "$pid" ] || { info "SO throttle: no emulator process found"; return 1; }
  if [ ! -d "$SOCG" ]; then
    sudo mkdir -p "$SOCG" && echo "$pid" | sudo tee "$SOCG/cgroup.procs" >/dev/null || return 1
    info "SO throttle: threads of the emulator: $(for t in /proc/$pid/task/*; do cat $t/comm; done 2>/dev/null | sort | uniq -c | sort -rn | head -12 | tr -s ' ' | tr '\n' ';')"
    for t in /proc/$pid/task/*; do   # a vCPU thread is one that has spent time INSIDE the guest: guest_time, field 43 of its stat line (the name may hold blanks, so count after the last bracket)
      [ "$(sed 's/^.*) //' "$t/stat" 2>/dev/null | awk '{print $41+0}')" -gt 100 ] || continue
      sudo mkdir -p "$SOCG/v$n"; echo threaded | sudo tee "$SOCG/v$n/cgroup.type" >/dev/null; echo "${t##*/}" > "$OUT/so-vcpu-$n.txt"; n=$((n+1))
    done
    echo +cpu | sudo tee "$SOCG/cgroup.subtree_control" >/dev/null 2>&1
    for i in $(seq 0 $((n-1))); do sudo tee "$SOCG/v$i/cgroup.threads" < "$OUT/so-vcpu-$i.txt" >/dev/null 2>&1; done
    SO_VCPUS=$n
  fi
  for t in "$SOCG"/v*; do [ -d "$t" ] || continue; if [ "$q" = off ]; then echo "max 10000" | sudo tee "$t/cpu.max" >/dev/null; else echo "$((q*100)) 10000" | sudo tee "$t/cpu.max" >/dev/null; fi; done
  info "SO throttle: $q (vcpu threads ${SO_VCPUS:-0}); $(cat "$SOCG"/v0/cpu.max 2>/dev/null); threads in v0: $(cat "$SOCG"/v0/cgroup.threads 2>/dev/null | wc -l); type $(cat "$SOCG"/v0/cgroup.type 2>/dev/null)"
  [ "${SO_VCPUS:-0}" -gt 0 ]
}
sobench(){ # a fixed piece of single-thread work inside Android (ms): how much slower is the emulator now?
  adb shell 'S=$(date +%s%N); i=0; while [ $i -lt 60000 ]; do i=$((i+1)); done; E=$(date +%s%N); echo $(((E-S)/1000000))' 2>/dev/null | tr -d '\r'; }
socal(){ # socal <ms>: slow the CPUs until a return as shipped presses "Clear all" / has the list empty about <ms> after the start of the clean-up (the tablet's report 2026-11-10: 811 ms)
  local want="$1" full q c i; full="$(sobench)"
  q=$((100*full/400)); [ "$q" -gt 100 ] && q=100; [ "$q" -lt 15 ] && q=15
  for i in 1 2 3 4 5; do
    sothrottle "$q" || return 1
    so1 tile apps cal old "$i"; so1 tile apps cal old "$i"; so1 tile apps cal old "$i$i"; so1 tile apps cal old "$i$i$i"   # the middle one of three
    c="$(for f in "$i" "$i$i" "$i$i$i"; do grep -oE 'RESET recents \(complete\).*\+[0-9]+ms' "$OUT/so-raw-tile-apps-cal-old-$f.txt" | grep -oE '[0-9]+ms' | tail -1 | tr -dc '0-9\n'; done | sort -n | awk '{a[NR]=$1} END{print a[int((NR+1)/2)]}')"
    info "SO calibration $i: at ${q} percent the Recents clear took ${c:-?} ms (wanted $want), fixed work $(sobench) ms (full speed $full)"
    [ -n "$c" ] || { q=$((q+15)); continue; }
    [ "$c" -gt $((want*85/100)) ] && [ "$c" -lt $((want*118/100)) ] && break
    q="$(awk -v q="$q" -v c="$c" -v w="$want" 'BEGIN{n=q*exp(log(c/w)/1.35); if(n>100)n=100; if(n<12)n=12; printf "%d", n}')"
  done
  rm -f "$OUT"/so-raw-tile-apps-cal-*
}
# ---------------------------------------------------------------- the apps and the launcher
for f in soli quick ctl lm mail; do adb install -r -g "testnotifier/build/outputs/apk/$f/debug/testnotifier-$f-debug.apk" > "$OUT/so-install-$f.txt" 2>&1; done
adb install -r "$APK" > "$OUT/so-install-app.txt" 2>&1
adb shell pm grant "$PKG" android.permission.WRITE_SECURE_SETTINGS >/dev/null 2>&1
adb shell locksettings clear --old 1234 >/dev/null 2>&1; adb shell wm dismiss-keyguard >/dev/null 2>&1
ensurehome
sofeat(){ # sofeat <sol_keep_out true|false>: what Tj's release build has: Solitaire mode, tidy and clean start ON; no shell helper
  adb shell settings put secure enabled_accessibility_services "" >/dev/null 2>&1; sleep 1; adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 1
  adb shell "run-as $PKG sh -c 'mkdir -p shared_prefs; printf \"<?xml version=\\\"1.0\\\" encoding=\\\"utf-8\\\" standalone=\\\"yes\\\"?><map><boolean name=\\\"startup_open\\\" value=\\\"true\\\" /><boolean name=\\\"solitaire_mode\\\" value=\\\"true\\\" /><boolean name=\\\"sol_keep_out\\\" value=\\\"$1\\\" /><boolean name=\\\"tidy_return\\\" value=\\\"true\\\" /><boolean name=\\\"clean_start\\\" value=\\\"true\\\" /><boolean name=\\\"solitaire_first\\\" value=\\\"true\\\" /><boolean name=\\\"quiet_unlocked\\\" value=\\\"${SO_QUIET:-false}\\\" /><boolean name=\\\"profile_battery_saver_on_quickstep\\\" value=\\\"false\\\" /><boolean name=\\\"allow_setup_autorun\\\" value=\\\"true\\\" /><boolean name=\\\"home_patch\\\" value=\\\"false\\\" /><string name=\\\"return_app_label\\\">Solitaire</string><string name=\\\"qs_tiles_quickstep\\\">wifi,battery,custom(com.tj.launcher/.ReturnTile)</string></map>\" > shared_prefs/tj_features.xml'"
  setmode custom; rebindwait; home; sleep 3
}
sohelper(){ adb install -r -g solhost/build/outputs/apk/debug/solhost-debug.apk > "$OUT/so-install-host.txt" 2>&1; adb shell am force-stop "$PKG"; rebindwait; home   # the helper app of "Keep Solitaire out"; then one switch to Quickstep, so its tile list holds our tile
  adb shell am start -n "$PKG/com.tj.launcher.BackToCustomActivity" --ez ra_q true >/dev/null 2>&1; sleep 4; info "SO tiles in Quickstep: $(adb shell settings get secure sysui_qs_tiles | tr -d '\r' | cut -c1-200)"; }
somail(){ [ -n "${SO_ROWS:-}" ] && adb shell am broadcast -f 32 -n com.tj.testnotifier.mail/com.tj.testnotifier.MailReceiver --ei n "$SO_ROWS" --ei first 300 --ez rows true >/dev/null 2>&1; adb shell "am broadcast -f 32 -n com.tj.testnotifier.mail/com.tj.testnotifier.MailReceiver --ei n 3; am broadcast -f 32 -n com.tj.testnotifier.ctl/com.tj.testnotifier.MailReceiver --ez silent true" >/dev/null 2>&1; }   # three messages of a mail app, and a silent notification of another app that can be cleared too
soleft(){ adb shell dumpsys notification --dump-priority CRITICAL 2>/dev/null | tr -d '\r' | grep -oE 'NotificationRecord\(.*' | sed -E 's/.*pkg=([^ ]+) .* id=([0-9-]+) .*importance=([0-9]).*flags=(0x[0-9a-f]+).*/\1:\2:i\3:\4/' | grep -vE '^(android|com.android.systemui|com.tj.launcher):' | sed -E 's/com\.tj\./t./' | sort -u | tr '\n' ','; }   # SO2: every notification that is there: package:id:importance:flags
soopen(){ adb shell am start -n "$1" >/dev/null 2>&1; sleep "${2:-1.6}"; }
sobusy(){ adb shell "head -1 /proc/stat; grep MemAvailable /proc/meminfo" 2>/dev/null | tr -d '\r' | awk '/^cpu/{b=$2+$3+$4+$7+$8} /Mem/{m=int($2/1024)} END{print b+0, m+0}'; }   # ticks (10 ms) all processors worked since the start, and the free memory in MB
so1(){ # so1 <way> <scenario> <keepout> <variant> <round>: one return
  local q way="$1" sc="$2" ko="$3" v="$4" r="$5" f="$OUT/so-raw-$1-$2-$3-$(echo "$4" | tr ',' '+')-$5.txt"
  [ "$sc" = fresh ] && adb install -r -g testnotifier/build/outputs/apk/quick/debug/testnotifier-quick-debug.apk >/dev/null 2>&1   # an app that was just updated: nothing is known of it, so this return must wait long enough by itself
  adb shell am start -n "$PKG/com.tj.launcher.BackToCustomActivity" --ez ra_q true --ez exp_keep true --es exp "$v" >/dev/null 2>&1; sleep 2.5
  if [ "$sc" != idle ]; then
    soopen com.android.contacts/.activities.PeopleActivity; soopen "$SOCAL"; soopen com.android.settings/.Settings
    [ "$sc" = user ] && { adb shell am start -n com.tj.testnotifier.ctl/com.tj.testnotifier.MainActivity --ez quiet true >/dev/null 2>&1; sleep 2; }   # an ordinary installed app is the one that is left
    [ "$sc" = note ] && { soopen com.tj.testnotifier/.MainActivity 2; }
    [ "$sc" = link ] && { [ -n "$(adb shell pidof com.tj.linkmeter 2>/dev/null)" ] || { adb shell am start -n com.tj.linkmeter/com.tj.testnotifier.MainActivity --ez quiet true --ez hold true >/dev/null 2>&1; sleep 2; soopen com.android.settings/.Settings; }; }   # an app that is always kept, with its permanent notification
    [ "$sc" = twice ] && { adb shell am start -n com.tj.testnotifier/.MainActivity --ez quiet true --ez hold true >/dev/null 2>&1; sleep 2; adb shell input keyevent KEYCODE_HOME; sleep 3; adb shell am start -n com.tj.testnotifier/.MainActivity --ez quiet true --ez hold true >/dev/null 2>&1; sleep 3; }   # fifth review: the same app, left once before in this session (its notification was heard then)
    { [ "$sc" = hold ] || [ "$sc" = fresh ] || [ "$sc" = under ]; } && { adb shell am start -n com.tj.testnotifier/.MainActivity --ez quiet true --ez hold true >/dev/null 2>&1; sleep 2; }   # leaves a foreground service when it is left
    # SO2: the REAL Kestrel's way (KestrelLike): kr = the app that is left, for the first time in this session; krt = it was left once before (its service ran then); lmk = LinkMeter is left, Kestrel was left before and holds its page
    case "$sc" in kr|krt|lmk) adb shell am start -n com.tj.testnotifier/.MainActivity --ez quiet true --ez kestrel true >/dev/null 2>&1; sleep 2.5;; esac
    # SO2, the tablet's report: sw = the REAL Swell (Tj's volume app, its published APK) is switched on right after a press of Home, so its notification is heard, and an ordinary app is left; swq = it was switched on while the launcher was quiet, so its notification was not heard
    case "$sc" in sw|swq|swl) adb shell input keyevent KEYCODE_HOME; sleep 1; adb shell am start -n com.tj.swell/.MainActivity >/dev/null 2>&1; sleep 2; [ "$sc" = swq ] && sleep 10; adb shell input keyevent KEYCODE_VOLUME_UP; sleep 1.5; [ "$sc" = swl ] && { soopen com.android.settings/.Settings; sleep 62; }; adb shell am start -n com.tj.testnotifier.ctl/com.tj.testnotifier.MainActivity --ez quiet true >/dev/null 2>&1; sleep 2
      adb shell dumpsys activity services com.tj.swell 2>/dev/null | grep -q SwellService || info "SO Swell is NOT on before $way/$sc/$v #$r";; esac
    [ "$sc" = krt ] && { adb shell input keyevent KEYCODE_HOME; sleep 4; adb shell am start -n com.tj.testnotifier/.MainActivity --ez quiet true --ez kestrel true >/dev/null 2>&1; sleep 2.5; }
    [ "$sc" = lmk ] && { adb shell am start -n com.tj.linkmeter/com.tj.testnotifier.MainActivity --ez quiet true --ez always true >/dev/null 2>&1; sleep 4; }
  fi
  if [ "${SO_QUIET:-false}" = true ]; then sleep 8; q="$(adb shell dumpsys accessibility 2>/dev/null | tr -d '\r' | grep -oE 'eventTypes=[^,]*' | head -1)"; info "SO quiet before $way/$sc/$v #$r: ${q:-the helper is not listed (quiet)}"; fi   # "Quiet while unlocked" starts 6 s after the last thing that needs events
  [ -n "${SO_OUTLOOK:-}" ] && { adb shell am broadcast -f 32 -n com.tj.testnotifier.mail/com.tj.testnotifier.MailReceiver --ez outlook true --ei n 2 >/dev/null 2>&1; sleep 2; [ "$SO_OUTLOOK" = closed ] && { adb shell am kill com.tj.testnotifier.mail; sleep 1; }; }   # SO2: an app that shows its unread mail again when it is started (MailApp); closed = Android had closed it meanwhile
  [ "${SO_MAIL:-false}" = true ] && { somail; sleep 1.5; }   # SO2: mail arrives in the background while the launcher is quiet
  [ "$sc" = under ] && soopen com.android.settings/.Settings 3   # sixth review 1: the app that is known to answer late was replaced during the quiet stretch: nothing is left to wait for
  [ "${SO_COLD:-false}" = true ] && adb shell am kill "$SOSP" >/dev/null 2>&1   # sixth review 2: Android had closed the game's process meanwhile, so the game starts cold
  if [ "$way" = pin ]; then adb shell input keyevent KEYCODE_POWER; sleep 3; adb shell input keyevent KEYCODE_WAKEUP; sleep 2; adb shell input swipe 300 900 300 300 300; sleep 1.5; fi
  command adb logcat -c; command adb logcat -b events -c
  local c0 c1; c0="$(sobusy)"
  case "$way" in
    tile)  adb shell am start -n "$PKG/com.tj.launcher.BackToCustomActivity" --es via tile --es exp "$v" >/dev/null 2>&1;;
    icon)  adb shell am start -n "$PKG/com.tj.launcher.BackToCustomActivity" --es exp "$v" >/dev/null 2>&1;;
    gap)   adb shell settings put secure enabled_accessibility_services "" >/dev/null 2>&1; sleep 1; adb shell input keyevent KEYCODE_POWER; sleep 3; adb shell input keyevent KEYCODE_WAKEUP; sleep 1; adb shell wm dismiss-keyguard >/dev/null 2>&1; sleep 2
           adb shell settings put secure enabled_accessibility_services "$PKG/com.tj.launcher.TjAccessibilityService" >/dev/null 2>&1; adb shell settings put secure accessibility_enabled 1 >/dev/null 2>&1;;   # nobody saw the unlock: corrected when the helper is back
    home2) adb shell "input keyevent KEYCODE_HOME; input keyevent KEYCODE_HOME" >/dev/null 2>&1;;
    pin)   pad 1 2 3 4 e;;
    qs)    adb shell "cmd statusbar expand-settings; sleep 1.2; cmd statusbar click-tile com.tj.launcher/.ReturnTile" >/dev/null 2>&1;;   # the REAL quick-settings tile, with the panel open over the app
  esac
  [ -n "${SO_HOME:-}" ] && { sleep "$SO_HOME"; adb shell input keyevent KEYCODE_HOME; }
  sleep "${SO_WAIT:-6}"; c1="$(sobusy)"
  command adb logcat -d -b main,system,events -v epoch 2>/dev/null | tr -d '\r' | grep -E ' (RA|TjPush|SOLI|KLIKE|TjA11y|TjReset|TjRouter|TjSolHost) *: |request from [0-9]+ stopped|notification_enqueue|am_(stop_activity|on_stop_called|resume_activity|create_task|proc_start|kill|finish_activity|activity_launch_time)|wm_task_removed|START u0' > "$f"
  { echo "COST busy=$(( ${c1%% *} - ${c0%% *} )) memavail=${c1##* }"; echo "AFTER recents=$(adb shell dumpsys activity recents 2>/dev/null | tr -d '\r' | grep 'Recent #' | sed -E 's/.*(A|I)=([^ ]+).*/\2/; s/com\.android\./a./; s/com\.tj\./t./' | tr '\n' ',') fillers=$(adb shell dumpsys activity activities 2>/dev/null | grep -c 'BlankCard' | tr -d '\r\n ') stacks=$(adb shell dumpsys activity activities 2>/dev/null | grep -c 'Stack #' | tr -d '\r\n ') alive=$(for p in com.android.contacts "${SOCAL%%/*}" com.android.settings com.tj.testnotifier com.tj.testnotifier.mail; do adb shell pidof $p >/dev/null 2>&1 && printf '%s,' "${p##*.}"; done) notes=$(adb shell dumpsys notification 2>/dev/null | grep -c 'NotificationRecord(.*pkg=com.tj.testnotifier ' | tr -d '\r\n ') left=$(soleft) front=$(resumed | grep -oE '[a-zA-Z0-9_.]+/[a-zA-Z0-9_.]+' | head -1)"; } >> "$f"
  if [ "${SO_LOG:-false}" = true ]; then adb shell "run-as $PKG cat files/lock-events.log" 2>/dev/null | tr -d '\r' | awk -v v="$way/$sc/$v#$r" '/ROUTER custom home started directly|ROUTER home press|QUIET left/{n=NR} {a[NR]=$0} END{for(i=NR-24;i<=NR;i++) if(i>0 && a[i] ~ /RESET|TIDY|SF /) print "LOG " v " " a[i]}' | cut -c1-330 | tail -14 | while IFS= read -r l; do info "SO $l"; done; info "SO LEFT $way/$sc/$v#$r: $(tail -1 "$f" | grep -oE 'left=.*')"; fi   # what the launcher itself says about this return
}
soshade(){ # SO2: the panel with three mails, one silent notification that can be cleared and one that cannot: every node that says "clear all", in the order an accessibility service sees them
  somail; adb shell am start -n com.tj.linkmeter/com.tj.testnotifier.MainActivity --ez quiet true --ez always true >/dev/null 2>&1; sleep 3; adb shell input keyevent KEYCODE_HOME; sleep 2
  adb shell cmd statusbar expand-notifications; sleep 2; adb shell uiautomator dump /sdcard/so-shade.xml >/dev/null 2>&1; adb shell cat /sdcard/so-shade.xml 2>/dev/null | tr -d '\r' | sed 's/<node /\n<node /g' | grep -iE 'clear all|silent' | sed -E 's/ (index|checkable|checked|focusable|focused|scrollable|long-clickable|password|selected|package)="[^"]*"//g' | cut -c1-300 | while IFS= read -r l; do info "SO panel: $l"; done
  info "SO panel holds: $(soleft)"; adb shell cmd statusbar collapse; sleep 1; }
SOCAL="$(adb shell cmd package resolve-activity --brief -c android.intent.category.LAUNCHER com.android.calendar 2>/dev/null | tr -d '\r' | tail -1)"; case "$SOCAL" in */*) ;; *) SOCAL="com.android.deskclock/.DeskClock";; esac
soraw(){ echo "RAW $1"; sed -E 's/^ *[0-9]{6}([0-9.]+) +([0-9]+) +[0-9]+ [A-Z] /\1 \2 /' "$OUT/$1" | cut -c1-230 | head -${2:-120} | sed 's/^/RAW /'; }   # into the job log only (the artifact cannot be fetched by the session)
soblock(){ # soblock <way> <scenario> <keepout> <variants, space separated> <rounds> <tag>
  local way="$1" sc="$2" ko="$3" vs="$4" n="$5" tag="$6" r v
  for r in $(seq 1 "$n"); do for v in $vs; do so1 "$way" "$sc" "$ko" "$v" "$r"; done; done
  python3 -I tools/so_parse.py "$OUT" "$way" "$sc" "$ko" $vs > "$OUT/so-parsed.txt" 2>&1; while IFS= read -r l; do info "SO $tag $l"; done < "$OUT/so-parsed.txt"
  grep SLOWROUND "$OUT/so-parsed.txt" | while read -r v x rs; do for r in $rs; do soraw "so-raw-$way-$sc-$ko-$(echo "$v" | tr ',' '+')-$r.txt" 150 | grep -vE 'BlankCard|wm_task'; done; done   # much slower than its neighbours: its order of events into the job log
  for r in $(grep -lE 'nothing was cleared|NOT verified empty|no Clear all button' "$OUT"/so-raw-"$way-$sc-$ko"-*.txt 2>/dev/null | head -2); do soraw "$(basename "$r")" 80; done   # a clear that failed: its whole order of events into the job log
  mkdir -p "$OUT/so-$tag"; mv "$OUT"/so-raw-* "$OUT/so-$tag/" 2>/dev/null
}
# ---------------------------------------------------------------- SO3 (Tj, 2026-12-29): do blank cards of RecentsPush stay in Recents ("Settings" cards) when something comes in the middle of a return?
soblank(){ adb shell dumpsys activity recents 2>/dev/null | tr -d '\r' | grep 'Recent #' | grep -c 'com.tj.launcher.blankcard' | tr -d '\r\n '; }   # how many blank cards Android's Recents list holds now
sohwfind(){ # a real key press costs no new process, so presses can follow each other as a finger makes them: finds the input device and the key that Android reads as Home
  local d k; SOHW=""; for d in $(adb shell getevent -p 2>/dev/null | tr -d '\r' | awk '/add device/{print $NF}'); do for k in 102 172; do
    command adb logcat -b events -c; command adb logcat -c; adb shell "sendevent $d 1 $k 1; sendevent $d 0 0 0; sendevent $d 1 $k 0; sendevent $d 0 0 0" >/dev/null 2>&1; sleep 1.5
    command adb logcat -d 2>/dev/null | grep -q 'START u0 {act=android.intent.action.MAIN cat=\[android.intent.category.HOME\]' && { SOHW="$d $k"; break 2; }; done; done
  info "SO home key by hardware event: ${SOHW:-NOT found}"; [ -n "$SOHW" ]; }
sotaps(){ # sotaps <n> <seconds between>: the command line for n presses of Home
  local d="${SOHW% *}" k="${SOHW#* }" i o=""; for i in $(seq 1 "$1"); do o="$o sendevent $d 1 $k 1; sendevent $d 0 0 0; sendevent $d 1 $k 0; sendevent $d 0 0 0; sleep $2;"; done; echo "$o"; }
sotl(){ # sotl <file>: the time line of `sosample` in words: from .. to seconds: how many blank cards
  awk 'NR==1{t0=$1} {t=$1-t0; if($2!=v){ if(NR>1) o=o sprintf("%.1f to %.1f s: %d, ", a, t, v); a=t; v=$2 } l=t} END{print o sprintf("%.1f to %.1f s: %d", a, l, v)}' "$1"; }
sosample(){ adb shell "i=0; while [ \$i -lt $1 ]; do i=\$((i+1)); echo \$(cut -d' ' -f1 /proc/uptime) \$(dumpsys activity recents | grep 'Recent #' | grep -c com.tj.launcher.blankcard); sleep 0.25; done" 2>/dev/null | tr -d '\r'; }   # a look at Android's own list about three times a second
sodl(){ # sodl <what> <seconds> <round> <scenario>: how long do the blank cards live in a return that has notifications to clear (note) or an app to stop in Settings (hold)? what: none | off = the screen goes off <seconds> after the start, 5 s later it is woken and Quickstep begins | qs = Quickstep begins after <seconds>
  local w="$1" d="$2" r="$3" sc="$4" f="$OUT/so-raw-sodl-$1-$2-$4-$3.txt" B="$PKG/com.tj.launcher.BackToCustomActivity" q; q="am start -n $B --ez ra_q true --ez exp_keep true --es exp new"
  adb shell "$q" >/dev/null 2>&1; sleep 2.5; soopen "$SOCAL"
  [ "$sc" = note ] && soopen com.tj.testnotifier/.MainActivity 2
  [ "$sc" = hold ] && { adb shell am start -n com.tj.testnotifier/.MainActivity --ez quiet true --ez hold true >/dev/null 2>&1; sleep 2; }
  [ "$sc" = mail ] && { somail; sleep 1.5; }
  command adb logcat -c; command adb logcat -b events -c
  sosample 60 > "$f.tl" & local smp=$!; sleep 0.7
  case "$w" in
    none) adb shell "am start -n $B --es via tile --es exp new" >/dev/null 2>&1;;
    off)  adb shell "am start -n $B --es via tile --es exp new & sleep $d; input keyevent 26; sleep 5; input keyevent 224; sleep 0.6; wm dismiss-keyguard; $q; sleep 1; am start -n $SOCAL; wait" >/dev/null 2>&1;;
    qs)   adb shell "am start -n $B --es via tile --es exp new & sleep $d; $q; sleep 1; am start -n $SOCAL; wait" >/dev/null 2>&1;;
    kill) adb shell "am start -n $B --es via tile --es exp new & sleep $d; kill -9 \$(pidof $PKG); wait" >/dev/null 2>&1;;   # the launcher's process dies in the middle of the return
  esac
  wait "$smp" 2>/dev/null   # only the sampler: the scenario has a watchdog in the background that never ends
  command adb logcat -d -b main,system,events -v epoch 2>/dev/null | tr -d '\r' | grep -E ' (RA|TjPush|TjA11y|TjReset|TjRouter) *: |request from [0-9]+ stopped|wm_task_(created|removed)|START u0|screen_toggled' > "$f"
  info "SO sodl $w +$d $sc #$r: blank cards: $(sotl "$f.tl") | taken away: $(grep -oE 'blank cards taken away: [0-9]+' "$f" | tr -dc '0-9\n' | tr '\n' ',') | Quickstep began $(awk '/START u0.*tj_prearm|ra_q/{print $1}' "$f" | tail -1 | cut -c6-14)"
  [ "$r" = 1 ] && soraw "$(basename "$f")" 90; adb shell input keyevent KEYCODE_WAKEUP; adb shell wm dismiss-keyguard >/dev/null 2>&1; }
soback(){ # soback <label>: an ordinary, undisturbed return: takes leftover cards away and sets the count of failed pushes back; says so when it does not
  adb shell am start -n "$PKG/com.tj.launcher.BackToCustomActivity" --ez ra_q true --ez exp_keep true --es exp new >/dev/null 2>&1; sleep 2.5; soopen "$SOCAL"
  adb shell am start -n "$PKG/com.tj.launcher.BackToCustomActivity" --es via tile --es exp new >/dev/null 2>&1; sleep "${SO_WAIT:-6}"; local n; n="$(soblank)"; [ "$n" = 0 ] || info "SO after an ordinary return ($1): $n blank cards are STILL there"; }
sod(){ # sod <what> <seconds> <round>: one return, disturbed <seconds> after its start. what: home3 = a third press of Home | tileh = Home after the tile | tileh2 = twice Home after the tile | qs = back to Quickstep | off = the screen goes off | twice = to Quickstep and back again | none
  local w="$1" d="$2" r="$3" f="$OUT/so-raw-sod-$1-$2-$3.txt" a b c="-" B="$PKG/com.tj.launcher.BackToCustomActivity" held push fr
  adb shell am start -n "$B" --ez ra_q true --ez exp_keep true --es exp new >/dev/null 2>&1; sleep 2.5
  soopen com.android.contacts/.activities.PeopleActivity; soopen "$SOCAL"; adb shell am start -n com.tj.testnotifier.ctl/com.tj.testnotifier.MainActivity --ez quiet true >/dev/null 2>&1; sleep 2
  [ "${SO_QUIET:-false}" = true ] && sleep 8
  command adb logcat -c; command adb logcat -b events -c
  case "$w" in
    none)   adb shell "input keyevent 3 3" >/dev/null 2>&1;;
    sync)   adb shell "(logcat -b main -T 1 -s RA:I | grep -q -m1 'beginReturn home2'; sleep $d; $(sotaps 1 0)) & sleep 0.3; $(sotaps 2 0.12) wait" >/dev/null 2>&1;;   # the third press lands <seconds> after the launcher has begun the return
    ttaps*) adb shell "am start -n $B --es via tile --es exp new & sleep 0.1; $(sotaps "${w#ttaps}" "$d") wait" >/dev/null 2>&1;;   # the tile, then that many presses of Home
    taps*)  adb shell "$(sotaps "${w#taps}" "$d")" >/dev/null 2>&1;;   # taps3 .. taps6: that many presses of Home, <seconds> apart
    hhoff)  adb shell "$(sotaps 2 0.12) sleep $d; input keyevent 26" >/dev/null 2>&1;;   # Home twice, then the side key: the tablet is put away at once
    hhoffq) adb shell "input keyevent 3 3 26" >/dev/null 2>&1;;   # the same three keys without a pause
    home3)  adb shell "input keyevent 3 3 & sleep $d; input keyevent 3; wait" >/dev/null 2>&1;;
    tileh)  adb shell "am start -n $B --es via tile --es exp new & sleep $d; input keyevent 3; wait" >/dev/null 2>&1;;
    tileh2) adb shell "am start -n $B --es via tile --es exp new & sleep $d; input keyevent 3 3; wait" >/dev/null 2>&1;;
    qs)     adb shell "am start -n $B --es via tile --es exp new & sleep $d; am start -n $B --ez ra_q true --ez exp_keep true --es exp new; wait" >/dev/null 2>&1;;
    off)    adb shell "am start -n $B --es via tile --es exp new & sleep $d; input keyevent 26; wait" >/dev/null 2>&1;;
    twice)  adb shell "am start -n $B --es via tile --es exp new & sleep $d; am start -n $B --ez ra_q true --ez exp_keep true --es exp new; sleep 0.4; am start -n $B --es via tile --es exp new; wait" >/dev/null 2>&1;;
    tw-*)   adb shell "am start -n $B --es via tile --es exp ${w#tw-} & sleep $d; am start -n $B --ez ra_q true --ez exp_keep true --es exp ${w#tw-}; sleep 0.4; am start -n $B --es via tile --es exp ${w#tw-}; wait" >/dev/null 2>&1;;   # the same as v0.9.47 (tw-v47) or repaired (tw-new): two returns within a second
  esac
  sleep "${SO_WAIT:-6}"; a="$(soblank)"; sleep 4; b="$(soblank)"
  command adb logcat -d -b main,system,events -v epoch 2>/dev/null | tr -d '\r' | grep -E ' (RA|TjPush|SOLI|TjA11y|TjReset|TjRouter) *: |request from [0-9]+ stopped|am_(resume_activity|create_task|finish_activity)|wm_task_(created|removed)|START u0' > "$f"
  held="$(grep -cE 'request from [0-9]+ stopped' "$f")"; [ "$held" != 0 ] && held="$held (uid $(grep -oE 'request from [0-9]+ stopped' "$f" | tr -dc '0-9\n' | sort | uniq -c | tr -s ' ' | tr '\n' ',') ours is ${SOUID:=$(adb shell dumpsys package "$PKG" | tr -d '\r' | grep -m1 -oE 'userId=[0-9]+')})"; push="$(grep -oE 'push (ok|FAILED)[^,]*' "$f" | tr '\n' ';')"; fr="$(resumed | grep -oE '[a-zA-Z0-9_.]+/[a-zA-Z0-9_.]+' | head -1)"
  if [ "$b" != 0 ]; then sleep 16; c="$(soblank)"; fi
  case "$w" in tw-*) grep -q 'push FAILED' "$f" && { eval "SOF_${w#tw-}=\$((\${SOF_${w#tw-}:-0}+1))"; soraw "$(basename "$f")" 110; };; esac
  info "SO sod $w +$d #$r: blank cards after ${SO_WAIT:-6} s: $a, 4 s later: $b, 16 s later: $c | starts held back by Android: $held | $push | in front: $fr"
  [ "$b" = 0 ] && [ "${held%% *}" != 0 ] && { SOD_H=$((${SOD_H:-0}+1)); [ "$SOD_H" -le 3 ] && soraw "$(basename "$f")" 130; }   # a start was held back but nothing stayed: the order of events of the first three
  if [ "$b" != 0 ]; then SOD_N=$((${SOD_N:-0}+1)); [ "$SOD_N" -le "${SOD_RAW:-5}" ] && soraw "$(basename "$f")" 170
    if [ "$SOD_N" -le "${SOD_SEE:-8}" ]; then   # what Tj sees: into Quickstep, one app, the Recents screen; in turn as v0.9.47 and with the SO3 repair
      local V=v47; [ $((SOD_N%2)) = 0 ] && V=new; adb shell input keyevent KEYCODE_WAKEUP; sleep 0.5; adb shell wm dismiss-keyguard >/dev/null 2>&1; sleep 1; a="$(soblank)"
      adb shell am start -n "$B" --ez ra_q true --ez exp_keep true --es exp $V >/dev/null 2>&1; sleep 2.5; soopen "$SOCAL" 2; adb shell input keyevent KEYCODE_APP_SWITCH; sleep 3; c="$(soblank)"
      command adb exec-out screencap -p > "$OUT/so3-recents-$SOD_N-$V.png" 2>/dev/null; adb shell uiautomator dump /sdcard/so3.xml >/dev/null 2>&1; info "SO seen ($V) after $w +$d #$r: cards before Quickstep began: $a, on Quickstep's Recents screen: $c; it shows: $(adb shell cat /sdcard/so3.xml 2>/dev/null | tr -d '\r' | grep -oE 'text="[^"]+"' | tr '\n' ' ' | cut -c1-300)"; adb shell input keyevent KEYCODE_HOME; sleep 2
      [ $V = v47 ] && SEE_O="${SEE_O:-} $a>$c" || SEE_N="${SEE_N:-} $a>$c"
    fi; fi
  case "$w" in off|hhoff*) adb shell input keyevent KEYCODE_WAKEUP; sleep 1; adb shell wm dismiss-keyguard >/dev/null 2>&1; sleep 1;; esac
  case "$b$push" in 0*FAILED*|[1-9]*) soback "$w +$d #$r";; esac
}
sokeep(){ # sokeep <seconds> <round> <variant: new, or v47 = as v0.9.47>: cards that really STAY, made with nothing but what can happen on a tablet: the launcher's process dies <seconds> after the start of a return, and the accessibility helper does not come back. Then: Quickstep begins, one app, the Recents screen
  local d="$1" r="$2" v="$3" f="$OUT/so-raw-sokeep-$1-$2-$3.txt" B="$PKG/com.tj.launcher.BackToCustomActivity" q n0 n1 n2 tx; q="am start -n $B --ez ra_q true --ez exp_keep true --es exp $3"
  adb shell "$q" >/dev/null 2>&1; sleep 2.5; soopen com.android.contacts/.activities.PeopleActivity; soopen "$SOCAL"; command adb logcat -c; command adb logcat -b events -c
  adb shell "am start -n $B --es via tile --es exp new & sleep $d; kill -9 \$(pidof $PKG); cmd settings put secure enabled_accessibility_services ''; wait" >/dev/null 2>&1
  sleep 7; n0="$(soblank)"
  sosample 24 > "$f.tl" & local smp=$!; sleep 0.6; adb shell "$q" >/dev/null 2>&1; wait "$smp" 2>/dev/null
  n1="$(soblank)"; soopen "$SOCAL" 2; adb shell input keyevent KEYCODE_APP_SWITCH; sleep 3; n2="$(soblank)"
  command adb exec-out screencap -p > "$OUT/so3-keep-$d-$r-$v.png" 2>/dev/null; adb shell uiautomator dump /sdcard/so3.xml >/dev/null 2>&1; tx="$(adb shell cat /sdcard/so3.xml 2>/dev/null | tr -d '\r' | grep -oE 'text="[^"]+"' | tr '\n' ' ' | cut -c1-300)"
  command adb logcat -d -b main,system,events -v epoch 2>/dev/null | tr -d '\r' | grep -E ' (RA|TjPush|TjA11y|TjReset|TjRouter|TjTasks) *: |am_(proc_start|proc_died|kill)|wm_task_(created|removed)|START u0' > "$f"
  info "SO sokeep $v +$d #$r: blank cards before Quickstep: $n0 | from its start: $(sotl "$f.tl") | with an app and Recents open: $n2 | $(grep -oE 'blank cards[a-z ]* taken away[^,]*' "$f" | tr '\n' ';') | the Recents screen shows: $tx"
  if [ "$v" = v47 ]; then SOK_ON=$((${SOK_ON:-0}+(n0>0))); SOK_OL=$((${SOK_OL:-0}+(n2>0))); else SOK_N=$((${SOK_N:-0}+(n0>0))); SOK_L=$((${SOK_L:-0}+(n2>0))); fi; [ "$r" = 1 ] && soraw "$(basename "$f")" 80
  adb shell input keyevent KEYCODE_HOME; sleep 1; adb shell settings put secure enabled_accessibility_services "$PKG/com.tj.launcher.TjAccessibilityService" >/dev/null 2>&1; adb shell settings put secure accessibility_enabled 1 >/dev/null 2>&1; sleep 4; soback "keep +$d #$r"; }
sounl(){ # sounl <round> <variant>: one PIN unlock into Quickstep (the handshake), then the Recents screen: how long each takes. One line for each round into so-unl.txt: variant, Enter to unlock (the launcher's own number), its home resumed / first frame against the keyguard's going, key to Recents, processor time, the look for old cards
  local r="$1" v="$2" f="$OUT/so-raw-sounl-$1-$2.txt" B="$PKG/com.tj.launcher.BackToCustomActivity" c0 c1 k a res fr rec look u
  adb shell am start -n "$B" --ez ra_q true --ez exp_keep true --es exp "$v" >/dev/null 2>&1; sleep 2.5; soopen com.android.contacts/.activities.PeopleActivity; soopen "$SOCAL"
  adb shell am start -n "$B" --es via tile --es exp "$v" >/dev/null 2>&1; sleep "${SO_WAIT:-6}"
  adb shell input keyevent KEYCODE_POWER; sleep 3; adb shell input keyevent KEYCODE_WAKEUP; sleep 2; adb shell input swipe 300 900 300 300 300; sleep 1.5
  command adb logcat -c; command adb logcat -b events -c; c0="$(sobusy)"; pad d d 1 2 3 4 e; sleep 4; c1="$(sobusy)"
  soopen "$SOCAL" 2; k="$(adb shell 'date +%s.%N; input keyevent KEYCODE_APP_SWITCH' | tr -d '\r' | head -1)"; sleep 2.5
  command adb logcat -d -b main,system,events -v epoch 2>/dev/null | tr -d '\r' | grep -E ' (RA|TjPush|TjA11y|TjRouter) *: |am_(resume_activity|on_resume_called|activity_launch_time)|START u0' > "$f"
  adb shell "run-as $PKG tail -60 files/lock-events.log" 2>/dev/null | tr -d '\r' > "$f.log"
  a="$(grep 'UNLOCK handshake' "$f.log" | tail -1 | grep -oE 'unlock [0-9]+ ms' | tr -dc '0-9')"; u="$(grep UNLOCKSUM "$f.log" | tail -1)"; res="$(echo "$u" | grep -oE 'Launcher resumed -?[0-9]+' | grep -oE -- '-?[0-9]+$')"; fr="$(echo "$u" | grep -oE 'first frame -?[0-9]+' | grep -oE -- '-?[0-9]+$')"
  rec="$(awk -v k="$k" '/am_resume_activity/ && $1>k {printf "%d", ($1-k)*1000; exit}' "$f")"; look="$(grep -oE 'left by an earlier return: [0-9]+, looked for in [0-9]+' "$f" | tail -1 | grep -oE '[0-9]+$')"
  echo "$v ${a:--} ${res:--} ${fr:--} ${rec:--} $(( ${c1%% *} - ${c0%% *} )) ${look:--}" >> "$OUT/so-unl.txt"; [ "$r" = 1 ] && { soraw "$(basename "$f")" 60; soraw "$(basename "$f").log" 40; }
  adb shell input keyevent KEYCODE_HOME; sleep 1; }
sounlsum(){ python3 -I - "$OUT/so-unl.txt" <<'PY' | while IFS= read -r l; do info "SO unlock $l"; done
import sys,statistics as st
rows=[l.split() for l in open(sys.argv[1])]
names=['Enter to unlock ms','home resumed ms','first frame ms','key to Recents ms','processor ticks','look for old cards us']
for i,n in enumerate(names,1):
    for v in ('v47','new'):
        x=[int(r[i]) for r in rows if r[0]==v and r[i]!='-' and int(r[i])<20000*(1+9*(i==6))]   # an Enter that the launcher did not see gives a number of half a minute
        q=st.quantiles(x,n=4) if len(x)>3 else [0,0,0]
        print(n,v,('median %g, middle half %g to %g, average %.1f, from %d to %d, n=%d'%(st.median(x),q[0],q[2],st.mean(x),min(x),max(x),len(x))) if x else 'none')
PY
}
sores(){ local p; p="$(adb shell pidof $PKG | tr -d '\r' | cut -d' ' -f1)"; info "SO $1: threads $(adb shell "ls /proc/$p/task | wc -l" | tr -d '\r\n '), open files $(adb shell "ls /proc/$p/fd | wc -l" | tr -d '\r\n '), memory (PSS) $(adb shell dumpsys meminfo $PKG 2>/dev/null | tr -d '\r' | awk '/TOTAL/{print $2; exit}') kB, up $(adb shell cut -d' ' -f1 /proc/uptime | tr -d '\r') s, pid $p"; }   # leaks
# ---------------------------------------------------------------- the plan
SO_PLAN="${SO_PLAN:-n1}"
info "SO bench: 60000 shell loops take $(sobench) ms at full speed"
case "$SO_PLAN" in
  # The three variants of every plan, measured in ONE build and one boot, turn by turn (Exp.java): old = v0.9.45, fix = the clean-up on screen with the SO1 repairs (the switch "Solitaire first" OFF), new = as shipped.
  # The plans of the study itself (spike, push, look, tune, fast, late, d1 - d3, e1, q1, p1, t1, t2) measured switches that are gone from the app: git show 00611043:tools/so_section.sh; their results: research/so1-results/.
  n1)      # keep-out OFF, the tile: nothing opened, an ordinary app, a notification, an app that shows its notification only when it is left (Kestrel), one that is always kept (LinkMeter); then at about the tablet's speed
    sofeat false
    soblock tile idle off "old fix new" 6 fast; soblock tile user off "old fix new" 7 fast; soraw so-fast/so-raw-tile-user-off-new-3.txt 110
    soblock tile note off "old fix new" 5 fast; soraw so-fast/so-raw-tile-note-off-new-3.txt 130
    soblock tile hold off "old fix new" 5 fast; soraw so-fast/so-raw-tile-hold-off-new-4.txt 130
    soblock tile link off "old fix new" 5 fast; soraw so-fast/so-raw-tile-link-off-new-5.txt 100
    if SO_WAIT=8 socal 811; then SO_WAIT=9; soblock tile user off "old fix new" 6 slow; soblock tile note off "old fix new" 4 slow; soblock tile hold off "old fix new" 4 slow; SO_WAIT=6; sothrottle off; fi
    ;;
  c13|c12|c12s|c11|c11s|k2|k2s|k1|k1s|c10|c10s|c8|c8s|c9s|c9x|c6|c6s|c7|c7s|c1|c1s|c2|c2s|c3|c3s|c4|c4s|c5|c5s|c5x)   # c13 = the keys that leave cards (Home, Home, side key in one go), eight times | c12 = two returns within a second: how many pushes fail, as v0.9.47 and repaired | c11 = Home twice, then the screen off at once | k1 = the unlock into Quickstep and the Recents screen, as v0.9.47 and repaired, turn by turn | c10 = cards that stay for certain (process dead, helper away): what the unlocked side shows, BEFORE and AFTER the SO3 repair | c8 = the launcher's process dies in the middle of a return | c9 = Home pressed again and again for up to 6 s (somebody waiting for a slow tablet) | c6 = how long the cards live in a return that has more to do, and when the screen goes off or Quickstep begins in the middle of it | c5 = eight presses of Home close together, so one lands in every step of the return; x = twice as slow as the tablet | c4 = one more press of Home, timed from the moment the launcher begins the return (0 to 0.4 s in steps of 0.02) | c3 = Home pressed three to six times by hardware event, 0.05 to 0.4 s apart (what an impatient finger does) | SO3: blank cards that stay. c1 = a third press of Home, and Home after the tile, at many moments; c2 = other things that come in the middle (back to Quickstep, screen off, a second return); s = at about the tablet's speed
    adb shell cmd appops set "$PKG" GET_USAGE_STATS allow >/dev/null 2>&1; adb shell pm grant "$PKG" android.permission.DUMP >/dev/null 2>&1; adb shell pm grant "$PKG" android.permission.PACKAGE_USAGE_STATS >/dev/null 2>&1
    sofeat true; sohelper; SOD_N=0; SO_GO=1
    case "$SO_PLAN" in *s) SO_GO=0; if SO_WAIT=8 socal 811; then SO_GO=1; SO_WAIT=8; fi;; *x) SO_GO=0; if SO_WAIT=10 socal 1500; then SO_GO=1; SO_WAIT=11; fi;; esac
    if [ "$SO_GO" = 1 ]; then
      for r in 1 2 3; do sod none 0 $r; done
      case "$SO_PLAN" in
        c1|c1s) for r in 1 2; do for d in 0 0.1 0.2 0.3 0.4 0.5 0.6 0.7 0.8 1.0 1.2 1.5; do sod home3 $d $r; done; done; for d in 0.1 0.3 0.5 0.7 0.9 1.2; do sod tileh $d 1; done; for d in 0.2 0.5 0.8; do sod tileh2 $d 1; done;;
        c13*) for r in 1 2 3 4 5 6 7 8; do sod hhoffq 0 $r; done;;
        c12*) for r in 1 2 3 4 5; do for d in 0.1 0.15 0.2 0.25 0.3; do sod tw-v47 $d $r; sod tw-new $d $r; done; done; info "SO two returns within a second, 25 rounds each: a push failed as v0.9.47: ${SOF_v47:-0}, repaired: ${SOF_new:-0}";;
        c11*) sohwfind; for r in 1 2 3; do sod hhoffq 0 $r; for d in 0 0.05 0.1 0.15 0.2 0.3 0.4 0.6 0.9; do sod hhoff $d $r; done; done;;
        k2*) rm -f "$OUT/so-unl.txt"; adb shell locksettings set-pin 1234 >/dev/null 2>&1; sounl 0 new; rm -f "$OUT/so-unl.txt"; sores "before the unlocks"; r=1; for b in v47 new new v47; do for i in 1 2 3 4 5 6 7 8 9; do sounl $r $b; r=$((r+1)); done; sores "after 9 more unlocks $b"; done   # in blocks, so a leak would show in one kind of block
             sounlsum; adb shell locksettings clear --old 1234 >/dev/null 2>&1; adb shell wm dismiss-keyguard >/dev/null 2>&1; sleep 1;;
        k1*) rm -f "$OUT/so-unl.txt"; adb shell locksettings set-pin 1234 >/dev/null 2>&1; sounl 0 new; rm -f "$OUT/so-unl.txt"; sores "before the unlocks"; for r in 1 2 3 4 5 6 7 8 9 10; do if [ $((r%2)) = 0 ]; then sounl $r new; sounl $r v47; else sounl $r v47; sounl $r new; fi; done
             sores "after 20 unlocks"; sounlsum; adb shell locksettings clear --old 1234 >/dev/null 2>&1; adb shell wm dismiss-keyguard >/dev/null 2>&1; sleep 1;;
        c10*) SOK_N=0; SOK_L=0; SOK_ON=0; SOK_OL=0; for r in 1 2 3; do for d in 0.6 0.9; do for v in v47 new; do sokeep $d $r $v; done; done; done
              info "SO sokeep: as v0.9.47: returns that left cards: $SOK_ON, sessions whose Recents still held them: $SOK_OL | repaired: left cards: $SOK_N, still held: $SOK_L"
              check "SO3: the test really left cards behind, with v0.9.47's behaviour they are still in Quickstep's Recents" test "$SOK_OL" -gt 0; check "SO3: ... and with the repair the same cards are gone when Quickstep is there" test "$SOK_N" -gt 0 -a "$SOK_L" = 0;;
        c8*) for sc in note mail hold; do sodl none 0 1 $sc; done; for r in 1 2; do for d in 0.5 0.8 1.1 1.5 2.0; do for sc in note hold; do sodl kill $d $r $sc; done; done; done;;
        c9*) sohwfind; for r in 1 2 3; do for n in "12 0.03" "12 0.15" "16 0.25" "16 0.4" "8 0.7"; do sod taps${n% *} ${n#* } $r; sod ttaps${n% *} ${n#* } $r; done; done;;
        c3*) sohwfind; for r in 1 2 3; do for n in 3 4 5; do for d in 0.05 0.1 0.15 0.2 0.3 0.4; do sod taps$n $d $r; done; done; done;;
        c4*) sohwfind; for r in 1 2; do for d in 0 0.02 0.04 0.06 0.08 0.1 0.12 0.14 0.16 0.18 0.2 0.22 0.24 0.26 0.28 0.3 0.35 0.4; do sod sync $d $r; done; done;;
        c6*) for sc in note mail hold; do sodl none 0 1 $sc; done; for d in 0.4 1.0 1.8 3.0; do for sc in note mail hold; do sodl off $d 1 $sc; done; done;;
        c7*) for sc in note mail hold; do sodl none 0 1 $sc; done; for d in 0.6 1.2 2.0; do for sc in note mail hold; do sodl qs $d 1 $sc; done; done;;
        c5*) sohwfind; for r in 1 2 3 4 5 6; do for d in 0.01 0.03 0.06 0.1; do sod taps8 $d $r; done; for d in 0.02 0.05 0.1; do sod taps4 $d $r; done; done;;
        c2*) for r in 1 2; do for d in 0.2 0.4 0.6 0.8 1.0 1.3 1.7; do sod qs $d $r; sod twice $d $r; done; done; for d in 0.1 0.3 0.5 0.8 1.2; do sod off $d 1; done;;
      esac
    fi
    SO_WAIT=6; case "$SO_PLAN" in *s|*x) sothrottle off;; esac
    info "SO sod: rounds with blank cards that stayed: ${SOD_N:-0} | cards before Quickstep > on its Recents screen, as v0.9.47:${SEE_O:- -} | with the repair:${SEE_N:- -}"
    ;;
  v1|v2|v1s) # SO3: every way back, as v0.9.47 (token v47: no look for old cards when Quickstep begins) against the repair, turn by turn in ONE build, one boot and one machine (two machines differ by 5 to 10 percent); v2 = the other order
    sofeat true; sohelper; VS="v47 new"; [ "$SO_PLAN" = v2 ] && VS="new v47"; T=fast; N=8; VGO=1
    [ "$SO_PLAN" = v1s ] && { N=6; T=slow; VGO=0; SO_WAIT=8; socal 811 && { VGO=1; SO_WAIT=9; }; }
    if [ $VGO = 1 ]; then
      soblock qs user helper "$VS" $N $T; soblock qs note helper "$VS" $N $T; soblock home2 user helper "$VS" $N $T; soblock icon user helper "$VS" $N $T
      adb shell locksettings set-pin 1234 >/dev/null 2>&1
      soblock pin user helper "$VS" $N $T; soblock pin idle helper "$VS" $N $T; soblock pin note helper "$VS" $N $T
      adb shell locksettings clear --old 1234 >/dev/null 2>&1; adb shell wm dismiss-keyguard >/dev/null 2>&1; sleep 1
    fi
    SO_WAIT=6; [ $T = slow ] && sothrottle off
    ;;
  n2)      # as on the tablet: keep-out ON with its helper app, the REAL quick-settings tile, the double Home, the PIN; then at about the tablet's speed
    sofeat true; sohelper
    soblock qs user helper "old fix new" 6 fast; soraw so-fast/so-raw-qs-user-helper-new-3.txt 110; soblock qs note helper "old fix new" 4 fast; soblock home2 user helper "old fix new" 5 fast
    adb shell locksettings set-pin 1234 >/dev/null 2>&1
    soblock pin user helper "old fix new" 7 fast; soraw so-fast/so-raw-pin-user-helper-new-3.txt 110; soblock pin idle helper "old fix new" 5 fast; soblock pin note helper "old fix new" 4 fast
    adb shell locksettings clear --old 1234 >/dev/null 2>&1; adb shell wm dismiss-keyguard >/dev/null 2>&1; sleep 1
    ;;
  n2s)     # n2 at about the tablet's speed
    sofeat true; sohelper
    if SO_WAIT=8 socal 811; then SO_WAIT=9; soblock qs user helper "old fix new" 6 slow; soblock qs note helper "old fix new" 4 slow; soblock home2 user helper "old fix new" 4 slow
      adb shell locksettings set-pin 1234 >/dev/null 2>&1; soblock pin user helper "old fix new" 7 slow; soblock pin note helper "old fix new" 4 slow
      adb shell locksettings clear --old 1234 >/dev/null 2>&1; adb shell wm dismiss-keyguard >/dev/null 2>&1; SO_WAIT=6; sothrottle off; fi
    ;;
  n3)      # the rest: the app icon, keep-out ON without the helper app, the return after the accessibility helper was away, and an Android on which the push does not work (failpush: twice the fallback, then the old way at once)
    sofeat false
    soblock icon user off "old new" 5 fast; soblock home2 note off "old fix new" 4 fast
    adb shell cmd appops set "$PKG" GET_USAGE_STATS allow >/dev/null 2>&1; SO_WAIT=9; soblock gap user off "old fix new" 5 fast; soraw so-fast/so-raw-gap-user-off-new-3.txt 120; SO_WAIT=6
    adb shell locksettings set-pin 1234 >/dev/null 2>&1; soblock pin user off "old fix new" 7 fast; soblock pin hold off "old fix new" 4 fast
    adb shell locksettings clear --old 1234 >/dev/null 2>&1; adb shell wm dismiss-keyguard >/dev/null 2>&1; sleep 1
    sofeat true; soblock tile user own "old fix new" 5 fast; soblock tile note own "old new" 4 fast
    SO_WAIT=9; soblock tile user own "failpush" 4 fast; soraw so-fast/so-raw-tile-user-own-failpush-1.txt 130; soraw so-fast/so-raw-tile-user-own-failpush-3.txt 90; SO_WAIT=6
    info "SO failures noted: $(adb shell "run-as $PKG cat shared_prefs/tj_quick_return.xml" 2>/dev/null | tr -d '\r\n' | grep -oE '\|[0-9]+<' )"
    ;;
  boost)   # third review F6: Android's "an app is being launched" power hint: every start switches it on, the game's own resume must switch it off after the last blank card (the trace names every call to the power HAL)
    sofeat true; sohelper; info "SO boost: power HAL: $(adb shell lshal 2>/dev/null | grep -i 'power@' | awk '{print $2}' | sort -u | tr '\n' ' '); trace category: $(adb shell atrace --list_categories 2>/dev/null | grep -w hal | tr -s ' ')"
    soboost(){ # soboost <way> <scenario> <round>
      local f="$OUT/so-boost-$1-$2-$3.txt" c n; adb shell 'atrace --async_start -b 8192 hal' >/dev/null 2>&1; so1 "$1" "$2" helper new "$3"; adb shell 'atrace --async_stop' 2>/dev/null | tr -d '\r' | grep 'powerHint' > "$f"
      c="$(grep -oE 'the last at [0-9]+' "$OUT/so-raw-$1-$2-helper-new-$3.txt" | tail -1 | tr -dc '0-9')"
      n="$(grep -oE ' [0-9]+\.[0-9]+: ' "$f" | tr -d ' :' | awk -v c="${c:-0}" '{t=int($1*1000); if(t>c-1500&&t<=c+1) b++; if(t>c+1){a++; l=l" +"(t-c)}} END{print b+0" up to the last card, "a+0" after it:"l}')"
      info "SO boost $1/$2 round $3: power hints $n ms | $(grep -oE 'push (ok|FAILED)|tick (done|NOT seen) \+[0-9]+' "$OUT/so-raw-$1-$2-helper-new-$3.txt" | tr '\n' ',')"; }
    for r in 1 2 3; do soboost tile user $r; soboost home2 user $r; done; soboost tile hold 1; soboost tile hold 2; soraw so-raw-tile-hold-helper-new-2.txt 170
    adb shell locksettings set-pin 1234 >/dev/null 2>&1; for r in 1 2 3; do soboost pin user $r; done; soraw so-raw-pin-user-helper-new-3.txt 130
    ;;
  u1)      # third review F1, with the token `unified` (one launcher for both worlds): Home (and Back) pressed soon after a return; the old layout must be covered until the custom one is loaded
    sofeat true; sohelper
    soblock qs user helper "old new" 5 fast; soblock qs note helper "new" 3 fast; soblock home2 user helper "old new" 4 fast
    for h in 0.2 0.5 1.0; do for w in tile; do SO_HOME=$h so1 $w user helper new "$h"; soraw "so-raw-$w-user-helper-new-$h.txt" 130 | grep -vE 'Blank|wm_task|am_kill|finish_activity'; done; done
    adb shell locksettings set-pin 1234 >/dev/null 2>&1; soblock pin user helper "old new" 6 fast; soblock pin idle helper "old new" 4 fast
    for h in 0.3 0.7; do SO_HOME=$h so1 pin user helper new "$h"; soraw "so-raw-pin-user-helper-new-$h.txt" 130 | grep -vE 'Blank|wm_task|am_kill|finish_activity'; done
    info "SO unified: the launcher's own log: $(adb shell "run-as $PKG cat files/lock-events.log" 2>/dev/null | tr -d '\r' | grep PROFILE | tail -14 | cut -c1-150 | tr '\n' '|')"
    ;;
  n5)      # Tj's exact settings, with the token `unified`: one launcher for both worlds AND "Quiet while unlocked" (no window events in Quickstep, every session ends with the shade marked as dirty), sessions longer than 8 s
    SO_QUIET=true; adb shell cmd appops set "$PKG" GET_USAGE_STATS allow >/dev/null 2>&1; sofeat true; sohelper
    soblock qs user helper "old new" 5 fast; soraw so-fast/so-raw-qs-user-helper-new-3.txt 130; soblock qs hold helper "old new" 5 fast; soraw so-fast/so-raw-qs-hold-helper-new-2.txt 130; soraw so-fast/so-raw-qs-hold-helper-new-5.txt 130
    soblock qs twice helper "old new" 5 fast; soraw so-fast/so-raw-qs-twice-helper-new-4.txt 130; soblock home2 twice helper "old new" 4 fast
    soblock qs link helper "old new" 4 fast; soblock home2 user helper "old new" 4 fast
    adb shell locksettings set-pin 1234 >/dev/null 2>&1
    soblock pin user helper "old new" 6 fast; soraw so-fast/so-raw-pin-user-helper-new-3.txt 130; soblock pin hold helper "old new" 4 fast; soraw so-fast/so-raw-pin-hold-helper-new-3.txt 130; soblock pin link helper "old new" 4 fast
    info "SO n5: the launcher's own log: $(adb shell "run-as $PKG cat files/lock-events.log" 2>/dev/null | tr -d '\r' | grep -E 'QUIET|not ready' | tail -12 | cut -c1-150 | tr '\n' '|')"
    ;;
  n5s)     # n5 at about the tablet's speed
    SO_QUIET=true; adb shell cmd appops set "$PKG" GET_USAGE_STATS allow >/dev/null 2>&1; sofeat true; sohelper
    if SO_WAIT=8 socal 811; then SO_WAIT=9; soblock qs user helper "old new" 5 slow; soraw so-slow/so-raw-qs-user-helper-new-3.txt 130; soblock qs hold helper "old new" 4 slow; soblock home2 user helper "old new" 4 slow
      adb shell locksettings set-pin 1234 >/dev/null 2>&1; soblock pin user helper "old new" 5 slow; soraw so-slow/so-raw-pin-user-helper-new-3.txt 130; soblock pin link helper "old new" 4 slow; SO_WAIT=6; sothrottle off; fi
    ;;
  n7)      # n5s, only the apps that show a notification when they are left: freshly updated, known, left twice
    SO_QUIET=true; adb shell cmd appops set "$PKG" GET_USAGE_STATS allow >/dev/null 2>&1; sofeat true; sohelper
    soblock home2 twice helper "old new" 6 fast; soraw so-fast/so-raw-home2-twice-helper-new-4.txt 130; soblock qs hold helper "old new" 5 fast; soblock qs fresh helper "old new" 4 fast
    if SO_WAIT=8 socal 811; then SO_WAIT=10; soblock qs fresh helper "old new" 6 slow; soraw so-slow/so-raw-qs-fresh-helper-new-2.txt 160; soblock qs hold helper "old new" 5 slow; soraw so-slow/so-raw-qs-hold-helper-new-3.txt 160; soblock home2 twice helper "old new" 5 slow; soraw so-slow/so-raw-home2-twice-helper-new-3.txt 130; soblock qs user helper "old new" 4 slow; SO_WAIT=6; sothrottle off; fi
    ;;
  n8)      # n7's case on a much slower device than the tablet (Recents clear 1300 ms instead of 811): does the wait for a late notification still see it?
    SO_QUIET=true; adb shell cmd appops set "$PKG" GET_USAGE_STATS allow >/dev/null 2>&1; sofeat true; sohelper
    if SO_WAIT=10 socal 1300; then SO_WAIT=13; soblock qs hold helper "old new" 6 slow; soraw so-slow/so-raw-qs-hold-helper-new-2.txt 160; soblock qs fresh helper "new" 4 slow; soraw so-slow/so-raw-qs-fresh-helper-new-3.txt 160; soblock tile hold helper "new" 4 slow; SO_WAIT=6; sothrottle off; fi
    ;;
  n9)      # sixth review: the game starts cold (Android had closed its process), at the tablet's speed and much slower; and an app that was replaced by Settings during the quiet stretch (scenario under)
    SO_QUIET=true; adb shell cmd appops set "$PKG" GET_USAGE_STATS allow >/dev/null 2>&1; sofeat true; sohelper
    soblock qs under helper "old new" 5 fast; soraw so-fast/so-raw-qs-under-helper-new-3.txt 160
    if SO_WAIT=8 socal 811; then SO_WAIT=12; SO_COLD=true; soblock qs hold helper "old new" 6 slow; soraw so-slow/so-raw-qs-hold-helper-new-3.txt 170; soblock qs user helper "old new" 4 slow; SO_COLD=false; soblock qs under helper "old new" 4 slow; SO_WAIT=6; sothrottle off; fi
    ;;
  k4)      # SO2: k3's Swell rounds alone, and what the panel shows an accessibility service of Swell's row
    SO_QUIET=true; SO_LOG=true; adb shell cmd appops set "$PKG" GET_USAGE_STATS allow >/dev/null 2>&1; adb shell pm grant "$PKG" android.permission.DUMP >/dev/null 2>&1; adb shell pm grant "$PKG" android.permission.PACKAGE_USAGE_STATS >/dev/null 2>&1
    mkdir -p "$OUT/swell"; curl -fsSL -m 60 -o "$OUT/swell/Swell-1.0.apk" https://github.com/tjshea90/Swell/releases/download/v1.0/Swell-1.0.apk; adb install -r -g "$OUT"/swell/*.apk 2>&1 | tail -1
    sofeat true; sohelper
    adb shell am start -n com.tj.swell/.MainActivity >/dev/null 2>&1; sleep 2.5; adb shell input keyevent KEYCODE_VOLUME_UP; sleep 1; adb shell input keyevent KEYCODE_HOME; sleep 2; adb shell cmd statusbar expand-notifications; sleep 2
    adb shell uiautomator dump /sdcard/so-swell.xml >/dev/null 2>&1; adb shell cat /sdcard/so-swell.xml 2>/dev/null | tr -d '\r' | sed 's/<node /\n<node /g' | sed -E 's/ (index|package|checkable|checked|focusable|focused|scrollable|long-clickable|password|selected|enabled)="[^"]*"//g' | grep -iE 'swell|expand|action|turn off|quieter|louder' | cut -c1-260 | head -30 | while IFS= read -r l; do info "SO Swell row: $l"; done
    adb shell cmd statusbar collapse; sleep 1
    soblock home2 sw helper "v46 new" 3 fast; soraw so-fast/so-raw-home2-sw-helper-new-3.txt 150; soblock home2 swq helper "v46 new" 3 fast; soraw so-fast/so-raw-home2-swq-helper-new-3.txt 170
    SO_WAIT=9; SO_OUTLOOK=open; soblock home2 swq helper "v46 new" 3 both; soraw so-both/so-raw-home2-swq-helper-new-3.txt 170; SO_OUTLOOK=""; SO_LOG=false
    ;;
  k6)      # SO2: Swell 1.1 (released 2026-12-26, ends itself when its card is swiped away; a card that Android trims more than 60 s after its screen was left does not count as swiped): sw = left a moment ago, swl = more than a minute ago
    SO_QUIET=true; SO_LOG=true; adb shell cmd appops set "$PKG" GET_USAGE_STATS allow >/dev/null 2>&1; adb shell pm grant "$PKG" android.permission.DUMP >/dev/null 2>&1; adb shell pm grant "$PKG" android.permission.PACKAGE_USAGE_STATS >/dev/null 2>&1
    mkdir -p "$OUT/swell"; curl -fsSL -m 60 -o "$OUT/swell/Swell-1.1.apk" https://github.com/tjshea90/Swell/releases/download/v1.1/Swell-1.1.apk; adb install -r -g "$OUT"/swell/*.apk 2>&1 | tail -1; info "SO Swell: $(adb shell dumpsys package com.tj.swell | grep -m1 versionName | tr -d '\r ')"
    sofeat true; sohelper
    soblock home2 sw helper "v46 new new,unheard" 3 fast; soraw so-fast/so-raw-home2-sw-helper-new-3.txt 150
    soblock home2 swl helper "v46 new new,unheard" 3 long; soraw so-long/so-raw-home2-swl-helper-new-3.txt 150; soraw "so-long/so-raw-home2-swl-helper-new+unheard-3.txt" 150
    SO_LOG=false
    ;;
  k5)      # SO2: Swell's real button in the panel (token unheard: the launcher acts as if it had not heard Swell's notification), fast and at the tablet's speed, with and without mail
    SO_QUIET=true; SO_LOG=true; adb shell cmd appops set "$PKG" GET_USAGE_STATS allow >/dev/null 2>&1; adb shell pm grant "$PKG" android.permission.DUMP >/dev/null 2>&1; adb shell pm grant "$PKG" android.permission.PACKAGE_USAGE_STATS >/dev/null 2>&1
    mkdir -p "$OUT/swell"; curl -fsSL -m 60 -o "$OUT/swell/Swell-1.0.apk" https://github.com/tjshea90/Swell/releases/download/v1.0/Swell-1.0.apk; adb install -r -g "$OUT"/swell/*.apk 2>&1 | tail -1
    sofeat true; sohelper
    soblock home2 sw helper "new,unheard" 3 fast; soraw "so-fast/so-raw-home2-sw-helper-new+unheard-2.txt" 170; SO_WAIT=9; SO_OUTLOOK=open; soblock home2 sw helper "new,unheard" 3 both; soraw "so-both/so-raw-home2-sw-helper-new+unheard-2.txt" 170; SO_OUTLOOK=""
    if SO_WAIT=8 socal 811; then SO_WAIT=12; soblock home2 sw helper "v46 new new,unheard" 5 slow; soraw "so-slow/so-raw-home2-sw-helper-new+unheard-3.txt" 170; SO_OUTLOOK=open; soblock home2 sw helper "v46 new new,unheard" 5 slowboth; SO_OUTLOOK=""; SO_WAIT=6; sothrottle off; fi
    SO_LOG=false
    ;;
  k3)      # SO2, what the tablet's report shows (2026-12-25 19:30): Swell switched on, Outlook's mail in the panel; v0.9.46 (v46) against the new version (new), at the tablet's speed. sw: Swell's notification was heard; swq: it was not
    SO_QUIET=true; SO_LOG=true; adb shell cmd appops set "$PKG" GET_USAGE_STATS allow >/dev/null 2>&1; adb shell pm grant "$PKG" android.permission.DUMP >/dev/null 2>&1; adb shell pm grant "$PKG" android.permission.PACKAGE_USAGE_STATS >/dev/null 2>&1
    mkdir -p "$OUT/swell"; curl -fsSL -m 60 -o "$OUT/swell/Swell-1.0.apk" https://github.com/tjshea90/Swell/releases/download/v1.0/Swell-1.0.apk; adb install -r -g "$OUT"/swell/*.apk 2>&1 | tail -1; info "SO Swell: $(ls "$OUT/swell" | tr '\n' ' ') $(adb shell dumpsys package com.tj.swell | grep -m1 versionName | tr -d '\r ')"
    sofeat true; sohelper
    soblock home2 sw helper "v46 new" 3 fast; soraw so-fast/so-raw-home2-sw-helper-new-3.txt 150; soblock home2 swq helper "v46 new" 3 fast; soraw so-fast/so-raw-home2-swq-helper-new-3.txt 170
    SO_WAIT=9; SO_OUTLOOK=open; soblock home2 user helper "v46 new" 3 open; soraw so-open/so-raw-home2-user-helper-v46-3.txt 150; soraw so-open/so-raw-home2-user-helper-new-3.txt 150
    SO_OUTLOOK=closed; soblock home2 user helper "v46 new" 3 closed; soraw so-closed/so-raw-home2-user-helper-new-3.txt 170; SO_OUTLOOK=""
    adb shell am broadcast -f 32 -n com.tj.testnotifier.mail/com.tj.testnotifier.MailReceiver --ez read true >/dev/null 2>&1
    if SO_WAIT=8 socal 811; then SO_WAIT=14
      for x in sw swq; do soblock home2 $x helper "v46 new" 5 slow; soraw so-slow/so-raw-home2-$x-helper-new-3.txt 170; done
      for x in open closed; do SO_OUTLOOK=$x; soblock home2 user helper "v46 new" 5 slow-$x; soraw so-slow-$x/so-raw-home2-user-helper-new-3.txt 170; done
      SO_OUTLOOK=open; soblock home2 sw helper "v46 new" 5 both; soraw so-both/so-raw-home2-sw-helper-v46-3.txt 170; soraw so-both/so-raw-home2-sw-helper-new-3.txt 170; SO_OUTLOOK=""
      SO_WAIT=6; sothrottle off; fi
    SO_LOG=false
    ;;
  k2)      # SO2: k1's cases, v0.9.46 (v46) against the new version (new); a panel longer than the screen; an app whose service stays although its card is gone (hold); nothing in the panel but LinkMeter
    SO_QUIET=true; SO_LOG=true; adb shell cmd appops set "$PKG" GET_USAGE_STATS allow >/dev/null 2>&1; adb shell pm grant "$PKG" android.permission.DUMP >/dev/null 2>&1; adb shell pm grant "$PKG" android.permission.PACKAGE_USAGE_STATS >/dev/null 2>&1
    sofeat true; sohelper
    SO_MAIL=true
    soblock home2 kr helper "v46 new" 3 fast; soblock home2 krt helper "v46 new" 3 fast; soraw so-fast/so-raw-home2-krt-helper-new-3.txt 150; soblock home2 lmk helper "v46 new" 3 fast; soraw so-fast/so-raw-home2-lmk-helper-new-3.txt 150
    SO_ROWS=12; soblock home2 lmk helper "v46 new" 3 rows; soraw so-rows/so-raw-home2-lmk-helper-new-3.txt 150; SO_ROWS=""
    if SO_MAIL=false SO_WAIT=8 socal 811; then SO_WAIT=11
      SO_MAIL=true; for x in kr krt lmk; do soblock home2 $x helper "v46 new" 5 slow; soraw so-slow/so-raw-home2-$x-helper-new-3.txt 170; done
      SO_MAIL=false; for x in kr krt lmk; do soblock home2 $x helper "v46 new" 4 quiet; soraw so-quiet/so-raw-home2-$x-helper-new-3.txt 120; done; soblock home2 hold helper "v46 new" 4 quiet; soblock home2 user helper "v46 new" 4 quiet
      SO_WAIT=6; sothrottle off; fi
    SO_MAIL=false; SO_LOG=false
    ;;
  k1)      # SO2 (Tj, 2026-12-26: "I was either in kestrel or linkmeter and it took about 5 seconds to get to solitaire and it had an outlook notification"): the double Home from an app that behaves like the REAL Kestrel and
           # from LinkMeter with Kestrel left before, mail waiting in the panel; first a look at the panel itself: which "Clear all" buttons does Android 10 show?
    SO_QUIET=true; SO_LOG=true; for g in GET_USAGE_STATS; do adb shell cmd appops set "$PKG" $g allow >/dev/null 2>&1; done; adb shell pm grant "$PKG" android.permission.DUMP >/dev/null 2>&1; adb shell pm grant "$PKG" android.permission.PACKAGE_USAGE_STATS >/dev/null 2>&1
    sofeat true; sohelper; soshade
    SO_MAIL=true
    soblock home2 kr helper "old new" 3 fast; soblock home2 krt helper "old new" 3 fast; soraw so-fast/so-raw-home2-krt-helper-new-3.txt 150; soblock home2 lmk helper "old new" 3 fast; soraw so-fast/so-raw-home2-lmk-helper-new-3.txt 150
    if SO_MAIL=false SO_WAIT=8 socal 811; then SO_MAIL=true; SO_WAIT=11; soblock home2 kr helper "old new" 4 slow; soraw so-slow/so-raw-home2-kr-helper-new-3.txt 170; soblock home2 krt helper "old new" 5 slow; soraw so-slow/so-raw-home2-krt-helper-new-3.txt 170; soblock home2 lmk helper "old new" 5 slow; soraw so-slow/so-raw-home2-lmk-helper-new-3.txt 170; SO_WAIT=6; sothrottle off; fi
    SO_MAIL=false; SO_LOG=false
    ;;
  u2)      # the plain PIN with the token `unified`, many rounds: is every one quick, and does Solitaire stay where the lock preparation put it ("starts -")?
    sofeat true; sohelper; adb shell locksettings set-pin 1234 >/dev/null 2>&1
    soblock pin user helper "new" 16 fast; soblock pin note helper "new" 5 fast; soblock pin idle helper "new" 6 fast; soblock qs user helper "new" 8 fast
    ;;
  mem)     # little free memory: a RAM disk is filled until about 250 MB are free
    sofeat true; sohelper
    adb shell 'mkdir -p /data/local/tmp/so_fill && mount -t tmpfs -o size=1500m tmpfs /data/local/tmp/so_fill' 2>&1 | head -2
    for k in 1 2 3 4; do n="$(sobusy | awk '{print $2-250}')"; [ "$n" -gt 20 ] && adb shell "dd if=/dev/zero of=/data/local/tmp/so_fill/x$k bs=1048576 count=$n" >/dev/null 2>&1; sleep 4; done; info "SO memory: filled $n MB, free now $(sobusy | awk '{print $2}') MB"
    soblock tile user helper "old new" 7 fast; soraw so-fast/so-raw-tile-user-helper-new-4.txt 120; soblock tile note helper "old new" 4 fast; info "SO memory: free at the end $(sobusy | awk '{print $2}') MB"
    adb shell 'umount /data/local/tmp/so_fill' >/dev/null 2>&1
    ;;
  cost)    # what a return without the Recents screen costs elsewhere: many returns in a row the old way and as shipped; before and after: memory of the system and of the launcher, records and layers left behind, Home and app-opening times
    sofeat false
    sonap(){ # sonap <label>
      local i a="" h="" t; for i in 1 2 3 4 5 6 7; do t="$(adb shell am start -W -n "$SOCAL" 2>/dev/null | tr -d '\r' | awk -F': ' '/TotalTime/{print $2}')"; a="$a $t"; sleep 1; t="$(adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME 2>/dev/null | tr -d '\r' | awk -F': ' '/WaitTime/{print $2}')"; h="$h $t"; sleep 1; done
      info "SO cost $1: open an app (median) $(gbmed2 $a) ms, Home $(gbmed2 $h) ms | memory MB: system $(sopss system) statusbar $(sopss com.android.systemui) launcher $(sopss $PKG), free $(sobusy | awk '{print $2}') | task records $(adb shell dumpsys activity activities 2>/dev/null | grep -c 'TaskRecord{' | tr -d '\r\n '), stacks $(adb shell dumpsys activity activities 2>/dev/null | grep -c 'Stack #' | tr -d '\r\n '), layers $(adb shell dumpsys SurfaceFlinger --list 2>/dev/null | wc -l | tr -d ' ')"; }
    sopss(){ adb shell dumpsys meminfo "$1" 2>/dev/null | tr -d '\r' | awk '/TOTAL/{print int($2/1024); exit}'; }
    gbmed2(){ printf '%s\n' "$@" | grep -E '^[0-9]+$' | sort -n | awk '{a[NR]=$1} END{if(NR==0) print "?"; else print a[int((NR+1)/2)]}'; }
    somany(){ local i; for i in $(seq 1 "$2"); do adb shell am start -n "$PKG/com.tj.launcher.BackToCustomActivity" --ez ra_q true --ez exp_keep true --es exp "$1" >/dev/null 2>&1; sleep 1.5; adb shell am start -n "$SOCAL" >/dev/null 2>&1; sleep 1
      adb shell am start -n "$PKG/com.tj.launcher.BackToCustomActivity" --es via tile --es exp "$1" >/dev/null 2>&1; sleep 3; done; command adb logcat -d -s TjPush:I 2>/dev/null | grep -oE 'push (ok|FAILED)' | sort | uniq -c | tr '\n' ' '; }
    somany old 5 >/dev/null; adb shell am start -n "$PKG/com.tj.launcher.BackToCustomActivity" --ez ra_q true >/dev/null 2>&1; sleep 2; sonap "start"
    for k in 1 2; do
      command adb logcat -c; info "SO cost: 40 returns the old way: $(somany old 40)"; adb shell am start -n "$PKG/com.tj.launcher.BackToCustomActivity" --ez ra_q true >/dev/null 2>&1; sleep 4; sonap "after 40 the old way ($k)"
      command adb logcat -c; info "SO cost: 40 returns as shipped: $(somany new 40)"; adb shell am start -n "$PKG/com.tj.launcher.BackToCustomActivity" --ez ra_q true >/dev/null 2>&1; sleep 4; sonap "after 40 as shipped ($k)"
    done
    ;;
esac
adb shell locksettings clear --old 1234 >/dev/null 2>&1
setfeat; setmode custom; home
