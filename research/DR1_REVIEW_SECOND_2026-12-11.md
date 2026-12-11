# Summary
Reviewed `main` at `14e52022563d8c108571d4c24047df1bf770847e` (v0.9.29, versionCode 68, latest release, tag `4cb3059`; main is 3 doc-only commits ahead, no product code). [Verified in code]
v0.9.29 is the DQ1 micro-pass only (cached prefs handles, AppOrigin copy-on-add, power-cover if-changed writes); no setting/default/look/behaviour change found. [Verified in code]
No large speed/RAM/battery win remains — DA1/DE2 measurements stand (idle ~0.03% of one core); remaining value is small correctness/process fixes below, none measurable as speed on the tablet. [Verified in code]
Concessions to DP1/DQ1: my v0.9.28 N1 severity was overstated (now fixed as Q3), N2 ordering claim was wrong (skip stands), and T3 smaps was already dropped by Tj (DG1f) — not re-proposed.
Top items: gate misses wallpaperpicker-only changes (F1), CrashGuard breaker consumed by picker processes (F2), and accessibility-service teardown/callback asymmetries (F4/F5, HIGH RISK area, verify in-tree first).

# Findings

Method note: read-only text review of `main`; nothing cloned, built, executed, or changed. `eleven/`, `phoneguide/`, `testnotifier/` ignored completely. GitHub rendered `TjAccessibilityService.java` with blank/wrapped lines (13,240 rendered lines), so its citations below give rendered line `R` (true source line ≈ R/2) plus exact symbols; other files' lines are approximate source lines from the rendered page. Confirm exact lines in-tree before patching. GitHub HTTP 429 blocked some later reads — see Files I read.

## F1. Emulator gate misses wallpaperpicker-only changes
- **Type**: code quality (test coverage)
- **Where**: `tools/gate.sh` (product/diff path lists), `tools/gate-map.txt` (`ao` section)
- **What happens now**: gate product paths are effectively `"app", "launcher3", "phoneguide"` for changed lines and `app/`, `launcher3/`, `phoneguide/`, `eleven/` for product detection; `wallpaperpicker/` is absent from both.
- **Why it matters on THIS tablet**: no runtime gain; a picker-only change can print Tier 0 only and skip emulator sections including the `ao` wallpaper-picker protection, so a picker regression could ship untested to a locked-bootloader tablet. [Verified in code]
- **Proposed change**:
```diff
 # tools/gate.sh — product + changed-line path lists
-  app launcher3 phoneguide
+  app launcher3 phoneguide wallpaperpicker
 # tools/gate-map.txt — ao section path regex
-  ^(app|launcher3)/
+  ^(app|launcher3|wallpaperpicker)/
```
(exact list syntax per file; the change is adding `wallpaperpicker` wherever `app`/`launcher3` gate product code.)
- **Risk**: low. Only increases gate coverage and emulator time for picker changes; no product code touched.
- **How to verify**: `gate.sh --check`; simulate a picker-only change and confirm core + `ao` sections are selected.
- **Already covered?** No. DQ1 did not mention this.

## F2. CrashGuard "fair try after update" can be consumed by a wallpaper-picker process
- **Type**: bug
- **Where**: `app/src/main/java/com/tj/launcher/TjApplication.java` (`onCreate`, early process setup), `CrashGuard.clearIfNewer`
- **What happens now**: neighbouring startup work is guarded by a main-process check (picker processes "have no business with watchers"), but `CrashGuard.clearIfNewer(...)` is not guarded by that same check.
- **Why it matters on THIS tablet**: after an update with the crash breaker tripped, starting `:wallpaper_picker` or `:wallpaper_chooser` before the main process could clear the breaker/paused state and write the note, consuming the "fair try after update" semantics without the launcher itself having run. Safety is mostly preserved (mode stays Quickstep, automation stays paused), so this is correctness of recovery, not a lock-out. No measurable perf gain. [Verified in code] / [Reasoned]
- **Proposed change**:
```diff
-        CrashGuard.clearIfNewer(this);
+        if (main) CrashGuard.clearIfNewer(this);
```
using the same `main` condition as the adjacent main-process startup work — unless the current behaviour is deliberate, in which case document why.
- **Risk**: low-medium. Touches crash-breaker recovery (not lock/PIN/power/patch/pencil directly, but recovery-adjacent); must not delay or prevent the main process clearing after a genuine update.
- **How to verify**: emulator breaker/update sections (`rb`, `ul2` if applicable) plus a tripped-breaker picker-start check: picker start must not clear; main-process start after update still clears.
- **Already covered?** No. Not in DQ1 or the v0.9.28 audit.

