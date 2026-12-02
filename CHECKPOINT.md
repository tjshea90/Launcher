# CHECKPOINT 1782 — read me first, then TASKS.md

**Written:** 2026-12-02T05:28:10Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-6258bab3-87op10` · **builds on:** `a1a17c4a` (this checkpoint is the commit after it)

## Just done
DE2d 05:27Z all on branch ccr-6258bab3-87op10 (emulator.yml): EXTENDED R8 gate on exp=r8f,aosp: run 848 id 46817114962 = n6,x,ka,se,lq,rt,pf,im; 849 id 46817126247 = base,legacy,ss,gear; 850 id 46817137333 = ul,ul2,bt,ao; 851 id 46817147937 = v,ps,ad,ae. Control for the Fragment exception in the crash buffer: 846 id 46817030432 = base,n exp=trim (unminified); 847 id 46817033745 = base,n exp=r8f,aosp (new report prints crashes of other processes). pr3 repeats: 842 id 46816011549 r8s,aosp; 843 id 46816022870 r8f,aosp; 844 id 46816033440 aosp,r8f; 845 id 46816044938 r8f,aosp,loc

## Do this next
when they finish (~05:45-05:55Z): per run gh api repos/tjshea90/Launcher/actions/runs/<id>/jobs --jq .jobs[0].id ; gh api repos/tjshea90/Launcher/actions/jobs/<job>/logs > file ; sed -n '/===== RESULTS/,/END RESULTS/p' file | grep -E '^(FAIL|INFO  (RX|NATIVE CRASH #[0-9]+ of))' ; pr3: python3 -I tools/pr3_table.py file. Then research Step 4+5 (all gate counts, repeats, loc/trim verdict), write the answer to Tj (PROVEN vs ONLY REASONED; R8 only with his OK, loc is a language trade-off), delete heartbeat trig_01LWsGPjr9Tb2q48ZDYWfasZ when done

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  a1a17c4a ckpt 1781: DE2: CORE GATE ON FULL R8 + AOSP RULES GREEN: runs 839 (o,rb,last) 27 PASS 0
  40804b42 ckpt 1780: DE2: research file Step 3 written (pr3 results so far); pr3 repeats queued 0
  c89d5de4 ckpt 1779: DE2: pr3 run 836 (r8f,aosp, id 46812885885) is the first VALID paired run: s
  7d95df49 ckpt 1778: DE2: rx runs 837 (r8f stress): CRASH at process start, LauncherProvider.onCr
  31c1ad0e ckpt 1777: DE2: gate runs 831 832 833 (exp=r8f stress, no AOSP rules) FAILED at the bas
  bcc37a6e ckpt 1776: DE2: found the experimental R8 build lacked the AOSP Launcher3 keep rules (l
  7d9299c3 ckpt 1775: DE2d: builds of runs 830-833 passed; dispatched 04:46Z run 834 id 4681227828
  7cb918e9 ckpt 1774: DE2d dispatched 04:41Z on branch ccr-6258bab3-87op10: emulator.yml run 830 i
  83a9f555 ckpt 1773: emulator.yml run-name shows sections and exp so parallel runs can be told ap
  d0736fef ckpt 1772: DE2c done: emulator.yml input exp (+ concurrency), step building pr3-base.ap
```
