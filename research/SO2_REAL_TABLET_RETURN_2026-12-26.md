# SO2: why the double Home was still slow on the tablet, and why Outlook's notification stayed (2026-12-26)

Tj (2026-12-26 00:42Z and 00:45Z, verbatim): "it still took a long time to return to the custom launcher using the double home tap even though the last update was supposed to speed it up. It also left Microsoft outlook notifications in the notification panel" / "I was either in kestrel or linkmeter and it took about 5 seconds to get to solitaire and it had an outlook notification".

## State (keep current: a new session reads this first)

v0.9.47 (code 86) is RELEASED: 2026-12-26 03:31Z, android.yml 51890390269 on 9707b48f (app code = 394e1f58). Nothing is running. Open: only Tj's look on the tablet (`research/SO2_TABLET_STEPS.md`). If he says it is still slow or mail stays: ask for a tablet report made soon after, `bash tools/tablet-intake.sh <file>`, then compare its `RESET times`, `RESET plan` and `TIDY` lines with the tables below.

## The tablet's own report (research/tablet/2026-12-26, the return Tj wrote about: 2026-12-25 19:30:15 New York time, v0.9.46)

| time | what |
|---|---|
| 19:30:14.8, 15.0 | the two Home presses |
| 15.74 | "plan: Solitaire first" (fast so far); all apps are asked to close at about this time, Outlook among them |
| about 16.3 | "Clear all" pressed |
| **16.94 to 22.49** | **Settings, App info of `com.tj.swell`: 3.4 s until its Force stop button could be pressed, 5.6 s in all** |
| **20.55** | **Outlook posts two notifications (a message and its heading)**, about 4 s after "Clear all"; the VPN had gone off at 15.1 and the Wi-Fi at 16.4 |
| about 23 | Solitaire is on the screen: 8 s after the double Home |

