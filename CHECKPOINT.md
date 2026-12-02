# CHECKPOINT 1813 — read me first, then TASKS.md

**Written:** 2026-12-02T21:41:46Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-234acee5-pbd8kp` · **builds on:** `1678971d` (this checkpoint is the commit after it)

## Just done
DI1/DJ1 written in TASKS (Tj: builds were always allowed; music first-launch crash + whole-app pass, no album art)

## Do this next
(1) retry gh api dispatch of android.yml (DI1a) now Tj authorized it; (2) DJ1a first-launch crash in eleven/: read eleven/src/main/AndroidManifest.xml, the launcher activity onCreate, first-run code, permission path

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M TASKS.md

## Last ten checkpoints
```
  df4f4d00 ckpt 1812: DH1e: ship.sh v0.9.25 (code 64) green + pushed, main == branch tip dc5de6a3;
  dc5de6a3 ckpt 1811: gated v0.9.25 (code 64) and pushed it: the handoff self-test, the full unit 
  80a2e58e ckpt 1810: DH1e: v0.9.25 version lines written (app/build.gradle.kts 63->64, 0.9.24->0.
  0b386451 ckpt 1809: DH1e: Tj said YES to releasing v0.9.25 (Music 402)
  9e06fc9e ckpt 1808: DH1 DONE in code: music app playlist crash fixed + hardened in eleven/ only 
  7112fd98 ckpt 1807: DH1: 6 Robolectric playlist tests green (open empty / with songs / tab+bind 
  f5e940cc ckpt 1806: DH1b: PlaylistDetailFragment fixed (views first, loader last), 6 Robolectric
  a94c697a ckpt 1805: DH1a: crash REPRODUCED in Robolectric (NPE PlaylistDetailFragment.onCreateLo
  ce633215 ckpt 1804: DH1a root cause 1 found+written: PlaylistDetailFragment.initLoader before se
  54e7a0f6 ckpt 1803: DH1 written: Tj's music-app playlist crash (eleven/ only, launcher untouched
```

(2 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
