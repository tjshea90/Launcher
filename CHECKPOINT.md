# CHECKPOINT 1777 — read me first, then TASKS.md

**Written:** 2026-12-02T05:04:38Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-6258bab3-87op10` · **builds on:** `cc6af0bb` (this checkpoint is the commit after it)

## Just done
DE2: gate runs 831 832 833 (exp=r8f stress, no AOSP rules) FAILED at the basics: Home shows the Select-a-Home-app chooser (ResolverActivity), our launcher does not come up (22 FAIL in base,n). No stack trace in the logs, so scenario got rx_report (crash buffer INFO lines at the end of any run with exp set, EXP env in emulator.yml) + 1-minute section rx

## Do this next
dispatch rx with exp=r8f and exp=r8f,aosp; retrace the trace with the local mapping scratchpad/mapping-r8f-dbg.txt (retrace in /opt/android-sdk/cmdline-tools/*/bin) ; pr3 runs 830 834 835 836 land ~05:20Z. Heartbeat trig_01LWsGPjr9Tb2q48ZDYWfasZ lives

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  bcc37a6e ckpt 1776: DE2: found the experimental R8 build lacked the AOSP Launcher3 keep rules (l
  7d9299c3 ckpt 1775: DE2d: builds of runs 830-833 passed; dispatched 04:46Z run 834 id 4681227828
  7cb918e9 ckpt 1774: DE2d dispatched 04:41Z on branch ccr-6258bab3-87op10: emulator.yml run 830 i
  83a9f555 ckpt 1773: emulator.yml run-name shows sections and exp so parallel runs can be told ap
  d0736fef ckpt 1772: DE2c done: emulator.yml input exp (+ concurrency), step building pr3-base.ap
  292339c7 ckpt 1771: DE2c step 1: experiment switches added to app/build.gradle.kts (-Pexp=trim|l
  9a94a045 ckpt 1770: DE2 request written into TASKS.md (DE2a-DE2c, Tj: try every lever for speed 
  c645f786 ckpt 1769: DE1d: Tj asked 'none of the report can help?'; second look written (research
  a18a2b57 ckpt 1768: DE1 answered: all 13 claims of the APK-only review checked against source (r
  85c10e2b ckpt 1767: DE1: Tj uploaded the APK-only review doc; its 13 claims are listed in resear
```

(2 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
