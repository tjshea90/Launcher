# DB2a: what the launcher does WITHOUT the adb helper (audit, 2026-11-28)

Tj, 2026-11-28 19:03 UTC: "I don't have the helper. Make the launcher work with as many features as possible without the adb helper. Use Android accessibility and whatever else is needed ... lightweight, fast, efficient ... the return to custom launcher app and quick settings tile should close all apps that are unnecessary and do everything else this button already does as quick as possible."

Method: every `ShellHelper.` call site in `app/src/main` (grep, 2026-11-28), read in context. "Helper" = the adb shell loopback server (`ShellServer`, started once per boot over adb). It runs as the **shell uid**: it can `am force-stop`, remove tasks by id, run `dumpsys` on any service, read `ps`, `screencap`, `getevent`, `pm grant`. An app uid can none of that.

## Facts that decide the design

| Fact | Source | Status |
| :- | :- | :- |
| Tj's tablet holds WRITE_SECURE_SETTINGS and DUMP (one-time adb grants, they survive reboots); PACKAGE_USAGE_STATS is NOT granted | `research/tablet/2026-11-10-2/tablet-report.txt` line 607-614 | PROVEN on the tablet (v0.9.1 report; nothing newer exists) |
| A plain foreground service survives a Recents swipe unless its manifest says `stopWithTask="true"` | emulator section `td` D1 vs D2 (DB1) | PROVEN on the CI emulator |
| `killBackgroundProcesses` (permission already held) ends only processes at or below the background level, never a process that holds a foreground service | Android source; `td` D1 | PROVEN (D1) |
| The accessibility service already drives Settings > App info > Force stop + OK behind a cover for ONE package (`StockForceStop`, CT1/SR2): 14 s cap, slow-tablet waits, leave and cover handling | `StockForceStop.java`, `TjAccessibilityService.sf*` | PROVEN on the CI emulator (`sf*` sections), proven on a tablet: not yet |
| Every foreground service must show a notification (Android 10), and "Clear all" cannot remove it | Android rule | ONLY REASONED for the tablet |
| The accessibility service already hears every notification posting (package only): `NotifSightings`, a ring buffer of the last 40 | `NotifSightings.java` | PROVEN (BH1 sections) |
| An app uid is refused some `dumpsys` services by SELinux ("Can't find service: meminfo"), but the app already runs `dumpsys package` itself (`DexoptWatch`) and `dumpsys batterystats` (`SsBatteryStats`) | `QsMemory` comment (runs 621-623), `DexoptWatch`, `SsBatteryStats` | `activity` / `notification` from an app uid: NOT KNOWN, probe `nh` (DB2b) measures it |

## Call sites, one by one

