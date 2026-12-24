# SO1 - how fast can every way back reach Solitaire? (2026-12-23, v0.9.45, commit 07a4e416)

Tj (2026-12-23 16:35Z, verbatim): "Do a deep study on ways to improve the speed of returning to the custom launcher solitaire so it returns as fast as possible without breaking anything or slowing anything else down or compromising any feature."

## State (rewritten at every step; read this first when you take over)

**DONE: v0.9.46 (code 85) RELEASED 2026-12-24 04:51Z: https://github.com/tjshea90/Launcher/releases/tag/v0.9.46 (android.yml 51512183821 on 0b7cee68; its app code = 9c23cde2, the commit every last run tested). Emulator only; open: Tj's look on the tablet (`SO1_TABLET_STEPS.md`).**

**What Tj asked.** 2026-12-23 16:35Z: the sentence at the top (a study). The question put to them at 16:37Z: "Should it also build and release whatever proves faster and safe?" Their answer, 20:36Z, verbatim: "Yes, build it too".
20:39Z, verbatim: "Urgent message for the worker or workers. Save all findings and progress frequently. Assume claude usage may run out at any time and interrupt claude. A different claude may need to resume without context, so prepare
now so there is no progress or data loss". So: build v0.9.46 (code 85), release it only if it is faster AND as clean as v0.9.45; commit and push after every finding, not only after finished steps.

**Done.** Sections 1 to 5: ways back, Android's rules, all measurements, two independent reviews (opus, max effort; 13 + 9 findings, each checked in the code). Prototypes behind `Exp` (debug builds only), last one = step 18, commit 00611043.
Ordinary checks with the prototypes: `sofast` and `sopin` with td,cs,pk,uf 76 of 77 each (only TD5d, a check of log wording that also fails without any switch, control run 51399532132), `sopin,sk,sp,uf,ac,e1` 83 of 83 (51429038948),
`sofast,sk,sp,pm,uf,ac` 94 of 95 (SP1 once; alone it passes, 51424545015).

