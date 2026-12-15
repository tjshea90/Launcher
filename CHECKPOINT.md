# CHECKPOINT 1964 — read me first, then TASKS.md

**Written:** 2026-12-15T07:05:13Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/go-perf-ab` · **builds on:** `96b625d` (this checkpoint is the commit after it)

## Just done
GO1 run2 49478174802 read: router +15ms vs direct, cold 320ms, drawer first open after restart ~800 vs 430 warm, KA: 1/8 kills off, 0/4 on

## Do this next
run3: timeline splits, cold drawer, PSS x3; then code variant

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  7d9ed40 ckpt 1963: GO1 run1 49472255391 read: router TotalTime=0 (trampoline), resume marker bro
  7da87ba ckpt 1962: GO1: device=go + section gb pushed (claude/go-perf-ab 6e9b537)
  265a9b3 ckpt 1961: HS9 done: ra run 49434277132, no idea wins (nopre worse/neutral, modeasync 2-
  8b64366 ckpt 1960: HS9: section ra + debug-only Exp switches (nopre, modeasync) + phase timing; 
```
