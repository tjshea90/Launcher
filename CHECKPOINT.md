# CHECKPOINT 1791 — read me first, then TASKS.md

**Written:** 2026-12-02T07:14:33Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-6258bab3-87op10` · **builds on:** `1656ae2d` (this checkpoint is the commit after it)

## Just done
DE2 DONE 07:20Z: all experiments finished and written (research file BOTTOM LINE + Steps 1-6, LESSONS DE2 section, TASKS DE2a-DE2h ticked). Heartbeat trig_01LWsGPjr9Tb2q48ZDYWfasZ DELETED (none armed now). Findings: no lever speeds up cold start or lowers CPU; R8 r8f,aosp = APK -65 % odex -19 % reclaimable RAM -2..-4 MB only; trim/loc nothing; accessibility service costs 0.24 % + 0.4 % of a core while scrolling, 0.07 % idle. Gate flakes (AA1 pf,im; reset2 legacy alone; startup Clock after native crash) fail on the control too. Tj re-sent his DE2 message 07:12Z (INBOX) = DE2h, answered in the reply

## Do this next
send Tj the DE2 answer (in the reply of this turn, PROVEN vs ONLY REASONED, recommend shipping nothing); then only items that wait on Tj remain: DE1c (compile card), DA1f (fresh tablet report), DD1 (Spanish check of v0.9.23), DC1 (second tablet), DB1d/DB1e/DB2f; no heartbeat to arm unless a new job starts

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M TASKS.md

## Last ten checkpoints
```
  633aaf7f ckpt 1790: DE2g pr4 v2: first pr4 runs 860 862 (0 launcher ticks idle, service-OFF was 
  a43861c3 ckpt 1789: DE2 06:45Z: 856 (n6,x,ka,se,lq,rt,pf,im r8f,aosp) 110 PASS 1 FAIL = AA1 'sec
  d6987d1c ckpt 1788: DE2g: scenario section pr4 (accessibility service ON/OFF/ON/OFF while the sy
  e4f1b369 ckpt 1787: DE2 06:20Z: 853 (base,legacy,ss,gear r8f,aosp) 119 PASS 1 FAIL = 'startup: C
  7423c039 ckpt 1786: DE2 06:12Z: run 852 (n6,x,ka,se,lq,rt,pf,im r8f,aosp after the main() keep r
  c7b348bc ckpt 1785: DE2: extended R8 gate: 850 (ul,ul2,bt,ao) 49 PASS 0 FAIL and 851 (v,ps,ad,ae
  4ae68255 ckpt 1784: DE2: research Step 4 written: the pr3 repeats (836 843 844 r8f,aosp; 842 r8s
  d752ebbd ckpt 1783: DE2 05:41Z: Fragment InstantiationException in the crash buffer = the STOCK 
  3dd17cba ckpt 1782: DE2d 05:27Z all on branch ccr-6258bab3-87op10 (emulator.yml): EXTENDED R8 ga
  a1a17c4a ckpt 1781: DE2: CORE GATE ON FULL R8 + AOSP RULES GREEN: runs 839 (o,rb,last) 27 PASS 0
```

(5 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
