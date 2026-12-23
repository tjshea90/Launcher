# CHECKPOINT 6192 — read me first, then TASKS.md

**Written:** 2026-12-23T06:17:38Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/screenshot-patches` · **builds on:** `e90c96be` (this checkpoint is the commit after it)

## Just done
SB1 emulator run 2: the bug is reproduced on Android 10's own menu (-6.77 levels without the tint) and gone with it (+0.02 home, -0.02 / 0.00 Solitaire stand-in); photo button, brightness, real volume keys pass; section sb: lock phase last, without the image's notifications

## Do this next
run the gate groups (tools/gate.sh b6a9fd96) on this commit, then release v0.9.44

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M tools/emulator_scenario.sh

## Last ten checkpoints
```
  e90c96be ckpt 6191: v0.9.44 (code 83) version lines, design note and HANDOFF entry for SB1
  ed63541d ckpt 6190: SB1 review fixes (settle counted from the unlock, menu check before the phot
  a896f4d9 ckpt 6189: SB1 emulator section sb (dark / light wallpaper, stand-in board, new photo b
  2bff7496 ckpt 6188: SB1 code: StockScrim (worked-out tint), PatchTone (3 brightness values, volu
  2402ef25 ckpt 6187: SB1 request + findings written (no product code yet)
  b6a9fd96 ckpt 1985: v0.9.43 released and recorded, SP2 done
  77a2a1ce ckpt 1984: SP2 tested and reviewed, v0.9.43 ready, release dispatched next
  92f2ca1f ckpt 1983: v0.9.42 released (android.yml 49911755827 green)
  b0a7daf2 ckpt 1982: HS11 released v0.9.41 (android.yml 49738480454 green, 4 APKs incl SolitaireH
  e56283c3 ckpt 1981: HS11 gate GREEN on 22090836: ci 49733149379, emulator 49733152379 4973315511
```
