# tools/gb_section.sh — GO1 (Tj, 2026-12-15): section `gb`, Go-device speed A/B. SOURCED by tools/emulator_scenario.sh (uses its adb, info, heal, home, rebind, ensurehome, setmode, beat, $OUT, $PKG, $APK, $A11Y).
# Tj (verbatim): "Start a github runner with an android 10 go emulator which matches my tablet specs as much as possible and install the launcher app from my github repo. Do extensive a/b testing and logging.
#   Experiment with different viable ways to speed up any part of the launcher and improve the code efficiency by testing different settings, different code, etc. Build a report with any verified improvements based on data from the emulator"
# Research only, ZERO checks. Run it ALONE with emulator.yml input device=go (2 GB, 4 cores, ro.config.low_ram=true). Every number goes to $OUT/gb-raw.csv (phase,variant,round,metric,value) and an INFO GB line;
# the summary (medians, spread, n) to $OUT/gb-summary.txt and INFO GB SUM lines. x86 + software GL + a fast host: compare variants INSIDE this run; ratios carry to the MT8168 tablet, milliseconds do not.
# Phases: D device profile | P prepare the RELEASE apk (speed-profile, the tablet's state after a day) | A Home press: through the router (what ships) vs straight to Launcher3 (the trampoline's cost, upper bound)
#         | K the real Home KEY (marker -> Launcher onResume) | C cold start | F app drawer open time + smoothness, animation scale 1.0 vs 0.5 | M PSS + CPU after one scripted use
#         | X code variant (pr3-exp.apk, only when the workflow input exp is set) in the same A/F rounds | R keep_alive OFF vs ON under memory pressure (tmpfs hog, root)
beat "before GB"
GBRAW="$OUT/gb-raw.csv"; echo "phase,variant,round,metric,value" > "$GBRAW"
GBAPK=pr3-base.apk; GBEXPAPK=pr3-exp.apk
gbrec(){ echo "$1,$2,$3,$4,$5" >> "$GBRAW"; }
gbprop(){ adb shell getprop "$1" 2>/dev/null | tr -d '\r'; }
gbmed(){ printf '%s\n' "$@" | grep -E '^-?[0-9]+(\.[0-9]+)?$' | sort -g | awk '{a[NR]=$1} END{if(NR==0) print "?"; else if(NR%2) print a[(NR+1)/2]; else printf "%.1f\n", (a[NR/2]+a[NR/2+1])/2}'; }
gbpid(){ adb shell pidof "$1" 2>/dev/null | tr -d '\r' | awk '{print $1}'; }
gbticks(){ [ -n "${1:-}" ] || { echo "?"; return; }; adb shell "cat /proc/$1/stat" 2>/dev/null | tr -d '\r' | awk 'NF>=15 {print $14+$15; f=1} END{if(!f) print "?"}'; }
gbadb(){ timeout 600 "$(type -P adb)" "$@"; }   # a compile can take longer than the wrapper's 60 s
gbstate(){ adb shell dumpsys package dexopt 2>/dev/null | tr -d '\r' | grep -A8 "\[$PKG\]" | grep -E 'status=' | head -1 | tr -s ' '; }
gbanim(){ adb shell "settings put global window_animation_scale $1; settings put global transition_animation_scale $1; settings put global animator_duration_scale $1"; }
GBCAL="$(adb shell cmd package resolve-activity --brief -c android.intent.category.LAUNCHER com.android.calendar 2>/dev/null | tr -d '\r' | tail -1)"
case "$GBCAL" in */*) ;; *) GBCAL="com.android.settings/.Settings";; esac
gbfront(){ adb shell am start -n "$GBCAL" >/dev/null 2>&1; sleep 2.5; }   # an app in front (the user is in an app and presses Home)

# ---------------------------------------------------------------- D: the device profile (what this emulator has in common with the tablet)
if adb root 2>&1 | grep -qiE 'cannot|production'; then GBROOT=0; else GBROOT=1; fi
sleep 3; command adb wait-for-device; sleep 2
[ "$GBROOT" = 1 ] && [ "$(adb shell id -u 2>/dev/null | tr -d '\r')" != 0 ] && GBROOT=0
GBLR="$(gbprop ro.config.low_ram)"
if [ "${GBDEVICE:-}" = go ] && [ "$GBLR" != true ]; then
  info "GB D: the emulator's -prop left ro.config.low_ram='$GBLR'; root=$GBROOT: setprop + framework restart"
  if [ "$GBROOT" = 1 ]; then
    adb shell setprop ro.config.low_ram true; adb shell setprop sys.boot_completed 0; adb shell stop; sleep 2; adb shell start
    for i in $(seq 1 60); do [ "$(gbprop sys.boot_completed)" = 1 ] && break; sleep 3; done; sleep 10
    adb shell wm size 600x1024; adb shell wm overscan 0,0,0,48; adb shell wm density 170; adb shell settings put system font_scale 1.2; sleep 2
    ensurehome; rebind
  fi
  GBLR="$(gbprop ro.config.low_ram)"
fi
GBMEMT="$(adb shell cat /proc/meminfo 2>/dev/null | tr -d '\r' | awk '/MemTotal/{print int($2/1024)}')"
GBMEMA="$(adb shell cat /proc/meminfo 2>/dev/null | tr -d '\r' | awk '/MemAvailable/{print int($2/1024)}')"
GBCPU="$(adb shell cat /proc/cpuinfo 2>/dev/null | tr -d '\r' | grep -c '^processor')"
info "GB D device: requested=${GBDEVICE:-plain} low_ram=$GBLR MemTotal=${GBMEMT}MB MemAvailable=${GBMEMA}MB cpus=$GBCPU abi=$(gbprop ro.product.cpu.abi) heapgrowthlimit=$(gbprop dalvik.vm.heapgrowthlimit) heapsize=$(gbprop dalvik.vm.heapsize) $(adb shell wm size | tr -d '\r' | tail -1) $(adb shell wm density | tr -d '\r' | tail -1) font_scale=$(adb shell settings get system font_scale | tr -d '\r') sdk=$(gbprop ro.build.version.sdk) build=$(gbprop ro.build.type) root=$GBROOT stand-in=$GBCAL"
info "GB D memory: $(adb shell cat /proc/meminfo 2>/dev/null | tr -d '\r' | grep -E '^(SwapTotal|SwapFree|CmaTotal)' | tr -s ' ' | tr '\n' ' ') zram=$(adb shell cat /sys/block/zram0/disksize 2>/dev/null | tr -d '\r') lmkd: minfree_levels=$(gbprop sys.lmk.minfree_levels) use_minfree=$(gbprop ro.lmk.use_minfree_levels) psi=$(gbprop ro.lmk.use_psi)"
gbrec D device 0 low_ram "$GBLR"; gbrec D device 0 memtotal_mb "$GBMEMT"; gbrec D device 0 cpus "$GBCPU"

if [ ! -f "$GBAPK" ]; then
  info "GB: $GBAPK is missing (emulator.yml builds it when sections contains gb): nothing measured"
else
adb shell locksettings clear --old 1234 >/dev/null 2>&1; adb shell wm dismiss-keyguard >/dev/null 2>&1
adb shell svc power stayon true >/dev/null 2>&1
# ---------------------------------------------------------------- preparation: release DEFAULTS (no stored switches) + Launcher3's first-run hint marked seen, while the debuggable apk still allows run-as
gbfeat(){ # gbfeat "<xml body or empty>": the debuggable apk (same key) is installed, tj_features.xml written (empty = release defaults), Launcher3's first-run hint marked seen. The caller installs the release apk after it.
  adb install --no-incremental -r -d "$APK" > "$OUT/gb-install-debug.txt" 2>&1
  adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 1
  adb shell "run-as $PKG sh -c 'mkdir -p shared_prefs; rm -f shared_prefs/tj_features.xml'" >/dev/null 2>&1
  [ -n "$1" ] && adb shell "run-as $PKG sh -c 'printf \"<?xml version=\\\"1.0\\\" encoding=\\\"utf-8\\\" standalone=\\\"yes\\\"?><map>$1</map>\" > shared_prefs/tj_features.xml'"
  local f="$OUT/gb-l3prefs.xml"
  adb shell "run-as $PKG cat shared_prefs/com.android.launcher3.prefs.xml" 2>/dev/null | tr -d '\r' > "$f"
  grep -q '<map' "$f" || printf '<?xml version="1.0" encoding="utf-8" standalone="yes"?>\n<map>\n</map>\n' > "$f"
  sed -i 's#<map />#<map>\n</map>#' "$f"
  grep -q 'launcher.apps_view_shown' "$f" || sed -i 's#</map>#    <boolean name="launcher.apps_view_shown" value="true" />\n</map>#' "$f"
  adb shell "run-as $PKG sh -c 'cat > shared_prefs/com.android.launcher3.prefs.xml'" < "$f"
  setmode custom
}
gbuse(){ # one scripted use (fills the runtime profile and the caches): home, drawer + flings, an app and back, the shade, Recents
  home; sleep 2
  adb shell input swipe 300 900 300 200 300; sleep 2
  for i in 1 2 3; do adb shell input swipe 300 800 300 200 150; sleep 1; done
  adb shell input keyevent KEYCODE_BACK; sleep 1.5
  gbfront; adb shell input keyevent KEYCODE_HOME; sleep 2
  adb shell input swipe 300 2 300 700 250; sleep 1.5; adb shell input keyevent KEYCODE_BACK; sleep 1
  adb shell input keyevent KEYCODE_APP_SWITCH; sleep 2; adb shell input keyevent KEYCODE_HOME; sleep 2
}
gbprep(){ # gbprep <tag> <apk>: install the release apk over the prepared data, start, one use, let ProfileInstaller write, compile speed-profile (the tablet's state after the idle job)
  adb install --no-incremental -r -d "$2" > "$OUT/gb-install-$1.txt" 2>&1
  info "GB P $1 install: $(tr -d '\r' < "$OUT/gb-install-$1.txt" | tr '\n' ' ' | cut -c1-80); debuggable lines: $(adb shell dumpsys package "$PKG" 2>/dev/null | tr -d '\r' | grep -c 'DEBUGGABLE') (0 = release)"
  ensurehome; rebind; sleep 2
  adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME >/dev/null 2>&1; sleep 2
  gbuse; sleep 20
  gbadb shell cmd package compile -m speed-profile -f "$PKG" > "$OUT/gb-compile-$1.txt" 2>&1
  heal; ensurehome; rebind; sleep 3
  info "GB P $1 compiled: $(tr -d '\r' < "$OUT/gb-compile-$1.txt" | tr '\n' ' ' | cut -c1-40) | $(gbstate)"
}
GBLPID=""
gbwait(){ local t; t=$(tr -d '\r' < "$1" | grep -m1 "$2" | grep -oE '[0-9]+' | head -1); echo "${t:-?}"; }
gbresume(){ # gbresume <marker tag>: ms from the GBM marker to the first Launcher3 onResume after it (events log, same clock); "?" when none
  local m r
  m=$(adb logcat -d -v epoch -s GBM:I 2>/dev/null | tr -d '\r' | grep " $1\$" | tail -1 | awk '{print $1}')
  r=$(adb logcat -d -b events -v epoch 2>/dev/null | tr -d '\r' | grep -E '(am|wm)_on_resume_called' | grep 'launcher3.Launcher' | awk -v m="$m" '$1+0 > m+0 {print $1; exit}')
  if [ -n "$m" ] && [ -n "$r" ]; then awk -v a="$m" -v b="$r" 'BEGIN{printf "%d\n", (b-a)*1000}'; else echo "?"; fi
}
gbsplit(){ # gbsplit <marker tag> <phase> <variant> <round>: the events-log timeline of one press, ms after the marker: system creates the router record, the router asks to finish, the router's onCreate returned, Launcher resumed
  local m ev
  m=$(adb logcat -d -v epoch -s GBM:I 2>/dev/null | tr -d '\r' | grep " $1\$" | tail -1 | awk '{print $1}')
  [ -n "$m" ] || return 0
  ev=$(adb logcat -d -b events -v epoch 2>/dev/null | tr -d '\r' | awk -v m="$m" '$1+0 > m+0')
  local c f o r
  c=$(echo "$ev" | grep -E '(am|wm)_create_activity' | grep 'RouterActivity' | head -1 | awk -v m="$m" '{printf "%d", ($1-m)*1000}')
  f=$(echo "$ev" | grep -E '(am|wm)_finish_activity' | grep 'RouterActivity' | head -1 | awk -v m="$m" '{printf "%d", ($1-m)*1000}')
  o=$(echo "$ev" | grep -E '(am|wm)_on_create_called' | grep 'RouterActivity' | head -1 | awk -v m="$m" '{printf "%d", ($1-m)*1000}')
  r=$(echo "$ev" | grep -E '(am|wm)_on_resume_called' | grep 'launcher3.Launcher' | head -1 | awk -v m="$m" '{printf "%d", ($1-m)*1000}')
  gbrec "$2" "$3" "$4" t_router_record_ms "${c:-?}"; gbrec "$2" "$3" "$4" t_router_finish_ms "${f:-?}"; gbrec "$2" "$3" "$4" t_router_oncreate_done_ms "${o:-?}"; gbrec "$2" "$3" "$4" t_launcher_resume_ms "${r:-?}"
  echo "rec=${c:-?} fin=${f:-?} done=${o:-?} res=${r:-?}"
}
gbhome1(){ # gbhome1 <variant tag> <round> <router|direct>: one Home press from an app in front; records am TotalTime / WaitTime / state and marker -> Launcher onResume
  local f="$OUT/gb-home-$1-$2-$3.txt" tag="h$RANDOM"
  gbfront
  if [ "$3" = direct ]; then
    adb shell "log -t GBM $tag; am start -W -a android.intent.action.MAIN -c android.intent.category.SECONDARY_HOME -p $PKG -f 0x10a00000" > "$f" 2>&1
  else
    adb shell "log -t GBM $tag; am start -W -a android.intent.action.MAIN -c android.intent.category.HOME" > "$f" 2>&1
  fi
  sleep 1.5
  local tt wt st rs; tt=$(gbwait "$f" TotalTime); wt=$(gbwait "$f" WaitTime); st=$(tr -d '\r' < "$f" | grep -m1 LaunchState | sed 's/.*: *//'); rs=$(gbresume "$tag")
  gbrec A "$1-$3" "$2" total_ms "$tt"; gbrec A "$1-$3" "$2" wait_ms "$wt"; gbrec A "$1-$3" "$2" resume_ms "$rs"; gbrec A "$1-$3" "$2" state "${st:-?}"
  [ "$3" = router ] && echo "GB T $1 $2 router timeline: $(gbsplit "$tag" T "$1" "$2")" >> "$OUT/gb-timeline.txt"
  echo "$tt/$wt/$rs/${st:-?}"
}
gbkey1(){ # gbkey1 <variant tag> <round>: the real HOME key from an app in front: marker -> Launcher onResume
  local tag="k$RANDOM" rs
  gbfront
  adb shell "log -t GBM $tag; input keyevent KEYCODE_HOME"; sleep 2
  rs=$(gbresume "$tag"); gbrec K "$1" "$2" key_resume_ms "$rs"
  echo "GB T $1 $2 key timeline: $(gbsplit "$tag" TK "$1" "$2")" >> "$OUT/gb-timeline.txt"
  echo "$rs"
}
gbcold1(){ # gbcold1 <variant tag> <round>: process-cold Home (an app in front, force-stop, Home)
  local f="$OUT/gb-cold-$1-$2.txt" tag="c$RANDOM"
  gbfront; adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 2
  adb shell "log -t GBM $tag; am start -W -a android.intent.action.MAIN -c android.intent.category.HOME" > "$f" 2>&1
  sleep 3
  local tt rs st; tt=$(gbwait "$f" TotalTime); st=$(tr -d '\r' < "$f" | grep -m1 LaunchState | sed 's/.*: *//'); rs=$(gbresume "$tag")
  gbrec C "$1" "$2" cold_total_ms "$tt"; gbrec C "$1" "$2" cold_resume_ms "$rs"; gbrec C "$1" "$2" state "${st:-?}"
  sleep 3; rebind >/dev/null 2>&1; sleep 3
  local d1 d2 o1 o2   # the drawer's FIRST open in this process vs its second (run 49478174802: ~800 ms vs ~430 ms right after a restart)
  d1=$(gbopen1); d2=$(gbopen1)
  o1=$(echo "$d1" | grep -o 'burst_ms=[^ ]*' | cut -d= -f2); o2=$(echo "$d2" | grep -o 'burst_ms=[^ ]*' | cut -d= -f2)
  gbrec C "$1" "$2" drawer_first_open_ms "$o1"; gbrec C "$1" "$2" drawer_second_open_ms "$o2"
  gbrec C "$1" "$2" drawer_first_frames "$(echo "$d1" | grep -o 'burst_frames=[^ ]*' | cut -d= -f2)"; gbrec C "$1" "$2" drawer_first_p90 "$(echo "$d1" | grep -o ' p90=[^ ]*' | cut -d= -f2)"
  echo "$tt/$rs/${st:-?}/drawer1=${o1}/drawer2=${o2}"
}
gbopen1(){ # one drawer open from home (frames of that one open), then closed; prints the gb_frames line
  local f="$OUT/gb-open-$RANDOM.txt"
  home >/dev/null; sleep 1.5
  adb shell dumpsys gfxinfo "$PKG" reset >/dev/null 2>&1
  adb shell input swipe 300 900 300 250 120; sleep 2
  adb shell dumpsys gfxinfo "$PKG" framestats > "$f" 2>&1
  python3 -I tools/gb_frames.py "$f"
  adb shell input keyevent KEYCODE_BACK; sleep 1.5
}
gbtopen1(){ # gbtopen1 <tag>: one drawer open under atrace (app sections of $PKG + gfx/view): where the time of that open goes (tools/gb_trace.py)
  local f="$OUT/gb-trace-$1.txt" p
  p=$(gbpid "$PKG")
  home >/dev/null; sleep 1.5
  adb shell atrace --async_start -a "$PKG" -b 16384 gfx view am dalvik res >/dev/null 2>&1
  adb shell input swipe 300 900 300 250 120; sleep 2
  adb shell atrace --async_stop > "$f" 2>/dev/null
  adb shell input keyevent KEYCODE_BACK; sleep 1.5
  python3 -I tools/gb_trace.py "$f" "${p:-0}" 10
}
gbpopen1(){ # gbpopen1 <tag>: one drawer open from home under simpleperf (root): top functions (self time) of the launcher's main thread and the split by library
  local p f="/data/local/tmp/gb-$1.perf" o="$OUT/gb-perf-$1.txt"
  adb shell 'command -v simpleperf' >/dev/null 2>&1 || { info "GB CP $1: simpleperf is not on this image"; return; }
  p=$(gbpid "$PKG"); [ -n "$p" ] || { info "GB CP $1: no launcher process"; return; }
  home >/dev/null; sleep 1.5
  local bg
  adb shell "simpleperf record -p $p -o $f --duration 3 -f 4000" > "$o.rec" 2>&1 & bg=$!
  sleep 0.7; adb shell input swipe 300 900 300 250 120; wait "$bg"
  adb shell "simpleperf report -i $f --comms com.tj.launcher --sort dso -n --percent-limit 3" > "$o" 2>&1
  adb shell "simpleperf report -i $f --comms com.tj.launcher --sort symbol -n --percent-limit 1.5" >> "$o" 2>&1
  adb shell "simpleperf report -i $f --comms RenderThread --sort dso -n --percent-limit 3" > "$o.rt" 2>&1
  adb shell "simpleperf report -i $f --comms RenderThread --sort symbol -n --percent-limit 1.5" >> "$o.rt" 2>&1
  adb shell input keyevent KEYCODE_BACK; sleep 1.5
  info "GB CP $1: $(tr -d '\r' < "$o.rec" | grep -iE 'samples|error|fail' | head -2 | tr '\n' ' ' | cut -c1-160)"
  tr -d '\r' < "$o" | grep -E '^ *[0-9.]+%' | head -32 | while IFS= read -r l; do info "GB CP $1 | $(echo "$l" | tr -s ' ' | cut -c1-170)"; done
  tr -d '\r' < "$o.rt" | grep -E '^ *[0-9.]+%' | head -28 | while IFS= read -r l; do info "GB CPRT $1 | $(echo "$l" | tr -s ' ' | cut -c1-170)"; done
}
gbthome1(){ # gbthome1 <tag>: one Home press through the router from an app in front, under atrace: activityStart (router) / activityResume (Launcher) and the rest of that press
  local f="$OUT/gb-trace-home-$1.txt" p
  gbfront; p=$(gbpid "$PKG")
  adb shell atrace --async_start -a "$PKG" -b 16384 gfx view am dalvik res wm >/dev/null 2>&1
  adb shell am start -a android.intent.action.MAIN -c android.intent.category.HOME >/dev/null 2>&1; sleep 1.5
  adb shell atrace --async_stop > "$f" 2>/dev/null
  python3 -I tools/gb_trace.py "$f" "${p:-0}" 10
}
gbdrawer1(){ # gbdrawer1 <variant tag> <round>: app drawer opened once (frames of that ONE animation), then flings + close (smoothness), the launcher's CPU ticks over it
  local f1="$OUT/gb-dopen-$1-$2.txt" f2="$OUT/gb-dfling-$1-$2.txt" a b p t0 t1
  home >/dev/null; sleep 2
  adb shell dumpsys gfxinfo "$PKG" reset >/dev/null 2>&1
  adb shell input swipe 300 900 300 250 120; sleep 2
  adb shell dumpsys gfxinfo "$PKG" framestats > "$f1" 2>&1
  a=$(python3 -I tools/gb_frames.py "$f1")
  p=$(gbpid "$PKG"); t0=$(gbticks "$p")
  adb shell dumpsys gfxinfo "$PKG" reset >/dev/null 2>&1
  for i in 1 2 3; do adb shell "input swipe 300 850 300 250 100; input swipe 300 250 300 850 100"; sleep 0.8; done
  adb shell input keyevent KEYCODE_BACK; sleep 1.5
  adb shell input swipe 500 500 100 500 150; sleep 1; adb shell input swipe 100 500 500 500 150; sleep 1.2   # home pages
  adb shell dumpsys gfxinfo "$PKG" framestats > "$f2" 2>&1
  t1=$(gbticks "$p")
  b=$(python3 -I tools/gb_frames.py "$f2")
  local open_ms open_n jp p90 p99 tk
  open_ms=$(echo "$a" | grep -o 'burst_ms=[^ ]*' | cut -d= -f2); open_n=$(echo "$a" | grep -o 'burst_frames=[^ ]*' | cut -d= -f2)
  jp=$(echo "$b" | grep -o 'jank_pct=[^ ]*' | cut -d= -f2); p90=$(echo "$b" | grep -o ' p90=[^ ]*' | cut -d= -f2); p99=$(echo "$b" | grep -o ' p99=[^ ]*' | cut -d= -f2)
  case "$t0$t1" in *'?'*) tk="?";; *) tk=$((t1 - t0));; esac
  gbrec F "$1" "$2" open_ms "$open_ms"; gbrec F "$1" "$2" open_frames "$open_n"; gbrec F "$1" "$2" jank_pct "$jp"; gbrec F "$1" "$2" p90_ms "$p90"; gbrec F "$1" "$2" p99_ms "$p99"; gbrec F "$1" "$2" cpu_ticks "$tk"
  echo "open=${open_ms}ms/${open_n}f jank=${jp}% p90=${p90} p99=${p99} cpu=${tk}"
}
gbmem1(){ # gbmem1 <variant tag>: PSS split after one scripted use + 20 s quiet, CPU ticks of the fresh process
  gbfront; adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 2
  adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME >/dev/null 2>&1; sleep 3; rebind
  gbuse; sleep 20
  local f="$OUT/gb-meminfo-$1-${2:-1}.txt" p; adb shell dumpsys meminfo "$PKG" </dev/null > "$f" 2>&1; p=$(gbpid "$PKG")
  local tot jav nat cod; tot=$(sed -nE 's/^ *TOTAL( PSS)?: +([0-9]+).*/\2/p' "$f" | head -1); jav=$(sed -nE 's/^ *Java Heap: +([0-9]+).*/\1/p' "$f" | head -1); nat=$(sed -nE 's/^ *Native Heap: +([0-9]+).*/\1/p' "$f" | head -1); cod=$(sed -nE 's/^ *Code: +([0-9]+).*/\1/p' "$f" | head -1)
  gbrec M "$1" "${2:-1}" pss_total_kb "$tot"; gbrec M "$1" "${2:-1}" java_kb "$jav"; gbrec M "$1" "${2:-1}" native_kb "$nat"; gbrec M "$1" "${2:-1}" code_kb "$cod"; gbrec M "$1" "${2:-1}" cpu_ticks_use "$(gbticks "$p")"
  info "GB M $1 #${2:-1}: PSS total=${tot} java=${jav} native=${nat} code=${cod} KB; cpu ticks since start=$(gbticks "$p") ; oom_score_adj=$(adb shell cat /proc/$p/oom_score_adj 2>/dev/null | tr -d '\r')"
}
gbhomecheck(){ # gbhomecheck <where>: HOME must resolve to our router (run 49493287519 lost it in round 1 and measured the stock launcher for the rest); logs and repairs it, counts our crashes so far
  local h c
  h=$(adb shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME 2>/dev/null | tr -d '\r' | tail -1)
  c=$(adb logcat -d -b crash 2>/dev/null | tr -d '\r' | grep -cE "Process: $PKG|>>> $PKG <<<|\($PKG\)")
  case "$h" in *RouterActivity*) ;; *)
    info "GB HOMECHECK $1: HOME resolved to '$h' (not our router); our crash-buffer lines so far: $c; resumed: $(adb shell dumpsys activity activities 2>/dev/null | tr -d '\r' | grep -m1 mResumedActivity | tr -s ' ')"
    adb logcat -d -b crash 2>/dev/null | tr -d '\r' | grep -A6 -E "Process: $PKG|>>> $PKG <<<" | tail -14 | while IFS= read -r l; do info "GB HOMECHECK crash: $(echo "$l" | cut -c1-200)"; done
    gbrec X homecheck "$1" lost 1
    ensurehome; rebind >/dev/null 2>&1; sleep 2;;
  esac
}
gbmeasure(){ # gbmeasure <variant tag> <round>: one A/K/F round of a variant (warm paths: what Tj feels many times a day)
  local r="$2" i out1="" out2="" out3="" out4=""
  gbhomecheck "$1-r$r"
  for i in 1 2; do out1="$out1 $(gbhome1 "$1" "$r.$i" router)"; out2="$out2 $(gbhome1 "$1" "$r.$i" direct)"; done
  for i in 1 2; do out3="$out3 $(gbkey1 "$1" "$r.$i")"; done
  out4="$(gbdrawer1 "$1" "$r")"
  info "GB R $1 round $r: home router(total/wait/resume/state):$out1 | direct:$out2 | key resume:$out3 | drawer anim=1: $out4"
}

