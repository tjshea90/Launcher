# CHECKPOINT 1934 — read me first, then TASKS.md

**Written:** 2026-12-14T02:56:13Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/high-effort-task-yckvme` · **builds on:** `bc22ef67` (this checkpoint is the commit after it)

## Just done
android.yml: publish_release input (default true) to keep a signed build as an artifact

## Do this next
dispatch android.yml full_build=true publish_release=false on claude/high-effort-task-yckvme; read run id; wait

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  b4d9e067 ckpt 1933: HS5 built: Solitaire mode + patch flavour, v0.9.36 code 75; unit 1428 green,
  2df0ea07 ckpt 1932: HS5: SolitaireMode + SolitaireShot written; TASKS HS5
  2ff81717 ckpt 1931: gated v0.9.35 (code 74) and pushed it: the handoff self-test, the full unit 
  57c38c37 ckpt 1930: dropped fix 3 (NO_ANIMATION) after td bisect; tmp branches a,b,c can be dele
  286b5b42 ckpt 1928: AI Hub 0.9.35 round: kept nothing. Fixes 3,4,5 tried; td TD5 failed 3 runs (
  77d4243e ckpt 1929: gated v0.9.35 (code 74) and pushed it: the handoff self-test, the full unit 
  4adcae96 ckpt 1928: HS4: double Home = tile path (beginReturn/finishReturn, VIA_HOME2), tests + 
  aec32a66 ckpt 1927: gated v0.9.35 (code 74) and pushed it: the handoff self-test, the full unit 
  f091646a ckpt 1926: pre-ship: Return paths: Launcher3 start without window animation on a return
  5d98deac ckpt 1925: gated v0.9.34 (code 73) and pushed it: the handoff self-test, the full unit 
```

(1 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
