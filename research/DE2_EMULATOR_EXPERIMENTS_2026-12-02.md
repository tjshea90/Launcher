# DE2 — experiments: does anything measurably improve speed / RAM / CPU? (Tj, 2026-12-02: "Whatever could possibly improve speed and ram and cpu efficiency, try it in the emulator and see if it helps")

**Rules:** the switches live in `app/build.gradle.kts` (`-Pexp=trim,loc,r8s,r8f`, or the env var `ORG_GRADLE_PROJECT_exp`; emulator.yml input `exp`). With NO switch the build is exactly the old one
(MIRROR_MAIN is on: a changed default would be on `main` within seconds). Keep PROVEN (a measurement, noise stated) apart from ONLY REASONED. The emulator is x86 with software GL, the tablet is 32-bit ARM
with a Mali GPU: ratios carry over, milliseconds do not. Noise from DA1: cold start +-40 ms, PSS +-1 MB.
Candidates: **trim** (no kotlinx-coroutines + packaging leftovers), **loc** (English + Spanish translations only; the second tablet is Spanish), **r8s** (R8 shrink only: nothing renamed or rewritten),
**r8f** (R8 full), E5 (upper bound of the accessibility event cost: measured, Step 6, section `pr4`).

## BOTTOM LINE (2026-12-02, CI runs 830-870, nothing of it is in the shipped default)
- **PROVEN in the emulator (noise stated, compared only inside one run):** no lever makes cold start faster or CPU lower. R8 full + the AOSP rules + the `main()` rule: APK 9.83 -> 3.47 MB (-65 %), compiled code (odex) -19 %, reclaimable file-backed memory -2..-4 MB, cold start -3 % (verify) / 0 % (speed-profile) averaged over three runs (the first run's -17 % was noise: the SAME apk measured twice differs up to 21 %), CPU equal. `trim` (unused coroutines out) and `loc` (English + Spanish only): only the apk file shrinks, no runtime effect. The accessibility service as a whole: 0.24 % + 0.4 % of one core (our process + system_server) while a list scrolls continuously, 0.07 % idle, frames equal: nothing worth trimming. The one real gain of the whole program is the old DE1c one: `speed-profile` compile = 2-23 % faster cold start once per process start (needs the adb helper: Tj's call).
- **ONLY REASONED (cannot be seen here):** milliseconds on the ARM tablet; a slow eMMC might page in the smaller R8 files faster (the emulator's disk is host RAM); the per-touch cost of the key-event filter (`adb input` bypasses it, and it is lock-safety design); readable crash traces under R8 would need the mapping file of every release.
- **Recommendation:** ship nothing from this program. R8 is not worth its keep-rule upkeep (two rule sets found only by the gate, a new `app_process` class or reflection later would need another) for a smaller file and 2-4 MB of reclaimable cache; it needs Tj's OK anyway (DE2b). The switches stay in the repo, default OFF.
- Gate evidence for R8, the flakes and the one unexplained CPU spin: Steps 5 and 6.



## Step 1 — SIZES, local debug builds (2026-12-02 04:2x UTC; no emulator, no Actions minutes) [PROVEN, sizes only]
`bash tools/gradle.sh :app:assembleDebug -Pexp=<v>`; numbers are the sums of the APK entries (the APK FILE size is useless here: AGP's incremental packaging leaves dead space in the zip).
| variant | all classes*.dex | resources.arsc | all entries | files | note |
| :- | -: | -: | -: | -: | :- |
| base (no switch) | 10,211,828 | 1,034,232 | 11,987,578 | 754 | debug dexing (many dex files, debug info): bigger than the release dex of about 8.0 MB |
| trim | 8,976,852 (-1.23 MB, -12 %) | 1,034,232 | 10,696,748 (-10.8 %) | 707 | the coroutines classes are gone; `DebugProbesKt.bin` and `kotlin/*.kotlin_builtins` gone |
| loc | 10,211,828 | 224,096 (-810 KB, -78 %) | 11,177,442 (-6.7 %) | 754 | English + Spanish only |
| r8s (debug mode) | 3,106,508 (-69 %, ONE dex) | 943,644 | 4,741,017 (-60 %) | 656 | tree shaking only |
| r8f (debug mode) | identical to r8s | | | | AGP runs R8 in a light debug mode for a DEBUGGABLE build (no renaming, no optimising), so full R8 only shows in a RELEASE build: step 2 |

## Step 2 — RELEASE-variant sizes (local `bash tools/gradle.sh :app:packageRelease -Pexp=<v>`, unsigned; 2026-12-02 04:30-04:33 UTC) [PROVEN, sizes only]
This is the build that ships. (The debug rows above are only the "what does R8 do to a debuggable build" side note: AGP runs R8 in a light mode there, so r8s = r8f.)
| variant | classes.dex | resources.arsc | all entries | files | baseline.prof | APK file (stat) |
| :- | -: | -: | -: | -: | -: | -: |
| base (what ships today) | 8,191,352 | 1,010,076 | 9,936,714 | 741 | 797 B | 9,759,124 |
| r8s (shrink only) | 2,648,464 (-67.7 %) | 915,036 | 4,247,889 (-57.3 %) | 660 | 628 B | 4,079,474 |
| r8f (shrink + optimise + rename) | 1,398,020 (-82.9 %) | 957,648 | 3,049,643 (-69.3 %) | 674 | 1,055 B | 2,878,047 |
| r8f + trim + loc | 1,398,136 | 189,172 (-81.3 %) | 2,224,907 (-77.6 %) | 628 | 1,054 B | 2,087,728 |
Reading: (1) R8 removes two thirds (shrink) to five sixths (full) of the code that is in the APK today and never runs (unused Launcher3 / AndroidX / Kotlin classes). (2) `trim` adds nothing on top of R8 (R8 already drops the unused
coroutines classes); on its own it is -1.2 MB of dex (debug table). (3) `loc` -810 KB of resources.arsc, in every combination. (4) The baseline profile survives R8: AGP hands it to R8, which rewrites it to the renamed / inlined code
(797 -> 1,055 B for r8f); if R8 did NOT rewrite it, the full-R8 profile would match nothing, so the paired run MUST show `profile hot=` counts for r8f (section pr2 prints them).
What this does and does NOT prove: smaller files. Whether it is faster or lighter in RAM is the question of steps 3 and up (paired emulator runs); the guess is "yes for odex size and PSS, little for cold start".
Open worry for r8f only: the renamed code must still boot, lock, unlock and open the power menu. That needs the lock-safety gate (`tools/gate.sh` core) on a MINIFIED debug apk (`exp=r8f`), not just a size number.

## Step 2b — the AOSP keep rules (`aosp` switch) [PROVEN, sizes only] and the R8 hazard audit [static, read from source 2026-12-02]
`launcher3/proguard.flags` (the AOSP Launcher3 rules: `-keep,allowshrinking,allowoptimization class com.android.launcher3.** { *; }` = unused code may go, names stay; fragment constructors; `ResourceBasedOverride`
constructors; the proto interfaces; `RecyclerView` whole) was NOT part of the first r8s / r8f builds, because the repo's `proguard-rules.pro` is one comment line. New switch `aosp` adds it. So: **`r8f` alone = the STRESS test**
(everything renamed, the strictest check of the gate), **`r8s,aosp` / `r8f,aosp` = the candidates that could ship.**
| variant (release, local `:app:packageRelease`) | classes.dex | resources.arsc | all entries | files | APK file |
| :- | -: | -: | -: | -: | -: |
| base | 8,191,352 | 1,010,076 | 9,936,714 | 741 | 9,759,124 |
| r8s,aosp | 2,790,232 (-65.9 %) | 952,532 | 4,434,627 (-55.4 %) | 667 | 4,262,875 |
| r8f,aosp | 1,896,876 (-76.8 %) | 985,600 | 3,588,636 (-63.9 %) | 686 | 3,411,636 |
Static audit of everything R8 could break (grep over app, launcher3, iconloaderlib, wallpaperpicker; nothing run):
- Reflection (`Class.forName`, `getMethod`, `getDeclaredField`): only on FRAMEWORK classes (ServiceManager, IActivityManager$Stub, IActivityTaskManager$Stub, IInputManager$Stub, SystemProperties, StatusBarManager, AudioManager, PowerManager,
  UserManager): R8 never renames those. Launcher3's own reflection (`ResourceBasedOverride`, `LoggerUtils` over proto fields) is covered by the AOSP rules; no string resource names an override class (no non-empty `*_class` string).
- Started by NAME from outside the dex: `ShellServer.main` (`app_process ... com.tj.launcher.ShellServer`): `proguard-exp.pro` keeps it. Manifest / XML classes (activities, services, receivers, providers, views in layouts, `android:onClick`) are kept by the rules AAPT2 generates.
- Class names used as VALUES: `SettingsSpoof` (`SsPageActivity.class.getName()` against the class name an event reports: both are runtime names, so they stay equal after renaming), `HelperStatus` / `Mode` (manifest classes keep their names),
  `NotificationDotsPreference.setFragment(NotificationAccessConfirmation.class.getName())` (a Fragment made by name: needs its constructor, which only the AOSP rule keeps = another reason `aosp` is required), `KeepAlivePolicy`
  (`Throwable.getClass().getName()` of FRAMEWORK exceptions). No `Serializable`, no `Enum.valueOf(string)` from storage, no animator by string property name.
Verdict of the audit: nothing blocks `r8f,aosp`; what a static read cannot show (a path nobody drives) is what the lock-safety gate on the minified build (runs 831-833, stress variant) and a manual pass over the rare screens would show.

## Step 3 — emulator results (CI, emulator.yml, branch ccr-6258bab3-87op10; read with `python3 -I tools/pr3_table.py <job log>`; job log: `gh api repos/tjshea90/Launcher/actions/jobs/<job id>/logs`)
How to read: section `pr3` = base, exp, base AGAIN (release apk, debug-signed, x86 api 29). Cold = `am start -W` TotalTime of Home, Settings in front, process force-stopped (7 runs, median of the COLD ones). Compile states: verify (what a fresh sideload is) and speed-profile
(what Android's idle job makes of the shipped profile). **Noise, measured in these runs (base1 vs base2 = the same apk twice):** cold start +-1..3 % within a run, but the runner differs from run to run (base cold start 296 ms in run 835, 338 in 834, 470 in 830): compare ONLY inside one run.
**PSS TOTAL is NOT usable here: +-8 MB between two measurements of the same apk** (the software-GL native heap moves 8-22 MB). Usable rows: Code, .apk / .dex / .oat / .art mmap and the odex size (deterministic).
The emulator's known native crash (libhwui / jemalloc SIGSEGV) hit 1-3 times per pr3 run and spoiled some states (run 830, 834, 835: BAD rows); since ckpt 1779 pr3 measures such a state again.
| run | exp | outcome |
| :- | :- | :- |
| 830 (id 46811665865) | r8f (no AOSP rules) | exp crashes at process start (rx run 837: `LauncherProvider.onCreate` -> `MainProcessInitializer`: R8 removed the default constructor that `ResourceBasedOverride.Overrides.getObject` calls by reflection `clazz.newInstance()`). No data. |
| 834 (id 46812278285) | r8s (no AOSP rules) | exp also unusable (same family). No data. |
| 835 (id 46812289389) | trim,loc | **no runtime effect**: cold verify 312 vs base 296 / 299 ms, speed-profile 295 vs 273 / 287 (slightly slower, inside the base1-base2 gap + noise); odex 6,875,332 vs 6,887,484 B (-0.2 %, the unused coroutines are not in the compile profile); PSS rows: no signal; apk file -19 %, resources.arsc -80 %. Only the file gets smaller. |
| 836 (id 46812885885) | **r8f,aosp** | the first VALID R8 run, below |
Run 836, r8f,aosp (exp) against the same release build twice (base1, base2):
| state | cold median ms (base1 / base2 -> exp) | odex B | Code KB | .apk mmap KB | .dex mmap KB |
| :- | :- | -: | -: | -: | -: |
| verify | 481 / 478 -> **463** (-3 %, noise) | 131,688 -> 45,668 | 8,208 / 10,476 -> 6,520 | 17,773 / 18,356 -> 14,826 | 190 -> 70 |
| speed-profile | 478 / 468 -> **391** (**-17 %**) | 6,874,208 / 6,879,312 -> 5,555,192 (**-19 %**) | 11,836 / 15,004 -> 11,448 | 6,238 / 16,925 -> 14,521 | 6,426 / 6,174 -> 5,142 |
Baseline profile after R8: hot methods 15,042 -> 6,538 (the unused code is gone), classes 281 -> 1,085; the profile still matches (it is rewritten by R8), speed-profile compiled fine.
One run is one run: repeats are queued (runs 842 r8s,aosp / 843 r8f,aosp / 844 aosp,r8f / 845 r8f,aosp,loc, ids 46816011549 / 46816022870 / 46816033440 / 46816044938).
R8 crash test: the core lock-safety gate on r8f,aosp = runs 839 (o,rb,last) 840 (base,n) 841 (x1,e1,ac), ids 46815399584 / 46815411431 / 46815423428. The same gate on the stress variant r8f (no aosp) failed at the basics (22 FAIL in base,n) for the constructor reason above.
Is the debuggable minified apk (what the gate drives) the same code as the plain minified release? checked locally by dex hash: see Step 4.

## Step 4 — the repeats (runs 842, 843, 844; same rig, crash retry on) and what they say [PROVEN in the emulator; milliseconds do not carry to the tablet]
Cold start median of 7, ms (base1 / base2 -> exp); state = compile filter. "noise" = the gap between base1 and base2, the SAME apk measured twice in one run.
| run | exp | verify | speed-profile | odex (speed-profile) | .apk mmap KB (verify) | Code KB (verify) |
| :- | :- | :- | :- | -: | -: | -: |
| 836 | r8f,aosp | 481 / 478 -> 463 (-3 %) | 478 / 468 -> 391 (-17 %) | 6.87 -> 5.56 MB | 17.8 / 18.4 -> 14.8 | 8.2 / 10.5 -> 6.5 |
| 843 | r8f,aosp | 468 / 485 -> 479 (+1 %) | 411 / 381 -> 432 (+9 %, only 5 cold runs) | 6.89 -> 5.56 MB | 17.3 / 18.2 -> 15.3 | 9.2 / 10.8 -> 7.5 |
| 844 | aosp,r8f (= the same) | 491 / 463 -> 440 (-8 %) | 378 / 458 -> 456 (+9 %; base1 and base2 differ by 21 %) | 6.88 -> 5.56 MB | 17.8 / 18.0 -> 13.8 | 9.1 / 10.3 -> 6.1 |
| 842 | r8s,aosp (shrink only) | 342 / 344 -> 367 (+7 %) | 325 / 309 -> 309 (-3 %) | 6.89 -> 6.24 MB (-9 %) | 14.1 / 18.0 -> 17.0 | 7.8 / 10.0 -> 8.2 |
| 835 | trim,loc | 296 / 299 -> 312 (+5 %) | 273 / 287 -> 295 (+5 %) | 6.89 -> 6.88 MB | no signal | no signal |
**Verdict per lever (emulator):**
- **Cold start: no lever is measurably faster.** The first R8 run (-17 %) was noise: the next two runs of the same apk gave +9 % and +9 %; the noise between two measurements of the SAME apk is up to 21 %. Mean over the three r8f,aosp runs: verify -3 %, speed-profile 0 %.
  Speed-profile against verify (the DE1c card): -2 % / -10 % / -23 % / -9 % in the base lines of these runs (DA1 measured -18 %): somewhere between "nothing" and 20 %, once per cold start (about twice a day on the tablet).
- **CPU: no difference** (CPU ticks of a fresh process through the scripted use, 140-250 ticks of 10 ms, identical for base and exp in every run).
- **RAM: R8 lowers the file-backed (reclaimable) part by about 2-4 MB** (Code row -20..-35 %, `.apk mmap` -2.5..-4 MB in verify state in all three runs; `.dex mmap` 6.3 -> 5.2 MB in speed-profile state; the app image `.art` is 0.1-0.5 MB BIGGER because R8 rewrote the profile to 1,085 classes). PSS TOTAL
  cannot show it (+-8 MB between two measurements of the same apk, software GL).
- **Storage: APK 9.83 -> 3.47 MB (-65 %), dex -77 %, compiled code (odex) 6.88 -> 5.56 MB (-19 %)** with r8f,aosp; r8s,aosp: APK 4.32 MB, odex -9 %. trim,loc: APK -19 %, odex unchanged.
- **trim and loc: nothing for speed, CPU or RAM** (apk file smaller, resources.arsc -80 %, no measurable effect). Not worth the language trade-off of loc.
- **R8 safety:** the core lock-safety gate on the minified build with the AOSP rules is GREEN (runs 839 / 840 / 841: 106 PASS, 0 FAIL, 0 crashes of the launcher; the dex of that apk is byte-identical to the plain release minified build, so this IS the code that would ship). Without the AOSP rules the launcher
  does not start (constructor removal, see Step 3). A repeat of base,n (run 847) and its UNMINIFIED control (run 846, exp=trim) both failed the same 4 flaky crash-breaker / AR1 checks, so that is the scenario, not R8; the Fragment exception in the crash buffer is the stock Calendar app.


## Step 5 — the R8 build against the gate (r8f,aosp made debuggable by the `dbg` overlay, so `run-as` works; the plain minified release has the same dex, checked) [PROVEN in the emulator]
Controls = the same sections on the normal code (`exp=trim` here means "a switch that changes nothing the gate can see": coroutines out of the package, same app code). **Native crashes**: this emulator image kills our process now and then inside Android's own libraries (SIGSEGV in jemalloc / zlib / the GL pipe, never a Java exception: runs 853 #1-#3, 861 `Profile Saver` `deflateEnd`); `heal()` prints each as `INFO NATIVE CRASH`.
| sections | R8 (r8f,aosp) | control (no R8) | what the difference was |
| :- | :- | :- | :- |
| core: o,rb,last / base,n / x1,e1,ac (839-841) | 27+39+40 = **106 PASS, 0 FAIL** | the same sets pass on main every release | nothing |
| ul,ul2,bt,ao (850) | 49 PASS, 0 FAIL | - | nothing |
| v,ps,ad,ae (851) | 44 PASS, 0 FAIL | - | nothing |
| base,legacy,ss,gear (849 -> 853) | 849: 116 / **3 FAIL**; after the fix 853: 119 / **1 FAIL** | 855: 120 / 0 | 849: R8 had removed `main()` of `InputProbe` and `ShellProbe` (they are started by NAME through `app_process`, nothing in the app calls them): W5 and W3b failed. Fixed by one rule (below). 853's one FAIL ("startup: the target app (Clock) is in front") sits 2 s before `NATIVE CRASH #2` (our process, `launcher-loader` thread, jemalloc inside the emulator's GL pipe `HostConnection::connect`): the process died while it was starting. 857 / 858 (`legacy` alone on R8: the Clock check PASSED) |
| n6,x,ka,se,lq,rt,pf,im (848 -> 856) | 848: 101 / **10 FAIL** (same missing `main()`); after the fix 856: 110 / **1 FAIL** (AA1: "a second swipe from the top still opens the panel", section `im`) | 854: 111 / 0 | AA1 is order-dependent in the scenario, NOT R8: `pf,im` fails it on the CONTROL too (865: 29 / 1) and on R8 (863: 29 / 1), `im,pf` passes on R8 (864: 30 / 0) |
| `legacy` alone (857, 858 R8; 859 control) | 19 / 1 (reset2: notification clear) both | 859: **the same 19 / 1** | `legacy` needs `base` before it (the real shade needs the state `base` leaves); with `base` first (853, 855) the check passes on both. Scenario order effect, not R8 |
**What R8 needs to run (all found by the gate, none by guessing):** (1) the AOSP Launcher3 rules `launcher3/proguard.flags` (without them the launcher does not even start: `ResourceBasedOverride` loads classes by reflection `clazz.newInstance()`; 22 FAIL in `base,n`), (2) `-keepclasseswithmembers class com.tj.launcher.** { public static void main(java.lang.String[]); }` (every `app_process` entry point: `ShellServer` x33, `ShellProbe` x7, `InputProbe` x2 uses in the scenario), (3) the usual manifest-component rules AGP already writes. A NEW `app_process` class, a new reflection call on our own class or a new string-named class later would need another rule, and only a gate run (or the tablet) would find the miss.
**Not run on R8:** about 35 of the ~62 gate sections (y2 b6 b4 t bs bl pa pt rg uf cs cs2 an nq hp cu hf fp wf mu fl gm hm vo cd1-cd4 ro qm lg pk td nh pm sr sf). A shipping decision would need `bash tools/gate.sh --full <base>` (9 parallel runs, about 274 runner-minutes) plus Tj's OK; nothing in the measured gain justifies that cost (Step 4).

## Step 6 — E5: what the accessibility service costs (section `pr4`, runs 866-870, release apk, speed-profile, service ON / OFF / ON / OFF while the system All-apps list scrolls) [PROVEN in the emulator; the tablet has real touch + a Mali GPU]
Rig: `settings delete secure enabled_accessibility_services` + `accessibility_enabled 0` = no service bound (`dumpsys accessibility`: bound=0), so apps send NO accessibility events at all; ON = ours bound (bound=1). Same 24 swipes (10 s) each time; CPU ticks of 10 ms from `/proc/<pid>/stat`; per-thread table with `tools/trace_top.py --cpu`. The first version of the rig (runs 860-862) never turned the service off (`adb shell settings put ... ""` loses the empty argument: "Bad arguments"; the same is true of the first step of the scenario's `rebind`, which has always been a no-op: nothing is wrong, it only means `rebind` = "make sure it is enabled"); those runs are a pure noise floor.
Mean of 2 runs per state, ON minus OFF, in ticks of 10 ms per 10 s of scrolling (the two columns in brackets = the noise floor, runs 860 / 862, where both states were "ON"):
| run | our process | system_server | app in front (Settings) | surfaceflinger | device busy (all cores) |
| :- | -: | -: | -: | -: | -: |
| 866 | +2.5 | +2.0 (+4 %) | -11.5 | -6.5 | -15.0 (-1.3 %) |
| 867 | +2.5 | +4.5 (+9 %) | +5.0 | -3.5 | +17.5 (+1.5 %) |
| 868 | +2.0 | +3.5 (+9 %) | +12.0 | 0.0 | +36.0 (+3.6 %) |
| 869 | +2.5 | +3.0 (+8 %) | +1.0 | +2.0 | -7.5 (-1.0 %) |
| 870 | +2.5 | +7.0 (+16 %) | +19.5 | +3.0 | +38.5 (+3.9 %) |
| **mean** | **+2.4 (24 ms = 0.24 % of one core)** | **+4.0 (40 ms = 0.4 % of one core)** | +5.2 (+2 %, inside the noise: signs differ) | -1.0 | +13.9 (+1.3 %, inside the noise: signs differ) |
| noise floor (860 / 862, ON vs ON) | -0.5 / -0.5 | -4.5 / -1.0 | +4.0 / -4.5 | +4.0 / -3.5 | +7.5 / -8.5 |
Idle, 30 s, screen on (5 runs, both states): our process 0-1 ticks ON (at most 20 ms = 0.07 % of one core: the main thread and one binder thread), 0 OFF; system_server 20-31 ticks either way (the same; DA1 measured 10 ms in 30 s for our process, same order). Frame stats of the app in front: no systematic difference (jank 0-12 % in both states, the same in the noise-floor runs).
**Verdict: E5 is closed.** The WHOLE service costs, while an app scrolls continuously, about 24 ms of our process and 40 ms of system_server per 10 s (0.24 % + 0.4 % of one core) and nothing the app in front, surfaceflinger or the whole device can show; at idle 0.07 %. A narrower variant (fewer event types, a notification timeout, fewer flags) can win at most a part of that, and every one of those switches sits next to the lock-safety code. **Do not build it.** (The key-event filter `FLAG_REQUEST_FILTER_KEY_EVENTS` is not in this number: `adb input` bypasses the input filter, so its cost per touch cannot be measured here: ONLY REASONED, and a lock-safety design decision.)
**One unexplained event, stated plainly:** run 861 (the first pr4 version): after the restart our process used about one full core for at least 70 s (2,994 ticks in the 30 s idle window, 770 ticks in the next 9 s of scrolling, the app in front janked 91 %), then died in a native crash of ART's own `Profile Saver` thread (`ProfileCompilationInfo::Save` -> `deflateEnd` -> `free` inside the emulator's libc) = the emulator's known heap-corruption crash family (jemalloc / zlib). The per-thread table was empty in that version of the rig, so the spinning thread is unknown. NOT reproduced in the 7 later pr4 runs (860, 862, 866-870) nor in 48 pr3 states (max 309 ticks of CPU after a scripted use). No evidence it comes from our code; if a tablet ever shows a hot launcher process at idle, `python3 -I tools/trace_top.py --cpu` on two `/proc/<pid>/task` snapshots (section `pr`) names the thread.
