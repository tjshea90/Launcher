# CHECKPOINT 1984 — read me first, then TASKS.md

**Written:** 2026-12-22T17:51:19Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/speed-profile-sp2` · **builds on:** `1cccc4c3` (this checkpoint is the commit after it)

## Just done
SP2: v0.9.43 (code 82) reviewed, tested, core gate green (numbers in TASKS SP2b)

## Do this next
Release: android.yml dispatched on main with full_build=true. When it is green check the Release v0.9.43, then: bash tools/record-release.sh v0.9.43 "note", tick SP2c. Never dispatch it twice (look at the Actions runs and the Releases first).

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  b0a7daf2 ckpt 1982: HS11 released v0.9.41 (android.yml 49738480454 green, 4 APKs incl SolitaireH
  e56283c3 ckpt 1981: HS11 gate GREEN on 22090836: ci 49733149379, emulator 49733152379 4973315511
  8340d850 ckpt 1980: HS11 gate: ci green, runs 49733152379 + 49733155117 green; 49733201519 131 P
  031392d8 ckpt 1979: HS11: gate dispatched on 22090836: ci 49733149379, emulator 49733152379 4973
  22090836 ckpt 1978: HS11: v0.9.41 (code 80) bumped by hand: ship.sh cannot run here (no Android 
  dcc299b3 ckpt 1977: HS11 review fixes: helper requests no permission (no made-up drawer icon), s
  b5647584 ckpt 1976: HS11d: emulator sk part G (helper installed: task in helper, label Solitaire
  7c7c9716 ckpt 1975: HS11: CI wiring (android.yml lint/assemble/verify/publish SolitaireHelper AP
  64a5111d ckpt 1974: HS11c: launcher routes to the helper when installed (same key), asks it to c
  d6adc5ca ckpt 1973: HS11b: solhost module written (manifest, HostActivity, CloseReceiver, Proto,
```

