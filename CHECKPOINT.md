# CHECKPOINT 1785 — read me first, then TASKS.md

**Written:** 2026-12-02T05:53:32Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-6258bab3-87op10` · **builds on:** `4ae68255` (this checkpoint is the commit after it)

## Just done
DE2: extended R8 gate: 850 (ul,ul2,bt,ao) 49 PASS 0 FAIL and 851 (v,ps,ad,ae) 44 PASS 0 FAIL green; 848 (n6,x,ka,se,lq,rt,pf,im) 101 PASS 10 FAIL and 849 (base,legacy,ss,gear) 116 PASS 3 FAIL, 0 launcher crashes. Found: InputProbe and ShellProbe are also started by name (app_process) and R8 removed their main(): rule added to app/proguard-exp.pro (keep every main of com.tj.launcher). Re-running both groups on r8f,aosp plus UNMINIFIED controls (exp=trim)

## Do this next
read the 4 new runs (titles: Emulator [n6,x,ka,se,lq,rt,pf,im] exp=r8f,aosp / exp=trim and [base,legacy,ss,gear] exp=r8f,aosp / exp=trim; ids from gh api repos/tjshea90/Launcher/actions/workflows/emulator.yml/runs?event=workflow_dispatch&per_page=4); compare FAIL lists R8 vs control: a FAIL only in R8 = a real R8 problem (find the by-name use); equal FAILs = flaky scenario. Then Step 5 in the research file and the answer to Tj; heartbeat trig_01LWsGPjr9Tb2q48ZDYWfasZ

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M app/proguard-exp.pro

## Last ten checkpoints
```
  4ae68255 ckpt 1784: DE2: research Step 4 written: the pr3 repeats (836 843 844 r8f,aosp; 842 r8s
  d752ebbd ckpt 1783: DE2 05:41Z: Fragment InstantiationException in the crash buffer = the STOCK 
  3dd17cba ckpt 1782: DE2d 05:27Z all on branch ccr-6258bab3-87op10 (emulator.yml): EXTENDED R8 ga
  a1a17c4a ckpt 1781: DE2: CORE GATE ON FULL R8 + AOSP RULES GREEN: runs 839 (o,rb,last) 27 PASS 0
  40804b42 ckpt 1780: DE2: research file Step 3 written (pr3 results so far); pr3 repeats queued 0
  c89d5de4 ckpt 1779: DE2: pr3 run 836 (r8f,aosp, id 46812885885) is the first VALID paired run: s
  7d95df49 ckpt 1778: DE2: rx runs 837 (r8f stress): CRASH at process start, LauncherProvider.onCr
  31c1ad0e ckpt 1777: DE2: gate runs 831 832 833 (exp=r8f stress, no AOSP rules) FAILED at the bas
  bcc37a6e ckpt 1776: DE2: found the experimental R8 build lacked the AOSP Launcher3 keep rules (l
  7d9299c3 ckpt 1775: DE2d: builds of runs 830-833 passed; dispatched 04:46Z run 834 id 4681227828
```
