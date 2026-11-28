# CHECKPOINT 1718 — read me first, then TASKS.md

**Written:** 2026-11-28T16:19:03Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `dcb889d6` (this checkpoint is the commit after it)

## Just done
DB1b: testnotifier hold mode (HoldService, extra hold=true, FOREGROUND_SERVICE perm) + emulator section td (A OFF premise, B ON+helper, C app in front, E double Home, D no helper) + gate-map td row + emulator.yml description; test_handoff 54/0, gate.sh --check ok, testnotifier compiles

## Do this next
dispatch emulator.yml sections=td on branch claude/fervent-bardeen-ursmax (mcp__github__actions_run_trigger run_workflow), read RESULTS block (get_job_logs tail 80), fix td/product from evidence; then /code-review high on the diff; then bash tools/gate.sh <base>; ship v0.9.21

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  63716a23 ckpt 1717: DB1b: glue written: ReturnReset.run(c,pocket,tidyVia)+tidyStop+tidyLook (2nd
  3d77602f ckpt 1716: DB1: research/DB1_RETURN_TIDY_2026-11-28.md written (Kestrel KeepReadyServic
  3c09a442 ckpt 1715: DB1a findings written (Kestrel KeepReadyService = ongoing MIN foreground not
  a470d8c7 ckpt 1714: DB1: Tj's request (tile / icon return must tidy up: stop unnecessary apps + 
  5d72e97a ckpt 1713: DA1 FINISHED 2026-11-28: no product code changed, no release. Measured (runs
  4bf879b5 ckpt 1712: DA1b: dispatched emulator.yml sections=pr2 shots=true: run #800 id 460924849
  be0acfae ckpt 1711: DA1b: pr2 run 3 prepared (true verify baseline via compile -m verify -f, sta
  15eb44cd ckpt 1710: DA1b: run #799 id 46091238924 RESULT: release apk profile pipeline WORKS (pr
  9b11c154 ckpt 1709: DA1: LESSONS.md section for this pass (profiler method, debuggable apk caps 
  7cb3367c ckpt 1708: DA1b: run #798 id 46086858124 FAILED in the workflow step 'Build the release
```

(4 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
