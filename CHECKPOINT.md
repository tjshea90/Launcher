# CHECKPOINT 1778 — read me first, then TASKS.md

**Written:** 2026-12-02T05:14:00Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-6258bab3-87op10` · **builds on:** `31c1ad0e` (this checkpoint is the commit after it)

## Just done
DE2: rx runs 837 (r8f stress): CRASH at process start, LauncherProvider.onCreate -> MainProcessInitializer (ResourceBasedOverride default object, clazz.newInstance(): R8 dropped the default constructor) = exactly what the AOSP rule keeps; rx run 838 (r8f,aosp): starts fine, 0 crashes. Local mapping pg_map_id equals the CI build's (builds are deterministic, retrace works). Dispatched core gate on r8f,aosp (3 groups)

## Do this next
read the 3 gate runs (ids from gh api .../workflows/emulator.yml/runs?event=workflow_dispatch&per_page=3, titles Emulator [o,rb,last] / [base,n] / [x1,e1,ac] exp=r8f,aosp) at ~05:30Z; pr3 runs 830 834 835 836 (ids 46811665865 46812278285 46812289389 46812885885) are due now: read INFO PR3 lines. Heartbeat trig_01LWsGPjr9Tb2q48ZDYWfasZ lives

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  31c1ad0e ckpt 1777: DE2: gate runs 831 832 833 (exp=r8f stress, no AOSP rules) FAILED at the bas
  bcc37a6e ckpt 1776: DE2: found the experimental R8 build lacked the AOSP Launcher3 keep rules (l
  7d9299c3 ckpt 1775: DE2d: builds of runs 830-833 passed; dispatched 04:46Z run 834 id 4681227828
  7cb918e9 ckpt 1774: DE2d dispatched 04:41Z on branch ccr-6258bab3-87op10: emulator.yml run 830 i
  83a9f555 ckpt 1773: emulator.yml run-name shows sections and exp so parallel runs can be told ap
  d0736fef ckpt 1772: DE2c done: emulator.yml input exp (+ concurrency), step building pr3-base.ap
  292339c7 ckpt 1771: DE2c step 1: experiment switches added to app/build.gradle.kts (-Pexp=trim|l
  9a94a045 ckpt 1770: DE2 request written into TASKS.md (DE2a-DE2c, Tj: try every lever for speed 
  c645f786 ckpt 1769: DE1d: Tj asked 'none of the report can help?'; second look written (research
  a18a2b57 ckpt 1768: DE1 answered: all 13 claims of the APK-only review checked against source (r
```
