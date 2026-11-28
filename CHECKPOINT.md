# CHECKPOINT 1723 — read me first, then TASKS.md

**Written:** 2026-11-28T16:51:52Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `565e722f` (this checkpoint is the commit after it)

## Just done
DB1b: td run #803 id 46166725243 on 27deb707: 30 PASS 0 FAIL: A hold survives the OLD return (Tj's picture), B/C switch ON + helper: no notification/process/card + TIDY line + second look, E double Home not tidy, D1 no helper: complete Recents clear takes the card (hold of a default service stays = Android rule), D2 no helper + stopWithTask service: hold ends

## Do this next
release gate for v0.9.21: gate.sh 866c1947 wants 4 runs/89 min; chosen: core (base,n,o,ac,e1,x1,rb,last) + related opt (y2,b4,n6,rt,pk,pm,x,td) + clean start (cs,cs2) as 3 runs, see grep of gate-map for rg/wf/ss/sr/pf descriptions; then bash ship.sh note; android.yml full_build; record-release; HANDOFF 0zh + TASKS ticks + answer to Tj (PROVEN vs ONLY REASONED; Kestrel stopWithTask; DB1e question)

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  27deb707 ckpt 1722: DB1b: td run #802 (id 46165828462): A/B/C/E PASS again; D1/D2 showed 'Clear 
  f7bd990a ckpt 1721: DB1: LESSONS section written (origin vs facts, stopWithTask default false, ?
  c2bd332a ckpt 1720: DB1b: td run #801 (id 46164510452): A/B/C/E PASS = Tj's picture reproduced w
  972094f9 ckpt 1719: DB1b: code-review high done (6 findings: 3 fixed: second look needs a task l
  95dc134c ckpt 1718: DB1b: testnotifier hold mode (HoldService, extra hold=true, FOREGROUND_SERVI
  63716a23 ckpt 1717: DB1b: glue written: ReturnReset.run(c,pocket,tidyVia)+tidyStop+tidyLook (2nd
  3d77602f ckpt 1716: DB1: research/DB1_RETURN_TIDY_2026-11-28.md written (Kestrel KeepReadyServic
  3c09a442 ckpt 1715: DB1a findings written (Kestrel KeepReadyService = ongoing MIN foreground not
  a470d8c7 ckpt 1714: DB1: Tj's request (tile / icon return must tidy up: stop unnecessary apps + 
  5d72e97a ckpt 1713: DA1 FINISHED 2026-11-28: no product code changed, no release. Measured (runs
```

(1 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
