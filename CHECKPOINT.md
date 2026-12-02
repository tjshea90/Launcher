# CHECKPOINT 1809 — read me first, then TASKS.md

**Written:** 2026-12-02T21:25:01Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-234acee5-pbd8kp` · **builds on:** `9e06fc9e` (this checkpoint is the commit after it)

## Just done
DH1e: Tj said YES to releasing v0.9.25 (Music 402)

## Do this next
ship v0.9.25: (1) bash tools/gate.sh 9dfad91b to see which emulator sections the eleven/ change needs (expect mu); dispatch those via emulator.yml; (2) bash ship.sh "v0.9.25: Music playlist crash fix (eleven 402)"; (3) android.yml full_build=true; (4) get_release_by_tag; (5) bash tools/record-release.sh v0.9.25 only after green; (6) Release link to Tj. Launcher product code must stay identical (version lines only).

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M TASKS.md

## Last ten checkpoints
```
  9e06fc9e ckpt 1808: DH1 DONE in code: music app playlist crash fixed + hardened in eleven/ only 
  7112fd98 ckpt 1807: DH1: 6 Robolectric playlist tests green (open empty / with songs / tab+bind 
  f5e940cc ckpt 1806: DH1b: PlaylistDetailFragment fixed (views first, loader last), 6 Robolectric
  a94c697a ckpt 1805: DH1a: crash REPRODUCED in Robolectric (NPE PlaylistDetailFragment.onCreateLo
  ce633215 ckpt 1804: DH1a root cause 1 found+written: PlaylistDetailFragment.initLoader before se
  54e7a0f6 ckpt 1803: DH1 written: Tj's music-app playlist crash (eleven/ only, launcher untouched
  9dfad91b ckpt 1802: DG1 SHIPPED: Release v0.9.24 (code 63) android.yml run #65 green, recorded i
  7fe4c72f ckpt 1801: DG1: ship.sh v0.9.24 (code 63) pushed d822fdb7 = main; android.yml full_buil
  d822fdb7 ckpt 1800: gated v0.9.24 (code 63) and pushed it: the handoff self-test, the full unit 
  09628a02 ckpt 1799: DG1h: gate green after reruns (874 mu, 875 cs, 876 control mu); LESSONS DG1 
```
