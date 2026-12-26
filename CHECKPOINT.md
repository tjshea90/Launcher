# CHECKPOINT (SO1, written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-26T01:37:33Z · **Branch:** `claude/solitaire-return-speed` (mirrored to `main`) · **builds on:** `6d9e29c4` (this checkpoint is the commit after it)

## Just done
SO2: the review's findings repaired (the cover takes taps while the panel is open over the game; no search for a button when nothing is left; what is posted while the list is read is not lost; 'stays' and 'late' are unlearned; one post is one key); k1 read: v0.9.46 pressed the X of the silent notifications and left the mail

## Do this next
SO2 (read research/SO2_REAL_TABLET_RETURN_2026-12-26.md, State, first): CI on this commit; read k3 (51875710874) and k2 (51876197064), then the gate again on the final commit (runs as in research/so2-results/gate-runs.txt), release v0.9.47 (code 86).

Everything else a new session needs (Tj's words, runs under way, switches, how to build / run / read the tests): `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`, section "State". Boxes: TASKS.md, SO1f to SO1i.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The SO1 session runs without the autosave hooks: it saves with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  6d9e29c4 SO2: an app that was switched off is closed like the others
  f0be469d SO2: token panel: the ordinary checks with the grants the tablet has (the return reads Android's own list)
  c1a0eb3d SO2: two edge cases (the panel that stays open for Clear all; a return whose game was never seen in front)
  73b9798b SO2: Swell is switched off by its own button instead of through Settings; a mail app is not closed while its notification is cleared, and what it pos
  412b2e88 tablet report 2026-12-26 (taken in with tools/tablet-intake.sh): the return at 19:30:15 took 8 s, 5.6 s of it a visit to Settings to force-stop Swell
  5db63547 SO2, first version of the fix: the return reads Android's own notification list (PanelList), opens the panel only when something can be cleared, pres
  0c08bc62 SO2: stand-ins like the real Kestrel (KestrelLike) and a mail app (flavour mail), plan k1 in tools/so_section.sh (no app code changed: k1 measures v0
  8a4d7947 SO2: first findings from the code written down (the real Kestrel ends its service with its card; the wrong Clear all button; what is heard)
  c3030957 SO2: Tj's answer (from Kestrel or LinkMeter, about 5 s, an Outlook notification) written into TASKS
  18542bac SO2 begun: Tj's report from the tablet (double Home still slow, Outlook's notifications stay) written into TASKS
```