## F3. EntranceWatcher partial registration can never retry
- **Type**: bug
- **Where**: `app/src/main/java/com/tj/launcher/EntranceWatcher.java` (`start`, registration block)
- **What happens now**: `rotationObserver != null` acts as the "already started" guard, and the observer is published before the receiver registration completes.
- **Why it matters on THIS tablet**: if `registerContentObserver` succeeds and `registerReceiver` then throws, `rotationObserver` stays non-null, later `start()` calls return early, and the power receiver is never registered — a permanently half-armed entrance watcher after a rare failure. Theoretical trigger; no perf gain. [Verified in code] / [Reasoned]
- **Proposed change**: publish `rotationObserver` only after both registrations succeed, or track observer/receiver registration separately and unregister the observer if receiver registration fails.
```diff
-        rotationObserver = observer;
-        registerReceiver(powerReceiver, filter);
+        registerReceiver(powerReceiver, filter);   // may throw: nothing published yet
+        rotationObserver = observer;
```
(order per actual code; keep armed/fire semantics identical.)
- **Risk**: low, but **HIGH RISK** area in the sense that entrance/lock-adjacent behaviour must not change; this diff must not alter when the watcher arms or fires.
- **How to verify**: fake-registration-failure unit test if feasible; emulator entrance sections; confirm normal start still registers exactly once.
- **Already covered?** No.

## F4. Accessibility-service teardown asymmetry: BatterySaverGuard never stopped, sensor listener not unregistered in onDestroy
- **Type**: bug (possible leak)
- **Where**: `app/src/main/java/com/tj/launcher/TjAccessibilityService.java` — `onServiceConnected` R701–R779 starts guests (`startLockNumber`, `startTileGuard`, `startRadioGuard`, `VpnOff.watch(this)` R736, `startPatchWatch`, `BatterySaverGuard.start(this)` R767); `onUnbind` R8471 / `onDestroy` R8527 stop tile/radio/patch/lock/VPN.
- **What happens now**: no `BatterySaverGuard` stop call exists anywhere in the service (only start/onLock/onUnlock/onPower), and `onDestroy` lacks the `SensorManager.unregisterListener(sensorListener)` that `onUnbind` has (R8478).
- **Why it matters on THIS tablet**: no direct speed gain; possible observer/listener leaks or double registration across rebinds, depending on guard internals (not re-read — GitHub 429). Also the precondition question for any future L3 hard-off experiment. Gain theoretical until internals are checked. [Verified in code] for the asymmetry; [Reasoned] for impact.
- **Proposed change**: first verify `BatterySaverGuard.start` idempotence/registration target in-tree; only if not already handled, add the matching stop and the sensor unregister to `onDestroy`:
```diff
     public void onDestroy() {
+        BatterySaverGuard.stop(this);            // only if start() registers something stoppable
+        sensorManager.unregisterListener(sensorListener);
         ...
     }
```
- **Risk**: medium — **HIGH RISK** category (lock/battery-adjacent registration lifetime). A wrong stop could disarm a guard that is deliberately meant to outlive the service binding; that is why verification in-tree comes before any diff.
- **How to verify**: guards fire exactly once with accessibility disabled; no double registration when enabled; lock/unlock and battery-saver toggle cycles on emulator, then tablet.
- **Already covered?** Guest hosting itself yes (Dec 3 A1 / v0.9.28 §4.3, settled as not worth re-hosting unless L3 hard-off is pursued — see F12). The teardown asymmetry is new.

