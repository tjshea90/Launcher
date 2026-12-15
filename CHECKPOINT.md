# CHECKPOINT 1965 — read me first, then TASKS.md

**Written:** 2026-12-15T08:01:09Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/go-perf-ab` · **builds on:** `7d91ae5` (this checkpoint is the commit after it)

## Just done
GO1 run3 49484850956: trampoline ~12.5ms of 35; first drawer open 904 vs 438ms; anim 0.5 no time gain (-22% cpu)

## Do this next
run4 traces (first open, home press) on v0.9.40

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  31af1a7 ckpt 1964: GO1 run2 49478174802 read: router +15ms vs direct, cold 320ms, drawer first o
  7d9ed40 ckpt 1963: GO1 run1 49472255391 read: router TotalTime=0 (trampoline), resume marker bro
  7da87ba ckpt 1962: GO1: device=go + section gb pushed (claude/go-perf-ab 6e9b537)
  265a9b3 ckpt 1961: HS9 done: ra run 49434277132, no idea wins (nopre worse/neutral, modeasync 2-
  8b64366 ckpt 1960: HS9: section ra + debug-only Exp switches (nopre, modeasync) + phase timing; 
```
