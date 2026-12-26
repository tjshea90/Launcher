# CHECKPOINT (SO1, written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-26T02:56:21Z · **Branch:** `claude/solitaire-return-speed` (mirrored to `main`) · **builds on:** `3d0b6c38` (this checkpoint is the commit after it)

## Just done
Version lines v0.9.47 / 86; k5 read: Swell on and mail waiting 5.2 s -> 1.4 s at the tablet's speed, nothing left in the panel

## Do this next
SO2: release v0.9.47 (android.yml, full_build=true, on main's newest commit once CI is green), then tools/record-release.sh, HANDOFF, report to Tj. If BUILDLOG.md already ends with v0.9.47: only Tj's look on the tablet is open (research/SO2_TABLET_STEPS.md).

Everything else a new session needs (Tj's words, runs under way, switches, how to build / run / read the tests): `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`, section "State". Boxes: TASKS.md, SO1f to SO1i.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The SO1 session runs without the autosave hooks: it saves with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  3d0b6c38 SO2: handoff entry
  394e1f58 SO2: k4 read: the real Swell is switched off by its button, Solitaire seen after 0.46 s instead of 2.5 s (full speed); k2 read: with mail waiting 4.4
  e3daf1eb SO2: k3 read: Swell's button was never found (Android's search stops at the edge of a notification), so v0.9.47 would have gone to Settings every tim
  5877b984 SO2: the review's findings repaired (the cover takes taps while the panel is open over the game; no search for a button when nothing is left; what is
  6d9e29c4 SO2: an app that was switched off is closed like the others
  f0be469d SO2: token panel: the ordinary checks with the grants the tablet has (the return reads Android's own list)
  c1a0eb3d SO2: two edge cases (the panel that stays open for Clear all; a return whose game was never seen in front)
  73b9798b SO2: Swell is switched off by its own button instead of through Settings; a mail app is not closed while its notification is cleared, and what it pos
  412b2e88 tablet report 2026-12-26 (taken in with tools/tablet-intake.sh): the return at 19:30:15 took 8 s, 5.6 s of it a visit to Settings to force-stop Swell
  5db63547 SO2, first version of the fix: the return reads Android's own notification list (PanelList), opens the panel only when something can be cleared, pres
```
