# CHECKPOINT 1855 — read me first, then TASKS.md

**Written:** 2026-12-04T02:24:39Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-08246583-9xx85y` · **builds on:** `089b9147` (this checkpoint is the commit after it)

## Just done
DM1e built: FailsafeKeys.KONAMI_DEFAULT=false (konami() reads it), Launcher control text + ladder note say OFF unless switched on, ReturnAndFailsafeTest.konamiIsOffUnlessSwitchedOn (14 tests green with ReportStateTest 4, PinTypingWiringTest 4), scenario: setfeat_konami + N5 key steps + RS3 store ON, two DM1e checks in section n, research/PIN_LAG DM1e correction section

## Do this next
dispatch emulator.yml sections=n on this branch (gh api -X POST .../emulator.yml/dispatches -f ref=ccr-08246583-9xx85y -f inputs[sections]=n), read the DM1e lines; meanwhile /code-review on git diff 9aea005e..HEAD -- app tools; then versionCode 67 / 0.9.28, tools/gate.sh <base>, bash ship.sh, android.yml full_build, record-release. Heartbeat trig_01N2H1duYNuLyaH2F6FkBPqR: delete when shipped and only Tj-blocked items remain.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  cd88cb90 ckpt 1854: DM1e written in Tj's words + FINDING: tablet reports 11-09/10 show failsafe_
  6b4a4a60 ckpt 1853: answered Tj's question what the Konami failsafe is (FailsafeKeys N5: Vol Up,
  e989eedd ckpt 1852: v0.9.27 RELEASED and RECORDED: android.yml run #68 id 47247425403 green, Rel
  360d6eb8 ckpt 1851: v0.9.27 (code 66) shipped by ship.sh (handoff 54, full unit suite, lint gree
  8124b040 ckpt 1850: gated v0.9.27 (code 66) and pushed it: the handoff self-test, the full unit 
  af84ef1f ckpt 1849: re-runs dispatched on a398cca8: 47245214080 (#886 vo), 47245217486 (#887 e1)
  a398cca8 ckpt 1848: scenario: UL16 now counts only STRAYCUSTOM lines newer than the section star
  e5e75eff ckpt 1847: gate triage: run 884 (47237998400) 146 PASS 1 FAIL = VO5 only (vo): the laun
  8d4ea92c ckpt 1846: gate: run 882 (47237993867) GREEN 166 PASS 0 FAIL incl. qu (QU12 passes: 'QU
  056fab79 ckpt 1845: DM1 review fixes applied (pencil timed only in the whole-tree search, each c
```

(13 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
