# CHECKPOINT 1814 — read me first, then TASKS.md

**Written:** 2026-12-02T21:47:00Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-234acee5-pbd8kp` · **builds on:** `d2b75b66` (this checkpoint is the commit after it)

## Just done
DJ1a: first-launch crash REPRODUCED (FirstLaunchTest, 6/7 red on old code: NPE BaseActivity.updatePlaybackControls from onResume while the storage-permission question is open; android.yml run #66 id 46977150593 + emulator mu dispatched via gh api, working)

## Do this next
fix eleven/ BaseActivity (mUiReady/mStarted, attachToPlayback after init), SlidingPanelActivity (onResume blur guard, onBackPressed case None), HomeActivity.onNewIntent guard; rerun FirstLaunchTest via scratchpad/runui.sh '*FirstLaunchTest' (offline jars in scratchpad/rbl); then the DJ1b whole-app pass

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M TASKS.md

## Last ten checkpoints
```
  fad56b84 ckpt 1813: DI1/DJ1 written in TASKS (Tj: builds were always allowed; music first-launch
  df4f4d00 ckpt 1812: DH1e: ship.sh v0.9.25 (code 64) green + pushed, main == branch tip dc5de6a3;
  dc5de6a3 ckpt 1811: gated v0.9.25 (code 64) and pushed it: the handoff self-test, the full unit 
  80a2e58e ckpt 1810: DH1e: v0.9.25 version lines written (app/build.gradle.kts 63->64, 0.9.24->0.
  0b386451 ckpt 1809: DH1e: Tj said YES to releasing v0.9.25 (Music 402)
  9e06fc9e ckpt 1808: DH1 DONE in code: music app playlist crash fixed + hardened in eleven/ only 
  7112fd98 ckpt 1807: DH1: 6 Robolectric playlist tests green (open empty / with songs / tab+bind 
  f5e940cc ckpt 1806: DH1b: PlaylistDetailFragment fixed (views first, loader last), 6 Robolectric
  a94c697a ckpt 1805: DH1a: crash REPRODUCED in Robolectric (NPE PlaylistDetailFragment.onCreateLo
  ce633215 ckpt 1804: DH1a root cause 1 found+written: PlaylistDetailFragment.initLoader before se
```

(1 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
