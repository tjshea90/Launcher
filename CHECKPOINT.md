# CHECKPOINT 1779 — read me first, then TASKS.md

**Written:** 2026-12-02T05:17:17Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-6258bab3-87op10` · **builds on:** `5607d528` (this checkpoint is the commit after it)

## Just done
DE2: pr3 run 836 (r8f,aosp, id 46812885885) is the first VALID paired run: speed-profile cold median 391 ms vs base 478/468 (-17 pct), verify 463 vs 481/478 (-3 pct, noise), odex 6.87 -> 5.56 MB (-19 pct), profile hot 15042 -> 6538, dex -77 pct; PSS total is noise (+-8 MB, software GL native heap), Code row -20..35 pct. Runs 830/834 (r8f, r8s WITHOUT aosp) crash at start = no data; run 835 trim,loc: no runtime effect (cold 312/295 vs base 296..299/273..287, odex same). pr3 now repeats a state that hits the emulator's native crash; tools/pr3_table.py formats a job log

## Do this next
dispatch pr3 repeats: r8s,aosp / r8f,aosp / aosp,r8f (different string = different concurrency group) / r8f,aosp,loc; read the 3 core gate runs 839-841 on r8f,aosp (ids 46815399584 46815411431 46815423428); then write research file steps 3-5 and the answer to Tj. Heartbeat trig_01LWsGPjr9Tb2q48ZDYWfasZ lives

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  7d95df49 ckpt 1778: DE2: rx runs 837 (r8f stress): CRASH at process start, LauncherProvider.onCr
  31c1ad0e ckpt 1777: DE2: gate runs 831 832 833 (exp=r8f stress, no AOSP rules) FAILED at the bas
  bcc37a6e ckpt 1776: DE2: found the experimental R8 build lacked the AOSP Launcher3 keep rules (l
  7d9299c3 ckpt 1775: DE2d: builds of runs 830-833 passed; dispatched 04:46Z run 834 id 4681227828
  7cb918e9 ckpt 1774: DE2d dispatched 04:41Z on branch ccr-6258bab3-87op10: emulator.yml run 830 i
  83a9f555 ckpt 1773: emulator.yml run-name shows sections and exp so parallel runs can be told ap
  d0736fef ckpt 1772: DE2c done: emulator.yml input exp (+ concurrency), step building pr3-base.ap
  292339c7 ckpt 1771: DE2c step 1: experiment switches added to app/build.gradle.kts (-Pexp=trim|l
  9a94a045 ckpt 1770: DE2 request written into TASKS.md (DE2a-DE2c, Tj: try every lever for speed 
  c645f786 ckpt 1769: DE1d: Tj asked 'none of the report can help?'; second look written (research
```

(3 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
