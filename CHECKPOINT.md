# CHECKPOINT 1775 — read me first, then TASKS.md

**Written:** 2026-12-02T04:48:08Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-6258bab3-87op10` · **builds on:** `7cb918e9` (this checkpoint is the commit after it)

## Just done
DE2d: builds of runs 830-833 passed; dispatched 04:46Z run 834 id 46812278285 = pr3 exp=r8s, run 835 id 46812289389 = pr3 exp=trim,loc (all on branch ccr-6258bab3-87op10). Decided NOT to build the accessibility A/B (CG1B: apps send content changes anyway while any cache-using service is on, nothing actionable; the key filter cannot be measured with adb input, which bypasses the InputFilter): both go into the report as ONLY REASONED

## Do this next
read gate runs 831/832/833 at ~05:02Z (gh api repos/tjshea90/Launcher/actions/runs/<id>/jobs for the job id, then gh api repos/tjshea90/Launcher/actions/jobs/<jobid>/logs | tail -80), pr3 runs 830/834/835 at ~05:20Z (INFO PR3 RESULT lines); then fill research/DE2 file step 3-5, decide winners. Heartbeat trig_01LWsGPjr9Tb2q48ZDYWfasZ lives

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  7cb918e9 ckpt 1774: DE2d dispatched 04:41Z on branch ccr-6258bab3-87op10: emulator.yml run 830 i
  83a9f555 ckpt 1773: emulator.yml run-name shows sections and exp so parallel runs can be told ap
  d0736fef ckpt 1772: DE2c done: emulator.yml input exp (+ concurrency), step building pr3-base.ap
  292339c7 ckpt 1771: DE2c step 1: experiment switches added to app/build.gradle.kts (-Pexp=trim|l
  9a94a045 ckpt 1770: DE2 request written into TASKS.md (DE2a-DE2c, Tj: try every lever for speed 
  c645f786 ckpt 1769: DE1d: Tj asked 'none of the report can help?'; second look written (research
  a18a2b57 ckpt 1768: DE1 answered: all 13 claims of the APK-only review checked against source (r
  85c10e2b ckpt 1767: DE1: Tj uploaded the APK-only review doc; its 13 claims are listed in resear
  e1c530d0 ckpt 1766: DD1 DONE: v0.9.23 released and recorded (run 64); waits on Tj installing it 
  df331ffb ckpt 1765: DD1 v0.9.23 (code 62) shipped, android.yml run 64 id 46741388786 full_build=
```
