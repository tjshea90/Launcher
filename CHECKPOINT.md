# CHECKPOINT (SO1, written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-23T22:00:42Z · **Branch:** `claude/solitaire-return-speed` (mirrored to `main`) · **builds on:** `2db2198c` (this checkpoint is the commit after it)

## Just done
SO1i: ci.yml green on 2796157f; release gate started (run ids and sections in research/so1-results/gate-runs.txt), plus so plans n1 51448126876, n3 51448160166, mem 51448196350

## Do this next
Read the boost run 51447188088 first (power hints after the last card must be 1 or more), then n2 51447221042, u1 51447253016, n2s 51447282832, the gate runs, n1 n3 mem; then the second look by a fresh reviewer at git diff 305aa1e7, then release v0.9.46/85

Everything else a new session needs (Tj's words, runs under way, switches, how to build / run / read the tests): `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`, section "State". Boxes: TASKS.md, SO1f to SO1i.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The SO1 session runs without the autosave hooks: it saves with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  2db2198c SO1: lessons written
  a617b065 gate map: how Solitaire first is tested
  710728b5 SO1: third review, what was done about each finding, and the first measurement of the release candidate are in the study's State section
  2796157f SO1i: third review worked in: F6 (cards first, then the game; a tick when it already stands there), F1 (cover while the old layout is still up), F2 F
  26122270 SO1h: runs n1 n2 n2s saved in research/so1-results; review finding F6 confirmed in Android's source (ActivityStarter 1697, RootActivityContainer 2264
  f2663863 SO1i: third review (fresh, opus max) finished: ship after fixing F6 (power boost by the blank cards) and F1 (unlocked home could show), F2 F3 F4 F5 F
  bb839626 SO1: State section rewritten for the release candidate (files, runs, what decides)
  e045cca3 p1 51428228722 read and saved: every PIN return ends in Solitaire; nothing to clear: v0.9.45 345 ms, small fix 720 (waits for the old 300/450 ms look
  305aa1e7 SO1g done: the code compiles; the moved method's test points at its new place, QuickReturnWiringTest added (all pass locally)
  ae280a56 SO1g: re-read of the conversion: report line starts afresh, an app opened from Launcher control's button, blank cards of a killed process are taken a
```