## F5. Handler callbacks not purged on unbind/destroy; unconditional `instance = null`
- **Type**: bug (race/leak)
- **Where**: `TjAccessibilityService.java` — no `removeCallbacksAndMessages` anywhere; `onUnbind`/`onDestroy` remove only `quietLook` plus named stops. Anonymous delayed runnables capture the service: reconcile +1500 ms (R760), lock-quiet +2000 ms (R763), `quietReadBack` +500 ms (R4205); ~118 `postDelayed` sites total. Both teardown paths set `instance = null` unconditionally; connect sets `instance = this` (R705).
- **What happens now**: a callback can fire on a dead/unbound instance (e.g. `lockQuietNow` 2 s after connect if unbound meanwhile); if a new instance connects before the old one's destroy runs, `get()` can return null while the service is in fact running.
- **Why it matters on THIS tablet**: correctness, not speed. Worst case is quiet/lock state applied by a stale instance or a caller seeing no service when one exists. [Reasoned]
- **Proposed change**: generation/alive flag checked inside the anonymous runnables, `if (instance == this) instance = null;` in teardown, and purge the handler in teardown — after confirming no callback is intentionally meant to outlive unbind.
```diff
-        instance = null;
+        if (instance == this) instance = null;
```
- **Risk**: medium-high — **HIGH RISK** (lock-quiet path). Purging a callback that was meant to survive unbind would change lock behaviour; audit each anonymous runnable before purging.
- **How to verify**: rapid accessibility off/on toggle in Settings plus a lock cycle; log/report shows no post-unbind work and `get()` never null while bound.
- **Already covered?** No.

## F6. Setup screen calls `ShellHelper.reachable()` twice on the main thread per build
- **Type**: speed (worst-case responsiveness)
- **Where**: `app/src/main/java/com/tj/launcher/SetupActivity.java` — `build()` approx. line 176, `done(Item)` approx. line 138; `ShellHelper.reachable()`
- **What happens now**:
```java
boolean helper = ShellHelper.reachable();          // build()
if (job == null) return ShellHelper.reachable();   // done(...)
```
`reachable()` spawns a thread and joins up to about 700 ms.
- **Why it matters on THIS tablet**: with no helper, refused loopback normally fails fast; with a hung/squatted socket, Setup resume could block twice, worst-case roughly 1.4 s. Setup only — not unlock/home/drawer — so this is worst-case responsiveness, not steady-state speed. [Verified in code] / [Needs device] for hung-helper timing.
- **Proposed change**: compute `helper` once in `build()` and pass it into `done(it, helper)`, or cache the result for the duration of one build.
- **Risk**: low; Setup status display only. Helper remains optional; absent-helper behaviour unchanged.
- **How to verify**: open Setup with helper running, absent, and artificially hung if possible; status rows unchanged in all three.
- **Already covered?** Partly: the v0.9.28 audit flagged `reachable()` main-thread worst case generally; the double call in Setup is the concrete small fix.

## F7. Accessibility node children not recycled in tree walks
- **Type**: RAM / CPU (allocation hygiene)
- **Where**: `TjAccessibilityService.java` — `shadeTexts` R9163, `collectCards` R9548, `findScrollable` R10110, `sfDump` R12408 recurse on `n.getChild(i)` with no `recycle()` of children visible; roots and `findAccessibilityNodeInfos*` hits are mostly recycled in `finally` (e.g. R6230, R6594, R7152, R8806, R9114).
- **What happens now**: on API 29, unrecycled nodes miss the pool and become GC garbage; shade/recents walks can touch many nodes.
- **Why it matters on THIS tablet**: tiny per walk, but these run on shade/recents bursts on a 128 MB heap class device. Theoretical-to-small; not measurable without allocation profiling. [Reasoned]
- **Proposed change**: recycle each child after recursion — carefully: `collectCards` puts nodes in `out`, so ownership of kept nodes stays with the caller; recycle only non-kept children.
- **Risk**: low-medium; use-after-recycle if ownership is misjudged. Shade/recents-adjacent, not lock/PIN/power.
- **How to verify**: shade/recents emulator sections unchanged; no `IllegalStateException` from recycled nodes; allocation count on a scripted shade open before/after if measurable.
- **Already covered?** No.

