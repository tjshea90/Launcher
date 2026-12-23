# CHECKPOINT (SO1, written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-23T21:54:39Z · **Branch:** `claude/solitaire-return-speed` (mirrored to `main`) · **builds on:** `26122270` (this checkpoint is the commit after it)

## Just done
SO1i: third review worked in: F6 (cards first, then the game; a tick when it already stands there), F1 (cover while the old layout is still up), F2 F3 F4 F5 F7 F8, notes N1 N2 N3 N6 N8 N13 N14; test plans boost and u1

## Do this next
Read ci.yml and the runs started next (n2, n2s, n1, boost, 'unified,so' u1, sofirst sections), compare with research/so1-results/51435480533 (before the order changed); then a short second look by a fresh reviewer at the last edits, gate, release v0.9.46/85

Everything else a new session needs (Tj's words, runs under way, switches, how to build / run / read the tests): `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`, section "State". Boxes: TASKS.md, SO1f to SO1i.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The SO1 session runs without the autosave hooks: it saves with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  26122270 SO1h: runs n1 n2 n2s saved in research/so1-results; review finding F6 confirmed in Android's source (ActivityStarter 1697, RootActivityContainer 2264
  f2663863 SO1i: third review (fresh, opus max) finished: ship after fixing F6 (power boost by the blank cards) and F1 (unlocked home could show), F2 F3 F4 F5 F
  bb839626 SO1: State section rewritten for the release candidate (files, runs, what decides)
  e045cca3 p1 51428228722 read and saved: every PIN return ends in Solitaire; nothing to clear: v0.9.45 345 ms, small fix 720 (waits for the old 300/450 ms look
  305aa1e7 SO1g done: the code compiles; the moved method's test points at its new place, QuickReturnWiringTest added (all pass locally)
  ae280a56 SO1g: re-read of the conversion: report line starts afresh, an app opened from Launcher control's button, blank cards of a killed process are taken a
  5a2fb2df SO1g: everything is converted (not compiled yet); test plans n1 n2 n2s n3 mem cost with the variants old / fix / new
  2aec8e92 SO1g UNFINISHED: accessibility service, home start, Exp and the switch in Launcher control are converted; next so_section.sh / emulator_scenario.sh /
  b98d7893 SO1g UNFINISHED (does not compile yet): ReturnReset has runQuick / quickWorker / quickShade with the fallback to runOnScreen
  a6becc38 SO1f/g UNFINISHED (does not compile yet: Exp still names SoPush): RecentsPush + BlankCardActivity in src/main
```
