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

## What is built (v0.9.44)

**1. The tint is never left out any more** (`StockScrim`, `TjAccessibilityService.reloadScrim`). The look of the open
patch is, in this order: the measurement of this very lock screen (as before) / a measurement of the same wallpaper in
another rotation / the tint worked out from the wallpaper's colour hints and the theme, exactly as SystemUI does it /
the old plain 0.80. No screenshot, no permission, no helper. The hints are read once at the helper's connect and when the
wallpaper changes (worker thread; `getColorHints` is hidden in Android 10, the Parcel of the public object is read
instead) and kept with the wallpaper's id (`patch_wall_hints`). When the lock screen is measured, and how often, did
not change (`scrimExact` / `scrimStored` decide that, never the worked-out look). With "Measure the menu's real
dimming" OFF the worked-out look is used; it used to be the plain 0.80. Hidden switch `patch_stock_tint`: ON in the
app, OFF in debug builds.

**2. Three brightness values** (`PatchTone`: `patch_tone_lock` / `_home` / `_sol`, -40..40 %, steps of 1 %). They count
while the menu is OPEN; at rest the lock and home patches are the real pixels and stay exact. A patch without a value
of its own keeps the exact product of the two older shared settings (`patch_dim_pct`, `patch_scrim_pct`, no rows any
more), except where the tint is new (then the old correction had made up for the missing tint: 0 %).
Rows: Launcher control > Power menu (side key).

**3. The volume keys set it by eye** (row "Set the patch brightness with the volume keys (15 minutes)"): while the
power menu is open over a visible patch, Volume up / down change THAT patch by 1 % at once, a held key repeats. The
keys are consumed only then; the key filter is installed only for these 15 minutes (`patch_tune_until`).

**4. "Take a new photo of Solitaire"** (same group; `sol_photo_ask` = tries left, 3). Taken once Solitaire has been in
front, unlocked, for 8 s; the old photo stays in use until the new file is complete; no daily limit for a photo that
was asked for; a short message says it is saved. The automatic photos (first one, after an update of the Solitaire app)
now wait the same 8 s instead of 1.5 s.

## Decided against

- Measuring the dimming over Solitaire by itself (the menu opening by itself over the game, two flashes): the scrim is
  the same over every screen (source), the lock measurement and the worked-out tint cover it, and the volume keys cover
  whatever is left.
- A tap on the patch to change it: a tap outside the stock dialog closes the menu.

## Limits, on purpose

- While music with cover art is on the lock screen SystemUI uses a black tint; the patch does not know that.
- SystemUI learns a new tint when the LOCK wallpaper (or "both") is set, or at a restart. A new HOME wallpaper on a
  tablet that never had a wallpaper file (a fresh emulator) shows the old tint until the next restart.
- Sideways, the emulator's stock menu lays its buttons out in a row at the top; the patch covers the BOTTOM slot of the
  upright column (every version so far). Whether the tablet does the same is unknown; Tj has never mentioned it.

## Checked

- `StockScrimTest`: the worked-out look equals the tablet's own measurement of 2026-11-07 within 0.05 levels.
- Emulator section `sb` (own stand-in board, dark and light wallpaper; run 51276595350, 24 PASS). Levels of 255 between
  the patch and the darkened screen beside it: without the tint (= every version before) -6.77; home dark +0.02, home
  light +0.05, Solitaire stand-in -0.02 / 0.00, lock +0.01 / +0.24. The stock menu's own tint, measured beside the
  patch: 6 / 7 / 7 on a dark wallpaper, 44 / 44 / 45 on a light one = exactly the worked-out values.
- Triage worth remembering: section `hf` after `n` (and DM1e in `n`) missed in 4 of 8 runs on this branch and in 0 of 6
  on v0.9.43. The sections replace `tj_features.xml` while the app runs; the first version of SB1 stored "nothing is
  known about the tint" at every start of the helper, and that late write put the app's older copy back over the test's
  file. The line is no longer stored when there is nothing to say. A new stored line written at a helper start brings
  this back: write only what changed AND matters.
- LinkMeter: nothing the two apps share was touched (VpnOff, VpnOffRules, PocketRules, PocketReturn, ReturnReset,
  ProfileSession, the manifest and its permissions, the Solitaire helper: identical to v0.9.43).

## Only the tablet can prove

1. That the three patches are invisible to the eye there. If one is not: the volume keys, on that screen.
2. The new photo of the real Solitaire (press the button, open Solitaire, wait 8 s, one flash).
