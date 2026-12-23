# SB1: the screenshot-button patches match better, a new Solitaire photo on demand, three brightness controls

Tj, 2026-12-23 (verbatim in TASKS.md SB1): a "take a new photo" for the Solitaire patch, the brightness of the
Solitaire / home / lock patches adjustable SEPARATELY, a better colour match for all three; Solitaire's is clearly too
dark, home and lock are "very close". Never the adb helper (it does not run on the tablet and never will). LinkMeter
must not be affected.

## What was wrong (read in the code of v0.9.43 and in Android 10's own source)

1. **What the stock menu does to the screen.** Its background is SystemUI's `ScrimDrawable` at alpha 0.2 (51/255) in
   `SysuiColorExtractor.getNeutralColors()`. That colour is NOT always black: `Tonal.applyFallback` gives `#DADCE0`
   when the wallpaper's hints say "supports dark text", `#202124` when they say "dark theme" (or the system is in
   night mode) and black otherwise. So a pixel p becomes `0.8 * p + 0.2 * colour`: for `#202124` that is
   `0.8 * p + (6, 7, 7)`. It is the same over the lock screen, the home screen and Solitaire, in both rotations.
   Files: `ScrimDrawable`, `GlobalActionsDialog`, `SysuiColorExtractor`, `ColorExtractor`, `Tonal` (android-10.0.0_r2 =
   the tablet's build, identical in r47). The tablet's own measurement of 2026-11-07 (PB12) was scale 0.800, offset
   (6.01, 6.99, 6.98): exactly the `#202124` case.
2. **When the patch missed it.** The patch multiplied its picture by the MEASURED tint only when a lock screen
   measurement fitted this rotation, wallpaper and theme. Otherwise (landscape, a new wallpaper, a measuring that was
   interrupted twice, a tablet that is always in the dark theme, another tablet) it used plain black at 0.80 and lost
   the (6, 7, 7): the patch is slightly too dark, on all three surfaces. Nov 7's words for exactly that error were
   "very slightly too dark".
3. **Solitaire on top of that.** The measurement is stored per rotation, and Solitaire's own photo was taken once, 1.5 s
   after it came in front (a splash screen, a fade-in or a pop-up that dims the board is then in the photo), again
   after every update of the Solitaire app, with no way to ask for a new one.
4. **The two brightness settings acted on all three patches at once** (lock %, home/Solitaire scrim %), so making one
   right made another wrong.

What a screenshot cannot show: a difference made by the panel itself. That is what the three brightness controls are
for.

## What is built

See the sections below (filled in as each part lands).
