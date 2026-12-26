# CHECKPOINT (SO1, written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-26T03:31:56Z · **Branch:** `claude/solitaire-return-speed` (mirrored to `main`) · **builds on:** `bbba8fe4` (this checkpoint is the commit after it)

## Just done
SO2: v0.9.47 / code 86 RELEASED (android.yml 51890390269 on 9707b48f), recorded; HANDOFF, TASKS, study and tablet steps are current

## Do this next
nothing to build: wait for Tj's look on the tablet (TASKS SO2f, research/SO2_TABLET_STEPS.md); if it is still slow, take his tablet report in with tools/tablet-intake.sh

Everything else a new session needs (Tj's words, runs under way, switches, how to build / run / read the tests): `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`, section "State". Boxes: TASKS.md, SO1f to SO1i.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The SO1 session runs without the autosave hooks: it saves with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  bbba8fe4 record v0.9.47 (code 86): SO2: the way back to Solitaire no longer waits for Swell or mail: Launcher reads Android's own notification list, switches 
  9707b48f SO2: gate closed: section x green in every repeat
  63416e05 SO2: plan k6 (Swell 1.1): 2.4 s -> 0.45 s, nothing left
  bf29ec21 tools: the setup screen's Do everything check says why when it does not end
  37ceb24c SO2: plan k6: Swell 1.1, released today by another session of Tj's, against v0.9.47
  6db2a493 Version lines v0.9.47 / 86; k5 read: Swell on and mail waiting 5.2 s -> 1.4 s at the tablet's speed, nothing left in the panel
  3d0b6c38 SO2: handoff entry
  394e1f58 SO2: k4 read: the real Swell is switched off by its button, Solitaire seen after 0.46 s instead of 2.5 s (full speed); k2 read: with mail waiting 4.4
  e3daf1eb SO2: k3 read: Swell's button was never found (Android's search stops at the edge of a notification), so v0.9.47 would have gone to Settings every tim
  5877b984 SO2: the review's findings repaired (the cover takes taps while the panel is open over the game; no search for a button when nothing is left; what is
```
