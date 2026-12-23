# CHECKPOINT (SO1, written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-23T20:42:55Z · **Branch:** `claude/solitaire-return-speed` (mirrored to `main`) · **builds on:** `aeb112a3` (this checkpoint is the commit after it)

## Just done
SO1f/g UNFINISHED (does not compile yet: Exp still names SoPush): RecentsPush + BlankCardActivity in src/main

## Do this next
Wire it in: ReturnReset.run -> runQuick with the fallback, ProfileSession.startCustomHome without Exp, the PIN door / reconcile / coverAtEnter / icons in TjAccessibilityService, Exp cut down to old / fix / rel (study State, 'In progress', steps 3 to 7). Read runs 51428228722, 51432608209, 51432638937 when completed.

Everything else a new session needs (Tj's words, runs under way, switches, how to build / run / read the tests): `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`, section "State". Boxes: TASKS.md, SO1f to SO1i.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The SO1 session runs without the autosave hooks: it saves with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  aeb112a3 SO1 SAVE: HANDOFF entry, the last tables and the second review in the study
  077a3101 SO1 SAVE: the study's State section, CHECKPOINT and TASKS brought up to step 18 and to Tj's 'Yes, build it too'
  2b08323e SO1 SAVE (unfinished): QuickReturnRules + tests (not wired in yet), helper scripts in tools/so1, all result blocks in research/so1-results
  d0b60f66 SO1: Tj said yes, build it too: tasks and handoff for v0.9.46
  00611043 SO1 step 18: after the second review: an icon must have been there before to count as gone, quick look after a direct home start, reconcile uses the 
  2418a439 SO1: PIN and double Home numbers, comments in their place
  87ac3b70 SO1 step 17: direct: a home started a moment ago is not Solitaire in front (PIN with nothing to clear ended on the home); plan p1
  a5b0cfcb SO1: PIN and keep-out numbers
  3e5a7002 SO1: plan q1: the real quick-settings tile
  c277284b SO1: third round, tile numbers
```
