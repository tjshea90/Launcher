# CHECKPOINT 1969 — read me first, then TASKS.md

**Written:** 2026-12-15T11:37:43Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/go-perf-ab` · **builds on:** `0ee879f` (this checkpoint is the commit after it)

## Just done
GO1: run6 49512960226: pw not verified (first open 755 vs 770 ms); added cpo focus mode + simpleperf CP phase + prewarm log check

## Do this next
dispatch run7 exp=pw,cpo; read CP top functions

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M tools/gb_section.sh

## Last ten checkpoints
```
  0ee879f ckpt 1968: GO1: run5 49503350257 valid (first drawer open 754 vs 423 ms, trace: UI-threa
  7a263eb ckpt 1967: GO1: research switch pw (pre-draw hidden app drawer after bind, off by defaul
  d90db54 ckpt 1966: GO1 run4 49493287519 invalid: default home lost in round 1; added HOME check/
  48af354 ckpt 1965: GO1 run3 49484850956: trampoline ~12.5ms of 35; first drawer open 904 vs 438m
  31af1a7 ckpt 1964: GO1 run2 49478174802 read: router +15ms vs direct, cold 320ms, drawer first o
  7d9ed40 ckpt 1963: GO1 run1 49472255391 read: router TotalTime=0 (trampoline), resume marker bro
  7da87ba ckpt 1962: GO1: device=go + section gb pushed (claude/go-perf-ab 6e9b537)
  265a9b3 ckpt 1961: HS9 done: ra run 49434277132, no idea wins (nopre worse/neutral, modeasync 2-
  8b64366 ckpt 1960: HS9: section ra + debug-only Exp switches (nopre, modeasync) + phase timing; 
```
