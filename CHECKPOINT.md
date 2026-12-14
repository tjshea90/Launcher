# CHECKPOINT 1947 — read me first, then TASKS.md

**Written:** 2026-12-14T07:37:24Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/solitaire-patch-fix` · **builds on:** `ad3c67f` (this checkpoint is the commit after it)

## Just done
emulator section sp (HS7 repro: menu over the Solitaire stand-in, card never, patch gone at Home/Recents) + gate-map line

## Do this next
dispatch sp alone on the current code to see the real cause; meanwhile code the fix

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M .github/workflows/emulator.yml
     M CHECKPOINT.md
     M tools/emulator_scenario.sh
     M tools/gate-map.txt

## Last ten checkpoints
```
  ad3c67f ckpt 1946: HS7 written into TASKS (Tj: v0.9.37 still shows the card over Solitaire)
  361b850 ckpt 1945: v0.9.37 RELEASED (HS6: Solitaire patch uses its screenshot); android.yml run 
  48a0b50 ckpt 1944: an rerun 49231137280 green (17 PASS 0 FAIL); dispatched the publishing androi
  264e182 ckpt 1943: HS6b gate: android.yml 49228468925 green (unit+lint+signed build, unpublished
  f47c776 ckpt 1942: HS6b: dispatched android.yml #82 run 49228468925 (full_build, publish_release
  2f4a2de ckpt 1941: HS6a coded: crop always kept, menu by time, window-free signature + covers ch
  9db137e ckpt 1940: HS6 written into TASKS (Solitaire crop refused / signature wobble)
  2b93757 ckpt 1939: v0.9.36 RELEASED (android.yml run 49223616903 green, Release published) and o
  b4d915d ckpt 1938: gated v0.9.36 (code 75) and pushed it: the handoff self-test, the full unit s
  502d7b5 ckpt 1937: merged yckvme (HS5 v0.9.36 code 75) + code-review fixes in Solitaire calibrat
```
