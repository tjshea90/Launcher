# CHECKPOINT 1958 — read me first, then TASKS.md

**Written:** 2026-12-14T21:20:28Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/launcher-audit-fixes-ok2ihd` · **builds on:** `c531696c` (this checkpoint is the commit after it)

## Just done
v0.9.39 shipped to claude/solitaire-patch-fix; android run 49395315594, emulator runs 49395307945 (base set) and 49395311057 (ss,sp,rt,ul) in flight

## Do this next
when all 3 green: gh release check v0.9.39, bash tools/record-release.sh v0.9.39 note; on red read FAILs (get_job_logs tail 80); tablet test HS8e waits on Tj

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  c531696c ckpt 1957: gated v0.9.39 (code 78) and pushed it: the handoff self-test, the full unit 
  8983c3a7 ckpt 1956: pre-ship: v0.9.39: Solitaire card closes in Quickstep Recents (no helper), l
  9ad0596d ckpt 1955: SHIPPED v0.9.38 (android 49249809760); HS7a-e,g done; HS7f = tablet test wai
  8e52671c ckpt 1954: HS7 gate: pt/grp2/fl-solo green; grp1 FL2 timing flake (fl solo 49242838202 
  3190dde2 ckpt 1953: HS7 research notes (cause, fix, sp results, no-ADB rule)
  d6bc882a ckpt 1952: HS7: android 49238844700 green, emulator sp 49238847683 all SP0-SP7 PASS; ga
  62746f78 ckpt 1951: HS7: v0.9.38 code 77; TASKS HS7g + no-ADB rule + root cause
  495fc053 ckpt 1950: HS7: healFront (window-list second opinion, 1.5 s quiet, cached 400 ms) in s
  562ae4c4 ckpt 1949: HS7: root cause fix - trackForeground ignores our own overlay windows; healF
  f6828dff ckpt 1948: HS7 code part 1: never the card over Solitaire, Solitaire before home in pat
```
