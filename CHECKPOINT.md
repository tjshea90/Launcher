# CHECKPOINT 1790 — read me first, then TASKS.md

**Written:** 2026-12-02T06:49:55Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-6258bab3-87op10` · **builds on:** `dd96c630` (this checkpoint is the commit after it)

## Just done
DE2g pr4 v2: first pr4 runs 860 862 (0 launcher ticks idle, service-OFF was never off: adb shell settings put ... "" loses the empty arg = 'Bad arguments', so ON/OFF pairs are really ON/ON = a noise floor: launcher +-0.5 ticks, system_server -7..-2 %, settings +-2 %, device busy +-1 %); run 861: our process burned ~1 core (2994 ticks in 30 s idle, 770 in a 9 s scroll) then died in a native crash of the ART Profile Saver thread (deflateEnd/free, same emulator crash family) - thread breakdown was empty (parse bug) so the spinner is unknown. v2 uses settings delete + a bound check and DA1's comm|stat dumps with trace_top.py --cpu per window

## Do this next
dispatch pr4 v2 five times (sections pr4 / pr4,rx / rx,pr4 / pr4,pr4 / rx,pr4,rx, exp empty), then read the INFO PR4 RESULT / THREADS / service lines of each; look for any window with launcher >50 ticks and name its thread; compare ON vs OFF only if 'service off: services bound=0'

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  a43861c3 ckpt 1789: DE2 06:45Z: 856 (n6,x,ka,se,lq,rt,pf,im r8f,aosp) 110 PASS 1 FAIL = AA1 'sec
  d6987d1c ckpt 1788: DE2g: scenario section pr4 (accessibility service ON/OFF/ON/OFF while the sy
  e4f1b369 ckpt 1787: DE2 06:20Z: 853 (base,legacy,ss,gear r8f,aosp) 119 PASS 1 FAIL = 'startup: C
  7423c039 ckpt 1786: DE2 06:12Z: run 852 (n6,x,ka,se,lq,rt,pf,im r8f,aosp after the main() keep r
  c7b348bc ckpt 1785: DE2: extended R8 gate: 850 (ul,ul2,bt,ao) 49 PASS 0 FAIL and 851 (v,ps,ad,ae
  4ae68255 ckpt 1784: DE2: research Step 4 written: the pr3 repeats (836 843 844 r8f,aosp; 842 r8s
  d752ebbd ckpt 1783: DE2 05:41Z: Fragment InstantiationException in the crash buffer = the STOCK 
  3dd17cba ckpt 1782: DE2d 05:27Z all on branch ccr-6258bab3-87op10 (emulator.yml): EXTENDED R8 ga
  a1a17c4a ckpt 1781: DE2: CORE GATE ON FULL R8 + AOSP RULES GREEN: runs 839 (o,rb,last) 27 PASS 0
  40804b42 ckpt 1780: DE2: research file Step 3 written (pr3 results so far); pr3 repeats queued 0
```

(1 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
