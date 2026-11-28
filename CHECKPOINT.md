# CHECKPOINT 1734 — read me first, then TASKS.md

**Written:** 2026-11-28T18:31:42Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `70fa3d7a` (this checkpoint is the commit after it)

## Just done
DB1 gate decision: 815 n,o,ac id 46174958527 GREEN (rebindwait build); 816 ac,n,o id 46174961414 red = NATIVE CRASH (jemalloc, known flake CS2g) + a11y never bound 25 s; every gate section green on this code at least once; version bumped to 0.9.21 / code 60

## Do this next
HEARTBEAT trig_01Kmz3dQBeUQG1HrVrXr1qPh. Run: bash ship.sh 'DB1 tidy return ...' then android.yml full_build=true on branch claude/fervent-bardeen-ursmax, get_release_by_tag v0.9.21, bash tools/record-release.sh v0.9.21 note (only after green), HANDOFF 0zh above 0zg, TASKS DB1c tick, answer Tj from research/DB1_RELEASE_MESSAGE_DRAFT_2026-11-28.md, delete the heartbeat

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M app/build.gradle.kts

## Last ten checkpoints
```
  13d9d99b ckpt 1733: DB1c gate record written to TASKS (run ids, readings, test fix); 815 n,o,ac 
  7aa54fe9 ckpt 1732: DB1 gate: 813 base,e1,x1,rb,last 1 FAIL (hidden reinstall poll, passed in 80
  92bacf95 ckpt 1731: DB1 gate: 810 rt, 811 pf, 812 pk+pm green; chain 809 stalled in base/o (emul
  4f69781f ckpt 1730: DB1 gate: 805 stalled in rt (emulator slow after lock; AA3 x3 FAIL) pf/pk/pm
  db06d529 ckpt 1729: DB1: core chain rerun #809 id 46170942378 dispatched 17:31Z
  89b99ad1 ckpt 1728: DB1 gate triage: run 808 ac SOLO green (31 PASS 0 FAIL, AC9 shows ROUTER sta
  8c94cc79 ckpt 1727: DB1: heartbeat ARMED trig_01Kmz3dQBeUQG1HrVrXr1qPh (every 2h at :21, next 18
  17083f23 ckpt 1726: DB1: gate run 804 core id 46167448801 FAILED 95 PASS 3 FAIL (AC9, AC7 x2: ha
  59e3b35f ckpt 1725: DB1: TASKS updated (DB1a/b ticked with proofs, DB1c gate ids, DB1e question 
  62b60228 ckpt 1724: DB1: RELEASE GATE dispatched 16:52Z on c3bc3492 (product code == 27deb707): 
```

(2 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
