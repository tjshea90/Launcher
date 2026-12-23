# SO1 - how fast can every way back reach Solitaire? (2026-12-23, v0.9.45, commit 07a4e416)

Tj (2026-12-23 16:35Z, verbatim): "Do a deep study on ways to improve the speed of returning to the custom launcher solitaire so it returns as fast as possible without breaking anything or slowing anything else down or compromising any feature."

## State (rewritten at every step; read this first when you take over)

- Done: sections 1 to 4; a fresh reviewer (opus, max effort, 2026-12-23 evening) went over study and code: 13 findings, section 5; the four HIGH ones were checked in the code and logs and are right.
- Research switches in DEBUG builds only (`Exp.java`), third round (commit 984fdc6f): `direct` (the home started directly: the fix for the v0.9.45 fault), `icons` (after "Clear all" the status bar's icons say what stayed: no Settings detour
  for a plain notification), `fast` (Solitaire first, the invisible clear; corrected after the review; includes both). Older: `look`, `push` (+ `late`, `nocover`). Dropped: `pinfix` (replaced by `direct`), `rows` (never read a row).
  Tokens for the ordinary checks: `sofast` = fast, `sopin` = direct,icons, `sopush` = push,late, `solow` = control.
- Running (984fdc6f): timing 51417473860 (plan `d1`: tile, keep-out off), 51417511136 (`d2`: PIN, double Home), 51417541947 (`d3`: keep-out ON with its helper, the REAL tile); checks 51418464250 (`sofast,td,cs,pk`),
  51418494694 (`sofast,sk,sp,pm,uf,ac`), 51418529765 (`sopin,td,cs,pk`), 51418561284 (`sopin,sk,sp,pm,uf,ac,e1`), 51418592854 (control `solow,sk,sp,pm,pk`). TD5d fails in the control too (known).
- Next: read them into section 4, the verdict (section 6), HANDOFF, TASKS, the answer to Tj. No answer yet to "should it also be built and released?".
- Run it: `gh api -X POST repos/tjshea90/launcher/actions/workflows/emulator.yml/dispatches -f ref=claude/solitaire-return-speed -f 'inputs[sections]=so' -f 'inputs[device]=go' -f 'inputs[plan]=tile'`; the result lines
  are in the job log after `===== RESULTS`, raw event orders in lines that start with `RAW`.

## 1. The ways back (from the code)

Every way ends in `ReturnReset.openApp`, but what runs before it differs. "Clean-up on screen" = the black cover goes up, Android's Recents screen is opened, "Clear all" is pressed, then (only when something is in the
status bar or was heard) the notification shade is read and cleared, then (only for apps that hold a foreground service) Settings is visited per app. The tablet has no shell helper and never will, so this is always the path.

| Way | Entry in the code | What Solitaire waits for |
| --- | --- | --- |
| Quick-settings tile | `ReturnTile` -> `BackToCustomActivity` -> `ProfileSession.returnToCustom` | the whole clean-up on screen (tidy), then a new start of Solitaire (its first copy, started behind the home, was closed by "Clear all") |
| Drawer icon "Back to custom" | `BackToCustomActivity` -> the same | the same |
| Double Home | `RouterActivity.route` -> `beginReturn` / `finishReturn` | the same |
| Key code, side-key flurry, shake, double knock | `returnToCustom(app, why)` | clean-up on screen without the "tidy" extras (no Settings visits); Recents only if an app was used |
| Plain PIN after a Quickstep session | `TjAccessibilityService.applyUnlockChoiceBody` | the same as the line above; Solitaire was already standing behind the lock screen and is closed and started again |
| Plain PIN in the custom launcher | `openSolitaireAfterUnlock` | nothing: Solitaire is already in front behind the lock screen, the cover (if any) goes at once |
| First unlock after a restart | the same method, boot branch | clean-up on screen (the cards of the last boot) |
| Launcher process restarted, reopened | `TjHooks` -> `openStartupApp` | nothing but the start of Solitaire |

So the time to win is in the first six lines, and it is the same block in all of them: Solitaire is started LAST, after Android's Recents screen came and went.

## 2. What Android 10 Go allows (its own source, android10-release)

