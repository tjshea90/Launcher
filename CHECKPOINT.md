# CHECKPOINT 1784 — read me first, then TASKS.md

**Written:** 2026-12-02T05:50:24Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-6258bab3-87op10` · **builds on:** `d752ebbd` (this checkpoint is the commit after it)

## Just done
DE2: research Step 4 written: the pr3 repeats (836 843 844 r8f,aosp; 842 r8s,aosp; 835 trim,loc) show NO measurable cold-start or CPU gain from any lever (R8 first run -17 pct was noise: +9 +9 in the repeats), RAM: file-backed -2..4 MB with R8 full, APK 9.8 -> 3.5 MB, odex -19 pct; trim/loc nothing. Core gate on r8f,aosp green (106 PASS). Still running: pr3 run 845 id 46816044938 (r8f,aosp,loc) and extended gate 848 id 46817114962, 849 id 46817126247, 850 id 46817137333, 851 id 46817147937 (all exp=r8f,aosp)

## Do this next
when 845 and 848-851 finish: read them (gh api .../runs/<id>/jobs --jq .jobs[0].id; gh api .../jobs/<job>/logs; RESULTS block; python3 -I tools/pr3_table.py for 845), add Step 5 to research/DE2_EMULATOR_EXPERIMENTS_2026-12-02.md; then DE2f: answer Tj in plain words (PROVEN vs ONLY REASONED): nothing speeds up the launcher in the emulator; R8 only saves storage and 2-4 MB of reclaimable memory and needs his OK; recommend NOT shipping R8 for that; keep the switches (default off). Tick TASKS DE2d/DE2e/DE2f, delete heartbeat trig_01LWsGPjr9Tb2q48ZDYWfasZ (delete_trigger) when the answer is sent. If a session starts cold: bash tools/resume.sh, read research/DE2 file

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M research/DE2_EMULATOR_EXPERIMENTS_2026-12-02.md

## Last ten checkpoints
```
  d752ebbd ckpt 1783: DE2 05:41Z: Fragment InstantiationException in the crash buffer = the STOCK 
  3dd17cba ckpt 1782: DE2d 05:27Z all on branch ccr-6258bab3-87op10 (emulator.yml): EXTENDED R8 ga
  a1a17c4a ckpt 1781: DE2: CORE GATE ON FULL R8 + AOSP RULES GREEN: runs 839 (o,rb,last) 27 PASS 0
  40804b42 ckpt 1780: DE2: research file Step 3 written (pr3 results so far); pr3 repeats queued 0
  c89d5de4 ckpt 1779: DE2: pr3 run 836 (r8f,aosp, id 46812885885) is the first VALID paired run: s
  7d95df49 ckpt 1778: DE2: rx runs 837 (r8f stress): CRASH at process start, LauncherProvider.onCr
  31c1ad0e ckpt 1777: DE2: gate runs 831 832 833 (exp=r8f stress, no AOSP rules) FAILED at the bas
  bcc37a6e ckpt 1776: DE2: found the experimental R8 build lacked the AOSP Launcher3 keep rules (l
  7d9299c3 ckpt 1775: DE2d: builds of runs 830-833 passed; dispatched 04:46Z run 834 id 4681227828
  7cb918e9 ckpt 1774: DE2d dispatched 04:41Z on branch ccr-6258bab3-87op10: emulator.yml run 830 i
```
