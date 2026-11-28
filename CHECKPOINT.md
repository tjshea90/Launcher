# CHECKPOINT 1728 — read me first, then TASKS.md

**Written:** 2026-11-28T17:31:29Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `86fb68bf` (this checkpoint is the commit after it)

## Just done
DB1 gate triage: run 808 ac SOLO green (31 PASS 0 FAIL, AC9 shows ROUTER start stock + handshake accepted) so run 804's AC9/AC7 FAILs are chain-dependent (no NATIVE CRASH line in 804, AC9 log empty); added AC9/AC7 detail diagnostics (clicks seen of 10, gesture duration, keyguard, a11y bound, lock log tail) printed only on failure; 805 id 46167451698 still running (limit 17:38Z)

## Do this next
dispatch the core chain base,e1,x1,n,o,ac,rb,last on the branch with the new diagnostics (emulator.yml sections), HEARTBEAT trig_01Kmz3dQBeUQG1HrVrXr1qPh; read run 805 job 141048033908 after 17:39Z (which section hung? INFO TIME lines); if AC9 fails again read 'AC9 detail' INFO lines, then run the chain on tag v0.9.20 as baseline

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  8c94cc79 ckpt 1727: DB1: heartbeat ARMED trig_01Kmz3dQBeUQG1HrVrXr1qPh (every 2h at :21, next 18
  17083f23 ckpt 1726: DB1: gate run 804 core id 46167448801 FAILED 95 PASS 3 FAIL (AC9, AC7 x2: ha
  59e3b35f ckpt 1725: DB1: TASKS updated (DB1a/b ticked with proofs, DB1c gate ids, DB1e question 
  62b60228 ckpt 1724: DB1: RELEASE GATE dispatched 16:52Z on c3bc3492 (product code == 27deb707): 
  c3bc3492 ckpt 1723: DB1b: td run #803 id 46166725243 on 27deb707: 30 PASS 0 FAIL: A hold survive
  27deb707 ckpt 1722: DB1b: td run #802 (id 46165828462): A/B/C/E PASS again; D1/D2 showed 'Clear 
  f7bd990a ckpt 1721: DB1: LESSONS section written (origin vs facts, stopWithTask default false, ?
  c2bd332a ckpt 1720: DB1b: td run #801 (id 46164510452): A/B/C/E PASS = Tj's picture reproduced w
  972094f9 ckpt 1719: DB1b: code-review high done (6 findings: 3 fixed: second look needs a task l
  95dc134c ckpt 1718: DB1b: testnotifier hold mode (HoldService, extra hold=true, FOREGROUND_SERVI
```

(6 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
