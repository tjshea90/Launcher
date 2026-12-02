# CHECKPOINT 1780 — read me first, then TASKS.md

**Written:** 2026-12-02T05:19:38Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-6258bab3-87op10` · **builds on:** `c89d5de4` (this checkpoint is the commit after it)

## Just done
DE2: research file Step 3 written (pr3 results so far); pr3 repeats queued 05:17Z: run 842 id 46816011549 = r8s,aosp; 843 id 46816022870 = r8f,aosp; 844 id 46816033440 = aosp,r8f; 845 id 46816044938 = r8f,aosp,loc; core gate on r8f,aosp = runs 839 id 46815399584 (o,rb,last), 840 id 46815411431 (base,n), 841 id 46815423428 (x1,e1,ac); local proxy check scratchpad/proxy-check.txt (dex hash of r8f,aosp vs r8f,aosp,dbg)

## Do this next
1) read gates 839-841: gh api repos/tjshea90/Launcher/actions/runs/<id>/jobs --jq .jobs[0].id then gh api repos/tjshea90/Launcher/actions/jobs/<job>/logs | sed -n '/===== RESULTS/,/END RESULTS/p'; a FAIL list like 'custom mode: our Launcher is on screen' = the app crashed (rx_report prints RX trace lines; retrace with a local build of the same switches, mapping id must equal the CI map id); 2) read pr3 runs 842-845 with python3 -I tools/pr3_table.py <log> (dedupes, cold COLD-only); 3) write research Step 4 (proxy check + repeats + gate), decide: ship nothing / loc / R8 (needs Tj OK), then DE2f answer to Tj with PROVEN vs ONLY REASONED; heartbeat trig_01LWsGPjr9Tb2q48ZDYWfasZ lives, delete it when done

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M research/DE2_EMULATOR_EXPERIMENTS_2026-12-02.md

## Last ten checkpoints
```
  c89d5de4 ckpt 1779: DE2: pr3 run 836 (r8f,aosp, id 46812885885) is the first VALID paired run: s
  7d95df49 ckpt 1778: DE2: rx runs 837 (r8f stress): CRASH at process start, LauncherProvider.onCr
  31c1ad0e ckpt 1777: DE2: gate runs 831 832 833 (exp=r8f stress, no AOSP rules) FAILED at the bas
  bcc37a6e ckpt 1776: DE2: found the experimental R8 build lacked the AOSP Launcher3 keep rules (l
  7d9299c3 ckpt 1775: DE2d: builds of runs 830-833 passed; dispatched 04:46Z run 834 id 4681227828
  7cb918e9 ckpt 1774: DE2d dispatched 04:41Z on branch ccr-6258bab3-87op10: emulator.yml run 830 i
  83a9f555 ckpt 1773: emulator.yml run-name shows sections and exp so parallel runs can be told ap
  d0736fef ckpt 1772: DE2c done: emulator.yml input exp (+ concurrency), step building pr3-base.ap
  292339c7 ckpt 1771: DE2c step 1: experiment switches added to app/build.gradle.kts (-Pexp=trim|l
  9a94a045 ckpt 1770: DE2 request written into TASKS.md (DE2a-DE2c, Tj: try every lever for speed 
```
