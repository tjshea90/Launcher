# CHECKPOINT 6190 — read me first, then TASKS.md

**Written:** 2026-12-23T06:02:09Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/screenshot-patches` · **builds on:** `a896f4d9` (this checkpoint is the commit after it)

## Just done
SB1 review fixes (settle counted from the unlock, menu check before the photo is saved, late volume press passed on, 15 min ends after a sleep, lock value never on the others, pending photo shown), emulator sb v2 (both wallpaper flags, PIN lock, su sendevent)

## Do this next
read emulator run of section sb, then the gate (tools/gate.sh), release v0.9.44 code 83

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M HANDOFF.md
     M app/build.gradle.kts
     M app/src/main/java/com/tj/launcher/ControlActivity.java
     M app/src/main/java/com/tj/launcher/SetupActivity.java
     M app/src/main/java/com/tj/launcher/TjAccessibilityService.java
     M research/SB1_PATCH_MATCH_2026-12-23.md
     M tools/emulator_scenario.sh

## Last ten checkpoints
```
  a896f4d9 ckpt 6189: SB1 emulator section sb (dark / light wallpaper, stand-in board, new photo b
  2bff7496 ckpt 6188: SB1 code: StockScrim (worked-out tint), PatchTone (3 brightness values, volu
  2402ef25 ckpt 6187: SB1 request + findings written (no product code yet)
  b6a9fd96 ckpt 1985: v0.9.43 released and recorded, SP2 done
  77a2a1ce ckpt 1984: SP2 tested and reviewed, v0.9.43 ready, release dispatched next
  92f2ca1f ckpt 1983: v0.9.42 released (android.yml 49911755827 green)
  b0a7daf2 ckpt 1982: HS11 released v0.9.41 (android.yml 49738480454 green, 4 APKs incl SolitaireH
  e56283c3 ckpt 1981: HS11 gate GREEN on 22090836: ci 49733149379, emulator 49733152379 4973315511
  8340d850 ckpt 1980: HS11 gate: ci green, runs 49733152379 + 49733155117 green; 49733201519 131 P
  031392d8 ckpt 1979: HS11: gate dispatched on 22090836: ci 49733149379, emulator 49733152379 4973
```
