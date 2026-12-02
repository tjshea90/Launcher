# CHECKPOINT 1787 — read me first, then TASKS.md

**Written:** 2026-12-02T06:18:19Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-6258bab3-87op10` · **builds on:** `7423c039` (this checkpoint is the commit after it)

## Just done
DE2 06:20Z: 853 (base,legacy,ss,gear r8f,aosp) 119 PASS 1 FAIL = 'startup: Clock in front' in section legacy, 2 s before NATIVE CRASH #2 (our process, launcher-loader thread, jemalloc via emulator GL pipe HostConnection::connect), controls 854 (111/0) 855 (120/0) clean; native crashes counted R8 runs 8 in 8 runs vs controls 1 in 4 runs (not significant, Fisher p~0.14). Confirm runs dispatched: 857 id 46823418892 (legacy exp=r8f,aosp) 858 id 46823421910 (legacy exp=aosp,r8f); 856 id 46822581733 (n6,x,ka,se,lq,rt,pf,im r8f,aosp) still running

## Do this next
read 857 858 856 (gh api repos/tjshea90/Launcher/actions/runs/<id>/jobs --jq '.jobs[0].id' then .../jobs/<job>/logs, RESULTS block); if 857 and 858 both pass the startup check call 853 a native-crash artifact; then research Step 5 in research/DE2_EMULATOR_EXPERIMENTS_2026-12-02.md, tick TASKS DE2d/DE2e/DE2f, answer Tj (PROVEN vs ONLY REASONED, recommend NOT shipping R8), delete heartbeat trig_01LWsGPjr9Tb2q48ZDYWfasZ

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  7423c039 ckpt 1786: DE2 06:12Z: run 852 (n6,x,ka,se,lq,rt,pf,im r8f,aosp after the main() keep r
  c7b348bc ckpt 1785: DE2: extended R8 gate: 850 (ul,ul2,bt,ao) 49 PASS 0 FAIL and 851 (v,ps,ad,ae
  4ae68255 ckpt 1784: DE2: research Step 4 written: the pr3 repeats (836 843 844 r8f,aosp; 842 r8s
  d752ebbd ckpt 1783: DE2 05:41Z: Fragment InstantiationException in the crash buffer = the STOCK 
  3dd17cba ckpt 1782: DE2d 05:27Z all on branch ccr-6258bab3-87op10 (emulator.yml): EXTENDED R8 ga
  a1a17c4a ckpt 1781: DE2: CORE GATE ON FULL R8 + AOSP RULES GREEN: runs 839 (o,rb,last) 27 PASS 0
  40804b42 ckpt 1780: DE2: research file Step 3 written (pr3 results so far); pr3 repeats queued 0
  c89d5de4 ckpt 1779: DE2: pr3 run 836 (r8f,aosp, id 46812885885) is the first VALID paired run: s
  7d95df49 ckpt 1778: DE2: rx runs 837 (r8f stress): CRASH at process start, LauncherProvider.onCr
  31c1ad0e ckpt 1777: DE2: gate runs 831 832 833 (exp=r8f stress, no AOSP rules) FAILED at the bas
```