- "Clear all" (`RecentTasks.removeAllVisibleTasks`) removes every normal task, Solitaire's early copy too. There is no public call that does it, and only the Recents screen or the shell may remove another app's card.
- But Android trims by itself: on a low-memory device it keeps at most 9 cards (`config_maxNumVisibleRecentTasks_lowRam`). Each time a card is added, every older card beyond the 9th whose task lies behind the home screen is
  removed the way a swipe removes it (`trimInactiveRecentTasks` -> `removeTaskByIdLocked`): its screens are closed, services that end with their task end. The app's process is left (the launcher closes it afterwards with the call
  it already uses, `killBackgroundProcesses`).
- So nine blank cards of our own push every app out, with nothing on screen. They need not be launched: a start with the option `android.activity.avoidMoveToFront` makes the record and the card and stops there
  (`ActivityStarter`: `mDoResume = false` -> `mRecentTasks.add`). Removing such a card destroys the record at once (it never ran), so nothing stays behind.
- Such a card is made at the very bottom of the stack order (`getLaunchStack`: `onTop = !avoidMoveToFront`), behind the home from birth. It can never come in front of Solitaire.
- Proof that it worked, without being allowed to see other apps' cards: one more blank card (the "canary") is made just before the nine. It is newer than every app's card and lies behind the home like them. If the push removed
  the canary, everything older that lies behind the home is gone too. If the canary is still there, this Android does not work that way and the Recents screen is used as today. (The custom home is started first, so the apps
  do lie behind it.)
- The nine must not be flagged "exclude from recents" (tried in spike 3): Android then removes each of them when the next one comes and nothing is pushed out. So for the half second until they are taken away they are cards
  in the list; the custom launcher's Recents button would have to be pressed in that half second to see one.
- A first form of this idea used `ActivityManager.addAppTask`; dropped, because a card added that way leaves an empty task record in Android's memory until the next restart when it is removed.

## 3. Measured (Android 10 Go emulator; medians in ms from the tap / key to the moment Solitaire's picture is on the screen, has the focus and nothing covers it)

"Fast" = the emulator at full speed; "slow" = its processors held down until the launcher's own Recents clear takes about as long as on the tablet (811 ms). Compare only inside one run; runners differ by a factor of two.
Keep-out = the switch "Solitaire never open in the unlocked launcher".

| Way back | Keep-out | v0.9.45 fast | without the Recents screen, fast | v0.9.45 slow | without, slow | Run |
| --- | --- | --- | --- | --- | --- | --- |
| Tile / drawer icon, 3 apps open | off | 764 | 211 | 1918 | 877 | 51398902074 |
| the same, push only after Solitaire is in front (`late`) | off | 802 | 231 | 1496 | 450 | 51400054368 |
| Double Home, 3 apps open | off | 1168 | 390 | 2006 | 747 | 51398936487 |
| Tile, 3 apps open | on, helper app | 761 | 422 | 1137 | 819 | 51399002696 |
| Tile, 3 apps open | on, launcher's own host | 769 | 463 | - | - | 51399002696 |
| Plain PIN after a Quickstep session (from the Enter key) | off | 827-934 or about 6100 (see below) | 155 | about 6300 | 242 | 51398968836 |
| Tile, 3 apps and one waiting notification | off | 2384 | 3470 (first version; worse) | 5817 | 6284 | 51398902074 |

Taking the cover away the moment Solitaire is in front (`look`), alone: no gain (764 -> 736, 1918 -> 1965, 1168 -> 1120, 2006 -> 2138): the cover is not what is waited for.

**Processor work of one tile return, all processes** (run 51400054368, slow): 2.56 s as shipped, 1.87 s with `push`, 1.61 s with `push,late`.
**Many returns in a row** (run 51399392984): 80 of 80 pushes worked; after 40 + 40 returns the memory of the system, the status bar and the launcher, the number of task records (15), stacks (4) and layers (48), the time of Home (11 ms)
and of opening an app were the same as after 40 returns as shipped.

### A fault in v0.9.45 found on the way: the PIN return can clear nothing and wait 6 seconds

When a plain PIN ends a Quickstep session in Solitaire mode, `applyUnlockChoiceBody` starts the router again (custom home, then Solitaire) and right after it `ReturnReset.run` opens the Recents screen to press "Clear all". Both starts
race. When the router wins last (7 of 14 rounds fast, 8 of 10 slow), Solitaire lies ON TOP of the Recents screen, "Clear all" is never seen, the clean-up waits its full 6 s under the black cover and the lock log says "no Clear all
button and no card with a Close action found: nothing was cleared". The apps' cards stay in Recents. The router start is not needed there: the lock preparation already put the home and Solitaire behind the lock screen.
Whether the tablet loses this race too can be read in its report (the line above, `RESET recents (complete clear)`).

