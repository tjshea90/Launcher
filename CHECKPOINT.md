# CHECKPOINT 1722 — read me first, then TASKS.md

**Written:** 2026-11-28T16:44:00Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `ecdf4c28` (this checkpoint is the commit after it)

## Just done
DB1b: td run #802 (id 46165828462): A/B/C/E PASS again; D1/D2 showed 'Clear all button NOT FOUND': a tidy/pocket return asked for a COMPLETE clear but TjAccessibilityService.resetRecents still chose the old Clear-all-button method when clean_start is OFF (debug default); fixed: runReset(...,complete,...) -> recentsEmpty (card by card); all unit tests green

## Do this next
dispatch emulator.yml sections=td a third time on claude/fervent-bardeen-ursmax; expect D1 tasks 0 (hold stays = info), D2 notification 0; then bash tools/gate.sh 866c1947 (v0.9.20 base) and ship v0.9.21

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  f7bd990a ckpt 1721: DB1: LESSONS section written (origin vs facts, stopWithTask default false, ?
  c2bd332a ckpt 1720: DB1b: td run #801 (id 46164510452): A/B/C/E PASS = Tj's picture reproduced w
  972094f9 ckpt 1719: DB1b: code-review high done (6 findings: 3 fixed: second look needs a task l
  95dc134c ckpt 1718: DB1b: testnotifier hold mode (HoldService, extra hold=true, FOREGROUND_SERVI
  63716a23 ckpt 1717: DB1b: glue written: ReturnReset.run(c,pocket,tidyVia)+tidyStop+tidyLook (2nd
  3d77602f ckpt 1716: DB1: research/DB1_RETURN_TIDY_2026-11-28.md written (Kestrel KeepReadyServic
  3c09a442 ckpt 1715: DB1a findings written (Kestrel KeepReadyService = ongoing MIN foreground not
  a470d8c7 ckpt 1714: DB1: Tj's request (tile / icon return must tidy up: stop unnecessary apps + 
  5d72e97a ckpt 1713: DA1 FINISHED 2026-11-28: no product code changed, no release. Measured (runs
  4bf879b5 ckpt 1712: DA1b: dispatched emulator.yml sections=pr2 shots=true: run #800 id 460924849
```

(3 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
