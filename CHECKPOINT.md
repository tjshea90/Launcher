# CHECKPOINT 1815 — read me first, then TASKS.md

**Written:** 2026-12-02T21:49:39Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-234acee5-pbd8kp` · **builds on:** `48189031` (this checkpoint is the commit after it)

## Just done
DJ1a FIXED + PROVEN: eleven/ BaseActivity (mUiReady/mStarted/attachToPlayback), SlidingPanelActivity (blur guard, back case None), HomeActivity.onNewIntent guard; FirstLaunchTest 7/7 green (6/7 red before), FirstLaunchGuardTest 3 default-suite guards (3/3 red with old code, negative control done); v0.9.25 Release verified (Eleven/Launcher/PhoneGuide apks) + recorded c6859d2c, android.yml run #66 id 46977150593 green; emulator mu run 46977181433 still in progress

## Do this next
DJ1b whole-app pass: extend uiTest FakeMediaProvider with audio/album/artist rows, tour every tab/detail/settings/queue/now-playing in Robolectric, fix what crashes (eleven/ only); read result of emulator mu run 46977181433 (get jobs logs via gh api); then ship v0.9.26 (version lines only in app/build.gradle.kts, eleven versionCode 403)

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  235cdc92 ckpt 1814: DJ1a: first-launch crash REPRODUCED (FirstLaunchTest, 6/7 red on old code: N
  fad56b84 ckpt 1813: DI1/DJ1 written in TASKS (Tj: builds were always allowed; music first-launch
  df4f4d00 ckpt 1812: DH1e: ship.sh v0.9.25 (code 64) green + pushed, main == branch tip dc5de6a3;
  dc5de6a3 ckpt 1811: gated v0.9.25 (code 64) and pushed it: the handoff self-test, the full unit 
  80a2e58e ckpt 1810: DH1e: v0.9.25 version lines written (app/build.gradle.kts 63->64, 0.9.24->0.
  0b386451 ckpt 1809: DH1e: Tj said YES to releasing v0.9.25 (Music 402)
  9e06fc9e ckpt 1808: DH1 DONE in code: music app playlist crash fixed + hardened in eleven/ only 
  7112fd98 ckpt 1807: DH1: 6 Robolectric playlist tests green (open empty / with songs / tab+bind 
  f5e940cc ckpt 1806: DH1b: PlaylistDetailFragment fixed (views first, loader last), 6 Robolectric
  a94c697a ckpt 1805: DH1a: crash REPRODUCED in Robolectric (NPE PlaylistDetailFragment.onCreateLo
```

(3 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
