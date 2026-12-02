# CHECKPOINT 1776 — read me first, then TASKS.md

**Written:** 2026-12-02T04:51:38Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-6258bab3-87op10` · **builds on:** `90f884a1` (this checkpoint is the commit after it)

## Just done
DE2: found the experimental R8 build lacked the AOSP Launcher3 keep rules (launcher3/proguard.flags); added switch aosp (r8s,aosp / r8f,aosp = realistic candidates; plain r8f = stress test, what runs 830-833 test). Local release sizes with aosp: r8s,aosp dex 2.79 MB, r8f,aosp dex 1.90 MB

## Do this next
dispatch pr3 exp=r8f,aosp; wait for timer2 (05:02Z) then read gate runs 831/832/833; later gate r8f,aosp too if the stress variant passed or failed for a rules reason. Heartbeat trig_01LWsGPjr9Tb2q48ZDYWfasZ lives

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  7d9299c3 ckpt 1775: DE2d: builds of runs 830-833 passed; dispatched 04:46Z run 834 id 4681227828
  7cb918e9 ckpt 1774: DE2d dispatched 04:41Z on branch ccr-6258bab3-87op10: emulator.yml run 830 i
  83a9f555 ckpt 1773: emulator.yml run-name shows sections and exp so parallel runs can be told ap
  d0736fef ckpt 1772: DE2c done: emulator.yml input exp (+ concurrency), step building pr3-base.ap
  292339c7 ckpt 1771: DE2c step 1: experiment switches added to app/build.gradle.kts (-Pexp=trim|l
  9a94a045 ckpt 1770: DE2 request written into TASKS.md (DE2a-DE2c, Tj: try every lever for speed 
  c645f786 ckpt 1769: DE1d: Tj asked 'none of the report can help?'; second look written (research
  a18a2b57 ckpt 1768: DE1 answered: all 13 claims of the APK-only review checked against source (r
  85c10e2b ckpt 1767: DE1: Tj uploaded the APK-only review doc; its 13 claims are listed in resear
  e1c530d0 ckpt 1766: DD1 DONE: v0.9.23 released and recorded (run 64); waits on Tj installing it 
```

(1 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
