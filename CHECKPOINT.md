# CHECKPOINT 1817 — read me first, then TASKS.md

**Written:** 2026-12-02T22:06:28Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-234acee5-pbd8kp` · **builds on:** `a3d7166c` (this checkpoint is the commit after it)

## Just done
DJ1b: AppActionsTest (5) + RowMenuTest (4, every popup entry chosen on artist/album/song/playlist rows, provider saw delete/update) green; MusicUtils.clearQueue null-service guard; fake provider albums get album_id

## Do this next
DJ1b next: SettingsActivity toggles test, NowPlaying/queue fragment interaction test (AudioPlayerFragment buttons, QueueFragment menu), then default-suite ServiceGuardTest, CHANGES.md section 7, versions (eleven 403, launcher 0.9.26 code 65), full eleven suite + uiTest suite + lint, gate mu, ship, android.yml via gh api

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  fbccf158 ckpt 1816: DJ1b: AppTourTest (9: tabs, artist/album detail, 3 smart playlists, settings
  2f08918e ckpt 1815: DJ1a FIXED + PROVEN: eleven/ BaseActivity (mUiReady/mStarted/attachToPlaybac
  235cdc92 ckpt 1814: DJ1a: first-launch crash REPRODUCED (FirstLaunchTest, 6/7 red on old code: N
  fad56b84 ckpt 1813: DI1/DJ1 written in TASKS (Tj: builds were always allowed; music first-launch
  df4f4d00 ckpt 1812: DH1e: ship.sh v0.9.25 (code 64) green + pushed, main == branch tip dc5de6a3;
  dc5de6a3 ckpt 1811: gated v0.9.25 (code 64) and pushed it: the handoff self-test, the full unit 
  80a2e58e ckpt 1810: DH1e: v0.9.25 version lines written (app/build.gradle.kts 63->64, 0.9.24->0.
  0b386451 ckpt 1809: DH1e: Tj said YES to releasing v0.9.25 (Music 402)
  9e06fc9e ckpt 1808: DH1 DONE in code: music app playlist crash fixed + hardened in eleven/ only 
  7112fd98 ckpt 1807: DH1: 6 Robolectric playlist tests green (open empty / with songs / tab+bind 
```

(7 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
