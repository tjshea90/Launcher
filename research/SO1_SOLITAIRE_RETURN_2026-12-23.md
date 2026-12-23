# SO1 - how fast can every way back reach Solitaire? (2026-12-23, v0.9.45, commit 07a4e416)

Tj (2026-12-23 16:35Z, verbatim): "Do a deep study on ways to improve the speed of returning to the custom launcher solitaire so it returns as fast as possible without breaking anything or slowing anything else down or compromising any feature."

## State (rewritten at every step; read this first when you take over)

- Done: the code of every way back read (section 1), Android 10's own rules for clearing Recents read from its source (section 2).
- Now: writing the emulator section `so` (one boot, all ways, A/B switches) and a stand-in that behaves like Tj's Solitaire.
- Next: run it fast and slowed down, then try the ideas of section 3.

## 1. The ways back (from the code)

(being written)
