# CHECKPOINT (SO1, written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-23T20:41:37Z · **Branch:** `claude/solitaire-return-speed` (mirrored to `main`) · **builds on:** `2b08323e` (this checkpoint is the commit after it)

## Just done
SO1 SAVE: the study's State section, CHECKPOINT and TASKS brought up to step 18 and to Tj's 'Yes, build it too'

## Do this next
Part A and B of v0.9.46 are being moved into the real code: write `RecentsPush` + `BlankCardActivity` (src/main, from src/debug SoPush / SoFillerActivity), then wire `QuickReturnRules` into `ReturnReset.run` (list in the study's State, 'In progress'). Read the runs 51428228722, 51432608209, 51432638937 as soon as they are completed (`bash tools/so1/results.sh <id>`); the table there says what each decides.

Everything else a new session needs (Tj's words, runs under way, switches, how to build / run / read the tests): `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`, section "State". Boxes: TASKS.md, SO1f to SO1i.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The SO1 session runs without the autosave hooks: it saves with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  2b08323e SO1 SAVE (unfinished): QuickReturnRules + tests (not wired in yet), helper scripts in tools/so1, all result blocks in research/so1-results
  d0b60f66 SO1: Tj said yes, build it too: tasks and handoff for v0.9.46
  00611043 SO1 step 18: after the second review: an icon must have been there before to count as gone, quick look after a direct home start, reconcile uses the 
  2418a439 SO1: PIN and double Home numbers, comments in their place
  87ac3b70 SO1 step 17: direct: a home started a moment ago is not Solitaire in front (PIN with nothing to clear ended on the home); plan p1
  a5b0cfcb SO1: PIN and keep-out numbers
  3e5a7002 SO1: plan q1: the real quick-settings tile
  c277284b SO1: third round, tile numbers
  f2c91e6a SO1 step 16: a staying icon is recognised after 120 ms instead of 700; plan e1
  811b5b57 SO1 step 15: with the return clean-up switched off the router stays the way home (only it starts Solitaire then)
```
