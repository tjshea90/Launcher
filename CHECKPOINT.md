# CHECKPOINT (SO1, written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-24T04:02:55Z · **Branch:** `claude/solitaire-return-speed` (mirrored to `main`) · **builds on:** `16544a93` (this checkpoint is the commit after it)

## Just done
Sixth review (research/SO1_REVIEW6_2026-12-24.md) read, each finding checked in the code: 1 (an app replaced during the quiet stretch was waited for in vain), 2 (limit 4 s for a cold start of the game), 3 (pins), 5 (look-back, a return that ended) fixed. n7 and n8 of 08909dd3 clean: 0 of 34 new rounds left the app behind (10 of 10 before); rg alone 7 of 7

## Do this next
Read the runs of this head (ids in research/so1-results/final-runs.txt): CI, n7, n9, n5, n5s (unified,so) and the gate groups. New rows must leave nothing behind that the old rows close. If clean: release v0.9.46/85 (android.yml full_build=true), record-release, tick SO1h/SO1i, HANDOFF, report

Everything else a new session needs (Tj's words, runs under way, switches, how to build / run / read the tests): `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`, section "State". Boxes: TASKS.md, SO1f to SO1i.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The SO1 session runs without the autosave hooks: it saves with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  16544a93 SO1: run ids of 08909dd3
  08909dd3 The return waits for a late notification (an app like Kestrel) until Android has really stopped the app (usage event ACTIVITY_STOPPED) plus 0.6 s, at
  38b4b0fa SO1 taken over by another Claude account (Tj's word, 2026-12-24 03:08Z): the four runs of 763b59db read. n7: Settings kept = 1.6 s instead of 2.8 s f
  763b59db Found why a return over an app like Kestrel was not faster: Settings was closed just before the visit to it and had to start cold (1.15 s). Now it st
  1410a1c7 SO1: n3 read: icon, helper away, PIN with keep-out off, failing push: all faster, nothing left behind that v0.9.45 closes; CI green on 30733946
  30733946 n5s (Tj's exact settings at about the tablet's speed): faster everywhere; one leftover in the FIRST round of an app like Kestrel: 0.45 s of waiting w
  c7510e0d SO1: ordinary checks on c1921ff7: ul,ul2,pm 46/46, ac,qu,e1,n 61/61; uf,cs green, cs2 cut off by a stalled runner and started again
  4ec5d5e5 Version lines v0.9.46 / 85 set, HANDOFF entry written; code reviewed five times, last findings fixed (c1921ff7), CI green
  8be89752 SO1: n1 on the fixed version read (tile 0.26 to 0.53 s, at the tablet's speed 0.5 s against 2.0 s)
  7f1621cf SO1: n2 on the fixed version read (new 0.35 to 0.65 s, v0.9.45 0.8 to 3.7 s, nothing left behind)
```
