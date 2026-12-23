# FD1: the screenshot-button patches follow the screen both ways (2026-12-23)

Tj's words and the boxes: TASKS.md "FD1". Code: `PatchFade`, `TjAccessibilityService` (startClose, closeLookNow, closeNote, dialogGone, evaluateScan). Emulator section: `fd` (tools/emulator_scenario.sh), reader: `tools/fd_analyze.py`.

## 1. Every time the screen gets darker or brighter around the patches
Measured on the Android 10 emulator (low-memory setting, 600x1024, animations on). "Curve" is Android 10's own code (GlobalActionsDialog, android-10.0.0), checked against the trace of SystemUI's animator.

| what happens | how the screen changes | what the patch did in v0.9.44 | now |
|---|---|---|---|
| side key: the stock menu opens (lock, home, Solitaire) | 20 % darker in 300 ms, fast then slow | follows from the dialog's own window event; good (Tj: "perfect") | unchanged |
| menu closes: tap beside the card | brighter in 300 ms, slow then fast: half of it in the last 40 ms | started 40 ms late on purpose, kept 10 % until the window was gone, and stood still while node scans ran: 2 to 5 frames | follows every display frame |
| menu closes: a pull-up over the open menu (the first pull-up for the PIN) | the same: the dialog takes the touch and treats it as a tap when the finger lifts | the same fault: this is the "flash on the PIN pull-up" | the same cure |
| menu closes: a tap on the hidden Screenshot spot (our own BACK) | the same | late, no stall (12 frames) | exact |
| menu closes: Home key (close-system-dialogs broadcast) | the same | late, no stall | exact |
| menu closes: Back on the navigation bar | the same | NO sign: dark for the whole 300 ms, then a jump | follows (the click on the button is the sign) |
| PIN pad pulled up, menu closed (fast, slow, from the bottom edge) | the lock screen gets much darker with the finger | gone at the finger's DOWN, before the first darker frame: 0 flash frames in 6 of 6 films | unchanged |
| PIN pad put away | brighter again | returns about 0.7 s after the pad is gone | unchanged |
| notification panel, folders, apps, Recents | scrims and windows of their own | the patch is away (BY1c, CX1, HS7; sections fl, gm, hm) | unchanged |

## 2. The cause of both faults (one cause)
When the menu closed, every event of the closing dialog started the usual node scan ("is the menu still there?"): three per closing, 20 to 260 ms together on the emulator (the tablet's own report: 28 ms each on average, 563 ms at most). A scan
blocks the one thread that also draws the patch, and it runs on SystemUI's drawing thread. One film of v0.9.44, over Solitaire: the patch drew at 17, 34, 50, 67 and 134 ms after the tap, then nothing until 350 ms, when the screen
beside it was already bright. On top of that the fade-out was modelled for the slow emulator: 40 ms late, with a floor of 10 %. The fade-IN never had this fault because the scans wait for its end since AZ1.

## 3. The cure
1. **No node search while the stock menu fades out** (`startClose` -> `deferWork`, `evaluateScan` returns early). Nothing is lost, only postponed: until 440 ms after the sign a scan could not end the fade-out anyway. The window's
   removal event ends the wait early (`dialogGone`; the postponed work runs 40 ms later), the safety timer (490 ms, as before) ends it if that event never comes. PIN-pad events, the finger-down event and the unlock-key tracking never waited
   for scans and do not wait now.
2. **The exact start.** Android 10's ValueAnimator takes the time of the first display frame after `start()` as its zero, and display frames have the same times in every process: `PatchFade.firstFrameAfter` computes it from the sign's time
   and any frame of our own. No waiting time, no floor. Tj's timing nudge in Launcher control still counts.
3. **The signs.** A tap or pull-up (click in the dialog), our own BACK and Back on the navigation bar (a click in another SystemUI window: the full-screen dialog lets no other touch through) are exact. Home and Recents only ask the system to
   send the broadcast the dialog obeys, so that broadcast restarts the fade (`PatchFade.takesSign`).
4. **The second pull-up.** A finger that comes down again while the menu fades out is remembered: the patch does not rest in front of the lock screen that starts moving.
5. **The report says it**: "last fade-OUT (FD1)": how long the stock menu took to go, how many frames the patch drew, the worst gap, node searches meanwhile.

### Tried and dropped
- A start delay learned from the window's removal time (commit 18127004). It rested on the idea that ValueAnimator moves its start after a slow first frame (`commitAnimationFrame`). The code for that is in Android 10, but nothing calls it
  (`addOneShotCommitCallback` has no caller in the bytecode). The emulator's fade-out ends late only because its last frames come late. The learned delay made the patch 8 to 14 % darker; found by the fresh review.

## 4. Numbers (emulator; "darkest" = the worst display frame, percent of the screen's brightness, median of the films)
| | v0.9.44 | v0.9.45 |
|---|---|---|
| tap or pull-up, full size (the emulator drops frames there) | -15.2 % (worst -20 %), off by 3 % or more for 134 ms, 4 frames, 180 ms of node searches | -4.4 to -6.3 % in six runs (lock, home, Solitaire, two rounds), off for 17 to 33 ms, 9 to 13 frames, none |
| tap or pull-up, quarter size (drawn in time, like a tablet with a GPU) | -4.4 % (worst -7.3 %), 33 ms, 22 ms of node searches | -0.1 %, 0 ms, 18 frames, none (24 of 24 closings on home and Solitaire); lock screen -1.6 %, 0 ms, 17 frames (12 of 12) |
| Back on the navigation bar | not followed at all: -20 % until the window is gone | followed like a tap |
| two quick pull-ups (the first closes the menu, the second brings the PIN pad) | not filmed | no flash frame in 2 of 2 films |
| PIN pull-up with the menu closed | 0 flash frames in 6 films | the same |

Not followed on purpose: a hardware / injected Back key (no sign exists; the tablet has none), a pull-up from the navigation bar on the lock screen (the menu stays open), Home or Recents over Solitaire (the game leaves the screen, its patch goes with it).

What is left at full size is the emulator's own stall (software drawing plus the film recorder on 4 shared cores): the weakest film (lock, pull-up, -16.8 %) had 217 ms without any frame of ours and no work of ours in the log. Where the emulator
draws in time nothing is left. So the small-size run (`fd,fdsmall,fdhome,fdsol` and `fd,fdsmall,fdlock`, device=go) is the precise one; the full-size runs only guard against big regressions.

Cost: nothing runs while no menu is open (no new timer, listener or setting; the change sits in handlers that already ran). During a fade-out: 18 small redraws of the patch instead of 3 node searches.

## 5. Reviews
Two fresh reviewers who had not written it, 11 findings, each checked in the code first. Fixed: the learned start delay (wrong, dropped); Home's click taken as the exact sign (the broadcast is); a dark patch over the PIN pad when a tapped menu was still
leaving; the second quick pull-up; the report line missing when a scan ended the fade-out; tests that did not test their claim; dead code and wrong comments. Left: a tap on the volume panel over an open menu counts as a sign (the patch is up to
0.35 s too light, the entry stays covered).

## 6. Not tried on the tablet
Everything above is the emulator. The tablet's own report now has the "last fade-OUT (FD1)" line: read it first if the patch still differs. Its log of 2026-11-10 fits the model (window gone about 314 ms after the click, 19 to 20 frames per 300 ms fade).