# ---------------------------------------------------------------- P + A/K/F/C/M: the release build, as shipped
GBVARS="base"; [ -n "${EXP:-}" ] && [ -f "$GBEXPAPK" ] && GBVARS="base exp"
gbfeat ""
gbanim 1   # the tablet runs with animations ON (the CI emulator starts with them off)
GBROUNDS=${GBROUNDS:-10}
# exp containing "cpo" (not a Gradle switch, ignored there): ONLY the cold-start / first-drawer-open part (C, CT, CP) for base and exp; no warm rounds, anim, memory pressure
GBCPO=0; case ",${EXP:-}," in *,cpo,*) GBCPO=1; GBROUNDS=0;; esac
for r in $(seq 1 $GBROUNDS); do
  # round-robin, order flipped every round (base exp / exp base): a slow drift of the shared runner cannot favour one variant
  ord="$GBVARS"; [ $((r % 2)) -eq 0 ] && ord="$(echo $GBVARS | tr ' ' '\n' | tac | tr '\n' ' ')"
  for v in $ord; do
    apk="$GBAPK"; [ "$v" = exp ] && apk="$GBEXPAPK"
    if [ "$r" = 1 ] || [ "$GBVARS" != base ]; then gbprep "$v-r$r" "$apk"; fi
    gbhome1 "$v" "w$r" router >/dev/null   # warm-up press, not counted in the summary (round tag w)
    gbmeasure "$v" "$r"
  done
