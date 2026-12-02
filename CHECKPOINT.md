# CHECKPOINT 1811 — read me first, then TASKS.md

**Written:** 2026-12-02T21:31:49Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-234acee5-pbd8kp` · **builds on:** `5707e2b3` (this checkpoint is the commit after it)

## Just done
gated v0.9.25 (code 64) and pushed it: the handoff self-test, the full unit suite + lint
and the versionCode check all passed here. NOT yet built - GitHub has not been asked.

## Do this next
TRIGGER THE BUILD: mcp__github__actions_run_trigger, method run_workflow, workflow
android.yml, ref main, inputs {"full_build": "true"}. When that run is green,
confirm the Release is published (get_release_by_tag is enough) and then run:
  bash tools/record-release.sh v0.9.25 "v0.9.25: Music playlist crash fix (eleven 402)"

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  80a2e58e ckpt 1810: DH1e: v0.9.25 version lines written (app/build.gradle.kts 63->64, 0.9.24->0.
  0b386451 ckpt 1809: DH1e: Tj said YES to releasing v0.9.25 (Music 402)
  9e06fc9e ckpt 1808: DH1 DONE in code: music app playlist crash fixed + hardened in eleven/ only 
  7112fd98 ckpt 1807: DH1: 6 Robolectric playlist tests green (open empty / with songs / tab+bind 
  f5e940cc ckpt 1806: DH1b: PlaylistDetailFragment fixed (views first, loader last), 6 Robolectric
  a94c697a ckpt 1805: DH1a: crash REPRODUCED in Robolectric (NPE PlaylistDetailFragment.onCreateLo
  ce633215 ckpt 1804: DH1a root cause 1 found+written: PlaylistDetailFragment.initLoader before se
  54e7a0f6 ckpt 1803: DH1 written: Tj's music-app playlist crash (eleven/ only, launcher untouched
  9dfad91b ckpt 1802: DG1 SHIPPED: Release v0.9.24 (code 63) android.yml run #65 green, recorded i
  7fe4c72f ckpt 1801: DG1: ship.sh v0.9.24 (code 63) pushed d822fdb7 = main; android.yml full_buil
```

(1 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
