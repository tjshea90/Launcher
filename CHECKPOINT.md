# CHECKPOINT (SO1, written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-24T01:40:47Z · **Branch:** `claude/solitaire-return-speed` (mirrored to `main`) · **builds on:** `895b74ee` (this checkpoint is the commit after it)

## Just done
Fifth review (research/SO1_REVIEW5_2026-12-24.md): findings 1, 1b, 2 and the missing pins fixed; plan n5 has rounds with an app left twice

## Do this next
ci.yml on this head; n5 and n5s again with unified,so on this head; read n1 n2 n3 (final-runs.txt); correct H2's wording; gate leftovers (pm,ul,ul2 for UL24; ac,qu,td with sofirst); release v0.9.46/85

Everything else a new session needs (Tj's words, runs under way, switches, how to build / run / read the tests): `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`, section "State". Boxes: TASKS.md, SO1f to SO1i.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The SO1 session runs without the autosave hooks: it saves with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  895b74ee Full gate + timing runs of the fixed version started; run numbers in research/so1-results/final-runs.txt; a fresh reviewer reads the fixes (brief: di
  ef3f4421 Plans n5 / n5s (Tj's exact settings: one launcher for both worlds AND quiet while unlocked, sessions over 8 s) in so_section.sh; leftover gate runs r
  0f0450d2 Fourth review's H1, H3, H4 and H2's second part fixed, with pins (local pin tests green)
  db600930 SO1i: final narrow review done (research/SO1_REVIEW4_2026-12-23.md): ship after fixing H1 (late notification missed when 'quiet while unlocked' marks
  ae5d7ab6 SO1h: final table of the release candidate and the gate's red checks explained in the study
  e777bf8b SO1h: u2 read: 15 of 15 PIN rounds quick with the one launcher (51469378116), the same without (51469407074); u1 started again to catch a 2 s round i
  520a29d8 SO1i: AR1 was mine (the page is one switch longer than the test scrolled): text shortened, two more swipes; AA3 passes on the repeat, TD5d fails in v
  534738dc SO1i: fourth review G1 (first unlock after a restart: a tick instead of a start), G2 (blank cards always taken away), G3 (no game 45 s later) fixed
  393f4fe8 so: a round much slower than its neighbours prints its order of events; plan u2 = many PIN rounds with the one launcher ON
  69246498 SO1i: the gate's native crashes are the known emulator flake family (jemalloc / libhwui), but 5 in one gate: the same five groups run again on v0.9.4
```