done
gbhomecheck "before traces"
[ "$GBCPO" = 1 ] || for i in 1 2 3; do info "GB AT home press #$i (traced, launcher process): $(gbthome1 "$i")"; done
for v in $GBVARS; do   # C + M once per variant (cold start x5; the PSS split)
  [ "$GBVARS" != base ] && gbprep "$v-cold" "$([ "$v" = exp ] && echo "$GBEXPAPK" || echo "$GBAPK")"
  out=""; for i in 1 2 3 4 5 6 7 8 9; do gbhomecheck "$v-cold$i"; out="$out $(gbcold1 "$v" "$i")"; done
  info "GB C $v cold Home x9 (total/resume/state):$out"
  for i in 1 2 3; do   # where the FIRST drawer open after a process start spends its time, against the second open (traced: these opens are slower than the untimed ones)
    gbfront; adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 2
    adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME >/dev/null 2>&1; sleep 3; rebind >/dev/null 2>&1; sleep 3
    info "GB CT $v #$i first open: $(gbtopen1 "$v-first-$i")"
    info "GB CT $v #$i second open: $(gbtopen1 "$v-second-$i")"
  done
  info "GB PW $v: 'GO1 prewarm' log lines so far (0 for base; exp=pw should log one per process start): $(adb logcat -d 2>/dev/null | tr -d '\r' | grep -c 'GO1 prewarm'); last: $(adb logcat -d 2>/dev/null | tr -d '\r' | grep 'GO1 prewarm' | tail -2 | sed 's/.*GO1/GO1/' | tr '\n' ';' | cut -c1-200)"
  for i in 1 2; do   # CPU profile (simpleperf, root) of the launcher's main thread during the first open after a process start, then the second open: which functions take the time
    gbfront; adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 2
    adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME >/dev/null 2>&1; sleep 3; rebind >/dev/null 2>&1; sleep 3
    gbpopen1 "$v-first-$i"; gbpopen1 "$v-second-$i"
  done
  for k in 1 2 3; do gbhomecheck "$v-mem$k"; gbmem1 "$v" "$k"; done
