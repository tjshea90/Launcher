# CHECKPOINT 1822 — read me first, then TASKS.md

**Written:** 2026-12-02T22:31:41Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-234acee5-pbd8kp` · **builds on:** `49a62b1c` (this checkpoint is the commit after it)

## Just done
v0.9.26 shipped to GitHub: ship.sh green, main = 49a62b1c, android.yml run #67 id 46985632605 in progress (full_build=true)

## Do this next
when run 46985632605 is green: gh api repos/tjshea90/launcher/releases/tags/v0.9.26 (Eleven-v0.9.26.apk, Launcher, PhoneGuide), bash tools/record-release.sh v0.9.26 'v0.9.26: Music first-start crash + whole-app fixes (eleven 403); android.yml run #67 id 46985632605 green', then tell Tj (Release link plain text on its own line; proven / not proven; DH1f trace request). TASKS: tick DJ1c, DI1a (dispatch works via gh api; write the recipe into CLAUDE.md/HANDOFF.md)

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  49a62b1c ckpt 1821: gated v0.9.26 (code 65) and pushed it: the handoff self-test, the full unit 
  b40000c9 ckpt 1820: DJ1: whole suite 81 tests green (13 classes, default + opt-in uiTest); emula
  73dad9b5 ckpt 1819: DJ1: eleven 403 / 4.0.1-launcher3 + launcher version lines 65 / 0.9.26 writt
  a7f8f531 ckpt 1818: DJ1b: found+fixed by tests (negative controls done): Settings shake switch N
  27156601 ckpt 1817: DJ1b: AppActionsTest (5) + RowMenuTest (4, every popup entry chosen on artis
  fbccf158 ckpt 1816: DJ1b: AppTourTest (9: tabs, artist/album detail, 3 smart playlists, settings
  2f08918e ckpt 1815: DJ1a FIXED + PROVEN: eleven/ BaseActivity (mUiReady/mStarted/attachToPlaybac
  235cdc92 ckpt 1814: DJ1a: first-launch crash REPRODUCED (FirstLaunchTest, 6/7 red on old code: N
  fad56b84 ckpt 1813: DI1/DJ1 written in TASKS (Tj: builds were always allowed; music first-launch
  df4f4d00 ckpt 1812: DH1e: ship.sh v0.9.25 (code 64) green + pushed, main == branch tip dc5de6a3;
```
