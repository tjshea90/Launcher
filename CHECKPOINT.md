# CHECKPOINT 1772 — read me first, then TASKS.md

**Written:** 2026-12-02T04:39:32Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-6258bab3-87op10` · **builds on:** `b0ac72fb` (this checkpoint is the commit after it)

## Just done
DE2c done: emulator.yml input exp (+ concurrency), step building pr3-base.apk/pr3-exp.apk, step putting the MINIFIED debuggable release (exp r8s/r8f + dbg manifest overlay app/exp-debuggable) in place of the debug apk; scenario section pr3 (paired A B A, verify + speed-profile, cold median of 7, PSS, cpu ticks, frames, sizes); local release sizes in research/DE2 file (r8f dex -83 pct); aapt2 confirms r8f,dbg apk is debuggable

## Do this next
DE2d: dispatch with gh api (POST repos/tjshea90/Launcher/actions/workflows/emulator.yml/dispatches -f ref=ccr-6258bab3-87op10 inputs[sections]=pr3 inputs[exp]=r8f, then r8s, then trim,loc); core gate on exp=r8f via tools/gate.sh groups; wait with a background timer, read RESULTS with tail_lines 80; E5 accessibility experiment next. Heartbeat trig_01LWsGPjr9Tb2q48ZDYWfasZ lives

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  292339c7 ckpt 1771: DE2c step 1: experiment switches added to app/build.gradle.kts (-Pexp=trim|l
  9a94a045 ckpt 1770: DE2 request written into TASKS.md (DE2a-DE2c, Tj: try every lever for speed 
  c645f786 ckpt 1769: DE1d: Tj asked 'none of the report can help?'; second look written (research
  a18a2b57 ckpt 1768: DE1 answered: all 13 claims of the APK-only review checked against source (r
  85c10e2b ckpt 1767: DE1: Tj uploaded the APK-only review doc; its 13 claims are listed in resear
  e1c530d0 ckpt 1766: DD1 DONE: v0.9.23 released and recorded (run 64); waits on Tj installing it 
  df331ffb ckpt 1765: DD1 v0.9.23 (code 62) shipped, android.yml run 64 id 46741388786 full_build=
  36fa5712 ckpt 1764: gated v0.9.23 (code 62) and pushed it: the handoff self-test, the full unit 
  cdf0032c ckpt 1763: pre-ship: Spanish power-menu texts (lock patch)
  eda61b34 ckpt 1762: DD1 gate dispatched: emulator.yml runs 827 (id 46738625289) 828 (46738631826
```

(8 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
