# CHECKPOINT 1786 — read me first, then TASKS.md

**Written:** 2026-12-02T06:11:59Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-6258bab3-87op10` · **builds on:** `c7b348bc` (this checkpoint is the commit after it)

## Just done
DE2 06:12Z: run 852 (n6,x,ka,se,lq,rt,pf,im r8f,aosp after the main() keep rule) died in the BUILD step on a Maven Central 429 (known trap, not a test result); re-dispatched. Running: 853 id 46820461798 (base,legacy,ss,gear r8f,aosp), 854 id 46820473026 (n6,x,ka,se,lq,rt,pf,im exp=trim control), 855 id 46820483875 (base,legacy,ss,gear exp=trim control); pr3 run 845 (r8f,aosp,loc): APK 2.68 MB, cold start no gain (463 vs 507/451 verify, 484 vs 465/480 sp)

## Do this next
read 853 854 855 and the re-dispatched n6,x,... r8f,aosp run (id: newest of gh api repos/tjshea90/Launcher/actions/workflows/emulator.yml/runs?event=workflow_dispatch&per_page=1): compare FAIL lists R8 vs control; then research Step 5, answer Tj, tick TASKS DE2, delete heartbeat trig_01LWsGPjr9Tb2q48ZDYWfasZ

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  c7b348bc ckpt 1785: DE2: extended R8 gate: 850 (ul,ul2,bt,ao) 49 PASS 0 FAIL and 851 (v,ps,ad,ae
  4ae68255 ckpt 1784: DE2: research Step 4 written: the pr3 repeats (836 843 844 r8f,aosp; 842 r8s
  d752ebbd ckpt 1783: DE2 05:41Z: Fragment InstantiationException in the crash buffer = the STOCK 
  3dd17cba ckpt 1782: DE2d 05:27Z all on branch ccr-6258bab3-87op10 (emulator.yml): EXTENDED R8 ga
  a1a17c4a ckpt 1781: DE2: CORE GATE ON FULL R8 + AOSP RULES GREEN: runs 839 (o,rb,last) 27 PASS 0
  40804b42 ckpt 1780: DE2: research file Step 3 written (pr3 results so far); pr3 repeats queued 0
  c89d5de4 ckpt 1779: DE2: pr3 run 836 (r8f,aosp, id 46812885885) is the first VALID paired run: s
  7d95df49 ckpt 1778: DE2: rx runs 837 (r8f stress): CRASH at process start, LauncherProvider.onCr
  31c1ad0e ckpt 1777: DE2: gate runs 831 832 833 (exp=r8f stress, no AOSP rules) FAILED at the bas
  bcc37a6e ckpt 1776: DE2: found the experimental R8 build lacked the AOSP Launcher3 keep rules (l
```
