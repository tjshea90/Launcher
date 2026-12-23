# CHECKPOINT 6218 — read me first, then TASKS.md

**Written:** 2026-12-23T11:38:50Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/patch-fade-both-ways` · **builds on:** `9639478f` (this checkpoint is the commit after it)

## Just done
v0.9.45 (code 84) gated and its build started: android.yml 51322590181 on main 9639478f (FD1: the patches follow the screen when the power menu closes)

## Do this next
when run 51322590181 is green: check the Release v0.9.45 exists, then bash tools/record-release.sh v0.9.45 "<note>", tick TASKS FD1f, HANDOFF FD1 line -> RELEASED

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  bf88abd3 ckpt 6203: FD1 step 1 (measuring only, nothing decided): PatchFade.firstFrameAfter + a 
  a5c6a43e ckpt 6201: v0.9.44 (code 83) released and recorded: SB1 patches match (menu tint), thre
  f9ea2620 ckpt 6199: SB1 gate on 118dd83d: n+hf x8 (0 misses, before 4 of 8), sb 24/0, pt 31/0, h
  9c0ebe01 ckpt 6195: sb: lock patch +0.01 levels; the light test wallpaper was refused as a menu 
  54389a69 ckpt 6193: section sb made sturdy (home phases without Solitaire mode, lock photo witho
  4b8ef26c ckpt 6192: SB1 emulator run 2: the bug is reproduced on Android 10's own menu (-6.77 le
  e90c96be ckpt 6191: v0.9.44 (code 83) version lines, design note and HANDOFF entry for SB1
  ed63541d ckpt 6190: SB1 review fixes (settle counted from the unlock, menu check before the phot
  a896f4d9 ckpt 6189: SB1 emulator section sb (dark / light wallpaper, stand-in board, new photo b
  2bff7496 ckpt 6188: SB1 code: StockScrim (worked-out tint), PatchTone (3 brightness values, volu
```