### A waiting notification costs a visit to Settings

"Clear all" in the shade closes the shade by itself, so the launcher's look at "which rows stayed" finds no list, reads the status bar instead, takes that for "rows that could not be read" and falls back to force-stopping the apps heard
since the last return through Settings (at most two, 1.6 s each fast, about 4 s each slow). Every row says before the press whether it can be dismissed; read first, a plain notification needs no visit (switch `rows`).

## 4. Third round, after the review (these are the numbers that count)

`fix` = the home started directly + the icons decide (`direct`, `icons`): small, the clean-up stays as it is. `fast` = Solitaire first, Recents emptied without its screen, the rest behind the game. Medians in ms, from the tap / key until the
game is on the screen with nothing over it; every row is one run, rounds counted in brackets.

**Tile / drawer icon, keep-out off** (run 51417473860, commit 984fdc6f; slow = Recents clear 706 ms at calibration, tablet 533 and 811)

| What is open when you go back | v0.9.45 fast | fix fast | `fast` fast | v0.9.45 slow | fix slow | `fast` slow |
| --- | --- | --- | --- | --- | --- | --- |
| nothing | 658 (9) | 630 (9) | 120 (9) | - | - | - |
| 3 apps + an ordinary installed app | 646 (6) | 653 (6) | 127 (6) | 1327 (5) | 1488 (5) | 206 (5) |
| the same + a notification waits | 2105 (4) | 838 (4) | 336 (4) | 5143 (3) | 1559 (3) | 682 (3) |
| the same + an app that holds a background service (Settings must be visited) | 2163 (4) | 2819 (4) * | 1750 (4) * | 5400 (3) | 5931 (3) * | 2362 (3) * |

\* with a needless wait of up to 0.55 s in this build: an icon that stays was watched for 700 ms; since commit f2c91e6a for 120 ms (run 51425343486).
Processor work of one return, fast: 1.20 s as shipped, 0.53 s `fast` (ordinary app); 3.01 s, 1.49 s, 0.88 s (notification).