## F8. `launcher3/PATCHES.md` is stale versus the current fork
- **Type**: code quality
- **Where**: `launcher3/PATCHES.md`; examples `launcher3/src/com/android/launcher3/model/LoaderTask.java`, `.../icons/IconCache.java`, `AllAppsList.java`, manifest
- **What happens now**: PATCHES says "Keep this list current; every patch is also a git commit", but the list stops around AE7-era patches while current code has later CV1/CW1/unified-profile hooks — e.g. `LoaderTask` calling `HomeProfile.onLoadStart(...)`, `IconCache.keepInMemory(...)` checking `HiddenApps.isPackageShown(...)`, profile DB switching, Settings alias, KeepAlive, wallpaper-picker processes.
- **Why it matters on THIS tablet**: no runtime gain; reduces the risk that a future upstream diff or audit misses a patch and reintroduces stock behaviour or breaks profile DB handling on a device with no recovery path. [Verified in code]
- **Proposed change**: append a CV1/CW1-and-later patch inventory, generated by grepping Launcher3/wallpaperpicker for `com.tj.launcher` and `Tj (` markers, then hand-checking each file. Documentation only.
- **Risk**: low.
- **How to verify**: grep in-tree and confirm every Tj-hooked Launcher3/wallpaperpicker file is listed; Tier 0 gate.
- **Already covered?** No. (HANDOFF.md/BRIEF.md have similar staleness — HANDOFF state sections frozen at 2026-11-05, BRIEF signing/OPEN rows obsolete — worth the same sweep, but that is documentation hygiene, not a finding against the product.)

## F9. SetupActivity is exported in release; autorun extras are guarded, the screen itself is not
- **Type**: bug (security/privacy surface — decision needed)
- **Where**: `app/src/main/AndroidManifest.xml` (`SetupActivity` exported true); `SetupActivity.onCreate/onResume` approx. lines 94–124
- **What happens now**:
```java
if (Mode.isCustom(this)) { finish(); return; }
```
Autorun/test-wallpaper extras additionally require `Features.get(this, PREF_ALLOW_AUTORUN, false)`, but any app can launch the Setup/report screen while in Quickstep mode and foreground-hijack to a status page. Buttons still need user taps; no data exfiltration or unattended action was verified.
- **Why it matters on THIS tablet**: exported-for-emulator is a release surface on a sideloaded launcher with broad adb-granted powers; worth an explicit decision rather than an accident. No perf gain. [Verified in code] / [Reasoned]
- **Proposed change**: do not blindly set `exported=false` if emulator `adb am start` depends on it. Either document the accepted risk in the manifest comment, or gate the whole activity behind the same allow-autorun/debug condition for non-UI entry while preserving Tj's intended route to Setup.
- **Risk**: medium if changed carelessly — could break emulator setup/report collection or Tj's own access path.
- **How to verify**: emulator sections that start Setup via adb; manual Quickstep launch from Control; custom mode still finishes immediately.
- **Already covered?** Manifest comment says exported for emulator; no DQ1 decision on the release surface was found.

