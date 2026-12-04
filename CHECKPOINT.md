# CHECKPOINT 1842 — read me first, then TASKS.md

**Written:** 2026-12-04T00:17:56Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-08246583-9xx85y` · **builds on:** `06d44a04` (this checkpoint is the commit after it)

## Just done
DL1d: run 880 (qu) = 15 PASS / 1 FAIL: QU12 only (the helper's one line after the sleep key was 'QUIET left (screen on)', none for screen off); scenario now prints wakefulness before/after + the lock log (order of SCREEN_OFF/ON as the helper saw them) and qulog is case-insensitive so failure lines show

## Do this next
HEARTBEAT trig_017utQUN61FrvnN5BgFShWzw. NEXT (1): dispatch emulator.yml sections=qu again (run id into next ckpt), read INFO 'QU: the screen before the key' lock-log line: decide whether the screen-off path is really not leaving quiet (product bug: fix) or the emulator orders SCREEN_ON first (then loosen QU12 to the order seen and say so); (2) DM1a audit in progress: scheduleLockUpdate runs updateLockNumber -> bouncerShownScan (getWindows + findAccessibilityNodeInfosByViewId in SystemUI) on EVERY accessibility event while the keyguard is up (>=60 ms apart + 120 ms trailing): prime suspect for PIN-typing lag; the report already counts padChecks (avg/max ms) in perfLine TjAccessibilityService.java:4016; read research/tablet/LATEST.md for Tj's numbers; (3) then DL1 gate + ship

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  fca3221f ckpt 1841: DM1 written: Tj's PIN-lag message (verbatim) in TASKS.md with boxes DM1a-d; 
  98553e0c ckpt 1840: DL1d: review fixes applied (newest-400 usage window with overflow, fold afte
  97b6a1e1 ckpt 1839: DL1d: QuietWiringTest (7) + QuietRulesTest (13) + ResumeTargetTest (20) gree
  6d37c9a2 ckpt 1838: DL1d: emulator section qu (NOT qm: qm exists = CG1f) + gate-map line + workf
  6a9faa5c ckpt 1837: DL1c: quiet-while-unlocked integrated in TjAccessibilityService (hold/evalua
  405862b0 ckpt 1836: DL1c: QuietRulesTest (12) + ResumeTargetTest (20) green, JVM only; service i
  460c3000 ckpt 1835: DL1c in progress: QuietRules.java + QuietRulesTest.java written, ResumeTarge
  3043d5f1 ckpt 1834: DL1: confirm answer + new finding (setServiceInfo changes feedbackType at ru
  9e63d34f ckpt 1833: cross-repo state 2026-12-03 23:10Z: YT Lite 1.7.0 built+docs pushed (tubehau
  21bd8593 ckpt 1832: cross-repo state 2026-12-03 22:35Z: YT Lite plan M9 written in tubehaus-go H
```

(2 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