**Keep-out ON with its helper app (what Tj uses)** (run 51417541947, 984fdc6f; `fix` = `direct` here; slow: the calibration did not settle, the Recents clear of `fix` itself took 809 ms, close to the tablet's 811)

| Way back | v0.9.45 fast | fix fast | `fast` fast | v0.9.45 slow | fix slow | `fast` slow |
| --- | --- | --- | --- | --- | --- | --- |
| Tile, 3 apps + an ordinary app | 622 (5) | 642 (5) | 150 (5) | - | - | - |
| Plain PIN after a Quickstep session, same apps | 6117 (6) | 791 (6) | 84 (6) | 6384 (5) | 1693 (5) | 328 (5) |

The fault of v0.9.45 in that run: 5 of 7 PIN returns fast, 5 of 6 slow (warm-up rounds counted): nothing cleared, 6 s black. With `fix` and with `fast`: 0 of 26. A PIN return of v0.9.45 that goes well takes 805 to 833 fast and about 1630 slow.

**Keep-out off: plain PIN and double Home** (run 51417511136, 984fdc6f; slow = Recents clear 787 ms)

| Way back | v0.9.45 fast | fix fast | `fast` fast | v0.9.45 slow | fix slow | `fast` slow |
| --- | --- | --- | --- | --- | --- | --- |
| Plain PIN, 3 apps + an ordinary app | 6093 (10) | 662 (10) | 5 to 91 (10, in 6 of them the game was there before the Enter key was heard) | 1722 (7) | 1637 (7) | 250 (7) |
| Plain PIN, a notification waits | 856 (3) | 864 (3) | 295 (3) | 2029 (3) | 1890 (3) | 646 (3) |
| Plain PIN, nothing was opened | 38 (5) | **ended on the home: a mistake in `fix`**, corrected in 87ac3b70 | 58 (5) | - | - | - |
| Double Home, 3 apps + an ordinary app | 601 (5) | as v0.9.45 (it never used the router) | 105 (5) | - | - | - |

The fault of v0.9.45 here: 8 of 11 fast, 3 of 8 slow. `fix` and `fast`: 0 of 38.
The mistake: with nothing to clear, "Solitaire is already on screen" was believed a moment after the home had been started over it. The router used to start Solitaire itself. Now a home started within the last 1.5 s is not believed
(`ProfileSession.homeJustStarted`); measured again in run 51428228722 (plan `p1`).

The real quick-settings tile was not in the panel in that run (the launcher keeps Quickstep's tile list); plan `q1` (run 51427294169) uses the tablet's own list.

## 5. The review and what became of each finding

A fresh reviewer read the study, the code, Android's source and the logs without knowing the author's reasons. Every finding was then checked in the code or a log before anything was changed.

| # | Finding | Checked | What was done |
| --- | --- | --- | --- |
| 1 | The v0.9.45 fault is one race with two doors: the PIN return AND the tile / icon return ask the router for the home and press Recents in the same message of the main thread; the router's own starts come later and can cover Recents. Double Home starts the home directly: 0 of 26 failed | right (`ProfileSession.returnToCustom`, `applyUnlockChoiceBody`; idle round 3 of 51403450350 = 2615 ms, nothing cleared) | `direct`: both doors start the home directly |
| 2 | In the new path the Settings visit pressed Back inside the running game (the game closed and started again; the tablet's Solitaire uses Back as Undo) | right (`am_finish_activity ... SoliActivity` after the visit) | "Solitaire in front" now ends the visit |
| 3 | The later looks put the black cover back over a game that was already on the screen | right (it was meant to; it is a bad trade) | later looks only learn; what came late is closed by the next return |
| 4 | The real tile was never tested; while the panel closes the status bar cannot be read, which means "read the shade" | plausible, now tested (plan `d3`, way `qs`) | looks again for up to 0.5 s |
| 5 | Reading the rows before "Clear all" never read one | right (15 of 15 "none readable") | dropped; `icons` instead (the reviewer's idea) |
| 6 | `pinfix` trusted a flag a withdrawn handshake can leave set | right by reading | dropped with 1 |
| 7 | The ordinary checks hardly use the new path: debug builds have clean start and tidy OFF; only `cs`, `td`, `pk` switch them on | right | those three run with each candidate; section `so` itself uses Tj's release switches |
| 8 | The second close pass skipped the exceptions for LinkMeter and other keyboards | right | one pass with the exceptions, system apps added |
| 9 | The "something was posted" flag was not taken down on returns without the tidy | right | taken down |
| 10 | The canary speaks only for what lies behind the home | right | the "Recents is dirty" marks stay when another app came forward meanwhile |
| 11 | The list of "late" apps learned the app that was left, not the one that posted, for ever | right | only when that app posted; forgotten when the app is updated |
| 12 | LinkMeter's icon is remembered by its exact text | right; if its text changes, the shade is read as today | kept |
| 13 | Small ones (no mode check before the push; blank cards of a killed process) | right | mode check added; the blank cards would need the start-up clean-up in a real build |

## 6. If Tj says "build it": the plan (nothing of this is in a release)

**Step A, small, one version: `direct` + `icons`.** No new mechanism, the clean-up stays as it is.
- `ProfileSession.startCustomHome` for the tile / icon and for the plain PIN that ends a Quickstep session (`applyUnlockChoiceBody`), instead of the router start; the router stays the way for Home presses and for the lock preparation.
  With the whole return clean-up switched off the router stays the way (only it starts Solitaire then; nothing races it). The `Exp.has("direct")` tests go, `startRouter("custom")` stays as the fallback when the direct start throws.
- `iconsLeft` after "Clear all" in the tidy return. Only when "Clear all" was pressed AND the list was not found AND the status bar can be read; everything else as today.
- Proof before a release: plans `d1`, `d2`, `d3` with the release switches (0 rounds "nothing was cleared"), sections `ac, uf, cs, td, pk, sk, sp, pm, e1`, plus a check of its own for both doors in `cs` (count the line "nothing was cleared").
- What Tj would see in Launcher control and the report: `reset_last` no longer says "nothing was cleared".

**Step B, larger, a version of its own: Solitaire first, Recents emptied without its screen (`fast`).** Conditions:
- `SoPush` / `SoFillerActivity` into `src/main` (not exported, no permission), a switch in Launcher control (release ON, debug OFF as usual), `supported()` = Android 10 + low-RAM + a limit of 1 to 16.
- Learned once per Android build: after an ordinary clean return, one push runs behind the game; only when its canary went is the new path used from then on. A push that fails later: the Recents path at the NEXT return, and the marks
  "Recents is dirty" stay.
- Left-over blank cards are taken away when the service connects.
- The later looks, the "late" list and the icon rules as in `fast`; the `RESET plan` and `reset_last` lines name the new path.
- Not to be built if section 4 shows any round in which something stays open that v0.9.45 closes, or in which Solitaire is not in front.
