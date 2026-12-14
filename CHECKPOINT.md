# CHECKPOINT 1956 — read me first, then TASKS.md

**Written:** 2026-12-14T21:12:35Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/launcher-audit-fixes-ok2ihd` · **builds on:** `0ed7a201` (this checkpoint is the commit after it)

## Just done
pre-ship: v0.9.39: Solitaire card closes in Quickstep Recents (no helper), late launch no longer covers Quickstep, Solitaire never the resume app, Settings rows show press ripple, small speedups

## Do this next
ship.sh gates and releases this

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M app/build.gradle.kts

## Last ten checkpoints
```
  9ad0596d ckpt 1955: SHIPPED v0.9.38 (android 49249809760); HS7a-e,g done; HS7f = tablet test wai
  8e52671c ckpt 1954: HS7 gate: pt/grp2/fl-solo green; grp1 FL2 timing flake (fl solo 49242838202 
  3190dde2 ckpt 1953: HS7 research notes (cause, fix, sp results, no-ADB rule)
  d6bc882a ckpt 1952: HS7: android 49238844700 green, emulator sp 49238847683 all SP0-SP7 PASS; ga
  62746f78 ckpt 1951: HS7: v0.9.38 code 77; TASKS HS7g + no-ADB rule + root cause
  495fc053 ckpt 1950: HS7: healFront (window-list second opinion, 1.5 s quiet, cached 400 ms) in s
  562ae4c4 ckpt 1949: HS7: root cause fix - trackForeground ignores our own overlay windows; healF
  f6828dff ckpt 1948: HS7 code part 1: never the card over Solitaire, Solitaire before home in pat
  15142e15 ckpt 1947: emulator section sp (HS7 repro: menu over the Solitaire stand-in, card never
  ad3c67f5 ckpt 1946: HS7 written into TASKS (Tj: v0.9.37 still shows the card over Solitaire)
```

(6 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
