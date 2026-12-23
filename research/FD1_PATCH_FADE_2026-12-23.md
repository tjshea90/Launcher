# FD1: the screenshot-button patches follow the screen both ways (2026-12-23)

Tj's words and the boxes: TASKS.md "FD1". Code: `PatchFade`, `TjAccessibilityService` (startClose, closeLookNow, closeNote, learnClose, dialogGone, evaluateScan). Emulator section: `fd` (tools/emulator_scenario.sh), reader: `tools/fd_analyze.py`.

## 1. Every time the screen gets darker or brighter around the patches
Measured on the Android 10 emulator (low-memory setting, 600x1024, animations on). "Curve" is Android 10's own code (GlobalActionsDialog, android-10.0.0), checked against the trace of SystemUI's animator.

| what happens | how the screen changes | what the patch did in v0.9.44 | now |
|---|---|---|---|
| side key: the stock menu opens (lock, home, Solitaire) | 20 % darker in 300 ms, fast then slow | follows from the dialog's own window event; good (Tj: "perfect") | unchanged |
| menu closes: tap beside the card | brighter in 300 ms, slow then fast: half of it in the last 40 ms | started 40 ms late on purpose, kept 10 % until the window was gone, and stood still while node scans ran: 2 to 5 frames | follows every display frame |
| menu closes: a pull-up over the open menu (the first pull-up for the PIN) | the same: the dialog takes the touch and treats it as a tap when the finger lifts | the same fault: this is the "flash on the PIN pull-up" | the same cure |
| menu closes: a tap on the hidden Screenshot spot (our own BACK) | the same | late, no stall (12 frames) | exact |
| menu closes: Home key (close-system-dialogs broadcast) | the same | late, no stall | exact |
| menu closes: Back | the same | NO sign: dark for the whole 300 ms, then a jump | see section 4 |
| PIN pad pulled up, menu closed (fast, slow, from the bottom edge) | the lock screen gets much darker with the finger | gone at the finger's DOWN, before the first darker frame: 0 flash frames in 6 of 6 films | unchanged |
| PIN pad put away | brighter again | returns about 0.7 s after the pad is gone | unchanged |
| notification panel, folders, apps, Recents | scrims and windows of their own | the patch is away (BY1c, CX1, HS7; sections fl, gm, hm) | unchanged |

## 2. The cause of both faults (one cause)
When the menu closed, every event of the closing dialog started the usual node scan ("is the menu still there?"): three per closing, 20 to 260 ms together on the emulator (the tablet's own report: 28 ms each on average, 563 ms at most). A scan
blocks the one thread that also draws the patch, and it runs on SystemUI's drawing thread. One film of v0.9.44, over Solitaire: the patch drew at 17, 34, 50, 67 and 134 ms after the tap, then nothing until 350 ms, when the screen
beside it was already bright. On top of that the fade-out was modelled for the slow emulator: 40 ms late, with a floor of 10 %. The fade-IN never had this fault because the scans wait for its end since AZ1.

## 3. The cure
1. **No node scan while the stock menu fades out** (startClose -> deferWork, evaluateScan returns early). Nothing is lost: until 440 ms after the sign a scan could not end the fade-out anyway. The window's removal event ends the wait early
   (dialogGone), the safety timer (490 ms, as before) ends it if that event never comes.
2. **The exact start.** Android 10's ValueAnimator takes the time of the first display frame after `start()` as its zero, and display frames have the same times in every process: `PatchFade.firstFrameAfter` computes it from the click's time
   and any frame of our own.
3. **This device's own delay is measured, not guessed.** When the first frame of the stock fade-out takes longer than two display frames, ValueAnimator moves its start (commitAnimationFrame): 25 to 85 ms on the emulator's software renderer.
   Nothing says so while it runs, but the dialog's window goes away when the fade-out ends, so the last five closings tell (`PatchFade.startDelay`: second smallest, minus 17 ms, below 12 ms = 0, at most 80 ms). In memory only.
   The tablet's log of 2026-11-10 fits "window gone about 314 ms after the click", which means no delay there.
4. **The report says it**: "last fade-OUT (FD1)": how long the stock menu took to go, how many frames the patch drew, the worst gap, the delay in use.
