# CHECKPOINT (SO1, written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-24T03:14:15Z · **Branch:** `claude/solitaire-return-speed` (mirrored to `main`) · **builds on:** `38b4b0fa` (this checkpoint is the commit after it)

## Just done
The return waits for a late notification (an app like Kestrel) until Android has really stopped the app (usage event ACTIVITY_STOPPED) plus 0.6 s, at most 2.5 s; the fixed 0.9 s was too short on a slow device. Files: QuickReturnRules.waitsOn, QuickstepUsage.stoppedAt, ReturnReset.quickWorker, two tests, plan n8 in so_section.sh

## Do this next
Read CI, n7, n8 (unified,so) and rg alone of this head (ids in research/so1-results/final-runs.txt); 'left behind' of the new rows must be no worse than the old rows. Then fresh review of the diff since 763b59db, the closing timing/ordinary runs, release v0.9.46/85 (android.yml full_build=true), record-release, report

Everything else a new session needs (Tj's words, runs under way, switches, how to build / run / read the tests): `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`, section "State". Boxes: TASKS.md, SO1f to SO1i.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The SO1 session runs without the autosave hooks: it saves with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  38b4b0fa SO1 taken over by another Claude account (Tj's word, 2026-12-24 03:08Z): the four runs of 763b59db read. n7: Settings kept = 1.6 s instead of 2.8 s f
  763b59db Found why a return over an app like Kestrel was not faster: Settings was closed just before the visit to it and had to start cold (1.15 s). Now it st
  1410a1c7 SO1: n3 read: icon, helper away, PIN with keep-out off, failing push: all faster, nothing left behind that v0.9.45 closes; CI green on 30733946
  30733946 n5s (Tj's exact settings at about the tablet's speed): faster everywhere; one leftover in the FIRST round of an app like Kestrel: 0.45 s of waiting w
  c7510e0d SO1: ordinary checks on c1921ff7: ul,ul2,pm 46/46, ac,qu,e1,n 61/61; uf,cs green, cs2 cut off by a stalled runner and started again
  4ec5d5e5 Version lines v0.9.46 / 85 set, HANDOFF entry written; code reviewed five times, last findings fixed (c1921ff7), CI green
  8be89752 SO1: n1 on the fixed version read (tile 0.26 to 0.53 s, at the tablet's speed 0.5 s against 2.0 s)
  7f1621cf SO1: n2 on the fixed version read (new 0.35 to 0.65 s, v0.9.45 0.8 to 3.7 s, nothing left behind)
  b5e25544 Tablet steps and release note say what Tj can really expect (H2); task list and study up to date
  c1921ff7 Fifth review (research/SO1_REVIEW5_2026-12-24.md): findings 1, 1b, 2 and the missing pins fixed; plan n5 has rounds with an app left twice
```
