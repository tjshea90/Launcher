# SO3 - blank "Settings" cards that stay in Recents (2026-12-29, v0.9.47, main f13217da)

Tj's words: TASKS SO3. Condition: build it only if nothing gets slower and no feature breaks.

## State (read this first when you take over)
**RELEASED: v0.9.48 / code 87, 2026-12-29 19:25Z, android.yml 52595504523 on eb46b3ea, recorded in BUILDLOG.** Nothing to build. Open: Tj's look on the tablet (TASKS SO3f). If a card is ever seen again: a tablet report (Launcher control > Tablet setup & report); its RESET line says how many cards were found and whether the launcher had been restarted. Seen on the way and not ordered: `push_fails` (below, "THE CAUSE"), the `me` check in `quickWorker`'s tidy after 400 ms.

## What is known from the screenshot

Quickstep's Recents at 10:34 AM on 2026-12-29: five cards "Settings", gray, the launcher's own house icon = blank cards of `RecentsPush` (manifest label " ", so Recents falls back to the application label). Newest card at the bottom: LinkMeter.

## Candidates (inferred, NOT proven)

1. Android 10 holds back starts for 5 s after a Home press (`stopAppSwitches`); a held-back start is made later, after `RecentsPush.tidy` has run.
2. `tidy`: one `try` around the whole loop; `finishAndRemoveTask` throws when a task is already gone, and the rest stays.
3. An older quick return makes cards after a newer one has tidied.

## Runs on v0.9.47's code (commit aa69d570, sections `unified,so` = Tj's settings, only the test script changed)

| Plan | Run | What |
| --- | --- | --- |
| c1 | 52558720690 | third press of Home, Home after the tile, at 0 to 1.5 s, full speed |
| c1s | 52558754975 | the same at about the tablet's speed |
| c2 | 52558788126 | back to Quickstep, screen off, a second return in the middle, full speed |
| c2s | 52558819815 | the same at about the tablet's speed |

Read 16:20Z: c1 and c2 at FULL speed: no card stayed in 38 + 36 rounds. Android held back one start in 3 rounds of `home3` (0 to 0.1 s), so the mechanism is real; the ten cards are made in about 50 ms there, too fast to be hit.
| c3, c3s | (next) | Home pressed 3 to 5 times by hardware event, 0.05 to 0.4 s apart |

## Android 10's source (android10-release, read 2026-12-29)

- `PhoneWindowManager.startDockOrHome` (every press of Home) calls `stopAppSwitches()`: for 5 s a start is held back (`ActivityStarter` 917 to 927, `START_SWITCHES_CANCELED`, no error for the caller) unless the app in front is the caller's own or the lock is lifted.
  The lock is lifted by the SECOND allowed start after the press (`onStartActivitySetDidAppSwitch`): the first is Android's own start of our router, the second is the router's start of the home. So the hole is the time from the press until the router runs.
- A held-back start is made later: with the next allowed start of anyone (`doPendingActivityLaunches(false)`, just before it) or 5 s after the press (`DO_PENDING_ACTIVITY_LAUNCHES_MSG`, `schedulePendingActivityLaunches(5000)`).
- So one press of Home that lands while `RecentsPush.cards` works holds back the rest of the ten cards (and the start of the game after them).
- `AppTaskImpl.finishAndRemoveTask` throws `IllegalArgumentException` when the task is gone; `RecentsPush.tidy` has one `try` around its whole loop.

