# CHECKPOINT 1731 — read me first, then TASKS.md

**Written:** 2026-11-28T18:03:12Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `4e0315ed` (this checkpoint is the commit after it)

## Just done
DB1 gate: 810 rt, 811 pf, 812 pk+pm green; chain 809 stalled in base/o (emulator stall) cancelled; split reruns base,e1,x1,rb,last + n,o,ac dispatched 18:03Z

## Do this next
HEARTBEAT trig_01Kmz3dQBeUQG1HrVrXr1qPh. ~18:16Z read the two new runs (list in_progress for ids; get_job_logs tail 60). Both green: set versionCode 60 / versionName 0.9.21 in app/build.gradle.kts, bash ship.sh 'DB1 tidy return', android.yml full_build=true on the branch, get_release_by_tag v0.9.21, record-release.sh, HANDOFF 0zh, TASKS ticks, answer Tj. AC9 red: read AC9 detail INFO lines, then n,o,ac on tag v0.9.20

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  4f69781f ckpt 1730: DB1 gate: 805 stalled in rt (emulator slow after lock; AA3 x3 FAIL) pf/pk/pm
  db06d529 ckpt 1729: DB1: core chain rerun #809 id 46170942378 dispatched 17:31Z
  89b99ad1 ckpt 1728: DB1 gate triage: run 808 ac SOLO green (31 PASS 0 FAIL, AC9 shows ROUTER sta
  8c94cc79 ckpt 1727: DB1: heartbeat ARMED trig_01Kmz3dQBeUQG1HrVrXr1qPh (every 2h at :21, next 18
  17083f23 ckpt 1726: DB1: gate run 804 core id 46167448801 FAILED 95 PASS 3 FAIL (AC9, AC7 x2: ha
  59e3b35f ckpt 1725: DB1: TASKS updated (DB1a/b ticked with proofs, DB1c gate ids, DB1e question 
  62b60228 ckpt 1724: DB1: RELEASE GATE dispatched 16:52Z on c3bc3492 (product code == 27deb707): 
  c3bc3492 ckpt 1723: DB1b: td run #803 id 46166725243 on 27deb707: 30 PASS 0 FAIL: A hold survive
  27deb707 ckpt 1722: DB1b: td run #802 (id 46165828462): A/B/C/E PASS again; D1/D2 showed 'Clear 
  f7bd990a ckpt 1721: DB1: LESSONS section written (origin vs facts, stopWithTask default false, ?
```

(4 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
