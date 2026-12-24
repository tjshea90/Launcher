# CHECKPOINT (SO1, written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-24T01:48:55Z · **Branch:** `claude/solitaire-return-speed` (mirrored to `main`) · **builds on:** `8be89752` (this checkpoint is the commit after it)

## Just done
Version lines v0.9.46 / 85 set, HANDOFF entry written; code reviewed five times, last findings fixed (c1921ff7), CI green

## Do this next
Read the runs of c1921ff7 at the end of research/so1-results/final-runs.txt (n5, n5s, n3, ul/ul2/pm, ac/qu/e1/n, sofirst...). If clean: dispatch android.yml full_build=true on main, check the release by tag, then tools/record-release.sh v0.9.46 with research/so1-results/release-note.txt, then report to Tj

Everything else a new session needs (Tj's words, runs under way, switches, how to build / run / read the tests): `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`, section "State". Boxes: TASKS.md, SO1f to SO1i.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The SO1 session runs without the autosave hooks: it saves with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  8be89752 SO1: n1 on the fixed version read (tile 0.26 to 0.53 s, at the tablet's speed 0.5 s against 2.0 s)
  7f1621cf SO1: n2 on the fixed version read (new 0.35 to 0.65 s, v0.9.45 0.8 to 3.7 s, nothing left behind)
  b5e25544 Tablet steps and release note say what Tj can really expect (H2); task list and study up to date
  c1921ff7 Fifth review (research/SO1_REVIEW5_2026-12-24.md): findings 1, 1b, 2 and the missing pins fixed; plan n5 has rounds with an app left twice
  895b74ee Full gate + timing runs of the fixed version started; run numbers in research/so1-results/final-runs.txt; a fresh reviewer reads the fixes (brief: di
  ef3f4421 Plans n5 / n5s (Tj's exact settings: one launcher for both worlds AND quiet while unlocked, sessions over 8 s) in so_section.sh; leftover gate runs r
  0f0450d2 Fourth review's H1, H3, H4 and H2's second part fixed, with pins (local pin tests green)
  db600930 SO1i: final narrow review done (research/SO1_REVIEW4_2026-12-23.md): ship after fixing H1 (late notification missed when 'quiet while unlocked' marks
  ae5d7ab6 SO1h: final table of the release candidate and the gate's red checks explained in the study
  e777bf8b SO1h: u2 read: 15 of 15 PIN rounds quick with the one launcher (51469378116), the same without (51469407074); u1 started again to catch a 2 s round i
```
