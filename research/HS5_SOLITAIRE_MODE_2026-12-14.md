# HS5 — Solitaire mode and the Solitaire patch (v0.9.36, code 75) — branch build, NOT released

Branch `claude/high-effort-task-yckvme`, started from the v0.9.35 tag commit `26ab38b8` (+ doc-only commits: INBOX / OUTBOX / the v0.9.35 BUILDLOG record).
`main` was NOT updated by this work (the main mirror was switched off locally only, `git update-index --skip-worktree tools/MIRROR_MAIN`; the committed file still says `on`).

## Why Solitaire did not show up in v0.9.35 (root causes, from the code)
1. The plans' Solitaire part was never built: v0.9.35 = HS4 only (double Home = tile path). TASKS HS4b says so ("NOT BUILT in v0.9.35").
2. `ReturnReset.autoOpenWanted` = `!cleanStart && startup_open`: release default clean start = ON, so the lock preparation and the boot / restart start never opened Solitaire.
3. `ReturnReset.run`: `clean = cleanStart || pocket || tidy`; tidy is ON by default in release for the tile and (since v0.9.35) double Home, so every ending was `settleHome`, never `openApp`.
4. `openApp` itself returned to the home when clean start was ON (`if (cleanStart(c)) { settleHome(c); return; }`).
5. The plain PIN unlock of a custom session only hid the cover (no Solitaire at all).
6. With the clean start, the clean-up's target was `null`, so nothing protected Solitaire from the force-stop / Recents removal.

## Why there was no Solitaire patch
`patchTarget()` knew two real-pixel flavours only (lock screen, custom home). Over any app (Solitaire included) `cardWanted()` was true: the full replacement card, no Solitaire picture, no store, no calibration.

## What v0.9.36 does (switch "Solitaire mode", Launcher control, default OFF; OFF = v0.9.35)
- Ending: tile, double Home, the other return methods, the Launcher-control return, a plain PIN unlock (ends a Quickstep session, first unlock after boot, or a plain unlock of a custom session), boot and launcher restart -> Solitaire, started WITHOUT the window animation, never started twice when already in front.
- Clean-up keeps running (tidy, pocket, Recents, notifications, radios) but never closes Solitaire (guard, killApps, the hidden-app sweep). Without the shell helper the on-screen Recents "Clear all" still closes Solitaire's task, so Solitaire comes back by a cold start at the end, behind the black cover; the cover goes as soon as Solitaire is confirmed in front.
- The power-menu prime is skipped (it needs the home in front); the reset cover is plain black instead of the picture of the home.
- Patch: a third flavour of the accessibility patch. When Solitaire is in front (custom mode, unlocked, power menu mode "hide Screenshot"), the window over the Screenshot slot is pre-created with a stored crop of Solitaire (`SolitaireShot`) and shown ONLY while the menu is open (never resting over the live game), with the same open look / fade / tap rule as the home patch. No crop (yet) = the card over the whole panel (the Screenshot button never shows).
- Calibration: once, when Solitaire has been in front 1.5 s with the menu closed: one system screenshot (one visible flash), the slot region is cut out, the screenshot is deleted from the gallery. At most 3 tries a day, 60 s apart. A crop is refused when the region is not one colour (cards / animation there): then the card is used and it is tried again the next day.

## Only the tablet can prove (what to check)
1. Launcher control: switch "Solitaire mode" ON (it is under "Open Solitaire automatically"); power menu mode must be "hide Screenshot"; "Allow wallpaper access" must be granted (the screenshot is read through the media store).
2. Return tile from Quickstep: ends with Solitaire full screen (no slide), tidy still closes the other apps; time from tap to Solitaire.
3. Double Home from Quickstep: the same.
4. Plain PIN unlock (no handshake): Solitaire in front right at the unlock. Handshake unlock: still Quickstep.
5. Restart the tablet, then unlock: Solitaire. Force-stop the launcher, press Home: Solitaire.
6. First time Solitaire is in front: ONE screenshot flash about 1.5 s later; Launcher control line "Patch: ... SOLITAIRE PATCH CALIBRATED (WxH)".
7. Side key over Solitaire: the Screenshot entry is hidden by a Solitaire-coloured patch, no flicker, no seam; a tap on the hidden spot closes the menu. If the line says "Solitaire shows cards or moving content ...": the card covers the whole panel instead (tell Claude the spread numbers; the limit is `SolitaireMode.UNIFORM_MAX_SD` = 14).
8. Switch OFF: everything as in v0.9.35 (home ending, no patch over apps).
9. Known costs: Solitaire is started behind the lock at every locked wake while the switch is ON (as the old "Open Solitaire automatically" did); a handshake into Quickstep may then show a Solitaire card in Quickstep's Recents. The home patch window is rebuilt after Solitaire (not kept hidden while Solitaire is in front).
