---
reviewer: Gemini
date: 2026-12-11
repo: https://github.com/tjshea90/launcher
version: v0.9.31 (versionCode 70)
repo_commit: 3da173ce715ee295f1d09340b23201ed2db434b7
repo_access: full
target_hardware: Unrooted 32-bit Android 10 Go tablet (MediaTek MT8168B, 2 GB RAM, 128 MB heap class, no GMS)
---

# Summary

`v0.9.31` cleanly landed the `DS1` fixes (`ShellHelper.ask` port scan, async status writes in `BatterySaverGuard` and `RecentsFilter`, `MotionDetector` empty-peaks guard, `HiddenApps` single commit, `CrashGuard` single commit, `lint-newapi.sh`, and the tag-SHA release guard). Across the current `v0.9.31` tree, **6 verified findings** remain worth acting on:

1. **F1 (P1):** `PickerGuard.onEvent` runs `refreshPackage` synchronously on the accessibility/launcher main thread on the first event after connect and every 10 minutes thereafter—even in Quickstep, on the lock screen, or with `hide_my_photos` off—performing multiple `PackageManager` IPCs and loading two foreign APKs' `AssetManager`/`Resources` tables into the 128 MB heap.
2. **F2 (P2):** `StockForceStop.consider` evaluates `ShellHelper.running()` unconditionally as a method argument before checking cheap local blockers (`debt < minDebt`, `!stockSeen`, cooldown, switch off). Combined with `v0.9.31`'s full 5-port TCP scan in `ShellHelper.ask` and `StockRefresh`'s parallel probe, every Quickstep return fires 12 failed socket connects when the helper is absent.
3. **F3 (P2):** `ProfileSession.returnToCustom` and `goToQuickstep` still perform synchronous `Features.setString` (`commit()` + `fsync`) on the main thread for the diagnostic `FailsafeKeys.LAST_KEY` string immediately before `startActivity` (same class of write converted to `setStringAsync` in `DS1 L-06`).
4. **F4 (P2):** The new `tools/lint-newapi.sh` release gate exits `0` when the XML report is missing or empty (`app/build.gradle.kts` does not explicitly set `xmlReport = true`), and `.github/workflows/android.yml` only lints `:app`, leaving `:eleven` (`minSdk 28`) and `:phoneguide` (`minSdk 21`) unchecked for `NewApi`.
5. **F5 (P3):** `PatchShot.save` ignores `Bitmap.compress()`'s boolean return value, does not check `tmp.length() <= 0`, and leaks `.tmp` on failure—unlike `HomeShot.save` and `HomeCurtain.writePng`.
6. **F6 (P3):** Two minor concurrency/waste cleanups: `ShellServer.removeTask` initializes non-volatile `atmService`/`atmFailedOnce` without `synchronized` on the `RMTASKS` path, and `ReturnReset.run` spawns the `tj-tidy-labels` thread (loading labels for all installed apps) even when `TjAccessibilityService.get() == null`.

---

# Findings

## F1: `PickerGuard.onEvent` stalls the main thread and loads foreign APK resources every 10 minutes regardless of mode, lock state, or switch
- **Priority:** P1 | **Confidence:** High
- **Area:** Main-thread latency & 128 MB heap pressure (`TjAccessibilityService` / `PickerGuard` / `WallpaperPickerChoice`)
- **Current code:**
  - `app/src/main/java/com/tj/launcher/TjAccessibilityService.java:81`
  - `app/src/main/java/com/tj/launcher/PickerGuard.java:38, 45, 90-99, 123-137, 140-158`
  - `app/src/main/java/com/tj/launcher/WallpaperPickerChoice.java:100-110, 113-136`