done
if [ "$GBCPO" = 0 ]; then
# animation scale 0.5 vs 1.0 (Developer options > Animator duration scale; a SYSTEM setting, not the launcher's): only the drawer animation the launcher renders itself is measured; the base apk is installed now
[ "$GBVARS" != base ] && gbprep "base-anim" "$GBAPK"
for r in 1 2 3 4 5 6; do gbhomecheck "anim-r$r"
  for s in 1 0.5; do gbanim "$s"; adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 1; adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME >/dev/null 2>&1; sleep 3; rebind >/dev/null 2>&1; sleep 3; gbopen1 >/dev/null; info "GB S anim=$s round $r: $(gbdrawer1 "anim$s" "$r")"; done
done
gbanim 1

# ---------------------------------------------------------------- R: keep_alive OFF vs ON under memory pressure (root needed for the tmpfs hog)
gbhogfill(){ # gbhogfill <variant tag> <trial>: an app in front, then fill RAM in 64 MB steps until MemAvailable is 110 MB or less; records whether the launcher process survived and what lmkd killed; then frees it and presses Home
  local t="$2" p0 p1 i av n=0 killed=0 kills f="$OUT/gb-hog-$1-$2.txt"
  gbfront; sleep 2
  p0=$(gbpid "$PKG")
  local adj0; adj0=$(adb shell cat /proc/$p0/oom_score_adj 2>/dev/null | tr -d '\r')
  adb logcat -b all -c >/dev/null 2>&1
  adb shell "mkdir -p /dev/gbhog; mountpoint -q /dev/gbhog || mount -t tmpfs -o size=3800m gbhog /dev/gbhog" >/dev/null 2>&1
  # run 49472255391: 1.9 GB in tmpfs reached MemAvailable 110 MB with NO kill at all (zram took it): fill until MemAvailable <= 60 MB AND swap is nearly full, or the tmpfs is full
  local sw
  for i in $(seq 1 59); do
    av=$(adb shell cat /proc/meminfo 2>/dev/null | tr -d '\r' | awk '/MemAvailable/{print int($2/1024)}')
    sw=$(adb shell cat /proc/meminfo 2>/dev/null | tr -d '\r' | awk '/SwapFree/{print int($2/1024)}')
    [ -n "$av" ] && [ "$av" -le 60 ] && [ "${sw:-0}" -le 40 ] && break
    adb shell "dd if=/dev/zero of=/dev/gbhog/f$i bs=1048576 count=64" >/dev/null 2>&1 || break; n=$((n+1)); sleep 1
  done
  sleep 10
  gbrec R "$1" "$t" peak_avail_mb "$av"; gbrec R "$1" "$t" peak_swapfree_mb "$sw"
  adb logcat -d -b events 2>/dev/null | tr -d '\r' | grep -E 'am_kill' | sed -E 's/.*am_kill: \[[0-9]+,[0-9]+,([^,]+),([0-9-]+),(.*)\]/\1 adj=\2 \3/' | tail -30 > "$OUT/gb-hogkills-$1-$2.txt"
  gbrec R "$1" "$t" am_kills "$(wc -l < "$OUT/gb-hogkills-$1-$2.txt")"
  p1=$(gbpid "$PKG"); [ "$p1" != "$p0" ] && killed=1
  kills=$(adb logcat -d 2>/dev/null | tr -d '\r' | grep -ciE 'lowmemorykiller.*kill|lmkd.*kill')
  adb logcat -d 2>/dev/null | tr -d '\r' | grep -iE 'lowmemorykiller|lmkd' | tail -40 > "$f"
  local front; front=$(gbpid "${GBCAL%%/*}")
  adb shell "rm -f /dev/gbhog/f*; umount /dev/gbhog" >/dev/null 2>&1; sleep 3
  local h="$OUT/gb-hoghome-$1-$2.txt" tag="p$RANDOM"
  adb shell "log -t GBM $tag; am start -W -a android.intent.action.MAIN -c android.intent.category.HOME" > "$h" 2>&1; sleep 2
  local tt st rs; tt=$(gbwait "$h" TotalTime); st=$(tr -d '\r' < "$h" | grep -m1 LaunchState | sed 's/.*: *//'); rs=$(gbresume "$tag")
  gbrec R "$1" "$t" launcher_killed "$killed"; gbrec R "$1" "$t" adj "$adj0"; gbrec R "$1" "$t" lmk_kills "$kills"; gbrec R "$1" "$t" hog_mb $((n*64)); gbrec R "$1" "$t" home_total_ms "$tt"; gbrec R "$1" "$t" home_resume_ms "$rs"; gbrec R "$1" "$t" home_state "${st:-?}"; gbrec R "$1" "$t" front_app_alive "$([ -n "$front" ] && echo 1 || echo 0)"
  info "GB H $1 trial $t: oom_score_adj before=$adj0 hog=$((n*64))MB peak MemAvailable=${av}MB SwapFree=${sw}MB am_kill=$(wc -l < "$OUT/gb-hogkills-$1-$2.txt") (first: $(head -4 "$OUT/gb-hogkills-$1-$2.txt" | tr '\n' ';' | cut -c1-160)) launcher killed=$killed lmkd kills=$kills app in front alive=$([ -n "$front" ] && echo yes || echo no) | Home after: total=$tt resume=$rs state=${st:-?}"
  sleep 3; heal; ensurehome; rebind; sleep 3
}
if [ "$GBROOT" != 1 ]; then
  info "GB H: no root on this image: the memory-pressure test (keep_alive) was skipped"
