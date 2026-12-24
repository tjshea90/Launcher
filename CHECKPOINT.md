# CHECKPOINT (SO1, written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-24T00:02:26Z · **Branch:** `claude/solitaire-return-speed` (mirrored to `main`) · **builds on:** `b5b87b9b` (this checkpoint is the commit after it)

## Just done
SO1h/i: gate and timing runs read and saved (research/so1-results): times hold with the new order, nothing left behind; to explain: gate failures N2/N3, AR1/W3b, AA3, RB4/RB9, GM2; u1 pin/user rounds 4 and 5 took 2 s

## Do this next
Explain each gate failure (control runs of the same section groups on v0.9.45 = 07a4e416), the 2 s PIN rounds of u1 (51447253016), G1 G2 G3; then release

Everything else a new session needs (Tj's words, runs under way, switches, how to build / run / read the tests): `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`, section "State". Boxes: TASKS.md, SO1f to SO1i.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The SO1 session runs without the autosave hooks: it saves with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  b5b87b9b SO1: notes of the fourth reviewer (cut off by a usage limit) saved; run list refreshed
  955345d8 SO1h: the boost trace proves the F6 fix (OFF comes after the last card in 11 of 11 rounds)
  42913443 SO1: tablet steps and release note drafted
  0b30ed82 SO1i: ci.yml green on 2796157f; release gate started (run ids and sections in research/so1-results/gate-runs.txt), plus so plans n1 51448126876, n3 5
  2db2198c SO1: lessons written
  a617b065 gate map: how Solitaire first is tested
  710728b5 SO1: third review, what was done about each finding, and the first measurement of the release candidate are in the study's State section
  2796157f SO1i: third review worked in: F6 (cards first, then the game; a tick when it already stands there), F1 (cover while the old layout is still up), F2 F
  26122270 SO1h: runs n1 n2 n2s saved in research/so1-results; review finding F6 confirmed in Android's source (ActivityStarter 1697, RootActivityContainer 2264
  f2663863 SO1i: third review (fresh, opus max) finished: ship after fixing F6 (power boost by the blank cards) and F1 (unlocked home could show), F2 F3 F4 F5 F
```
