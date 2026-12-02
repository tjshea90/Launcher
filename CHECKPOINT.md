# CHECKPOINT 1789 — read me first, then TASKS.md

**Written:** 2026-12-02T06:38:37Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-6258bab3-87op10` · **builds on:** `d6987d1c` (this checkpoint is the commit after it)

## Just done
DE2 06:45Z: 856 (n6,x,ka,se,lq,rt,pf,im r8f,aosp) 110 PASS 1 FAIL = AA1 'second swipe from the top still opens the panel' (section im), 0 launcher crashes, control 854 was 111/0; 857/858 (legacy alone r8f,aosp) fail only reset2 and control 859 (legacy alone, exp=trim, no R8) fails the SAME reset2 = section-order effect (legacy needs base), not R8. Triage runs for AA1: 863 id 46826034355 (pf,im r8f,aosp), 864 id 46826037704 (im,pf aosp,r8f), 865 id 46826041142 (pf,im exp=trim control). pr4 runs: 860 id 46825874180 (pr4), 861 id 46825877078 (pr4,rx), 862 id 46825880140 (rx,pr4)

## Do this next
read 863 864 865 (gh api repos/tjshea90/Launcher/actions/runs/<id>/jobs --jq '.jobs[0].id', then .../jobs/<job>/logs into the scratchpad, sed RESULTS block) and 860-862 (grep 'INFO  PR4' for the GAP + RESULT lines); decide AA1 flaky vs R8; write research Step 5 (R8 extended gate table) and Step 6 (pr4: accessibility service ON vs OFF); tick TASKS DE2d DE2g; answer Tj; delete heartbeat trig_01LWsGPjr9Tb2q48ZDYWfasZ

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  d6987d1c ckpt 1788: DE2g: scenario section pr4 (accessibility service ON/OFF/ON/OFF while the sy
  e4f1b369 ckpt 1787: DE2 06:20Z: 853 (base,legacy,ss,gear r8f,aosp) 119 PASS 1 FAIL = 'startup: C
  7423c039 ckpt 1786: DE2 06:12Z: run 852 (n6,x,ka,se,lq,rt,pf,im r8f,aosp after the main() keep r
  c7b348bc ckpt 1785: DE2: extended R8 gate: 850 (ul,ul2,bt,ao) 49 PASS 0 FAIL and 851 (v,ps,ad,ae
  4ae68255 ckpt 1784: DE2: research Step 4 written: the pr3 repeats (836 843 844 r8f,aosp; 842 r8s
  d752ebbd ckpt 1783: DE2 05:41Z: Fragment InstantiationException in the crash buffer = the STOCK 
  3dd17cba ckpt 1782: DE2d 05:27Z all on branch ccr-6258bab3-87op10 (emulator.yml): EXTENDED R8 ga
  a1a17c4a ckpt 1781: DE2: CORE GATE ON FULL R8 + AOSP RULES GREEN: runs 839 (o,rb,last) 27 PASS 0
  40804b42 ckpt 1780: DE2: research file Step 3 written (pr3 results so far); pr3 repeats queued 0
  c89d5de4 ckpt 1779: DE2: pr3 run 836 (r8f,aosp, id 46812885885) is the first VALID paired run: s
```
