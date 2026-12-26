# CHECKPOINT (SO1, written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-26T01:11:22Z · **Branch:** `claude/solitaire-return-speed` (mirrored to `main`) · **builds on:** `412b2e88` (this checkpoint is the commit after it)

## Just done
SO2: Swell is switched off by its own button instead of through Settings; a mail app is not closed while its notification is cleared, and what it posts again soon after is cleared once more; stand-ins and plan k3

## Do this next
SO2 (read research/SO2_REAL_TABLET_RETURN_2026-12-26.md, State, first): CI on this commit, then emulator plan k3 and k2 (bash tools/so1/run.sh k3 unified,so), then the gate (tools/gate.sh), a fresh review and the release v0.9.47 (code 86).

Everything else a new session needs (Tj's words, runs under way, switches, how to build / run / read the tests): `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`, section "State". Boxes: TASKS.md, SO1f to SO1i.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The SO1 session runs without the autosave hooks: it saves with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  412b2e88 tablet report 2026-12-26 (taken in with tools/tablet-intake.sh): the return at 19:30:15 took 8 s, 5.6 s of it a visit to Settings to force-stop Swell
  5db63547 SO2, first version of the fix: the return reads Android's own notification list (PanelList), opens the panel only when something can be cleared, pres
  0c08bc62 SO2: stand-ins like the real Kestrel (KestrelLike) and a mail app (flavour mail), plan k1 in tools/so_section.sh (no app code changed: k1 measures v0
  8a4d7947 SO2: first findings from the code written down (the real Kestrel ends its service with its card; the wrong Clear all button; what is heard)
  c3030957 SO2: Tj's answer (from Kestrel or LinkMeter, about 5 s, an Outlook notification) written into TASKS
  18542bac SO2 begun: Tj's report from the tablet (double Home still slow, Outlook's notifications stay) written into TASKS
  292cd755 SO1 finished: v0.9.46 (code 85) released 2026-12-24 04:51Z and recorded (android.yml 51512183821); boxes, handoff, study and tablet steps up to date
  bf8318ec record v0.9.46 (code 85): SO1: Solitaire first: the return tile, the icon, the double Home and a plain PIN open Solitaire at once behind the black co
  0b7cee68 SO1: n5 of the final version read, clean and faster in every block; all evidence for v0.9.46 is in
  5baa4359 SO1: n7 of the final version read, clean
```
