# CHECKPOINT 1788 — read me first, then TASKS.md

**Written:** 2026-12-02T06:35:36Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-6258bab3-87op10` · **builds on:** `cd3e7b98` (this checkpoint is the commit after it)

## Just done
DE2g: scenario section pr4 (accessibility service ON/OFF/ON/OFF while the system All-apps list scrolls, plus 30 s idle on/off; release apk pr3-base.apk, speed-profile) + emulator.yml builds pr3-base.apk for pr3 OR pr4 (exp apk only for pr3); gate.sh --check agrees (57 sections); offline awk checks ok. Runs 856 (n6.. r8f,aosp) and 859 (legacy exp=trim control) still running; 857/858 legacy r8f,aosp failed only reset2 notification-clear (3 left after 10 polls) while 853 passed it

## Do this next
dispatch pr4 3x (sections pr4 / pr4,rx / rx,pr4, exp empty), read INFO PR4 lines of each (gh api .../jobs/<job>/logs, grep 'INFO  PR4'); read 856 + 859: if 859 (legacy alone, no R8) also FAILS reset2 then it is a legacy-needs-base order effect and not R8; then research Steps 5+6, answer Tj, delete heartbeat trig_01LWsGPjr9Tb2q48ZDYWfasZ

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  e4f1b369 ckpt 1787: DE2 06:20Z: 853 (base,legacy,ss,gear r8f,aosp) 119 PASS 1 FAIL = 'startup: C
  7423c039 ckpt 1786: DE2 06:12Z: run 852 (n6,x,ka,se,lq,rt,pf,im r8f,aosp after the main() keep r
  c7b348bc ckpt 1785: DE2: extended R8 gate: 850 (ul,ul2,bt,ao) 49 PASS 0 FAIL and 851 (v,ps,ad,ae
  4ae68255 ckpt 1784: DE2: research Step 4 written: the pr3 repeats (836 843 844 r8f,aosp; 842 r8s
  d752ebbd ckpt 1783: DE2 05:41Z: Fragment InstantiationException in the crash buffer = the STOCK 
  3dd17cba ckpt 1782: DE2d 05:27Z all on branch ccr-6258bab3-87op10 (emulator.yml): EXTENDED R8 ga
  a1a17c4a ckpt 1781: DE2: CORE GATE ON FULL R8 + AOSP RULES GREEN: runs 839 (o,rb,last) 27 PASS 0
  40804b42 ckpt 1780: DE2: research file Step 3 written (pr3 results so far); pr3 repeats queued 0
  c89d5de4 ckpt 1779: DE2: pr3 run 836 (r8f,aosp, id 46812885885) is the first VALID paired run: s
  7d95df49 ckpt 1778: DE2: rx runs 837 (r8f stress): CRASH at process start, LauncherProvider.onCr
```

(2 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
