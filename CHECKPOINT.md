# CHECKPOINT 1931 — read me first, then TASKS.md

**Written:** 2026-12-14T01:34:44Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/launcher-security-audit-wnlevu` · **builds on:** `2463bad3` (this checkpoint is the commit after it)

## Just done
gated v0.9.35 (code 74) and pushed it: the handoff self-test, the full unit suite + lint
and the versionCode check all passed here. NOT yet built - GitHub has not been asked.

## Do this next
TRIGGER THE BUILD: mcp__github__actions_run_trigger, method run_workflow, workflow
android.yml, ref main, inputs {"full_build": "true"}. When that run is green,
confirm the Release is published (get_release_by_tag is enough) and then run:
  bash tools/record-release.sh v0.9.35 "Return paths: double Home now does the tile's return (tidy, pocket, prime); back-to-custom tile activity without a window; return planning off the main thread"

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  57c38c37 ckpt 1930: dropped fix 3 (NO_ANIMATION) after td bisect; tmp branches a,b,c can be dele
  77d4243e ckpt 1929: gated v0.9.35 (code 74) and pushed it: the handoff self-test, the full unit 
  4adcae96 ckpt 1928: HS4: double Home = tile path (beginReturn/finishReturn, VIA_HOME2), tests + 
  aec32a66 ckpt 1927: gated v0.9.35 (code 74) and pushed it: the handoff self-test, the full unit 
  f091646a ckpt 1926: pre-ship: Return paths: Launcher3 start without window animation on a return
  5d98deac ckpt 1925: gated v0.9.34 (code 73) and pushed it: the handoff self-test, the full unit 
  eda7cbc7 ckpt 1924: pre-ship: AI Hub audit: triple-Home escape works (HS1d), stale PIN-pad rescu
  69232dbe ckpt 1923: HS3d: Tj keeps the reset/fresh-install defaults; HS2/HS3 done
  9cc55059 ckpt 1922: HS3c green: ci.yml 49013410355; no release
  c5e79d2c ckpt 1921: HS3: guard both ways (only Tj's toggle writes unlock switches; stored ON sta
```

(2 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
