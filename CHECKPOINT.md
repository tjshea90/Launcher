# CHECKPOINT 1781 — read me first, then TASKS.md

**Written:** 2026-12-02T05:25:37Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-6258bab3-87op10` · **builds on:** `40804b42` (this checkpoint is the commit after it)

## Just done
DE2: CORE GATE ON FULL R8 + AOSP RULES GREEN: runs 839 (o,rb,last) 27 PASS 0 FAIL, 840 (base,n) 39 PASS 0 FAIL, 841 (x1,e1,ac) 40 PASS 0 FAIL, 0 crashes of com.tj.launcher; local dex of r8f,aosp is byte-identical (sha 9772566338, same map id) with and without the dbg manifest flag, so the gate tested exactly the plain minified release code. Open: crash buffer of run 840 holds a Fragment InstantiationException / NoSuchMethodException of ANOTHER process (not ours); rx_report now prints crashes of other processes (RX other lines)

## Do this next
dispatch the control: sections base,n exp=trim (unminified, rx_report on) to see whether that Fragment exception pre-exists (Settings opening a look-alike?) ; read pr3 repeats 842-845 (ids 46816011549 46816022870 46816033440 46816044938) ~05:45Z with tools/pr3_table.py; research Step 4; answer Tj. Heartbeat trig_01LWsGPjr9Tb2q48ZDYWfasZ lives

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M tools/emulator_scenario.sh

## Last ten checkpoints
```
  40804b42 ckpt 1780: DE2: research file Step 3 written (pr3 results so far); pr3 repeats queued 0
  c89d5de4 ckpt 1779: DE2: pr3 run 836 (r8f,aosp, id 46812885885) is the first VALID paired run: s
  7d95df49 ckpt 1778: DE2: rx runs 837 (r8f stress): CRASH at process start, LauncherProvider.onCr
  31c1ad0e ckpt 1777: DE2: gate runs 831 832 833 (exp=r8f stress, no AOSP rules) FAILED at the bas
  bcc37a6e ckpt 1776: DE2: found the experimental R8 build lacked the AOSP Launcher3 keep rules (l
  7d9299c3 ckpt 1775: DE2d: builds of runs 830-833 passed; dispatched 04:46Z run 834 id 4681227828
  7cb918e9 ckpt 1774: DE2d dispatched 04:41Z on branch ccr-6258bab3-87op10: emulator.yml run 830 i
  83a9f555 ckpt 1773: emulator.yml run-name shows sections and exp so parallel runs can be told ap
  d0736fef ckpt 1772: DE2c done: emulator.yml input exp (+ concurrency), step building pr3-base.ap
  292339c7 ckpt 1771: DE2c step 1: experiment switches added to app/build.gradle.kts (-Pexp=trim|l
```
