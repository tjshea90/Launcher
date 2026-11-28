# CHECKPOINT 1740 — read me first, then TASKS.md

**Written:** 2026-11-28T19:13:27Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `ce6aa845` (this checkpoint is the commit after it)

## Just done
DB2a audit written (research/DB2_NO_HELPER)

## Do this next
HEARTBEAT trig_018YoH1LNxtFokvRezpWCw1S. DB2b step 1: add emulator section nh = probe whether an APP uid (adb shell run-as com.tj.launcher) can run dumpsys activity services/processes/recents and dumpsys notification with DUMP only; tools/emulator_scenario.sh + gate-map + emulator.yml sections list. Then build AppDump + a queue Force stop driver

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  295ef131 ckpt 1739: DB2: heartbeat ARMED trig_018YoH1LNxtFokvRezpWCw1S (every 2h at :05)
  6b7d858e ckpt 1738: DB2 request written to TASKS (Tj 19:03: make the launcher work without the a
  76249595 ckpt 1737: DB1 SHIPPED: v0.9.21 (code 60) android.yml run 62 id 46176622544 success, Re
  a00ed261 ckpt 1736: DB1: ship.sh passed (handoff, unit+lint, version 0.9.21/60) at 24c46939 == m
  24c46939 ckpt 1735: gated v0.9.21 (code 60) and pushed it: the handoff self-test, the full unit 
  a3f5e361 ckpt 1734: DB1 gate decision: 815 n,o,ac id 46174958527 GREEN (rebindwait build); 816 a
  13d9d99b ckpt 1733: DB1c gate record written to TASKS (run ids, readings, test fix); 815 n,o,ac 
  7aa54fe9 ckpt 1732: DB1 gate: 813 base,e1,x1,rb,last 1 FAIL (hidden reinstall poll, passed in 80
  92bacf95 ckpt 1731: DB1 gate: 810 rt, 811 pf, 812 pk+pm green; chain 809 stalled in base/o (emul
  4f69781f ckpt 1730: DB1 gate: 805 stalled in rt (emulator slow after lock; AA3 x3 FAIL) pf/pk/pm
```

(1 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
