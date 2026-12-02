# CHECKPOINT 1812 — read me first, then TASKS.md

**Written:** 2026-12-02T21:33:04Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-234acee5-pbd8kp` · **builds on:** `dc5de6a3` (this checkpoint is the commit after it)

## Just done
DH1e: ship.sh v0.9.25 (code 64) green + pushed, main == branch tip dc5de6a3; emulator gate (mu | n,ac,rb,last | base,x1,e1,o) NOT run: the auto-mode classifier DENIED gh api workflow dispatch, no mcp__github tools in this session

## Do this next
BLOCKED on GitHub dispatch permission: (1) when allowed, dispatch android.yml ref ccr-234acee5-pbd8kp full_build=true (emulator gate optional: launcher code identical, version lines only; mu exercises Music on emulator); (2) confirm Release v0.9.25 + Eleven-v0.9.25.apk; (3) bash tools/record-release.sh v0.9.25 'v0.9.25: Music playlist crash fix (eleven 402)' only after green; (4) tell Tj Release link + proven/not-proven (DH1f: ask for crash trace if making a playlist still fails). No heartbeat armed.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  dc5de6a3 ckpt 1811: gated v0.9.25 (code 64) and pushed it: the handoff self-test, the full unit 
  80a2e58e ckpt 1810: DH1e: v0.9.25 version lines written (app/build.gradle.kts 63->64, 0.9.24->0.
  0b386451 ckpt 1809: DH1e: Tj said YES to releasing v0.9.25 (Music 402)
  9e06fc9e ckpt 1808: DH1 DONE in code: music app playlist crash fixed + hardened in eleven/ only 
  7112fd98 ckpt 1807: DH1: 6 Robolectric playlist tests green (open empty / with songs / tab+bind 
  f5e940cc ckpt 1806: DH1b: PlaylistDetailFragment fixed (views first, loader last), 6 Robolectric
  a94c697a ckpt 1805: DH1a: crash REPRODUCED in Robolectric (NPE PlaylistDetailFragment.onCreateLo
  ce633215 ckpt 1804: DH1a root cause 1 found+written: PlaylistDetailFragment.initLoader before se
  54e7a0f6 ckpt 1803: DH1 written: Tj's music-app playlist crash (eleven/ only, launcher untouched
  9dfad91b ckpt 1802: DG1 SHIPPED: Release v0.9.24 (code 63) android.yml run #65 green, recorded i
```
