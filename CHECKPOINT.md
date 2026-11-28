# CHECKPOINT 1724 — read me first, then TASKS.md

**Written:** 2026-11-28T16:54:01Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `c3bc3492` (this checkpoint is the commit after it)

## Just done
DB1: RELEASE GATE dispatched 16:52Z on c3bc3492 (product code == 27deb707): run 804 id 46167448801 = base,e1,x1,n,o,ac,rb,last (core); run 805 id 46167451698 = y2,b4,n6,x,pf,rt,pk,pm; run 806 id 46166... see next = cs,cs2 id 46167454272; run 807 id 46167457680 = rg. Deviation from gate.sh (4 runs/89 min): skipped lq uf ss sr wf vo (additive helper job / test app manifest only; reasons in TASKS DB1c). Tier 0 (unit tests + lint) running locally

## Do this next
read each run: actions_list list_workflow_jobs resource_id=<run id> filter latest -> get_job_logs tail_lines 60; expected done: 807 ~16:58Z, 806 ~17:07Z, 805 ~17:09Z, 804 ~17:11Z; /tmp/claude-0/tier0.txt has the local unit test + lint result; then bash ship.sh 'DB1 tidy return'; android.yml full_build=true on the branch; get_release_by_tag v0.9.21; bash tools/record-release.sh v0.9.21 'note' only after green

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  c3bc3492 ckpt 1723: DB1b: td run #803 id 46166725243 on 27deb707: 30 PASS 0 FAIL: A hold survive
  27deb707 ckpt 1722: DB1b: td run #802 (id 46165828462): A/B/C/E PASS again; D1/D2 showed 'Clear 
  f7bd990a ckpt 1721: DB1: LESSONS section written (origin vs facts, stopWithTask default false, ?
  c2bd332a ckpt 1720: DB1b: td run #801 (id 46164510452): A/B/C/E PASS = Tj's picture reproduced w
  972094f9 ckpt 1719: DB1b: code-review high done (6 findings: 3 fixed: second look needs a task l
  95dc134c ckpt 1718: DB1b: testnotifier hold mode (HoldService, extra hold=true, FOREGROUND_SERVI
  63716a23 ckpt 1717: DB1b: glue written: ReturnReset.run(c,pocket,tidyVia)+tidyStop+tidyLook (2nd
  3d77602f ckpt 1716: DB1: research/DB1_RETURN_TIDY_2026-11-28.md written (Kestrel KeepReadyServic
  3c09a442 ckpt 1715: DB1a findings written (Kestrel KeepReadyService = ongoing MIN foreground not
  a470d8c7 ckpt 1714: DB1: Tj's request (tile / icon return must tidy up: stop unnecessary apps + 
```
