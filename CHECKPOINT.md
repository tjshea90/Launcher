# CHECKPOINT (written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-29T19:11:19Z · **Branch:** `claude/blank-cards-so3` (mirrored to `main`) · **builds on:** `f0963f0` (this checkpoint is the commit after it)

## Just done
SO3: final results in the study: nothing slower, gate green on the final code; comments made exact

## Do this next
read the six repeats of cs (ids in the study, Final results); if the branch is not worse than v0.9.47: bash tools/test_handoff.sh, android.yml full_build=true (publishes v0.9.48), check the Release, tools/record-release.sh, docs

Everything else a new session needs (Tj's words, runs under way, findings): `research/SO3_LEFTOVER_CARDS_2026-12-29.md`, section "State". How to build / run / read the tests: `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`. Boxes: the last items of TASKS.md.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The Claude Duet sessions run without the autosave hooks: they save with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  f0963f0 SO3: the look for old cards now runs one second after the unlock, so it shares nothing with it
  3d409d1 SO3: gate again: one run hit the emulator's native crash before the session began; repeated on both versions
  ff62928 SO3: k2 read: unlock, Recents, processor and memory the same as v0.9.47
  5c72e13 SO3: results c11s, c2s
  5f63e0e SO3: the cause is proven: Home twice and the side key at once leaves 8 cards, 3 of 3; leftOver also stands back when the mode is custom again (a newer
  768c396 SO3: c7 with the repair good; trial build 52582193828 green (not published)
  2f8c643 SO3: n2s pair read (the repair's machine was the faster one there)
  19dc6e8 SO3: n2 pair read: two machines differ too much to compare builds; plans v1, v2, v1s compare old and repaired returns turn by turn on one machine
  6219f10 SO3: version 0.9.48 / code 87 set for the trial build (nothing released)
  0e1f77b SO3: before / after proven (12 of 12 sessions showed the cards, 0 of 12 with the repair); gate 170 PASS 0 FAIL; longer unlock test k2
```