## F10. NotificationListener declared but disabled; ReturnReset listener-clear path is dead by design
- **Type**: code quality (dead path / misleading log)
- **Where**: `launcher3/res/values/bools.xml`; `AndroidManifest.xml` (`android:enabled="@bool/notification_dots_enabled"`); `ReturnReset.clearNotifications()` approx. line 339
- **What happens now**: `<bool name="notification_dots_enabled">false</bool>`, so the listener component is disabled by resource and `getInstanceIfConnected()` should normally be null; ReturnReset then logs "notifications NOT cleared: notification access is not enabled for the launcher", and clearing depends on shade/accessibility paths.
- **Why it matters on THIS tablet**: closes the old "NotificationListener grant state unknown" question in code. No gain from removing code except clarity; enabling the bool could change look/behaviour and must not be done as an optimisation. [Verified in code] / [Reasoned]; device grant state still [Needs device].
- **Proposed change**: leave the fallback, but adjust the log/comment to say dots/listener are disabled by design; remove the dead branch only if Tj confirms notification-access clearing is never wanted.
- **Risk**: low for comment/log; medium for removal if some grant path enables the component outside the manifest bool.
- **How to verify**: device/report confirms notification-access state and whether `getInstanceIfConnected()` is ever non-null; emulator return/tidy sections.
- **Already covered?** Partly: prior D9 was "grant state unknown"; code state is now verified, device state is not.

## F11. Two micro items: uncapped `dirtyLogged` map; stray-home sync commit + fresh formatter
- **Type**: RAM / CPU (theoretical)
- **Where**: `TjAccessibilityService.java` — `HashMap<String,Long> dirtyLogged` R4997, put via `RecentsDirty.shouldLog` R5038, never cleared (unlike `launchableCache`, which clears at >64, R7794, and on package change, R8512); `StrayHomeGuard.LAST_KEY` via `Features.setString` + fresh `SimpleDateFormat` per call (R7305).
- **What happens now**: `dirtyLogged` grows by distinct packages seen — bounded in practice to dozens of entries a day. The stray-home timestamp is status-only but written with a synchronous `commit()` and a new formatter on an event path; most other status writes already use `setStringAsync`/`AsyncIfChanged` with comments citing fsync avoidance (R1569, R4322, R7513).
- **Why it matters on THIS tablet**: gain ~nil in both cases; listed only for symmetry with existing caps/async patterns. [Verified in code] / [Reasoned]
- **Proposed change**: cap `dirtyLogged` like `launchableCache`; async-ify the stray-home write and reuse a formatter. Leave calibration/probe commits (R8073, R11356–R11641) alone — user-initiated. No blanket `commit()`→`apply()`.
- **Risk**: low (status line only).
- **How to verify**: stray-home guard still fires/logs; recents-dirty logging unchanged.
- **Already covered?** Commit-site audit yes (N1 list — geometry site done in v0.9.29, these remain); `dirtyLogged` cap no.

## F12. Status only — do not build now: burst `getWindows()`, guest re-hosting, N2, T3
- **Type**: CPU / battery (already covered; recorded so the next reviewer does not re-propose)
- **Where**: `TjAccessibilityService.java` — 21 `getWindows()` code call sites (e.g. R1099, R6184, R6549, R7117, R8685, R9174, R9290, R9480, R9568, R9793, R10020, R10069, R10181, R10573, R11839, R11944, R12001, R12068, R12281, R12367, R12430; unchanged from v0.9.28), no burst snapshot; guests still hosted (F4); `pinStatsClick` still reads `/sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq` per PIN click (R8556, `readKhz` R8566); `ReportState.costLines()` has the `getMemoryStats()` split but no smaps-by-kind.
- **What happens now / why**: several `getWindows()` sites are already guarded fallbacks, so per-burst count is lower than site count; scalar-facts-first passing could cut binder calls per burst toward 1, but size is unknown without a per-burst counter — which is logging Tj has banned — and DL1 already quiets the unlocked case (DP1). Guest re-hosting only matters for L3 hard-off, which waits on the DK1f tablet A/B. N2: `uptimeMillis()` is evaluated before `readKhz()`, so the event-age sample is untouched, the read is tens of microseconds, and moving it to a worker makes the DM1 clock reading later and worse; DQ1 lists it as settled-rejected. T3 smaps: Tj dropped it 2026-12-02 (DG1f, no extra RAM logging). [Verified in code]
- **Proposed change**: none now. Revisit burst caching / guest re-hosting only if L3 hard-off is pursued after DK1f, with a counter Tj explicitly approves; revisit N2 only as a caveat when DM1 conclusions are drawn; revisit T3 only if Tj reverses DG1f.
- **Risk**: building any of these now risks **HIGH RISK** lock/power/patch paths for unmeasured gain.
- **How to verify**: DK1f/DL1 tablet A/B and DM1d PIN-lag report are the gates.
- **Already covered?** Yes — Dec 3 A1/A4, v0.9.28 §4, DP1 verdict, DQ1. I agree with the rejections; my earlier N1/N2/T3 framing is conceded in the Summary.

