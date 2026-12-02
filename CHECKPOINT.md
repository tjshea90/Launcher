# CHECKPOINT 1820 — read me first, then TASKS.md

**Written:** 2026-12-02T22:27:42Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-234acee5-pbd8kp` · **builds on:** `73dad9b5` (this checkpoint is the commit after it)

## Just done
DJ1: whole suite 81 tests green (13 classes, default + opt-in uiTest); emulator mu run #878 id 46983320911 on 73dad9b5 = 29 PASS 0 FAIL (no art pixels, tour never left the app); ship.sh next

## Do this next
bash ship.sh 'v0.9.26: Music first-start crash + whole-app fixes (eleven 403)'; then gh api POST android.yml dispatches ref ccr-234acee5-pbd8kp inputs[full_build]=true; find the run id; gh api releases/tags/v0.9.26; bash tools/record-release.sh v0.9.26 only after green; tell Tj

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  73dad9b5 ckpt 1819: DJ1: eleven 403 / 4.0.1-launcher3 + launcher version lines 65 / 0.9.26 writt
  a7f8f531 ckpt 1818: DJ1b: found+fixed by tests (negative controls done): Settings shake switch N
  27156601 ckpt 1817: DJ1b: AppActionsTest (5) + RowMenuTest (4, every popup entry chosen on artis
  fbccf158 ckpt 1816: DJ1b: AppTourTest (9: tabs, artist/album detail, 3 smart playlists, settings
  2f08918e ckpt 1815: DJ1a FIXED + PROVEN: eleven/ BaseActivity (mUiReady/mStarted/attachToPlaybac
  235cdc92 ckpt 1814: DJ1a: first-launch crash REPRODUCED (FirstLaunchTest, 6/7 red on old code: N
  fad56b84 ckpt 1813: DI1/DJ1 written in TASKS (Tj: builds were always allowed; music first-launch
  df4f4d00 ckpt 1812: DH1e: ship.sh v0.9.25 (code 64) green + pushed, main == branch tip dc5de6a3;
  dc5de6a3 ckpt 1811: gated v0.9.25 (code 64) and pushed it: the handoff self-test, the full unit 
  80a2e58e ckpt 1810: DH1e: v0.9.25 version lines written (app/build.gradle.kts 63->64, 0.9.24->0.
```
