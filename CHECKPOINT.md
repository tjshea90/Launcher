# CHECKPOINT (SO1, written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** 2026-12-26T00:59:25Z · **Branch:** `claude/solitaire-return-speed` (mirrored to `main`) · **builds on:** `0c08bc62` (this checkpoint is the commit after it)

## Just done
SO2, first version of the fix: the return reads Android's own notification list (PanelList), opens the panel only when something can be cleared, presses the real Clear all and checks it, gives an app whose card went time to end by itself before Settings is opened, one times line for each return in the lock log; plan k2

## Do this next
read run 51873633583 (k1 on v0.9.46's code, the reproduction), CI and run k2 on this commit

Everything else a new session needs (Tj's words, runs under way, switches, how to build / run / read the tests): `research/SO1_SOLITAIRE_RETURN_2026-12-23.md`, section "State". Boxes: TASKS.md, SO1f to SO1i.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The SO1 session runs without the autosave hooks: it saves with `bash tools/so1/ck.sh "did" "next"`.)*

## Last ten commits
```
  0c08bc62 SO2: stand-ins like the real Kestrel (KestrelLike) and a mail app (flavour mail), plan k1 in tools/so_section.sh (no app code changed: k1 measures v0
  8a4d7947 SO2: first findings from the code written down (the real Kestrel ends its service with its card; the wrong Clear all button; what is heard)
  c3030957 SO2: Tj's answer (from Kestrel or LinkMeter, about 5 s, an Outlook notification) written into TASKS
  18542bac SO2 begun: Tj's report from the tablet (double Home still slow, Outlook's notifications stay) written into TASKS
  292cd755 SO1 finished: v0.9.46 (code 85) released 2026-12-24 04:51Z and recorded (android.yml 51512183821); boxes, handoff, study and tablet steps up to date
  bf8318ec record v0.9.46 (code 85): SO1: Solitaire first: the return tile, the icon, the double Home and a plain PIN open Solitaire at once behind the black co
  0b7cee68 SO1: n5 of the final version read, clean and faster in every block; all evidence for v0.9.46 is in
  5baa4359 SO1: n7 of the final version read, clean
  2be75976 SO1: numbers of the shipping version in the study, handoff and tablet steps; gate of 9c23cde2: every section green, or red once and green alone (UF3 
  440f2b8f SO1: n9 (cold game) and n5s read, clean
```
