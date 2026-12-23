# CHECKPOINT 6203 — read me first, then TASKS.md

**Written:** 2026-12-23T09:02:15Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/patch-fade-both-ways` · **builds on:** `75d27175` (this checkpoint is the commit after it)

## Just done
FD1 step 1 (measuring only, nothing decided): PatchFade.firstFrameAfter + a second fade-out model beside the v0.9.44 one (debug switch tj_fd_arm), scans wait during the fade-out, debug line FDCLOSE; new emulator section fd + tools/fd_analyze.py

## Do this next
dispatch emulator.yml sections fd,fdlock / fd,fdhome / fd,fdsol with device=go on this branch, read FDM / FD SUM lines, write research/FD1_PATCH_FADE_2026-12-23.md

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M .github/workflows/emulator.yml
     M CHECKPOINT.md
     M TASKS.md
     M app/src/main/java/com/tj/launcher/PatchFade.java
     M app/src/main/java/com/tj/launcher/TjAccessibilityService.java
     M app/src/test/java/com/tj/launcher/PatchFadeTest.java
     M tools/emulator_scenario.sh
    ?? tools/fd_analyze.py

## Last ten checkpoints
```
  a5c6a43e ckpt 6201: v0.9.44 (code 83) released and recorded: SB1 patches match (menu tint), thre
  f9ea2620 ckpt 6199: SB1 gate on 118dd83d: n+hf x8 (0 misses, before 4 of 8), sb 24/0, pt 31/0, h
  9c0ebe01 ckpt 6195: sb: lock patch +0.01 levels; the light test wallpaper was refused as a menu 
  54389a69 ckpt 6193: section sb made sturdy (home phases without Solitaire mode, lock photo witho
  4b8ef26c ckpt 6192: SB1 emulator run 2: the bug is reproduced on Android 10's own menu (-6.77 le
  e90c96be ckpt 6191: v0.9.44 (code 83) version lines, design note and HANDOFF entry for SB1
  ed63541d ckpt 6190: SB1 review fixes (settle counted from the unlock, menu check before the phot
  a896f4d9 ckpt 6189: SB1 emulator section sb (dark / light wallpaper, stand-in board, new photo b
  2bff7496 ckpt 6188: SB1 code: StockScrim (worked-out tint), PatchTone (3 brightness values, volu
  2402ef25 ckpt 6187: SB1 request + findings written (no product code yet)
```
