# CHECKPOINT 1808 — read me first, then TASKS.md

**Written:** 2026-12-02T21:11:25Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-234acee5-pbd8kp` · **builds on:** `de52db1e` (this checkpoint is the commit after it)

## Just done
DH1 DONE in code: music app playlist crash fixed + hardened in eleven/ only (Music 4.0.1-launcher2 code 402); default suite 20 green + lint + debug APK; opt-in Robolectric suite 31 green; negative controls red on old code; CHANGES.md section 6; TASKS DH1c/d done, DH1e/f wait on Tj

## Do this next
WAIT FOR Tj's answer on DH1e (delivery): if he says release -> bash ship.sh "v0.9.25: Music playlist crash fix (eleven 402)" then android.yml full_build=true (mcp github run_workflow or gh api dispatch), get_release_by_tag, bash tools/record-release.sh v0.9.25 only after green, give him the Release link on its own line; launcher product code must stay byte-identical (only version lines move). If he says no/wait: nothing to do. No heartbeat armed. Offline Robolectric recipe: eleven/CHANGES.md section 6.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  7112fd98 ckpt 1807: DH1: 6 Robolectric playlist tests green (open empty / with songs / tab+bind 
  f5e940cc ckpt 1806: DH1b: PlaylistDetailFragment fixed (views first, loader last), 6 Robolectric
  a94c697a ckpt 1805: DH1a: crash REPRODUCED in Robolectric (NPE PlaylistDetailFragment.onCreateLo
  ce633215 ckpt 1804: DH1a root cause 1 found+written: PlaylistDetailFragment.initLoader before se
  54e7a0f6 ckpt 1803: DH1 written: Tj's music-app playlist crash (eleven/ only, launcher untouched
  9dfad91b ckpt 1802: DG1 SHIPPED: Release v0.9.24 (code 63) android.yml run #65 green, recorded i
  7fe4c72f ckpt 1801: DG1: ship.sh v0.9.24 (code 63) pushed d822fdb7 = main; android.yml full_buil
  d822fdb7 ckpt 1800: gated v0.9.24 (code 63) and pushed it: the handoff self-test, the full unit 
  09628a02 ckpt 1799: DG1h: gate green after reruns (874 mu, 875 cs, 876 control mu); LESSONS DG1 
  9aed88aa ckpt 1798: DG1h gate read 20:12Z: 871 (o,rb,ss,ul) GREEN; 873 (base,legacy,n,ac,cs) 95 
```

(7 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