| # | Place | What it needs the helper for | Without the helper today | Helper-free way (DB2) |
| :- | :- | :- | :- | :- |
| 1 | `ReturnReset.run` (tile, drawer icon, double Home) | invisible clean-up: `am force-stop`, remove tasks, task / notification / process lists | `killBackgroundProcesses` for every launchable app + accessibility Clear-all of the shade and Recents behind a cover (DB1: complete clear). **A foreground service (Kestrel's hold), its notification and its process stay** | **DB2b:** tidy return reads what is still open / notifying / running without the shell, then Force stops exactly those apps through Settings App info behind the cover, one after another, bounded |
| 2 | `ReturnReset.cleanAtLock` | the same at LOCK, so the unlock has nothing to do | not done at lock; the unlock-time clean-up runs instead | none worth building: Settings cannot be driven while the screen is off. Cheap part (kill background processes at lock) is **DB2c candidate**, no UI |
| 3 | `ReturnReset.pocketCleanAtLock` | force-stop notifying apps at lock (lock screen shows none) | nothing | notification list from `NotifSightings`; stop = the same as 2: not at lock, at the next return |
| 4 | `RecentsSweep.requestAsync/sweepNow` (hidden-app sweep) | remove Recents tasks by id | `RecentsFilter` (AP1): accessibility closes a hidden app's card on screen | already helper-free; nothing to add |
| 5 | `TaskOrigin.sessionStart/finish` | start-of-session task snapshot, task ids | package-based clean-up (AppOrigin tracking) | already falls back; the tidy return does not need it |
| 6 | `QsMemory` | reads the stock launcher's size (`dumpsys meminfo`, refused for an app uid) | status line "needs the helper" | already helper-free in effect: `StockForceStop` debt counter (CT1) |
| 7 | `StockRefresh` (SR1) | restart the stock launcher when it is big | `StockForceStop` (CT1/SR2): Settings Force stop behind a cover | already helper-free; DB2b generalizes its driver to many packages |
| 8 | `SsPagesAccessibility.setSystem` | write a `Settings.System` key | tries `Settings.System.putString` first (WRITE_SETTINGS / secure grant), helper only as fallback | already first helper-free |
| 9 | `TjAccessibilityService` calibration (`CAL_SHOT`, `MKDIR_PUBLISH`) | `screencap` of the lock screen to measure the patch | message "start the adb helper", no calibration | not possible on Android 10 without a shell (`takeScreenshot` is API 30; MediaProjection needs a consent dialog and a service). Keep as is; the measured defaults hold |
| 10 | `SetupActivity` (17 calls) | one-time `pm grant` jobs, `A11YON`, compile, side-key test, report publish | the page explains; grey buttons; 2 / 2b (report) work | the grants Tj already has persist. **DB2c:** `A11YON` can be done by the app itself (it holds WRITE_SECURE_SETTINGS); USAGE_STATS has the Settings "Usage access" fallback |
| 11 | `TabletReport` | task / notification lists, probe, shots, apks | partial report with "helper not running" | report adds the new helper-free reading (what the tidy saw) so the next report is useful |
| 12 | `ControlActivity` | notes and switches only | text says "needs the helper" | wording: say what works without it (DB2c) |
| 13 | `StockForceStop` line 467 | `ShellHelper.running()` as one input to a blocker | n/a | stays |

## Findings

1. Most features already have a helper-free path (rows 4-8). The one big gap Tj named is the **return**: without the helper a foreground service, its notification and its process survive.
2. Nothing in the shell is needed for the CLOSING itself: Settings > App info > Force stop is what Tj would do by hand and is what `StockForceStop` already does for the stock launcher. The helper was only a faster way.
3. What is missing without the helper is the **list** (which apps still hold something). Candidates, in order of cost: (a) `dumpsys activity services|processes` run by the app itself (needs DUMP, which the tablet has; whether SELinux lets an app uid do it is measured by `nh`); (b) the notification postings the accessibility service already hears (`NotifSightings`); (c) reading the shade's leftover rows after Clear all (needs the shade open: one more visit).
4. Cost control: a Force stop through Settings is about 1.5-3 s per app on this tablet (visible only as the black cover). So the stop list must be exact (only apps that STILL hold something after the Recents clear and the background kill), capped (a few apps), and the return itself must not wait: the home appears first, the cover stays only as long as the drive runs.
5. Nothing new may run while idle: every part above runs only at a tile / icon return.

## Decisions (made here, Tj delegated them: "whatever else is needed")

- No new always-on service, receiver, observer or poll (DB2d).
- Detection order, first that answers wins: in-app `dumpsys activity services` (exact foreground-service holders) -> notification sightings since the last tidy. Not both for the same decision: no extra cost.
- The Force stop driver becomes a queue of packages (generalized `StockForceStop` drive), same cover, same safety rules (plain screen, custom mode, automation not paused), the cap per run grows by a per-app budget but never past a total.
- Switch `tidy_return` stays the one switch (release ON, debug OFF).
- Every rule is a pure function with a JVM test (the repo's pattern); the emulator proves the whole path with NO helper (extend `td`).

## PROBE RESULT (emulator section `nh`, run 817 id 46180340517, green, 8 s): what an APP uid can read

Run as the app's own uid and SELinux domain (`adb shell run-as com.tj.launcher /system/bin/dumpsys ...`), DUMP granted, PACKAGE_USAGE_STATS revoked (= Tj's tablet in the 2026-11-10 report):

| Read | DUMP only | DUMP + PACKAGE_USAGE_STATS |
| :- | :- | :- |
| `dumpsys activity services/processes/recents` | **DENIED** ("Permission Denial: can't dump ActivityManager ... due to missing android.permission.") | works (services of the test app: 13 lines) |
| `dumpsys notification --noredact` | **DENIED** ("can't dump NotificationService") | works: 590 lines, 63 KB, 27 ms, 1 record of the test app |
| `dumpsys meminfo` | refused ("Can't find service: meminfo": SELinux) | same |
| `ps -A` as the app | 4 lines = own processes only (hidepid) | same |

PROVEN: without the extra permission an app cannot read the lists, with it (one-time `pm grant ... PACKAGE_USAGE_STATS`, the same kind of grant as DUMP) the app reads them itself in about 25 ms each. Settings > Usage access only sets the app op, not this permission (Android's dump check is a literal permission check): ONLY REASONED, not measured here.
Also on record (TASKS line 122, STEP 17, LESSONS): no notification listener on a Go device (the system refuses managed services on low-RAM devices), `killBackgroundProcesses` did not close his apps on the tablet.

Consequence for the design:
1. **The default reader must need no grant at all**: accessibility only (the notification postings the service hears, plus what the shade shows).
2. The dumpsys reader is an OPTIONAL exact accelerator when both grants exist; not built first.
