# CHECKPOINT 1737 — read me first, then TASKS.md

**Written:** 2026-11-28T18:46:19Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `86d17b38` (this checkpoint is the commit after it)

## Just done
DB1 SHIPPED: v0.9.21 (code 60) android.yml run 62 id 46176622544 success, Release published 18:37Z, recorded in BUILDLOG 18:44Z, HANDOFF 0zh + TASKS ticks written, heartbeat DELETED

## Do this next
Nothing Claude-owned is left for DB1. Waits on Tj: DB1d (restart helper, press tile + drawer icon with Kestrel open, send tablet report -> bash tools/tablet-intake.sh then read research/tablet/LATEST.md for the TIDY lines), DB1e (helper-free Force stop yes/no), Kestrel one-liner stopWithTask. Next job when Tj answers: TASKS DB1d/DB1e. Unexplained family CS2g (handshake near native crashes) stays open in TASKS

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M research/DB1_RELEASE_MESSAGE_DRAFT_2026-11-28.md

## Last ten checkpoints
```
  a00ed261 ckpt 1736: DB1: ship.sh passed (handoff, unit+lint, version 0.9.21/60) at 24c46939 == m
  24c46939 ckpt 1735: gated v0.9.21 (code 60) and pushed it: the handoff self-test, the full unit 
  a3f5e361 ckpt 1734: DB1 gate decision: 815 n,o,ac id 46174958527 GREEN (rebindwait build); 816 a
  13d9d99b ckpt 1733: DB1c gate record written to TASKS (run ids, readings, test fix); 815 n,o,ac 
  7aa54fe9 ckpt 1732: DB1 gate: 813 base,e1,x1,rb,last 1 FAIL (hidden reinstall poll, passed in 80
  92bacf95 ckpt 1731: DB1 gate: 810 rt, 811 pf, 812 pk+pm green; chain 809 stalled in base/o (emul
  4f69781f ckpt 1730: DB1 gate: 805 stalled in rt (emulator slow after lock; AA3 x3 FAIL) pf/pk/pm
  db06d529 ckpt 1729: DB1: core chain rerun #809 id 46170942378 dispatched 17:31Z
  89b99ad1 ckpt 1728: DB1 gate triage: run 808 ac SOLO green (31 PASS 0 FAIL, AC9 shows ROUTER sta
  8c94cc79 ckpt 1727: DB1: heartbeat ARMED trig_01Kmz3dQBeUQG1HrVrXr1qPh (every 2h at :21, next 18
```

(2 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
