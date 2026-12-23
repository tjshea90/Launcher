# CHECKPOINT (SO1, written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-23T21:45:08Z · **Branch:** `claude/solitaire-return-speed` (mirrored to `main`) · **builds on:** `bb839626` (this checkpoint is the commit after it)

## Just done
SO1i: third review (fresh, opus max) finished: ship after fixing F6 (power boost by the blank cards) and F1 (unlocked home could show), F2 F3 F4 F5 F7 F8 small; file research/SO1_REVIEW3_2026-12-23.md

## Do this next
Check each finding of research/SO1_REVIEW3_2026-12-23.md in the code, fix F6 and F1 first, then F2 to F5, F7, F8; save the result blocks of runs 51434830328 51435480533 51435513868 51435544540 51435576318 51435610131 51435640879 51432608209 51432638937

Everything else a new session needs (Tj's words, runs under way, switches, how to build / run / read the tests): `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`, section "State". Boxes: TASKS.md, SO1f to SO1i.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The SO1 session runs without the autosave hooks: it saves with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  bb839626 SO1: State section rewritten for the release candidate (files, runs, what decides)
  e045cca3 p1 51428228722 read and saved: every PIN return ends in Solitaire; nothing to clear: v0.9.45 345 ms, small fix 720 (waits for the old 300/450 ms look
  305aa1e7 SO1g done: the code compiles; the moved method's test points at its new place, QuickReturnWiringTest added (all pass locally)
  ae280a56 SO1g: re-read of the conversion: report line starts afresh, an app opened from Launcher control's button, blank cards of a killed process are taken a
  5a2fb2df SO1g: everything is converted (not compiled yet); test plans n1 n2 n2s n3 mem cost with the variants old / fix / new
  2aec8e92 SO1g UNFINISHED: accessibility service, home start, Exp and the switch in Launcher control are converted; next so_section.sh / emulator_scenario.sh /
  b98d7893 SO1g UNFINISHED (does not compile yet): ReturnReset has runQuick / quickWorker / quickShade with the fallback to runOnScreen
  a6becc38 SO1f/g UNFINISHED (does not compile yet: Exp still names SoPush): RecentsPush + BlankCardActivity in src/main
  aeb112a3 SO1 SAVE: HANDOFF entry, the last tables and the second review in the study
  077a3101 SO1 SAVE: the study's State section, CHECKPOINT and TASKS brought up to step 18 and to Tj's 'Yes, build it too'
```
