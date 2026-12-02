# CHECKPOINT 1819 — read me first, then TASKS.md

**Written:** 2026-12-02T22:16:32Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-234acee5-pbd8kp` · **builds on:** `5f3b3617` (this checkpoint is the commit after it)

## Just done
DJ1: eleven 403 / 4.0.1-launcher3 + launcher version lines 65 / 0.9.26 written; CHANGES.md section 7; FirstLaunchGuardTest 6 (4/6 red on pre-pass sources); uiTest suite written (NowPlaying 6, AudioPreview 4 added)

## Do this next
run the full gates: bash tools/gradle.sh :eleven:testDebugUnitTest :eleven:lintDebug :eleven:assembleDebug (default suite) AND the whole opt-in suite once: scratchpad/runui.sh '*' ; then gate (emulator.yml sections mu via gh api), bash ship.sh 'v0.9.26: Music first-start crash + whole-app fixes (eleven 403)', android.yml full_build via gh api, gh api releases/tags/v0.9.26, tools/record-release.sh v0.9.26 only after green, tell Tj

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M TASKS.md
     M app/build.gradle.kts
     M eleven/build.gradle.kts

## Last ten checkpoints
```
  a7f8f531 ckpt 1818: DJ1b: found+fixed by tests (negative controls done): Settings shake switch N
  27156601 ckpt 1817: DJ1b: AppActionsTest (5) + RowMenuTest (4, every popup entry chosen on artis
  fbccf158 ckpt 1816: DJ1b: AppTourTest (9: tabs, artist/album detail, 3 smart playlists, settings
  2f08918e ckpt 1815: DJ1a FIXED + PROVEN: eleven/ BaseActivity (mUiReady/mStarted/attachToPlaybac
  235cdc92 ckpt 1814: DJ1a: first-launch crash REPRODUCED (FirstLaunchTest, 6/7 red on old code: N
  fad56b84 ckpt 1813: DI1/DJ1 written in TASKS (Tj: builds were always allowed; music first-launch
  df4f4d00 ckpt 1812: DH1e: ship.sh v0.9.25 (code 64) green + pushed, main == branch tip dc5de6a3;
  dc5de6a3 ckpt 1811: gated v0.9.25 (code 64) and pushed it: the handoff self-test, the full unit 
  80a2e58e ckpt 1810: DH1e: v0.9.25 version lines written (app/build.gradle.kts 63->64, 0.9.24->0.
  0b386451 ckpt 1809: DH1e: Tj said YES to releasing v0.9.25 (Music 402)
```

(9 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
