# CHECKPOINT 1806 — read me first, then TASKS.md

**Written:** 2026-12-02T21:02:31Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-234acee5-pbd8kp` · **builds on:** `5bff4253` (this checkpoint is the commit after it)

## Just done
DH1b: PlaylistDetailFragment fixed (views first, loader last), 6 Robolectric tests green, negative control red on old order

## Do this next
DH1: read Android 10 MediaProvider playlist insert (/tmp/claude-0/MediaProvider10.java ~line 3153 + ensureFileColumns ~1906-2140) to see if 'making a playlist' can throw on a real device; harden CreateNewPlaylist/MusicUtils.createPlaylist+addToPlaylist; then decide whether to keep Robolectric deps (CI cost) and bump eleven versionCode

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M TASKS.md

## Last ten checkpoints
```
  a94c697a ckpt 1805: DH1a: crash REPRODUCED in Robolectric (NPE PlaylistDetailFragment.onCreateLo
  ce633215 ckpt 1804: DH1a root cause 1 found+written: PlaylistDetailFragment.initLoader before se
  54e7a0f6 ckpt 1803: DH1 written: Tj's music-app playlist crash (eleven/ only, launcher untouched
  9dfad91b ckpt 1802: DG1 SHIPPED: Release v0.9.24 (code 63) android.yml run #65 green, recorded i
  7fe4c72f ckpt 1801: DG1: ship.sh v0.9.24 (code 63) pushed d822fdb7 = main; android.yml full_buil
  d822fdb7 ckpt 1800: gated v0.9.24 (code 63) and pushed it: the handoff self-test, the full unit 
  09628a02 ckpt 1799: DG1h: gate green after reruns (874 mu, 875 cs, 876 control mu); LESSONS DG1 
  9aed88aa ckpt 1798: DG1h gate read 20:12Z: 871 (o,rb,ss,ul) GREEN; 873 (base,legacy,n,ac,cs) 95 
  c331b324 ckpt 1797: DG1h: gate dispatched 19:49Z on ccr-94fbfcd6-hapgan (head 0d9baf82): runs 87
  3d2f4828 ckpt 1796: DG1: G8 + G3 + G5 coded, unit tests + lint green, code-review high done; gat
```

(4 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
