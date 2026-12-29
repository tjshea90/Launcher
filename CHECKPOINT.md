# CHECKPOINT (written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-29T17:26:30Z · **Branch:** `claude/blank-cards-so3` (mirrored to `main`) · **builds on:** `0fd34a3` (this checkpoint is the commit after it)

## Just done
SO3: c5x shows our cards being held back on a very slow device (4 of 48 returns, push FAILED); new cases c8 (process dies) and c9 (Home pressed again and again)

## Do this next
read runs c6s 52571593460, c7s 52571657899 and the new c8 / c9s / c9x runs (ids in the study); then the fix: tidy when a Quickstep session begins (TaskOrigin.sessionStart's thread)

Everything else a new session needs (Tj's words, runs under way, findings): `research/SO3_LEFTOVER_CARDS_2026-12-29.md`, section "State". How to build / run / read the tests: `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`. Boxes: the last items of TASKS.md.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The Claude Duet sessions run without the autosave hooks: they save with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  0fd34a3 SO3: c5s and c7 read: only the helper's start of the game is held back; the cards live 1 to 2 s in a busy return and go 0.2 to 0.5 s after Quickstep b
  46f0504 SO3: notes
  9da7710 SO3: c5 read (nothing stays); c6 hung on a test-script fault (wait for every background job), repaired and split in c6 and c7
  bbb33ab SO3: candidate 4: the cards live until the shade step is over; plans c6, c6s sample Android's list
  7a5c4ed SO3: c3, c4 read; plans c5, c5s, c5x: eight presses of Home close together
  0bb117c SO3: a draft of the fix as a patch file, not applied: nothing is proven yet
  67f115d SO3: c2s read (nothing stays); plan c4: one more press of Home timed from the moment the return begins
  5bb52ff SO3: c1s read
  f430e77 SO3: c1 and c2 read (full speed: no card stays, but Android does hold back a start when Home is pressed a third time); plans c3, c3s: quick repeated p
  7bace50 SO3: run ids and Android 10's rules on held-back starts in the study
```
