# CHECKPOINT 1729 — read me first, then TASKS.md

**Written:** 2026-11-28T17:33:04Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `89b99ad1` (this checkpoint is the commit after it)

## Just done
DB1: core chain rerun #809 id 46170942378 dispatched 17:31Z

## Do this next
HEARTBEAT trig_01Kmz3dQBeUQG1HrVrXr1qPh. Wait: run 805 id 46167451698 (ends 17:39Z, 45 min limit: read job 141048033908 tail 70, which section hung via INFO TIME) then #809 chain id 46170942378 (~17:50Z): list_workflow_jobs then get_job_logs tail 75. Green: ship.sh then android.yml full_build; red AC9: read 'AC9 detail' INFO lines then chain on tag v0.9.20

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  89b99ad1 ckpt 1728: DB1 gate triage: run 808 ac SOLO green (31 PASS 0 FAIL, AC9 shows ROUTER sta
  8c94cc79 ckpt 1727: DB1: heartbeat ARMED trig_01Kmz3dQBeUQG1HrVrXr1qPh (every 2h at :21, next 18
  17083f23 ckpt 1726: DB1: gate run 804 core id 46167448801 FAILED 95 PASS 3 FAIL (AC9, AC7 x2: ha
  59e3b35f ckpt 1725: DB1: TASKS updated (DB1a/b ticked with proofs, DB1c gate ids, DB1e question 
  62b60228 ckpt 1724: DB1: RELEASE GATE dispatched 16:52Z on c3bc3492 (product code == 27deb707): 
  c3bc3492 ckpt 1723: DB1b: td run #803 id 46166725243 on 27deb707: 30 PASS 0 FAIL: A hold survive
  27deb707 ckpt 1722: DB1b: td run #802 (id 46165828462): A/B/C/E PASS again; D1/D2 showed 'Clear 
  f7bd990a ckpt 1721: DB1: LESSONS section written (origin vs facts, stopWithTask default false, ?
  c2bd332a ckpt 1720: DB1b: td run #801 (id 46164510452): A/B/C/E PASS = Tj's picture reproduced w
  972094f9 ckpt 1719: DB1b: code-review high done (6 findings: 3 fixed: second look needs a task l
```