# Feature ideas
None proposed. Anything new would have to cost no speed, RAM, or battery on this tablet and fit Android 10 Go without Play services; the open items that could change real-world feel are decisions/measurements already tracked (DE1c compile card `speed` vs `speed-profile`, DK1f DL1 tablet A/B, DA1f fresh tablet report, BK1b2 pencil dark colour, D9 notification dots), not features.

# Things I checked and found fine
- Version/build: v0.9.29/code 68 is latest; `main` = release code + 3 doc commits. `targetSdk 28`, `minSdk 29`, `compileSdk 36`; R8/minify+shrink off unless `-Pexp=r8s|r8f` (DE2 switches, never defaults); `config_largeHeap` false; no new libraries (iconloaderlib, dynamicanimation, recyclerview, preference, protobuf-javanano, Kotlin stdlib by plugin — Tj code itself is Java). [Verified in code]
- v0.9.29 delta is DQ1 Q1–Q3 only: cached SharedPreferences handles (RecentsDirty/AppOrigin/AnimationSpeedup), AppOrigin copy-on-add, power-cover `setStringIfChanged` (N1 fixed; **HIGH RISK** area, but if-changed-only with identical stored values, `differs(null,"")` preserves first-empty storage). Not yet tablet-tested — DQ1's own checklist (install over 0.9.28, power cover, Recents clean-up, animations) is the gate. [Needs device]
- DL1 quiet-while-unlocked as designed: connect forces full values and never trusts system-kept info, `quietHold` wakes on screen off/on, USER_PRESENT, mode change, Home/Recents keys; read-back + one repair; bounded retries; `updateKeyFilter` preserves quiet values. Fail-open intact; tablet list-drop still unverified. [Verified in code] / [Needs device]
- Settled items verified still settled, not re-proposed: Konami off by default (v0.9.28), G1/T1 shipped as CI1 (alias-OFF full reload is deliberate residue), G3/G5/G8 shipped, HiddenApps filtering before icon load, `IconCache.keepInMemory` hidden-icon skipping, VpnOff NetworkCallback + deliberate 30 s poll backstop (C4), pencil polish rejections, stock launcher/TouchInteractionService never disabled, event-type narrowing rejected on DE2 measurement (whole service 0.24% + 0.4% of one core scrolling, 0.07% idle).
- Accessibility service hygiene: no WakeLock; `qsMemRun` removed on SCREEN_OFF; pencil `penWatch` self-reposts only while cover shown; receivers and content observers paired (wallpaper/package/close-dialogs, lock, radio, tile, shot); `getRootInActiveWindow` 5 sites, roots recycled; 40 ms leading throttle + 80 ms debounce; menu recheck 1.5 s only while menu open; `EventNoise` gating incl. PIN-key scan skip; per-event pre-filter path read by DQ1 and left alone (idle ~0.03% core — reordering near fast-menu is HIGH RISK for ~nil gain, skip).
- Process death / helper missing: connect re-applies full quiet values and reconciles after gap; fail-open `removeOverlay` on evaluate failure; `ShellHelper` client bounded and fail-soft (abstract socket then loopback, short timeouts, answer caps, no throw); launcher works fully without the helper. Shell helper's 30 s heartbeat + continuous logcat watch remain the only always-on timer when the helper runs — diagnostic by design, diet only after helper-death cause is known and CPU/PSS measured. [Needs device]
- Features prefs: one cached handle per process, live reads, sync commits mostly where durability matters (user switches/restore/fuse/mode), async/if-changed variants elsewhere. No blanket `commit()`→`apply()`.
- `IdleExecutor` single-thread with core timeout; `LockLog` capped/trimmed; `KeepAliveService` default-off/fuse/blocked logic coherent; `AnimationSpeedup` level-triggered (lock/unlock timing HIGH RISK if touched — leave).
- Wallpaper picker: own process, exported false, no My-photos tile; stock-ish picker-open costs only (gate coverage is F1). Permissions broad but explained by adb-grant/helper/lock/tile/VPN/wallpaper functions; no `RECEIVE_BOOT_COMPLETED`; loopback-only INTERNET.
- Tests: 97 JVM test files, strong pure-rules coverage; emulator is x86 API 29, so perf/PSS claims still need the tablet. Lint non-gating by decision.
- Repo hygiene note (not a product finding): sideload signing passwords are hardcoded in `app/build.gradle.kts` when the keystore exists — value not quoted here. [Verified in code]