**Newest state, 2026-12-24 04:10Z (another Claude account took over at 03:10Z on Tj's word; nothing of the first session was lost: its last commit was 763b59db, and the four runs it had started on that head were read).**
- Run n7 on 763b59db (51491659098): Settings that stays until the visit is over brings an app like Kestrel from 2.8 s down to 1.6 s (v0.9.45: 2.5 s). But in the slowed rounds that app STAYED with its notification in all 10 returns by tile (warm-up included): the release was held back for it.
- Cause: the app starts its service in `onStop`, and Android calls that only when a later screen has come to rest, here mostly the game: 1.3 to 1.4 s after the tap on a slow device. The fixed 0.9 s was over by then.
- Cure (08909dd3): `QuickReturnRules.waitsOn`: wait until Android reports the app's screen as stopped (`QuickstepUsage.stoppedAt`, usage event ACTIVITY_STOPPED) plus 0.6 s; never less than 0.9 s, never more than the limit. Without usage access: 0.9 s as before.
- Runs n7 and n8 (51498567325, 51498591711; n8 = far slower than the tablet): not left behind in any counted round. Medians v0.9.45 -> new: full speed double Home 2756 -> 1721, tile 2832 -> 1839; slowed double Home 8865 -> 4772, tile 9574 -> 5371, freshly updated app 9832 -> 5176; n8 tile 10778 -> 5253. In the slowed
  rounds v0.9.45 itself sometimes left cards or the app behind, or did not end in Solitaire (7 of 20 slowed rounds of n7, warm-up included).
- Sixth review (`research/SO1_REVIEW6_2026-12-24.md`), every finding checked in the code, all fixed in 9c23cde2: (1) an app that was opened before the quiet stretch and replaced during it counted as "left just now", so the return waited up to the limit for nothing; (2) limit 2.5 -> 4 s, for a cold start of the game; (3) pins for the wiring; (5) look-back 10 s, and the wait ends
  when the return was overtaken or the session went back to Quickstep. Plan n9 = the cold game and the app replaced during the quiet stretch.

- **The numbers of the version that ships (9c23cde2), Tj's settings, emulator at the tablet's speed (run 51505713444: Recents clear 805 ms, tablet 811), v0.9.45 -> new, ms:** tile 1956 -> 1264, tile after an app like Kestrel 6278 -> 3201, double Home 1625 -> 1139, plain PIN 2814 -> 1095, plain PIN with LinkMeter's row 2377 -> 1165.
  Cold start of the game (n9, 51505669086): after Kestrel 7292 -> 4444, ordinary app 2538 -> 1929. Left behind: the same as v0.9.45 in every block. Known and unchanged since v0.9.45 (scenario `under` of n9): an app like Kestrel that was left EARLIER in the session, with another app opened after it, keeps running with its notification.

**State before that, 2026-12-24 02:00Z.** The code is in the app (table below), reviewed five times (`research/SO1_REVIEW3`, `4`, `5`); the last findings are fixed in c1921ff7. What is left: read the runs of c1921ff7 in
`research/so1-results/final-runs.txt` (n5 / n5s = Tj's exact settings: one launcher for both worlds and "Quiet while unlocked" ON; n3; the ordinary checks), then release v0.9.46 (code 85) and give Tj `research/SO1_TABLET_STEPS.md`.
**What to promise Tj (fourth review H2):** with "Quiet while unlocked" ON nearly every return looks into the notification shade, because nobody listened for notifications meanwhile. So the rows measured WITHOUT quiet (0.2 s) are not what
they will see; the n5 / n5s rows are. First n5 run (51478783097, full speed, v0.9.45 -> new, ms): real tile 1100 -> 609, tile with a late service 2920 -> 2805, LinkMeter's row 1029 -> 618, double Home 961 -> 631, plain PIN 1238 -> 535,
PIN with a late service 1134 -> 519, PIN with LinkMeter's row 1195 -> 561. Nothing left behind that v0.9.45 closes; the new version even closed Settings where v0.9.45 left it alive.
**Cost of 80 returns the new way (51479130003):** opening an app 56 -> 60 ms and 59 -> 60 ms after the same number of returns the OLD way, Home 19 -> 14 to 17 ms, launcher memory 47 -> 51 MB (old way too), records, stacks and layers unchanged.

**The decision so far.**
- **Part A (small, ships unless the runs below say otherwise):** (1) the home is started directly, not through the router, on a plain PIN that ends a Quickstep session and when the helper comes back (`reconcileAfterGap`): ends the 6 s
  fault of v0.9.45. For the tile / icon the same change is only a rare-fault fix (2 of 209 rounds) and brings no speed. (2) `icons`: a notification that "Clear all" removed no longer sends the return through Settings. (3) `look`: the
  black cover goes when the game is in front (looked at every 40 ms) instead of at a fixed 300 / 450 / 800 ms: only useful with keep-out ON, being measured now.
- **Part B "Solitaire first" (big gain, ships only if it leaves nothing behind that v0.9.45 closes):** the game at once, Recents emptied behind it without its screen, apps closed after it. Own switch `solitaire_first` in Launcher control
  (release ON, debug OFF), only in Solitaire mode + clean start / tidy / pocket, only on Android 10 low-RAM with the hidden home; when the push fails the SAME return runs the old way; two failures in a row on one Android build = old way.
- **Known leftovers of part B and their cause:** the Settings app stayed alive (run 51425343486, "alive settings") because my single close pass used `PocketRules.keepPackage`, whose INFRASTRUCTURE list holds com.android.settings,
  while "Clear all" closes any app that had a card. Changed in step 18 (`PocketRules.keepOwn`: only LinkMeter and the keyboards are spared), NOT yet measured: read "left behind" in t2. The "Settings card" after a Settings visit is an
  excluded, empty record (the visit is started with FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS, 0x00800000): `dumpsys activity recents` lists it, the Recents screen does not; v0.9.45 has no such record at the end because it starts the home
  and the game after the visit. To be proven or removed in part B (idea: one more push after the visit).
- **Ruled out:** `addAppTask` cards (leave empty records), blank cards flagged exclude-from-recents (nothing is pushed), `rows` (never reads a row), `pinfix` (trusts a wrong flag), covering a game that is already visible, a Back press
  after the shade or a Settings visit while the game is under it (it closes the game / takes a move back).

**Moved into the real code (SO1g, commit 305aa1e7; the prototype stays in git history, 00611043).**
| File | What |
| --- | --- |
| `QuickReturnRules` (+ test) | the pure rules: switch and its defaults, on which Android, did the push work, two failures = give up, apps that show a notification only when left, what stayed after "Clear all" |
| `RecentsPush`, `BlankCardActivity`, manifest | the ten blank cards: push, proof (canary), failure count, taking them away (also when the service connects, for a killed process) |
| `ReturnReset` | `run` -> `runQuick` (main thread: start the game, cover up) -> `quickWorker` (own thread) -> `quickShade` when something is to be cleared; `runOnScreen` = the old body, line for line, also the fallback; `verifyFront` = the cover goes when the game is in front (looks every 40 ms); `tidyTail`: icons say what stayed; `killApps(sys)` |
| `ProfileSession.startCustomHome` | the home itself instead of the router: tile, icon, PIN, `reconcileAfterGap`, the button in Launcher control |
| `TjAccessibilityService` | which app is being left, icons, no Back press while the game lies under the shade or Settings, no cover at the Enter tap when there is nothing to hide |
| `ControlActivity` | the switch "Solitaire first (the clean-up runs behind it)" next to Solitaire mode; it is a boolean, so the tablet report lists it by itself; `reset_last` says how the last return went |
| `Exp` | only `old` (= v0.9.45), `fix` (= the switch OFF), `rel` (release default in a debug build), `failpush` (the push "fails"), plus the timing lines |

**Third review (fresh, opus, max effort; the whole text: `research/SO1_REVIEW3_2026-12-23.md`): "ship after fixing". Every finding was checked in the code, and F6 in Android's own source, before anything was changed (commit 2796157f).**
| Finding | True? | What was done |
| --- | --- | --- |
| F6 every blank card switches Android's launch boost ON and nothing switches it OFF while the game is played | yes (android10-release: `ActivityStarter` 1697, `RootActivityContainer` 2030-2057 and 2264-2302, `ActivityRecord.completeResumeLocked` sets `idle = false`) | the order is turned round: home, cards, THEN the game: its own "resumed and idle" takes the boost back. When the game already stands there (plain PIN, after a visit to Settings) one blank card is really launched after the others and ends at once (`RecentsPush.tick`): the game is resumed again, behind the cover. Plan `boost` counts the calls to the power HAL |
| F1 Home pressed at once after a return: the unlocked layout for a part of a second (one launcher for both worlds) | yes, by reading | `coverOldLayout`: the cover that bridges a flip on a visible home, now also at a Home press and at the Launcher's resume while the flip is still loading. Plan `u1` |
| F2 an app whose notification was there before is learned as "late" | yes (run 51435513868) | only what was not in the list at the start counts |
| F3 `RecentsGuard` can flag a card in the middle of a push | yes, rare | blank cards are passed over |
| F4 the direct home start forgets "Home pressed on the home" | yes | the router's own extra is set |
| F5 steps posted to the main thread have no catch | yes | `onMain`: logs and takes the cover away |
| F7 after a failed push the system apps stay alive | yes (`failpush` rounds) | they are closed before the fallback |
| F8 the home's late window event takes the game's place | yes, once | one look at the window list 3 s after the return, only when the events do not name the game |
| N1 N2 N3 N6 N8 N13 N14 | yes | cover first, then the words; the report line; the last readable answer about the icons counts; the never-used "no cover at Enter" is gone; longer wait for several visits to Settings; the switch's text says when it gave up; time already passed since an app was left counts |
| N5 the "250 MB" run had 550 MB free | yes | the plan fills in four steps now; to be run again |
| N12 an app with only an ordinary notification is no longer force-stopped | yes, wanted | goes into the release note |
| N4 never run with the one launcher ON | yes | `u1` with the token `unified` |
| N7 N9 N10 N11 N15 N16 | N10: no second Back press unless Settings is in front; the others are the same in v0.9.45 or harmless | |

**First measurement of the release candidate (before the order was changed; all blocks in `research/so1-results/`).** Medians in ms, v0.9.45 -> switch OFF -> new; "slow" = slowed to about the tablet's speed.
| Way | full speed | slow |
| --- | --- | --- |
| real tile, keep-out with helper, ordinary app (51435480533 / 51435513868) | 811 -> 611 -> 254 | 1056 -> 997 -> 411 |
| the same with a notification | 2610 -> 794 -> 626 | 5334 -> 1347 -> 1197 |
| double Home | 739 -> 572 -> 221 | 1082 -> 1085 -> 467 |
| plain PIN | 6196 -> 935 -> 194 (nothing cleared in 6 of 7 rounds of v0.9.45) | 6463 -> 1556 -> 347 (6 of 7) |
| plain PIN, nothing opened | 201 -> 223 -> 137 | |
| plain PIN with a notification | 1053 -> 1099 -> 500 | 1999 -> 1753 -> 870 |
| tile, keep-out off: nothing / app / notification / late service / LinkMeter (51434830328) | 839/965/3125/3150/1213 -> 800/934/1198/3184/1185 -> 196/187/564/2760/237 | app 2093 -> 1905 -> 263, notification 6069 -> 1904 -> 914, service 5961 -> 5889 -> 4778 |
| app icon, helper away at the unlock (51435544540) | 1050 -> . -> 209; 1137 -> 1003 -> 267 | |
| about 550 MB free (51435576318) | 729 -> . -> 194; notification 2576 -> . -> 548 | |
"Left behind": `new` 0 cards, processes, notifications in every round of every plan, except the service app after a plain PIN, which `old` leaves too. Ordinary checks with the switch ON: 93 of 93 (51435640879), 76 of 77 (51435610131, TD5d, known).

**F6 measured (51447188088, `atrace hal`): fixed.** The calls to the power HAL after the LAST blank card: tile 3 of 3 rounds: host start, game start, and the last one 227 to 288 ms later, when the game reports idle (= OFF); double Home 3 of 3 (194 to 262 ms);
PIN 3 of 3: the tick's start, then OFF 66 to 95 ms after the last card; after a visit to Settings 2 of 2 (52 to 54 ms). Android sends OFF only once per ON, so the last call of each row is the OFF. The ten cards take 36 to 113 ms.

**The release candidate measured (commits 2796157f / 2db2198c; medians in ms, v0.9.45 -> switch OFF -> new; blocks in `research/so1-results/`). These are the numbers for Tj.**
| Way | full speed | slowed to about the tablet's speed |
| --- | --- | --- |
| real tile, keep-out with helper, ordinary app (51447221042 / 51447282832) | 671 -> 457 -> 202 | 953 -> 810 -> 493 |
| the same with a notification | 2087 -> 663 -> 368 | 4846 -> 1189 -> 915 |
| double Home | 605 -> 412 -> 172 | 979 -> 833 -> 489 |
| plain PIN | 6141 -> 637 -> 200 (nothing cleared in 5 of 7 rounds of v0.9.45) | 1324, in 2 of 6 rounds 6300 -> 1107 -> 458 (3 of 7) |
| plain PIN, nothing opened | 119 -> 133 -> 100 | |
| plain PIN with a notification | 810 -> 763 -> 322 | 1553 -> 1423 -> 695 |
| tile, keep-out OFF: nothing / app / notification / late service / LinkMeter (51448126876) | 841 / 985 / 3146 / 3102 / 1185 -> 781 / 964 / 1262 / 3238 / 1157 -> 318 / 344 / 630 / 2934 / 374 | app 1628 -> 1743 -> 447; notification 5637 -> 1819 -> 935; service 5767 -> 5982 -> 5011 |
| icon; helper away at the unlock; tile without the helper app (51448160166) | 882 -> . -> 308; 898 -> 900 -> 363; 951 -> 742 -> 528 | |
| memory filled up (51448196350; Android itself keeps about 570 MB free by closing background apps) | 632 -> . -> 187; notification 2179 -> . -> 332 | |
| one launcher for both worlds ON (51447253016, 51469378116) | tile 881 -> . -> 405; double Home 805 -> . -> 382; PIN 6253 -> . -> 417, 15 of 15 rounds of `u2` quick | |
"Left behind": nothing in every round of `new`, except the service app after a plain PIN (v0.9.45 leaves it too). `failpush`: two rounds clean up on screen and leave nothing, then the old way is used at once.
Ordinary checks with the switch ON (0b30ed82): 93 of 93 (51448269683), 76 of 77 (51448261721: TD5d, fails in v0.9.45 too, 51469210616).

**The gate (head 2db2198c, nine runs, ids in `gate-runs.txt`; repeats and controls on tag v0.9.45 in `gate-control-runs.txt`).** Green: rg; uf,cu,wf,sp; pm,ul,ul2,sk; y2,b4,n6,cs,pf,vo. Red and explained: AR1 = mine (the settings page is one switch longer than the test scrolled; text
shortened, two more swipes); AA3 passes on the repeat (51469226162); TD5d fails in v0.9.45 too; N2/N3, W3b, RB4/RB9 and "Messaging in Recents" stand within seconds of a native crash of the emulator (libc / libhwui, known since November; it happens on v0.9.45 too: 51469206659).

**Fourth review (narrow, the edits after the third one; cut off by a usage limit, its notes: `research/SO1_REVIEW4_2026-12-23.md`).** G1 first unlock after a restart: the game may stand in front already: that caller says so now. G2 blank cards are taken away however a return ends. G3 a shade step that does not end in 45 s ends the return.

**Open:** 51472428477 (`u1` again, `unified`): two of six PIN rounds took 2.0 s there (51447253016) when they alternated with v0.9.45 rounds; the script now prints such a round. Then a fresh reviewer finishes the fourth review, and the release: version 0.9.46 / 85, `ship.sh`, `android.yml`, `record-release.sh`.

**How to build, run and read.** No Android build works in this container (Maven is blocked): every compile and test runs on GitHub (`emulator.yml`, `ci.yml`, `android.yml`), about 5 minutes to the first answer. The source pins run here in seconds with plain
`javac` (stand-ins for `org.junit.Test` / `Assert`). Start: `bash tools/so1/run.sh <plan>` (plans: the `case` in `tools/so_section.sh`) or `bash tools/so1/run.sh n1 "<sections>"` for the ordinary checks, e.g. `sofirst,td,cs,pk`. Read:
`bash tools/so1/results.sh <id>` (keeps the block in `research/so1-results/`; all earlier blocks are there). Save: `bash tools/so1/ck.sh "did" "next"`. A result line: `SEEN` = median ms from the tap / Enter until the game is on the screen with
nothing over it (first round dropped), then the steps; "left behind" = cards, processes and notifications after the return. RAW lines in the job log = the event order of single rounds. Tokens for the ordinary checks: `sofirst` (switch ON as in a
release), `soold` (every return as in v0.9.45), `solow` (neither, only the Go device). The prototype's switches (`base` `direct` `icons` `look` `fast` `push` `late` `nocover`) appear in the older result blocks only.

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
| Plain PIN, 3 apps + an ordinary app | 6093 (10) | 662 (10) | 3 to 91 (4 of 10 could be timed; in the other 6 the game was there before the Enter key was heard) | 1722 (7) | 1637 (7) | 250 (6) |
| Plain PIN, a notification waits | 856 (3) | 864 (3) | 295 (3) | 2029 (3) | 1890 (3) | 646 (3) |
| Plain PIN, nothing was opened | 38 (5) | **ended on the home: a mistake in `fix`**, corrected in 87ac3b70 | 58 (3) | - | - | - |
| Double Home, 3 apps + an ordinary app | 601 (5) | as v0.9.45 (it never used the router) | 105 (5) | - | - | - |

The fault of v0.9.45 here: 8 of 11 fast, 3 of 8 slow. `fix` and `fast`: 0 of 38.
The mistake: with nothing to clear, "Solitaire is already on screen" was believed a moment after the home had been started over it. The router used to start Solitaire itself. Now a home started within the last 1.5 s is not believed
(`ProfileSession.homeJustStarted`); measured again in run 51428228722 (plan `p1`).

The real quick-settings tile was not in the panel in that run (the launcher keeps Quickstep's tile list); plan `q1` (run 51427294169) uses the tablet's own list.

**The REAL quick-settings tile, keep-out ON with its helper** (run 51427294169, 3e5a7002; panel open over the app, the tablet's own tile list; slow = Recents clear 767 ms)

| What is open | v0.9.45 fast | fix fast | `fast` fast | v0.9.45 slow | fix slow | `fast` slow |
| --- | --- | --- | --- | --- | --- | --- |
| 3 apps + an ordinary app | 793 (5) | 789 (5) | 241 (5) | 1036 (4) | 989 (4) | 361 (4) |
| the same + a notification waits | 2599 (3) | 982 (3) | 573 (3) | 5102 (2) | 1301 (2) | 945 (2) |

**Closing comparison on the tile, keep-out off, with what every round left behind** (run 51425343486, f2c91e6a, a slow runner: already "fast" is near the tablet, Recents clear 714 ms)

| What is open | v0.9.45 | fix | `fast` | left behind |
| --- | --- | --- | --- | --- |
| 3 apps + an ordinary app | 1280 (4) | 1329 (4) | 267 (4) | nothing / nothing / Settings alive |
| the same + a notification | 4381 (3) | 1730 (3) | 822 (3) | Settings alive (visited) / nothing / Settings alive |
| the same + an app that holds a service | 4327 (3) | 4499 (3) | 2186 (3) | Settings alive / Settings alive / Settings alive + its hidden record |
| the same + LinkMeter's permanent notification (stand-in) | 1677 (3) | 1709 (3) | 306 (3) | nothing / nothing / Settings alive |

In no round of these runs did an app's card, process or notification stay except Settings itself, and Solitaire was in front at the end of every one.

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

**Second review (short, on the corrected version, 2418a439): no HIGH, 4 MEDIUM, 5 LOW.** M1: after `homeJustStarted` a PIN with nothing to clear looked again only after 450 ms: now every 40 ms. M2: `iconsLeft` could not tell "gone" from "never had
an icon": now the icons are read before the press too. M3: `direct` brings the tile no speed (2 of 209 tile rounds had the fault, 41 of 82 PIN rounds). M4: "the cover is not what is waited for" is only true with keep-out off: with it on
the game stands ready 81 to 451 ms before the cover goes: `look` measured again (t1, t2). L1: `reconcileAfterGap` had the same race: direct start there too. L2: when the status bar cannot be read nothing is waited for. L3: an app that only
posted an ordinary notification is no longer force-stopped (its card, process and notification go all the same): Tj must be told. L4 / L5: wrong counts in section 4 and a wrong control run, corrected here: "Plain PIN, 3 apps, `fast`" = 3, 4, 6
and 91 ms in the 4 rounds that could be timed (in the other 6 the game was there before the Enter key was heard); its slow value is from 6 of 7 rounds; "nothing was opened, `fast`" from 3 of 5; when the Enter click is missed the clock starts
at the unlock, 47 to 361 ms later. Conditions it added for part B: the hidden home must be ON (else Android does not treat the apps as behind it); a test with little free memory; a failed push must not leave one return uncleaned.

## 6. The plan (Tj said "Yes, build it too" on 2026-12-23; the State section above has the current form)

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
