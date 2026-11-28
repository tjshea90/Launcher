# CHECKPOINT 1746 — read me first, then TASKS.md

**Written:** 2026-11-28T19:46:05Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `b1e78f8c` (this checkpoint is the commit after it)

## Just done
DB2c: Setup 1b turns the Accessibility helper on without the shell helper (A11yEnable, WRITE_SECURE_SETTINGS); Control wording says what the return does without the helper

## Do this next
HEARTBEAT trig_018YoH1LNxtFokvRezpWCw1S. Next: JVM tests full, then run /code-review high on 295ef131..HEAD (Skill code-review), fix findings, tools/gate.sh 295ef131 (sections by diff) and dispatch the groups, then ship.sh v0.9.22

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M app/src/main/java/com/tj/launcher/ControlActivity.java

## Last ten checkpoints
```
  8caf30e1 ckpt 1745: DB2b PROVEN on emulator: td run 818 id 46181978098 = 34 PASS 0 FAIL; no help
  07b1e7c9 ckpt 1744: DB2b: td phase D now expects the no-helper return to END a plain foreground 
  cb02eced ckpt 1743: DB2b code: ShadeStopRules + queue Force stop drive + shade read + ReturnRese
  1521eef9 ckpt 1742: DB2b probe nh run 817 green: app uid needs DUMP + USAGE_STATS for dumpsys ac
  23fb41b6 ckpt 1741: DB2b: emulator probe section nh (app-uid dumpsys reads) added
  cb2989ff ckpt 1740: DB2a audit written (research/DB2_NO_HELPER)
  295ef131 ckpt 1739: DB2: heartbeat ARMED trig_018YoH1LNxtFokvRezpWCw1S (every 2h at :05)
  6b7d858e ckpt 1738: DB2 request written to TASKS (Tj 19:03: make the launcher work without the a
  76249595 ckpt 1737: DB1 SHIPPED: v0.9.21 (code 60) android.yml run 62 id 46176622544 success, Re
  a00ed261 ckpt 1736: DB1: ship.sh passed (handoff, unit+lint, version 0.9.21/60) at 24c46939 == m
```

(2 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