else
  for blk in off on off; do
    if [ "$blk" = on ]; then gbfeat '<boolean name=\"keep_alive\" value=\"true\" />'; else gbfeat ""; fi
    gbprep "ka-$blk" "$GBAPK"
    adb shell input keyevent KEYCODE_HOME; sleep 3   # the router starts the keep-alive service on a Home press (when the switch is on)
    info "GB H ka-$blk: keep-alive service: $(adb shell dumpsys activity services "$PKG" 2>/dev/null | tr -d '\r' | grep -c 'KeepAliveService') records; oom_score_adj=$(adb shell cat /proc/$(gbpid "$PKG")/oom_score_adj 2>/dev/null | tr -d '\r'); a11y bound=$(adb shell dumpsys accessibility 2>/dev/null | grep -c 'Bound services.*com.tj.launcher')"
    for t in 1 2 3 4; do gbhogfill "ka-$blk" "$blk$t"; done
  done
fi
fi   # GBCPO = 0

# ---------------------------------------------------------------- summary: median / min / max / n per phase, variant, metric (round tags starting with w = warm-up, not counted)
python3 -I - "$GBRAW" > "$OUT/gb-summary.txt" <<'PY'
import csv, sys, statistics as st
rows = list(csv.DictReader(open(sys.argv[1])))
groups = {}
for r in rows:
    if r["round"].startswith("w"):
        continue
    groups.setdefault((r["phase"], r["variant"], r["metric"]), []).append(r["value"])
