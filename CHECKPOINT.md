# CHECKPOINT (written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-29T17:31:21Z · **Branch:** `claude/blank-cards-so3` (mirrored to `main`) · **builds on:** `0a72a23` (this checkpoint is the commit after it)

## Just done
SO3: test token v47 (old behaviour in the same build), so case c10 shows before and after side by side; the launcher logs how long its look takes in a test build

## Do this next
read c9s 52574680883, c9x 52574709394, c8 52574739519 (v0.9.47 app code) and c10 / c10s (before and after in one build, ids in the study); then the comparison runs n2, n2s on tag v0.9.47 and on this branch

Everything else a new session needs (Tj's words, runs under way, findings): `research/SO3_LEFTOVER_CARDS_2026-12-29.md`, section "State". How to build / run / read the tests: `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`. Boxes: the last items of TASKS.md.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The Claude Duet sessions run without the autosave hooks: they save with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  0a72a23 SO3: the repair: blank cards that an earlier return left are taken away in the background when a Quickstep session begins
  57cfb50 SO3: case c10: cards that stay for certain (process dead, helper away), for the before / after proof
  16d8243 SO3: c5x shows our cards being held back on a very slow device (4 of 48 returns, push FAILED); new cases c8 (process dies) and c9 (Home pressed again 
  0fd34a3 SO3: c5s and c7 read: only the helper's start of the game is held back; the cards live 1 to 2 s in a busy return and go 0.2 to 0.5 s after Quickstep b
  46f0504 SO3: notes
  9da7710 SO3: c5 read (nothing stays); c6 hung on a test-script fault (wait for every background job), repaired and split in c6 and c7
  bbb33ab SO3: candidate 4: the cards live until the shade step is over; plans c6, c6s sample Android's list
  7a5c4ed SO3: c3, c4 read; plans c5, c5s, c5x: eight presses of Home close together
  0bb117c SO3: a draft of the fix as a patch file, not applied: nothing is proven yet
  67f115d SO3: c2s read (nothing stays); plan c4: one more press of Home timed from the moment the return begins
```
