# CHECKPOINT (SO1, written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-24T04:07:03Z · **Branch:** `claude/solitaire-return-speed` (mirrored to `main`) · **builds on:** `f71e8975` (this checkpoint is the commit after it)

## Just done
SO1: study's newest state and tablet steps written; CI of 9c23cde2 green, handoff self-test 57 of 57

## Do this next
Read the 14 emulator runs of 9c23cde2 (ids in research/so1-results/final-runs.txt): new rows must leave nothing behind that the old rows close; gate groups green or explained. If clean: release v0.9.46/85 (android.yml full_build=true), record-release, tick SO1h/SO1i, HANDOFF, report

Everything else a new session needs (Tj's words, runs under way, switches, how to build / run / read the tests): `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`, section "State". Boxes: TASKS.md, SO1f to SO1i.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The SO1 session runs without the autosave hooks: it saves with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  f71e8975 SO1: run ids of 9c23cde2 (timing and gate)
  9c23cde2 Sixth review (research/SO1_REVIEW6_2026-12-24.md) read, each finding checked in the code: 1 (an app replaced during the quiet stretch was waited for 
  16544a93 SO1: run ids of 08909dd3
  08909dd3 The return waits for a late notification (an app like Kestrel) until Android has really stopped the app (usage event ACTIVITY_STOPPED) plus 0.6 s, at
  38b4b0fa SO1 taken over by another Claude account (Tj's word, 2026-12-24 03:08Z): the four runs of 763b59db read. n7: Settings kept = 1.6 s instead of 2.8 s f
  763b59db Found why a return over an app like Kestrel was not faster: Settings was closed just before the visit to it and had to start cold (1.15 s). Now it st
  1410a1c7 SO1: n3 read: icon, helper away, PIN with keep-out off, failing push: all faster, nothing left behind that v0.9.45 closes; CI green on 30733946
  30733946 n5s (Tj's exact settings at about the tablet's speed): faster everywhere; one leftover in the FIRST round of an app like Kestrel: 0.45 s of waiting w
  c7510e0d SO1: ordinary checks on c1921ff7: ul,ul2,pm 46/46, ac,qu,e1,n 61/61; uf,cs green, cs2 cut off by a stalled runner and started again
  4ec5d5e5 Version lines v0.9.46 / 85 set, HANDOFF entry written; code reviewed five times, last findings fixed (c1921ff7), CI green
```
