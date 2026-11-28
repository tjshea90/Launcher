# DB1: "Back to custom" must tidy up (2026-11-28)

Tj, 2026-11-28 15:48 UTC (verbatim in TASKS.md DB1): the tile / the drawer icon "Back to custom" ("the lockdown") must close and END the
processes of all unnecessary apps and leave NO notification; he saw a Kestrel notification in the custom launcher after pressing it.

## 1. Evidence (Phase 1 of systematic-debugging; PROVEN = read in source, NOT seen on the tablet yet)

**The notification is Kestrel's own hold.** Source: repo `tjshea90/Browser`, branch `claude/bold-knuth-nn3ywo` (alpha117; the default branch is
stale, alpha40), file `geckoapp/src/main/kotlin/app/kestrel/browser/KeepReadyService.kt` + `BrowserActivity.kt` (`keepReadyOnLeave`) + core `KeepReady.kt`.
Package on the tablet: `app.kestrel.browser.gecko` (Tj's diagnostics in `tjshea90/Kestrel-Private`, newest `diag/2026-11-28/075626-*.json`).
- A foreground service, started in `BrowserActivity.onStop()` (the app is "left") unless the activity is finishing; DEFAULT ON, 1 hour
  (`KeepReady.DEFAULT = HOUR`). Purpose: keep the Gecko process out of Android's "cached" class so the memory killer takes others first.
- Notification: title "Kestrel is keeping your page ready", text "For up to 1 hour. Tap to open.", channel "Keeping the page ready"
  IMPORTANCE_MIN (silent, NO status-bar icon, only in the shade list), ongoing (the shade's "Clear all" cannot remove it), VISIBILITY_SECRET, action "Let go".
- It ends: when the app is back in front, after the time, by "Let go", and (Kestrel's own claim, WRONG, see section 5) when its TASK is removed: Kestrel's manifest says "stopWithTask is left at its default, true", but Android's default is **false**.
- Also in Kestrel: `DownloadService` (foreground dataSync notification while downloading, `START_STICKY`), `UpdateNotifier` (HIGH importance "update ready").
  (An old TASKS note called "Kestrel G" "his VPN app": it is the Gecko browser, 118 MB.)

**Why our return can leave it (all from our code):**
1. `ProfileSession.returnToCustom` starts the custom HOME first, THEN `ReturnReset.run`. A foreground Kestrel is stopped by the home start, its `onStop` starts the hold
   a few hundred ms later. Anything that looked at the system earlier, or that does not force-stop / remove Kestrel, misses it.
2. Stop list is ORIGIN-based (`ReturnReset.invisibleTargets` = `AppOrigin.pending`, or every launchable non-custom app before the first tracking;
   `TaskOrigin.plan` spares an app that also has a custom-account task unless it has a notification, and in the clean-start `finish(complete)` branch it does NOT pass `notified`).
   Only the Pocket path (`pocketStop`) adds "has a Recents card" + "has a notification" - and only with the Pocket switch ON (default OFF).
3. No adb helper (the last tablet report in the repo, 2026-11-10: "shell helper was NOT running"): `killApps` = `ActivityManager.killBackgroundProcesses`, which kills only
   processes with adj >= SERVICE_ADJ, never one hosting a foreground service; the shade "Clear all" skips ongoing notifications; the Recents clear is skipped when
   `recentsNeeded` says nothing was used (tracking blind) or the accessibility service is not bound.
4. Nothing ever looks AGAIN after the clean-up (no second look), so a service started by the leave itself stays.

**What is NOT known:** which of 1-4 hit Tj. No tablet report after the event. The fix must hold for all of them and must print which path ran.

## 2. Decisions (Claude; Tj's words: "close and end processes for all unnecessary apps ... no notifications at all ... proper shutdown")

- **Tidy = every tile / icon return**, whatever the Pocket switch says (the Pocket switch keeps controlling only the phone / Wi-Fi / preload steps). Double Home, keys,
  flurry, shake, plain PIN: unchanged (Tj: double Home "remain as is").
- New switch `tidy_return` in Launcher control (convention: release default ON, debug default OFF so the older emulator sections keep their Solitaire-era expectations;
  OFF = the code exactly as before). Pure rule `PocketRules.tidy(switchOn, via)`.
- **Stop list from FACTS, not origin** (helper present): origin (old plan) + every app with a Recents card + every app with a notification + every app with a running
  process (new read-only helper job `PROCPKGS`, constant command `ps -A -o USER,NAME`, parsed purely). Minus the keep rules: this app, the stock launcher, the current keyboard,
  LinkMeter, Gboard / Swoop / SwiftKey, `PocketRules.INFRASTRUCTURE` (gms, WebView, installer, ...), system apps no update replaced, and (new, tidy only) any package that hosts an
  ENABLED accessibility service, notification listener or the live wallpaper (force-stop would unbind it). The helper's own deny-list (`ShellProtocol.allowed`) stays the last word.
  Custom-world apps are NOT spared on a tidy return (Tj: all unnecessary apps; Pocket parity). Known costs, to tell Tj: a download in progress ends; force-stop cancels an
  app's own scheduled alarms; the app is "stopped" (no push) until opened again.
- **Second look** (helper present, deadline-first, at most 2 rounds, ~1.1 s then ~1.5 s after the first stop, hard cap 6 s): read tasks + notifying + running again; stop what is
  still there by the same rule EXCEPT packages that now own a task id that did not exist in the first read (the user opened it after the return). Writes one `TIDY` line to the
  lock log (start, counts per source, packages, second-look finds, what was left and why) and the reset report.
- **No helper** (CORRECTED in section 5: a Recents clear does NOT end a service whose manifest lacks stopWithTask="true"): the tidy return always does the COMPLETE Recents clear (no "nothing used since last clear" shortcut, no selective labels), because swiping the cards ends
  stopWithTask services (Kestrel's hold included); `killApps` uses the pocket keep rule (every open app, not only non-custom). Honest limit, written in the log line: an app that
  keeps a foreground service after its card is gone can only be stopped with the helper (adb line per boot). A helper-free Settings > App info Force stop for such apps
  (generalising `StockForceStop` / `stockForceStop`) is possible but is UI driving on the lock-safety class: NOT built, offered to Tj as DB1e.
- Not built (not asked): stopping an app that posts a notification LATER while the custom launcher is in front (BH1 territory; would also kill a playing music app).

## 3. Test plan

JVM (written FIRST, must fail before the code): `TidyRulesTest` (tidy truth table incl. switch off / only tile+icon; stop list with running; service-only package; custom-world app with a
notification; keep rules; bound-service guard; second look skips new task ids), `ShellProtocolTest` (`isProcPkgs`, `parseProcessPackages` with realistic toybox output),
`ReturnResetTest`-style default (`tidyDefault(debuggable)`).
Emulator section `td` (tools/emulator_scenario.sh, modelled on `pk` / `rt`; `testnotifier` gets a Kestrel-like "hold" mode: starts an ongoing MIN foreground service in `onStop`
unless finishing, stopWithTask default): A = app used in the custom world, Quickstep session, return by the tile with the switch OFF = hold stays (documents HEAD), B = switch ON +
helper: no notification, no process, no task after 8 s, `TIDY` line; C = hold started by the leave itself (app in front when the tile is pressed) and killed by the second look or the stop;
D = no helper: complete Recents clear ended the hold (emulator Recents works); E = double Home is not a tidy return.

## 4. Open / waiting on Tj
- DB1d: after the release, press the tile / icon with Kestrel open, send the tablet report (the lock log has the `TIDY` line). If the helper is not running that day the log says so.
- DB1e (decision for Tj, cost vs benefit): helper-free Force stop of apps through Settings (slow, UI driven, only when the helper is absent).

## 5. What the first emulator run taught (2026-11-28 16:25Z, section `td`, run #801 id 46164510452, code of ckpt 1718)
PROVEN on the CI emulator (27 PASS, 2 FAIL):
- **A (switch OFF + helper): Tj's picture reproduced.** The test app opened from the custom launcher (origin record: custom) with a Kestrel-like hold: after the old tile return the notification, the process and the Recents card were all still there.
- **B (switch ON + helper): no notification, no process, no card** after the return; the lock log says `TIDY via tile: stopped 1 (cards 5, notifying 0, running 21)` and `TIDY second look: nothing was left`; PROCPKGS answered (21 running app processes).
  (`notifying 0` beside a notification that was there: the number was ambiguous, 0 vs "the helper could not read the list"; unreadable lists now print `?`.)
- **C (the app still in front when the tile is pressed): no notification, no process** (the hold started while the tidy ran: `notifying 1`).
- **E double Home: not a tidy return** (no TIDY line).
- **D (NO helper) FAILED, and the reason is Android, not the launcher: a service stops with its task ONLY when its manifest declares `android:stopWithTask="true"`; the DEFAULT IS FALSE.** The Recents clear (swipe, "Clear all") sends such a service `onTaskRemoved` and nothing else. Kestrel's manifest and KeepReadyService comment say "stopWithTask is left at its default, true": that is wrong. So without the helper Kestrel's hold survives a swipe of its card on the real tablet too (ONLY REASONED for the tablet; PROVEN for the test app once the D1 info lines of the next run say so).
  Consequences: (1) the helper (adb line per boot) is what ends such a hold; (2) the one-line fix on Kestrel's side is `android:stopWithTask="true"` on `KeepReadyService` in `geckoapp/src/main/AndroidManifest.xml` (a sibling repo: read-only from here, Tj / the Kestrel session decides); (3) with it the helper-free Recents clear ends the hold (section td D2 proves this with a test service that declares it); (4) DB1e (Settings Force stop without the helper) is the only launcher-side way for apps like Kestrel today.

