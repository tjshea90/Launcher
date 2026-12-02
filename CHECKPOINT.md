# CHECKPOINT 1810 — read me first, then TASKS.md

**Written:** 2026-12-02T21:27:49Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-234acee5-pbd8kp` · **builds on:** `6fbf7b6c` (this checkpoint is the commit after it)

## Just done
DH1e: v0.9.25 version lines written (app/build.gradle.kts 63->64, 0.9.24->0.9.25; launcher code identical, git diff d822fdb7 on app/launcher3/phoneguide = those 2 lines). gate.sh d822fdb7 says: mu (17 min), n,ac,rb,last, base,x1,e1,o

## Do this next
dispatch 3 emulator.yml runs on branch ccr-234acee5-pbd8kp via gh api (no mcp__github tools in this session): sections mu | n,ac,rb,last | base,x1,e1,o; read results with gh api actions jobs logs; then bash ship.sh 'v0.9.25: Music playlist crash fix (eleven 402)'; android.yml full_build=true; record-release.sh only after green

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  0b386451 ckpt 1809: DH1e: Tj said YES to releasing v0.9.25 (Music 402)
  9e06fc9e ckpt 1808: DH1 DONE in code: music app playlist crash fixed + hardened in eleven/ only 
  7112fd98 ckpt 1807: DH1: 6 Robolectric playlist tests green (open empty / with songs / tab+bind 
  f5e940cc ckpt 1806: DH1b: PlaylistDetailFragment fixed (views first, loader last), 6 Robolectric
  a94c697a ckpt 1805: DH1a: crash REPRODUCED in Robolectric (NPE PlaylistDetailFragment.onCreateLo
  ce633215 ckpt 1804: DH1a root cause 1 found+written: PlaylistDetailFragment.initLoader before se
  54e7a0f6 ckpt 1803: DH1 written: Tj's music-app playlist crash (eleven/ only, launcher untouched
  9dfad91b ckpt 1802: DG1 SHIPPED: Release v0.9.24 (code 63) android.yml run #65 green, recorded i
  7fe4c72f ckpt 1801: DG1: ship.sh v0.9.24 (code 63) pushed d822fdb7 = main; android.yml full_buil
  d822fdb7 ckpt 1800: gated v0.9.24 (code 63) and pushed it: the handoff self-test, the full unit 
```

(1 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
