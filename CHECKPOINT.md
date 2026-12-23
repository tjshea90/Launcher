# CHECKPOINT (SO1, written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-23T20:52:15Z · **Branch:** `claude/solitaire-return-speed` (mirrored to `main`) · **builds on:** `ae280a56` (this checkpoint is the commit after it)

## Just done
SO1g done: the code compiles; the moved method's test points at its new place, QuickReturnWiringTest added (all pass locally)

## Do this next
SO1h: read ci.yml and the emulator runs just started (list in research/SO1_SOLITAIRE_RETURN_2026-12-23.md, State): n1 n2 n2s n3 + 'sofirst,...' sections; then SO1i fresh reviewer and the release

Everything else a new session needs (Tj's words, runs under way, switches, how to build / run / read the tests): `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`, section "State". Boxes: TASKS.md, SO1f to SO1i.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The SO1 session runs without the autosave hooks: it saves with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  ae280a56 SO1g: re-read of the conversion: report line starts afresh, an app opened from Launcher control's button, blank cards of a killed process are taken a
  5a2fb2df SO1g: everything is converted (not compiled yet); test plans n1 n2 n2s n3 mem cost with the variants old / fix / new
  2aec8e92 SO1g UNFINISHED: accessibility service, home start, Exp and the switch in Launcher control are converted; next so_section.sh / emulator_scenario.sh /
  b98d7893 SO1g UNFINISHED (does not compile yet): ReturnReset has runQuick / quickWorker / quickShade with the fallback to runOnScreen
  a6becc38 SO1f/g UNFINISHED (does not compile yet: Exp still names SoPush): RecentsPush + BlankCardActivity in src/main
  aeb112a3 SO1 SAVE: HANDOFF entry, the last tables and the second review in the study
  077a3101 SO1 SAVE: the study's State section, CHECKPOINT and TASKS brought up to step 18 and to Tj's 'Yes, build it too'
  2b08323e SO1 SAVE (unfinished): QuickReturnRules + tests (not wired in yet), helper scripts in tools/so1, all result blocks in research/so1-results
  d0b60f66 SO1: Tj said yes, build it too: tasks and handoff for v0.9.46
  00611043 SO1 step 18: after the second review: an icon must have been there before to count as gone, quick look after a direct home start, reconcile uses the 
```