- **Evidence [CODE]:**
  - `TjAccessibilityService.java:81` invokes `picker().onEvent(event);` on **every** non-notification accessibility event, before `EventNoise.isNoise(...)` (`line 85`).
  - `PickerGuard.java:45` initializes `pkgAt = -PKG_TTL_MS` (`PKG_TTL_MS = 10 * 60_000`, `line 38`).
  - `PickerGuard.java:90-99` runs:
    ```java
    long now = android.os.SystemClock.uptimeMillis();
    if (now - pkgAt > PKG_TTL_MS) refreshPackage(now);
    if (pickerPkg.isEmpty()) return;
    if (!pickerPkg.contentEquals(pkg)) { ... return; }
    if (!wanted(Mode.isCustom(svc), Features.get(svc, KEY, true), keyguardLocked(), CrashGuard.automationOff(svc))) { ... return; }
    ```
    Notice `refreshPackage(now)` executes **before** checking `wanted(...)` or whether `pkg` matches.
  - `PickerGuard.java:123-137` (`refreshPackage`) synchronously calls:
    1. `WallpaperPickerChoice.resolve(svc)` (`WallpaperPickerChoice.java:113-136`), which executes `pm.queryIntentActivities(new Intent(Intent.ACTION_SET_WALLPAPER), MATCH_DEFAULT_ONLY)` **and** `stockHint(c)` (`lines 100-110`), which calls `c.getPackageManager().getResourcesForApplication(stock.getPackageName())` (loading the stock launcher APK's `AssetManager`/`Resources`).
    2. `if (pickerComp != null) color = themeBackground(svc, pickerComp);` (`PickerGuard.java:136`), which calls `pm.getActivityInfo(picker, 0)`, `c.createPackageContext(picker.getPackageName(), CONTEXT_IGNORE_SECURITY).createConfigurationContext(...)`, `new ContextThemeWrapper(pc, theme).getTheme()`, `th.resolveAttribute(...)`, and `pc.getResources().getDrawable(...)` (`lines 140-158`).
  - `color` is only ever used inside `show(Rect r)` when the wallpaper picker actually opens.
- **Impact on MT8168B / 2 GB RAM:**
  - On the very first accessibility event after service connect (often wake/PIN pad or an unrelated app) and every 10 minutes forever—even in Quickstep, on the lock screen, or with `hide_my_photos` switched OFF—the shared launcher/accessibility main thread stalls performing multiple `PackageManager` IPCs and inflating two foreign APKs' resource tables (`com.android.launcher3` and the wallpaper picker) into the 128 MB process heap.
- **Proposed change:**
  1. Check `Mode.isCustom(svc) && Features.get(svc, KEY, true)` (and `!CrashGuard.automationOff(svc)`) **before** calling `refreshPackage(now)` when `cover == null` (if `cover != null`, keep the `remove(...)` path active so an existing cover is always torn down cleanly).
  2. Remove `if (pickerComp != null) color = themeBackground(svc, pickerComp);` from `refreshPackage(now)`. Track a `private boolean colorLoaded = false;` (reset to `false` when `pickerComp` changes or on `onConfigurationChanged` / night-mode change) and compute `themeBackground(svc, pickerComp)` lazily **only** when `pickerPkg.contentEquals(pkg)` actually matches (right before creating `cover`).
  3. Optionally resolve `WallpaperPickerChoice.resolve(svc)` on a background thread (or at least keep `refreshPackage` gated to `TYPE_WINDOW_STATE_CHANGED` when `pickerPkg.isEmpty()` or expired) so `TYPE_WINDOW_CONTENT_CHANGED` bursts never trigger it.
- **Cost & risk:** Low. A small guard change in `PickerGuard.java`; preserves identical cover behavior when the wallpaper picker opens in custom mode while eliminating all periodic main-thread `PackageManager` + foreign `AssetManager` work during normal use.
- **Verification:**
  - Unit test: verify `PickerGuard` does not resolve the picker or load theme resources when `Mode` is Quickstep or `hide_my_photos` is `false`.
  - Device test: open Wallpaper picker from custom launcher -> confirm `"My photos"` tile is still covered with the matching theme background color, and cover removes cleanly when leaving the picker or locking the screen.

---

## F2: `StockForceStop.consider` unconditionally runs `ShellHelper.running()` (6 socket connects) before checking cheap local blockers
- **Priority:** P2 | **Confidence:** High
- **Area:** Post-Quickstep background churn (`StockForceStop` / `ShellHelper`)
- **Current code:**
  - `app/src/main/java/com/tj/launcher/StockForceStop.java:471-477`
  - `app/src/main/java/com/tj/launcher/ShellHelper.java:43-59, 141-146`
  - `app/src/main/java/com/tj/launcher/StockRefresh.java:101-109`
- **Evidence [CODE]:**
  - `StockForceStop.java:472-473`:
    ```java
    String block = svc == null ? "the accessibility service is not running" : blocker(switchOn(app), Features.getInt(app, FAILS_KEY, 0), ShellHelper.running(), debt, minDebt,
            Mode.isCustom(app), TjHooks.launcherInFront(), screenOnUnlocked(app), CrashGuard.automationOff(app), Features.getLong(app, LAST_AT_KEY, 0L), now, cooldown, unified, stockSeen(app));
    ```
  - Because Java evaluates all arguments before entering `blocker(...)`, `ShellHelper.running()` executes on **every** `consider(...)` call (45 s after every Quickstep return, when `svc != null`) **even when `debt < minDebt`, `!stockSeen(app)`, `!switchOn(app)`, `fails >= MAX_FAILS`, or within the 4-hour cooldown**.
  - In `v0.9.31` (`DS1 L-03`), `ShellHelper.ask` (`ShellHelper.java:43-58`) intentionally removed `break` on `ConnectException` so it scans all 5 TCP ports (`47631..47635`) after the SELinux-denied abstract Unix socket attempt. That means each `ShellHelper.running()` call when the helper is not running performs **1 failed Unix socket connect + 5 failed TCP loopback connects** and logs `"shell helper not reachable: ..."` (`ShellHelper.java:144`).
  - `StockRefresh.afterQuickstepSession` (`StockRefresh.java:101-109`) also calls `ShellHelper.running()` 45 s after the same Quickstep return. Together, every Quickstep return without the helper fires **12 failed socket connects** across two worker threads even when `StockForceStop` has `debt == 0` or `stockSeen == false`.
- **Proposed change:**
  - In `StockForceStop.consider`, evaluate all cheap local blockers first—e.g. call `blocker(..., /*helperRunning=*/ false, ...)` first; only if that returns `""` (meaning every local condition is satisfied and a force-stop would actually start), call `ShellHelper.running()` and, if true, treat it as blocked (`"the shell helper runs: its exact reading decides"`, preserving the exact `keepsLastResult` status behavior).
  - Keep `blocker(...)` itself pure and unchanged so existing unit tests stay intact.
- **Cost & risk:** Negligible. Only changes evaluation order in `consider()` so `ShellHelper.running()` is lazy; when all other conditions pass, the exact same `blocker()` reason string is produced.
- **Verification:**
  - Run `./gradlew :app:testDebugUnitTest` (existing `StockForceStop` tests).
  - On device without the shell helper: return from Quickstep with `debt < minDebt` -> verify logcat no longer emits `TjReset: shell helper not reachable` from `StockForceStop`.

---

## F3: Synchronous main-thread `Features.setString` (`commit()`) on launcher switch & boot hot paths
- **Priority:** P2 | **Confidence:** High
- **Area:** Main-thread I/O / switch latency (`ProfileSession` / `TjAccessibilityService`)
- **Current code:**
  - `app/src/main/java/com/tj/launcher/ProfileSession.java:121, 141, 153`
  - `app/src/main/java/com/tj/launcher/TjAccessibilityService.java:3792`
- **Evidence [CODE]:**
  - `ProfileSession.returnToCustom` (`ProfileSession.java:141`) and `ProfileSession.goToQuickstep` (`ProfileSession.java:153`) both call:
    ```java
    Features.setString(app, FailsafeKeys.LAST_KEY, ...);
    app.startActivity(...);
    ```
    `Features.setString` (`Features.java:30`) calls `SharedPreferences.Editor.commit()`, which synchronously writes and `fsync`s `tj_features.xml` on the calling thread—the main thread—directly before launching the target home activity.
  - `FailsafeKeys.LAST_KEY` is a purely diagnostic/display string (read in Launcher Control / tablet report), identical in durability requirement to `BatterySaverPolicy.LAST_KEY` and `RecentsFilter.STATUS_KEY` which `v0.9.31` converted to `Features.setStringAsync` under `DS1 L-06`.
  - Similarly, `ProfileSession.checkBoot` (`ProfileSession.java:121`, called on the Home hot path in `RouterActivity.route`) writes `PREARM_REPORT_KEY` with synchronous `Features.setString`, and `TjAccessibilityService.probeFlush` (`line 3792`, called from `onAccessibilityEvent` during a probe) writes `PROBE_REPORT_KEY` with synchronous `Features.setString`.
  - (By contrast, `Mode.set(...)` on lines 119, 140, 152 and `CrashGuard` rollback flags intentionally remain synchronous `commit()`, respecting `DS1`.)
- **Proposed change:**
  - Change `Features.setString` -> `Features.setStringAsync` at `ProfileSession.java:121, 141, 153` and `TjAccessibilityService.java:3792`.
- **Cost & risk:** Negligible. Removes a synchronous `fsync` from every Custom <-> Quickstep transition on slow eMMC flash without affecting `Mode` or `CrashGuard` crash-durability guarantees.
- **Verification:**
  - Unit tests pass; confirm `FailsafeKeys.LAST_KEY` still updates in Launcher Control immediately after switching modes.

---

## F4: `tools/lint-newapi.sh` fails open when the XML report is missing, and CI skips `NewApi` lint on `:eleven` and `:phoneguide`
- **Priority:** P2 | **Confidence:** High
- **Area:** Release CI safety gate (`.github/workflows/android.yml`, `tools/lint-newapi.sh`, `app/build.gradle.kts`)
- **Current code:**
  - `tools/lint-newapi.sh:4, 7`
  - `tools/test_lint_newapi.sh:15`
  - `app/build.gradle.kts:106-114`
  - `.github/workflows/android.yml:112-123`
  - `eleven/build.gradle.kts:15-19` (`compileSdk = 36`, `minSdk = 28`, no desugaring)
  - `phoneguide/build.gradle.kts:9-12` (`compileSdk = 36`, `minSdk = 21`, no desugaring)
- **Evidence [CODE]:**
  - `tools/lint-newapi.sh:7`:
    ```bash
    if [ ! -s "$R" ]; then echo "::warning::lint report $R not found: the NewApi check could not run"; exit 0; fi
    ```
    In GitHub Actions, `::warning::` with `exit 0` marks the step **green** and allows `Build the release APK` and release publication to proceed even if the lint XML report was never generated or moved by an AGP upgrade. `app/build.gradle.kts:106-114` does not explicitly set `xmlReport = true` inside `lint { ... }`.
  - `.github/workflows/android.yml:114-123` runs `:app:lintDebug` and `lint-newapi.sh` **only** for `:app`, even though line 123 builds and publishes `:eleven:assembleRelease` (`minSdk = 28`) and `:phoneguide:assembleRelease` (`minSdk = 21`), both compiled against `compileSdk = 36` without desugaring.
- **Proposed change:**
  1. Explicitly set `xmlReport = true` in `app/build.gradle.kts` `lint { ... }` (and in `:eleven` / `:phoneguide` if linted).
  2. Change `tools/lint-newapi.sh:7` from `::warning:: ... exit 0` to `::error:: ... exit 1` so a missing/empty lint report fails closed, and update `tools/test_lint_newapi.sh:15` to expect exit code `1`.
  3. Extend `.github/workflows/android.yml:114-119` to also run `:eleven:lintDebug :phoneguide:lintDebug` and pass their `lint-results-debug.xml` reports through `tools/lint-newapi.sh`.
- **Cost & risk:** Low. Adds a few seconds to CI lint; prevents a silent `NoSuchMethodError` on Android 9/10 in `:app`, `:eleven`, or `:phoneguide` if an AGP update changes default report paths or a new API call slips into the helper APKs.
- **Verification:**
  - Run `bash tools/test_lint_newapi.sh` and `./gradlew :app:lintDebug :eleven:lintDebug :phoneguide:lintDebug` followed by `bash tools/lint-newapi.sh` on all three XML reports.

---

## F5: `PatchShot.save` ignores `Bitmap.compress()` failure and can leave corrupt 0-byte files or orphan `.tmp` files
- **Priority:** P3 | **Confidence:** High
- **Area:** Storage reliability (`PatchShot`)
- **Current code:** `app/src/main/java/com/tj/launcher/PatchShot.java:147-156` (compare with `HomeShot.java:36-38` and `HomeCurtain.java:41-45`)
- **Evidence [CODE]:**
  - `PatchShot.java:149-154`:
    ```java
    File f = file(c, rot), tmp = new File(f.getPath() + ".tmp");
    FileOutputStream o = new FileOutputStream(tmp);
    try { crop.compress(Bitmap.CompressFormat.PNG, 100, o); } finally { o.close(); }
    if (!tmp.renameTo(f)) return false;
    Features.setString(c, metaKey(rot), signature + "#" + left + "#" + top);
    return true;
    ```
  - Unlike `HomeShot.save` (`HomeShot.java:36-38`) and `HomeCurtain.writePng` (`HomeCurtain.java:41-45`), `PatchShot.save` does not capture `boolean written = crop.compress(...)`, does not verify `written && tmp.length() > 0`, and never calls `tmp.delete()` when compress, rename, or stream write fails.
  - If `compress()` returns `false` (e.g. recycled bitmap, native encoder OOM, or full storage), `tmp.renameTo(f)` overwrites the previous valid patch PNG with an empty/truncated file and updates `metaKey(rot)`. Subsequent `PatchShot.has()` returns `true` while `PatchShot.load()` returns `null`.
- **Proposed change:**
  - Mirror `HomeShot.save` / `HomeCurtain.writePng`:
    ```java
    File f = file(c, rot), tmp = new File(f.getPath() + ".tmp");
    try {
        boolean written;
        FileOutputStream o = new FileOutputStream(tmp);
        try { written = crop.compress(Bitmap.CompressFormat.PNG, 100, o); } finally { o.close(); }
        if (!written || tmp.length() <= 0 || !tmp.renameTo(f)) { tmp.delete(); return false; }
        Features.setString(c, metaKey(rot), signature + "#" + left + "#" + top);
        return true;
    } catch (Throwable t) { tmp.delete(); Log.e(TAG, "saving the patch shot failed", t); return false; }
    ```
- **Cost & risk:** Negligible; brings `PatchShot.save` to parity with `HomeShot.save` and `HomeCurtain.writePng`.
- **Verification:**
  - Unit/Robolectric test or code inspection confirming `save` returns `false`, removes `.tmp`, and leaves `metaKey` unchanged if `compress` returns `false`.

---

## F6: Minor concurrency & wasted-thread cleanups (`ShellServer.removeTask` and `ReturnReset.run`)
- **Priority:** P3 | **Confidence:** High
- **Area:** Thread safety & startup waste (`ShellServer`, `ReturnReset`)
- **Current code:**
  - `app/src/main/java/com/tj/launcher/ShellServer.java:181, 247-257, 272-288`
  - `app/src/main/java/com/tj/launcher/ReturnReset.java:218-231`
- **Evidence [CODE]:**
  1. **`ShellServer.java:247-288`**: `atmService` and `atmFailedOnce` are non-volatile static fields lazily initialized inside `removeTask(int id)`. `removeRecentTasks(List<String>)` is `synchronized` (`line 251`), but `handle()` on the `RMTASKS` command (`line 181`) calls `removeTask(tid)` directly without synchronization. Because `ShellServer` handles each TCP/Unix client connection on its own thread, a concurrent `RMTASKS` and `FORCESTOP` can race on `atmService` / `atmFailedOnce`.
  2. **`ReturnReset.java:218-231`**: When `tidy == true` and `TjAccessibilityService.get() == null`, line 222 unconditionally spawns the `tj-tidy-labels` thread (`installedLabels(app)` -> `pm.getInstalledApplications(0)` + `ai.loadLabel(pm)` for every user app), even though `svc == null` at line 229 guarantees `labelsTask` is never read. At the same time, line 218 (`if (!tidy) NotifSightings.takeSince(app);`) skips clearing `since` when `tidy == true && svc == null`.
- **Proposed change:**
  1. Mark `ShellServer.removeTask(int id)` as `private static synchronized boolean removeTask(int id)` (matching `viaBinder` at `ShellServer.java:312`).
  2. In `ReturnReset.run`, fetch `TjAccessibilityService svc = TjAccessibilityService.get();` before line 218; only spawn `labelsTask` when `tidy && svc != null`, and call `NotifSightings.takeSince(app)` when `!(tidy && svc != null)` so stale sightings are still cleared when accessibility is off.
- **Cost & risk:** Negligible; eliminates a latent data race in `ShellServer` and avoids an unnecessary full-device `PackageManager` label scan when accessibility is disabled.
- **Verification:**
  - Existing unit tests (`./gradlew testDebugUnitTest`) + `bash tools/gate.sh`.

---

# Verified Clean & Prior Verdicts Respected

To avoid duplicate work for Claude Code, the following areas were inspected directly on `3da173ce715ee295f1d09340b23201ed2db434b7` and verified clean (or intentionally skipped per `research/DS1_VERDICT_2026-12-11.md` and prior `DR1`/`HLP2`/`HLP3` decisions):

- **Confirmed fixed in `v0.9.31`:** `ShellHelper.ask` multi-port scan; `BatterySaverGuard.check`/`healIfSwallowed` and `RecentsFilter.look` async status writes; nested thread removal in `BatterySaverGuard.onSettingChanged`; `MotionDetector.evaluate` empty-peaks guard; `HiddenApps.setShownAll` single commit; `AppOrigin.markCustom`; `ControlActivity` single `LockLog.tail`; `CrashGuard.record`/`clearIfNewer` single commits; `startPatchWatch` guarded `wallpaperReceiver`; `tools/gate.sh` root Gradle & `testnotifier` coverage; `.github/workflows/android.yml` tag-SHA check.
- **Inspected and verified clean:** `NotifSightings.LAST_LOGGED` (synchronized + capped at 60); `EntranceWatcher` (intentional process-lifetime singleton); `TjAccessibilityService` `lockReceiver` and `radioReceiver` (both boolean-guarded and unregistered in `onUnbind` and `onDestroy`); `SsPagesSound` (`ss-sound-io` and `ss-sound-audio` `HandlerThread`s both call `quitSafely()` in `stop()`).
- **Prior rejections respected (not resubmitted):** `AccessibilityNodeInfo.recycle()` suggestions, `RGB_565` patch bitmaps, splitting `TjAccessibilityService`, unix-socket-first for `listTasks`/`notifPackages`/`runningPackages`, `recentsDump`/`lookupUid` FD-leak nitpicks, and changing crash/rollback `commit()` calls to `apply()`.
