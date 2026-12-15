# CHECKPOINT 1960 — read me first, then TASKS.md

**Written:** 2026-12-15T01:00:07Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/launcher-audit-fixes-ok2ihd` · **builds on:** `f098dcea` (this checkpoint is the commit after it)

## Just done
HS9: section ra + debug-only Exp switches (nopre, modeasync) + phase timing; compiles, handoff green

## Do this next
dispatch emulator.yml sections=ra on claude/launcher-audit-fixes-ok2ihd, read INFO RA lines (get_job_logs tail 80), fix parser if first-events line shows a different log format

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  ca95a337 ckpt 1959: HS9 written (return-path A/B on CI)
  e6fa0cd7 ckpt 1958: v0.9.39 shipped to claude/solitaire-patch-fix; android run 49395315594, emul
  c531696c ckpt 1957: gated v0.9.39 (code 78) and pushed it: the handoff self-test, the full unit 
  8983c3a7 ckpt 1956: pre-ship: v0.9.39: Solitaire card closes in Quickstep Recents (no helper), l
  9ad0596d ckpt 1955: SHIPPED v0.9.38 (android 49249809760); HS7a-e,g done; HS7f = tablet test wai
  8e52671c ckpt 1954: HS7 gate: pt/grp2/fl-solo green; grp1 FL2 timing flake (fl solo 49242838202 
  3190dde2 ckpt 1953: HS7 research notes (cause, fix, sp results, no-ADB rule)
  d6bc882a ckpt 1952: HS7: android 49238844700 green, emulator sp 49238847683 all SP0-SP7 PASS; ga
  62746f78 ckpt 1951: HS7: v0.9.38 code 77; TASKS HS7g + no-ADB rule + root cause
  495fc053 ckpt 1950: HS7: healFront (window-list second opinion, 1.5 s quiet, cached 400 ms) in s
```

(3 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
