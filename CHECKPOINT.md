# CHECKPOINT 1747 — read me first, then TASKS.md

**Written:** 2026-11-28T19:48:26Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `e15c1dc6` (this checkpoint is the commit after it)

## Just done
DB2b review fix: Clear all respects its switch; td phase F (two holding apps) added

## Do this next
HEARTBEAT trig_018YoH1LNxtFokvRezpWCw1S. Dispatch emulator td, read TD F + all TD checks; then ReportFindings re-report (4 findings: #1 fixed, #4 fixed if F green, #2 #3 skipped); tools/gate.sh 295ef131 then dispatch groups; ship v0.9.22

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M tools/emulator_scenario.sh

## Last ten checkpoints
```
  b88ff037 ckpt 1746: DB2c: Setup 1b turns the Accessibility helper on without the shell helper (A
  8caf30e1 ckpt 1745: DB2b PROVEN on emulator: td run 818 id 46181978098 = 34 PASS 0 FAIL; no help
  07b1e7c9 ckpt 1744: DB2b: td phase D now expects the no-helper return to END a plain foreground 
  cb02eced ckpt 1743: DB2b code: ShadeStopRules + queue Force stop drive + shade read + ReturnRese
  1521eef9 ckpt 1742: DB2b probe nh run 817 green: app uid needs DUMP + USAGE_STATS for dumpsys ac
  23fb41b6 ckpt 1741: DB2b: emulator probe section nh (app-uid dumpsys reads) added
  cb2989ff ckpt 1740: DB2a audit written (research/DB2_NO_HELPER)
  295ef131 ckpt 1739: DB2: heartbeat ARMED trig_018YoH1LNxtFokvRezpWCw1S (every 2h at :05)
  6b7d858e ckpt 1738: DB2 request written to TASKS (Tj 19:03: make the launcher work without the a
  76249595 ckpt 1737: DB1 SHIPPED: v0.9.21 (code 60) android.yml run 62 id 46176622544 success, Re
```

(1 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