for (ph, v, m), vals in sorted(groups.items()):
    nums = []
    for x in vals:
        try: nums.append(float(x))
        except ValueError: pass
    if nums:
        print(f"GB SUM {ph} {v} {m}: median={st.median(nums):g} min={min(nums):g} max={max(nums):g} n={len(nums)} of {len(vals)}")
    else:
        from collections import Counter
        print(f"GB SUM {ph} {v} {m}: " + ", ".join(f"{k} x{c}" for k, c in Counter(vals).items()))
PY
while IFS= read -r l; do info "$l"; done < "$OUT/gb-summary.txt"
info "GB crash buffer (our process): $(adb logcat -d -b crash 2>/dev/null | tr -d '\r' | grep -cE "Process: $PKG|>>> $PKG <<<") lines; native SIGSEGV seen by the scenario: ${CRASHTOTAL:-?}"
[ -f "$OUT/gb-timeline.txt" ] && head -6 "$OUT/gb-timeline.txt" | while IFS= read -r l; do info "$l"; done
# back to what the other sections expect: the debug apk, animations off, the stored switches gone
gbanim 0
adb install --no-incremental -r -d "$APK" > "$OUT/gb-restore.txt" 2>&1
info "GB restore of the debug apk: $(tr -d '\r' < "$OUT/gb-restore.txt" | tr '\n' ' ' | cut -c1-80)"
ensurehome; setmode custom; rebind
fi
