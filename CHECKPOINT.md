# CHECKPOINT 1954 — read me first, then TASKS.md

**Written:** 2026-12-14T08:48:55Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/solitaire-patch-fix` · **builds on:** `3190dde` (this checkpoint is the commit after it)

## Just done
HS7 gate: pt/grp2/fl-solo green; grp1 FL2 timing flake (fl solo 49242838202 green); grp3 jemalloc native crash in GC then stopped in ps -> rerun ac + ps,hm,last

## Do this next
wait reruns, publish, record-release v0.9.38, reply

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  3190dde ckpt 1953: HS7 research notes (cause, fix, sp results, no-ADB rule)
  d6bc882 ckpt 1952: HS7: android 49238844700 green, emulator sp 49238847683 all SP0-SP7 PASS; gat
  62746f7 ckpt 1951: HS7: v0.9.38 code 77; TASKS HS7g + no-ADB rule + root cause
  495fc05 ckpt 1950: HS7: healFront (window-list second opinion, 1.5 s quiet, cached 400 ms) in so
  562ae4c ckpt 1949: HS7: root cause fix - trackForeground ignores our own overlay windows; healFr
  f6828df ckpt 1948: HS7 code part 1: never the card over Solitaire, Solitaire before home in patc
  15142e1 ckpt 1947: emulator section sp (HS7 repro: menu over the Solitaire stand-in, card never,
  ad3c67f ckpt 1946: HS7 written into TASKS (Tj: v0.9.37 still shows the card over Solitaire)
  361b850 ckpt 1945: v0.9.37 RELEASED (HS6: Solitaire patch uses its screenshot); android.yml run 
  48a0b50 ckpt 1944: an rerun 49231137280 green (17 PASS 0 FAIL); dispatched the publishing androi
```
