# CHECKPOINT (SO1, written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-24T04:39:22Z · **Branch:** `claude/solitaire-return-speed` (mirrored to `main`) · **builds on:** `440f2b8f` (this checkpoint is the commit after it)

## Just done
SO1: numbers of the shipping version in the study, handoff and tablet steps; gate of 9c23cde2: every section green, or red once and green alone (UF3 51507191208 + 51507193791, UL14 51507826091 + 51507831177, CU5 51507814971 + 51507820971, D3/W3b 51508384903, AC8 = the emulator took over 25 s to bind the helper, 51508426499 + 51508431787); TD5d fails in v0.9.45 too; n9 and n5s clean

## Do this next
Read n7 51505645547 and n5 51505690775 (unified,so) and 51508380172 (base,legacy); if nothing is left behind that v0.9.45 closes: android.yml full_build=true on claude/solitaire-return-speed, check the release's 4 APKs, tools/record-release.sh v0.9.46 with research/so1-results/release-note.txt, tick SO1h/SO1i, HANDOFF 'RELEASED', report

Everything else a new session needs (Tj's words, runs under way, switches, how to build / run / read the tests): `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`, section "State". Boxes: TASKS.md, SO1f to SO1i.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The SO1 session runs without the autosave hooks: it saves with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  440f2b8f SO1: n9 (cold game) and n5s read, clean
  3342d7a4 SO1: handoff rules for the late wait; gate runs read (93 of 93 with the switch on)
  13b6b764 SO1: more gate runs read; single red checks repeated alone (run ids in final-runs.txt)
  999915a5 SO1: gate runs of 9c23cde2 read so far (UF3, UL14, CU5 each once red: repeated alone; TD5d known, fails in v0.9.45 too)
  b032faeb SO1: study's newest state and tablet steps written; CI of 9c23cde2 green, handoff self-test 57 of 57
  f71e8975 SO1: run ids of 9c23cde2 (timing and gate)
  9c23cde2 Sixth review (research/SO1_REVIEW6_2026-12-24.md) read, each finding checked in the code: 1 (an app replaced during the quiet stretch was waited for 
  16544a93 SO1: run ids of 08909dd3
  08909dd3 The return waits for a late notification (an app like Kestrel) until Android has really stopped the app (usage event ACTIVITY_STOPPED) plus 0.6 s, at
  38b4b0fa SO1 taken over by another Claude account (Tj's word, 2026-12-24 03:08Z): the four runs of 763b59db read. n7: Settings kept = 1.6 s instead of 2.8 s f
```
