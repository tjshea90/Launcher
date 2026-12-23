# tools/so_section.sh — SO1 (Tj, 2026-12-23): section `so`, how fast every way back ends in Solitaire. SOURCED by tools/emulator_scenario.sh (uses its adb, info, home, rebindwait, ensurehome, setmode, lockpad, pad, beat, $OUT, $PKG).
# Tj (verbatim): "Do a deep study on ways to improve the speed of returning to the custom launcher solitaire so it returns as fast as possible without breaking anything or slowing anything else down or compromising any feature."
# Research only, ZERO checks. Run it ALONE with emulator.yml input device=go. My own stand-in (testnotifier flavour soli, label "Solitaire") says when each step of its start happened (tag SOLI); the debug launcher writes the
# start of each return and what each research switch did (tag RA, Exp.java). tools/so_parse.py turns the saved logs into one line per return and medians per variant.
# SO_PLAN (default below): lines "way scenario keepout variants", rounds = SO_N. way: tile | home2 | pin. scenario: idle (no app opened) | apps (3 apps opened) | note (the 3 apps + one that posted a clearable notification).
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
    so1 tile apps cal base "$i"; so1 tile apps cal base "$i"; so1 tile apps cal base "$i$i"; so1 tile apps cal base "$i$i$i"   # the middle one of three
    c="$(for f in "$i" "$i$i" "$i$i$i"; do grep -oE 'RESET recents \(complete\).*\+[0-9]+ms' "$OUT/so-raw-tile-apps-cal-base-$f.txt" | grep -oE '[0-9]+ms' | tail -1 | tr -dc '0-9\n'; done | sort -n | awk '{a[NR]=$1} END{print a[int((NR+1)/2)]}')"
    info "SO calibration $i: at ${q} percent the Recents clear took ${c:-?} ms (wanted $want), fixed work $(sobench) ms (full speed $full)"
    [ -n "$c" ] || { q=$((q+15)); continue; }
    [ "$c" -gt $((want*85/100)) ] && [ "$c" -lt $((want*118/100)) ] && break
    q="$(awk -v q="$q" -v c="$c" -v w="$want" 'BEGIN{n=q*exp(log(c/w)/1.35); if(n>100)n=100; if(n<12)n=12; printf "%d", n}')"
  done
  rm -f "$OUT"/so-raw-tile-apps-cal-*
}
# ---------------------------------------------------------------- the apps and the launcher
for f in soli quick ctl lm; do adb install -r -g "testnotifier/build/outputs/apk/$f/debug/testnotifier-$f-debug.apk" > "$OUT/so-install-$f.txt" 2>&1; done
adb install -r "$APK" > "$OUT/so-install-app.txt" 2>&1
adb shell pm grant "$PKG" android.permission.WRITE_SECURE_SETTINGS >/dev/null 2>&1
adb shell locksettings clear --old 1234 >/dev/null 2>&1; adb shell wm dismiss-keyguard >/dev/null 2>&1
ensurehome
sofeat(){ # sofeat <sol_keep_out true|false>: what Tj's release build has: Solitaire mode, tidy and clean start ON; no shell helper
  adb shell settings put secure enabled_accessibility_services "" >/dev/null 2>&1; sleep 1; adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 1
  adb shell "run-as $PKG sh -c 'mkdir -p shared_prefs; printf \"<?xml version=\\\"1.0\\\" encoding=\\\"utf-8\\\" standalone=\\\"yes\\\"?><map><boolean name=\\\"startup_open\\\" value=\\\"true\\\" /><boolean name=\\\"solitaire_mode\\\" value=\\\"true\\\" /><boolean name=\\\"sol_keep_out\\\" value=\\\"$1\\\" /><boolean name=\\\"tidy_return\\\" value=\\\"true\\\" /><boolean name=\\\"clean_start\\\" value=\\\"true\\\" /><boolean name=\\\"profile_battery_saver_on_quickstep\\\" value=\\\"false\\\" /><boolean name=\\\"allow_setup_autorun\\\" value=\\\"true\\\" /><boolean name=\\\"home_patch\\\" value=\\\"false\\\" /><string name=\\\"return_app_label\\\">Solitaire</string><string name=\\\"qs_tiles_quickstep\\\">wifi,battery,custom(com.tj.launcher/.ReturnTile)</string></map>\" > shared_prefs/tj_features.xml'"
  setmode custom; rebindwait; home; sleep 3
}
soopen(){ adb shell am start -n "$1" >/dev/null 2>&1; sleep "${2:-1.6}"; }
sobusy(){ adb shell "head -1 /proc/stat; grep MemAvailable /proc/meminfo" 2>/dev/null | tr -d '\r' | awk '/^cpu/{b=$2+$3+$4+$7+$8} /Mem/{m=int($2/1024)} END{print b+0, m+0}'; }   # ticks (10 ms) all processors worked since the start, and the free memory in MB
so1(){ # so1 <way> <scenario> <keepout> <variant> <round>: one return
  local way="$1" sc="$2" ko="$3" v="$4" r="$5" f="$OUT/so-raw-$1-$2-$3-$(echo "$4" | tr ',' '+')-$5.txt"
  adb shell am start -n "$PKG/com.tj.launcher.BackToCustomActivity" --ez ra_q true --ez exp_keep true --es exp "$v" >/dev/null 2>&1; sleep 2.5
  if [ "$sc" != idle ]; then
    soopen com.android.contacts/.activities.PeopleActivity; soopen "$SOCAL"; soopen com.android.settings/.Settings
    [ "$sc" = user ] && { adb shell am start -n com.tj.testnotifier.ctl/com.tj.testnotifier.MainActivity --ez quiet true >/dev/null 2>&1; sleep 2; }   # an ordinary installed app is the one that is left
    [ "$sc" = note ] && { soopen com.tj.testnotifier/.MainActivity 2; }
    [ "$sc" = link ] && { [ -n "$(adb shell pidof com.tj.linkmeter 2>/dev/null)" ] || { adb shell am start -n com.tj.linkmeter/com.tj.testnotifier.MainActivity --ez quiet true --ez hold true >/dev/null 2>&1; sleep 2; soopen com.android.settings/.Settings; }; }   # an app that is always kept, with its permanent notification
    [ "$sc" = hold ] && { adb shell am start -n com.tj.testnotifier/.MainActivity --ez quiet true --ez hold true >/dev/null 2>&1; sleep 2; }   # leaves a foreground service when it is left
  fi
  if [ "$way" = pin ]; then adb shell input keyevent KEYCODE_POWER; sleep 3; adb shell input keyevent KEYCODE_WAKEUP; sleep 2; adb shell input swipe 300 900 300 300 300; sleep 1.5; fi
  command adb logcat -c; command adb logcat -b events -c
  local c0 c1; c0="$(sobusy)"
  case "$way" in
    tile)  adb shell am start -n "$PKG/com.tj.launcher.BackToCustomActivity" --es via tile --es exp "$v" >/dev/null 2>&1;;
    home2) adb shell "input keyevent KEYCODE_HOME; input keyevent KEYCODE_HOME" >/dev/null 2>&1;;
    pin)   pad 1 2 3 4 e;;
    qs)    adb shell "cmd statusbar expand-settings; sleep 1.2; cmd statusbar click-tile com.tj.launcher/.ReturnTile" >/dev/null 2>&1;;   # the REAL quick-settings tile, with the panel open over the app
  esac
  sleep "${SO_WAIT:-6}"; c1="$(sobusy)"
  command adb logcat -d -b main,system,events -v epoch 2>/dev/null | tr -d '\r' | grep -E ' (RA|SOLI|TjA11y|TjReset|TjRouter|TjSolHost) *: |am_(resume_activity|create_task|proc_start|kill|finish_activity|activity_launch_time)|wm_task_removed|START u0' > "$f"
  { echo "COST busy=$(( ${c1%% *} - ${c0%% *} )) memavail=${c1##* }"; echo "AFTER recents=$(adb shell dumpsys activity recents 2>/dev/null | tr -d '\r' | grep 'Recent #' | sed -E 's/.*(A|I)=([^ ]+).*/\2/; s/com\.android\./a./; s/com\.tj\./t./' | tr '\n' ',') fillers=$(adb shell dumpsys activity activities 2>/dev/null | grep -c 'sofiller' | tr -d '\r\n ') stacks=$(adb shell dumpsys activity activities 2>/dev/null | grep -c 'Stack #' | tr -d '\r\n ') alive=$(for p in com.android.contacts "${SOCAL%%/*}" com.android.settings com.tj.testnotifier; do adb shell pidof $p >/dev/null 2>&1 && printf '%s,' "${p##*.}"; done) notes=$(adb shell dumpsys notification 2>/dev/null | grep -c 'NotificationRecord(.*pkg=com.tj.testnotifier ' | tr -d '\r\n ') front=$(resumed | grep -oE '[a-zA-Z0-9_.]+/[a-zA-Z0-9_.]+' | head -1)"; } >> "$f"
}
SOCAL="$(adb shell cmd package resolve-activity --brief -c android.intent.category.LAUNCHER com.android.calendar 2>/dev/null | tr -d '\r' | tail -1)"; case "$SOCAL" in */*) ;; *) SOCAL="com.android.deskclock/.DeskClock";; esac
soraw(){ echo "RAW $1"; sed -E 's/^ *[0-9]{6}([0-9.]+) +([0-9]+) +[0-9]+ [A-Z] /\1 \2 /' "$OUT/$1" | cut -c1-230 | head -${2:-120} | sed 's/^/RAW /'; }   # into the job log only (the artifact cannot be fetched by the session)
soblock(){ # soblock <way> <scenario> <keepout> <variants, space separated> <rounds> <tag>
  local way="$1" sc="$2" ko="$3" vs="$4" n="$5" tag="$6" r v
  for r in $(seq 1 "$n"); do for v in $vs; do so1 "$way" "$sc" "$ko" "$v" "$r"; done; done
  python3 -I tools/so_parse.py "$OUT" "$way" "$sc" "$ko" $vs 2>&1 | while IFS= read -r l; do info "SO $tag $l"; done
  for r in $(grep -lE 'nothing was cleared|NOT verified empty|no Clear all button' "$OUT"/so-raw-"$way-$sc-$ko"-*.txt 2>/dev/null | head -2); do soraw "$(basename "$r")" 80; done   # a clear that failed: its whole order of events into the job log
  mkdir -p "$OUT/so-$tag"; mv "$OUT"/so-raw-* "$OUT/so-$tag/" 2>/dev/null
}
# ---------------------------------------------------------------- the plan
SO_PLAN="${SO_PLAN:-spike}"
info "SO bench: 60000 shell loops take $(sobench) ms at full speed"
case "$SO_PLAN" in
  spike)   # does the invisible clear work at all on this Android, and what does a first look say?
    sofeat false
    soblock tile apps off "base push" 3 fast
    soraw so-fast/so-raw-tile-apps-off-push-3.txt 90
    soblock home2 apps off "base push" 3 fast
    adb shell locksettings set-pin 1234 >/dev/null 2>&1
    soblock pin apps off "base push" 3 fast
    soraw so-fast/so-raw-pin-apps-off-push-3.txt 90
    adb shell locksettings clear --old 1234 >/dev/null 2>&1; adb shell wm dismiss-keyguard >/dev/null 2>&1; sleep 1
    if SO_WAIT=8 socal 811; then SO_WAIT=8 soblock tile apps off "base push" 3 slow; soraw so-slow/so-raw-tile-apps-off-base-3.txt 90; sothrottle off; fi
    ;;
  tile)    # the tile / drawer-icon return (they run the same code), full speed and at the tablet's speed; 3 apps, and 3 apps + a clearable notification
    sofeat false
    soblock tile apps off "base look push" 7 fast
    soblock tile note off "base look push" 5 fast
    if SO_WAIT=8 socal 811; then SO_WAIT=8; soblock tile apps off "base look push" 6 slow; soblock tile note off "base look push" 4 slow; SO_WAIT=6; sothrottle off; fi
    ;;
  home2)   # double Home; and the return when no app was opened at all
    sofeat false
    soblock home2 apps off "base look push" 7 fast
    soblock tile idle off "base push" 5 fast
    if SO_WAIT=8 socal 811; then SO_WAIT=8; soblock home2 apps off "base look push" 6 slow; soblock tile idle off "base push" 4 slow; SO_WAIT=6; sothrottle off; fi
    ;;
  pin)     # a plain PIN that ends a Quickstep session
    sofeat false; adb shell locksettings set-pin 1234 >/dev/null 2>&1
    soblock pin apps off "base look push" 7 fast
    if SO_WAIT=8 socal 811; then SO_WAIT=8; soblock pin apps off "base look push" 5 slow; SO_WAIT=6; sothrottle off; fi
    ;;
  t1|t2)   # the small fix with and without the quicker look (the cover goes when the game is in front, not 300 to 800 ms later), many rounds; keep-out ON with its helper, the real tile, then the PIN. t1 = slowed down, t2 = full speed
    sofeat true
    adb install -r -g solhost/build/outputs/apk/debug/solhost-debug.apk > "$OUT/so-install-host.txt" 2>&1; adb shell am force-stop "$PKG"; rebindwait; home
    adb shell am start -n "$PKG/com.tj.launcher.BackToCustomActivity" --ez ra_q true >/dev/null 2>&1; sleep 4
    SOT=fast; [ "$SO_PLAN" = t1 ] && { SO_WAIT=8 socal 811 && SOT=slow; SO_WAIT=8; }
    soblock qs user helper "base direct,icons direct,icons,look" 13 $SOT
    [ $SOT = fast ] && { soblock qs hold helper "base direct,icons,look fast" 4 fast; soblock tile idle helper "base direct,icons,look fast" 6 fast; }
    adb shell locksettings set-pin 1234 >/dev/null 2>&1
    soblock pin user helper "base direct,icons direct,icons,look" 8 $SOT
    [ $SOT = fast ] && soblock pin idle helper "base direct,icons,look fast" 6 fast
    adb shell locksettings clear --old 1234 >/dev/null 2>&1; adb shell wm dismiss-keyguard >/dev/null 2>&1; sleep 1
    [ $SOT = fast ] && { sofeat false; soblock tile user off "base direct,icons,look fast" 6 fast; }
    [ $SOT = slow ] && { SO_WAIT=6; sothrottle off; }
    ;;
  p1)      # the plain PIN once more after the fix of "nothing to clear" (Solitaire must end in front), keep-out off and on
    sofeat false
    adb shell locksettings set-pin 1234 >/dev/null 2>&1
    soblock pin idle off "base direct,icons fast" 7 fast; soblock pin user off "direct,icons fast" 6 fast
    sofeat true; adb install -r -g solhost/build/outputs/apk/debug/solhost-debug.apk > "$OUT/so-install-host.txt" 2>&1; adb shell am force-stop "$PKG"; rebindwait; home
    soblock pin idle helper "base direct,icons fast" 7 fast; soraw so-fast/so-raw-pin-idle-helper-direct+icons-3.txt 90; soblock pin note helper "base direct,icons fast" 4 fast
    if SO_WAIT=8 socal 811; then SO_WAIT=9; soblock pin idle helper "base direct,icons fast" 5 slow; SO_WAIT=6; sothrottle off; fi
    ;;
  q1)      # the REAL quick-settings tile (Quickstep's tile list as on the tablet), keep-out ON with its helper
    sofeat true
    adb install -r -g solhost/build/outputs/apk/debug/solhost-debug.apk > "$OUT/so-install-host.txt" 2>&1; adb shell am force-stop "$PKG"; rebindwait; home
    adb shell am start -n "$PKG/com.tj.launcher.BackToCustomActivity" --ez ra_q true >/dev/null 2>&1; sleep 4; info "SO tiles in Quickstep: $(adb shell settings get secure sysui_qs_tiles | tr -d '\r' | cut -c1-200)"
    soblock qs user helper "base direct,icons fast" 6 fast; soraw so-fast/so-raw-qs-user-helper-base-3.txt 90; soraw so-fast/so-raw-qs-user-helper-fast-4.txt 130
    soblock qs note helper "base direct,icons fast" 4 fast
    if SO_WAIT=8 socal 811; then SO_WAIT=9; soblock qs user helper "base direct,icons fast" 5 slow; soraw so-slow/so-raw-qs-user-helper-fast-4.txt 130; soblock qs note helper "base direct,icons fast" 3 slow; SO_WAIT=6; sothrottle off; fi
    ;;
  e1)      # the last word: every case with what v0.9.45 does beside it, and what each round left behind; keep-out off
    sofeat false
    soblock tile user off "base direct,icons fast" 5 fast; soblock tile note off "base direct,icons fast" 4 fast; soblock tile hold off "base direct,icons fast" 4 fast; soblock tile link off "base direct,icons fast" 4 fast; soraw so-fast/so-raw-tile-hold-off-fast-3.txt 130
    if SO_WAIT=8 socal 811; then SO_WAIT=9; soblock tile hold off "base direct,icons fast" 4 slow; soblock tile link off "base direct,icons fast" 4 slow; SO_WAIT=6; sothrottle off; fi
    ;;
  d1)      # third round (after the review): tile, keep-out off. direct = the home started directly (today's fault), icons = what stayed in the shade is asked from the icons, fast = Solitaire first and the invisible clear, corrected
    sofeat false
    soblock tile idle off "base direct fast" 10 fast
    soblock tile user off "base direct fast" 7 fast
    soblock tile note off "base direct,icons fast" 5 fast; soraw so-fast/so-raw-tile-note-off-direct+icons-3.txt 130; soraw so-fast/so-raw-tile-note-off-fast-3.txt 130
    soblock tile hold off "base direct,icons fast" 5 fast; soraw so-fast/so-raw-tile-hold-off-fast-1.txt 150; soraw so-fast/so-raw-tile-hold-off-fast-4.txt 150
    if SO_WAIT=8 socal 811; then SO_WAIT=9; soblock tile user off "base direct fast" 6 slow; soraw so-slow/so-raw-tile-user-off-fast-4.txt 120; soblock tile note off "base direct,icons fast" 4 slow; soblock tile hold off "base direct,icons fast" 4 slow; SO_WAIT=6; sothrottle off; fi
    ;;
  d2)      # third round: the plain PIN after a Quickstep session, and double Home; keep-out off
    sofeat false
    adb shell locksettings set-pin 1234 >/dev/null 2>&1
    soblock pin user off "base direct fast" 11 fast; soraw so-fast/so-raw-pin-user-off-direct-4.txt 120
    soblock pin idle off "base direct fast" 6 fast
    soblock pin note off "base direct,icons fast" 4 fast
    if SO_WAIT=8 socal 811; then SO_WAIT=9; soblock pin user off "base direct fast" 8 slow; soblock pin note off "base direct,icons fast" 4 slow; SO_WAIT=6; sothrottle off; fi
    adb shell locksettings clear --old 1234 >/dev/null 2>&1; adb shell wm dismiss-keyguard >/dev/null 2>&1; sleep 1
    soblock home2 user off "base fast" 6 fast
    ;;
  d3)      # third round: "Solitaire never open in the unlocked launcher" ON with its helper app, by the REAL quick-settings tile, the tile's own screen and the PIN
    sofeat true
    adb install -r -g solhost/build/outputs/apk/debug/solhost-debug.apk > "$OUT/so-install-host.txt" 2>&1; adb shell am force-stop "$PKG"; rebindwait; home
    adb shell cmd statusbar add-tile "$PKG/com.tj.launcher.ReturnTile" >/dev/null 2>&1; sleep 2; info "SO tiles: $(adb shell settings get secure sysui_qs_tiles | tr -d '\r' | cut -c1-200)"
    soblock qs user helper "base direct fast" 7 fast; soraw so-fast/so-raw-qs-user-helper-base-3.txt 90; soraw so-fast/so-raw-qs-user-helper-fast-4.txt 130
    soblock tile user helper "base direct fast" 6 fast
    adb shell locksettings set-pin 1234 >/dev/null 2>&1
    soblock pin user helper "base direct fast" 7 fast
    if SO_WAIT=8 socal 811; then SO_WAIT=9; soblock pin user helper "base direct fast" 6 slow; adb shell locksettings clear --old 1234 >/dev/null 2>&1; adb shell wm dismiss-keyguard >/dev/null 2>&1; sleep 1; soblock qs user helper "base direct fast" 6 slow; soraw so-slow/so-raw-qs-user-helper-fast-4.txt 130; SO_WAIT=6; sothrottle off; fi
    ;;
  late)    # "fast" with a notification to clear, with an app that starts a foreground service only when it is LEFT (Kestrel), and with an app that is always kept and shows a permanent notification (LinkMeter)
    sofeat false
    soblock tile idle off "base fast" 5 fast
    soblock tile note off "base base,rows fast" 4 fast
    soraw so-fast/so-raw-tile-note-off-fast-3.txt 130
    soblock tile hold off "base fast" 5 fast
    soraw so-fast/so-raw-tile-hold-off-fast-1.txt 150; soraw so-fast/so-raw-tile-hold-off-fast-3.txt 150
    soblock tile link off "base fast" 5 fast
    soraw so-fast/so-raw-tile-link-off-fast-4.txt 110
    if SO_WAIT=8 socal 811; then SO_WAIT=9; soblock tile idle off "base fast" 4 slow; soblock tile note off "base fast" 4 slow; soblock tile hold off "base fast" 4 slow; soraw so-slow/so-raw-tile-hold-off-fast-3.txt 150; soblock tile link off "base fast" 4 slow; SO_WAIT=6; sothrottle off; fi
    ;;
  fast)    # the version with everything taken out of Solitaire's way ("fast") against the first one and v0.9.45; with a clearable notification, and with an app that holds a foreground service (a visit to Settings is needed)
    sofeat false
    soblock tile apps off "base push,late fast" 6 fast
    soraw so-fast/so-raw-tile-apps-off-fast-4.txt 110
    soblock tile note off "base base,rows fast" 4 fast
    soraw so-fast/so-raw-tile-note-off-base-3.txt 110; soraw so-fast/so-raw-tile-note-off-fast-3.txt 130
    soblock tile hold off "base fast" 4 fast
    soraw so-fast/so-raw-tile-hold-off-fast-3.txt 150
    if SO_WAIT=8 socal 811; then SO_WAIT=9; soblock tile apps off "base push,late fast" 6 slow; soraw so-slow/so-raw-tile-apps-off-fast-4.txt 110; soblock tile note off "base fast" 4 slow; soblock tile hold off "base fast" 3 slow; SO_WAIT=6; sothrottle off; fi
    ;;
  idle)    # no app opened at all: where does Solitaire end? and the PIN return as shipped against the small fix "pinfix"
    sofeat false
    soblock tile idle off "base push push,late" 5 fast
    soraw so-fast/so-raw-tile-idle-off-push-3.txt 90; soraw so-fast/so-raw-tile-idle-off-push-4.txt 90
    adb shell locksettings set-pin 1234 >/dev/null 2>&1
    soblock pin apps off "base pinfix push" 8 fast
    if SO_WAIT=8 socal 811; then SO_WAIT=8; soblock pin apps off "base pinfix push" 6 slow; soblock pin note off "pinfix push" 4 slow; SO_WAIT=6; sothrottle off; fi
    ;;
  tunekeep) # as tune, with Solitaire inside the helper's task (Tj's switch "never open in the unlocked launcher")
    sofeat true
    adb install -r -g solhost/build/outputs/apk/debug/solhost-debug.apk > "$OUT/so-install-host.txt" 2>&1; adb shell am force-stop "$PKG"; rebindwait; home
    soblock tile apps helper "base look push push,late push,late,nocover" 6 fast
    soraw so-fast/so-raw-tile-apps-helper-push+late-4.txt 110
    if SO_WAIT=8 socal 811; then SO_WAIT=8; soblock tile apps helper "base look push push,late push,late,nocover" 6 slow; soraw so-slow/so-raw-tile-apps-helper-push+late-4.txt 110; SO_WAIT=6; sothrottle off; fi
    ;;
  tune)    # when to push the cards (beside Solitaire's start, or once it is in front), with and without the black cover
    sofeat false
    soblock tile apps off "base push push,late push,late,nocover" 6 fast
    soraw so-fast/so-raw-tile-apps-off-push+late-4.txt 110
    if SO_WAIT=8 socal 811; then SO_WAIT=8; soblock tile apps off "base push push,late push,late,nocover" 6 slow; soraw so-slow/so-raw-tile-apps-off-push+late-4.txt 110; SO_WAIT=6; sothrottle off; fi
    ;;
  cost)    # what the invisible clear costs elsewhere: many returns in a row as shipped and with it; before and after: memory of the system and of the launcher, records and layers left behind, Home and app-opening times
    sofeat false
    sonap(){ # sonap <label>
      local i a="" h="" t; for i in 1 2 3 4 5 6 7; do t="$(adb shell am start -W -n "$SOCAL" 2>/dev/null | tr -d '\r' | awk -F': ' '/TotalTime/{print $2}')"; a="$a $t"; sleep 1; t="$(adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME 2>/dev/null | tr -d '\r' | awk -F': ' '/WaitTime/{print $2}')"; h="$h $t"; sleep 1; done
      info "SO cost $1: open an app (median) $(gbmed2 $a) ms, Home $(gbmed2 $h) ms | memory MB: system $(sopss system) statusbar $(sopss com.android.systemui) launcher $(sopss $PKG), free $(sobusy | awk '{print $2}') | task records $(adb shell dumpsys activity activities 2>/dev/null | grep -c 'TaskRecord{' | tr -d '\r\n '), stacks $(adb shell dumpsys activity activities 2>/dev/null | grep -c 'Stack #' | tr -d '\r\n '), layers $(adb shell dumpsys SurfaceFlinger --list 2>/dev/null | wc -l | tr -d ' ')"; }
    sopss(){ adb shell dumpsys meminfo "$1" 2>/dev/null | tr -d '\r' | awk '/TOTAL/{print int($2/1024); exit}'; }
    gbmed2(){ printf '%s\n' "$@" | grep -E '^[0-9]+$' | sort -n | awk '{a[NR]=$1} END{if(NR==0) print "?"; else print a[int((NR+1)/2)]}'; }
    somany(){ local i; for i in $(seq 1 "$2"); do adb shell am start -n "$PKG/com.tj.launcher.BackToCustomActivity" --ez ra_q true --ez exp_keep true --es exp "$1" >/dev/null 2>&1; sleep 1.5; adb shell am start -n "$SOCAL" >/dev/null 2>&1; sleep 1
      adb shell am start -n "$PKG/com.tj.launcher.BackToCustomActivity" --es via tile --es exp "$1" >/dev/null 2>&1; sleep 3; done; command adb logcat -d -s RA:I 2>/dev/null | grep -oE 'push (ok|FAILED)' | sort | uniq -c | tr '\n' ' '; }
    somany base 5 >/dev/null; adb shell am start -n "$PKG/com.tj.launcher.BackToCustomActivity" --ez ra_q true >/dev/null 2>&1; sleep 2; sonap "start"
    for k in 1 2; do
      command adb logcat -c; info "SO cost: 40 returns as shipped: $(somany base 40)"; adb shell am start -n "$PKG/com.tj.launcher.BackToCustomActivity" --ez ra_q true >/dev/null 2>&1; sleep 4; sonap "after 40 as shipped ($k)"
      command adb logcat -c; info "SO cost: 40 returns with push: $(somany push 40)"; adb shell am start -n "$PKG/com.tj.launcher.BackToCustomActivity" --ez ra_q true >/dev/null 2>&1; sleep 4; sonap "after 40 with push ($k)"
    done
    ;;
  keep)    # "Solitaire never open in the unlocked launcher" ON (what Tj uses): Solitaire is started inside the launcher's own host task, then inside the helper app's host task
    sofeat true
    soblock tile apps own "base push" 6 fast
    if adb install -r -g solhost/build/outputs/apk/debug/solhost-debug.apk > "$OUT/so-install-host.txt" 2>&1; then adb shell am force-stop "$PKG"; rebindwait; home; soblock tile apps helper "base push" 6 fast; else info "SO: the helper did not install: $(tail -1 "$OUT/so-install-host.txt")"; fi
    info "SO keep-out: how the last start went: $(adb logcat -d -s TjSolHost:I | tail -2 | cut -c1-200 | tr '\n' '|')"
    adb shell locksettings set-pin 1234 >/dev/null 2>&1; soblock pin apps helper "base push" 4 fast
    if SO_WAIT=8 socal 811; then SO_WAIT=8; soblock tile apps helper "base push" 4 slow; SO_WAIT=6; sothrottle off; fi
    ;;
esac
adb shell locksettings clear --old 1234 >/dev/null 2>&1
setfeat; setmode custom; home