- **Swell** (repo tjshea90/Swell, `SwellService`) runs a foreground service with an ongoing notification for as long as it is switched on, whatever happens to its card. So every return with Swell on ends in Settings, and Android's own list
  does not change that: it really holds on. Its notification has a "Turn off" button (`getService`, no screen) that ends the service at once. `OffSwitch` keeps that button when the notification is heard and presses it at the start of the
  return; not heard (quiet, or the launcher's process is newer): the real button is pressed in the panel; Settings only when neither helped. Difference for Tj: after a forced stop Swell came back on by itself when it was opened; after
  "Turn off" it has to be switched on again (its level is remembered). Better still would be a Swell that pauses by itself in the custom launcher: a change to Swell, needs Tj's word.
- **Outlook** was in the background and not the app that was left. INFERRED, not seen inside Outlook: the return closed its process, then "Clear all" told it that its notification was dismissed, so Android started it again, and a starting mail
  app shows its unread mail. New mail over the net is unlikely (Wi-Fi off 4 s before). Force-stopping it would keep it quiet, but it costs 5 s and no mail would be announced until Outlook is opened again.
- The report does not say whether Android's list has the wording `PanelList` expects on this tablet (never seen there). When it cannot be read the return works as v0.9.46 plus (2) and (3); the report's new line says which it is.

## Run 51873633583 (plan k1, v0.9.45 = "old" against v0.9.46 = "new", emulator, mail and one silent notification in the panel)

- **v0.9.46 leaves the mail in the panel: 9 of 9 rounds at full speed** (Kestrel's way, left twice, LinkMeter), and at about the tablet's speed in part of the rounds. It pressed "Clear all", but the wrong one: the panel holds
  `btn_clear_all` ("Clear all silent notifications", the X of the silent part) ABOVE `dismiss_text` ("CLEAR ALL"), fact 3 below, now seen. The mail app is then sent through Settings as well. So this is a second, proven cause for a mail
  notification that stays; it can be what happened on the tablet too whenever a silent notification that can be cleared is there.
- Seen after (ms, medians): Kestrel's way 1969 old, 3360 new; left twice 1897 / 3340; LinkMeter 1943 / 3327: with mail and a silent notification v0.9.46 was SLOWER than v0.9.45.

## Run 51876197064 (plan k2, commit f0be469d: v0.9.46 = "v46" against the new way of reading Android's own list), about the tablet's speed, double Home, Tj's settings; ms until Solitaire is seen, medians

| left app | mail in the panel: v46 / new | nothing but LinkMeter's line: v46 / new |
|---|---|---|
| like Kestrel, left for the first time | 4363 / **1092** | - / 677 |
| like Kestrel, left once before | 4391 / **1140** | 4335 / **673** |
| LinkMeter, Kestrel left before | 4349 / **1104** | 1061 / 699 |
| an ordinary app | - | 1070 / 734 |
| an app whose service stays (no button of its own) | - | 3072 / 2857 |

Every mail notification gone in every round of the new version; a panel longer than the screen (12 rows) 850 / 717 at full speed. The 4.4 s are a visit to Settings for an app that only showed mail, or whose service had ended with its card.

## Run 51875710874 (plan k3, commit 73b9798b), the REAL Swell 1.0 and a mail app that shows its unread mail again when it is started

- Mail that comes back 1.3 s after the return: cleared once more in 8 of 8 rounds, black for 0.18 to 0.31 s (`clearLate`). Mail app awake while it is cleared: nothing comes back.
- **Swell's button was never found: 5.7 to 6.1 s through Settings, slower than v0.9.46 where Swell had not been heard (1.0 s, Swell stays on).** Cause: `findAccessibilityNodeInfosByText` on the panel does not look into a notification's
  content (SystemUI marks it as a root namespace). Repaired in e3daf1eb: the rows are walked node by node, and Swell is never sent through Settings (when its button cannot be pressed it stays on).

## Runs 51881630876 (k4) and 51883491971 (k5, commit 394e1f58 = the code of v0.9.47), the REAL Swell 1.0, double Home, Tj's settings

| about the tablet's speed, medians (ms until Solitaire is seen) | v0.9.46 | v0.9.47, Swell was heard | v0.9.47, not heard (button in the panel) |
|---|---|---|---|
| Swell on | 4884 | **780** | **1211** |
| Swell on and Outlook-like mail waiting (the tablet's case) | 5159, **the mail stays in 5 of 5 rounds** | **1418**, nothing left | **1553**, nothing left |

Full speed: 2543 / 455 / 586. Tj had said "about 5 seconds ... and it had an outlook notification": the emulator shows the same with v0.9.46. (Emulator times at a speed set by the time Recents takes to clear; never promised as tablet times.)

## Run 51887134293 (plan k6, commit 37ceb24c): Swell 1.1, released 2026-12-26 02:18Z by another session of Tj's (swiping its card away switches it off and ends it), full speed, double Home, Tj's settings; ms until Solitaire is seen
| Swell's screen was left | v0.9.46 | v0.9.47 | v0.9.47, its notification not heard |
|---|---|---|---|
| a moment ago (its card counts as swiped away: it ends itself) | 2487 | 426 | 466 |
| more than a minute ago (Swell takes a trimmed card for Android's own tidying and stays on: the panel's button is needed) | 2337 | 451 | 866 |

Nothing left behind in any round; v0.9.46 went through Settings every time with Swell 1.1 too. So Swell 1.1 needs no change for this, and after a return it is off, as Tj now wants it when its card goes. Lines: research/so2-results/k6-51887134293.txt.

## The gate (commit 394e1f58; ids in research/so2-results/gate-runs-final.txt)

14 runs of the ordinary checks, three of them with the token `panel` (the grants the tablet has) and "Solitaire first" on. Red once and green when repeated (or green in the other runs of the same commit), each a different check, none in the changed
code: CS-A1 (after a native crash of the emulator's own library), CS-D2 (cards that would not go in the on-screen clear, unchanged code), AC8 (red once in v0.9.46's gate too), DM1e (key filter), and in section x the setup screen's
"Do everything" (red in 2 of 7 runs, then green in 14 of 14 repeats, and on v0.9.46; not explained, the check now logs why). TD5d was red since v0.9.45 for its wording only; the check is corrected and green.
Review by a fresh reviewer: one must-fix and four smaller findings, all repaired in 5877b984.

## What it does not do

- Swell is OFF after a return (as before) and has to be switched on again by hand. That is how Swell 1.1 behaves anyway when its card is swiped away (Tj's wish of 2026-12-26 01:05Z), and the return empties Recents.
- An app that keeps a service running and has no button known here still goes through Settings (3.0 s on the emulator, about 5 s on the tablet). Seen on the tablet so far: Termux, once.
- Mail that comes later than 20 s after the return stays until the next unlock or return (the tablet's Wi-Fi is off by then).
- What Outlook does inside is inferred from the tablet's times, not seen.

## Facts from the code (read, not measured)

1. **The stand-in for Kestrel in SO1 was wrong.** Real Kestrel G (repo tjshea90/Browser, `KeepReadyService`, class comment KH1 / AUD1a) asks for its "keep the page ready" service **2.5 s after** it was left (`START_DELAY_MS` on Android 10), not in `onStop`; it drops that wish when its screen is destroyed first; and it **ends the service itself when its card is removed** (`onTaskRemoved`, `onDestroy` finishing) and the process 2 s later. The push of "Solitaire first" removes the card. So a Settings visit for Kestrel is never needed. The stand-in posted at once in `onStop` and stayed until it was force-stopped.
2. What v0.9.46 does all the same: `quickWorker` waits for the notification of an app that asks for a foreground service and is not known yet (every update of Kestrel makes it unknown again), or that is known as LATE (0.9 s at least, then until its screen stopped + 0.6 s). And when Kestrel's notification was heard at any time in the session (it was left for more than 2.5 s once), Kestrel is on the "heard since the last return" list: after "Clear all" the shade closes itself, `iconsLeft` finds no icon of Kestrel BEFORE the press any more (the service ended with the card) and `QuickReturnRules.stillThere` counts "no icon before" as "still there": Kestrel is force-stopped through Settings, about 4 s on the tablet.
3. **"Clear all" can press the wrong button.** `pressInRoots` takes the first node whose text or description STARTS with "clear all". Android 10's shade has a header "Silent notifications" with an X whose description is "Clear all silent notifications" (shown when a silent notification can be cleared). It stands above the real "Clear all". If it is pressed, only the silent ones go; a mail notification stays. To be proven on the emulator.
4. `iconsLeft` looks only at apps that were HEARD. While "Quiet while unlocked" is on no notification is heard, so a mail that came in that time and was not cleared is not noticed at all.
5. v0.9.45 force-stopped the apps that were heard (two at most) even when their notification was gone; v0.9.46 only closes them. A mail app that is only closed can post again (push).
6. The tablet has both grants that let the launcher read Android's own list (`dumpsys notification`): DUMP and PACKAGE_USAGE_STATS (TASKS CC1c, 2026-11-13). Emulator probe `nh` (run 46180340517): 27 ms. `--dump-priority CRITICAL` prints the list alone. So the launcher can KNOW what is there instead of guessing from sounds and icons.
