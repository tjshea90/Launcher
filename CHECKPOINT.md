# CHECKPOINT (written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-29T18:04:24Z · **Branch:** `claude/blank-cards-so3` (mirrored to `main`) · **builds on:** `4489c14` (this checkpoint is the commit after it)

## Just done
SO3: the review's points taken in (no fault found in the app code); case c11: Home twice, then the screen off at once

## Do this next
read c11 / c11s (newest runs), then c8 52574739519, c10 52575572905, c10s 52575602801, k1 52575896361, k1s 52575926291, gate 52575979398 52576002817 52576026244, and n2 / n2s of both versions (ids in the study's table or the last checkpoint)

Everything else a new session needs (Tj's words, runs under way, findings): `research/SO3_LEFTOVER_CARDS_2026-12-29.md`, section "State". How to build / run / read the tests: `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`. Boxes: the last items of TASKS.md.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The Claude Duet sessions run without the autosave hooks: they save with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  4489c14 SO3: case k1: unlock into Quickstep, Recents, processor time and leaks, old and new behaviour turn by turn in one build
  569ee1a SO3: test token v47 (old behaviour in the same build), so case c10 shows before and after side by side; the launcher logs how long its look takes in a
  0a72a23 SO3: the repair: blank cards that an earlier return left are taken away in the background when a Quickstep session begins
  57cfb50 SO3: case c10: cards that stay for certain (process dead, helper away), for the before / after proof
  16d8243 SO3: c5x shows our cards being held back on a very slow device (4 of 48 returns, push FAILED); new cases c8 (process dies) and c9 (Home pressed again 
  0fd34a3 SO3: c5s and c7 read: only the helper's start of the game is held back; the cards live 1 to 2 s in a busy return and go 0.2 to 0.5 s after Quickstep b
  46f0504 SO3: notes
  9da7710 SO3: c5 read (nothing stays); c6 hung on a test-script fault (wait for every background job), repaired and split in c6 and c7
  bbb33ab SO3: candidate 4: the cards live until the shade step is over; plans c6, c6s sample Android's list
  7a5c4ed SO3: c3, c4 read; plans c5, c5s, c5x: eight presses of Home close together
```
