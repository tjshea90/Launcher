# CHECKPOINT 1950 — read me first, then TASKS.md

**Written:** 2026-12-14T07:50:06Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/solitaire-patch-fix` · **builds on:** `562ae4c` (this checkpoint is the commit after it)

## Just done
HS7: healFront (window-list second opinion, 1.5 s quiet, cached 400 ms) in solitaireFront + appPatchTarget; sp phase E (both patches); SolitaireModeTest HS7 wiring

## Do this next
bump 0.9.38/77, CI android (no publish) + emulator sp

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M app/src/main/java/com/tj/launcher/TjAccessibilityService.java
     M app/src/test/java/com/tj/launcher/SolitaireModeTest.java
     M tools/emulator_scenario.sh

## Last ten checkpoints
```
  562ae4c ckpt 1949: HS7: root cause fix - trackForeground ignores our own overlay windows; healFr
  f6828df ckpt 1948: HS7 code part 1: never the card over Solitaire, Solitaire before home in patc
  15142e1 ckpt 1947: emulator section sp (HS7 repro: menu over the Solitaire stand-in, card never,
  ad3c67f ckpt 1946: HS7 written into TASKS (Tj: v0.9.37 still shows the card over Solitaire)
  361b850 ckpt 1945: v0.9.37 RELEASED (HS6: Solitaire patch uses its screenshot); android.yml run 
  48a0b50 ckpt 1944: an rerun 49231137280 green (17 PASS 0 FAIL); dispatched the publishing androi
  264e182 ckpt 1943: HS6b gate: android.yml 49228468925 green (unit+lint+signed build, unpublished
  f47c776 ckpt 1942: HS6b: dispatched android.yml #82 run 49228468925 (full_build, publish_release
  2f4a2de ckpt 1941: HS6a coded: crop always kept, menu by time, window-free signature + covers ch
  9db137e ckpt 1940: HS6 written into TASKS (Solitaire crop refused / signature wobble)
```
