# CHECKPOINT (SO1, written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-24T03:11:33Z · **Branch:** `claude/solitaire-return-speed` (mirrored to `main`) · **builds on:** `763b59db` (this checkpoint is the commit after it)

## Just done
SO1 taken over by another Claude account (Tj's word, 2026-12-24 03:08Z): the four runs of 763b59db read. n7: Settings kept = 1.6 s instead of 2.8 s for an app like Kestrel, faster than v0.9.45 everywhere; but at the tablet's speed that app STAYS (its notification comes after the 0.9 s limit): no release yet

## Do this next
Fix the wait in ReturnReset.quickWorker / QuickReturnRules.waitMs: at the tablet's speed the left app is stopped by Android only after the game stands, so its notification comes later than 0.9 s (run 51491659098, qs/fresh slow and qs/hold slow: alive testnotifier, notes 1). Wait for the app's own stop (usage events 23/24) plus a grace, with a cap; then n7 again, rg alone (AP1 is order-dependent, AT2), CI; if clean release v0.9.46/85

Everything else a new session needs (Tj's words, runs under way, switches, how to build / run / read the tests): `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`, section "State". Boxes: TASKS.md, SO1f to SO1i.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The SO1 session runs without the autosave hooks: it saves with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  763b59db Found why a return over an app like Kestrel was not faster: Settings was closed just before the visit to it and had to start cold (1.15 s). Now it st
  1410a1c7 SO1: n3 read: icon, helper away, PIN with keep-out off, failing push: all faster, nothing left behind that v0.9.45 closes; CI green on 30733946
  30733946 n5s (Tj's exact settings at about the tablet's speed): faster everywhere; one leftover in the FIRST round of an app like Kestrel: 0.45 s of waiting w
  c7510e0d SO1: ordinary checks on c1921ff7: ul,ul2,pm 46/46, ac,qu,e1,n 61/61; uf,cs green, cs2 cut off by a stalled runner and started again
  4ec5d5e5 Version lines v0.9.46 / 85 set, HANDOFF entry written; code reviewed five times, last findings fixed (c1921ff7), CI green
  8be89752 SO1: n1 on the fixed version read (tile 0.26 to 0.53 s, at the tablet's speed 0.5 s against 2.0 s)
  7f1621cf SO1: n2 on the fixed version read (new 0.35 to 0.65 s, v0.9.45 0.8 to 3.7 s, nothing left behind)
  b5e25544 Tablet steps and release note say what Tj can really expect (H2); task list and study up to date
  c1921ff7 Fifth review (research/SO1_REVIEW5_2026-12-24.md): findings 1, 1b, 2 and the missing pins fixed; plan n5 has rounds with an app left twice
  895b74ee Full gate + timing runs of the fixed version started; run numbers in research/so1-results/final-runs.txt; a fresh reviewer reads the fixes (brief: di
```
