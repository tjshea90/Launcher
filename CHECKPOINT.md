# CHECKPOINT (written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-29T18:09:40Z · **Branch:** `claude/blank-cards-so3` (mirrored to `main`) · **builds on:** `6219f10` (this checkpoint is the commit after it)

## Just done
SO3: n2 pair read: two machines differ too much to compare builds; plans v1, v2, v1s compare old and repaired returns turn by turn on one machine

## Do this next
read v1, v2, v1s (newest runs), c11 52581540506 / c11s 52581569133, k2 52581788711 / k2s 52581817184, c2 52581864126 c2s 52581893913 c7 52581920047, trial build 52582193828; then release if nothing is slower

Everything else a new session needs (Tj's words, runs under way, findings): `research/SO3_LEFTOVER_CARDS_2026-12-29.md`, section "State". How to build / run / read the tests: `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`. Boxes: the last items of TASKS.md.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The Claude Duet sessions run without the autosave hooks: they save with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  6219f10 SO3: version 0.9.48 / code 87 set for the trial build (nothing released)
  0e1f77b SO3: before / after proven (12 of 12 sessions showed the cards, 0 of 12 with the repair); gate 170 PASS 0 FAIL; longer unlock test k2
  c89369f SO3: the review's points taken in (no fault found in the app code); case c11: Home twice, then the screen off at once
  4489c14 SO3: case k1: unlock into Quickstep, Recents, processor time and leaks, old and new behaviour turn by turn in one build
  569ee1a SO3: test token v47 (old behaviour in the same build), so case c10 shows before and after side by side; the launcher logs how long its look takes in a
  0a72a23 SO3: the repair: blank cards that an earlier return left are taken away in the background when a Quickstep session begins
  57cfb50 SO3: case c10: cards that stay for certain (process dead, helper away), for the before / after proof
  16d8243 SO3: c5x shows our cards being held back on a very slow device (4 of 48 returns, push FAILED); new cases c8 (process dies) and c9 (Home pressed again 
  0fd34a3 SO3: c5s and c7 read: only the helper's start of the game is held back; the cards live 1 to 2 s in a busy return and go 0.2 to 0.5 s after Quickstep b
  46f0504 SO3: notes
```
