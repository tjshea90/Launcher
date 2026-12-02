# CHECKPOINT 1783 — read me first, then TASKS.md

**Written:** 2026-12-02T05:40:29Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-6258bab3-87op10` · **builds on:** `3dd17cba` (this checkpoint is the commit after it)

## Just done
DE2 05:41Z: Fragment InstantiationException in the crash buffer = the STOCK Calendar app (com.android.calendar DayFragment), not ours, pre-existing (also in the unminified control). BUT base,n runs 846 (id 46817030432, exp=trim, UNMINIFIED control) and 847 (id 46817033745, exp=r8f,aosp) both FAILED the same 4 checks: 'crash breaker switched to quickstep', 'after the breaker Home shows the stock launcher', 'AR1 Launcher control grouped / Restore everything reachable' (35 PASS 4 FAIL); run 840 (same sections, r8f,aosp, earlier code) was 39 PASS 0 FAIL; scenario diff 1778..HEAD only touches pr3 and rx_report, so this is flaky or environmental, NOT R8 (the control fails too). Logs: scratchpad/gate-46817030432.log gate-46817033745.log gate-46815411431.log

## Do this next
compare the INFO 'breaker diag' / 'AR1: group headers missing' lines of the three logs (grep -n 'breaker diag\|AR1:' file) to see why; if it is a flaky timing test fix the test (tools/emulator_scenario.sh, section base, the crash-breaker block near line 259 and the AR1 check) rather than rerun; runs still going: pr3 842-845 and extended gate 848-851 (ids in the previous ckpt 1782). Heartbeat trig_01LWsGPjr9Tb2q48ZDYWfasZ lives

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  3dd17cba ckpt 1782: DE2d 05:27Z all on branch ccr-6258bab3-87op10 (emulator.yml): EXTENDED R8 ga
  a1a17c4a ckpt 1781: DE2: CORE GATE ON FULL R8 + AOSP RULES GREEN: runs 839 (o,rb,last) 27 PASS 0
  40804b42 ckpt 1780: DE2: research file Step 3 written (pr3 results so far); pr3 repeats queued 0
  c89d5de4 ckpt 1779: DE2: pr3 run 836 (r8f,aosp, id 46812885885) is the first VALID paired run: s
  7d95df49 ckpt 1778: DE2: rx runs 837 (r8f stress): CRASH at process start, LauncherProvider.onCr
  31c1ad0e ckpt 1777: DE2: gate runs 831 832 833 (exp=r8f stress, no AOSP rules) FAILED at the bas
  bcc37a6e ckpt 1776: DE2: found the experimental R8 build lacked the AOSP Launcher3 keep rules (l
  7d9299c3 ckpt 1775: DE2d: builds of runs 830-833 passed; dispatched 04:46Z run 834 id 4681227828
  7cb918e9 ckpt 1774: DE2d dispatched 04:41Z on branch ccr-6258bab3-87op10: emulator.yml run 830 i
  83a9f555 ckpt 1773: emulator.yml run-name shows sections and exp so parallel runs can be told ap
```
