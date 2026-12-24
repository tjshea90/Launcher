# CHECKPOINT (SO1, written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-24T00:04:50Z · **Branch:** `claude/solitaire-return-speed` (mirrored to `main`) · **builds on:** `393f4fe8` (this checkpoint is the commit after it)

## Just done
SO1i: fourth review G1 (first unlock after a restart: a tick instead of a start), G2 (blank cards always taken away), G3 (no game 45 s later) fixed

## Do this next
Read u2 with and without the one launcher (51469378116, 51469407074): why do some PIN rounds take 2 s with the one launcher; then the gate controls (research/so1-results/gate-control-runs.txt); then a fresh reviewer finishes research/SO1_REVIEW4_2026-12-23.md; release

Everything else a new session needs (Tj's words, runs under way, switches, how to build / run / read the tests): `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`, section "State". Boxes: TASKS.md, SO1f to SO1i.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The SO1 session runs without the autosave hooks: it saves with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  393f4fe8 so: a round much slower than its neighbours prints its order of events; plan u2 = many PIN rounds with the one launcher ON
  69246498 SO1i: the gate's native crashes are the known emulator flake family (jemalloc / libhwui), but 5 in one gate: the same five groups run again on v0.9.4
  c4d6d665 SO1h/i: gate and timing runs read and saved (research/so1-results): times hold with the new order, nothing left behind; to explain: gate failures N2/
  b5b87b9b SO1: notes of the fourth reviewer (cut off by a usage limit) saved; run list refreshed
  955345d8 SO1h: the boost trace proves the F6 fix (OFF comes after the last card in 11 of 11 rounds)
  42913443 SO1: tablet steps and release note drafted
  0b30ed82 SO1i: ci.yml green on 2796157f; release gate started (run ids and sections in research/so1-results/gate-runs.txt), plus so plans n1 51448126876, n3 5
  2db2198c SO1: lessons written
  a617b065 gate map: how Solitaire first is tested
  710728b5 SO1: third review, what was done about each finding, and the first measurement of the release candidate are in the study's State section
```
