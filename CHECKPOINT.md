# CHECKPOINT 1736 — read me first, then TASKS.md

**Written:** 2026-11-28T18:36:13Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `24c46939` (this checkpoint is the commit after it)

## Just done
DB1: ship.sh passed (handoff, unit+lint, version 0.9.21/60) at 24c46939 == main; android.yml full_build run 62 id 46176622544 dispatched 18:34Z

## Do this next
HEARTBEAT trig_01Kmz3dQBeUQG1HrVrXr1qPh. ~18:45Z: list_workflow_jobs resource_id 46176622544 (conclusion), get_release_by_tag v0.9.21; green => bash tools/record-release.sh v0.9.21 with the note from ckpt 1735 next text (CHECKPOINT history); then HANDOFF 0zh above 0zg, TASKS DB1c tick + DB1 status, answer Tj from research/DB1_RELEASE_MESSAGE_DRAFT_2026-11-28.md with the Release link on its own line, delete the heartbeat

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  24c46939 ckpt 1735: gated v0.9.21 (code 60) and pushed it: the handoff self-test, the full unit 
  a3f5e361 ckpt 1734: DB1 gate decision: 815 n,o,ac id 46174958527 GREEN (rebindwait build); 816 a
  13d9d99b ckpt 1733: DB1c gate record written to TASKS (run ids, readings, test fix); 815 n,o,ac 
  7aa54fe9 ckpt 1732: DB1 gate: 813 base,e1,x1,rb,last 1 FAIL (hidden reinstall poll, passed in 80
  92bacf95 ckpt 1731: DB1 gate: 810 rt, 811 pf, 812 pk+pm green; chain 809 stalled in base/o (emul
  4f69781f ckpt 1730: DB1 gate: 805 stalled in rt (emulator slow after lock; AA3 x3 FAIL) pf/pk/pm
  db06d529 ckpt 1729: DB1: core chain rerun #809 id 46170942378 dispatched 17:31Z
  89b99ad1 ckpt 1728: DB1 gate triage: run 808 ac SOLO green (31 PASS 0 FAIL, AC9 shows ROUTER sta
  8c94cc79 ckpt 1727: DB1: heartbeat ARMED trig_01Kmz3dQBeUQG1HrVrXr1qPh (every 2h at :21, next 18
  17083f23 ckpt 1726: DB1: gate run 804 core id 46167448801 FAILED 95 PASS 3 FAIL (AC9, AC7 x2: ha
```
