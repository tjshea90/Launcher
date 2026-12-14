# CHECKPOINT 1938 — read me first, then TASKS.md

**Written:** 2026-12-14T06:00:02Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/high-effort-task-yx0cii` · **builds on:** `8d8bdfc8` (this checkpoint is the commit after it)

## Just done
gated v0.9.36 (code 75) and pushed it: the handoff self-test, the full unit suite + lint
and the versionCode check all passed here. NOT yet built - GitHub has not been asked.

## Do this next
TRIGGER THE BUILD: mcp__github__actions_run_trigger, method run_workflow, workflow
android.yml, ref main, inputs {"full_build": "true"}. When that run is green,
confirm the Release is published (get_release_by_tag is enough) and then run:
  bash tools/record-release.sh v0.9.36 "Solitaire mode (default off): the return ends on Solitaire, plain PIN unlock, boot and restart; a Solitaire patch that hides the Screenshot button; double Home does the tile's return"

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  502d7b55 ckpt 1937: merged yckvme (HS5 v0.9.36 code 75) + code-review fixes in Solitaire calibra
  01cd6880 ckpt 1936: emulator core run 49201861353 green (101 PASS 0 FAIL, base,n,o,ac,e1,x1,rb,l
  00c5f9b4 ckpt 1935: android.yml run 49201816207 green: signed v0.9.36 APKs as artifact launcher-
  553d491c ckpt 1934: android.yml: publish_release input (default true) to keep a signed build as 
  b4d9e067 ckpt 1933: HS5 built: Solitaire mode + patch flavour, v0.9.36 code 75; unit 1428 green,
  2df0ea07 ckpt 1932: HS5: SolitaireMode + SolitaireShot written; TASKS HS5
  2ff81717 ckpt 1931: gated v0.9.35 (code 74) and pushed it: the handoff self-test, the full unit 
  57c38c37 ckpt 1930: dropped fix 3 (NO_ANIMATION) after td bisect; tmp branches a,b,c can be dele
  286b5b42 ckpt 1928: AI Hub 0.9.35 round: kept nothing. Fixes 3,4,5 tried; td TD5 failed 3 runs (
  77d4243e ckpt 1929: gated v0.9.35 (code 74) and pushed it: the handoff self-test, the full unit 
```

(8 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