# Files I read
Repo at `main` `14e52022563d8c108571d4c24047df1bf770847e`, read as text only; nothing cloned, built, executed, or changed. `eleven/`, `phoneguide/`, `testnotifier/` ignored completely.

Read in full or substantially: `HANDOFF.md`, `BRIEF.md`, `CLAUDE.md`, `TASKS.md` (DA1, DE1, DF1, DG1, DP1, DQ1 in depth), `research/DQ1_AUDIT_2026-12-11.md`, `research/A11Y_COST_2026-12-03.md`, `BUILDLOG.md`, `launcher3/PATCHES.md`, `wallpaperpicker/PATCHES.md`, `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `launcher3/res/values/bools.xml`, `launcher3/res/values/config.xml`, `launcher3/go/res/values/override.xml`, `tools/gate.sh`, `tools/gate-map.txt`, `.github/workflows/emulator.yml` (most), test directory listing.
Tj code: `TjAccessibilityService.java` (targeted, hot/teardown paths), `TjApplication`, `RouterActivity`, `Features`, `SettingsSpoof`, `HiddenApps`, `ReportState` (partial), `ShellHelper` (most), `ShellServer` (most), `Mode`, `TjHooks` (partial), `HomeProfile`, `Unified`, `ReturnReset` (partial), `LockLog`, `IdleExecutor`, `KeepAliveService`, `EntranceWatcher`, `VpnOff`, `AnimationSpeedup`, `CrashGuard`, `ProcessLife`, `SetupActivity` (first half).
Launcher3/wallpaperpicker spot checks: `LoaderTask` (partial), `AllAppsList`, `IconCache`, `IconCacheUpdateHandler`, `WallpaperPickerActivity` (partial).
Local: previous audit `~/workspace/launcher-v0.9.28-audit/LAUNCHER_V0.9.28_REMAINING_WINS_FOR_CLAUDE_CODE.md`.

Not read / gaps: GitHub HTTP 429 blocked direct reads of `research/PERF_AUDIT_2026-11-13.md`, the three `CG1B_*_2026-11-17.md`, `CW1_FINDINGS_2026-11-22.md`, `DA1_PERF_PROBE_2026-11-27.md` (their content above is from TASKS/DQ1/DP1/BRIEF summaries, tagged as such), and re-reads of `Features.java`, `QuietRules.java`, `VpnOff.java`, `ReportState.java` at current main in the accessibility slice. The v0.9.28...v0.9.29 compare page did not render its file list, so the diff is reconstructed from the commit list + DQ1/BUILDLOG records. Large Tj files not deep-read: `ControlActivity`, `StockForceStop`, `HomePatchRules`, `BatterySaverGuard` internals, `LockQuiet`, `StockLauncher`, `UsageGap`, `ProfileSession`, `AppVisibility`, `HelperLife`, and tails of `ReportState`/`ShellHelper`/`TjHooks`/`emulator.yml`. No tablet measurements were available; every device-side claim is tagged [Needs device].
