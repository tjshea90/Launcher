# CHECKPOINT 1751 — read me first, then TASKS.md

**Written:** 2026-11-28T20:00:56Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `0b783578` (this checkpoint is the commit after it)

## Just done
DB2 gate dispatched 19:59Z: 5 runs (n6,uf,cs2,cu,pf | e1,cs,rt,rb,last | x1,n,ac,wf,sf | base,legacy,y2,b4,o,nq,pk | rg); td already green (run 819)

## Do this next
HEARTBEAT trig_018YoH1LNxtFokvRezpWCw1S. At ~20:24Z list in_progress/queued emulator.yml runs for ids, then list_workflow_jobs + get_job_logs tail 60 for each of the 5; triage reds by solo rerun (never blind rerun); then ship.sh v0.9.22 -> android.yml full_build -> record-release -> answer Tj -> delete heartbeat

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  0b783578 ckpt 1750: DB2b: td run 819 id 46183229472 = 38 PASS 0 FAIL (two holds both stopped; D1
  e5c15265 ckpt 1749: DB2b: td two-app run in flight (CI, dispatched 19:49Z)
  e9096b6a ckpt 1748: DB2b review fixes: since list cleared at every return, readShade deadline fi
  f5efa53f ckpt 1747: DB2b review fix: Clear all respects its switch; td phase F (two holding apps
  b88ff037 ckpt 1746: DB2c: Setup 1b turns the Accessibility helper on without the shell helper (A
  8caf30e1 ckpt 1745: DB2b PROVEN on emulator: td run 818 id 46181978098 = 34 PASS 0 FAIL; no help
  07b1e7c9 ckpt 1744: DB2b: td phase D now expects the no-helper return to END a plain foreground 
  cb02eced ckpt 1743: DB2b code: ShadeStopRules + queue Force stop drive + shade read + ReturnRese
  1521eef9 ckpt 1742: DB2b probe nh run 817 green: app uid needs DUMP + USAGE_STATS for dumpsys ac
  23fb41b6 ckpt 1741: DB2b: emulator probe section nh (app-uid dumpsys reads) added
```
