# CHECKPOINT 1749 — read me first, then TASKS.md

**Written:** 2026-11-28T19:51:42Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `bb3f6fea` (this checkpoint is the commit after it)

## Just done
DB2b: td two-app run in flight (CI, dispatched 19:49Z)

## Do this next
HEARTBEAT trig_018YoH1LNxtFokvRezpWCw1S. Read the newest emulator.yml td run (list_workflow_runs emulator.yml branch+event filter perPage 1, then list_workflow_jobs, get_job_logs tail 62): TD F + all TD checks. If green: tools/gate.sh 295ef131, dispatch groups, ship.sh v0.9.22, android.yml full_build, record-release, answer Tj, delete heartbeat

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  e9096b6a ckpt 1748: DB2b review fixes: since list cleared at every return, readShade deadline fi
  f5efa53f ckpt 1747: DB2b review fix: Clear all respects its switch; td phase F (two holding apps
  b88ff037 ckpt 1746: DB2c: Setup 1b turns the Accessibility helper on without the shell helper (A
  8caf30e1 ckpt 1745: DB2b PROVEN on emulator: td run 818 id 46181978098 = 34 PASS 0 FAIL; no help
  07b1e7c9 ckpt 1744: DB2b: td phase D now expects the no-helper return to END a plain foreground 
  cb02eced ckpt 1743: DB2b code: ShadeStopRules + queue Force stop drive + shade read + ReturnRese
  1521eef9 ckpt 1742: DB2b probe nh run 817 green: app uid needs DUMP + USAGE_STATS for dumpsys ac
  23fb41b6 ckpt 1741: DB2b: emulator probe section nh (app-uid dumpsys reads) added
  cb2989ff ckpt 1740: DB2a audit written (research/DB2_NO_HELPER)
  295ef131 ckpt 1739: DB2: heartbeat ARMED trig_018YoH1LNxtFokvRezpWCw1S (every 2h at :05)
```

(1 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
