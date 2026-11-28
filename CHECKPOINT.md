# CHECKPOINT 1732 — read me first, then TASKS.md

**Written:** 2026-11-28T18:16:24Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `5f23957a` (this checkpoint is the commit after it)

## Just done
DB1 gate: 813 base,e1,x1,rb,last 1 FAIL (hidden reinstall poll, passed in 804), 814 n,o,ac 2 FAIL (AC8+AC2c; AC9/AC7 passed); ac lock checks: rebindwait + acdiag added

## Do this next
HEARTBEAT trig_01Kmz3dQBeUQG1HrVrXr1qPh. Dispatch n,o,ac twice (as 'n,o,ac' and 'ac,n,o' so the concurrency group differs) on the branch; read both (~18:35Z); both green => ship; red => read the acdiag INFO lines

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  92bacf95 ckpt 1731: DB1 gate: 810 rt, 811 pf, 812 pk+pm green; chain 809 stalled in base/o (emul
  4f69781f ckpt 1730: DB1 gate: 805 stalled in rt (emulator slow after lock; AA3 x3 FAIL) pf/pk/pm
  db06d529 ckpt 1729: DB1: core chain rerun #809 id 46170942378 dispatched 17:31Z
  89b99ad1 ckpt 1728: DB1 gate triage: run 808 ac SOLO green (31 PASS 0 FAIL, AC9 shows ROUTER sta
  8c94cc79 ckpt 1727: DB1: heartbeat ARMED trig_01Kmz3dQBeUQG1HrVrXr1qPh (every 2h at :21, next 18
  17083f23 ckpt 1726: DB1: gate run 804 core id 46167448801 FAILED 95 PASS 3 FAIL (AC9, AC7 x2: ha
  59e3b35f ckpt 1725: DB1: TASKS updated (DB1a/b ticked with proofs, DB1c gate ids, DB1e question 
  62b60228 ckpt 1724: DB1: RELEASE GATE dispatched 16:52Z on c3bc3492 (product code == 27deb707): 
  c3bc3492 ckpt 1723: DB1b: td run #803 id 46166725243 on 27deb707: 30 PASS 0 FAIL: A hold survive
  27deb707 ckpt 1722: DB1b: td run #802 (id 46165828462): A/B/C/E PASS again; D1/D2 showed 'Clear 
```

(5 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