## Findings, 17:45Z (runs c5x, c6)
- c6 (52571564990): the screen going off in the middle of a return: the cards were gone 1.7 to 2.8 s after its start in every round; an undisturbed return with a Settings visit holds cards from 0.8 to 6.4 s. The emulator cannot sleep; on the tablet the thread stands still while it sleeps and goes on right after waking, so 1 to 3 s are left at most.
- **c5x (52567322888, twice as slow as the tablet, 48 rounds): the held-back starts are REAL there: in 4 rounds 3 to 9 of OUR card starts were held back and the push FAILED.** Nothing stayed, but only because the clean-up on screen ("Clear all") came afterwards.
- By reading: after a FAILED push the last `RecentsPush.tidy` of that return runs AT ONCE (in `worked` and in `runQuick`'s `finally`), while Android makes the held-back cards only with the next allowed start, or 5 s after the last press of Home. From then on only "Clear all" can take them away. If that clean-up is cut short (Home pressed again: a slow tablet makes one press again), nothing removes them until the next return. That fits the screenshot: with a GOOD push at most 3 cards can be held back (`QuickReturnRules.worked` wants 6 of 9), and Tj's picture shows 5 or more. Test: c9s / c9x (Home pressed 8 to 16 times over up to 6 s). c8 / c8s: the launcher's process dies in the middle of a return.

## The repair (17:32Z, code written, not released)
- `RecentsPush.leftOver(app)` first in the thread that `TaskOrigin.sessionStart` starts anyway when a Quickstep session begins (`Mode.set`, `quickstepBegins`): takes every blank card away that an earlier return left, whatever the cause. One look at our own tasks per session; no timer, no polling, no new thread, no return path touched. Writes one line into the launcher's log (RESET) only when it found some, so the next tablet report shows how often it really happens.
- `judging`: between making the cards and counting them (`worked`) `leftOver` does nothing: taking them away there would look like a FAILED push, and two of those in a row switch the quick return off. That return tidies by itself when it ends.
- `tidy`: each card in its own try, so a card that Android took away itself a moment ago does not save the others.
- Pinned in `QuickReturnWiringTest.aQuickstepSessionNeverStartsWithOldBlankCards`. Proof on the emulator: plan c10 before (52575104261, v0.9.47's app code) and after.

## Review (fresh reviewer, opus max, 18:02Z): no fault in the app code
- Taken in: a test pin that only blank cards are closed; the log line says whether the launcher was restarted since the cards were made (process death) or how long ago they were made (held back); one comment that said too much.
- **Its most useful point: the one order of events that holds back ALL ten starts by reading: Home twice, then the screen off before the router has run** (`ActivityStack` pauses the router, no screen is resumed, so home, cards and game are all held; `worked` fails, both tidies find nothing, the 5 s timer then makes the cards). That is "return and put the tablet away". Never tested so far (all `off` rounds began by the tile). Plan c11 / c11s.
- Not repaired on purpose: cards made AFTER the session began (needs the handshake within 5 awake seconds of the last Home press: the tablet's log shows the timer fires first); two returns and a new session within a second.
- c9s (52574680883) and c9x (52574709394), Home pressed 8 to 16 times: 0 of 60 returns left a card.

## Results, 18:15Z
- **The cards CAN be made to appear: when Android ends the launcher's process between the making and the tidying of the cards** (c8 52574739519, helper on: first death: cards gone 1.4 to 4.6 s later, when the helper is back; from the third death in a row on they stayed to the end of the look, 15 s, because Android waits longer before each restart of a service that keeps dying). Whether THIS is what happened on Tj's tablet is not known.
- **Before / after in one build (c10 52575572905, c10s 52575602801 at the tablet's speed): with v0.9.47's behaviour 7 blank cards were in Quickstep's Recents in 12 of 12 sessions, with the repair in 0 of 12; gone 0 to 0.3 s after the session begins.**
- Unlock into Quickstep, old / repaired (k1 52575896361; k1s 52575926291 at the tablet's speed; 10 each): Enter to unlock median 328 / 340 ms; 385 / 381 ms. Key to Recents 133 / 131 ms; 178 / 180 ms. Processor ticks 288 / 287; 266 / 273. The look itself: 12 ms median on its own thread, nearly all of it waiting for Android's lock. Too few rounds for a claim: k2 / k2s (18 each, in blocks, with memory, threads and open files).
- Gate: 52575979398 56 PASS, 52576002817 44 PASS, 52576026244 70 PASS, 0 FAIL in all three (the emulator's known native crash in its own graphics library came 1 and 2 times).

## THE CAUSE, proven on the emulator (c11, 52581540506, 18:24Z)
**Home twice and then the side key right away (no pause) leaves 8 blank cards in Recents, 3 of 3 times, for good** (still there after 26 s): Android holds back 13 starts (the home, ten cards, the game), the push reads "FAILED, there=0", both tidies find nothing, 5 s later Android makes the cards and nobody takes them away until the next return. The side key 0.12 s or more after the second Home: 0 of 27. In the unlocked side: as v0.9.47 7 cards on the Recents screen (2 of 2), with the repair 0 (1 of 1). The second way is the launcher's process dying (c8, c10). Which of the two it was on Tj's tablet: his next report says it (RESET line of `leftOver`).
- Side effect of the same keys, OLD behaviour, not repaired here: each such return counts as a failed push, and two in a row switch "Solitaire first" off for good on that Android build (`QuickReturnRules.GIVE_UP_AFTER`; only a good push sets the count back).
- c2 with the repair (52581864126): 1 of 28 pushes failed when a second return began 0.4 s after Quickstep did ("twice +0.2 #2"); none in the old runs. Two suspects: `leftOver` coming late (closed now: it does nothing when the mode is custom again) or the first return's own tidy 400 ms after its game (old, `quickWorker`, no `me` check there). c12 counts both ways, 25 rounds each.

## Unlock into Quickstep, Recents, processor, leaks: k2 (52581788711, 18 rounds each, blocks old, new, new, old in one build), as v0.9.47 / repaired
- Enter to unlock: median 341 / 313 ms, average 324 / 317. Key to Recents: 139 / 137 ms, average 139.1 / 138.3. Processor ticks for the unlock: average 277 / 282 (middle half 269 to 285 / 265 to 300).
- Memory after each block of 9 unlocks: old +1.8 MB, new +0.5, new +0.0, old +0.8; threads 27, 28, 30, 30, 31; open files 98 all along. No leak.
- c11s (52581569133, tablet speed): the same three keys, 3 of 3 left 8 cards; Quickstep's Recents 7 as v0.9.47, 0 repaired.

- k2s (52581817184, tablet speed, 18 each), as v0.9.47 / repaired: Enter to unlock median 335 / 353 ms (average 340 / 353, spread 257 to 426); key to Recents 176 / 178; processor ticks average 242 / 235; no leak. All four unlock tests together: see "Unlock, all rounds" below.
- Gate on 5f63e0e7: 52585334363 (base,n,n6,cs2,last) green; **52585355891 (o,cs,rt) 6 FAIL, all in rt after a native crash of our process in Android's JIT thread (libc malloc) BEFORE that Quickstep session began** (`leftOver` had not run; the same crash stands in results of 2026-12-13 and 2026-11-09). Repeated on both versions: branch 52587437894 (o,cs,rt), 52587457574 (rt), 52587478236 (cs,rt); v0.9.47 52587498710, 52587518380, 52587537666.

### Unlock, all rounds, and what came of it (18:42Z)
Enter to unlock, average of all rounds of k1, k1s, k2, k2s without the half-minute misreadings (and one of 612 ms): as v0.9.47 331 ms (46 rounds), repaired 338 ms (48): +7 ms with an error of 9 ms. That is no proof of a slowdown and no proof of none. Tj's condition is strict, so the look no longer runs during the unlock at all: **`TaskOrigin.sessionStart` calls `leftOver` one second after the session began** (the tablet's unlock is over 0.5 to 0.6 s after that moment), at the end of the same thread. It then also finds cards that Android made late. A session that lasted less than a second is skipped (mode custom again).

## Final results on the final code (f0963f0d; only comments changed after it), 19:12Z
- **Before / after:** c10s (52588356638, tablet speed): cards on Quickstep's Recents in 6 of 6 sessions as v0.9.47, in 0 of 6 repaired. c11 with pictures (52585312431): Home, Home, side key in one go left 8 cards in 2 of 3 (all c11 runs together: 8 of 9); on the picture as v0.9.47 a blank card stands beside the calendar's, repaired it stands alone.
- **Unlock, Recents, processor, leaks (k2, 52588328316, 18 rounds each), as v0.9.47 / repaired:** Enter to unlock average 269 / 252 ms, key to Recents 109 / 111 ms, processor ticks 232 / 236, memory and threads grow the same in both. The look itself takes 1.0 ms (3.4 at most) now that it runs after the unlock.
- **Every way back, turn by turn on one machine (v1 52582505726, v2 52582534111, v1s 52582564918; tile, tile with a notification, double Home, icon, PIN three ways; 265 timed returns):** the repaired returns take +0.9 percent, with an error of 1.5 percent: no difference. All pushes ok.
- **Two returns within a second (c12, 52585251275, 25 rounds each):** a push failed 3 times as v0.9.47, once repaired: old behaviour (the first return's own tidy 400 ms after its game, `quickWorker`, has no `me` check), not from the look.
- **Gate on f0963f0d: 52588267505 56 PASS, 52588288231 44 PASS, 52588308033 70 PASS, 0 FAIL.** Earlier repeats: the crash in Android's JIT thread also hit v0.9.47 (52587537666). CS-B2 failed once (52587478236), a check that has failed now and then since November (TASKS BS2f). Repeated on both versions: the final code 52593400425, 52593417417, 52593434668 all green (and in 52588288231); v0.9.47 52593451501 2 FAIL in the same section after its native crash, 52593467628 green. So the section is unsteady in both, not worse with the repair.
- **Second reviewer (opus max) on the last lines: nothing to fix.** Notes: Recents opened within the first 0.3 to 0.6 s after the unlock would still show old cards for that one opening (as v0.9.47 did).
- **Not tested:** Tj's own tablet, MediaTek's own changes to Android, a tablet that really sleeps between the return and the unlock.

## The keys that leave cards, on the released app code (c13, 52595582138, 19:35Z)
Home, Home, side key in one go: 6 of 8 returns left 8 cards for good (all runs together 14 of 17). In the unlocked side then: as v0.9.47 7 cards on the Recents screen in 3 of 3 sessions, with the repair 0 in 3 of 3. All before / after pairs of the day together: 29 of 29 sessions showed old cards as v0.9.47, 0 of 27 repaired.

## Quickstep begins in the middle of a running return, with the repair (c7, 52581920047)
12 of 12 rounds: every card gone at the latest 0.3 s after Quickstep begins, no push counted as failed. The trial build (android.yml 52582193828, NOT published) passed all unit tests, lint and the signature check.

## Returns, two machines (n2: 52575651242 = v0.9.47, 52575681475 = the repair), median ms until Solitaire is seen
| way | v0.9.47 | repair | the same OLD code ("old") on the two machines |
|---|---|---|---|
| tile, app | 328 | 347 | 807 / 860 |
| tile, notification | 538 | 593 | 2734 / 2830 |
| double Home | 330 | 350 | 721 / 801 |
| PIN, app | 303 | 317 | (rounds that did not clear) |
| PIN, nothing opened | 131 | 153 | 167 / 173 |
| PIN, notification | 465 | 486 | 1134 / 1145 |

At the tablet's speed (n2s: 52575712355 = v0.9.47, 52575742661 = the repair) it is the other way round: tile, app 440 / 387; tile, notification 779 / 708; double Home 518 / 420; PIN, app 457 / 344; PIN, notification 763 / 600. So both differences are the machines, not the code. No push failed in any of the four runs.

The second machine was slower with identical code too (4 to 5 percent on average), but not by quite as much, so this pair does NOT settle it. Plans v1, v2 (order turned round), v1s: `v47` against `new` turn by turn on one machine.

## Findings so far (16:50Z)

- c1 to c4 on v0.9.47's code: about 240 disturbed returns at full speed and at the tablet's speed, no blank card stayed. A start was held back 5 times in 60 bursts of presses, always one start, and the push was fine: probably the helper app's start of the game, not a card.
- Why a card is hardly ever held back (from the source): while our own home or router is the RESUMED screen, our starts pass (`uid != realCallingUid` is false). Only while no screen is resumed (the old one is being paused: 20 to 200 ms, our own busy main
  thread) and a press of Home came after the router's last start are they held. And the press itself flushes what is waiting: Android's start of the router is an allowed start.
- So the chain that leaves cards must be: press 3 -> `stopAppSwitches`, router started by Android (flush) -> cards made while nothing is resumed: held -> `worked` finds none -> `tidy`, fall back, `tidy` -> the router runs and starts the home: the held cards are made now, nobody
  takes them away. Narrow, so "sometimes". Plans c5 (8 presses close together), c5s, c5x (twice as slow as the tablet) look for it.

- 16:55Z, from the source of the Go Recents screen (`TaskAdapter.MAX_TASKS_TO_DISPLAY` = 6): it shows only the six newest cards. So Tj's picture (LinkMeter and five blank cards) means that probably ALL eight or nine cards of a return were still there, not five.
- c4s read: nothing stays.
- **New candidate 4 (the cards live as long as the return works):** `quickWorker` takes the cards away only after the shade step (`shadeDone.await`, up to 45 s of UPTIME: notifications to clear, an app to stop in Settings). If the screen goes off in that time (the tablet sleeps, uptime
  stands still) and Tj comes back with the handshake, the Quickstep session begins with all the cards still in the list. c1 to c5 looked only 6 s after an undisturbed return without notifications, so they could not see this. Plans c6, c6s look at the list three times a second.

- 17:12Z: c3s, c5 read: nothing stays in about 380 disturbed returns in all. Once three starts of a slowed return were held back (c3s, `taps3 +0.05 #3`), and the push was still fine because the next allowed start made them at once. **Repeated presses of Home are not the usual cause.**
- c6 / c6s of 16:49Z hung (a `wait` without a job number in my script waits for the scenario's endless watchdog); started again as c6, c6s, c7, c7s: 52571564990, 52571593460, 52571624623, 52571657899.
- Idea for the fix if candidate 4 is right: take blank cards away when a Quickstep session BEGINS (`Mode.set`, `quickstepBegins`, in the thread that `TaskOrigin.sessionStart` starts anyway). The return itself is not touched, so it cannot get slower; and it holds whatever the reason was why cards were still there.
