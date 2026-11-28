# CHECKPOINT 1720 — read me first, then TASKS.md

**Written:** 2026-11-28T16:33:46Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `5d61ba43` (this checkpoint is the commit after it)

## Just done
DB1b: td run #801 (id 46164510452): A/B/C/E PASS = Tj's picture reproduced with the old return, fixed with the switch ON + helper; D (no helper) FAILED because Android's stopWithTask default is FALSE (Kestrel's manifest believes true): fixed docs/messages, unreadable lists print ?, test app got HoldTaskService (stopWithTask=true), td phase D split into D1 (default hold, info) and D2 (stopWithTask hold must end) + RESET diagnostics; 2 new JVM tests red then green

## Do this next
dispatch emulator.yml sections=td again on branch claude/fervent-bardeen-ursmax (inputs {sections: td}); read the RESULTS block (job id via actions_list list_workflow_jobs, get_job_logs tail_lines 70): D1 info lines say why the card stayed; fix from evidence; then bash tools/gate.sh <base> and ship v0.9.21; tell Tj about Kestrel stopWithTask (section 5 of research/DB1_RETURN_TIDY_2026-11-28.md)

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M research/DB1_RETURN_TIDY_2026-11-28.md

## Last ten checkpoints
```
  972094f9 ckpt 1719: DB1b: code-review high done (6 findings: 3 fixed: second look needs a task l
  95dc134c ckpt 1718: DB1b: testnotifier hold mode (HoldService, extra hold=true, FOREGROUND_SERVI
  63716a23 ckpt 1717: DB1b: glue written: ReturnReset.run(c,pocket,tidyVia)+tidyStop+tidyLook (2nd
  3d77602f ckpt 1716: DB1: research/DB1_RETURN_TIDY_2026-11-28.md written (Kestrel KeepReadyServic
  3c09a442 ckpt 1715: DB1a findings written (Kestrel KeepReadyService = ongoing MIN foreground not
  a470d8c7 ckpt 1714: DB1: Tj's request (tile / icon return must tidy up: stop unnecessary apps + 
  5d72e97a ckpt 1713: DA1 FINISHED 2026-11-28: no product code changed, no release. Measured (runs
  4bf879b5 ckpt 1712: DA1b: dispatched emulator.yml sections=pr2 shots=true: run #800 id 460924849
  be0acfae ckpt 1711: DA1b: pr2 run 3 prepared (true verify baseline via compile -m verify -f, sta
  15eb44cd ckpt 1710: DA1b: run #799 id 46091238924 RESULT: release apk profile pipeline WORKS (pr
```

(7 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
